package com.qorva.zeno.data.repository

import com.qorva.zeno.ai.AiProvider
import com.qorva.zeno.ai.ChatMessage
import com.qorva.zeno.data.local.ChatDao
import com.qorva.zeno.data.local.ChatMessageEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ChatRepository @Inject constructor(
    private val chatDao: ChatDao,
    private val aiProvider: AiProvider
) {
    fun observeMessages(): Flow<List<ChatMessage>> {
        return chatDao.observeMessages().map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun sendUserMessage(text: String): Result<String> {
        val now = System.currentTimeMillis()
        chatDao.insert(
            ChatMessageEntity(
                role = "user",
                content = text,
                timestamp = now
            )
        )
        val history = chatDao.observeMessages().map { list -> list.map { it.toDomain() } }
        // For Phase 1 we attempt provider call (will fail gracefully)
        return try {
            val result = aiProvider.sendMessage(listOf(ChatMessage("tmp", "user", text, now)))
            result.onSuccess { reply ->
                chatDao.insert(
                    ChatMessageEntity(
                        role = "assistant",
                        content = reply,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }.onFailure { e ->
                chatDao.insert(
                    ChatMessageEntity(
                        role = "system",
                        content = "Assistant unavailable: ${e.message ?: "Unknown error"}",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
            result
        } catch (t: Throwable) {
            val msg = "Assistant unavailable: ${t.message ?: "Unknown error"}"
            chatDao.insert(ChatMessageEntity(role = "system", content = msg, timestamp = System.currentTimeMillis()))
            Result.failure(t)
        }
    }

    suspend fun clearChat() {
        chatDao.clearAll()
    }

    private fun ChatMessageEntity.toDomain(): ChatMessage =
        ChatMessage(
            id = id.toString(),
            role = role,
            content = content,
            timestamp = timestamp
        )
}
