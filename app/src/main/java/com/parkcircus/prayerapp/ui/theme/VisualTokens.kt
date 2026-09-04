package com.parkcircus.prayerapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Suppress("unused")
object AwkatVisualTokens {
    val pageHorizontalPadding = 12.dp
    val sectionSpacing = 10.dp
    val cardRadius = 16.dp
    val innerRadius = 12.dp
    val compactRadius = 8.dp
    val borderWidth = 1.dp

    @Composable
    fun cardColors() = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    )

    @Composable
    fun cardBorder(accent: Boolean = false) = BorderStroke(
        borderWidth,
        if (accent) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    )

    @Composable
    fun subduedText() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)

    @Composable
    fun mutedSurface() = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)

    fun shape(radius: androidx.compose.ui.unit.Dp = cardRadius) = RoundedCornerShape(radius)
}

@Suppress("unused")
val SolarAmber = Color(0xFFFBBF24)
@Suppress("unused")
val SolarCoral = Color(0xFFF97316)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AwkatTooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    TooltipBox(
        modifier = modifier,
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(text) } },
        state = rememberTooltipState(),
        content = content
    )
}
