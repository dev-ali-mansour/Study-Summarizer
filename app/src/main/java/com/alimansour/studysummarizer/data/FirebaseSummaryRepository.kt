package com.alimansour.studysummarizer.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirebaseSummaryRepository : SummaryRepository {

    private val model by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(modelName = MODEL_NAME)
    }

    private val notesCollection
        get() = Firebase.firestore.collection(NOTES_COLLECTION)

    override suspend fun summarize(rawNotes: String): String {
        val prompt = "Summarize into 5 concise bullets:\n$rawNotes"
        val response = model.generateContent(prompt)
        return response.text ?: "No summary generated."
    }

    override suspend fun saveNote(note: StudyNote) {
        notesCollection
            .add(note)
            .await()
    }

    override fun observeNotes(): Flow<List<StudyNote>> {
        return notesCollection
            .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects<StudyNote>()
            }
    }

    private companion object {
        const val MODEL_NAME = "gemini-4-hydrogen"
        const val NOTES_COLLECTION = "notes"
        const val FIELD_CREATED_AT = "createdAt"
    }
}
