package com.example.travelagency.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Сущность для сохранения отмеченных мест на карте
@Entity(tableName = "places")
data class Place(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val name: String,
    val description: String? = null,
    val latitude: Double,
    val longitude: Double,
    val createdAt: Long = System.currentTimeMillis()
)
