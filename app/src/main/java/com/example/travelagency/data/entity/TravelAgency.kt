package com.example.travelagency.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// todo Room преобразует Kotlin класс в таблицу SQLite. Аннотации определяют структуру БД.
@Entity(tableName = "travel_agencies") // Аннотация Room - создает таблицу в БД
data class TravelAgency(
    @PrimaryKey(autoGenerate = true)    // Автоматическая генерация ID
    val id: Long = 0,                   // Первичный ключ
    val name: String,                   // Поля сущности соответствуют колонкам БД
    val address: String,
    val phone: String,
    val email: String,
    val specialization: String,
    val rating: Float
)