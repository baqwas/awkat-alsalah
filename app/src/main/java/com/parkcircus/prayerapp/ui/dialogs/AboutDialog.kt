package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.BuildConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("About AwkatAlsalah", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.White)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("AwkatAlsalah Prayer Times & Ephemeris", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                Text("Version ${BuildConfig.VERSION_NAME} (Production Engine)", fontSize = 11.sp, color = Color(0xFF34D399))
                Spacer(Modifier.height(4.dp))
                Text("• Fully autonomous offline Jean Meeus astronomical algorithms.", fontSize = 10.sp, color = Color.LightGray)
                Text("• Atomic NTP network time synchronization protocol.", fontSize = 10.sp, color = Color.LightGray)
                Text("• Geodesic Great-Circle Kaaba azimuth calculations.", fontSize = 10.sp, color = Color.LightGray)
                Text("• Built with Kotlin & Jetpack Compose.", fontSize = 10.sp, color = Color.LightGray)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0D1424),
        shape = RoundedCornerShape(16.dp)
    )
}