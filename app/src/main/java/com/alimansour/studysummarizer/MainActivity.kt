package com.alimansour.studysummarizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alimansour.studysummarizer.ui.NotesViewModel
import com.alimansour.studysummarizer.ui.StudySummarizerScreen
import com.alimansour.studysummarizer.ui.theme.StudySummarizerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: NotesViewModel by viewModels { NotesViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val noteText by viewModel.noteText.collectAsStateWithLifecycle()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val savedNotes by viewModel.savedNotes.collectAsStateWithLifecycle()
            val syncError by viewModel.syncError.collectAsStateWithLifecycle()

            StudySummarizerTheme {
                StudySummarizerScreen(
                    noteText = noteText,
                    uiState = uiState,
                    savedNotes = savedNotes,
                    syncError = syncError,
                    onNoteTextChange = viewModel::onNoteTextChange,
                    onSummarizeClick = viewModel::onSummarize,
                    onRetryClick = viewModel::onSummarize,
                    onDismissResult = viewModel::onDismissResult
                )
            }
        }
    }
}
