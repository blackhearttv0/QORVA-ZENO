package com.qorva.zeno.ai

sealed class AiConfigState {
    data object NotConfigured : AiConfigState()
    data object Ready : AiConfigState()
}

data class ChatMessage(
    val id: String,
    val role: String, // "user" | "assistant" | "system"
    val content: String,
    val timestamp: Long
)

interface AiProvider {
    suspend fun sendMessage(messages: List<ChatMessage>): Result<String>
}
