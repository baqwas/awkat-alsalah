package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.QiblaInfo
import kotlin.math.*

object QiblaCalculator {
    const val KAABA_LAT = 21.422487
    const val KAABA_LNG = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0088

    fun calculate(lat: Double, lng: Double): QiblaInfo {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LNG - lng)

        val y = sin(deltaLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(deltaLambda)
        var qiblaBearing = Math.toDegrees(atan2(y, x))
        qiblaBearing = (qiblaBearing + 360.0) % 360.0

        val deltaPhi = phi2 - phi1
        val a = sin(deltaPhi / 2.0).pow(2.0) + cos(phi1) * cos(phi2) * sin(deltaLambda / 2.0).pow(2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        val distanceKm = EARTH_RADIUS_KM * c

        // Matches your existing QiblaInfo class in com.parkcircus.prayerapp
        return QiblaInfo(
            bearing = (qiblaBearing * 100.0).roundToInt() / 100.0,
            distanceKm = (distanceKm * 10.0).roundToInt() / 10.0
        )
    }
}