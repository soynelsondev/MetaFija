package com.metafija.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.metafija.app.data.local.dao.GoalDao
import com.metafija.app.data.local.dao.SettingsDao
import com.metafija.app.data.local.entity.AppSettingsEntity
import com.metafija.app.data.local.entity.ContributionEntity
import com.metafija.app.data.local.entity.GoalEntity
import com.metafija.app.data.local.entity.SubGoalEntity

@Database(
    entities = [
        GoalEntity::class,
        SubGoalEntity::class,
        ContributionEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun goalDao(): GoalDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "metafija_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
