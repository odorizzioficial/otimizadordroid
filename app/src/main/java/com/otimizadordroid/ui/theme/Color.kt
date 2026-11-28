package com.otimizadordroid.ui.theme

import androidx.compose.ui.graphics.Color

// Extracted 1:1 from cyanide_flux/DESIGN.md ("Liquid Glass" system)
object FluxColors {
    val Surface = Color(0xFF0D141D)
    val SurfaceDim = Color(0xFF0D141D)
    val SurfaceBright = Color(0xFF333A44)
    val SurfaceContainerLowest = Color(0xFF080F18)
    val SurfaceContainerLow = Color(0xFF151C25)
    val SurfaceContainer = Color(0xFF19202A)
    val SurfaceContainerHigh = Color(0xFF242A34)
    val SurfaceContainerHighest = Color(0xFF2E353F)

    val OnSurface = Color(0xFFDCE3F0)
    val OnSurfaceVariant = Color(0xFFBAC9CC)

    val Outline = Color(0xFF849396)
    val OutlineVariant = Color(0xFF3B494C)

    val SurfaceTint = Color(0xFF00DAF3)
    val Primary = Color(0xFFC3F5FF)
    val OnPrimary = Color(0xFF00363D)
    val PrimaryContainer = Color(0xFF00E5FF)
    val OnPrimaryContainer = Color(0xFF00626E)

    val Secondary = Color(0xFFADC7FF)
    val OnSecondary = Color(0xFF002E68)
    val SecondaryContainer = Color(0xFF4A8EFF)
    val OnSecondaryContainer = Color(0xFF00285B)

    val Tertiary = Color(0xFFF2E9FF)
    val OnTertiary = Color(0xFF3C0090)
    val TertiaryContainer = Color(0xFFD9C8FF)
    val OnTertiaryContainer = Color(0xFF6C00F7)

    val Error = Color(0xFFFFB4AB)
    val OnError = Color(0xFF690005)
    val ErrorContainer = Color(0xFF93000A)
    val OnErrorContainer = Color(0xFFFFDAD6)

    val Background = Color(0xFF0D141D)
    val OnBackground = Color(0xFFDCE3F0)
    val BaseLayer = Color(0xFF0A111A)

    // Light-mode palette (functional, full "Liquid Glass" companion to the dark scheme)
    val LightBackground = Color(0xFFF5F8FB)
    val LightOnBackground = Color(0xFF13191F)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceDim = Color(0xFFE4E9EE)
    val LightSurfaceBright = Color(0xFFFFFFFF)
    val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
    val LightSurfaceContainerLow = Color(0xFFF0F4F7)
    val LightSurfaceContainer = Color(0xFFE9EEF2)
    val LightSurfaceContainerHigh = Color(0xFFE1E7EC)
    val LightSurfaceContainerHighest = Color(0xFFD9E0E6)
    val LightOnSurface = Color(0xFF13191F)
    val LightOnSurfaceVariant = Color(0xFF444F54)
    val LightOutline = Color(0xFF74838A)
    val LightOutlineVariant = Color(0xFFC3D0D3)
    val LightPrimary = Color(0xFF006875)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFF98F0FF)
    val LightOnPrimaryContainer = Color(0xFF002027)
    val LightSecondary = Color(0xFF3E5F8F)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFD3E3FF)
    val LightOnSecondaryContainer = Color(0xFF001B3D)
    val LightTertiary = Color(0xFF6842C2)
    val LightOnTertiary = Color(0xFFFFFFFF)
    val LightTertiaryContainer = Color(0xFFE9DDFF)
    val LightOnTertiaryContainer = Color(0xFF23005B)
    val LightError = Color(0xFFBA1A1A)
    val LightOnError = Color(0xFFFFFFFF)
    val LightErrorContainer = Color(0xFFFFDAD6)
    val LightOnErrorContainer = Color(0xFF410002)

    // Fixed semantic colors for Desinstalar Apps do Sistema's risk categories - same
    // in light and dark mode on purpose (a risk color that changed with theme would
    // undermine the whole point of color-coding it). Also reused by Modo Desempenho's
    // per-app toggles to flag which apps already have a tweak applied.
    val CategoryRecommended = Color(0xFF2ECC71)  // green - safe for most people
    val CategoryAdvanced = Color(0xFF3498DB)     // blue - fine if you know what it does
    val CategoryExpert = Color(0xFFF39C12)       // orange - only if you're sure
    val CategoryRisky = Color(0xFFE74C3C)        // red - same red as the Extreme mode icon
    val CategoryUnknown = Color(0xFF95A5A6)      // gray - not in our curated list yet
}
