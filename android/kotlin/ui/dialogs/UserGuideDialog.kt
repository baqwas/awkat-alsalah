package com.parkcircus.prayerapp.ui.dialogs

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

data class GuideSection(
    val id: String,
    val category: String,
    val icon: String,
    val title: String,
    val subtitle: String,
    val content: @Composable () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserGuideDialog(
    onDismiss: () -> Unit,
    onOpenParameters: (() -> Unit)? = null,
    onOpenLocation: (() -> Unit)? = null,
    onOpenAlerts: (() -> Unit)? = null
) {
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedSectionId by remember { mutableStateOf<String?>("quick_start") }

    val categories = listOf("All", "Quick Start", "Calculation", "Qibla", "Times", "Alerts", "FAQ")

    // Full Guide Content Sections
    val allSections = remember {
        listOf(
            GuideSection(
                id = "quick_start",
                category = "Quick Start",
                icon = "✨",
                title = "Quick Start in 3 Easy Steps",
                subtitle = "Everything you need to get accurate prayer times immediately",
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StepCard(
                            stepNumber = "1",
                            title = "Set Your Location",
                            description = "Tap the Location icon (or bottom Map tab) to auto-detect your coordinates with GPS, or pick from our world city presets."
                        )
                        StepCard(
                            stepNumber = "2",
                            title = "Confirm Regional Method",
                            description = "By default, your region's standard method (e.g., ISNA for North America, Karachi for South Asia) is used. Customize anytime in Settings."
                        )
                        StepCard(
                            stepNumber = "3",
                            title = "Enable Prayer Alerts",
                            description = "Turn on notifications and Pre-Adhan reminders so you get gentle audio alerts and preparation time for Wudu before each prayer."
                        )
                    }
                }
            ),
            GuideSection(
                id = "calc_methods",
                category = "Calculation",
                icon = "🌍",
                title = "Regional Calculation Methods",
                subtitle = "Find the exact standard followed by your local mosques",
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "While Dhuhr, Sunrise, and Maghrib are identical worldwide, Fajr and Isha depend on twilight angles standardized by regional Islamic authorities:",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            lineHeight = 16.sp
                        )

                        RegionalMethodCard(
                            flag = "🇺🇸 🇨🇦",
                            region = "North America (USA & Canada)",
                            methodName = "ISNA (Islamic Society of North America)",
                            angles = "Fajr 15° • Isha 15°",
                            note = "De facto standard across mosques and Islamic centers in the US and Canada."
                        )

                        RegionalMethodCard(
                            flag = "🇸🇦 🇦🇪",
                            region = "Saudi Arabia & Arabian Gulf",
                            methodName = "Umm al-Qura University, Makkah",
                            angles = "Fajr 18.5° • Isha 90m (120m Ramadan)",
                            note = "Official calendar for Saudi Arabia, UAE, Qatar, Bahrain, Kuwait, and Oman."
                        )

                        RegionalMethodCard(
                            flag = "🇵🇰 🇮🇳 🇧🇩",
                            region = "South Asia (Pakistan, India, Bangladesh)",
                            methodName = "Univ. of Islamic Sciences, Karachi",
                            angles = "Fajr 18° • Isha 18°",
                            note = "Standard across the subcontinent, Afghanistan, and regional diaspora mosques."
                        )

                        RegionalMethodCard(
                            flag = "🇪🇬 🇲🇾 🇮🇩",
                            region = "Egypt, East Africa, SE Asia",
                            methodName = "Egyptian General Authority of Survey",
                            angles = "Fajr 19.5° • Isha 17.5°",
                            note = "Standard in Egypt, Sudan, Levant, and widely used in Malaysia & Indonesia."
                        )

                        RegionalMethodCard(
                            flag = "🇬🇧 🇪🇺",
                            region = "UK & Western Europe",
                            methodName = "Muslim World League (MWL)",
                            angles = "Fajr 18° • Isha 17°",
                            note = "Widely recommended across the United Kingdom and Continental Europe."
                        )

                        RegionalMethodCard(
                            flag = "🇹🇷",
                            region = "Turkey & Turkish Diaspora",
                            methodName = "Diyanet İşleri Başkanlığı",
                            angles = "Fajr 18° • Isha 17°",
                            note = "Official standard in Turkey and affiliated European community mosques."
                        )

                        RegionalMethodCard(
                            flag = "🇮🇷",
                            region = "Iran & Shia Communities",
                            methodName = "Institute of Geophysics, Univ. of Tehran",
                            angles = "Fajr 17.7° • Maghrib 4.5°",
                            note = "Standard for Shia jurisprudence based on twilight and post-sunset glow."
                        )

                        if (onOpenParameters != null) {
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = onOpenParameters,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("CHANGE CALCULATION METHOD", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            ),
            GuideSection(
                id = "asr_madhab",
                category = "Calculation",
                icon = "⏳",
                title = "Asr Prayer Juristic Rule (Madhab)",
                subtitle = "Standard vs. Hanafi shadow calculations",
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "The time for Asr begins based on the length of an object's shadow relative to its midday shadow:",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF0B132B),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    "Standard (Shafi'i, Maliki, Hanbali, Ja'fari)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFFA7F3D0)
                                )
                                Text(
                                    "• Shadow factor: 1× object length\n• Starts earlier. Followed by the majority of the Muslim world and North America.",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF0B132B),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    "Hanafi",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFFFBBF24)
                                )
                                Text(
                                    "• Shadow factor: 2× object length\n• Starts approximately 45–60 minutes later. Widely observed in South Asia, Turkey, and Central Asia.",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            ),
            GuideSection(
                id = "qibla_guide",
                category = "Qibla",
                icon = "🧭",
                title = "Qibla Compass & Direction Guide",
                subtitle = "How to hold, align, and calibrate for the Kaaba",
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoCalloutCard(
                            emoji = "📱",
                            title = "How to Hold Your Phone",
                            body = "Hold your phone flat in the palm of your hand, level with the floor (like holding a plate). Keep away from large metal objects, laptop power bricks, or magnetic phone covers."
                        )

                        InfoCalloutCard(
                            emoji = "🕋",
                            title = "Target Lock & Confirmation",
                            body = "Rotate your body until the Kaaba Needle (🕋) points straight up to match the top notch. When aligned within ±3°:\n• The dial ring glows bright emerald green.\n• An 'ALIGNED WITH KAABA' badge appears.\n• Your phone delivers a gentle buzz (vibration) confirming alignment."
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF064E3B).copy(alpha = 0.5f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🔄", fontSize = 16.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Figure-8 Calibration",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFFA7F3D0)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "If sensor accuracy shows 'Low' or sluggish, wave your phone smoothly in the air in a horizontal Figure-8 (∞) motion for 3 seconds to instantly recalibrate.",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            ),
            GuideSection(
                id = "makruh_times",
                category = "Times",
                icon = "⚠️",
                title = "Forbidden (Makruh) Prayer Windows",
                subtitle = "The 3 brief daily intervals when voluntary prayers are discouraged",
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "During these three daily windows, voluntary (Nafal) prayers are prohibited. A red warning banner automatically appears on your dashboard with a live countdown:",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            lineHeight = 16.sp
                        )

                        MakruhWindowCard(
                            title = "1. Post-Sunrise (Shuruq)",
                            time = "~15 to 18 min after Sunrise",
                            explanation = "From sunrise until the sun climbs a spear's height (~3° above the horizon). Once cleared, Ishraq begins."
                        )

                        MakruhWindowCard(
                            title = "2. Solar Zenith (Istiwa / Zawal)",
                            time = "~8 to 10 min before Dhuhr",
                            explanation = "When the sun reaches its highest meridian peak right before declining into Dhuhr."
                        )

                        MakruhWindowCard(
                            title = "3. Pre-Sunset (Ghurub)",
                            time = "~15 min before Maghrib",
                            explanation = "When the sun turns pale yellow/red until it fully sets below the horizon."
                        )

                        Text(
                            text = "📌 Note: Routine remembrance (Dhikr), supplications (Dua), and Quran recitation remain completely permissible during these windows.",
                            fontSize = 10.sp,
                            color = Color(0xFFFBBF24)
                        )
                    }
                }
            ),
            GuideSection(
                id = "voluntary_times",
                category = "Times",
                icon = "🌙",
                title = "Voluntary Prayers & Fasting Schedule",
                subtitle = "Imsak, Ishraq, Duha, Islamic Midnight, and Tahajjud",
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        VoluntaryTimeItem(
                            emoji = "🥣",
                            title = "Imsak (Suhoor Fasting Cutoff)",
                            timeInfo = "10 minutes before Fajr",
                            desc = "The safety cutoff to conclude your pre-dawn meal (Suhoor) and intend fasting before dawn."
                        )
                        VoluntaryTimeItem(
                            emoji = "🌅",
                            title = "Ishraq (Post-Sunrise Prayer)",
                            timeInfo = "15–20 min after Sunrise",
                            desc = "Offered as 2 or 4 Rak'ahs after the post-sunrise forbidden window clears."
                        )
                        VoluntaryTimeItem(
                            emoji = "☀️",
                            title = "Chasht / Duha (Forenoon Prayer)",
                            timeInfo = "Midway between Sunrise & Dhuhr (~9:30 AM – 11:30 AM)",
                            desc = "The Prayer of the Penitent (Salat al-Awwabin), offered when morning warmth spreads."
                        )
                        VoluntaryTimeItem(
                            emoji = "⏱️",
                            title = "Islamic Midnight (Nisf al-Layl)",
                            timeInfo = "Exact midpoint between Maghrib & Fajr",
                            desc = "Marks the preferred conclusion for praying Isha without delay."
                        )
                        VoluntaryTimeItem(
                            emoji = "🌌",
                            title = "Tahajjud / Qiyam al-Layl",
                            timeInfo = "Last Third of the Night until Fajr",
                            desc = "The most spiritually elevated hours for night vigil, sincere repentance, and answered Dua."
                        )
                    }
                }
            ),
            GuideSection(
                id = "alerts_guide",
                category = "Alerts",
                icon = "🔔",
                title = "Alerts, Sounds & Wudu Preparation",
                subtitle = "Pre-Adhan chimes, custom audio, and Android battery tips",
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoCalloutCard(
                            emoji = "💧",
                            title = "Pre-Adhan Wudu Reminder",
                            body = "Set a 10 or 15-minute advance reminder in the Alerts menu. You will hear a gentle chime giving you ample time to perform ablution (Wudu) and prepare for prayer."
                        )

                        InfoCalloutCard(
                            emoji = "🕌",
                            title = "Custom Adhan Audio Choices",
                            body = "Choose from authentic Makkah, Madinah, or Al-Aqsa Adhans, gentle Takbeer, or subtle modern chimes for each individual prayer."
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1E293B),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    "🔋 Android Battery Optimization Tip",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFFFBBF24)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "To ensure alerts ring accurately when your phone is asleep, allow Awkat AlSalah to run in the background (Disable Battery Saver restriction in Android Settings > Apps).",
                                    fontSize = 10.sp,
                                    color = Color.LightGray,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        if (onOpenAlerts != null) {
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = onOpenAlerts,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("CONFIGURE ALERTS & SOUNDS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            ),
            GuideSection(
                id = "faq_section",
                category = "FAQ",
                icon = "❓",
                title = "Frequently Asked Questions",
                subtitle = "Quick answers to common questions",
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FaqItem(
                            question = "Why does the app differ by 1–2 minutes from my local mosque?",
                            answer = "Some mosques manually add a 1 to 2-minute safety buffer (Ihtiyat) before publishing printed schedules. Awkat AlSalah calculates the exact astronomical time down to the second."
                        )
                        FaqItem(
                            question = "Can I use the app completely offline while traveling?",
                            answer = "Yes! All astronomical calculations, Qibla geometry, and notifications operate 100% offline without needing an active internet connection."
                        )
                        FaqItem(
                            question = "How does the compass know where Makkah is?",
                            answer = "It computes the Great-Circle geodesic azimuth from your current latitude/longitude to the exact coordinates of the Kaaba (21.4225° N, 39.8262° E)."
                        )
                    }
                }
            )
        )
    }

    // Filtered list based on Search & Category
    val filteredSections = remember(searchQuery, selectedCategory) {
        allSections.filter { section ->
            val matchesCategory = (selectedCategory == "All" || section.category.equals(selectedCategory, ignoreCase = true))
            val matchesSearch = searchQuery.isBlank() ||
                    section.title.contains(searchQuery, ignoreCase = true) ||
                    section.subtitle.contains(searchQuery, ignoreCase = true) ||
                    section.category.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF020617),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📖", fontSize = 22.sp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "Awkat AlSalah Guide",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                "Clear answers & regional recommendations",
                                fontSize = 10.sp,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search guide (e.g., ISNA, Qibla, Makruh, Wudu)...", fontSize = 11.sp, color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(14.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF34D399),
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedContainerColor = Color(0xFF0B132B),
                        unfocusedContainerColor = Color(0xFF0B132B)
                    )
                )

                Spacer(Modifier.height(8.dp))

                // Category Filter Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.take(5).forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) Color(0xFF34D399) else Color(0xFF0F172A),
                            modifier = Modifier
                                .clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                color = if (isSelected) Color(0xFF020617) else Color.LightGray,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Accordion Sections List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredSections, key = { it.id }) { section ->
                        val isExpanded = expandedSectionId == section.id

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isExpanded) Color(0xFF0B132B) else Color(0xFF0F172A),
                            border = if (isExpanded) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.5f)) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(tween(250))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Accordion Header Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedSectionId = if (isExpanded) null else section.id
                                        }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(section.icon, fontSize = 18.sp)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = section.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (isExpanded) Color(0xFFA7F3D0) else Color.White
                                            )
                                            Text(
                                                text = section.subtitle,
                                                fontSize = 10.sp,
                                                color = Color.Gray,
                                                maxLines = if (isExpanded) Int.MAX_VALUE else 1
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = if (isExpanded) Color(0xFF34D399) else Color.Gray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Expanded Content
                                if (isExpanded) {
                                    HorizontalDivider(color = Color(0x1FFFFFFF))
                                    Box(modifier = Modifier.padding(12.dp)) {
                                        section.content()
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Footer Actions: Share Guide & Done Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    "Awkat AlSalah - Prayer Times & Regional Guide"
                                )
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    """
                                    🕌 Awkat AlSalah - Quick Prayer & Qibla Guide
                                    
                                    🌍 Recommended Regional Methods:
                                    • North America: ISNA (Fajr 15°, Isha 15°)
                                    • Arabian Peninsula: Umm al-Qura, Makkah
                                    • South Asia: Univ. of Islamic Sciences, Karachi
                                    • UK & Europe: Muslim World League (MWL)
                                    • Egypt & SE Asia: Egyptian General Survey
                                    
                                    🧭 Qibla Compass Alignment:
                                    Hold phone flat in hand like a plate. Turn until the Kaaba Needle (🕋) matches the top notch. The rim turns glowing green with a gentle vibration when aligned.
                                    
                                    ⚠️ 3 Forbidden (Makruh) Times:
                                    1. Post-Sunrise (~15m after Sunrise)
                                    2. Solar Zenith (~10m before Dhuhr)
                                    3. Pre-Sunset (~15m before Maghrib)
                                    """.trimIndent()
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Guide Summary"))
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFFA7F3D0), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share Guide", color = Color(0xFFA7F3D0), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("CLOSE", color = Color(0xFF020617), fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Sub-components for clean modular rendering inside the guide
// -------------------------------------------------------------

@Composable
private fun StepCard(stepNumber: String, title: String, description: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0B132B),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color(0xFF34D399), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stepNumber,
                    color = Color(0xFF020617),
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                Spacer(Modifier.height(2.dp))
                Text(description, fontSize = 11.sp, color = Color.LightGray, lineHeight = 15.sp)
            }
        }
    }
}

