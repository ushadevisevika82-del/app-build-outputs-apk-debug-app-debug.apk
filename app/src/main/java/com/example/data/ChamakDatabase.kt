package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        VideoReel::class,
        ReelComment::class,
        FriendThread::class,
        ChatMessage::class,
        WalletTransaction::class,
        ClaimedMilestone::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChamakDatabase : RoomDatabase() {
    abstract fun chamakDao(): ChamakDao

    companion object {
        @Volatile
        private var INSTANCE: ChamakDatabase? = null

        fun getInstance(context: Context): ChamakDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChamakDatabase::class.java,
                    "chamak_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
