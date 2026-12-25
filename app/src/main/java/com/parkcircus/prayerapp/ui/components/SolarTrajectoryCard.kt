package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.core.SolarPhaseSnapshot
import com.parkcircus.prayerapp.ui.theme.AwkatVisualTokens
import java.util.Locale
import kotlin.math.sin

@Composable
fun SolarTrajectoryCard(
    snapshot: SolarPhaseSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = AwkatVisualTokens.shape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF171513)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4A3010))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xFF3B2505),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFB7791F))
            ) {
                Icon(
                    Icons.Default.WbSunny,
                    contentDescription = "Solar trajectories",
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.padding(9.dp).size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Trajectories", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Surface(color = Color(0xFF552800), shape = RoundedCornerShape(999.dp)) {
                        Text(
                            "On Demand",
                            color = Color(0xFFFFC857),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text("Diurnal horizon arcs", color = Color(0xFFACA5A0), fontSize = 11.sp)
            }
            Box(Modifier.width(84.dp).height(42.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val baseline = size.height * 0.82f
                    val path = androidx.compose.ui.graphics.Path()
                    for (i in 0..24) {
                        val x = size.width * i / 24f
                        val y = baseline - sin(Math.PI * i / 24.0).toFloat() * size.height * 0.62f
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, Color(0xFFF59E0B), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                    drawLine(Color(0xFF604A20), Offset(0f, baseline), Offset(size.width, baseline), 1.dp.toPx())
                    val currentX = size.width * snapshot.cycleProgress
                    val currentY = baseline - sin(Math.PI * snapshot.cycleProgress).toFloat() * size.height * 0.62f
                    drawCircle(Color(0xFFFFC857), 4.dp.toPx(), Offset(currentX, currentY))
                }
            }
            Text("⌄", color = Color(0xFFFBBF24), fontSize = 20.sp, modifier = Modifier.padding(start = 6.dp))
        }
    }
}
