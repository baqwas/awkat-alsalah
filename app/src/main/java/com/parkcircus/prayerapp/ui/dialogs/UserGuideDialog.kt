package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserGuideDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("Astronomical Fiqh Guide", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.White)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Fajr (Subh Sadiq)", fontWeight = FontWeight.Bold, color = Color(0xFF34D399), fontSize = 13.sp)
                Text("Astronomical dawn begins when the sun center is 18.0° to 19.5° below the eastern horizon. True dawn spreads horizontally across the skyline.", fontSize = 11.sp, color = Color.LightGray)

                Text("2. Sunrise (Shuruq)", fontWeight = FontWeight.Bold, color = Color(0xFF34D399), fontSize = 13.sp)
                Text("The moment the upper limb of the sun appears on the eastern horizon (0.833° depression due to refraction).", fontSize = 11.sp, color = Color.LightGray)

                Text("3. Dhuhr (Zawal)", fontWeight = FontWeight.Bold, color = Color(0xFF34D399), fontSize = 13.sp)
                Text("Starts immediately after solar noon when the sun declines past the meridian zenith + 2 minutes precaution.", fontSize = 11.sp, color = Color.LightGray)

                Text("4. Asr (Shadow Ratio)", fontWeight = FontWeight.Bold, color = Color(0xFF34D399), fontSize = 13.sp)
                Text("• Standard (Shafi'i, Maliki, Hanbali): Object shadow = object height + noon shadow (1x).\n• Hanafi: Object shadow = 2x object height + noon shadow (2x).", fontSize = 11.sp, color = Color.LightGray)

                Text("5. Maghrib (Sunset)", fontWeight = FontWeight.Bold, color = Color(0xFF34D399), fontSize = 13.sp)
                Text("Occurs when the entire solar disk completely sets below the western horizon.", fontSize = 11.sp, color = Color.LightGray)

                Text("6. Isha (Twilight Fade)", fontWeight = FontWeight.Bold, color = Color(0xFF34D399), fontSize = 13.sp)
                Text("Disappearance of red twilight (Shafaq Ahmar, ~15°-17.5°) or white twilight (Shafaq Abyad, 18.0°). In Umm Al-Qura it is fixed at 90 minutes post-Maghrib.", fontSize = 11.sp, color = Color.LightGray)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0D1424),
        shape = RoundedCornerShape(16.dp)
    )
}