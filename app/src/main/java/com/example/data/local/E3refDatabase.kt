package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DiscoveryEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class E3refDatabase : RoomDatabase() {
    abstract fun discoveryDao(): DiscoveryDao

    companion object {
        @Volatile
        private var instance: E3refDatabase? = null

        fun getInstance(context: Context): E3refDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    E3refDatabase::class.java,
                    "e3ref_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
