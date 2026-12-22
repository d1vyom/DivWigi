package io.github.d1vyom.divwigi.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val scheme = darkColorScheme(
    primary = Color(0xFFA9C8FF), onPrimary = Color(0xFF10213D),
    background = Color(0xFF0B0C10), surface = Color(0xFF181A20),
    onBackground = Color(0xFFF6F7FB), onSurface = Color(0xFFF6F7FB),
    onSurfaceVariant = Color(0xFFB1B6C4),
)

private val typography = Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
        bodyLarge = bodyLarge.copy(fontSize = 16.sp, letterSpacing = 0.sp),
        labelMedium = labelMedium.copy(fontSize = 13.sp, letterSpacing = 0.sp),
    )
}

@Composable
fun DivWigiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography) {
        Surface(Modifier.fillMaxSize(), color = scheme.background) {
            Box(Modifier.safeDrawingPadding()) { content() }
        }
    }
}
