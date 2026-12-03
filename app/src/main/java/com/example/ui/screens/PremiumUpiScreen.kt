package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PaymentTransaction
import com.example.data.UpiAppInfo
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
import com.example.ui.theme.NuetronViolet

@Composable
fun PremiumUpiScreen(
    profile: UserProfile?,
    upiApps: List<UpiAppInfo>,
    transactionsState: UiState<List<PaymentTransaction>>,
    onRefreshUpiApps: () -> Unit,
    onStartUpiPayment: (appName: String, packageName: String?, amountInr: Double, txType: String) -> Unit,
    onCancelOrFailTx: (referenceId: String, status: String) -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { onRefreshUpiApps() }

    val defaultApp = upiApps.firstOrNull { it.installed } ?: upiApps.firstOrNull()
    var selectedPkg by remember(upiApps) { mutableStateOf(defaultApp?.packageName) }
    var showQrPreview by remember { mutableStateOf(false) }

    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val planPriceInr = 5.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "NUETRON PREMIUM & UPI",
            style = MaterialTheme.typography.headlineMedium,
            color = NuetronSilver
        )

        // Membership Status Card
        NuetronGlassCard(modifier = Modifier.fillMaxWidth(), borderColor = NuetronViolet) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = NuetronViolet)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Membership Status",
                            style = MaterialTheme.typography.titleLarge,
                            color = NuetronSilver
                        )
                    }
                    Text(
                        text = profile?.premiumStatus ?: "FREE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NuetronIcyCyan
                    )
                }

                Text(
                    text = "6-Month Introductory Plan: ₹5.00 / 6 months (Sandbox Preview)",
                    style = MaterialTheme.typography.titleMedium,
                    color = NuetronIcyCyan
                )
                Text(
                    text = "• Priority Gemini model routing & custom luxury themes\n" +
                        "• Male & Female regional voice customization\n" +
                        "• Extended reminder & research history\n" +
                        "• Security Policy: Premium never unlocks from client clicks or screenshots — signed backend gateway webhook verification is required.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronMutedSilver
                )
            }
        }

        // Universal UPI App Detection & Selection
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Payment, contentDescription = null, tint = NuetronIcyCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Universal UPI Checkout (Sandbox)",
                            style = MaterialTheme.typography.titleMedium,
                            color = NuetronSilver
                        )
                    }
                    IconButton(
                        onClick = onRefreshUpiApps,
                        modifier = Modifier.testTag("refresh_upi_apps_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Scan UPI apps", tint = NuetronIcyCyan)
                    }
                }

                Text(
                    text = "Sandbox mode active until live merchant VPA & backend webhook credentials are configured. No UPI PINs, OTPs, or secrets are collected in this app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronAmber
                )

                upiApps.forEach { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPkg = app.packageName }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPkg == app.packageName,
                            onClick = { selectedPkg = app.packageName }
                        )
                        Text(
                            text = app.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = NuetronSilver,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (app.installed) "INSTALLED" else "NOT INSTALLED",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (app.installed) NuetronEmerald else NuetronMutedSilver
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val chosen = upiApps.firstOrNull { it.packageName == selectedPkg }
                    Button(
                        onClick = {
                            onStartUpiPayment(
                                chosen?.displayName ?: "UPI Intent",
                                chosen?.packageName,
                                planPriceInr,
                                "UPI_SANDBOX_INTENT"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NuetronElectricBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pay_upi_intent_button")
                    ) {
                        Text("Pay ₹5 (Sandbox)")
                    }
                    OutlinedButton(
                        onClick = {
                            showQrPreview = !showQrPreview
                            if (showQrPreview) {
                                onStartUpiPayment("Dynamic UPI QR", null, planPriceInr, "UPI_QR_SANDBOX")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("toggle_upi_qr_button")
                    ) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = NuetronIcyCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("UPI QR", color = NuetronSilver)
                    }
                }

                if (showQrPreview) {
                    Spacer(modifier = Modifier.height(6.dp))
                    NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Sandbox UPI QR Reference Matrix",
                                style = MaterialTheme.typography.labelSmall,
                                color = NuetronIcyCyan
                            )
                            SandboxQrMatrix(
                                seed = profile?.userId ?: "NUETRON",
                                modifier = Modifier.size(132.dp)
                            )
                            Text(
                                text = "upi://pay?pa=nuetron.sandbox@upi&am=5.00&cu=INR",
                                style = MaterialTheme.typography.labelSmall,
                                color = NuetronMutedSilver
                            )
                        }
                    }
                }
            }
        }

        // Payment History & Idempotency Status
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Payment & Verification Receipts (${transactions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = NuetronSilver
                )
                if (transactions.isEmpty()) {
                    Text(
                        text = "No payment attempts yet. Every order creates a unique idempotent reference ID before launching UPI.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NuetronMutedSilver
                    )
                } else {
                    transactions.forEach { tx ->
                        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = tx.referenceId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NuetronIcyCyan
                                    )
                                    Text(
                                        text = "₹${String.format(java.util.Locale.US, "%.2f", tx.amountInr)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NuetronSilver,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${tx.upiApp} • ${tx.status}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = when (tx.status) {
                                        "CANCELLED" -> NuetronAmber
                                        "FAILED" -> NuetronCrimson
                                        else -> NuetronEmerald
                                    }
                                )
                                Text(
                                    text = tx.note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NuetronMutedSilver
                                )
                                if (tx.status == "PENDING_SERVER_VERIFICATION") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(
                                            onClick = { onCancelOrFailTx(tx.referenceId, "CANCELLED") }
                                        ) {
                                            Text("Cancel Payment", color = NuetronAmber)
                                        }
                                        TextButton(
                                            onClick = { onCancelOrFailTx(tx.referenceId, "FAILED") }
                                        ) {
                                            Text("Mark Failed", color = NuetronCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun SandboxQrMatrix(seed: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(color = Color.White, size = size)
        val grid = 15
        val cell = size.width / grid
        val hash = seed.hashCode()
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val isFinder = (r < 4 && c < 4) || (r < 4 && c >= grid - 4) || (r >= grid - 4 && c < 4)
                val bit = isFinder || (((r * 31 + c * 17 + hash) and 1) == 0)
                if (bit) {
                    drawRect(
                        color = Color(0xFF050814),
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell)
                    )
                }
            }
        }
    }
}
