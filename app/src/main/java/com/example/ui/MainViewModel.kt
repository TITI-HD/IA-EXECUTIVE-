package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.local.ChatMessage
import com.example.data.local.ChatMessageDao
import com.example.data.local.TimelineDao
import com.example.data.local.TimelineItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val timelineDao: TimelineDao,
    private val chatDao: ChatMessageDao,
    private val aiRepository: AiRepository
) : ViewModel() {

    val timelineItems: StateFlow<List<TimelineItem>> = timelineDao.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = chatDao.getMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Initialize with some fake data if empty
        viewModelScope.launch {
            if (timelineItems.value.isEmpty()) {
                generateInitialInsights()
            }
        }
    }

    private suspend fun generateInitialInsights() {
        timelineDao.insertItem(
            TimelineItem(
                type = "WARNING",
                title = "Alerte Budget API",
                description = "Au rythme actuel, les charges d'API vont dépasser le budget de 15%.",
                actionText = "Réduire la fréquence"
            )
        )
        timelineDao.insertItem(
            TimelineItem(
                type = "MEETING",
                title = "Point Strat - 14h00",
                description = "Réunion avec Paul. Voici les 3 derniers emails échangés. Départs conseillé à 13h45 (Trafic).",
                actionText = "Voir le Briefing"
            )
        )
    }

    fun requestProactiveInsight() {
        viewModelScope.launch {
            val insight = aiRepository.getProactiveInsight()
            if (insight.isNotBlank()) {
                timelineDao.insertItem(
                    TimelineItem(
                        type = "INSIGHT",
                        title = "Aperçu IA",
                        description = insight
                    )
                )
            }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            // Save user message
            chatDao.insertMessage(ChatMessage(role = "USER", text = text))
            
            // Build history bounds
            val history = chatMessages.value.takeLast(10).map { Pair(it.role, it.text) }
            
            // Get AI Response
            val responseText = aiRepository.sendMessage(history, text)
            
            // Save model message
            chatDao.insertMessage(ChatMessage(role = "MODEL", text = responseText))
        }
    }
}
