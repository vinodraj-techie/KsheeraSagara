package com.example.ksheerasagara

import android.app.Application
import com.example.ksheerasagara.data.db.AppDatabase
import com.example.ksheerasagara.data.repository.DairyRepository

class KsheeraApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy {
        DairyRepository(
            database.cowDao(),
            database.milkEntryDao(),
            database.expenseDao()
        )
    }
}
