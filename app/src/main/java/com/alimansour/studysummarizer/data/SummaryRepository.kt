package com.alimansour.studysummarizer.data

import kotlinx.coroutines.flow.Flow

interface SummaryRepository {
    suspend fun summarize(rawNotes: String): String
    suspend fun saveNote(note: StudyNote)
    fun observeNotes(): Flow<List<StudyNote>>
}
