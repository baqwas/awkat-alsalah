package com.parkcircus.prayerapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.data.GeocodedLocation
import com.parkcircus.prayerapp.data.GeocodingService
import com.parkcircus.prayerapp.ui.components.OpenStreetMapComposeView
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MapScreen(
    viewModel: PrayerViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val geocodingService = remember { GeocodingService(context) }

    val latitude by viewModel.latitude.collectAsState()
    val longitude by viewModel.longitude.collectAsState()
    val placeName by viewModel.placeName.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<GeocodedLocation>>(emptyList()) }

    val darkBg = Color(0xFF030712)
    val cardBg = Color(0xFF090F1D)
    val emeraldAccent = Color(0xFF10B981)
    val emeraldNeon = Color(0xFF34D399)

    fun performSearch() {
        if (searchQuery.isBlank()) return
        keyboard?.hide()
        isSearching = true
        searchResults = emptyList()

        scope.launch {
            val results = geocodingService.searchCity(searchQuery)
            isSearching = false
            if (results.isNotEmpty()) {
                val first = results.first()
                viewModel.setLocation(first.latitude, first.longitude, first.name)
                searchResults = results
                Toast.makeText(context, "Applied: ${first.name}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Location not found. Please try another name.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(darkBg)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- 1. City Search & Geocoding Card ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(cardBg)
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = emeraldAccent, modifier = Modifier.size(16.dp))
                        Text(
                            text = "CITY SEARCH & GEOCODING",
                            color = emeraldAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "e.g. Mt. Rainier, WA",
                        color = Color(0xFF64748B),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Search Text Field with correct inner padding preventing any text clipping
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search city... (e.g. Cairo, London)",
                                color = Color(0xFF64748B),
                                fontSize = 12.5.sp
                            )
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 13.sp,
                            color = Color.White
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { performSearch() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF0F172A),
                            unfocusedContainerColor = Color(0xFF0F172A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = emeraldAccent,
                            unfocusedBorderColor = Color(0xFF334155)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Button(
                        onClick = { performSearch() },
                        enabled = !isSearching,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (isSearching) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = emeraldAccent, strokeWidth = 2.dp)
                        } else {
                            Text("Search", color = Color(0xFF93C5FD), fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // If multiple results returned
                if (searchResults.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Suggested Matches:", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        searchResults.take(3).forEach { res ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0F172A))
                                    .clickable {
                                        viewModel.setLocation(res.latitude, res.longitude, res.name)
                                        searchResults = emptyList()
                                        searchQuery = ""
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(res.name, color = Color.White, fontSize = 11.sp, maxLines = 1)
                                Text("Select", color = emeraldNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- 2. Interactive Location Map Header & Saved Status ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(cardBg)
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = emeraldAccent, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Interactive Location Map",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFF064E3B), RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFF059669), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "✓ Saved in Places",
                            color = emeraldNeon,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Coordinates & Calculation Basis Micro-Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF050B14))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CALCULATING COORDINATES",
                                color = Color(0xFF64748B),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(modifier = Modifier.size(5.dp).background(emeraldNeon, CircleShape))
                                Text(
                                    text = "SAVED ON EXIT",
                                    color = emeraldNeon,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Text(
                            text = placeName,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val latDir = if (latitude >= 0) "N" else "S"
                            val lngDir = if (longitude >= 0) "E" else "W"
                            val latStr = String.format(Locale.US, "%.4f°%s", kotlin.math.abs(latitude), latDir)
                            val lngStr = String.format(Locale.US, "%.4f°%s", kotlin.math.abs(longitude), lngDir)

                            Text(
                                text = "Lat: $latStr • Lng: $lngStr",
                                color = emeraldNeon,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Calculation Basis",
                                color = Color(0xFF64748B),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // --- 3. Full Touch-Interactive OpenStreetMap View ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
        ) {
            OpenStreetMapComposeView(
                latitude = latitude,
                longitude = longitude,
                placeName = placeName,
                onLocationSelected = { newLat, newLng ->
                    scope.launch {
                        val resolvedName = geocodingService.reverseGeocode(newLat, newLng)
                        viewModel.setLocation(newLat, newLng, resolvedName)
                    }
                }
            )
        }
    }
}