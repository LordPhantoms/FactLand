package com.example

import android.app.Application
import com.example.data.db.FactlandDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.FactlandRepository
import com.example.util.PersianTtsManager

class FactlandApplication : Application() {
    val database: FactlandDatabase by lazy {
        FactlandDatabase.getInstance(this)
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(this)
    }

    val repository: FactlandRepository by lazy {
        FactlandRepository(
            dao = database.factlandDao(),
            preferences = preferencesRepository,
        )
    }

    val ttsManager: PersianTtsManager by lazy {
        PersianTtsManager(this)
    }
}
