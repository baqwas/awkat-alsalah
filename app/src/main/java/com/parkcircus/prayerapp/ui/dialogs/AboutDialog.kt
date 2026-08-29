package com.parkcircus.prayerapp.ui.dialogs

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // 2D Gradient Fill transitioning from Dark Green to Light Green
    val greenGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF022C22), // Deep forest green
            Color(0xFF064E3B), // Dark emerald green
            Color(0xFF047857), // Medium rich green
            Color(0xFF10B981)  // Light vibrant emerald green
        )
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(4.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            shadowElevation = 16.dp
        ) {
            Box(
                modifier = Modifier
                    .background(greenGradient)
                    .clip(RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Section
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🕌",
                            fontSize = 32.sp
                        )
                        Text(
                            text = "Awkat AlSalah",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Islamic Prayer Times",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFA7F3D0),
                            letterSpacing = 1.sp
                        )
                    }

                    HorizontalDivider(color = Color(0x33A7F3D0), thickness = 1.dp)

                    // Preamble
                    Text(
                        text = "Awkat AlSalah is an offline-capable Islamic prayer times application.",
                        fontSize = 12.sp,
                        color = Color(0xFFF1F5F9),
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // Key Capabilities (Core features without Meeus reference)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x33000000), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "KEY CAPABILITIES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFA7F3D0),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "• Offline astronomical solar position & twilight computation.\n• 7 global regional prayer calculation standards.\n• Sensor-fused real-time Qibla compass with Kaaba target lock.\n• Forbidden (Makruh) prayer window alerts & countdowns.\n• Voluntary prayers: Imsak, Ishraq, Duha, Midnight & Tahajjud.\n• Interactive World Map and Direct Geocoordinates input.",
                            fontSize = 11.sp,
                            color = Color.White,
                            lineHeight = 16.sp
                        )
                    }

                    // Acknowledgements Section (Specifically acknowledging Jean Meeus & Android Studio)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x33000000), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ACKNOWLEDGEMENTS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFDE047),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "• Jean Meeus — Astronomical solar calculations, solar declination, and equation of time algorithms.",
                            fontSize = 11.sp,
                            color = Color.White,
                            lineHeight = 15.sp
                        )
                        Text(
                            text = "• Android Studio — Modern Jetpack Compose, Kotlin coroutines, and Google Tensor tooling.",
                            fontSize = 11.sp,
                            color = Color.White,
                            lineHeight = 15.sp
                        )
                    }

                    // Permissions & Privacy Declaration
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x33000000), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "PERMISSIONS & PRIVACY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFA7F3D0),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "• Location: Computes solar angles & Qibla bearing.\n• Notifications & Alarms: Delivers exact Adhan alerts.\n• Sensors: Live magnetometer Qibla needle.\n• 100% Private: All calculation data remains purely on-device.",
                            fontSize = 11.sp,
                            color = Color(0xFFF1F5F9),
                            lineHeight = 16.sp
                        )
                    }

                    // Support Email Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x33000000), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "CONTACT & SUPPORT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFA7F3D0),
                            letterSpacing = 1.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:support@parkcircus.org")
                                        putExtra(Intent.EXTRA_SUBJECT, "Awkat AlSalah Support")
                                    }
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        // Ignore if no email client available
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "support@parkcircus.org",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textDecoration = TextDecoration.Underline
                            )
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email Support",
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Copyright & All Rights Reserved
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "2026 © ParkCircus Productions",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = "All Rights Reserved.",
                            fontSize = 10.sp,
                            color = Color(0xFFA7F3D0)
                        )
                    }

                    // Close Button
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF022C22)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "CLOSE",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = Color(0xFFA7F3D0)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureItem(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        color = Color(0xFFE2E8F0),
        lineHeight = 15.sp
    )
}
