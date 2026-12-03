package com.alimansour.studysummarizer

import com.alimansour.studysummarizer.data.StudyNote
import com.alimansour.studysummarizer.data.SummaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

class FakeSummaryRepository : SummaryRepository {

    private val notesFlow = MutableStateFlow<List<StudyNote>>(emptyList())

    var shouldThrowOnSummarize = false
    var shouldThrowOnSave = false
    var observeError: Throwable? = null
    var nextSummary = "• Point 1\n• Point 2\n• Point 3\n• Point 4\n• Point 5"
    var summarizeCalls = 0
        private set

    override suspend fun summarize(rawNotes: String): String {
        summarizeCalls++
        if (shouldThrowOnSummarize) {
            throw IllegalStateException("Gemini request failed")
        }
        return nextSummary
    }

    override suspend fun saveNote(note: StudyNote) {
        if (shouldThrowOnSave) {
            throw IllegalStateException("Firestore write failed")
        }
        val saved = note.copy(id = "note_${notesFlow.value.size + 1}")
        notesFlow.value = listOf(saved) + notesFlow.value
    }

    override fun observeNotes(): Flow<List<StudyNote>> {
        val error = observeError
        return if (error != null) {
            flow { throw error }
        } else {
            notesFlow.asStateFlow()
        }
    }
}
