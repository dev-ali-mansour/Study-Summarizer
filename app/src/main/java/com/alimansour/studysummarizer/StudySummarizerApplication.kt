package com.alimansour.studysummarizer

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.initialize

class StudySummarizerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Firebase.initialize(context = this)
        AppCheckInitializer.install()
    }
}
