package com.example.data.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiRepository {
    
    suspend fun getProactiveInsight(): String = withContext(Dispatchers.IO) {
        val prompt = "Tu es un Executive Assistant IA de haut niveau. Fournis un seul aperçu proactif ou un conseil d'anti-surcharge d'une phrase pour la journée de l'utilisateur."
        callGemini(prompt)
    }
    
    suspend fun sendMessage(history: List<Pair<String, String>>, userMessage: String): String = withContext(Dispatchers.IO) {
        val systemInstruction = "Tu es un Executive Assistant IA spécialisé pour les entrepreneurs et cadres. Tu agis comme un directeur financier virtuel, directeur de cabinet et anticipateur de besoin. Tu réponds de manière concise, précise, proactive, et exécutive."
        
        val contents = mutableListOf<Content>()
        for (msg in history) {
            val roleName = if (msg.first == "USER") "user" else "model"
            // We simulate roles by prefixing since simple Content object in API expects valid struct 
            // but we'll just format it in the prompt for simplicity if standard Content doesn't support role field here
            contents.add(Content(listOf(Part(text = "${msg.first}: ${msg.second}"))))
        }
        contents.add(Content(listOf(Part(text = "USER: $userMessage"))))
        
        try {
            val request = GenerateContentRequest(
                contents = contents,
                systemInstruction = Content(listOf(Part(text = systemInstruction)))
            )
            val response = RetrofitClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Je n'ai pas pu générer de réponse."
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }
    
    private suspend fun callGemini(prompt: String): String {
        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt))))
            )
            val response = RetrofitClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            return response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        } catch (e: Exception) {
            return "Connexion au modèle échouée."
        }
    }
}
