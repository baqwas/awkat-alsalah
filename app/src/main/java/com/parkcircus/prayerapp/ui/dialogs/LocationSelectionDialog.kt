package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.SavedLocation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectionDialog(
    currentLat: Double,
    currentLng: Double,
    currentName: String,
    onLocationSelected: (Double, Double, String) -> Unit,
    onDismiss: () -> Unit
) {
    var placeNameInput by remember { mutableStateOf(currentName) }
    var latInput by remember { mutableStateOf(currentLat.toString()) }
    var lngInput by remember { mutableStateOf(currentLng.toString()) }
    var searchQuery by remember { mutableStateOf("") }

    val presetLocations = listOf(
        SavedLocation(name = "Royal Observatory, Greenwich", lat = 51.4769, lng = -0.0005, country = "United Kingdom"),
        SavedLocation(name = "Al-Masjid al-Haram, Mecca", lat = 21.4225, lng = 39.8262, country = "Saudi Arabia"),
        SavedLocation(name = "Al-Masjid an-Nabawi, Madinah", lat = 24.4672, lng = 39.6111, country = "Saudi Arabia"),
        SavedLocation(name = "Al-Aqsa Mosque, Jerusalem", lat = 31.7761, lng = 35.2358, country = "Palestine"),
        SavedLocation(name = "Cairo Observatory, Egypt", lat = 30.0444, lng = 31.2357, country = "Egypt"),
        SavedLocation(name = "Istanbul Grand Mosque, Turkey", lat = 41.0082, lng = 28.9784, country = "Turkey"),
        SavedLocation(name = "Karachi Jamia Observatory, Pakistan", lat = 24.8607, lng = 67.0011, country = "Pakistan"),
        SavedLocation(name = "London Central Mosque, UK", lat = 51.5283, lng = -0.1648, country = "United Kingdom"),
        SavedLocation(name = "Islamic Cultural Center, New York", lat = 40.7870, lng = -73.9515, country = "USA")
    )

    val filteredLocations = remember(searchQuery) {
        if (searchQuery.isBlank()) presetLocations
        else presetLocations.filter {
            it.name.contains(searchQuery, ignoreCase = true) || it.country.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        "Observatory & Coordinates",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Text(
                        "Astronomical Geodesic Position",
                        fontSize = 10.sp,
                        color = Color(0xFFA7F3D0)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Preset search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search preset holy sites / observatories", fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF10B981),
                        unfocusedBorderColor = Color(0x3334D399)
                    )
                )

                // Presets list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredLocations) { loc ->
                        val isCurrent = loc.name.equals(placeNameInput, ignoreCase = true)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    placeNameInput = "${loc.name}, ${loc.country}"
                                    latInput = loc.latitude.toString()
                                    lngInput = loc.longitude.toString()
                                },
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) Color(0xFF064E3B) else Color(0xFF0F172A)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(loc.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("${loc.country} (${loc.latitude}°, ${loc.longitude}°)", fontSize = 9.sp, color = Color.LightGray)
                                }
                                if (isCurrent) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0x2234D399), thickness = 1.dp)

                Text(
                    "MANUAL COORDINATES / CUSTOM LOCATION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399),
                    letterSpacing = 1.sp
                )

                OutlinedTextField(
                    value = placeNameInput,
                    onValueChange = { placeNameInput = it },
                    label = { Text("Location / City Name", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = latInput,
                        onValueChange = { latInput = it },
                        label = { Text("Latitude (°)", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = lngInput,
                        onValueChange = { lngInput = it },
                        label = { Text("Longitude (°)", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedLat = latInput.toDoubleOrNull() ?: currentLat
                    val parsedLng = lngInput.toDoubleOrNull() ?: currentLng
                    onLocationSelected(parsedLat, parsedLng, placeNameInput.ifBlank { "Custom Location" })
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("Set Location", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0D1424),
        shape = RoundedCornerShape(16.dp)
    )
}