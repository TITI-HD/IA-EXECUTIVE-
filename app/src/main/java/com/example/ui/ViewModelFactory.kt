package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ai.AiRepository
import com.example.data.local.AppDatabase

class ViewModelFactory(private val database: AppDatabase) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(
                database.timelineDao(),
                database.chatMessageDao(),
                AiRepository()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
