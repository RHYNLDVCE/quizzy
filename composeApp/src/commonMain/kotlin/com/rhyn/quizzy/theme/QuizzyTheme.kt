package com.rhyn.quizzy.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val DirtyWhite = Color(0xFFF2F2F0)   // Main Background (Warm/Dirty White)
val PureWhite = Color(0xFFFFFFFF)    // Surface/Cards
val JetBlack = Color(0xFF1A1A1A)     // Primary Text / Active Elements
val SoftGrey = Color(0xFFE0E0E0)     // Borders / Dividers
val TextGrey = Color(0xFF666666)     // Secondary Text

// --- SHAPES: Sharper corners (Minimal) ---
val MinimalShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(4.dp),      // Buttons / Inputs
    medium = RoundedCornerShape(6.dp),     // Cards / Dialogs
    large = RoundedCornerShape(8.dp),      // Large containers
    extraLarge = RoundedCornerShape(12.dp)
)

private val LightColorScheme = lightColorScheme(
    primary = JetBlack,              // Black buttons/highlights
    onPrimary = Color.White,
    background = DirtyWhite,         // The "Dirty White" background
    onBackground = JetBlack,
    surface = PureWhite,             // Cards pop against the dirty white
    onSurface = JetBlack,
    surfaceVariant = Color(0xFFEEEEEE), // Slightly darker white for sidebars
    onSurfaceVariant = JetBlack,
    outline = SoftGrey
)

// (Optional) Dark mode version if needed
private val DarkColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = JetBlack,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    outline = Color(0xFF333333)
)

@Composable
fun QuizzyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = MinimalShapes, // Apply the sharper shapes
        typography = MaterialTheme.typography,
        content = content
    )
}