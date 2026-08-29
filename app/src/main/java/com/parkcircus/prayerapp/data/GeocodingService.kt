package com.parkcircus.prayerapp.data

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class GeocodedLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val rawDisplayName: String
)

class GeocodingService(private val context: Context) {

    /**
     * Search for coordinates by city / place name (e.g. "Lavon, Texas", "Cairo", "London")
     */
    suspend fun searchCity(query: String): List<GeocodedLocation> = withContext(Dispatchers.IO) {
        val results = mutableListOf<GeocodedLocation>()
        if (query.isBlank()) return@withContext results

        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=5&addressdetails=1")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "AwkatAlsalahAndroid/1.0 (contact: support@parkcircus.org)")
                connectTimeout = 8000
                readTimeout = 8000
            }

            if (conn.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val jsonText = reader.use { it.readText() }
                val array = JSONArray(jsonText)

                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val lat = item.getDouble("lat")
                    val lon = item.getDouble("lon")
                    val displayName = item.optString("display_name", query)
                    val shortName = displayName.split(",").take(3).joinToString(",").trim()

                    results.add(
                        GeocodedLocation(
                            name = shortName,
                            latitude = lat,
                            longitude = lon,
                            rawDisplayName = displayName
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Fallback to Android Native Geocoder
            results.addAll(searchWithNativeGeocoder(query))
        }

        results
    }

    /**
     * Reverse geocodes latitude/longitude to a readable place name on tap or map pan
     */
    suspend fun reverseGeocode(lat: Double, lng: Double): String = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://nominatim.openstreetmap.org/reverse?lat=$lat&lon=$lng&format=json&addressdetails=1")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "AwkatAlsalahAndroid/1.0 (contact: support@parkcircus.org)")
                connectTimeout = 8000
                readTimeout = 8000
            }

            if (conn.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val jsonText = reader.use { it.readText() }
                val obj = JSONObject(jsonText)
                val displayName = obj.optString("display_name", "")
                if (displayName.isNotBlank()) {
                    return@withContext displayName.split(",").take(3).joinToString(",").trim()
                }
            }
        } catch (_: Exception) {}

        // Fallback to Native Geocoder
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val parts = listOfNotNull(address.locality, address.adminArea, address.countryName)
                if (parts.isNotEmpty()) return@withContext parts.joinToString(", ")
            }
        } catch (_: Exception) {}

        String.format(Locale.US, "Location (%.4f, %.4f)", lat, lng)
    }

    @Suppress("DEPRECATION")
    private fun searchWithNativeGeocoder(query: String): List<GeocodedLocation> {
        val list = mutableListOf<GeocodedLocation>()
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocationName(query, 5)
            addresses?.forEach { addr ->
                val name = listOfNotNull(addr.locality, addr.adminArea, addr.countryName).joinToString(", ")
                list.add(
                    GeocodedLocation(
                        name = name.ifBlank { query },
                        latitude = addr.latitude,
                        longitude = addr.longitude,
                        rawDisplayName = name
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }
}