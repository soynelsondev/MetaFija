package com.metafija.app

import android.app.Application
import com.metafija.app.data.local.AppDatabase
import com.metafija.app.data.repository.MetaFijaRepository

class MetaFijaApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: MetaFijaRepository by lazy {
        MetaFijaRepository(
            goalDao = database.goalDao(),
            settingsDao = database.settingsDao()
        )
    }
}
