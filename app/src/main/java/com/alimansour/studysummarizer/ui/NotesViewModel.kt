package com.alimansour.studysummarizer.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alimansour.studysummarizer.data.FirebaseSummaryRepository
import com.alimansour.studysummarizer.data.StudyNote
import com.alimansour.studysummarizer.data.SummaryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(
    private val repo: SummaryRepository,
    private val logError: (String, Throwable) -> Unit = { message, error ->
        Log.e(TAG, message, error)
    }
) : ViewModel() {

    private val _noteText = MutableStateFlow("")
    val noteText: StateFlow<String> = _noteText.asStateFlow()

    private val _uiState = MutableStateFlow<SummaryUiState>(SummaryUiState.Idle)
    val uiState: StateFlow<SummaryUiState> = _uiState.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    val savedNotes: StateFlow<List<StudyNote>> = repo.observeNotes()
        .onEach { _syncError.value = null }
        .catch { error ->
            logError("Firestore observeNotes failed", error)
            _syncError.value = formatError("Firestore sync failed", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
            initialValue = emptyList()
        )

    fun onNoteTextChange(newText: String) {
        _noteText.value = newText
    }

    fun onSummarize() {
        val rawNotes = _noteText.value.trim()
        if (rawNotes.isBlank() || _uiState.value is SummaryUiState.Loading) return

        viewModelScope.launch {
            _uiState.value = SummaryUiState.Loading

            val summary = try {
                repo.summarize(rawNotes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError("Gemini summarize failed", e)
                _uiState.value = SummaryUiState.Error(
                    message = formatError("Gemini failed", e)
                )
                return@launch
            }

            try {
                repo.saveNote(
                    StudyNote(
                        originalText = rawNotes,
                        summary = summary
                    )
                )
                _noteText.value = ""
                _uiState.value = SummaryUiState.Success(summary)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError("Firestore saveNote failed", e)
                _uiState.value = SummaryUiState.Error(
                    message = formatError("Firestore save failed", e)
                )
            }
        }
    }

    fun onDismissResult() {
        _uiState.value = SummaryUiState.Idle
    }

    private fun formatError(step: String, error: Throwable): String {
        val type = error::class.simpleName ?: "Exception"
        val detail = error.localizedMessage ?: "Unknown error"
        return "$step ($type): $detail"
    }

    companion object {
        private const val TAG = "NotesViewModel"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NotesViewModel(repo = FirebaseSummaryRepository())
            }
        }
    }
}
