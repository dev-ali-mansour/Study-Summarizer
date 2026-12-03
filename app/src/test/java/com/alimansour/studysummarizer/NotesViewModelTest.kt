package com.alimansour.studysummarizer

import app.cash.turbine.test
import com.alimansour.studysummarizer.ui.NotesViewModel
import com.alimansour.studysummarizer.ui.SummaryUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val loggedErrors = mutableListOf<Pair<String, Throwable>>()
    private lateinit var repository: FakeSummaryRepository
    private lateinit var viewModel: NotesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        loggedErrors.clear()
        repository = FakeSummaryRepository()
        viewModel = NotesViewModel(
            repo = repository,
            logError = { message, error -> loggedErrors.add(message to error) }
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Idle with empty notes`() = runTest {
        assertEquals(SummaryUiState.Idle, viewModel.uiState.value)
        assertTrue(viewModel.savedNotes.value.isEmpty())
        assertNull(viewModel.syncError.value)
    }

    @Test
    fun `onSummarize with blank text does not call repository`() = runTest {
        viewModel.onNoteTextChange("   ")
        viewModel.onSummarize()

        assertEquals(0, repository.summarizeCalls)
        assertEquals(SummaryUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun `onSummarize succeeds, saves note, clears input, and updates savedNotes`() = runTest {
        viewModel.onNoteTextChange("Kotlin Coroutines simplify async tasks on Android.")

        viewModel.savedNotes.test {
            assertEquals(emptyList<Any>(), awaitItem())

            viewModel.onSummarize()

            val updatedNotes = awaitItem()
            assertEquals(1, updatedNotes.size)
            assertEquals(
                "Kotlin Coroutines simplify async tasks on Android.",
                updatedNotes.first().originalText
            )
            assertEquals(repository.nextSummary, updatedNotes.first().summary)
        }

        assertEquals(SummaryUiState.Success(repository.nextSummary), viewModel.uiState.value)
        assertEquals("", viewModel.noteText.value)
        assertTrue(loggedErrors.isEmpty())
    }

    @Test
    fun `onSummarize logs and emits Gemini error when summarize fails`() = runTest {
        repository.shouldThrowOnSummarize = true
        viewModel.onNoteTextChange("Lecture notes about Jetpack Compose")

        viewModel.onSummarize()

        val state = viewModel.uiState.value
        assertTrue(state is SummaryUiState.Error)
        assertEquals(
            "Gemini failed (IllegalStateException): Gemini request failed",
            (state as SummaryUiState.Error).message
        )
        assertEquals(1, loggedErrors.size)
        assertEquals("Gemini summarize failed", loggedErrors.first().first)
        assertTrue(viewModel.savedNotes.value.isEmpty())
        assertEquals("Lecture notes about Jetpack Compose", viewModel.noteText.value)
    }

    @Test
    fun `onSummarize logs and emits Firestore error when saveNote fails`() = runTest {
        repository.shouldThrowOnSave = true
        viewModel.onNoteTextChange("Lecture notes about Jetpack Compose")

        viewModel.onSummarize()

        val state = viewModel.uiState.value
        assertTrue(state is SummaryUiState.Error)
        assertEquals(
            "Firestore save failed (IllegalStateException): Firestore write failed",
            (state as SummaryUiState.Error).message
        )
        assertEquals(1, loggedErrors.size)
        assertEquals("Firestore saveNote failed", loggedErrors.first().first)
        assertEquals("Lecture notes about Jetpack Compose", viewModel.noteText.value)
    }

    @Test
    fun `observeNotes failure logs and exposes syncError`() = runTest {
        repository.observeError = IllegalStateException("Permission denied on the service.")
        val failingVm = NotesViewModel(
            repo = repository,
            logError = { message, error -> loggedErrors.add(message to error) }
        )

        failingVm.savedNotes.test {
            assertEquals(emptyList<Any>(), awaitItem())
        }

        assertEquals(
            "Firestore sync failed (IllegalStateException): Permission denied on the service.",
            failingVm.syncError.value
        )
        assertEquals("Firestore observeNotes failed", loggedErrors.last().first)
    }
}
