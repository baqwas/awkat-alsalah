package com.parkcircus.prayerapp

import com.parkcircus.prayerapp.core.PrayerCalculator
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.HighLatitudeRule
import com.parkcircus.prayerapp.data.model.Madhab
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * Dedicated test suite covering astronomical edge cases, all 10 calculation standards,
 * fixed interval handling, extreme latitudes, and Asr school shadow transitions.
 */
class PrayerCalculationEngineTest {

    // =========================================================================
    // 1. ASR JURISTIC SHADOW MULTIPLIER TRANSITIONS (Standard 1x vs Hanafi 2x)
    // =========================================================================

    @Test
    fun testAsrTransition_SummerSolstice_NorthernLatitude() {
        // Summer Solstice (June 21): Sun declination is at maximum (+23.44°)
        // In London (51.5074° N), afternoon shadow lengths grow slowly.
        val tz = TimeZone.getTimeZone("UTC")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.JUNE, 21, 12, 0, 0)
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

        // 1. Hanafi Asr (2x shadow) must always occur strictly after Standard Asr (1x shadow)
        assertTrue(
            "Hanafi Asr (${hanafiTimes.asr}) must occur after Standard Asr (${standardTimes.asr})",
            hanafiTimes.asr.after(standardTimes.asr)
        )

        // 2. The shadow interval difference during summer at high latitude must be positive
        val diffMinutes = (hanafiTimes.asr.time - standardTimes.asr.time) / (60 * 1000L)
        assertTrue("Asr madhab interval should be positive in summer", diffMinutes in 30..150)

