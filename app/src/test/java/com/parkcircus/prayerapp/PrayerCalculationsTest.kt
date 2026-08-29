package com.parkcircus.prayerapp

import com.parkcircus.prayerapp.core.MoonPhaseCalculator
import com.parkcircus.prayerapp.core.PrayerCalculator
import com.parkcircus.prayerapp.core.QiblaCalculator
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.HighLatitudeRule
import com.parkcircus.prayerapp.data.model.Madhab
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

class PrayerCalculationsTest {

    @Test
    fun testPrayerTimesSequenceAndValidity_KarachiMethod() {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.AUGUST, 28, 12, 0, 0)
        }
        val date = cal.time

        val times = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 22.5411,
            longitude = 88.3639,
            method = CalculationMethod.KARACHI,
            madhab = Madhab.HANAFI,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        // Verify chronological sequence
        assertTrue("Fajr (${times.fajr}) must precede Sunrise (${times.sunrise})", times.fajr.before(times.sunrise))
        assertTrue("Sunrise (${times.sunrise}) must precede Dhuhr (${times.dhuhr})", times.sunrise.before(times.dhuhr))
        assertTrue("Dhuhr (${times.dhuhr}) must precede Asr (${times.asr})", times.dhuhr.before(times.asr))
        assertTrue("Asr (${times.asr}) must precede Maghrib (${times.maghrib})", times.asr.before(times.maghrib))
        assertTrue("Maghrib (${times.maghrib}) must precede Isha (${times.isha})", times.maghrib.before(times.isha))
    }

    @Test
    fun testHanafiVersusStandardAsrTiming() {
        val tz = TimeZone.getTimeZone("UTC")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.AUGUST, 28, 12, 0, 0)
        }
        val date = cal.time

        val standardTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 51.5074,
            longitude = -0.1278,
            method = CalculationMethod.MWL,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        val hanafiTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 51.5074,
            longitude = -0.1278,
            method = CalculationMethod.MWL,
            madhab = Madhab.HANAFI,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        // Hanafi Asr (2x shadow) occurs after Standard Asr (1x shadow)
        assertTrue(
            "Hanafi Asr must occur after Standard Asr",
            hanafiTimes.asr.after(standardTimes.asr)
        )
    }

    @Test
    fun testUmmAlQuraFixedIshaInterval() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.AUGUST, 28, 12, 0, 0)
        }
        val date = cal.time

        val times = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 21.4225,
            longitude = 39.8262,
            method = CalculationMethod.UMM_AL_QURA,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        // Umm al-Qura defines Isha as exactly 90 minutes after Maghrib
        val diffMillis = times.isha.time - times.maghrib.time
        assertEquals("Isha must be exactly 90 minutes after Maghrib in Umm al-Qura", 90 * 60 * 1000L, diffMillis)
    }

    @Test
    fun testQiblaBearingFromKolkata() {
        val qibla = QiblaCalculator.calculate(lat = 22.5411, lng = 88.3639)

        // Bearing from Kolkata (22.5411 N, 88.3639 E) to Kaaba is ~280.9°
        assertEquals(280.9, qibla.bearing, 3.0)
        assertTrue("Distance to Kaaba must be in expected range", qibla.distanceKm in 4000.0..6000.0)
    }

    @Test
    fun testMoonPhaseCalculation() {
        val date = Date()
        val moon = MoonPhaseCalculator.calculate(date)

        assertNotNull("Phase name must not be null", moon.phaseName)
        assertTrue("Illumination must be between 0 and 100%", moon.illumination in 0.0..100.0)
        assertTrue("Moon age must be between 0 and 30 days", moon.ageInDays in 0.0..30.0)
        assertFalse("Moon icon must not be empty", moon.icon.isBlank())
    }
}