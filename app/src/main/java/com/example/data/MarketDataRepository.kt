package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.util.concurrent.TimeUnit

class MarketDataRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchEducationalMarketQuotes(): Result<List<MarketAsset>> =
        withContext(Dispatchers.IO) {
            try {
                val url =
                    "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&ids=bitcoin,ethereum,solana,cardano,ripple&order=market_cap_desc&sparkline=true&price_change_percentage=24h"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", "NUETRON-Android/1.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException("Market provider returned HTTP ${response.code}")
                        )
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        return@withContext Result.failure(
                            IllegalStateException("Empty market payload received.")
                        )
                    }

                    val fetchedAt = System.currentTimeMillis()
                    val jsonArray = JSONArray(body)
                    val list = mutableListOf<MarketAsset>()
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        val sparkJson = item.optJSONObject("sparkline_in_7d")?.optJSONArray("price")
                        val sparkline = mutableListOf<Double>()
                        if (sparkJson != null) {
                            val step = maxOf(1, sparkJson.length() / 24)
                            var idx = 0
                            while (idx < sparkJson.length()) {
                                sparkline.add(sparkJson.optDouble(idx, 0.0))
                                idx += step
                            }
                        }
                        list.add(
                            MarketAsset(
                                id = item.optString("id"),
                                symbol = item.optString("symbol").uppercase(),
                                name = item.optString("name"),
                                currentPriceUsd = item.optDouble("current_price", 0.0),
                                change24hPercent = item.optDouble("price_change_percentage_24h", 0.0),
                                high24hUsd = item.optDouble("high_24h", 0.0),
                                low24hUsd = item.optDouble("low_24h", 0.0),
                                sparkline = sparkline,
                                fetchedAtMillis = fetchedAt
                            )
                        )
                    }
                    Result.success(list)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
