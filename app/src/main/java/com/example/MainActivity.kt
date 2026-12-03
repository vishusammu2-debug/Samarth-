package com.example

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.DeviceControlHelper
import com.example.core.NuetronLanguage
import com.example.core.NuetronLanguages
import com.example.core.configureAppCheck
import com.example.data.CoreState
import com.example.data.GeminiAssistantRepository
import com.example.data.MarketDataRepository
import com.example.data.NuetronRepository
import com.example.ui.NuetronSubScreen
import com.example.ui.NuetronTab
import com.example.ui.NuetronViewModel
import com.example.ui.UiState
import com.example.ui.components.DraggableFloatingCoreBubble
import com.example.ui.screens.AiHomeScreen
import com.example.ui.screens.NuetronAuthScreen
import com.example.ui.screens.PremiumUpiScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsMediaScreen
import com.example.ui.screens.RewardsWalletScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TradeScreen
import com.example.ui.screens.signOutFromNuetron
import com.example.ui.theme.NuetronBackground
import com.example.ui.theme.NuetronElectricBlue
import com.example.ui.theme.NuetronIcyCyan
import com.example.ui.theme.NuetronMidnightNavy
import com.example.ui.theme.NuetronMutedSilver
import com.example.ui.theme.NuetronSilver
import com.example.ui.theme.NuetronTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check before any Compose UI, ViewModel, or Firebase call.
        configureAppCheck(this, intent)

        tts = TextToSpeech(this, this)
        enableEdgeToEdge()

        setContent {
            NuetronTheme {
                NuetronAppRoot(
                    onSpeak = { text, lang, voiceGender ->
                        speakWithNuetronTts(text, lang, voiceGender)
                    },
                    onStopSpeech = {
                        tts?.stop()
                    }
                )
            }
        }
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (!ttsReady) {
            Log.w("NuetronTTS", "TextToSpeech engine unavailable (status=$status)")
        }
    }

    private fun speakWithNuetronTts(text: String, lang: NuetronLanguage, voiceGender: String) {
        val engine = tts ?: return
        if (!ttsReady) return
        runCatching {
            val locale = NuetronLanguages.toLocale(lang)
            val availability = engine.isLanguageAvailable(locale)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                engine.language = locale
            } else {
                engine.language = Locale.forLanguageTag("en-IN")
            }
            if (voiceGender == "MALE") {
                val maleVoice = engine.voices?.firstOrNull {
                    it.name.contains("male", ignoreCase = true) &&
                        !it.name.contains("female", ignoreCase = true)
                }
                if (maleVoice != null) {
                    engine.voice = maleVoice
                }
                engine.setPitch(0.84f)
            } else {
                engine.setPitch(1.04f)
            }
            engine.speak(text.take(800), TextToSpeech.QUEUE_FLUSH, null, "nuetron_utterance")
        }.onFailure {
            Log.w("NuetronTTS", "Speak error: ${it.localizedMessage}")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun NuetronAppRoot(
    onSpeak: (String, NuetronLanguage, String) -> Unit,
    onStopSpeech: () -> Unit
) {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        NuetronAuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            NuetronAuthenticatedDashboard(
                currentUserId = user.uid,
                displayName = user.displayName ?: "NUETRON Explorer",
                email = user.email ?: "",
                onSpeak = onSpeak,
                onStopSpeech = onStopSpeech
            )
        }
    }
}

