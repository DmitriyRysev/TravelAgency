package com.example.travelagency.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey
    val id: Long,
    val postId: Long,
    val name: String,
    val email: String,
    val body: String
)