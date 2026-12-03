package com.example.ui

import android.content.Context
import android.util.Log
import android.view.KeyEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.DeviceControlHelper
import com.example.core.NuetronLanguage
import com.example.core.NuetronLanguages
import com.example.data.AssistantMode
import com.example.data.AssistantReminder
import com.example.data.ChatMessage
import com.example.data.CoreState
import com.example.data.GeminiAssistantRepository
import com.example.data.MarketAsset
import com.example.data.MarketDataRepository
import com.example.data.NuetronRepository
import com.example.data.PaperTrade
import com.example.data.PaymentTransaction
import com.example.data.UpiAppInfo
import com.example.data.UserProfile
import com.example.service.NuetronAccessibilityService
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class NuetronTab(val label: String) {
    AI("AI"),
    REWARDS("Rewards"),
    TRADE("Trade"),
    REELS("Reels"),
    PREMIUM("Premium")
}

enum class NuetronSubScreen {
    NONE,
    SETTINGS,
    PROFILE
}

class NuetronViewModel(
    private val repository: NuetronRepository,
    private val geminiRepo: GeminiAssistantRepository,
    private val marketRepo: MarketDataRepository,
    private val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Profile observe error", fsError ?: error)
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val messagesState: StateFlow<UiState<List<ChatMessage>>> = repository.observeMessages(currentUserId)
        .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Messages observe error", fsError ?: error)
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load conversation"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val remindersState: StateFlow<UiState<List<AssistantReminder>>> = repository.observeReminders(currentUserId)
        .map<List<AssistantReminder>, UiState<List<AssistantReminder>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load reminders"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val paperTradesState: StateFlow<UiState<List<PaperTrade>>> = repository.observePaperTrades(currentUserId)
        .map<List<PaperTrade>, UiState<List<PaperTrade>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load paper trades"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val transactionsState: StateFlow<UiState<List<PaymentTransaction>>> = repository.observeTransactions(currentUserId)
        .map<List<PaymentTransaction>, UiState<List<PaymentTransaction>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to load transactions"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _selectedTab = MutableStateFlow(NuetronTab.AI)
    val selectedTab: StateFlow<NuetronTab> = _selectedTab.asStateFlow()

    private val _subScreen = MutableStateFlow(NuetronSubScreen.NONE)
    val subScreen: StateFlow<NuetronSubScreen> = _subScreen.asStateFlow()

    private val _coreState = MutableStateFlow(CoreState.IDLE)
    val coreState: StateFlow<CoreState> = _coreState.asStateFlow()

    private val _selectedMode = MutableStateFlow(AssistantMode.CHAT)
    val selectedMode: StateFlow<AssistantMode> = _selectedMode.asStateFlow()

    private val _streamingText = MutableStateFlow<String?>(null)
    val streamingText: StateFlow<String?> = _streamingText.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _actionBanner = MutableStateFlow<String?>(null)
    val actionBanner: StateFlow<String?> = _actionBanner.asStateFlow()

    private val _pendingCall = MutableStateFlow<DeviceControlHelper.PendingCallAction?>(null)
    val pendingCall: StateFlow<DeviceControlHelper.PendingCallAction?> = _pendingCall.asStateFlow()

    private val _marketState = MutableStateFlow<UiState<List<MarketAsset>>>(UiState.Loading)
    val marketState: StateFlow<UiState<List<MarketAsset>>> = _marketState.asStateFlow()

    private val _upiApps = MutableStateFlow<List<UpiAppInfo>>(emptyList())
    val upiApps: StateFlow<List<UpiAppInfo>> = _upiApps.asStateFlow()

    private var activeAiJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureProfile(currentUserId, initialDisplayName, initialEmail)
                .onFailure { _actionBanner.value = "Cloud profile sync issue: ${it.localizedMessage}" }
        }
        refreshMarkets()
    }

    fun selectTab(tab: NuetronTab) {
        _subScreen.value = NuetronSubScreen.NONE
        _selectedTab.value = tab
    }

    fun openSubScreen(screen: NuetronSubScreen) {
        _subScreen.value = screen
    }

    fun setMode(mode: AssistantMode) {
        _selectedMode.value = mode
    }

    fun setCoreState(state: CoreState) {
        _coreState.value = state
    }

    fun dismissBanner() {
        _actionBanner.value = null
    }

    fun clearAiError() {
        _aiError.value = null
        if (_coreState.value == CoreState.ERROR) {
            _coreState.value = CoreState.IDLE
        }
    }

    fun dismissPendingCall() {
        _pendingCall.value = null
    }

    fun confirmPendingCall(context: Context) {
        val call = _pendingCall.value ?: return
        _pendingCall.value = null
        val opened = DeviceControlHelper.openDialerWithNumber(context, call.phoneNumber)
        _actionBanner.value = if (opened) {
            "Opened phone dialer for ${call.phoneNumber}."
        } else {
            "Unable to open phone dialer on this device."
        }
    }

    fun refreshUpiApps(context: Context) {
        _upiApps.value = DeviceControlHelper.detectUpiApps(context)
    }

    fun refreshMarkets() {
        viewModelScope.launch {
            _marketState.value = UiState.Loading
            marketRepo.fetchEducationalMarketQuotes()
                .onSuccess { assets -> _marketState.value = UiState.Success(assets) }
                .onFailure { err ->
                    _marketState.value = UiState.Error(
                        err.localizedMessage ?: "Unable to fetch live market quotes. Check internet connection."
                    )
                }
        }
    }

    fun sendPrompt(
        context: Context,
        rawText: String,
        onSpeakResponse: (String, NuetronLanguage) -> Unit
    ) {
        val cleaned = rawText.trim()
        if (cleaned.isEmpty()) return

        val profile = (profileState.value as? UiState.Success)?.data
        val activeLang = NuetronLanguages.byCode(profile?.preferredLanguageCode ?: "en")
        val autoDetect = profile?.autoDetectLanguage ?: true
        val mode = _selectedMode.value

        val strippedWake = if (cleaned.lowercase().startsWith("hey nuetron")) {
            cleaned.substring("hey nuetron".length).trim(',', ' ', ':')
        } else {
            cleaned
        }

        val promptToRun = strippedWake.ifBlank { "Hello NUETRON, I am ready." }

        // Check supported Android device automation voice/text commands first
        val commandHandled = tryHandleDeviceCommand(context, promptToRun)
        if (commandHandled != null) {
            viewModelScope.launch {
                repository.saveMessage(currentUserId, "USER", promptToRun, activeLang.code, mode)
                repository.saveMessage(currentUserId, "MODEL", commandHandled, activeLang.code, mode)
                _actionBanner.value = commandHandled
                onSpeakResponse(commandHandled, activeLang)
            }
            return
        }

        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            _aiError.value = null
            _coreState.value = CoreState.THINKING
            _streamingText.value = ""

            repository.saveMessage(currentUserId, "USER", promptToRun, activeLang.code, mode)

            val history = (messagesState.value as? UiState.Success)?.data.orEmpty()
            var finalReply = ""

            try {
                geminiRepo.streamAssistantReply(
                    userPrompt = promptToRun,
                    recentHistory = history,
                    selectedLanguage = activeLang,
                    autoDetectLanguage = autoDetect,
                    mode = mode
                ).collect { partial ->
                    finalReply = partial
                    _streamingText.value = partial
                }

                _streamingText.value = null
                if (finalReply.isNotBlank()) {
                    repository.saveMessage(currentUserId, "MODEL", finalReply, activeLang.code, mode)
                    if (mode == AssistantMode.REMINDER) {
                        repository.addReminder(
                            userId = currentUserId,
                            title = promptToRun.take(160),
                            scheduleText = "Saved from NUETRON Assistant"
                        )
                    }
                    _coreState.value = CoreState.SPEAKING
                    onSpeakResponse(finalReply, activeLang)
                } else {
                    _coreState.value = CoreState.ERROR
                    _aiError.value = "NUETRON received an empty response."
                }
            } catch (e: CancellationException) {
                _streamingText.value = null
                throw e
            } catch (e: Exception) {
                _streamingText.value = null
                _coreState.value = CoreState.ERROR
                _aiError.value = e.localizedMessage ?: "NUETRON AI request failed."
            }
        }
    }

    private fun tryHandleDeviceCommand(context: Context, input: String): String? {
        val lower = input.lowercase().trim()
        return when {
            lower == "open settings" || lower == "launch settings" -> {
                DeviceControlHelper.openSystemSettings(context)
                "Opening Android Settings."
            }
            "wifi setting" in lower || "open wifi" in lower -> {
                DeviceControlHelper.openSystemSettings(context, "wifi")
                "Opening Wi-Fi Settings."
            }
            "bluetooth setting" in lower || "open bluetooth" in lower -> {
                DeviceControlHelper.openSystemSettings(context, "bluetooth")
                "Opening Bluetooth Settings."
            }
            lower.startsWith("open youtube") || lower.startsWith("search youtube ") -> {
                val query = lower.removePrefix("search youtube").removePrefix("open youtube").trim()
                if (query.isEmpty()) {
                    if (!DeviceControlHelper.launchKnownApp(context, "youtube")) {
                        DeviceControlHelper.openYouTubeSearch(context, "NUETRON AI")
                    }
                    "Opening YouTube."
                } else {
                    DeviceControlHelper.openYouTubeSearch(context, query)
                    "Searching YouTube for \"$query\"."
                }
            }
            lower.startsWith("open ") -> {
                val target = lower.removePrefix("open ").trim()
                if (DeviceControlHelper.launchKnownApp(context, target)) {
                    "Launching $target."
                } else {
                    null
                }
            }
            lower == "scroll down" -> {
                if (NuetronAccessibilityService.scroll(down = true)) {
                    "Scrolled down."
                } else {
                    "Accessibility permission is not enabled yet. Enable NUETRON Voice Scroll in Settings to allow scrolling."
                }
            }
            lower == "scroll up" -> {
                if (NuetronAccessibilityService.scroll(down = false)) {
                    "Scrolled up."
                } else {
                    "Accessibility permission is not enabled yet. Enable NUETRON Voice Scroll in Settings to allow scrolling."
                }
            }
            lower == "go back" || lower == "navigate back" -> {
                if (NuetronAccessibilityService.back()) {
                    "Navigated back."
                } else {
                    "Accessibility permission is required for system Back gesture."
                }
            }
            lower == "play music" || lower == "pause music" || lower == "play media" -> {
                DeviceControlHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                "Sent play/pause media command."
            }
            lower == "next song" || lower == "next track" -> {
                DeviceControlHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
                "Skipped to next media track."
            }
            lower == "previous song" || lower == "previous track" -> {
                DeviceControlHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                "Returned to previous media track."
            }
            lower.startsWith("call ") -> {
                val digits = lower.removePrefix("call ").filter { it.isDigit() || it == '+' }
                if (digits.length >= 3) {
                    _pendingCall.value = DeviceControlHelper.PendingCallAction(digits, digits)
                    "Confirmation required before dialing $digits."
                } else {
                    "Please provide a valid phone number after 'call'."
                }
            }
            else -> null
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearConversationHistory(currentUserId)
                .onSuccess { _actionBanner.value = "Conversation history cleared." }
                .onFailure { _actionBanner.value = "Failed to clear history: ${it.localizedMessage}" }
        }
    }

    fun addReminder(title: String, scheduleText: String) {
        viewModelScope.launch {
            repository.addReminder(currentUserId, title, scheduleText)
                .onSuccess { _actionBanner.value = "Reminder saved." }
                .onFailure { _actionBanner.value = "Could not save reminder: ${it.localizedMessage}" }
        }
    }

    fun toggleReminder(reminderId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleReminder(currentUserId, reminderId, completed)
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            repository.deleteReminder(currentUserId, reminderId)
        }
    }

    fun updateLanguage(code: String, autoDetect: Boolean) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "preferredLanguageCode" to code,
                    "autoDetectLanguage" to autoDetect
                )
            ).onSuccess {
                val lang = NuetronLanguages.byCode(code)
                _actionBanner.value = "Language updated to ${lang.englishName} (${lang.nativeName})."
            }.onFailure {
                _actionBanner.value = "Language save failed: ${it.localizedMessage}"
            }
        }
    }

    fun updateVoiceSettings(voiceGender: String, wakePhraseEnabled: Boolean) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "voiceGender" to if (voiceGender == "MALE") "MALE" else "FEMALE",
                    "wakePhraseEnabled" to wakePhraseEnabled
                )
            ).onSuccess {
                _actionBanner.value = "Voice preferences saved."
            }
        }
    }

    fun updateAgeAndGuardianConsent(ageConfirmed: Boolean, guardianConsent: Boolean) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "ageConfirmed" to ageConfirmed,
                    "guardianConsentConfirmed" to guardianConsent
                )
            ).onSuccess {
                _actionBanner.value = "Compliance preferences updated."
            }
        }
    }

    fun updateVoluntaryInfo(consent: Boolean, summary: String) {
        viewModelScope.launch {
            val updates = mutableMapOf<String, Any>(
                "voluntaryInfoConsent" to consent
            )
            if (consent && summary.isNotBlank()) {
                updates["voluntaryInfoSummary"] = summary.trim().take(500)
            } else if (!consent) {
                updates["voluntaryInfoSummary"] = ""
            }
            repository.updateProfileFields(currentUserId, updates)
                .onSuccess {
                    _actionBanner.value = if (consent) {
                        "Voluntary research preferences saved."
                    } else {
                        "Voluntary consent withdrawn and summary cleared."
                    }
                }
        }
    }

    fun placePaperTrade(asset: MarketAsset, side: String, quantity: Double) {
        viewModelScope.launch {
            repository.addPaperTrade(
                userId = currentUserId,
                symbol = asset.symbol,
                side = side,
                quantity = quantity,
                entryPriceUsd = asset.currentPriceUsd,
                note = "Educational paper trade at CoinGecko quote"
            ).onSuccess {
                _actionBanner.value = "Paper $side ${quantity} ${asset.symbol} recorded."
            }.onFailure {
                _actionBanner.value = "Paper trade error: ${it.localizedMessage}"
            }
        }
    }

    fun startSandboxUpiPayment(
        context: Context,
        appName: String,
        packageName: String?,
        amountInr: Double,
        txType: String
    ) {
        viewModelScope.launch {
            val res = repository.recordSandboxTransaction(
                userId = currentUserId,
                txType = txType,
                amountInr = amountInr,
                upiApp = appName,
                note = "Sandbox checkout initiated. Awaiting backend gateway webhook verification."
            )
            res.onSuccess { refId ->
                val uri = DeviceControlHelper.buildSandboxUpiUri(
                    payeeVpa = "nuetron.sandbox@upi",
                    payeeName = "NUETRON Sandbox",
                    amountInr = String.format(java.util.Locale.US, "%.2f", amountInr),
                    txRef = refId,
                    note = "NUETRON 6M Sandbox Plan ($refId)"
                )
                if (txType == "UPI_SANDBOX_INTENT") {
                    val launched = DeviceControlHelper.launchUpiAppIntent(context, uri, packageName)
                    if (!launched) {
                        repository.updateTransactionStatus(
                            currentUserId,
                            refId,
                            "FAILED",
                            "No compatible UPI app could handle intent on this device."
                        )
                        _actionBanner.value = "No installed UPI app handled $appName. Transaction marked FAILED."
                    } else {
                        _actionBanner.value =
                            "Launched $appName (Ref: $refId). Membership stays locked until server webhook verifies payment."
                    }
                } else {
                    _actionBanner.value =
                        "Generated sandbox UPI QR reference $refId. Requires merchant backend verification."
                }
            }.onFailure { err ->
                _actionBanner.value = "Payment initiation failed: ${err.localizedMessage}"
            }
        }
    }

    fun cancelOrFailTransaction(referenceId: String, status: String) {
        viewModelScope.launch {
            repository.updateTransactionStatus(
                userId = currentUserId,
                referenceId = referenceId,
                status = status,
                note = "Updated by user action ($status)."
            )
        }
    }

    fun deleteAllUserData(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAccountData(currentUserId)
                .onSuccess { onDeleted() }
                .onFailure {
                    _actionBanner.value = "Data deletion failed: ${it.localizedMessage}"
                }
        }
    }

    private companion object {
        const val TAG = "NuetronVM"
    }
}
