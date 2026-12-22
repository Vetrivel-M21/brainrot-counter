package com.brainrotcounter.app.ui.about

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.util.InviteShareHelper
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.LabTabPosition
import com.brainrotcounter.app.ui.components.StampBadge

@Composable
fun AboutScreen() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "SPECIMEN REGISTRY",
            style = ClayTheme.typography.dossierTag,
            color = ClayTheme.colors.inkMuted
        )
        Text(
            text = "About BrainRot Counter",
            style = ClayTheme.typography.screenTitle,
            color = ClayTheme.colors.ink,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(16.dp))

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            tabLabel = "REGISTRY",
            tabPosition = LabTabPosition.TOP_RIGHT
        ) {
            StampBadge(text = "NON-AFFILIATED SPECIMEN", color = ClayTheme.colors.primaryText)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Not affiliated with Instagram or Meta.",
                style = ClayTheme.typography.sectionTitle,
                color = ClayTheme.colors.ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Built for fun and awareness. Not a clinical or diagnostic medical tool.",
                style = ClayTheme.typography.bodySmall,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Version: 1.1.1 (Clay Lab Edition)",
                style = ClayTheme.typography.labelSmall,
                color = ClayTheme.colors.inkMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "STRICT ZERO-NETWORK GUARANTEE",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "BrainRot Counter does not declare android.permission.INTERNET in its manifest. It cannot send or receive any data over the internet. All reels counts stay strictly on your local device.",
                style = ClayTheme.typography.bodySmall,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "OPEN SOURCE LICENSES",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• Procedural BrainRenderer (Code-drawn Canvas) - MIT License\n" +
                        "• Fredoka Rounded Font (Gilbert Bonfim, OFL 1.1)\n" +
                        "• Work Sans Font (Wei Huang, OFL 1.1)\n" +
                        "• Caveat Font (Pablo Impallari, OFL 1.1)\n" +
                        "• Jetpack Compose & AndroidX - Apache License 2.0",
                style = ClayTheme.typography.caption,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "SHARE WITH FRIENDS",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Invite friends to try BrainRot Counter on Google Play.",
                style = ClayTheme.typography.bodySmall,
                color = ClayTheme.colors.ink
            )
            Spacer(modifier = Modifier.height(12.dp))
            ClaySecondaryButton(
                onClick = { InviteShareHelper.shareAppInvite(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "SHARE APP INVITE →",
                    style = ClayTheme.typography.titleSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
