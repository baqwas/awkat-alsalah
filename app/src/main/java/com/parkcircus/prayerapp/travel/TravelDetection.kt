package com.parkcircus.prayerapp.travel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.work.*
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

@Suppress("unused")
object TravelDetection {
    private const val UNIQUE_WORK = "awkat-travel-displacement"

    fun schedule(context: Context, intervalHours: Long = 6L) {
        val request = PeriodicWorkRequestBuilder<TravelDisplacementWorker>(
            intervalHours.coerceAtLeast(1L), TimeUnit.HOURS
        ).setConstraints(
            Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build()
        ).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK, ExistingPeriodicWorkPolicy.UPDATE, request
        )
    }

    fun cancel(context: Context) = WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK)
}

class TravelDisplacementWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val hasPermission = ContextCompat.checkSelfPermission(
            applicationContext, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                applicationContext, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return Result.failure()

        val client = LocationServices.getFusedLocationProviderClient(applicationContext)
        return try {
            val location = client.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY, null
            ).await()
            if (location != null) {
                val prefs = applicationContext.getSharedPreferences("awkat_alsalah_prefs", Context.MODE_PRIVATE)
                val previousLat = prefs.getFloat("travel_lat", Float.NaN).toDouble()
                val previousLng = prefs.getFloat("travel_lng", Float.NaN).toDouble()
                val movedKm = if (previousLat.isNaN() || previousLng.isNaN()) 0.0
                else haversineKm(previousLat, previousLng, location.latitude, location.longitude)
                prefs.edit {
                    putFloat("travel_lat", location.latitude.toFloat())
                    putFloat("travel_lng", location.longitude.toFloat())
                    putFloat("travel_displacement_km", movedKm.toFloat())
                }
            }
            Result.success()
        } catch (_: SecurityException) {
            Result.failure()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun haversineKm(aLat: Double, aLng: Double, bLat: Double, bLng: Double): Double {
        val lat = Math.toRadians(bLat - aLat)
        val lng = Math.toRadians(bLng - aLng)
        val h = kotlin.math.sin(lat / 2).let { it * it } +
            kotlin.math.cos(Math.toRadians(aLat)) * kotlin.math.cos(Math.toRadians(bLat)) *
            kotlin.math.sin(lng / 2).let { it * it }
        return 6371.0 * 2.0 * kotlin.math.atan2(kotlin.math.sqrt(h), kotlin.math.sqrt(1 - h))
    }
}
