package com.example.ai

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

data class GeminiNanoStatus(
    val aiCoreInstalled: Boolean,
    val sdkMeetsMinimum: Boolean,
    val summary: String,
    val recommendation: String,
)

object GeminiNanoChecker {
    private const val AICORE_PACKAGE = "com.google.android.aicore"

    fun check(context: Context): GeminiNanoStatus {
        val sdkOk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
        val aiCoreInstalled = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    AICORE_PACKAGE,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(AICORE_PACKAGE, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }

        return when {
            aiCoreInstalled && sdkOk -> GeminiNanoStatus(
                aiCoreInstalled = true,
                sdkMeetsMinimum = true,
                summary = "AICore system service detected (Android ${Build.VERSION.RELEASE})",
                recommendation = "Device has AICore present; on-device Gemini Nano availability still depends on hardware/model download status. Firebase AI Logic handles active inference.",
            )
            sdkOk -> GeminiNanoStatus(
                aiCoreInstalled = false,
                sdkMeetsMinimum = true,
                summary = "AICore not present on this device (Android ${Build.VERSION.RELEASE})",
                recommendation = "Local deterministic checks run on-device. Cloud AI requests use Firebase AI Logic when enabled in Settings.",
            )
            else -> GeminiNanoStatus(
                aiCoreInstalled = false,
                sdkMeetsMinimum = false,
                summary = "Android ${Build.VERSION.RELEASE} does not support AICore / Gemini Nano",
                recommendation = "Requires Android 14+ with supported AICore hardware. LifeOS uses local heuristics + Firebase AI Logic.",
            )
        }
    }
}
