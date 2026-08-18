package com.example.chocoline.di

import android.content.Context
import androidx.room.Room
import com.example.chocoline.data.local.ChocoLineDatabase
import com.example.chocoline.data.repository.ChocoLineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: ChocoLineDatabase = Room.databaseBuilder(
        context.applicationContext,
        ChocoLineDatabase::class.java,
        "chocoline.db",
    ).build()

    val repository: ChocoLineRepository = ChocoLineRepository(database)

    init {
        applicationScope.launch {
            repository.seedIfEmpty()
        }
    }
}
