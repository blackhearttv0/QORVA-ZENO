package com.qorva.zeno.ai

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Placeholder Gemini provider architecture.
 * NOTE: Real Gemini API integration is not implemented in Phase 1.
 * API key must be provided securely by user configuration; never hardcode keys.
 */
@Singleton
class GeminiAiProvider @Inject constructor() : AiProvider {

    override suspend fun sendMessage(messages: List<ChatMessage>): Result<String> {
        return Result.failure(
            IllegalStateException(
                "Gemini integration is not configured in Phase 1. Set API key in Settings and complete integration in a later phase."
            )
        )
    }
}
