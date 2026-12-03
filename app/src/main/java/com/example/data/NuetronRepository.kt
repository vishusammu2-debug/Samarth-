package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class NuetronRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must sign in with Google before accessing NUETRON cloud data.")

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch." }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    snap.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfile(userId: String, displayName: String, email: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val initial = UserProfile(
                    userId = uid,
                    displayName = displayName.ifBlank { "NUETRON Explorer" },
                    email = email,
                    preferredLanguageCode = "en",
                    autoDetectLanguage = true,
                    voiceGender = "FEMALE",
                    wakePhraseEnabled = false,
                    premiumStatus = "FREE",
                    ageConfirmed = true,
                    guardianConsentConfirmed = false,
                    voluntaryInfoConsent = false,
                    voluntaryInfoSummary = ""
                )
                docRef.set(initial.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(
        userId: String,
        updates: Map<String, Any>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeUpdates = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMessages(userId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val colPath = "users/$uid/messages"
        emitAll(
            db.collection("users").document(uid).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(60)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, colPath)
                    }
                    throw error
                }
        )
    }

    suspend fun saveMessage(
        userId: String,
        role: String,
        text: String,
        languageCode: String,
        mode: AssistantMode
    ): Result<Unit> {
        val colPath = "users/$userId/messages"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val trimmed = text.trim().take(12000)
            require(trimmed.isNotEmpty()) { "Message cannot be empty." }
            val payload = mapOf(
                "userId" to uid,
                "role" to if (role == "MODEL") "MODEL" else "USER",
                "text" to trimmed,
                "languageCode" to languageCode.take(16).ifBlank { "en" },
                "mode" to mode.name,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("messages").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colPath)
            Result.failure(e)
        }
    }

    suspend fun clearConversationHistory(userId: String): Result<Unit> {
        val colPath = "users/$userId/messages"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docs = db.collection("users").document(uid).collection("messages").get().await()
            for (doc in docs.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, colPath)
            Result.failure(e)
        }
    }

    fun observeReminders(userId: String): Flow<List<AssistantReminder>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val colPath = "users/$uid/reminders"
        emitAll(
            db.collection("users").document(uid).collection("reminders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AssistantReminder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, colPath)
                    }
                    throw error
                }
        )
    }

    suspend fun addReminder(userId: String, title: String, scheduleText: String): Result<Unit> {
        val colPath = "users/$userId/reminders"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTitle = title.trim().take(200)
            require(safeTitle.isNotEmpty()) { "Reminder title cannot be empty." }
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "scheduleText" to scheduleText.trim().take(100),
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("reminders").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colPath)
            Result.failure(e)
        }
    }

    suspend fun toggleReminder(userId: String, reminderId: String, completed: Boolean): Result<Unit> {
        val docPath = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("reminders").document(reminderId)
                .update(mapOf("completed" to completed, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteReminder(userId: String, reminderId: String): Result<Unit> {
        val docPath = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("reminders").document(reminderId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observePaperTrades(userId: String): Flow<List<PaperTrade>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val colPath = "users/$uid/paperTrades"
        emitAll(
            db.collection("users").document(uid).collection("paperTrades")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PaperTrade::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, colPath)
                    }
                    throw error
                }
        )
    }

    suspend fun addPaperTrade(
        userId: String,
        symbol: String,
        side: String,
        quantity: Double,
        entryPriceUsd: Double,
        note: String
    ): Result<Unit> {
        val colPath = "users/$userId/paperTrades"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(quantity > 0.0 && entryPriceUsd > 0.0) { "Quantity and price must be positive." }
            val payload = mapOf(
                "userId" to uid,
                "symbol" to symbol.trim().uppercase().take(16),
                "side" to if (side == "SELL") "SELL" else "BUY",
                "quantity" to quantity,
                "entryPriceUsd" to entryPriceUsd,
                "note" to note.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("paperTrades").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colPath)
            Result.failure(e)
        }
    }

    fun observeTransactions(userId: String): Flow<List<PaymentTransaction>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val colPath = "users/$uid/transactions"
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PaymentTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, colPath)
                    }
                    throw error
                }
        )
    }

    suspend fun recordSandboxTransaction(
        userId: String,
        txType: String,
        amountInr: Double,
        upiApp: String,
        note: String
    ): Result<String> {
        val colPath = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val referenceId = "NTR-${UUID.randomUUID().toString().take(12).uppercase()}"
            val docRef = db.collection("users").document(uid).collection("transactions").document(referenceId)
            val payload = mapOf(
                "userId" to uid,
                "referenceId" to referenceId,
                "txType" to if (txType == "UPI_QR_SANDBOX") "UPI_QR_SANDBOX" else "UPI_SANDBOX_INTENT",
                "amountInr" to amountInr,
                "status" to "PENDING_SERVER_VERIFICATION",
                "upiApp" to upiApp.take(80).ifBlank { "UPI Intent" },
                "note" to note.take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(referenceId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, colPath)
            Result.failure(e)
        }
    }

    suspend fun updateTransactionStatus(
        userId: String,
        referenceId: String,
        status: String,
        note: String
    ): Result<Unit> {
        val docPath = "users/$userId/transactions/$referenceId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeStatus = when (status) {
                "CANCELLED", "FAILED" -> status
                else -> "PENDING_SERVER_VERIFICATION"
            }
            db.collection("users").document(uid).collection("transactions").document(referenceId)
                .update(
                    mapOf(
                        "status" to safeStatus,
                        "note" to note.take(300),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(userId: String): Result<Unit> {
        val userPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userDoc = db.collection("users").document(uid)
            for (sub in listOf("messages", "reminders", "paperTrades", "transactions")) {
                val snap = userDoc.collection(sub).get().await()
                for (doc in snap.documents) {
                    doc.reference.delete().await()
                }
            }
            userDoc.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, userPath)
            Result.failure(e)
        }
    }
}
