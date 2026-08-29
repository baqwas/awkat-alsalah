package com.parkcircus.prayerapp

/**
 * Data model for Qibla calculation results.
 * @param bearing The compass bearing to Makkah in degrees (0-360).
 * @param distanceKm The direct geodesic distance to Makkah in kilometers.
 */
data class QiblaInfo(
    val bearing: Double,
    val distanceKm: Double
)
