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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.LabTabPosition
import com.brainrotcounter.app.ui.components.StampBadge
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily

@Composable
fun AboutScreen() {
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
            fontFamily = WorkSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = ClayTheme.colors.inkMuted
        )
        Text(
            text = "About BrainRot Counter",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = ClayTheme.colors.ink,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(16.dp))

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            tabLabel = "REGISTRY",
            tabPosition = LabTabPosition.TOP_RIGHT
        ) {
            StampBadge(text = "NON-AFFILIATED SPECIMEN", color = LabGreen)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Not affiliated with Instagram or Meta.",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = ClayTheme.colors.ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Built for fun and awareness. Not a clinical or diagnostic medical tool.",
                fontFamily = WorkSansFontFamily,
                fontSize = 14.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Version: 1.0.0 (Clay Lab Edition)",
                fontFamily = WorkSansFontFamily,
                fontSize = 12.sp,
                color = ClayTheme.colors.inkMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "STRICT ZERO-NETWORK GUARANTEE",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "BrainRot Counter does not declare android.permission.INTERNET in its manifest. It cannot send or receive any data over the internet. All reels counts stay strictly on your local device.",
                fontFamily = WorkSansFontFamily,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "OPEN SOURCE LICENSES",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• Procedural BrainRenderer (Code-drawn Canvas) - MIT License\n" +
                        "• Fredoka Rounded Font (Gilbert Bonfim, OFL 1.1)\n" +
                        "• Work Sans Font (Wei Huang, OFL 1.1)\n" +
                        "• Caveat Font (Pablo Impallari, OFL 1.1)\n" +
                        "• Jetpack Compose & AndroidX - Apache License 2.0",
                fontFamily = WorkSansFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
