package com.example.ui.screens

import android.view.KeyEvent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.DeviceControlHelper
import com.example.ui.theme.NuetronElectricBlue
import com.example.ui.theme.NuetronGlassCard
import com.example.ui.theme.NuetronIcyCyan
import com.example.ui.theme.NuetronMutedSilver
import com.example.ui.theme.NuetronSilver

private data class OfficialYoutubeTopic(
    val title: String,
    val channel: String,
    val searchQuery: String
)

private val officialTopics = listOf(
    OfficialYoutubeTopic("Android & Gemini AI Engineering", "Android Developers", "Android Developers Gemini AI"),
    OfficialYoutubeTopic("Karnataka & Uttara Kannada Culture", "Regional Discovery", "Uttara Kannada documentary"),
    OfficialYoutubeTopic("Financial Literacy & Risk Basics", "Educational Finance", "stock market risk management basics"),
    OfficialYoutubeTopic("Science & Deep Space Explainers", "Science Shorts", "astronomy space documentary 4k")
)

@Composable
fun ReelsMediaScreen(
    onActionFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "YOUTUBE & MEDIA HUB",
            style = MaterialTheme.typography.headlineMedium,
            color = NuetronSilver
        )

        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Official YouTube Discovery",
                    style = MaterialTheme.typography.titleLarge,
                    color = NuetronSilver
                )
                Text(
                    text = "Search and open YouTube content through Android's official supported YouTube app or browser intent.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronMutedSilver
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search YouTube videos or Shorts") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("youtube_search_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val ok = DeviceControlHelper.openYouTubeSearch(context, searchQuery)
                            onActionFeedback(
                                if (ok) "Opening YouTube search." else "No browser or YouTube app available."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NuetronElectricBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("youtube_search_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Search YouTube")
                    }
                    OutlinedButton(
                        onClick = {
                            val ok = DeviceControlHelper.launchKnownApp(context, "youtube")
                            if (!ok) {
                                DeviceControlHelper.openUrl(context, "https://www.youtube.com/shorts")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("open_youtube_app_button")
                    ) {
                        Text("Open App", color = NuetronIcyCyan)
                    }
                }
            }
        }

        // System Media Controller
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Android Media Playback Controls",
                    style = MaterialTheme.typography.titleMedium,
                    color = NuetronSilver
                )
                Text(
                    text = "Controls your active background media player via Android AudioManager media key events.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronMutedSilver
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            DeviceControlHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                            onActionFeedback("Sent Previous Track media command.")
                        },
                        modifier = Modifier.testTag("media_prev_button")
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous track", tint = NuetronSilver)
                    }
                    IconButton(
                        onClick = {
                            DeviceControlHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                            onActionFeedback("Sent Play/Pause media command.")
                        },
                        modifier = Modifier.testTag("media_play_pause_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play or pause", tint = NuetronIcyCyan)
                    }
                    IconButton(
                        onClick = {
                            DeviceControlHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PAUSE)
                            onActionFeedback("Sent Pause media command.")
                        },
                        modifier = Modifier.testTag("media_pause_button")
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = "Pause", tint = NuetronSilver)
                    }
                    IconButton(
                        onClick = {
                            DeviceControlHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
                            onActionFeedback("Sent Next Track media command.")
                        },
                        modifier = Modifier.testTag("media_next_button")
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next track", tint = NuetronSilver)
                    }
                }
            }
        }

        // Curated Topics
        Text(
            text = "Curated Discovery Channels",
            style = MaterialTheme.typography.titleMedium,
            color = NuetronIcyCyan
        )
        officialTopics.forEach { topic ->
            NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = NuetronSilver
                        )
                        Text(
                            text = topic.channel,
                            style = MaterialTheme.typography.labelSmall,
                            color = NuetronMutedSilver
                        )
                    }
                    OutlinedButton(
                        onClick = { DeviceControlHelper.openYouTubeSearch(context, topic.searchQuery) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = NuetronIcyCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Watch", color = NuetronSilver)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}
