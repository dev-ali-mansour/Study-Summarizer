package com.alimansour.studysummarizer.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alimansour.studysummarizer.ui.theme.StudySummarizerTheme

@Composable
fun NoteInputSection(
    noteText: String,
    isLoading: Boolean,
    onTextChange: (String) -> Unit,
    onSummarizeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = noteText,
            onValueChange = onTextChange,
            label = { Text("Paste lecture notes") },
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
        Button(
            onClick = onSummarizeClick,
            enabled = noteText.isNotBlank() && !isLoading,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Summarizing...")
            } else {
                Text("Summarize with Gemini")
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(
    name = "Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
private fun NoteInputPreview() {
    StudySummarizerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            NoteInputSection(
                noteText = "Kotlin Coroutines simplify asynchronous code execution on Android...",
                isLoading = false,
                onTextChange = {},
                onSummarizeClick = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
