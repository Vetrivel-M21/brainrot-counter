package com.brainrotcounter.app.ui.watch

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.components.CategoryIconType
import com.brainrotcounter.app.ui.components.CategoryInkIcon
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.LabTabPosition
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.util.IntentHelper

data class PrescriptionCategory(
    val title: String,
    val subtitle: String,
    val searchQuery: String,
    val rxCode: String,
    val iconType: CategoryIconType
)

private val categories = listOf(
    PrescriptionCategory("Full Documentaries", "Deep history, engineering & civilization", "full documentary history science 4k", "RX-DOC-01", CategoryIconType.DOCUMENT),
    PrescriptionCategory("Science Deep Dives", "Physics, cosmos & biological wonders", "science deep dive universe cosmos", "RX-SCI-02", CategoryIconType.ATOM),
    PrescriptionCategory("Focused Learning", "Skill building, tutorials & masterclasses", "comprehensive tutorial masterclass deep dive", "RX-LRN-03", CategoryIconType.LIGHTBULB),
    PrescriptionCategory("Fitness & Movement", "20-minute bodyweight & mobility flows", "20 minute follow along workout mobility", "RX-FIT-04", CategoryIconType.DUMBBELL),
    PrescriptionCategory("Culinary Arts", "Traditional recipes & thoughtful cooking", "traditional slow cooking masterclass recipe", "RX-CUL-05", CategoryIconType.CHEF_HAT),
    PrescriptionCategory("Long-form Podcasts", "In-depth conversations & intellect", "long form conversation interview podcast", "RX-POD-06", CategoryIconType.MIC),
    PrescriptionCategory("Calm Ambient Audio", "Focus soundtracks & study audio", "ambient focus study music 2 hours", "RX-AMB-07", CategoryIconType.HEADPHONES),
    PrescriptionCategory("Nature & Wilds", "Slow 4K wildlife & Earth journeys", "nature wildlife documentary 4k full episode", "RX-NAT-08", CategoryIconType.PINE_TREE)
)

@Composable
fun WatchInsteadScreen(
    onSwapTapped: () -> Unit = {}
) {
    val context = LocalContext.current
    val sortedCategories = remember { categories }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "ANTIDOTE PRESCRIPTIONS",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = ClayTheme.colors.inkMuted
            )
            Text(
                text = "Watch Instead",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = ClayTheme.colors.ink,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Swap fragmented 15-second clips for engaging, long-form content on YouTube.",
                fontFamily = WorkSansFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        items(sortedCategories) { category ->
            PrescriptionSlipClayCard(
                category = category,
                onClick = {
                    onSwapTapped()
                    IntentHelper.openYouTubeSearch(context, category.searchQuery)
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Clinical prescription slip rendered on soft molded clay with washi tape Rx tab.
 */
@Composable
private fun PrescriptionSlipClayCard(
    category: PrescriptionCategory,
    onClick: () -> Unit
) {
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        tabLabel = category.rxCode,
        tabPosition = LabTabPosition.TOP_RIGHT,
        contentPadding = 18.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryInkIcon(type = category.iconType, tint = ClayTheme.colors.ink, size = 30.dp)
            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = ClayTheme.colors.ink
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.subtitle,
                    fontFamily = WorkSansFontFamily,
                    fontSize = 13.sp,
                    color = ClayTheme.colors.inkMuted
                )
            }
            Text(
                text = "DISPENSE ↗",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = LabGreen
            )
        }
    }
}
