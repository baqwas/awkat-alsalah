package com.parkcircus.prayerapp.power

import android.content.*
import android.os.BatteryManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

data class BatterySnapshot(
    val percent: Int = 0,
    val isCharging: Boolean = false,
    val remainingMinutes: Int = 0,
    val standardMinutes: Int = 0,
    val lowPowerMinutes: Int = 0
) {
    val isLow: Boolean get() = percent in 1..24 && !isCharging
    val extensionMinutes: Int get() = (lowPowerMinutes - standardMinutes).coerceAtLeast(0)
}

class BatteryIntelligence(context: Context) {
    private val appContext = context.applicationContext
    private val batteryManager = appContext.getSystemService(BatteryManager::class.java)
    private val _snapshot = MutableStateFlow(BatterySnapshot())
    val snapshot: StateFlow<BatterySnapshot> = _snapshot.asStateFlow()
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = update(intent)
    }

    init {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        appContext.registerReceiver(receiver, filter)
    }

    fun close() = appContext.unregisterReceiver(receiver)

    private fun update(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percent = (level * 100f / scale).roundToInt().coerceIn(0, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val chargeUah = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) ?: 0
        val currentUa = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE) ?: 0
        val measuredMinutes = if (chargeUah > 0 && currentUa > 0) {
            (chargeUah.toDouble() / currentUa * 60.0).roundToInt()
        } else {
            (percent * 13.5).roundToInt()
        }
        val standard = measuredMinutes.coerceAtLeast(1)
        val lowPower = (standard * 1.35).roundToInt()
        _snapshot.value = BatterySnapshot(
            percent = percent,
            isCharging = charging,
            remainingMinutes = if (charging) 0 else standard,
            standardMinutes = standard,
            lowPowerMinutes = lowPower
        )
    }
}
