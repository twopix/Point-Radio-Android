package com.pointradio.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgPrimary = Color(0xFF141414)
val SurfaceCard = Color(0xFF1E1E1E)
val SurfaceHeader = Color(0xFF1B1B1B)
val CrimsonRed = Color(0xFFC80913)
val CrimsonHighlight = Color(0xFFE11D2A)
val BrassCream = Color(0xFFEFE0BA)
val DialInk = Color(0xFF1B1916)
val DialSubInk = Color(0xFF3D3629)
val DialMutedInk = Color(0xFF5C5342)

private val PointRadioColors = darkColorScheme(
    primary = CrimsonRed,
    background = BgPrimary,
    surface = SurfaceCard,
    onPrimary = Color.White,
    onBackground = Color(0xFFF5F5F5),
    onSurface = Color(0xFFF5F5F5)
)

@Composable
fun PointRadioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PointRadioColors,
        content = content
    )
}
