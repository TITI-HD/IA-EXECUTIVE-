package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timeline_items")
data class TimelineItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "MEETING", "INSIGHT", "WARNING"
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionText: String? = null
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String, // "USER", "MODEL"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
