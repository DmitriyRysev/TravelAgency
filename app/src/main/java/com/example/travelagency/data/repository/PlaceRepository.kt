package com.example.travelagency.data.repository

import android.content.Context
import com.example.travelagency.data.database.AppDatabase
import com.example.travelagency.data.entity.Place
import kotlinx.coroutines.flow.Flow

// Простой репозиторий без DI — использует AppDatabase.getInstance(context)
class PlaceRepository private constructor(private val db: AppDatabase) {

    private val dao = db.placeDao()

    fun getAllFlow(): Flow<List<Place>> = dao.getAllFlow()

    suspend fun insert(place: Place): Long = dao.insert(place)

    suspend fun update(place: Place) = dao.update(place)

    suspend fun delete(place: Place) = dao.delete(place)

    suspend fun getById(id: Long): Place? = dao.getById(id)

    companion object {
        @Volatile
        private var INSTANCE: PlaceRepository? = null

        fun getInstance(context: Context): PlaceRepository {
            return INSTANCE ?: synchronized(this) {
                val inst = PlaceRepository(AppDatabase.getInstance(context))
                INSTANCE = inst
                inst
            }
        }
    }
}
