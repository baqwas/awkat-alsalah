package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.PrayerAlertSetting
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.text.SimpleDateFormat
import java.util.*
import com.parkcircus.prayerapp.ui.theme.AwkatTooltip
import com.parkcircus.prayerapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import com.parkcircus.prayerapp.feedback.HapticFeedback
import com.parkcircus.prayerapp.ui.util.rememberSystemPowerSaverEnabled

@Suppress("unused")
@Composable
fun PrayerRowItem(
    prayer: PrayerScheduleItem,
    modifier: Modifier = Modifier,
    isNext: Boolean = false,
    alertSetting: PrayerAlertSetting? = null,
    onToggleAlert: ((String, Boolean) -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val prayerKey = prayer.name.lowercase(Locale.ROOT)
    val isAlertActive = alertSetting?.enabled ?: false
    val formattedTime = SimpleDateFormat("hh:mm a", Locale.US).format(Date(prayer.timeMs))
    val powerSaverEnabled = rememberSystemPowerSaverEnabled()
    val breathingScale by rememberInfiniteTransition(label = "prayer row breathing").animateFloat(
        initialValue = 1f,
        targetValue = 1.008f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "prayer row scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (!powerSaverEnabled) {
                    scaleX = breathingScale
                    scaleY = breathingScale
                }
            }
            .clickable {
                HapticFeedback.click(context)
                onClick()
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isNext) Color(0xFF064E3B) else Color(0xFF0F172A)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = prayer.icon.ifEmpty { "🕌" },
                    fontSize = 20.sp
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = prayer.name,
                            fontWeight = if (isNext) FontWeight.Black else FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (isNext) Color(0xFF6EE7B7) else Color.White
                        )
                        if (isNext) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFF10B981),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.label_next_up),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (prayer.isPassed) {
                        Text(
                            text = stringResource(R.string.label_completed),
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formattedTime,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isNext) Color(0xFFFDE68A) else Color(0xFFA7F3D0)
                )

                if (onToggleAlert != null && !prayer.name.equals("Sunrise", ignoreCase = true)) {
                    Spacer(Modifier.width(8.dp))
                    AwkatTooltip(if (isAlertActive) "Disable prayer alert" else "Enable prayer alert") {
                        IconButton(
                            onClick = {
                                HapticFeedback.click(context)
                                onToggleAlert(prayerKey, !isAlertActive)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isAlertActive) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                contentDescription = if (isAlertActive) "Disable prayer alert" else "Enable prayer alert",
                                tint = if (isAlertActive) Color(0xFFFBBF24) else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}