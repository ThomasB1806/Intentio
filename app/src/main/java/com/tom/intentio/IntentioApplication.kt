package com.tom.intentio

import android.app.Application
import androidx.room.Room
import com.tom.intentio.data.RoomTrackingRepository
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.data.local.IntentioDatabase

class IntentioApplication : Application() {
    val database: IntentioDatabase by lazy {
        Room.databaseBuilder(this, IntentioDatabase::class.java, IntentioDatabase.DATABASE_NAME)
            .addMigrations(IntentioDatabase.MIGRATION_1_2, IntentioDatabase.MIGRATION_2_3)
            .build()
    }

    val trackingRepository: TrackingRepository by lazy {
        RoomTrackingRepository(database)
    }
}