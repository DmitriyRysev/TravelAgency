package com.example.travelagency.data.repository

import com.example.travelagency.data.dao.CommentDao
import com.example.travelagency.data.entity.Comment
import kotlinx.coroutines.flow.Flow

class CommentRepository(private val commentDao: CommentDao) {
    val allComments: Flow<List<Comment>> = commentDao.getAllComments()

    suspend fun insertComments(comments: List<Comment>) {
        commentDao.insertComments(comments)
    }

    suspend fun clearComments() {
        commentDao.deleteAllComments()
    }
}