        // 3. Asr must remain strictly bounded between Dhuhr (solar noon) and Maghrib (sunset)
        assertTrue(standardTimes.asr.after(standardTimes.dhuhr))
        assertTrue(standardTimes.asr.before(standardTimes.maghrib))
        assertTrue(hanafiTimes.asr.after(hanafiTimes.dhuhr))
        assertTrue(hanafiTimes.asr.before(hanafiTimes.maghrib))
    }

    @Test
    fun testAsrTransition_EquatorialLocation() {
        // Equatorial location (Singapore: 1.3521° N, 103.8198° E) on Equinox (March 21)
        val tz = TimeZone.getTimeZone("Asia/Singapore")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.MARCH, 21, 12, 0, 0)
        }
        val date = cal.time

        val standardTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 1.3521,
            longitude = 103.8198,
            method = CalculationMethod.SINGAPORE,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        val hanafiTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 1.3521,
            longitude = 103.8198,
            method = CalculationMethod.SINGAPORE,
            madhab = Madhab.HANAFI,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        assertTrue(hanafiTimes.asr.after(standardTimes.asr))
        val diffMinutes = (hanafiTimes.asr.time - standardTimes.asr.time) / (60 * 1000L)
        // At equator, 45° to 26.56° solar altitude difference takes ~70-80 minutes
        assertTrue("Equatorial Asr transition should be realistic duration (was $diffMinutes mins)", diffMinutes in 30..90)
    }

    @Test
    fun testAsrTransition_SouthernHemisphere_Winter() {
        // Southern Hemisphere (Sydney, Australia: 33.8688° S, 151.2093° E) in July
        val tz = TimeZone.getTimeZone("Australia/Sydney")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.JULY, 15, 12, 0, 0)
        }
        val date = cal.time

        val standardTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = -33.8688,
            longitude = 151.2093,
            method = CalculationMethod.MWL,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        val hanafiTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = -33.8688,
            longitude = 151.2093,
            method = CalculationMethod.MWL,
            madhab = Madhab.HANAFI,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        assertTrue("Hanafi Asr must occur after Standard Asr in Southern Hemisphere", hanafiTimes.asr.after(standardTimes.asr))
    }

    // =========================================================================
    // 2. CALCULATION METHOD COMPARISONS & ANGLE BOUNDARIES
    // =========================================================================

    @Test
    fun testAllTenCalculationMethodsProduceValidOrderedSequence() {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.AUGUST, 28, 12, 0, 0)
        }
        val date = cal.time

        // Loop through all 10 international calculation standards
        CalculationMethod.entries.forEach { method ->
            val times = PrayerCalculator.calculatePrayerTimes(
                date = date,
                latitude = 22.5411,
                longitude = 88.3639,
                method = method,
                madhab = Madhab.HANAFI,
                highLatRule = HighLatitudeRule.ANGLE_BASED,
                timeZone = tz
            )

            assertTrue("[${method.name}] Fajr must precede Sunrise", times.fajr.before(times.sunrise))
            assertTrue("[${method.name}] Sunrise must precede Dhuhr", times.sunrise.before(times.dhuhr))
            assertTrue("[${method.name}] Dhuhr must precede Asr", times.dhuhr.before(times.asr))
            assertTrue("[${method.name}] Asr must precede Maghrib", times.asr.before(times.maghrib))
            assertTrue("[${method.name}] Maghrib must precede Isha", times.maghrib.before(times.isha))
        }
    }

    @Test
    fun testFajrAngleSensitivity_EgyptianVsISNA() {
        val tz = TimeZone.getTimeZone("Africa/Cairo")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.OCTOBER, 10, 12, 0, 0)
        }
        val date = cal.time

        val egyptianTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 30.0444,
            longitude = 31.2357,
            method = CalculationMethod.EGYPTIAN,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        val isnaTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 30.0444,
            longitude = 31.2357,
            method = CalculationMethod.ISNA,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        // 19.5° Fajr (Egyptian) must be strictly earlier than 15.0° Fajr (ISNA)
        assertTrue(
            "Egyptian 19.5° Fajr (${egyptianTimes.fajr}) must precede ISNA 15.0° Fajr (${isnaTimes.fajr})",
            egyptianTimes.fajr.before(isnaTimes.fajr)
        )

        // Dhuhr, Sunrise, Maghrib should remain identical since they are purely solar-zenith based
        assertEquals(egyptianTimes.sunrise.time, isnaTimes.sunrise.time)
        assertEquals(egyptianTimes.dhuhr.time, isnaTimes.dhuhr.time)
        assertEquals(egyptianTimes.maghrib.time, isnaTimes.maghrib.time)
    }

    @Test
    fun testFixedIntervalIshaMethods_UmmAlQuraAndQatar() {
        val tz = TimeZone.getTimeZone("Asia/Qatar")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.SEPTEMBER, 1, 12, 0, 0)
        }
        val date = cal.time

        val qatarTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 25.2854,
            longitude = 51.5310,
            method = CalculationMethod.QATAR,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        val ummAlQuraTimes = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 21.4225,
            longitude = 39.8262,
            method = CalculationMethod.UMM_AL_QURA,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        // Both define Isha as exactly 90 minutes (5400 seconds) after Maghrib
        val qatarDiff = qatarTimes.isha.time - qatarTimes.maghrib.time
        val ummAlQuraDiff = ummAlQuraTimes.isha.time - ummAlQuraTimes.maghrib.time

        assertEquals(90 * 60 * 1000L, qatarDiff)
        assertEquals(90 * 60 * 1000L, ummAlQuraDiff)
    }

    // =========================================================================
    // 3. PRIME MERIDIAN & ANTIMIDNIGHT BOUNDARIES
    // =========================================================================

    @Test
    fun testGreenwichPrimeMeridianCoordinates() {
        val tz = TimeZone.getTimeZone("UTC")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.MARCH, 21, 12, 0, 0)
        }
        val date = cal.time

        val times = PrayerCalculator.calculatePrayerTimes(
            date = date,
            latitude = 51.4769,
            longitude = 0.0, // Exact Greenwich Meridian
            method = CalculationMethod.MWL,
            madhab = Madhab.STANDARD,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        assertNotNull(times.fajr)
        assertNotNull(times.dhuhr)
        assertTrue(times.fajr.before(times.sunrise))
    }
}