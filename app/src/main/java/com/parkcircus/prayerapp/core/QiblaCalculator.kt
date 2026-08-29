package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.QiblaInfo
import kotlin.math.*

object QiblaCalculator {

    // Coordinates of Kaaba in Makkah, Saudi Arabia
    private const val KAABA_LAT = 21.4225
    private const val KAABA_LNG = 39.8262
    private const val EARTH_RADIUS_KM = 6371.0

    private fun d2r(d: Double) = d * Math.PI / 180.0
    private fun r2d(r: Double) = r * 180.0 / Math.PI

    fun calculate(lat: Double, lng: Double): QiblaInfo {
        val lat1 = d2r(lat)
        val lat2 = d2r(KAABA_LAT)
        val dLng = d2r(KAABA_LNG - lng)

        // Great-Circle Forward Azimuth formula
        val y = sin(dLng)
        val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(dLng)
        var initialBearing = r2d(atan2(y, x))
        initialBearing = (initialBearing + 360.0) % 360.0

        // Haversine Distance formula
        val dLat = lat2 - lat1
        val a = sin(dLat / 2.0).pow(2) + cos(lat1) * cos(lat2) * sin(dLng / 2.0).pow(2)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        val distanceKm = EARTH_RADIUS_KM * c

        return QiblaInfo(
            bearing = initialBearing,
            distanceKm = distanceKm
        )
    }
}