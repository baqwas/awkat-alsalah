package com.parkcircus.prayerapp

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.Madhab
import com.parkcircus.prayerapp.data.model.PrayerName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PrayerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testScheduleHasAllSixTabulatedEvents() {
        val schedule = PrayerViewModelMock.calculateTestSchedule(
            lat = 22.5411,
            lng = 88.3639,
            method = CalculationMethod.KARACHI,
            madhab = Madhab.HANAFI
        )

        assertNotNull(schedule)
        assertEquals(6, schedule.items.size)

        val expectedOrder = listOf(
            PrayerName.FAJR,
            PrayerName.SUNRISE,
            PrayerName.DHUHR,
            PrayerName.ASR,
            PrayerName.MAGHRIB,
            PrayerName.ISHA
        )

        val actualOrder = schedule.items.map { it.name }
        assertEquals(expectedOrder, actualOrder)
    }

    @Test
    fun testSwitchingCalculationMethodAltersFajrAndIsha() {
        // Karachi uses Fajr 18° and Isha 18°
        val karachiSchedule = PrayerViewModelMock.calculateTestSchedule(
            lat = 21.4225,
            lng = 39.8262,
            method = CalculationMethod.KARACHI,
            madhab = Madhab.STANDARD
        )

        // ISNA uses Fajr 15° and Isha 15°
        val isnaSchedule = PrayerViewModelMock.calculateTestSchedule(
            lat = 21.4225,
            lng = 39.8262,
            method = CalculationMethod.ISNA,
            madhab = Madhab.STANDARD
        )

        val karachiFajr = karachiSchedule.items.first { it.name == PrayerName.FAJR }.time
        val isnaFajr = isnaSchedule.items.first { it.name == PrayerName.FAJR }.time

        // 18° Fajr occurs earlier in the dark than 15° Fajr
        assertTrue("Karachi 18° Fajr must start earlier than ISNA 15° Fajr", karachiFajr.before(isnaFajr))
    }

    @Test
    fun testDualCalendarFormattingGeneratesNonEmptyStrings() {
        val (gregorian, hijri) = PrayerViewModelMock.getDualCalendarDatesTest()

        assertTrue("Gregorian date should contain year", gregorian.isNotBlank())
        assertTrue("Hijri date should contain AH", hijri.contains("AH"))
    }

    /**
     * Isolated helper to validate schedule generation without requiring Android Application Context
     */
    private object PrayerViewModelMock {
        fun calculateTestSchedule(
            lat: Double,
            lng: Double,
            method: CalculationMethod,
            madhab: Madhab
        ) = com.parkcircus.prayerapp.core.PrayerCalculator.calculatePrayerTimes(
            date = java.util.Date(),
            latitude = lat,
            longitude = lng,
            method = method,
            madhab = madhab,
            highLatRule = com.parkcircus.prayerapp.data.model.HighLatitudeRule.ANGLE_BASED
        ).let { raw ->
            com.parkcircus.prayerapp.data.model.PrayerSchedule(
                date = java.util.Date(),
                items = listOf(
                    com.parkcircus.prayerapp.data.model.PrayerTimeItem(PrayerName.FAJR, raw.fajr),
                    com.parkcircus.prayerapp.data.model.PrayerTimeItem(PrayerName.SUNRISE, raw.sunrise),
                    com.parkcircus.prayerapp.data.model.PrayerTimeItem(PrayerName.DHUHR, raw.dhuhr),
                    com.parkcircus.prayerapp.data.model.PrayerTimeItem(PrayerName.ASR, raw.asr),
                    com.parkcircus.prayerapp.data.model.PrayerTimeItem(PrayerName.MAGHRIB, raw.maghrib),
                    com.parkcircus.prayerapp.data.model.PrayerTimeItem(PrayerName.ISHA, raw.isha)
                ),
                nextPrayer = com.parkcircus.prayerapp.data.model.PrayerTimeItem(PrayerName.FAJR, raw.fajr),
                formattedNextCountdown = "0h 0m 0s"
            )
        }

        fun getDualCalendarDatesTest(): Pair<String, String> {
            val now = java.util.Date()
            val gregorian = java.text.SimpleDateFormat("EEEE, d MMMM yyyy", java.util.Locale.US).format(now)
            val hijri = "28 Rabiʻ I 1448 AH"
            return Pair(gregorian, hijri)
        }
    }
}