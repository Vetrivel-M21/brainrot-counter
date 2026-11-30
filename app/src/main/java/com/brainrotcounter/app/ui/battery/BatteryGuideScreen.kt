package com.brainrotcounter.app.ui.battery

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.brainrotcounter.app.ui.components.SpecimenCard
import com.brainrotcounter.app.ui.theme.InkLight
import com.brainrotcounter.app.ui.theme.InkMutedLight
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperLight
import com.brainrotcounter.app.util.PermissionChecker

@Composable
fun BatteryGuideScreen() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(text = "OEM BACKGROUND RETENTION", style = MaterialTheme.typography.labelSmall, color = ClayTheme.colors.inkMuted)
        Text(
            text = "Battery & Autostart Guide",
            style = MaterialTheme.typography.headlineLarge,
            color = ClayTheme.colors.ink,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Certain manufacturers aggressively kill background accessibility services to conserve battery. Follow your device instructions below to ensure reliable counting.",
            style = MaterialTheme.typography.bodyMedium,
            color = ClayTheme.colors.inkMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { PermissionChecker.openBatterySettings(context) },
            colors = ButtonDefaults.buttonColors(containerColor = LabGreen),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text(text = "OPEN BATTERY OPTIMIZATION SETTINGS", style = MaterialTheme.typography.labelSmall, color = PaperLight)
        }

        Spacer(modifier = Modifier.height(16.dp))

        SpecimenCard {
            Text(text = "XIAOMI / REDMI / POCO (MIUI & HyperOS)", style = MaterialTheme.typography.labelSmall, color = LabGreen)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "1. Go to Settings > Apps > Manage Apps > BrainRot Counter.\n2. Enable 'Autostart'.\n3. Set Battery Saver to 'No restrictions'.",
                style = MaterialTheme.typography.bodyMedium,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SpecimenCard {
            Text(text = "SAMSUNG (One UI)", style = MaterialTheme.typography.labelSmall, color = LabGreen)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "1. Go to Settings > Battery > Background usage limits.\n2. Add BrainRot Counter to 'Never sleeping apps'.",
                style = MaterialTheme.typography.bodyMedium,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SpecimenCard {
            Text(text = "OPPO / REALME (ColorOS & Realme UI)", style = MaterialTheme.typography.labelSmall, color = LabGreen)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "1. Go to Settings > Battery > More battery settings > App battery management.\n2. Select BrainRot Counter and enable 'Allow background activity'.",
                style = MaterialTheme.typography.bodyMedium,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SpecimenCard {
            Text(text = "VIVO / IQOO (Funtouch OS)", style = MaterialTheme.typography.labelSmall, color = LabGreen)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "1. Go to Settings > Battery > Background power consumption management.\n2. Allow high background power usage for BrainRot Counter.",
                style = MaterialTheme.typography.bodyMedium,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

