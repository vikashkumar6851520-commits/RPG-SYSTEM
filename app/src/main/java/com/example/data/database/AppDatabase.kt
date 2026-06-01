package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.UserStats
import com.example.data.model.Quest
import com.example.data.model.InventoryItem
import com.example.data.model.ReflectionLog

@Database(
    entities = [
        UserStats::class,
        Quest::class,
        InventoryItem::class,
        ReflectionLog::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userStatsDao(): UserStatsDao
    abstract fun questDao(): QuestDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun reflectionLogDao(): ReflectionLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "evolution_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
