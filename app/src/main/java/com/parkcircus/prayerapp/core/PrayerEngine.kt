package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.Madhab
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Suppress("unused")
object PrayerEngine {
    suspend fun calculate(
        latitude: Double,
        longitude: Double,
        epochMs: Long,
        method: CalculationMethod = CalculationMethod.UMM_AL_QURA,
        madhab: Madhab = Madhab.SHAFI
    ): List<PrayerScheduleItem> = withContext(Dispatchers.Default) {
        MeeusSolarEphemeris.calculate(latitude, longitude, epochMs, method.id, madhab.id)
    }
}
