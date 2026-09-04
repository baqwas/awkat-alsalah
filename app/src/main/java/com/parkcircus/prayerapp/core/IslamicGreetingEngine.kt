package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

enum class IslamicGreetingWindow {
    FAJR, DUHA, DHUHR, ASR, MAGHRIB, ISHA, TAHAJJUD, JUMUAH
}

data class IslamicGreeting(
    val window: IslamicGreetingWindow,
    val icon: String,
    val english: String,
    val arabic: String,
    val german: String,
    val spanish: String,
    val remembrance: String
) {
    fun localized(locale: Locale): String = when (locale.language.lowercase(Locale.ROOT)) {
        "ar" -> arabic
        "de" -> german
        "es" -> spanish
        else -> english
    }
}

object IslamicGreetingEngine {
    fun active(
        prayers: List<PrayerScheduleItem>,
        nowMs: Long,
        locale: Locale = Locale.getDefault()
    ): IslamicGreeting {
        val zone = ZoneId.systemDefault()
        val now = Instant.ofEpochMilli(nowMs).atZone(zone)
        val fajr = prayers.time("Fajr")
        val sunrise = prayers.time("Sunrise")
        val dhuhr = prayers.time("Dhuhr")
        val asr = prayers.time("Asr")
        val maghrib = prayers.time("Maghrib")
        val isha = prayers.time("Isha")

        val fridayWindow = now.dayOfWeek == DayOfWeek.FRIDAY &&
            maghrib != null && nowMs < maghrib ||
            now.dayOfWeek == DayOfWeek.THURSDAY && maghrib != null && nowMs >= maghrib
        if (fridayWindow) return greeting(IslamicGreetingWindow.JUMUAH)

        val selected = when {
            fajr != null && nowMs >= fajr && sunrise != null && nowMs < sunrise -> IslamicGreetingWindow.FAJR
            sunrise != null && dhuhr != null && nowMs >= sunrise + 15 * 60_000L && nowMs < dhuhr -> IslamicGreetingWindow.DUHA
            dhuhr != null && asr != null && nowMs >= dhuhr && nowMs < asr -> IslamicGreetingWindow.DHUHR
            asr != null && maghrib != null && nowMs >= asr && nowMs < maghrib -> IslamicGreetingWindow.ASR
            maghrib != null && isha != null && nowMs >= maghrib && nowMs < isha -> IslamicGreetingWindow.MAGHRIB
            isha != null && fajr != null && nowMs >= isha && nowMs < fajr -> IslamicGreetingWindow.ISHA
            fajr != null && nowMs < fajr && nowMs >= fajr - 3 * 60 * 60_000L -> IslamicGreetingWindow.TAHAJJUD
            else -> IslamicGreetingWindow.ISHA
        }
        return greeting(selected)
    }

    private fun List<PrayerScheduleItem>.time(name: String): Long? =
        firstOrNull { it.name.equals(name, ignoreCase = true) }?.timeMs

    private fun greeting(window: IslamicGreetingWindow) = when (window) {
        IslamicGreetingWindow.FAJR -> IslamicGreeting(window, "🌅", "As-salamu alaykum • Blessed Morning", "السلام عليكم • صباح الخير والبركة", "As-salamu alaykum • Gesegneter Morgen", "As-salamu alaykum • Mañana bendecida", "أصبحنا وأصبح الملك لله")
        IslamicGreetingWindow.DUHA -> IslamicGreeting(window, "☀️", "As-salamu alaykum • Blessed Forenoon", "السلام عليكم • طاب يومكم بذكر الله", "As-salamu alaykum • Gesegneter Vormittag", "As-salamu alaykum • Mañana bendecida", "طاب يومكم بذكر الله")
        IslamicGreetingWindow.DHUHR -> IslamicGreeting(window, "☀️", "As-salamu alaykum • Blessed Midday", "السلام عليكم • طاب ظهركم وتقبل الله طاعتكم", "As-salamu alaykum • Gesegneter Mittag", "As-salamu alaykum • Mediodía bendecido", "طاب ظهركم وتقبل الله طاعتكم")
        IslamicGreetingWindow.ASR -> IslamicGreeting(window, "🌤️", "As-salamu alaykum • Peaceful Afternoon", "السلام عليكم • طاب مساؤكم بذكر الله", "As-salamu alaykum • Friedlicher Nachmittag", "As-salamu alaykum • Tarde apacible", "طاب مساؤكم بذكر الله")
        IslamicGreetingWindow.MAGHRIB -> IslamicGreeting(window, "🌇", "As-salamu alaykum • Blessed Evening", "السلام عليكم • مساء الخير وتقبل الله صلاتكم", "As-salamu alaykum • Gesegneter Abend", "As-salamu alaykum • Tarde bendecida", "مساء الخير وتقبل الله صلاتكم")
        IslamicGreetingWindow.ISHA -> IslamicGreeting(window, "🌌", "As-salamu alaykum • Peaceful Night", "السلام عليكم • طابت ليلتكم بالسكينة والسلام", "As-salamu alaykum • Friedvolle Nacht", "As-salamu alaykum • Noche apacible", "طابت ليلتكم بالسكينة والسلام")
        IslamicGreetingWindow.TAHAJJUD -> IslamicGreeting(window, "🌙", "As-salamu alaykum • Blessed Pre-Dawn", "السلام عليكم • وقت السحر والقيام المبارك", "As-salamu alaykum • Gesegneter Vorabend", "As-salamu alaykum • Madrugada bendecida", "وقت السحر والقيام المبارك")
        IslamicGreetingWindow.JUMUAH -> IslamicGreeting(window, "🕌", "As-salamu alaykum • Blessed Friday (Jumu'ah Mubarak)", "السلام عليكم • جمعة مباركة تقبل الله طاعتكم", "As-salamu alaykum • Gesegneter Freitag (Jumu'ah Mubarak)", "As-salamu alaykum • Viernes bendecido (Jumu'ah Mubarak)", "جمعة مباركة تقبل الله طاعتكم")
    }
}
