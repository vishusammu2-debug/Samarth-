package com.example.data

import android.util.Log
import com.example.core.NuetronLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

class GeminiAssistantRepository {

    private val model by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    fun streamAssistantReply(
        userPrompt: String,
        recentHistory: List<ChatMessage>,
        selectedLanguage: NuetronLanguage,
        autoDetectLanguage: Boolean,
        mode: AssistantMode
    ): Flow<String> = flow {
        val systemInstruction = buildString {
            appendLine("You are NUETRON, a royal luxury futuristic AI assistant.")
            appendLine("Active capability mode: ${mode.label}.")
            if (autoDetectLanguage) {
                appendLine(
                    "Detect the user's language (including mixed-language Indian conversations such as Kanglish, Hinglish, or regional dialects). " +
                        "If unclear, fallback to ${selectedLanguage.englishName} (${selectedLanguage.nativeName}). ${selectedLanguage.promptDirective}"
                )
            } else {
                appendLine("Language requirement: ${selectedLanguage.promptDirective}")
            }
            when (mode) {
                AssistantMode.CALCULATE -> appendLine("Provide exact step-by-step calculations and final answer clearly.")
                AssistantMode.TRANSLATE -> appendLine("Provide accurate natural translation with script and pronunciation aid when helpful.")
                AssistantMode.SUMMARIZE -> appendLine("Summarize concisely into key structured takeaways.")
                AssistantMode.STUDY -> appendLine("Explain conceptually like an expert tutor with examples and a quick check question.")
                AssistantMode.SEARCH -> appendLine("Answer factually, clearly note if live external web verification is required for real-time post-cutoff events.")
                AssistantMode.REMINDER -> appendLine("Extract reminder title and time clearly in plain text.")
                AssistantMode.CHAT -> appendLine("Be helpful, concise, accurate, and respectful.")
            }
            appendLine("Never invent wallet balances, financial profits, or unverified payment states.")
        }

        val chatHistory = buildList {
            add(content("user") { text(systemInstruction) })
            add(content("model") { text("Understood. NUETRON Neural Core ready.") })
            for (msg in recentHistory.takeLast(8)) {
                val role = if (msg.role == "MODEL") "model" else "user"
                add(content(role) { text(msg.text) })
            }
        }

        val chat = model.startChat(history = chatHistory)
        val accumulated = StringBuilder()

        try {
            withTimeout(60_000L) {
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("NUETRON received an empty response from Gemini.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini request timed out", e)
            throw IllegalStateException("NUETRON neural link timed out after 60 seconds. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini streaming failed", e)
            throw e
        }
    }

    private companion object {
        const val TAG = "GeminiAssistantRepo"
    }
}
