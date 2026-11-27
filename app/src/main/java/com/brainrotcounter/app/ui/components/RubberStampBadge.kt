package com.brainrotcounter.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.domain.SpecimenRank
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.InkLight
import com.brainrotcounter.app.ui.theme.InkMutedLight
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.StampRed

/**
 * Rubber Stamp Badge (slightly rotated, e.g. -4 deg, stamped laboratory ink aesthetic)
 * Displays the specimen's current scientific rank based on under-limit streaks.
 */
@Composable
fun RubberStampBadge(
    rank: SpecimenRank,
    modifier: Modifier = Modifier,
    rotation: Float = -4f
) {
    val stampColor = when (rank) {
        SpecimenRank.CHIEF_PATHOLOGIST -> ClayTheme.colors.green
        SpecimenRank.SENIOR_INVESTIGATOR -> ClayTheme.colors.green
        SpecimenRank.STAFF_SCIENTIST -> ClayTheme.colors.ink
        SpecimenRank.RESEARCH_ASSISTANT -> ClayTheme.colors.ink
        SpecimenRank.LAB_INTERN -> ClayTheme.colors.inkMuted
    }

    Box(
        modifier = modifier
            .rotate(rotation)
            .background(stampColor.copy(alpha = 0.08f), RoundedCornerShape(3.dp))
            .border(1.8.dp, stampColor, RoundedCornerShape(3.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                InkStarIcon(tint = stampColor.copy(alpha = 0.75f), size = 8.dp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "SPECIMEN RANK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    ),
                    color = stampColor.copy(alpha = 0.75f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                InkStarIcon(tint = stampColor.copy(alpha = 0.75f), size = 8.dp)
            }
            Text(
                text = rank.title.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 1.2.sp
                ),
                color = stampColor
            )
        }
    }
}
