package com.abri.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ContactEntity::class, ContactPhoneEntity::class, ContactEmailEntity::class, SyncStateEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AbriDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun syncStateDao(): SyncStateDao

    companion object {
        @Volatile private var INSTANCE: AbriDatabase? = null

        fun getInstance(context: Context): AbriDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AbriDatabase::class.java,
                    "abri.db"
                )
                    // TODO : retirer avant la mise en production et remplacer par de vraies migrations —
                    // acceptable tant que le schéma change encore fréquemment en développement.
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}
