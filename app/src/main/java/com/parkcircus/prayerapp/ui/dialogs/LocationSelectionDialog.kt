package com.parkcircus.prayerapp.ui.dialogs

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

val PRESET_ISLAMIC_CITIES = listOf(
    Triple("Al-Masjid al-Haram, Mecca", 21.4225, 39.8262),
    Triple("Al-Masjid an-Nabawi, Medina", 24.4672, 39.6111),
    Triple("Al-Aqsa Mosque, Jerusalem", 31.7761, 35.2358),
    Triple("Cairo, Egypt", 30.0444, 31.2357),
    Triple("Istanbul, Turkey", 41.0082, 28.9784),
    Triple("London, United Kingdom", 51.5074, -0.1278),
    Triple("New York, United States", 40.7128, -74.0060),
    Triple("Dallas, TX, United States", 32.7767, -96.7970),
    Triple("Kolkata, India", 22.5726, 88.3639),
    Triple("Karachi, Pakistan", 24.8607, 67.0011),
    Triple("Jakarta, Indonesia", -6.2088, 106.8456)
)

data class GeocodeSearchResult(
    val displayName: String,
    val latitude: Double,
    val longitude: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("ClickableViewAccessibility")
@Composable
fun LocationSelectionDialog(
    currentLatitude: Double,
    currentLongitude: Double,
    currentCityName: String,
    onLocationConfirmed: (lat: Double, lng: Double, cityName: String) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedLat by remember { mutableDoubleStateOf(currentLatitude) }
    var selectedLng by remember { mutableDoubleStateOf(currentLongitude) }
    var selectedCityName by remember { mutableStateOf(currentCityName) }
    var selectedTab by remember { mutableIntStateOf(0) }

    // Place Search State
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<GeocodeSearchResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    // Manual Coordinates State
    var inputLatStr by remember { mutableStateOf(String.format(Locale.US, "%.6f", currentLatitude)) }
    var inputLngStr by remember { mutableStateOf(String.format(Locale.US, "%.6f", currentLongitude)) }
    var inputNameStr by remember { mutableStateOf(currentCityName) }
    var coordError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
    }

    // Dual Geocoder: Android native Geocoder + OpenStreetMap Nominatim Fallback
    fun performSearch(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return
        isSearching = true
        searchError = null
        keyboardController?.hide()

        coroutineScope.launch(Dispatchers.IO) {
            val results = mutableListOf<GeocodeSearchResult>()

            // 1. Try Android Native Geocoder first
            try {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocationName(cleanQuery, 6)
                    addresses?.forEach { addr ->
                        val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: addr.featureName
                        val country = addr.countryName
                        val display = if (city != null && country != null && !city.contains(country)) {
                            "$city, $country"
                        } else {
                            city ?: country ?: addr.getAddressLine(0) ?: cleanQuery
                        }
                        results.add(GeocodeSearchResult(display, addr.latitude, addr.longitude))
                    }
                }
            } catch (e: Exception) {
                // Fallback to OSM Nominatim
            }

            // 2. OpenStreetMap Nominatim Web API Fallback (Guaranteed to work everywhere)
            if (results.isEmpty()) {
                try {
                    val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
                    val url = URL("https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=6&addressdetails=1")
                    val connection = (url.openConnection() as HttpURLConnection).apply {
                        connectTimeout = 5000
                        readTimeout = 5000
                        setRequestProperty("User-Agent", "AwkatAlsalahPrayerApp/1.0")
                    }
                    if (connection.responseCode == 200) {
                        val reader = BufferedReader(InputStreamReader(connection.inputStream))
                        val response = reader.readText()
                        reader.close()
                        val jsonArray = JSONArray(response)
                        for (i in 0 until jsonArray.length()) {
                            val obj = jsonArray.getJSONObject(i)
                            val name = obj.optString("display_name", cleanQuery)
                            val lat = obj.getDouble("lat")
                            val lon = obj.getDouble("lon")
                            // Shorten display name to first 3 segments
                            val shortName = name.split(",").take(3).joinToString(",").trim()
                            results.add(GeocodeSearchResult(shortName, lat, lon))
                        }
                    }
                } catch (e: Exception) {
                    // Ignored
                }
            }

            withContext(Dispatchers.Main) {
                isSearching = false
                searchResults = results
                if (results.isNotEmpty()) {
                    // Auto-select top match immediately
                    val top = results.first()
                    selectedCityName = top.displayName
                    selectedLat = top.latitude
                    selectedLng = top.longitude
                    inputLatStr = String.format(Locale.US, "%.6f", top.latitude)
                    inputLngStr = String.format(Locale.US, "%.6f", top.longitude)
                    inputNameStr = top.displayName
                } else {
                    searchError = "No coordinates found for '$cleanQuery'. You can also enter coordinates directly under the 'Coordinates' tab."
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F172A),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Location Selection",
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Navigation Tabs
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF091024),
                    contentColor = Color(0xFF10B981)
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Search Place", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Coordinates", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Map Pin", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("Presets / GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Active Selected Location Badge (Always shows what will be saved on Confirm)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1E293B),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE SELECTION",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF10B981),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = selectedCityName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "${String.format(Locale.US, "%.4f", selectedLat)}°, ${String.format(Locale.US, "%.4f", selectedLng)}°",
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF38BDF8)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedTab) {
                    // TAB 0: SEARCH BY GEOGRAPHIC NAME
                    0 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(270.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("e.g. Dallas, TX or Cairo", fontSize = 12.sp, color = Color(0xFF64748B)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { performSearch(searchQuery) }),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF10B981),
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedContainerColor = Color(0xFF1E293B),
                                        unfocusedContainerColor = Color(0xFF1E293B)
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                Button(
                                    onClick = { performSearch(searchQuery) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Black, modifier = Modifier.size(18.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (isSearching) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = Color(0xFF10B981), modifier = Modifier.size(32.dp))
                                }
                            } else if (searchError != null) {
                                Text(
                                    text = searchError ?: "",
                                    fontSize = 11.sp,
                                    color = Color(0xFFF87171),
                                    modifier = Modifier.padding(8.dp)
                                )
                            } else if (searchResults.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Type any city name and press the search icon.\nTop result will be selected automatically.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(searchResults) { result ->
                                        val isSelected = selectedLat == result.latitude && selectedLng == result.longitude
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSelected) Color(0xFF064E3B) else Color(0xFF1E293B))
                                                .clickable {
                                                    selectedCityName = result.displayName
                                                    selectedLat = result.latitude
                                                    selectedLng = result.longitude
                                                    inputLatStr = String.format(Locale.US, "%.6f", result.latitude)
                                                    inputLngStr = String.format(Locale.US, "%.6f", result.longitude)
                                                    inputNameStr = result.displayName
                                                }
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(result.displayName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                                Text(
                                                    "${String.format(Locale.US, "%.4f", result.latitude)}°N, ${String.format(Locale.US, "%.4f", result.longitude)}°E",
                                                    fontSize = 10.sp,
                                                    color = Color(0xFF94A3B8),
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                            if (isSelected) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TAB 1: MANUAL GEOCOORDINATES ENTRY
                    1 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(270.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Enter exact geographical coordinates (Decimal Degrees):",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = inputLatStr,
                                    onValueChange = {
                                        inputLatStr = it
                                        coordError = null
                                        it.toDoubleOrNull()?.let { v -> if (v in -90.0..90.0) selectedLat = v }
                                    },
                                    label = { Text("Latitude (-90 to 90)", fontSize = 10.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF10B981),
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedContainerColor = Color(0xFF1E293B),
                                        unfocusedContainerColor = Color(0xFF1E293B)
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                OutlinedTextField(
                                    value = inputLngStr,
                                    onValueChange = {
                                        inputLngStr = it
                                        coordError = null
                                        it.toDoubleOrNull()?.let { v -> if (v in -180.0..180.0) selectedLng = v }
                                    },
                                    label = { Text("Longitude (-180 to 180)", fontSize = 10.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF10B981),
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedContainerColor = Color(0xFF1E293B),
                                        unfocusedContainerColor = Color(0xFF1E293B)
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }

                            OutlinedTextField(
                                value = inputNameStr,
                                onValueChange = {
                                    inputNameStr = it
                                    selectedCityName = if (it.isNotBlank()) it else String.format(Locale.US, "Custom (%.4f, %.4f)", selectedLat, selectedLng)
                                },
                                label = { Text("Custom Location Name", fontSize = 10.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF10B981),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedContainerColor = Color(0xFF1E293B),
                                    unfocusedContainerColor = Color(0xFF1E293B)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            if (coordError != null) {
                                Text(text = coordError ?: "", fontSize = 11.sp, color = Color(0xFFF87171))
                            }

                            Button(
                                onClick = {
                                    val latVal = inputLatStr.toDoubleOrNull()
                                    val lngVal = inputLngStr.toDoubleOrNull()
                                    if (latVal == null || latVal < -90.0 || latVal > 90.0) {
                                        coordError = "Latitude must be between -90.0 and +90.0"
                                        return@Button
                                    }
                                    if (lngVal == null || lngVal < -180.0 || lngVal > 180.0) {
                                        coordError = "Longitude must be between -180.0 and +180.0"
                                        return@Button
                                    }

                                    selectedLat = latVal
                                    selectedLng = lngVal
                                    selectedCityName = if (inputNameStr.isNotBlank()) inputNameStr else String.format(Locale.US, "Custom (%.4f, %.4f)", latVal, lngVal)
                                    keyboardController?.hide()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF064E3B)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Apply Coordinates", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    // TAB 2: INTERACTIVE OPENSTREETMAP PIN
                    2 -> {
                        Column(modifier = Modifier.fillMaxWidth().height(270.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        MapView(ctx).apply {
                                            setTileSource(TileSourceFactory.MAPNIK)
                                            setMultiTouchControls(true)
                                            controller.setZoom(10.0)
                                            val startPoint = GeoPoint(selectedLat, selectedLng)
                                            controller.setCenter(startPoint)

                                            val marker = Marker(this).apply {
                                                position = startPoint
                                                title = selectedCityName
                                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                            }
                                            overlays.add(marker)

                                            setOnTouchListener { _, _ ->
                                                val center = mapCenter as? GeoPoint
                                                if (center != null) {
                                                    selectedLat = center.latitude
                                                    selectedLng = center.longitude
                                                    marker.position = center
                                                    selectedCityName = String.format(Locale.US, "Custom (%.4f, %.4f)", center.latitude, center.longitude)
                                                    inputLatStr = String.format(Locale.US, "%.6f", center.latitude)
                                                    inputLngStr = String.format(Locale.US, "%.6f", center.longitude)
                                                    inputNameStr = selectedCityName
                                                    invalidate()
                                                }
                                                false
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Pan & zoom map: center point updates coordinates in real time.",
                                fontSize = 10.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    // TAB 3: PRESETS & GPS
                    3 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(270.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onDetectGpsLocation,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF064E3B)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Detect Live GPS Position", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Text("Preset Major Cities:", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF94A3B8))

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(PRESET_ISLAMIC_CITIES) { (name, lat, lng) ->
                                    val isSelected = selectedCityName == name
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) Color(0xFF064E3B) else Color(0xFF1E293B))
                                            .clickable {
                                                selectedCityName = name
                                                selectedLat = lat
                                                selectedLng = lng
                                                inputLatStr = String.format(Locale.US, "%.6f", lat)
                                                inputLngStr = String.format(Locale.US, "%.6f", lng)
                                                inputNameStr = name
                                            }
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                            Text(
                                                "${String.format(Locale.US, "%.4f", lat)}°N, ${String.format(Locale.US, "%.4f", lng)}°E",
                                                fontSize = 9.5.sp,
                                                color = Color(0xFF94A3B8),
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onLocationConfirmed(selectedLat, selectedLng, selectedCityName)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Confirm Location", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                Text("Cancel", color = Color(0xFF94A3B8))
            }
        }
    )
}