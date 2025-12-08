package com.example.travelagency.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.travelagency.data.dao.CommentDao
import com.example.travelagency.data.dao.TravelAgencyDao
import com.example.travelagency.data.dao.PlaceDao
import com.example.travelagency.data.entity.Comment
import com.example.travelagency.data.entity.TravelAgency
import com.example.travelagency.data.entity.Place

@Database(
    entities = [TravelAgency::class, Comment::class, Place::class], // <-- добавили Place
    version = 3, // увеличили версию на 1 (было 2)
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun travelAgencyDao(): TravelAgencyDao
    abstract fun commentDao(): CommentDao
    abstract fun placeDao(): PlaceDao // новый DAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "travel_agency_database"
                ).fallbackToDestructiveMigration().build() // оставляем для лабы
                INSTANCE = instance
                instance
            }
        }
    }
}
