package com.brainrotcounter.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.R
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.HighlighterYellow
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.util.PermissionChecker

@Composable
fun PermissionHelpDialog(
    initialType: PermissionGuideType = PermissionGuideType.ACCESSIBILITY,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isPlayInstall = remember { PermissionChecker.isInstalledFromPlayStore(context) }
    var selectedType by remember { mutableStateOf(initialType) }
    val palette = ClayTheme.colors

    ClayDialog(
        onDismissRequest = onDismiss,
        title = "Permission Setup Guide",
        confirmButton = {
            ClayButton(
                onClick = {
                    when (selectedType) {
                        PermissionGuideType.ACCESSIBILITY -> PermissionChecker.openAccessibilitySettings(context)
                        PermissionGuideType.OVERLAY -> PermissionChecker.openOverlaySettings(context)
                        PermissionGuideType.BATTERY -> PermissionChecker.openBatterySettings(context)
                        PermissionGuideType.RESTRICTED_SETTINGS -> PermissionChecker.openAppInfoSettings(context)
                    }
                },
                style = ClayButtonStyle.PRIMARY
            ) {
                Text(
                    text = when (selectedType) {
                        PermissionGuideType.ACCESSIBILITY -> "OPEN ACCESSIBILITY"
                        PermissionGuideType.OVERLAY -> "OPEN OVERLAY SETTINGS"
                        PermissionGuideType.BATTERY -> "BATTERY SETTINGS"
                        PermissionGuideType.RESTRICTED_SETTINGS -> "OPEN APP INFO"
                    },
                    fontFamily = FredokaFontFamily,
                    fontSize = 13.sp
                )
            }
        },
        dismissButton = {
            ClaySecondaryButton(onClick = onDismiss) {
                Text(text = "CLOSE", fontFamily = FredokaFontFamily, fontSize = 13.sp)
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Type Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ClayChip(
                    label = "ACCESSIBILITY",
                    selected = selectedType == PermissionGuideType.ACCESSIBILITY,
                    onClick = { selectedType = PermissionGuideType.ACCESSIBILITY }
                )
                ClayChip(
                    label = "OVERLAY",
                    selected = selectedType == PermissionGuideType.OVERLAY,
                    onClick = { selectedType = PermissionGuideType.OVERLAY }
                )
                ClayChip(
                    label = "BATTERY",
                    selected = selectedType == PermissionGuideType.BATTERY,
                    onClick = { selectedType = PermissionGuideType.BATTERY }
                )
                if (!isPlayInstall) {
                    ClayChip(
                        label = "RESTRICTED",
                        selected = selectedType == PermissionGuideType.RESTRICTED_SETTINGS,
                        onClick = { selectedType = PermissionGuideType.RESTRICTED_SETTINGS }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // OEM Path Banner for Accessibility
            if (selectedType == PermissionGuideType.ACCESSIBILITY) {
                val oemPath = remember { PermissionChecker.getOemAccessibilityPath(context) }
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    backgroundColor = palette.cardSecondary
                ) {
                    Text(
                        text = "MANUFACTURER PATH:",
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = palette.green
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = oemPath,
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = palette.ink
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = context.getString(R.string.oem_wording_disclaimer),
                        fontFamily = WorkSansFontFamily,
                        fontSize = 12.sp,
                        color = palette.inkMuted
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Animated Permission Guide Component
            PermissionGuide(
                type = selectedType,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Banking / Payment Safety Note
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = 1.dp
            ) {
                Text(
                    text = "BANKING & PAYMENT SAFETY",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = palette.green
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = context.getString(R.string.payment_app_warning),
                    fontFamily = WorkSansFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkMuted
                )
            }
        }
    }
}
