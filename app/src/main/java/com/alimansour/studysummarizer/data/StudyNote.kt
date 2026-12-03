package com.alimansour.studysummarizer.data

import com.google.firebase.firestore.DocumentId

data class StudyNote(
    @DocumentId val id: String = "",
    val originalText: String = "",
    val summary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
