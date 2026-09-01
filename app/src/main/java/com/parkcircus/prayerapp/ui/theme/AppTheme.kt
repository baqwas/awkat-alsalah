package com.parkcircus.prayerapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeOption(
    val storageKey: String,
    val displayName: String,
    val description: String
) {
    EMERALD_NIGHT("emerald_night", "Emerald Night", "Deep slate with an emerald accent"),
    SANDSTONE_DAY("sandstone_day", "Sandstone Day", "Warm sandstone with a sunlit teal accent"),
    MIDNIGHT_SAPPHIRE("midnight_sapphire", "Midnight Sapphire", "Cool blue night with a clear horizon"),
    ROSE_MEDINA("rose_medina", "Rose Medina", "Rose dusk with a warm prayer-light accent"),
    OLIVE_OASIS("olive_oasis", "Olive Oasis", "Earthy olive tones inspired by a desert garden");

    companion object {
        fun fromStorageKey(key: String?) = entries.firstOrNull { it.storageKey == key } ?: EMERALD_NIGHT
    }
}

private val EmeraldNightColors = darkColorScheme(
    primary = Color(0xFF34D399),
    secondary = Color(0xFF2DD4BF),
    tertiary = Color(0xFF7DD3FC),
    background = Color(0xFF020B16),
    surface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFF1E293B),
    onBackground = Color(0xFFEEFBFF),
    onSurface = Color(0xFFEEFBFF)
)

private val SandstoneDayColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    secondary = Color(0xFFB45309),
    tertiary = Color(0xFF0369A1),
    background = Color(0xFFF5EBDD),
    surface = Color(0xFFFFF8EF),
    surfaceVariant = Color(0xFFEADBC8),
    onBackground = Color(0xFF2F261E),
    onSurface = Color(0xFF2F261E)
)

private val MidnightSapphireColors = darkColorScheme(
    primary = Color(0xFF93C5FD), secondary = Color(0xFF67E8F9),
    background = Color(0xFF071225), surface = Color(0xFF101D38), surfaceVariant = Color(0xFF1E3154)
)
private val RoseMedinaColors = darkColorScheme(
    primary = Color(0xFFFDA4AF), secondary = Color(0xFFF9A8D4),
    background = Color(0xFF21131D), surface = Color(0xFF35202D), surfaceVariant = Color(0xFF503244)
)
private val OliveOasisColors = darkColorScheme(
    primary = Color(0xFFBEF264), secondary = Color(0xFFA3E635),
    background = Color(0xFF172117), surface = Color(0xFF253323), surfaceVariant = Color(0xFF3C4A32)
)

data class SolarGradientPalette(val dawn: Color, val zenith: Color, val sunset: Color, val horizonGlow: Color)

fun solarGradientPalette(option: AppThemeOption): SolarGradientPalette = when (option) {
    AppThemeOption.EMERALD_NIGHT -> SolarGradientPalette(Color(0xFF102A43), Color(0xFF123D4A), Color(0xFF321E35), Color(0xFF34D399))
    AppThemeOption.SANDSTONE_DAY -> SolarGradientPalette(Color(0xFFF5EBDD), Color(0xFFFFF4D6), Color(0xFFE8C7A0), Color(0xFFF59E0B))
    AppThemeOption.MIDNIGHT_SAPPHIRE -> SolarGradientPalette(Color(0xFF0B1734), Color(0xFF123C68), Color(0xFF35254F), Color(0xFF60A5FA))
    AppThemeOption.ROSE_MEDINA -> SolarGradientPalette(Color(0xFF241827), Color(0xFF653B4A), Color(0xFF4B253B), Color(0xFFFB7185))
    AppThemeOption.OLIVE_OASIS -> SolarGradientPalette(Color(0xFF17251D), Color(0xFF3D552E), Color(0xFF4B3A26), Color(0xFFBEF264))
}

@Composable
fun AwkatAlsalahAppTheme(
    option: AppThemeOption,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = when (option) {
            AppThemeOption.SANDSTONE_DAY -> SandstoneDayColors
            AppThemeOption.MIDNIGHT_SAPPHIRE -> MidnightSapphireColors
            AppThemeOption.ROSE_MEDINA -> RoseMedinaColors
            AppThemeOption.OLIVE_OASIS -> OliveOasisColors
            AppThemeOption.EMERALD_NIGHT -> EmeraldNightColors
        },
        content = content
    )
}
