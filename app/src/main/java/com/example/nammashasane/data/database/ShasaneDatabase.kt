package com.example.nammashasane.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.nammashasane.data.dao.ShasaneDao
import com.example.nammashasane.data.entity.Shasane

@Database(entities = [Shasane::class], version = 1, exportSchema = false)
abstract class ShasaneDatabase : RoomDatabase() {
    abstract fun shasaneDao(): ShasaneDao

    companion object {
        @Volatile
        private var INSTANCE: ShasaneDatabase? = null

        fun getDatabase(context: Context): ShasaneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ShasaneDatabase::class.java,
                    "shasane_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}