package com.parkcircus.prayerapp.core

import kotlin.math.abs

data class OfflineCity(
    val name: String,
    val territory: String,
    val latitude: Double,
    val longitude: Double
)

object OfflineLocationLookup {
    private val cities = listOf(
        OfflineCity("Makkah", "Saudi Arabia", 21.4225, 39.8262),
        OfflineCity("Madinah", "Saudi Arabia", 24.4672, 39.6111),
        OfflineCity("Riyadh", "Saudi Arabia", 24.7136, 46.6753),
        OfflineCity("Cairo", "Egypt", 30.0444, 31.2357),
        OfflineCity("Istanbul", "Türkiye", 41.0082, 28.9784),
        OfflineCity("Jerusalem", "Palestine", 31.7761, 35.2358),
        OfflineCity("Karachi", "Pakistan", 24.8607, 67.0011),
        OfflineCity("Dhaka", "Bangladesh", 23.8103, 90.4125),
        OfflineCity("Kuala Lumpur", "Malaysia", 3.1390, 101.6869),
        OfflineCity("Jakarta", "Indonesia", -6.2088, 106.8456),
        OfflineCity("London", "United Kingdom", 51.5074, -0.1278),
        OfflineCity("Paris", "France", 48.8566, 2.3522),
        OfflineCity("New York", "United States", 40.7128, -74.0060),
        OfflineCity("Toronto", "Canada", 43.6532, -79.3832),
        OfflineCity("Chicago", "United States", 41.8781, -87.6298),
        OfflineCity("Los Angeles", "United States", 34.0522, -118.2437),
        OfflineCity("São Paulo", "Brazil", -23.5505, -46.6333),
        OfflineCity("Johannesburg", "South Africa", -26.2041, 28.0473),
        OfflineCity("Sydney", "Australia", -33.8688, 151.2093),
        OfflineCity("Tokyo", "Japan", 35.6762, 139.6503)
    )

    fun resolve(latitude: Double, longitude: Double, fallback: String): String {
        val nearest = cities.minByOrNull {
            abs(it.latitude - latitude) + abs(it.longitude - longitude)
        }
        return if (nearest != null &&
            abs(nearest.latitude - latitude) <= 1.25 &&
            abs(nearest.longitude - longitude) <= 1.25
        ) {
            "${nearest.name}, ${nearest.territory}"
        } else {
            fallback.ifBlank { "Custom Location" }
        }
    }

    fun all(): List<OfflineCity> = cities
}
