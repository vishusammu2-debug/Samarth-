package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class CoreState(val label: String) {
    IDLE("CORE READY"),
    LISTENING("LISTENING"),
    THINKING("NEURAL PROCESSING"),
    SPEAKING("SPEAKING"),
    SLEEPING("STANDBY"),
    ERROR("ALERT")
}

enum class AssistantMode(val label: String) {
    CHAT("Chat"),
    SEARCH("Search"),
    TRANSLATE("Translate"),
    SUMMARIZE("Summarize"),
    STUDY("Study"),
    CALCULATE("Calc"),
    REMINDER("Remind")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "NUETRON Explorer",
    val email: String = "",
    val preferredLanguageCode: String = "en",
    val autoDetectLanguage: Boolean = true,
    val voiceGender: String = "FEMALE",
    val wakePhraseEnabled: Boolean = false,
    val premiumStatus: String = "FREE",
    val ageConfirmed: Boolean = true,
    val guardianConsentConfirmed: Boolean = false,
    val voluntaryInfoConsent: Boolean = false,
    val voluntaryInfoSummary: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "userId" to userId,
            "displayName" to displayName.take(80).ifBlank { "NUETRON Explorer" },
            "email" to email.take(160).ifBlank { null },
            "preferredLanguageCode" to preferredLanguageCode,
            "autoDetectLanguage" to autoDetectLanguage,
            "voiceGender" to if (voiceGender == "MALE") "MALE" else "FEMALE",
            "wakePhraseEnabled" to wakePhraseEnabled,
            "premiumStatus" to if (premiumStatus == "SANDBOX_PENDING_VERIFICATION") {
                "SANDBOX_PENDING_VERIFICATION"
            } else {
                "FREE"
            },
            "ageConfirmed" to ageConfirmed,
            "guardianConsentConfirmed" to guardianConsentConfirmed,
            "voluntaryInfoConsent" to voluntaryInfoConsent,
            "voluntaryInfoSummary" to voluntaryInfoSummary.take(500).ifBlank { null },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "USER",
    val text: String = "",
    val languageCode: String = "en",
    val mode: String = AssistantMode.CHAT.name,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssistantReminder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val scheduleText: String = "",
    val completed: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaperTrade(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val side: String = "BUY",
    val quantity: Double = 0.0,
    val entryPriceUsd: Double = 0.0,
    val note: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val referenceId: String = "",
    val txType: String = "UPI_SANDBOX_INTENT",
    val amountInr: Double = 0.0,
    val status: String = "PENDING_SERVER_VERIFICATION",
    val upiApp: String = "",
    val note: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class MarketAsset(
    val id: String,
    val symbol: String,
    val name: String,
    val currentPriceUsd: Double,
    val change24hPercent: Double,
    val high24hUsd: Double,
    val low24hUsd: Double,
    val sparkline: List<Double>,
    val fetchedAtMillis: Long
)

data class UpiAppInfo(
    val packageName: String,
    val displayName: String,
    val installed: Boolean
)
