package com.example.travelagency.data.dao

import androidx.room.*
import com.example.travelagency.data.entity.Place
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {

    // Возвращаем поток списка мест (удобно подписываться и рендерить)
    @Query("SELECT * FROM places ORDER BY createdAt DESC")
    fun getAllFlow(): Flow<List<Place>>

    @Query("SELECT * FROM places WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Place?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(place: Place): Long

    @Update
    suspend fun update(place: Place)

    @Delete
    suspend fun delete(place: Place)
}