@Composable
private fun RegionalMethodCard(
    flag: String,
    region: String,
    methodName: String,
    angles: String,
    note: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF040814),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x2234D399)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(flag, fontSize = 14.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(region, fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color.White)
                }
                Text(
                    angles,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = Color(0xFF34D399),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(methodName, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFA7F3D0))
            Spacer(Modifier.height(2.dp))
            Text(note, fontSize = 10.sp, color = Color.Gray, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun InfoCalloutCard(emoji: String, title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0B132B),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
            Text(emoji, fontSize = 18.sp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                Spacer(Modifier.height(2.dp))
                Text(body, fontSize = 11.sp, color = Color.LightGray, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun MakruhWindowCard(title: String, time: String, explanation: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF260505),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color(0xFFFCA5A5))
                Text(time, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF87171))
            }
            Spacer(Modifier.height(3.dp))
            Text(explanation, fontSize = 10.sp, color = Color.LightGray, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun VoluntaryTimeItem(emoji: String, title: String, timeInfo: String, desc: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0B132B),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
            Text(emoji, fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFA7F3D0))
                    Text(timeInfo, fontSize = 9.sp, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(2.dp))
                Text(desc, fontSize = 10.sp, color = Color.LightGray, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF040814),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                "Q: $question",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "A: $answer",
                fontSize = 10.sp,
                color = Color(0xFFA7F3D0),
                lineHeight = 15.sp
            )
        }
    }
}
