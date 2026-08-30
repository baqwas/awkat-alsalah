package com.parkcircus.prayerapp.ui.dialogs

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.parkcircus.prayerapp.PrayerViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectionDialog(
    viewModel: PrayerViewModel,
    currentLat: Double,
    currentLng: Double,
    placeName: String,
    initialTab: Int = 1,
    onLocationSelected: (lat: Double, lng: Double, name: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Tabs: 0 -> Search/Cities, 1 -> World Map, 2 -> Manual Coordinates, 3 -> Live GPS
    var selectedTab by remember { mutableIntStateOf(initialTab) }

    // Search state
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<Triple<String, Double, Double>>>(emptyList()) }

    // Interactive World Map Coordinates
    var mapLat by remember { mutableDoubleStateOf(currentLat) }
    var mapLng by remember { mutableDoubleStateOf(currentLng) }
    var mapPlaceName by remember { mutableStateOf(placeName) }
    var isGeocodingMapPoint by remember { mutableStateOf(false) }

    // Map tab coordinate text inputs and validation
    var mapLatInput by remember { mutableStateOf(String.format(Locale.US, "%.4f", currentLat)) }
    var mapLngInput by remember { mutableStateOf(String.format(Locale.US, "%.4f", currentLng)) }
    var mapCoordError by remember { mutableStateOf<String?>(null) }

    // Tap pulse animation for visual feedback marker
    val tapAnimProgress = remember { Animatable(0f) }

    // Manual Geocoordinate Inputs
    var manualLatInput by remember { mutableStateOf(String.format(Locale.US, "%.4f", currentLat)) }
    var manualLngInput by remember { mutableStateOf(String.format(Locale.US, "%.4f", currentLng)) }
    var manualNameInput by remember { mutableStateOf(placeName) }
    var manualCoordError by remember { mutableStateOf<String?>(null) }
    var isResolvingManualAddress by remember { mutableStateOf(false) }

    // GPS Status
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var isLocating by remember { mutableStateOf(false) }
    var gpsSuccessDetails by remember { mutableStateOf<Triple<Double, Double, String>?>(null) }
    var gpsError by remember { mutableStateOf<String?>(null) }

    // Permission launcher for GPS
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            isLocating = true
            gpsError = null
            viewModel.detectCurrentGpsLocation(
                context = context,
                onStatusUpdate = { status -> gpsStatus = status },
                onComplete = { success, dLat, dLng, dName, error ->
                    isLocating = false
                    if (success) {
                        gpsSuccessDetails = Triple(dLat, dLng, dName)
                        gpsStatus = "GPS Location Acquired!"
                        onLocationSelected(dLat, dLng, dName)
                    } else {
                        gpsError = error ?: "Unable to obtain GPS fix."
                    }
                }
            )
        } else {
            isLocating = false
            gpsError = "Location permission denied. Please grant location access in Android Settings."
        }
    }

    fun triggerGpsDetection() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            isLocating = true
            gpsError = null
            viewModel.detectCurrentGpsLocation(
                context = context,
                onStatusUpdate = { status -> gpsStatus = status },
                onComplete = { success, dLat, dLng, dName, error ->
                    isLocating = false
                    if (success) {
                        gpsSuccessDetails = Triple(dLat, dLng, dName)
                        gpsStatus = "GPS Location Acquired!"
                        onLocationSelected(dLat, dLng, dName)
                    } else {
                        gpsError = error ?: "Unable to obtain GPS fix."
                    }
                }
            )
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val defaultLocations = remember {
        listOf(
            Triple("Al-Masjid al-Haram, Mecca, Saudi Arabia", 21.4225, 39.8262),
            Triple("Al-Masjid an-Nabawi, Medina, Saudi Arabia", 24.4672, 39.6111),
            Triple("Al-Aqsa Mosque, Jerusalem, Palestine", 31.7761, 35.2358),
            Triple("Park Circus, Kolkata, India", 22.5411, 88.3639),
            Triple("Cairo, Egypt", 30.0444, 31.2357),
            Triple("Istanbul, Turkey", 41.0082, 28.9784),
            Triple("Dubai, United Arab Emirates", 25.2048, 55.2708),
            Triple("Karachi, Sindh, Pakistan", 24.8607, 67.0011),
            Triple("Dhaka, Bangladesh", 23.8103, 90.4125),
            Triple("Jakarta, Indonesia", -6.2088, 106.8456),
            Triple("Kuala Lumpur, Malaysia", 3.1390, 101.6869),
            Triple("London, United Kingdom", 51.5074, -0.1278),
            Triple("Paris, France", 48.8566, 2.3522),
            Triple("New York, NY, USA", 40.7128, -74.0060),
            Triple("Chicago, IL, USA", 41.8781, -87.6298),
            Triple("Los Angeles, CA, USA", 34.0522, -118.2437),
            Triple("Toronto, ON, Canada", 43.6532, -79.3832),
            Triple("Sydney, Australia", -33.8688, 151.2093),
            Triple("Tokyo, Japan", 35.6762, 139.6503)
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF070C18),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Header with Current Location Banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📍", fontSize = 22.sp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Calculation Location",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Basis for solar declination & Qibla bearing",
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

                // Active Location Tag
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0F1D33),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x3334D399)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "CURRENT LOCATION",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF34D399)
                            )
                            Text(
                                text = placeName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${String.format(Locale.US, "%.2f", currentLat)}°, ${String.format(Locale.US, "%.2f", currentLng)}°",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFFA7F3D0),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 4 Navigation Tabs: Cities | World Map | Coordinates | Live GPS
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF0B132B),
                    contentColor = Color(0xFF34D399),
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF34D399)
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("🏙️ Cities", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("🗺️ World Map", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("📍 Coordinates", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("📡 Live GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Tab Content Switcher
                when (selectedTab) {
                    // TAB 0: Cities & Search
                    0 -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Search Box
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search city (e.g., London, Cairo, Chicago)...", fontSize = 11.sp, color = Color.Gray) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = {
                                            if (searchQuery.isNotBlank()) {
                                                isSearching = true
                                                coroutineScope.launch {
                                                    searchResults = viewModel.searchPlaceByName(context, searchQuery)
                                                    isSearching = false
                                                }
                                            }
                                        }) {
                                            if (isSearching) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color(0xFF34D399), strokeWidth = 2.dp)
                                            } else {
                                                Text("GO", color = Color(0xFF34D399), fontWeight = FontWeight.Black, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF34D399),
                                    unfocusedBorderColor = Color(0xFF1E293B),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color(0xFF0B132B),
                                    unfocusedContainerColor = Color(0xFF0B132B)
                                )
                            )

                            Spacer(Modifier.height(8.dp))

                            val displayList = if (searchResults.isNotEmpty()) searchResults else defaultLocations.filter {
                                if (searchQuery.isBlank()) true else it.first.contains(searchQuery, ignoreCase = true)
                            }

                            Text(
                                text = if (searchResults.isNotEmpty()) "Search Results (${searchResults.size})" else "Global Presets & Centers",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFA7F3D0),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(displayList) { (name, pLat, pLng) ->
                                    val isCurrent = name == placeName || (Math.abs(pLat - currentLat) < 0.01 && Math.abs(pLng - currentLng) < 0.01)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isCurrent) Color(0xFF064E3B) else Color(0xFF0B132B),
                                        border = if (isCurrent) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399)) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onLocationSelected(pLat, pLng, name)
                                                onDismiss()
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = name,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                                    color = if (isCurrent) Color.White else Color(0xFFE2E8F0)
                                                )
                                                Text(
                                                    text = "${String.format(Locale.US, "%.4f", pLat)}° N, ${String.format(Locale.US, "%.4f", pLng)}° E",
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 9.5.sp,
                                                    color = if (isCurrent) Color(0xFFA7F3D0) else Color(0xFF34D399)
                                                )
                                            }
                                            if (isCurrent) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = "Active",
                                                    tint = Color(0xFF34D399),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TAB 1: Interactive World Map
                    1 -> {
                        val scrollState = rememberScrollState()
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 2.dp)
                                .verticalScroll(scrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Tap or drag on the map or enter coordinates below:",
                                fontSize = 10.5.sp,
                                color = Color.LightGray
                            )

                            // World Map Canvas with Tap & Drag gestures
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .background(Color(0xFF040A17), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                                    .pointerInput(Unit) {
                                        detectTapGestures { offset ->
                                            val normX = (offset.x / size.width).coerceIn(0f, 1f)
                                            val normY = (offset.y / size.height).coerceIn(0f, 1f)
                                            val newLng = (normX * 360.0 - 180.0)
                                            val newLat = (90.0 - normY * 180.0)
                                            
                                            mapLng = newLng
                                            mapLat = newLat
                                            // Immediately reflect in the latitude and longitude inputs
                                            mapLatInput = String.format(Locale.US, "%.4f", newLat)
                                            mapLngInput = String.format(Locale.US, "%.4f", newLng)
                                            manualLatInput = mapLatInput
                                            manualLngInput = mapLngInput
                                            mapPlaceName = String.format(Locale.US, "Custom (%.2f°, %.2f°)", mapLat, mapLng)
                                            manualNameInput = mapPlaceName
                                            mapCoordError = null

                                            // Trigger temporary pulse animation for visual marker
                                            coroutineScope.launch {
                                                tapAnimProgress.snapTo(0f)
                                                tapAnimProgress.animateTo(1f, animationSpec = tween(600))
                                            }

                                            // Pass coordinates immediately to parent state management via onLocationSelected
                                            onLocationSelected(newLat, newLng, mapPlaceName)

                                            // Auto-reverse geocode to update name asynchronously
                                            isGeocodingMapPoint = true
                                            coroutineScope.launch {
                                                val resolvedName = viewModel.reverseGeocode(context, mapLat, mapLng)
                                                mapPlaceName = resolvedName
                                                manualNameInput = resolvedName
                                                isGeocodingMapPoint = false
                                                // Re-propagate with resolved location name
                                                onLocationSelected(mapLat, mapLng, resolvedName)
                                            }
                                        }
                                    }
                                    .pointerInput(Unit) {
                                        detectDragGestures { change, _ ->
                                            change.consume()
                                            val normX = (change.position.x / size.width).coerceIn(0f, 1f)
                                            val normY = (change.position.y / size.height).coerceIn(0f, 1f)
                                            val newLng = (normX * 360.0 - 180.0)
                                            val newLat = (90.0 - normY * 180.0)
                                            
                                            mapLng = newLng
                                            mapLat = newLat
                                            // Immediately reflect in the latitude and longitude inputs
                                            mapLatInput = String.format(Locale.US, "%.4f", newLat)
                                            mapLngInput = String.format(Locale.US, "%.4f", newLng)
                                            manualLatInput = mapLatInput
                                            manualLngInput = mapLngInput
                                            mapPlaceName = String.format(Locale.US, "Custom (%.2f°, %.2f°)", mapLat, mapLng)
                                            manualNameInput = mapPlaceName
                                            mapCoordError = null
                                            onLocationSelected(newLat, newLng, mapPlaceName)
                                        }
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height

                                    // Grid Lines (Equator & Prime Meridian)
                                    val gridColor = Color(0x2234D399)
                                    drawLine(gridColor, Offset(0f, h / 2), Offset(w, h / 2), strokeWidth = 1.5f)
                                    drawLine(gridColor, Offset(w / 2, 0f), Offset(w / 2, h), strokeWidth = 1.5f)

                                    // Continents Outlines
                                    val landColor = Color(0x2610B981)
                                    val landBorder = Color(0x5534D399)

                                    // North America
                                    val naPath = Path().apply {
                                        moveTo(w * 0.10f, h * 0.15f)
                                        lineTo(w * 0.28f, h * 0.15f)
                                        lineTo(w * 0.25f, h * 0.38f)
                                        lineTo(w * 0.20f, h * 0.44f)
                                        lineTo(w * 0.14f, h * 0.32f)
                                        close()
                                    }
                                    drawPath(naPath, landColor)
                                    drawPath(naPath, landBorder, style = Stroke(1.2f))

                                    // South America
                                    val saPath = Path().apply {
                                        moveTo(w * 0.24f, h * 0.46f)
                                        lineTo(w * 0.32f, h * 0.52f)
                                        lineTo(w * 0.28f, h * 0.78f)
                                        lineTo(w * 0.24f, h * 0.56f)
                                        close()
                                    }
                                    drawPath(saPath, landColor)
                                    drawPath(saPath, landBorder, style = Stroke(1.2f))

                                    // Eurasia & Africa
                                    val eaPath = Path().apply {
                                        moveTo(w * 0.44f, h * 0.16f)
                                        lineTo(w * 0.86f, h * 0.16f)
                                        lineTo(w * 0.80f, h * 0.46f)
                                        lineTo(w * 0.66f, h * 0.42f)
                                        lineTo(w * 0.58f, h * 0.74f)
                                        lineTo(w * 0.46f, h * 0.56f)
                                        lineTo(w * 0.44f, h * 0.30f)
                                        close()
                                    }
                                    drawPath(eaPath, landColor)
                                    drawPath(eaPath, landBorder, style = Stroke(1.2f))

                                    // Australia
                                    val auPath = Path().apply {
                                        moveTo(w * 0.78f, h * 0.62f)
                                        lineTo(w * 0.90f, h * 0.64f)
                                        lineTo(w * 0.88f, h * 0.80f)
                                        lineTo(w * 0.78f, h * 0.76f)
                                        close()
                                    }
                                    drawPath(auPath, landColor)
                                    drawPath(auPath, landBorder, style = Stroke(1.2f))

                                    // Kaaba Sanctuary Marker (21.4225° N, 39.8262° E)
                                    val meccaX = ((39.8262 + 180.0) / 360.0 * w).toFloat()
                                    val meccaY = ((90.0 - 21.4225) / 180.0 * h).toFloat()
                                    drawCircle(Color(0xFFFBBF24), radius = 5f, center = Offset(meccaX, meccaY))
                                    drawCircle(Color(0xFFFBBF24), radius = 10f, center = Offset(meccaX, meccaY), style = Stroke(1.5f))

                                    // Active Pin Pointer
                                    val pinX = ((mapLng + 180.0) / 360.0 * w).toFloat().coerceIn(0f, w)
                                    val pinY = ((90.0 - mapLat) / 180.0 * h).toFloat().coerceIn(0f, h)

                                    // Permanent Marker Reticle & Target Intersection
                                    val reticleColor = Color(0x6634D399)
                                    drawLine(reticleColor, Offset(pinX - 12f, pinY), Offset(pinX + 12f, pinY), strokeWidth = 1f)
                                    drawLine(reticleColor, Offset(pinX, pinY - 12f), Offset(pinX, pinY + 12f), strokeWidth = 1f)

                                    // Great-circle connecting line to Mecca
                                    drawLine(
                                        color = Color(0x9934D399),
                                        start = Offset(pinX, pinY),
                                        end = Offset(meccaX, meccaY),
                                        strokeWidth = 2f
                                    )

                                    // Dynamic Tap Feedback Pulse Wave (Animates on tap, fading into the permanent pin)
                                    val pulseVal = tapAnimProgress.value
                                    if (pulseVal > 0f && pulseVal < 1f) {
                                        val pulseRadius = 14f + (pulseVal * 36f)
                                        val pulseAlpha = (1f - pulseVal) * 0.8f
                                        drawCircle(Color(0xFF34D399).copy(alpha = pulseAlpha), radius = pulseRadius, center = Offset(pinX, pinY), style = Stroke(2f))
                                        drawCircle(Color(0xFF6EE7B7).copy(alpha = pulseAlpha * 0.35f), radius = pulseRadius * 0.65f, center = Offset(pinX, pinY))
                                    }

                                    // Permanent Visual Marker (Beacon glow, outer ring, teardrop pinhead, and illuminated core)
                                    drawCircle(Color(0x3334D399), radius = 20f, center = Offset(pinX, pinY))
                                    drawCircle(Color(0x6610B981), radius = 13f, center = Offset(pinX, pinY))
                                    drawCircle(Color(0xFF34D399), radius = 10f, center = Offset(pinX, pinY), style = Stroke(2.5f))
                                    drawCircle(Color(0xFF10B981), radius = 6f, center = Offset(pinX, pinY))
                                    drawCircle(Color.White, radius = 2.5f, center = Offset(pinX, pinY))

                                    // Pin Stem pointer needle
                                    val pinNeedle = Path().apply {
                                        moveTo(pinX - 4f, pinY - 6f)
                                        lineTo(pinX + 4f, pinY - 6f)
                                        lineTo(pinX, pinY)
                                        close()
                                    }
                                    drawPath(pinNeedle, Color(0xFF34D399))
                                }

                                // Legend
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xEE020617)
                                ) {
                                    Text(
                                        "🕋 Makkah (Gold) | 📍 Selected Marker (Green)",
                                        fontSize = 8.5.sp,
                                        color = Color(0xFFA7F3D0),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            // Coordinate decimal input fields with real-time validation
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Latitude Field
                                val isLatValid = mapLatInput.trim().toDoubleOrNull().let { it != null && it in -90.0..90.0 }
                                OutlinedTextField(
                                    value = mapLatInput,
                                    onValueChange = { newVal ->
                                        mapLatInput = newVal
                                        val parsed = newVal.trim().toDoubleOrNull()
                                        if (parsed != null && parsed in -90.0..90.0) {
                                            mapLat = parsed
                                            manualLatInput = newVal
                                            val currLng = mapLngInput.trim().toDoubleOrNull()
                                            if (currLng != null && currLng in -180.0..180.0) {
                                                mapCoordError = null
                                                mapPlaceName = String.format(Locale.US, "Custom (%.2f°, %.2f°)", parsed, currLng)
                                            }
                                        } else if (newVal.isNotBlank() && newVal.trim() != "-" && newVal.trim() != "+" && newVal.trim() != ".") {
                                            mapCoordError = "Latitude must be a valid decimal number between -90.0 and +90.0"
                                        } else {
                                            mapCoordError = null
                                        }
                                    },
                                    label = { Text("Lat (-90 to +90)", fontSize = 10.sp) },
                                    placeholder = { Text("e.g. 22.5411", fontSize = 10.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                    singleLine = true,
                                    isError = !isLatValid && mapLatInput.isNotBlank() && mapLatInput.trim() != "-" && mapLatInput.trim() != ".",
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF34D399),
                                        unfocusedBorderColor = Color(0xFF1E293B),
                                        errorBorderColor = Color(0xFFF87171),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color(0xFF0B132B),
                                        unfocusedContainerColor = Color(0xFF0B132B)
                                    )
                                )

                                // Longitude Field
                                val isLngValid = mapLngInput.trim().toDoubleOrNull().let { it != null && it in -180.0..180.0 }
                                OutlinedTextField(
                                    value = mapLngInput,
                                    onValueChange = { newVal ->
                                        mapLngInput = newVal
                                        val parsed = newVal.trim().toDoubleOrNull()
                                        if (parsed != null && parsed in -180.0..180.0) {
                                            mapLng = parsed
                                            manualLngInput = newVal
                                            val currLat = mapLatInput.trim().toDoubleOrNull()
                                            if (currLat != null && currLat in -90.0..90.0) {
                                                mapCoordError = null
                                                mapPlaceName = String.format(Locale.US, "Custom (%.2f°, %.2f°)", currLat, parsed)
                                            }
                                        } else if (newVal.isNotBlank() && newVal.trim() != "-" && newVal.trim() != "+" && newVal.trim() != ".") {
                                            mapCoordError = "Longitude must be a valid decimal number between -180.0 and +180.0"
                                        } else {
                                            mapCoordError = null
                                        }
                                    },
                                    label = { Text("Lng (-180 to +180)", fontSize = 10.sp) },
                                    placeholder = { Text("e.g. 88.3639", fontSize = 10.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    singleLine = true,
                                    isError = !isLngValid && mapLngInput.isNotBlank() && mapLngInput.trim() != "-" && mapLngInput.trim() != ".",
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF34D399),
                                        unfocusedBorderColor = Color(0xFF1E293B),
                                        errorBorderColor = Color(0xFFF87171),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color(0xFF0B132B),
                                        unfocusedContainerColor = Color(0xFF0B132B)
                                    )
                                )
                            }

                            // Coordinate Validation Error Banner
                            if (mapCoordError != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0x33EF4444),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = mapCoordError!!,
                                            color = Color(0xFFF87171),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // Selected Position Readout Card
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF0B132B),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mapPlaceName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${String.format(Locale.US, "%.4f", mapLat)}° N, ${String.format(Locale.US, "%.4f", mapLng)}° E",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            color = Color(0xFF34D399),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (isGeocodingMapPoint) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color(0xFF34D399), strokeWidth = 2.dp)
                                    }
                                }
                            }

                            // Apply Button with comprehensive coordinate range validation
                            Button(
                                onClick = {
                                    val latVal = mapLatInput.trim().toDoubleOrNull()
                                    val lngVal = mapLngInput.trim().toDoubleOrNull()
                                    if (latVal == null || latVal < -90.0 || latVal > 90.0) {
                                        mapCoordError = "Latitude must be a valid decimal number between -90.0 and +90.0"
                                    } else if (lngVal == null || lngVal < -180.0 || lngVal > 180.0) {
                                        mapCoordError = "Longitude must be a valid decimal number between -180.0 and +180.0"
                                    } else {
                                        mapCoordError = null
                                        mapLat = latVal
                                        mapLng = lngVal
                                        val finalName = if (mapPlaceName.isNotBlank()) mapPlaceName.trim() else String.format(Locale.US, "Custom (%.2f°, %.2f°)", latVal, lngVal)
                                        onLocationSelected(latVal, lngVal, finalName)
                                        onDismiss()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("USE PINNED LOCATION", color = Color(0xFF020617), fontWeight = FontWeight.Black, fontSize = 11.5.sp)
                            }
                        }
                    }

                    // TAB 2: Direct Manual Geocoordinates Input
                    2 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Enter exact geographical decimal coordinates:",
                                fontSize = 10.5.sp,
                                color = Color.LightGray
                            )

                            // Latitude Input
                            OutlinedTextField(
                                value = manualLatInput,
                                onValueChange = {
                                    manualLatInput = it
                                    manualCoordError = null
                                },
                                label = { Text("Latitude (-90.0 to +90.0)", fontSize = 11.sp) },
                                placeholder = { Text("e.g. 37.4220", fontSize = 11.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF34D399),
                                    unfocusedBorderColor = Color(0xFF1E293B),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color(0xFF0B132B),
                                    unfocusedContainerColor = Color(0xFF0B132B)
                                )
                            )

                            // Longitude Input
                            OutlinedTextField(
                                value = manualLngInput,
                                onValueChange = {
                                    manualLngInput = it
                                    manualCoordError = null
                                },
                                label = { Text("Longitude (-180.0 to +180.0)", fontSize = 11.sp) },
                                placeholder = { Text("e.g. -122.0841", fontSize = 11.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF34D399),
                                    unfocusedBorderColor = Color(0xFF1E293B),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color(0xFF0B132B),
                                    unfocusedContainerColor = Color(0xFF0B132B)
                                )
                            )

                            // Custom Place / Name Label
                            OutlinedTextField(
                                value = manualNameInput,
                                onValueChange = { manualNameInput = it },
                                label = { Text("Location Name / Label", fontSize = 11.sp) },
                                placeholder = { Text("e.g. Home, Field Camp, Office", fontSize = 11.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF34D399),
                                    unfocusedBorderColor = Color(0xFF1E293B),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color(0xFF0B132B),
                                    unfocusedContainerColor = Color(0xFF0B132B)
                                )
                            )

                            // Auto-Reverse Geocode Button
                            Button(
                                onClick = {
                                    val latVal = manualLatInput.trim().toDoubleOrNull()
                                    val lngVal = manualLngInput.trim().toDoubleOrNull()
                                    if (latVal != null && lngVal != null && latVal in -90.0..90.0 && lngVal in -180.0..180.0) {
                                        isResolvingManualAddress = true
                                        manualCoordError = null
                                        coroutineScope.launch {
                                            val resolved = viewModel.reverseGeocode(context, latVal, lngVal)
                                            manualNameInput = resolved
                                            isResolvingManualAddress = false
                                        }
                                    } else {
                                        manualCoordError = "Please enter valid coordinates before resolving address."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                if (isResolvingManualAddress) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color(0xFF34D399), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Resolving Area Name...", fontSize = 10.5.sp, color = Color(0xFF34D399))
                                } else {
                                    Icon(Icons.Default.LocationSearching, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Resolve City Name from Coordinates", fontSize = 10.5.sp, color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                                }
                            }

                            if (manualCoordError != null) {
                                Text(
                                    text = manualCoordError!!,
                                    color = Color(0xFFF87171),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.weight(1f))

                            // Apply Coordinates Button
                            Button(
                                onClick = {
                                    val latVal = manualLatInput.trim().toDoubleOrNull()
                                    val lngVal = manualLngInput.trim().toDoubleOrNull()
                                    if (latVal == null || latVal < -90.0 || latVal > 90.0) {
                                        manualCoordError = "Latitude must be a valid number between -90.0 and +90.0"
                                    } else if (lngVal == null || lngVal < -180.0 || lngVal > 180.0) {
                                        manualCoordError = "Longitude must be a valid number between -180.0 and +180.0"
                                    } else {
                                        val finalName = if (manualNameInput.isNotBlank()) manualNameInput.trim() else String.format(Locale.US, "Custom (%.2f°, %.2f°)", latVal, lngVal)
                                        onLocationSelected(latVal, lngVal, finalName)
                                        onDismiss()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("APPLY GEOCOORDINATES", color = Color(0xFF020617), fontWeight = FontWeight.Black, fontSize = 11.5.sp)
                            }
                        }
                    }

                    // TAB 3: Auto-GPS Sensor
                    3 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x2234D399),
                                modifier = Modifier.size(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "Automatic GPS Sensor Fix",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color.White
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = "Acquire high-precision latitude & longitude from device hardware sensors and reverse-geocode the city name automatically.",
                                fontSize = 10.5.sp,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            Spacer(Modifier.height(14.dp))

                            if (isLocating) {
                                CircularProgressIndicator(color = Color(0xFF34D399), modifier = Modifier.size(24.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = gpsStatus ?: "Locking on satellites...",
                                    fontSize = 11.sp,
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Button(
                                    onClick = { triggerGpsDetection() },
                                    modifier = Modifier.fillMaxWidth(0.85f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFF020617), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("ACQUIRE LIVE GPS FIX", color = Color(0xFF020617), fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                                }
                            }

                            if (gpsSuccessDetails != null) {
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Color(0xFF064E3B),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("✓ GPS DETECTED & SAVED", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFFA7F3D0))
                                        Spacer(Modifier.height(2.dp))
                                        Text(gpsSuccessDetails!!.third, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(
                                            "${String.format(Locale.US, "%.4f", gpsSuccessDetails!!.first)}° N, ${String.format(Locale.US, "%.4f", gpsSuccessDetails!!.second)}° E",
                                            fontSize = 9.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFFA7F3D0)
                                        )
                                    }
                                }
                            }

                            if (gpsError != null) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = gpsError!!,
                                    fontSize = 10.5.sp,
                                    color = Color(0xFFF87171),
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
