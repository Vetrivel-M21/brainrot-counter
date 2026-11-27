package com.brainrotcounter.app.util

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.brainrotcounter.app.service.ReelsAccessibilityService

enum class ServiceStatus {
    OFF,
    ENABLED_NOT_CONNECTED, // Enabled in Settings, but process killed by Android/OEM
    RUNNING                // Enabled and actively connected to accessibility events
}

object PermissionChecker {

    fun getAccessibilityStatus(context: Context): ServiceStatus {
        val isConnected = ReelsAccessibilityService.isConnected.value
        val isEnabledInSettings = isAccessibilityEnabledInSettings(context)

        return when {
            isConnected -> ServiceStatus.RUNNING
            isEnabledInSettings -> ServiceStatus.ENABLED_NOT_CONNECTED
            else -> ServiceStatus.OFF
        }
    }

    fun isAccessibilityEnabledInSettings(context: Context): Boolean {
        // Method 1: Settings.Secure ENABLED_ACCESSIBILITY_SERVICES (works across all Android versions & OEMs)
        try {
            val enabledServicesSetting = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: ""
            val expectedPackage = context.packageName
            val expectedClass = ReelsAccessibilityService::class.java.name
            val expectedSimpleClass = ReelsAccessibilityService::class.java.simpleName

            val colonSplitter = enabledServicesSetting.split(':')
            for (componentStr in colonSplitter) {
                val trimmed = componentStr.trim()
                if (trimmed.contains(expectedPackage) &&
                    (trimmed.contains(expectedClass) || trimmed.contains(expectedSimpleClass))
                ) {
                    return true
                }
            }
        } catch (_: Exception) {}

        // Method 2: AccessibilityManager getEnabledAccessibilityServiceList
        try {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            if (am != null) {
                val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                for (info in enabledServices) {
                    val serviceInfo = info.resolveInfo?.serviceInfo
                    if (serviceInfo != null) {
                        if (serviceInfo.packageName == context.packageName &&
                            serviceInfo.name.contains("ReelsAccessibilityService")
                        ) {
                            return true
                        }
                    }
                    if (info.id.contains(context.packageName) && info.id.contains("ReelsAccessibilityService")) {
                        return true
                    }
                }
            }
        } catch (_: Exception) {}

        return false
    }

    fun isAccessibilityEnabled(context: Context): Boolean {
        return getAccessibilityStatus(context) != ServiceStatus.OFF
    }

    fun canDrawOverlays(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun isBatteryOptimizationIgnored(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openAccessibilitySettings(context: Context, showToast: Boolean = true) {
        if (showToast) {
            try {
                android.widget.Toast.makeText(
                    context,
                    context.getString(com.brainrotcounter.app.R.string.toast_find_service),
                    android.widget.Toast.LENGTH_LONG
                ).show()
            } catch (_: Exception) {}
        }
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            try {
                val componentName = ComponentName(context, ReelsAccessibilityService::class.java).flattenToString()
                val bundle = android.os.Bundle().apply {
                    putString(":settings:fragment_args_key", componentName)
                }
                putExtra(":settings:fragment_args_key", componentName)
                putExtra(":settings:show_fragment_args", bundle)
            } catch (_: Exception) {}
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openBatterySettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openAppInfoSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun getOemAccessibilityPath(context: Context? = null, manufacturer: String = android.os.Build.MANUFACTURER): String {
        val m = manufacturer.lowercase()
        val resId = when {
            m.contains("samsung") -> com.brainrotcounter.app.R.string.oem_path_samsung
            m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> com.brainrotcounter.app.R.string.oem_path_xiaomi
            m.contains("oppo") || m.contains("realme") || m.contains("oneplus") -> com.brainrotcounter.app.R.string.oem_path_oppo
            m.contains("vivo") || m.contains("iqoo") -> com.brainrotcounter.app.R.string.oem_path_vivo
            else -> com.brainrotcounter.app.R.string.oem_path_stock
        }
        return context?.getString(resId) ?: getOemAccessibilityPathFallback(manufacturer)
    }

    fun getOemAccessibilityPathFallback(manufacturer: String): String {
        val m = manufacturer.lowercase()
        return when {
            m.contains("samsung") -> "Settings > Accessibility > Installed apps"
            m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> "Settings > Additional settings > Accessibility > Downloaded services"
            m.contains("oppo") || m.contains("realme") || m.contains("oneplus") -> "Settings > Additional settings (or Accessibility) > Accessibility > Downloaded apps"
            m.contains("vivo") || m.contains("iqoo") -> "Settings > Accessibility > Downloaded services"
            else -> "Settings > Accessibility > Downloaded apps (or Installed apps)"
        }
    }

    fun isInstalledFromPlayStore(context: Context? = null, testInstallerPackage: String? = null): Boolean {
        if (testInstallerPackage != null) {
            return testInstallerPackage == "com.android.vending"
        }
        if (context == null) return false
        return try {
            val pm = context.packageManager
            val installer = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                pm.getInstallerPackageName(context.packageName)
            }
            installer == "com.android.vending"
        } catch (_: Exception) {
            false
        }
    }
}
