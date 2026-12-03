package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MarketAsset
import com.example.data.PaperTrade
import com.example.ui.UiState
import com.example.ui.theme.NuetronAmber
import com.example.ui.theme.NuetronCrimson
import com.example.ui.theme.NuetronElectricBlue
import com.example.ui.theme.NuetronEmerald
import com.example.ui.theme.NuetronGlassCard
import com.example.ui.theme.NuetronIcyCyan
import com.example.ui.theme.NuetronMutedSilver
import com.example.ui.theme.NuetronSilver
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TradeScreen(
    marketState: UiState<List<MarketAsset>>,
    paperTradesState: UiState<List<PaperTrade>>,
    onRefreshMarkets: () -> Unit,
    onPlacePaperTrade: (MarketAsset, String, Double) -> Unit
) {
    val paperTrades = (paperTradesState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MARKET & PAPER TRADE LAB",
                style = MaterialTheme.typography.headlineMedium,
                color = NuetronSilver
            )
            IconButton(
                onClick = onRefreshMarkets,
                modifier = Modifier.testTag("refresh_markets_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh market quotes",
                    tint = NuetronIcyCyan
                )
            }
        }

        // Risk & Educational Disclaimer
        NuetronGlassCard(modifier = Modifier.fillMaxWidth(), borderColor = NuetronAmber) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = NuetronAmber
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Educational Paper Trading Only. Market quotes are fetched live with timestamps from CoinGecko public API. No real funds are traded and profits are never guaranteed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuetronSilver
                )
            }
        }

        when (marketState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NuetronIcyCyan)
                }
            }

            is UiState.Error -> {
                NuetronGlassCard(modifier = Modifier.fillMaxWidth(), borderColor = NuetronCrimson) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = marketState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NuetronCrimson
                        )
                        Button(onClick = onRefreshMarkets) {
                            Text("Retry Live Quotes")
                        }
                    }
                }
            }

            is UiState.Success -> {
                val assets = marketState.data
                val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val fetchedLabel = assets.firstOrNull()?.let { timeFmt.format(Date(it.fetchedAtMillis)) } ?: "--"

                Text(
                    text = "Quote Timestamp: $fetchedLabel (CoinGecko Public Feed)",
                    style = MaterialTheme.typography.labelSmall,
                    color = NuetronMutedSilver
                )

                assets.forEach { asset ->
                    val positive = asset.change24hPercent >= 0.0
                    val trendColor = if (positive) NuetronEmerald else NuetronCrimson
                    NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${asset.name} (${asset.symbol})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NuetronSilver
                                    )
                                    Text(
                                        text = "24h Range: $${fmtPrice(asset.low24hUsd)} – $${fmtPrice(asset.high24hUsd)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NuetronMutedSilver
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$${fmtPrice(asset.currentPriceUsd)}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = NuetronSilver,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${if (positive) "+" else ""}${String.format(Locale.US, "%.2f", asset.change24hPercent)}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = trendColor
                                    )
                                }
                            }

                            if (asset.sparkline.size >= 2) {
                                SparklineChart(
                                    points = asset.sparkline,
                                    lineColor = trendColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onPlacePaperTrade(asset, "BUY", 0.1) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NuetronElectricBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("paper_buy_${asset.symbol.lowercase()}")
                                ) {
                                    Text("Paper Buy 0.1")
                                }
                                OutlinedButton(
                                    onClick = { onPlacePaperTrade(asset, "SELL", 0.1) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("paper_sell_${asset.symbol.lowercase()}")
                                ) {
                                    Text("Paper Sell 0.1", color = NuetronSilver)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Paper Trade Log
        NuetronGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Educational Paper Trade Journal (${paperTrades.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = NuetronIcyCyan
                )
                if (paperTrades.isEmpty()) {
                    Text(
                        text = "No simulated positions logged yet. Tap Paper Buy or Paper Sell above to practice position sizing.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NuetronMutedSilver
                    )
                } else {
                    paperTrades.take(8).forEach { trade ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${trade.side} ${trade.quantity} ${trade.symbol}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (trade.side == "BUY") NuetronEmerald else NuetronCrimson
                            )
                            Text(
                                text = "Entry $${fmtPrice(trade.entryPriceUsd)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NuetronSilver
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
private fun SparklineChart(
    points: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val min = points.minOrNull() ?: 0.0
        val max = points.maxOrNull() ?: 1.0
        val span = (max - min).takeIf { it > 0.0 } ?: 1.0
        val stepX = size.width / (points.size - 1).coerceAtLeast(1)

        val path = Path()
        points.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedY = ((value - min) / span).toFloat()
            val y = size.height - (normalizedY * size.height * 0.85f) - (size.height * 0.075f)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawLine(
            color = NuetronMutedSilver.copy(alpha = 0.25f),
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 1.dp.toPx()
        )
    }
}

private fun fmtPrice(value: Double): String =
    if (value >= 100.0) String.format(Locale.US, "%,.2f", value)
    else String.format(Locale.US, "%.4f", value)
