package com.example.core

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import com.example.data.UpiAppInfo
import java.net.URLEncoder

object DeviceControlHelper {

    data class PendingCallAction(val phoneNumber: String, val label: String)

    private val knownUpiApps = listOf(
        "com.google.android.apps.nbu.paisa.user" to "Google Pay",
        "com.phonepe.app" to "PhonePe",
        "net.one97.paytm" to "Paytm",
        "in.org.npci.upiapp" to "BHIM UPI",
        "in.amazon.mShop.android.shopping" to "Amazon Pay"
    )

    fun hasRecordAudioPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    fun canDrawOverlays(context: Context): Boolean =
        Settings.canDrawOverlays(context)

    fun openOverlayPermissionSettings(context: Context): Boolean = runCatching {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openAccessibilitySettings(context: Context): Boolean = runCatching {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openSystemSettings(context: Context, section: String = "general"): Boolean = runCatching {
        val action = when (section.lowercase()) {
            "wifi", "wi-fi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "display" -> Settings.ACTION_DISPLAY_SETTINGS
            "sound" -> Settings.ACTION_SOUND_SETTINGS
            "battery" -> Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)

    fun openUrl(context: Context, url: String): Boolean = runCatching {
        val uri = Uri.parse(url)
        if (uri.scheme != "https" && uri.scheme != "http") return false
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openYouTubeSearch(context: Context, query: String): Boolean {
        val encoded = URLEncoder.encode(query.trim().ifBlank { "NUETRON AI" }, "UTF-8")
        return openUrl(context, "https://www.youtube.com/results?search_query=$encoded")
    }

    fun openYouTubeVideo(context: Context, videoId: String): Boolean =
        openUrl(context, "https://www.youtube.com/watch?v=${Uri.encode(videoId)}")

    fun openDialerWithNumber(context: Context, phoneNumber: String): Boolean = runCatching {
        val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }
        if (sanitized.isBlank()) return false
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun launchKnownApp(context: Context, appQuery: String): Boolean {
        val normalized = appQuery.trim().lowercase()
        val packageManager = context.packageManager
        val targetPackage = when {
            "youtube" in normalized -> "com.google.android.youtube"
            "gpay" in normalized || "google pay" in normalized -> "com.google.android.apps.nbu.paisa.user"
            "phonepe" in normalized -> "com.phonepe.app"
            "paytm" in normalized -> "net.one97.paytm"
            "bhim" in normalized -> "in.org.npci.upiapp"
            "amazon" in normalized -> "in.amazon.mShop.android.shopping"
            "setting" in normalized -> return openSystemSettings(context)
            else -> null
        } ?: return false

        return runCatching {
            val launchIntent = packageManager.getLaunchIntentForPackage(targetPackage)
                ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) ?: return false
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun dispatchMediaKey(context: Context, keyCode: Int): Boolean = runCatching {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return false
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        true
    }.getOrDefault(false)

    fun detectUpiApps(context: Context): List<UpiAppInfo> {
        val pm = context.packageManager
        val upiIntent = Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay"))
        val resolvedPackages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                upiIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(upiIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }.mapNotNull { it.activityInfo?.packageName }.toSet()

        val result = mutableListOf<UpiAppInfo>()
        for ((pkg, label) in knownUpiApps) {
            val isInstalled = pkg in resolvedPackages || isPackageInstalled(pm, pkg)
            result.add(UpiAppInfo(packageName = pkg, displayName = label, installed = isInstalled))
        }
        return result
    }

    private fun isPackageInstalled(pm: PackageManager, packageName: String): Boolean = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(packageName, 0)
        }
        true
    }.getOrDefault(false)

    fun buildSandboxUpiUri(
        payeeVpa: String,
        payeeName: String,
        amountInr: String,
        txRef: String,
        note: String
    ): Uri = Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", payeeVpa)
        .appendQueryParameter("pn", payeeName)
        .appendQueryParameter("tr", txRef)
        .appendQueryParameter("tn", note)
        .appendQueryParameter("am", amountInr)
        .appendQueryParameter("cu", "INR")
        .build()

    fun launchUpiAppIntent(
        context: Context,
        upiUri: Uri,
        targetPackage: String?
    ): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, upiUri).apply {
            if (!targetPackage.isNullOrBlank()) {
                setPackage(targetPackage)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent.resolveActivity(context.packageManager) == null) {
            return false
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