@Composable
fun NuetronAuthenticatedDashboard(
    currentUserId: String,
    displayName: String,
    email: String,
    onSpeak: (String, NuetronLanguage, String) -> Unit,
    onStopSpeech: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: NuetronViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                NuetronViewModel(
                    repository = NuetronRepository(db),
                    geminiRepo = GeminiAssistantRepository(),
                    marketRepo = MarketDataRepository(),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialEmail = email
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val messagesState by vm.messagesState.collectAsStateWithLifecycle()
    val remindersState by vm.remindersState.collectAsStateWithLifecycle()
    val paperTradesState by vm.paperTradesState.collectAsStateWithLifecycle()
    val transactionsState by vm.transactionsState.collectAsStateWithLifecycle()
    val marketState by vm.marketState.collectAsStateWithLifecycle()
    val upiApps by vm.upiApps.collectAsStateWithLifecycle()

    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val subScreen by vm.subScreen.collectAsStateWithLifecycle()
    val coreState by vm.coreState.collectAsStateWithLifecycle()
    val selectedMode by vm.selectedMode.collectAsStateWithLifecycle()
    val streamingText by vm.streamingText.collectAsStateWithLifecycle()
    val aiError by vm.aiError.collectAsStateWithLifecycle()
    val actionBanner by vm.actionBanner.collectAsStateWithLifecycle()
    val pendingCall by vm.pendingCall.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val activeLang = NuetronLanguages.byCode(profile?.preferredLanguageCode ?: "en")
    val voiceGender = profile?.voiceGender ?: "FEMALE"

    var showCoreQuickMenu by remember { mutableStateOf(false) }

    // Speech-to-Text setup with runtime RECORD_AUDIO permission request
    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    fun startListening() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            scope.launch {
                snackbarHostState.showSnackbar("Speech recognition service unavailable on this emulator/device.")
            }
            return
        }
        onStopSpeech()
        vm.setCoreState(CoreState.LISTENING)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onError(error: Int) {
                vm.setCoreState(CoreState.IDLE)
                scope.launch {
                    snackbarHostState.showSnackbar("Voice capture stopped (code $error).")
                }
            }

            override fun onResults(results: Bundle?) {
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (spoken.isNotBlank()) {
                    vm.sendPrompt(context, spoken) { reply, lang ->
                        onSpeak(reply, lang, voiceGender)
                    }
                } else {
                    vm.setCoreState(CoreState.IDLE)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, activeLang.speechLocaleTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        runCatching { recognizer.startListening(intent) }.onFailure {
            vm.setCoreState(CoreState.IDLE)
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListening()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Microphone permission is needed for NUETRON voice input.")
            }
        }
    }

    fun triggerVoiceInput() {
        if (DeviceControlHelper.hasRecordAudioPermission(context)) {
            startListening()
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(actionBanner) {
        val msg = actionBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.dismissBanner()
        }
    }

    // Sensitive Call Confirmation Dialog
    if (pendingCall != null) {
        AlertDialog(
            onDismissRequest = { vm.dismissPendingCall() },
            title = { Text("Confirm Phone Call") },
            text = { Text("Open Android Phone Dialer for ${pendingCall?.phoneNumber}?") },
            confirmButton = {
                TextButton(onClick = { vm.confirmPendingCall(context) }) {
                    Text("Open Dialer", color = NuetronIcyCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissPendingCall() }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Floating Neural Core Long-Press Quick Actions Dialog
    if (showCoreQuickMenu) {
        AlertDialog(
            onDismissRequest = { showCoreQuickMenu = false },
            title = { Text("NUETRON Neural Core") },
            text = {
                Column {
                    TextButton(onClick = {
                        showCoreQuickMenu = false
                        triggerVoiceInput()
                    }) { Text("Start Voice Listening") }
                    TextButton(onClick = {
                        showCoreQuickMenu = false
                        vm.selectTab(NuetronTab.AI)
                    }) { Text("Open AI Assistant") }
                    TextButton(onClick = {
                        showCoreQuickMenu = false
                        vm.setCoreState(
                            if (coreState == CoreState.SLEEPING) CoreState.IDLE else CoreState.SLEEPING
                        )
                    }) {
                        Text(if (coreState == CoreState.SLEEPING) "Wake Neural Core" else "Put Core to Sleep")
                    }
                    TextButton(onClick = {
                        showCoreQuickMenu = false
                        vm.openSubScreen(NuetronSubScreen.SETTINGS)
                    }) { Text("Open NUETRON Settings") }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCoreQuickMenu = false }) {
                    Text("Close")
                }
            }
        )
    }

    NuetronBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (subScreen == NuetronSubScreen.NONE) {
                    NavigationBar(
                        containerColor = NuetronMidnightNavy.copy(alpha = 0.96f),
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        NuetronTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            val icon = when (tab) {
                                NuetronTab.AI -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                                NuetronTab.REWARDS -> if (selected) Icons.Filled.CardGiftcard else Icons.Outlined.CardGiftcard
                                NuetronTab.TRADE -> if (selected) Icons.AutoMirrored.Filled.ShowChart else Icons.AutoMirrored.Outlined.ShowChart
                                NuetronTab.REELS -> if (selected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
                                NuetronTab.PREMIUM -> if (selected) Icons.Filled.WorkspacePremium else Icons.Outlined.WorkspacePremium
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NuetronIcyCyan,
                                    selectedTextColor = NuetronIcyCyan,
                                    indicatorColor = NuetronElectricBlue.copy(alpha = 0.25f),
                                    unselectedIconColor = NuetronMutedSilver,
                                    unselectedTextColor = NuetronMutedSilver
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                ) {
                    when (subScreen) {
                        NuetronSubScreen.SETTINGS -> {
                            SettingsScreen(
                                profile = profile,
                                onBack = { vm.openSubScreen(NuetronSubScreen.NONE) },
                                onUpdateLanguage = { code, auto -> vm.updateLanguage(code, auto) },
                                onUpdateVoice = { gender, wake -> vm.updateVoiceSettings(gender, wake) },
                                onRequestDialConfirmation = { number ->
                                    vm.sendPrompt(context, "call $number") { _, _ -> }
                                },
                                onFeedback = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }

                        NuetronSubScreen.PROFILE -> {
                            ProfileScreen(
                                profile = profile,
                                userEmail = email,
                                userId = currentUserId,
                                onBack = { vm.openSubScreen(NuetronSubScreen.NONE) },
                                onUpdateCompliance = { age, guardian ->
                                    vm.updateAgeAndGuardianConsent(age, guardian)
                                },
                                onSignOut = {
                                    signOutFromNuetron(credentialManager, scope)
                                },
                                onDeleteAccountAndData = {
                                    vm.deleteAllUserData {
                                        scope.launch {
                                            runCatching { Firebase.auth.currentUser?.delete()?.await() }
                                            signOutFromNuetron(credentialManager, scope)
                                        }
                                    }
                                }
                            )
                        }

                        NuetronSubScreen.NONE -> {
                            when (selectedTab) {
                                NuetronTab.AI -> {
                                    AiHomeScreen(
                                        profile = profile,
                                        messagesState = messagesState,
                                        remindersState = remindersState,
                                        coreState = coreState,
                                        selectedMode = selectedMode,
                                        streamingText = streamingText,
                                        aiError = aiError,
                                        onSelectMode = { vm.setMode(it) },
                                        onCoreTap = { triggerVoiceInput() },
                                        onCoreLongPress = { showCoreQuickMenu = true },
                                        onSendPrompt = { prompt ->
                                            vm.sendPrompt(context, prompt) { reply, lang ->
                                                onSpeak(reply, lang, voiceGender)
                                            }
                                        },
                                        onMicClick = { triggerVoiceInput() },
                                        onSpeakText = { text, lang -> onSpeak(text, lang, voiceGender) },
                                        onClearHistory = { vm.clearHistory() },
                                        onClearError = { vm.clearAiError() },
                                        onOpenSettings = { vm.openSubScreen(NuetronSubScreen.SETTINGS) },
                                        onOpenProfile = { vm.openSubScreen(NuetronSubScreen.PROFILE) },
                                        onOpenLanguagePicker = { vm.openSubScreen(NuetronSubScreen.SETTINGS) },
                                        onToggleReminder = { id, done -> vm.toggleReminder(id, done) },
                                        onDeleteReminder = { id -> vm.deleteReminder(id) }
                                    )
                                }

                                NuetronTab.REWARDS -> {
                                    RewardsWalletScreen(
                                        profile = profile,
                                        transactionsState = transactionsState,
                                        onUpdateVoluntaryInfo = { consent, summary ->
                                            vm.updateVoluntaryInfo(consent, summary)
                                        }
                                    )
                                }

                                NuetronTab.TRADE -> {
                                    TradeScreen(
                                        marketState = marketState,
                                        paperTradesState = paperTradesState,
                                        onRefreshMarkets = { vm.refreshMarkets() },
                                        onPlacePaperTrade = { asset, side, qty ->
                                            vm.placePaperTrade(asset, side, qty)
                                        }
                                    )
                                }

                                NuetronTab.REELS -> {
                                    ReelsMediaScreen(
                                        onActionFeedback = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }

                                NuetronTab.PREMIUM -> {
                                    PremiumUpiScreen(
                                        profile = profile,
                                        upiApps = upiApps,
                                        transactionsState = transactionsState,
                                        onRefreshUpiApps = { vm.refreshUpiApps(context) },
                                        onStartUpiPayment = { appName, pkg, amount, type ->
                                            vm.startSandboxUpiPayment(context, appName, pkg, amount, type)
                                        },
                                        onCancelOrFailTx = { refId, status ->
                                            vm.cancelOrFailTransaction(refId, status)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Draggable Floating Neural Core bubble across all NUETRON tabs
        if (subScreen == NuetronSubScreen.NONE && selectedTab != NuetronTab.AI) {
            DraggableFloatingCoreBubble(
                coreState = coreState,
                onTap = { vm.selectTab(NuetronTab.AI) },
                onLongPress = { showCoreQuickMenu = true }
            )
        }
    }
}
