package com.parkcircus.prayerapp.core

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

data class DstAdvisory(val hoursUntil: Long, val label: String)

object DstTransitionAdvisor {
    fun upcoming(epochMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): DstAdvisory? {
        val now = Instant.ofEpochMilli(epochMs)
        val transition = zoneId.rules.nextTransition(now) ?: return null
        val hours = Duration.between(now, transition.instant).toHours()
        return if (hours in 24..48) {
            DstAdvisory(hours, if (transition.offsetAfter.totalSeconds > transition.offsetBefore.totalSeconds) {
                "Clock moves forward"
            } else {
                "Clock moves back"
            })
        } else {
            null
        }
    }
}
