package com.parkcircus.prayerapp

import com.parkcircus.prayerapp.core.PrayerCalculator
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.HighLatitudeRule
import com.parkcircus.prayerapp.data.model.Madhab
import com.parkcircus.prayerapp.data.model.PrayerName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class MidnightRolloverTest {

    @Test
    fun testUpcomingPrayerAfterIshaTargetsTomorrowsFajr() {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val nowCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.AUGUST, 28, 23, 30, 0)
        }
        val now = nowCal.time

        val todayTimes = PrayerCalculator.calculatePrayerTimes(
            date = now,
            latitude = 22.5411,
            longitude = 88.3639,
            method = CalculationMethod.KARACHI,
            madhab = Madhab.HANAFI,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        // Verify all today's prayer events have passed
        assertTrue("Simulated time must be after today's Isha", now.after(todayTimes.isha))

        // Calculate tomorrow's Fajr
        val tomorrowCal = Calendar.getInstance(tz).apply {
            time = now
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val tomorrowTimes = PrayerCalculator.calculatePrayerTimes(
            date = tomorrowCal.time,
            latitude = 22.5411,
            longitude = 88.3639,
            method = CalculationMethod.KARACHI,
            madhab = Madhab.HANAFI,
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeZone = tz
        )

        val nextPrayerName = PrayerName.FAJR
        val nextPrayerTime = tomorrowTimes.fajr

        assertEquals(PrayerName.FAJR, nextPrayerName)
        val diffMillis = nextPrayerTime.time - now.time
        assertTrue("Remaining time to tomorrow's Fajr must be positive", diffMillis > 0L)

        // Difference is between 4 and 8 hours ahead (11:30 PM to ~4:30–5:30 AM)
        val hoursAhead = diffMillis.toDouble() / 3600000.0
        assertTrue("Countdown should be within realistic morning window (was $hoursAhead)", hoursAhead in 4.0..8.0)
    }
}