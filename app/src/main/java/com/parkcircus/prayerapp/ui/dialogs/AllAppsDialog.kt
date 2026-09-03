package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AppFeatureItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val badge: String = "",
    val action: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("unused")
@Composable
fun AllAppsDialog(
    onOpenCalculationParams: () -> Unit,
    onOpenLocationDialog: () -> Unit,
    onOpenAlertsDialog: () -> Unit,
    onOpenTabulationDialog: () -> Unit,
    onOpenCompassCalibration: () -> Unit,
    onOpenUserGuide: () -> Unit,
    onOpenAbout: () -> Unit,
    onDismiss: () -> Unit
) {
    val features = listOf(
        AppFeatureItem(
            title = "Multi-Day Tabulation",
            description = "Ephemeris table covering 7, 14, or 30 days of prayer times",
            icon = Icons.Default.DateRange,
            badge = "Schedule",
            action = {
                onDismiss()
                onOpenTabulationDialog()
            }
        ),
        AppFeatureItem(
            title = "Calculation & Asr Rules",
            description = "Configure Fajr/Isha twilight angles and Hanafi/Shafi'i school",
            icon = Icons.Default.Settings,
            badge = "Settings",
            action = {
                onDismiss()
                onOpenCalculationParams()
            }
        ),
        AppFeatureItem(
            title = "Adhan Alerts & Sounds",
            description = "Customize Makkah, Madinah, and subtle chime notification tones",
            icon = Icons.Default.Notifications,
            badge = "Audio",
            action = {
                onDismiss()
                onOpenAlertsDialog()
            }
        ),
        AppFeatureItem(
            title = "Location & Observatory",
            description = "GPS auto-fix, manual coordinates, or OpenStreetMap lookup",
            icon = Icons.Default.LocationOn,
            badge = "Geodesic",
            action = {
                onDismiss()
                onOpenLocationDialog()
            }
        ),
        AppFeatureItem(
            title = "Magnetometer Calibration",
            description = "Calibrate device magnetometer for Kaaba Qibla azimuth tracking",
            icon = Icons.Default.Explore,
            badge = "Sensor",
            action = {
                onDismiss()
                onOpenCompassCalibration()
            }
        ),
        AppFeatureItem(
            title = "Astronomical & Fiqh Guide",
            description = "Detailed guide on solar depression angles and Makruh windows",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            badge = "Manual",
            action = {
                onDismiss()
                onOpenUserGuide()
            }
        ),
        AppFeatureItem(
            title = "About AwkatAlsalah",
            description = "App version, licenses, offline astronomical ephemeris engine",
            icon = Icons.Default.Info,
            badge = "Info",
            action = {
                onDismiss()
                onOpenAbout()
            }
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Apps,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "Features & Tools Hub",
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                    Text(
                        "All Astronomical & Prayer Calculators",
                        fontSize = 11.sp,
                        color = Color(0xFFA7F3D0)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                features.forEach { feature ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { feature.action() },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFF064E3B),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = feature.icon,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = feature.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    if (feature.badge.isNotEmpty()) {
                                        Spacer(Modifier.width(6.dp))
                                        Surface(
                                            color = Color(0x3334D399),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = feature.badge,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF34D399),
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = feature.description,
                                    fontSize = 10.sp,
                                    color = Color.LightGray,
                                    lineHeight = 13.sp
                                )
                            }

                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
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