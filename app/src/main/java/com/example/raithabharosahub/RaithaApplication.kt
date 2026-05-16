package com.example.raithabharosahub

import android.app.Application
import androidx.room.Room
import com.example.raithabharosahub.data.local.remote.AppDatabase

class RaithaApplication : Application() {
    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "raitha_database"
        )
        .fallbackToDestructiveMigration() // Useful for development when schema changes
        .build()
    }
}
