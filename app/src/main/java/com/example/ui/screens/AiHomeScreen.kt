package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.NuetronLanguage
import com.example.core.NuetronLanguages
import com.example.data.AssistantMode
import com.example.data.AssistantReminder
import com.example.data.ChatMessage
import com.example.data.CoreState
import com.example.data.UserProfile
import com.example.ui.UiState
import com.example.ui.components.NeuralCoreOrb
import com.example.ui.theme.NuetronCrimson
import com.example.ui.theme.NuetronDeepSlate
import com.example.ui.theme.NuetronElectricBlue
import com.example.ui.theme.NuetronEmerald
import com.example.ui.theme.NuetronGlassBorder
import com.example.ui.theme.NuetronGlassCard
import com.example.ui.theme.NuetronIcyCyan
import com.example.ui.theme.NuetronMidnightNavy
import com.example.ui.theme.NuetronMutedSilver
import com.example.ui.theme.NuetronObsidian
import com.example.ui.theme.NuetronSilver
import com.example.ui.theme.NuetronViolet

@Composable
fun AiHomeScreen(
    profile: UserProfile?,
    messagesState: UiState<List<ChatMessage>>,
    remindersState: UiState<List<AssistantReminder>>,
    coreState: CoreState,
    selectedMode: AssistantMode,
    streamingText: String?,
    aiError: String?,
    onSelectMode: (AssistantMode) -> Unit,
    onCoreTap: () -> Unit,
    onCoreLongPress: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onMicClick: () -> Unit,
    onSpeakText: (String, NuetronLanguage) -> Unit,
    onClearHistory: () -> Unit,
    onClearError: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onToggleReminder: (String, Boolean) -> Unit,
    onDeleteReminder: (String) -> Unit
) {
    val activeLang = NuetronLanguages.byCode(profile?.preferredLanguageCode ?: "en")
    var inputText by remember { mutableStateOf("") }
    var showRemindersPanel by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val reminders = (remindersState as? UiState.Success)?.data.orEmpty()

    LaunchedEffect(messages.size, streamingText) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Luxury NUETRON Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetallicNLogo(modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "NUETRON",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NuetronSilver
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    when (coreState) {
                                        CoreState.ERROR -> NuetronCrimson
                                        CoreState.LISTENING -> NuetronEmerald
                                        CoreState.THINKING -> NuetronViolet
                                        CoreState.SLEEPING -> NuetronMutedSilver
                                        else -> NuetronIcyCyan
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = coreState.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = NuetronIcyCyan
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NuetronDeepSlate,
                    modifier = Modifier
                        .clickable { onOpenLanguagePicker() }
                        .testTag("language_badge_button")
                ) {
                    Text(
                        text = activeLang.nativeName,
                        style = MaterialTheme.typography.labelSmall,
                        color = NuetronIcyCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = { showRemindersPanel = !showRemindersPanel },
                    modifier = Modifier.testTag("reminders_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAlert,
                        contentDescription = "Reminders",
                        tint = if (showRemindersPanel) NuetronIcyCyan else NuetronSilver
                    )
                }
                IconButton(
                    onClick = onOpenProfile,
                    modifier = Modifier.testTag("profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Account Profile",
                        tint = NuetronSilver
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = NuetronSilver
                    )
                }
            }
        }

        // Central Interactive Neural Core Hero Card
        NuetronGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeuralCoreOrb(
                    coreState = coreState,
                    size = 84.dp,
                    testTag = "home_neural_core_button",
                    onTap = onCoreTap,
                    onLongPress = onCoreLongPress
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Neural Core Active",
                        style = MaterialTheme.typography.titleMedium,
                        color = NuetronSilver
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tap Core for voice • Long-press for quick actions • ${activeLang.englishName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NuetronMutedSilver
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickCommandChip("Open Settings") { onSendPrompt("open settings") }
                        QuickCommandChip("Scroll Down") { onSendPrompt("scroll down") }
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onClearHistory,
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("clear_history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Clear conversation history",
                                    tint = NuetronMutedSilver,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Capability Mode Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistantMode.entries.forEach { mode ->
                val selected = mode == selectedMode
                FilterChip(
                    selected = selected,
                    onClick = { onSelectMode(mode) },
                    label = {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NuetronElectricBlue,
                        selectedLabelColor = Color.White,
                        containerColor = NuetronMidnightNavy,
                        labelColor = NuetronMutedSilver
                    ),
                    modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}")
                )
            }
        }

        if (showRemindersPanel) {
            Spacer(modifier = Modifier.height(8.dp))
            NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Saved Reminders (${reminders.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = NuetronIcyCyan
                        )
                        TextButton(onClick = { showRemindersPanel = false }) {
                            Text("Close")
                        }
                    }
                    if (reminders.isEmpty()) {
                        Text(
                            text = "Switch mode to Remind and send a reminder like \"Call Mom at 7 PM\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NuetronMutedSilver
                        )
                    } else {
                        reminders.take(4).forEach { rem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onToggleReminder(rem.id, !rem.completed) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (rem.completed) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                                        contentDescription = "Toggle reminder",
                                        tint = if (rem.completed) NuetronEmerald else NuetronMutedSilver
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rem.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NuetronSilver
                                    )
                                    if (rem.scheduleText.isNotBlank()) {
                                        Text(
                                            text = rem.scheduleText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NuetronMutedSilver
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteReminder(rem.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Delete reminder",
                                        tint = NuetronMutedSilver,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!aiError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            NuetronGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NuetronCrimson
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = aiError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NuetronCrimson,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onClearError) {
                        Text("Dismiss", color = NuetronSilver)
                    }
                }
            }
        }

        // Conversation / AI Response Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            when (messagesState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NuetronIcyCyan)
                    }
                }

                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        NuetronGlassCard(borderColor = NuetronCrimson) {
                            Text(
                                text = messagesState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NuetronCrimson,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    if (messages.isEmpty() && streamingText == null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = activeLang.greeting,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NuetronIcyCyan
                                    )
                                    Text(
                                        text = "Try asking in ${activeLang.englishName}, Kannada, Uttara Kannada, Hindi, or mixed-language (Kanglish/Hinglish).",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NuetronMutedSilver
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onSendPrompt("Explain quantum computing simply") },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Study Topic")
                                        }
                                        OutlinedButton(
                                            onClick = { onSendPrompt("Translate 'Good morning, how are you?' to Kannada") },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Kannada Translate")
                                        }
                                        OutlinedButton(
                                            onClick = { onSendPrompt("Calculate compound interest on 10000 INR at 8% for 3 years") },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Calculate")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(messages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                                val isUser = msg.role == "USER"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    NuetronGlassCard(
                                        modifier = Modifier.fillMaxWidth(0.88f),
                                        cornerRadius = 16.dp,
                                        borderColor = if (isUser) NuetronElectricBlue else NuetronGlassBorder,
                                        containerColor = if (isUser) Color(0xCC162752) else Color(0xCC0D1630)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (isUser) "YOU • ${msg.mode}" else "NUETRON AI",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isUser) NuetronSilver else NuetronIcyCyan
                                                )
                                                if (!isUser) {
                                                    IconButton(
                                                        onClick = { onSpeakText(msg.text, activeLang) },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                            contentDescription = "Speak response",
                                                            tint = NuetronIcyCyan,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = NuetronSilver
                                            )
                                        }
                                    }
                                }
                            }

                            if (streamingText != null) {
                                item(key = "streaming_turn") {
                                    NuetronGlassCard(
                                        modifier = Modifier.fillMaxWidth(0.9f),
                                        borderColor = NuetronViolet
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(14.dp),
                                                    color = NuetronIcyCyan,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "NUETRON STREAMING…",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = NuetronViolet
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = streamingText.ifBlank { "Synthesizing response…" },
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = NuetronSilver
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Chat Input + Microphone + Send Bar
        NuetronGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            cornerRadius = 18.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMicClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mic_button")
                ) {
                    Icon(
                        imageVector = if (coreState == CoreState.LISTENING) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Voice input microphone",
                        tint = if (coreState == CoreState.LISTENING) NuetronEmerald else NuetronIcyCyan
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = activeLang.inputHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NuetronMutedSilver
                        )
                    },
                    singleLinesOrMax = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank()) {
                                val msg = inputText
                                inputText = ""
                                onSendPrompt(msg)
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = NuetronSilver,
                        unfocusedTextColor = NuetronSilver,
                        cursorColor = NuetronIcyCyan
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            val msg = inputText
                            inputText = ""
                            onSendPrompt(msg)
                        }
                    },
                    enabled = inputText.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (inputText.isNotBlank()) NuetronElectricBlue else NuetronDeepSlate
                        )
                        .testTag("send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: @Composable () -> Unit,
    singleLinesOrMax: Int,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    colors: androidx.compose.material3.TextFieldColors,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        maxLines = singleLinesOrMax,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = colors,
        modifier = modifier
    )
}

@Composable
private fun QuickCommandChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = NuetronDeepSlate,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = NuetronSilver,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun MetallicNLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.24f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NuetronMidnightNavy, NuetronObsidian)
            ),
            radius = w / 2f
        )
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(NuetronSilver, NuetronIcyCyan)
            ),
            radius = (w / 2f) - 1.5.dp.toPx(),
            style = Stroke(width = 1.6.dp.toPx())
        )
        val path = Path().apply {
            moveTo(pad, h - pad)
            lineTo(pad, pad)
            lineTo(w - pad, h - pad)
            lineTo(w - pad, pad)
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(NuetronSilver, NuetronIcyCyan, NuetronElectricBlue)
            ),
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
