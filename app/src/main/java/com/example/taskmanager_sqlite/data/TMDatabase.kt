package com.example.taskmanager_sqlite.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Task::class, Category::class, Subtask::class],
    version = 2,
    exportSchema = false
)
abstract class TMDatabase : RoomDatabase() {
    abstract fun dao(): DAO

    companion object {
        @Volatile
        private var INSTANCE: TMDatabase? = null

        fun getInstance(context: Context): TMDatabase {
            return INSTANCE ?:synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TMDatabase::class.java,
                    "task_manager.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}