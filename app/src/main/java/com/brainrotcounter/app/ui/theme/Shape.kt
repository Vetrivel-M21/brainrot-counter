package com.brainrotcounter.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Clay Lab Shape Tokens (Soft organic, strictly no sharp corners except stamps)
val ClayCardRadius = 24.dp
val ClayButtonRadius = 20.dp
val ClayChipRadius = 16.dp
val ClayInputRadius = 16.dp
val ClayPillRadius = 999.dp

val ClayCardShape = RoundedCornerShape(ClayCardRadius)
val ClayButtonShape = RoundedCornerShape(ClayButtonRadius)
val ClayPillShape = RoundedCornerShape(percent = 50)
val ClayChipShape = RoundedCornerShape(ClayChipRadius)
val ClayInputShape = RoundedCornerShape(ClayInputRadius)

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = ClayChipShape,
    medium = ClayButtonShape,
    large = ClayCardShape,
    extraLarge = RoundedCornerShape(28.dp)
)
