package com.example.travelagency.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.travelagency.data.dao.CommentDao
import com.example.travelagency.data.dao.TravelAgencyDao
import com.example.travelagency.data.entity.Comment
import com.example.travelagency.data.entity.TravelAgency

@Database(
    entities = [TravelAgency::class, Comment::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // todo Архитектурные компоненты: Database
    abstract fun travelAgencyDao(): TravelAgencyDao
    abstract fun commentDao(): CommentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "travel_agency_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}