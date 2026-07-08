package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_histories")
data class ChatHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val movieId: String,
    val sender: String, // "user" or "gemini"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
