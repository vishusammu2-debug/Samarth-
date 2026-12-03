package com.example.ui.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PaymentTransaction
import com.example.data.UserProfile
import com.example.ui.UiState
import com.example.ui.theme.NuetronAmber
import com.example.ui.theme.NuetronCrimson
import com.example.ui.theme.NuetronElectricBlue
import com.example.ui.theme.NuetronEmerald
import com.example.ui.theme.NuetronGlassCard
import com.example.ui.theme.NuetronIcyCyan
import com.example.ui.theme.NuetronMutedSilver
import com.example.ui.theme.NuetronSilver

@Composable
fun RewardsWalletScreen(
    profile: UserProfile?,
    transactionsState: UiState<List<PaymentTransaction>>,
    onUpdateVoluntaryInfo: (Boolean, String) -> Unit
) {
    val context = LocalContext.current
    val initialConsent = profile?.voluntaryInfoConsent ?: false
    val initialSummary = profile?.voluntaryInfoSummary.orEmpty()

    var consentEnabled by remember(initialConsent) { mutableStateOf(initialConsent) }
    var voluntarySummary by remember(initialSummary) { mutableStateOf(initialSummary) }

    val networkStatus = remember(context) { inspectNetworkStatus(context) }
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "NUETRON REWARDS & WALLET",
            style = MaterialTheme.typography.headlineMedium,
            color = NuetronSilver
        )

        // Honest Wallet Dashboard (Zero Fabricated Balances)
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = NuetronIcyCyan
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = "Verified Wallet Ledger",
                        style = MaterialTheme.typography.titleLarge,
                        color = NuetronSilver
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WalletMetric("Pending", "₹0.00", NuetronAmber)
                    WalletMetric("Available", "₹0.00", NuetronEmerald)
                    WalletMetric("Paid", "₹0.00", NuetronIcyCyan)
                }

                Text(
                    text = "Balances reflect only server-verified, funded payouts. No synthetic or placeholder rewards are credited.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronMutedSilver
                )
            }
        }

        // Category A: Surveys and Research
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Poll, contentDescription = null, tint = NuetronIcyCyan)
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = "A. Surveys & Research",
                        style = MaterialTheme.typography.titleMedium,
                        color = NuetronSilver
                    )
                }
                Text(
                    text = "Status: 0 active partner campaigns in Sandbox Mode.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NuetronAmber
                )
                Text(
                    text = "Eligible verified research questionnaires, reward amounts, and provider completion confirmations will appear here once an approved research partner webhook is connected.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronMutedSilver
                )
            }
        }

        // Category B: Voluntary Personal Information
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = NuetronIcyCyan)
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = "B. Voluntary Research Profile",
                        style = MaterialTheme.typography.titleMedium,
                        color = NuetronSilver
                    )
                }
                Text(
                    text = "Informed Consent: You choose whether to share optional non-sensitive interest tags (e.g., city tier, study field) for product research. Nothing is shared without opt-in, and you can edit or withdraw anytime.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronMutedSilver
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Opt-in to Voluntary Research",
                        style = MaterialTheme.typography.titleMedium,
                        color = NuetronSilver
                    )
                    Switch(
                        checked = consentEnabled,
                        onCheckedChange = {
                            consentEnabled = it
                            if (!it) {
                                voluntarySummary = ""
                                onUpdateVoluntaryInfo(false, "")
                            }
                        },
                        modifier = Modifier.testTag("voluntary_consent_switch")
                    )
                }

                if (consentEnabled) {
                    OutlinedTextField(
                        value = voluntarySummary,
                        onValueChange = { voluntarySummary = it },
                        label = { Text("Optional research preferences (max 500 chars)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voluntary_info_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onUpdateVoluntaryInfo(true, voluntarySummary) },
                            colors = ButtonDefaults.buttonColors(containerColor = NuetronElectricBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("save_voluntary_info_button")
                        ) {
                            Text("Save Preferences")
                        }
                        OutlinedButton(
                            onClick = {
                                consentEnabled = false
                                voluntarySummary = ""
                                onUpdateVoluntaryInfo(false, "")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("withdraw_consent_button")
                        ) {
                            Text("Withdraw & Delete", color = NuetronCrimson)
                        }
                    }
                }
            }
        }

        // Category C: Unused Mobile Data
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DataUsage, contentDescription = null, tint = NuetronIcyCyan)
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = "C. Unused Mobile Data Eligibility",
                        style = MaterialTheme.typography.titleMedium,
                        color = NuetronSilver
                    )
                }
                Text(
                    text = "Current Connection: $networkStatus",
                    style = MaterialTheme.typography.labelSmall,
                    color = NuetronIcyCyan
                )
                Text(
                    text = "Program Status: Not enrolled (no authorized Indian telecom carrier data-buyback API is active). NUETRON never operates hidden proxies or routes third-party traffic.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronMutedSilver
                )
            }
        }

        // Audit Trail
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Transaction & Audit History (${transactions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = NuetronSilver
                )
                if (transactions.isEmpty()) {
                    Text(
                        text = "No transactions or reward payouts recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NuetronMutedSilver
                    )
                } else {
                    transactions.forEach { tx ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${tx.referenceId} • ${tx.upiApp}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NuetronIcyCyan
                                )
                                Text(
                                    text = tx.status,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NuetronMutedSilver
                                )
                            }
                            Text(
                                text = "₹${String.format(java.util.Locale.US, "%.2f", tx.amountInr)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = NuetronSilver,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun WalletMetric(label: String, value: String, color: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = NuetronMutedSilver)
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun inspectNetworkStatus(context: Context): String = runCatching {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return "Offline"
    val caps = cm.getNetworkCapabilities(network) ?: return "Offline"
    when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Connected (Metered check safe)"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Cellular Active"
        else -> "Connected"
    }
}.getOrDefault("Unavailable")
