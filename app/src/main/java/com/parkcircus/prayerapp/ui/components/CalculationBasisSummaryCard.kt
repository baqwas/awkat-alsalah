package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.ui.theme.AwkatVisualTokens

@Composable
fun CalculationBasisSummaryCard(
    location: String,
    authority: String,
    shadowRule: String,
    onLocationClick: () -> Unit,
    onAuthorityClick: () -> Unit,
    onShadowRuleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AwkatVisualTokens.shape(14.dp),
        colors = AwkatVisualTokens.cardColors(),
        border = AwkatVisualTokens.cardBorder()
    ) {
        Column {
            SummaryRow("Location", location, Icons.Default.LocationOn, Color(0xFF34D399), onLocationClick)
            SummaryRow("Calculation authority", authority, Icons.Default.Tune, Color(0xFF60A5FA), onAuthorityClick)
            SummaryRow("Asr shadow rule", shadowRule, Icons.Default.WbSunny, Color(0xFFFBBF24), onShadowRuleClick)
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = tint.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(7.dp).size(17.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = Color(0xFF91A8C1), fontSize = 9.sp)
            Text(value, color = Color.White, fontSize = 12.sp)
        }
        Text("›", color = tint, fontSize = 20.sp)
    }
}
