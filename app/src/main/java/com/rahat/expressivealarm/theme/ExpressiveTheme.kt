package com.rahat.expressivealarm.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// Warm Alabaster & Sunrise Terracotta (Light Mode) — Editorial Material 3 Expressive palette
private val ExpressiveLightColors = expressiveLightColorScheme().copy(
    primary = Color(0xFFC84B11),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE4D1),
    onPrimaryContainer = Color(0xFF4A1700),
    secondary = Color(0xFF755A4A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5E6DA),
    onSecondaryContainer = Color(0xFF2B180D),
    tertiary = Color(0xFF0F6B5D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD4F2EB),
    onTertiaryContainer = Color(0xFF00201B),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFBF7F2),
    onBackground = Color(0xFF1C1714),
    surface = Color(0xFFFBF7F2),
    onSurface = Color(0xFF1C1714),
    surfaceVariant = Color(0xFFEDE4DA),
    onSurfaceVariant = Color(0xFF665B52),
    outline = Color(0xFF8C7E73),
    outlineVariant = Color(0xFFE0D5C9),
    inverseSurface = Color(0xFF2B2420),
    inverseOnSurface = Color(0xFFFBF4EE),
    inversePrimary = Color(0xFFFFB07C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF3ECE3),
    surfaceContainerHigh = Color(0xFFEAE0D3),
    surfaceContainerHighest = Color(0xFFEDE5DB)
)

// Velvet Obsidian & Warm Amber Glow (Dark Mode) — Inspired by flagship Pixel Clock
private val ExpressiveDarkColors = darkColorScheme(
    primary = Color(0xFFFFB07C),
    onPrimary = Color(0xFF4E1B00),
    primaryContainer = Color(0xFF4D2510),
    onPrimaryContainer = Color(0xFFFFE1CD),
    secondary = Color(0xFFDFC2AF),
    onSecondary = Color(0xFF3E2B1E),
    secondaryContainer = Color(0xFF352B25),
    onSecondaryContainer = Color(0xFFF5E2D4),
    tertiary = Color(0xFF7DD4C4),
    onTertiary = Color(0xFF003730),
    tertiaryContainer = Color(0xFF103A33),
    onTertiaryContainer = Color(0xFFB5EFE4),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5A1A19),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F0D0C),
    onBackground = Color(0xFFF7F0E9),
    surface = Color(0xFF0F0D0C),
    onSurface = Color(0xFFF7F0E9),
    surfaceVariant = Color(0xFF26211E),
    onSurfaceVariant = Color(0xFFB8ACA2),
    outline = Color(0xFF7E7168),
    outlineVariant = Color(0xFF352E2A),
    inverseSurface = Color(0xFFF3EAE1),
    inverseOnSurface = Color(0xFF1F1A17),
    inversePrimary = Color(0xFFC84B11),
    surfaceContainerLowest = Color(0xFF0A0908),
    surfaceContainerLow = Color(0xFF1B1816),
    surfaceContainer = Color(0xFF24201D),
    surfaceContainerHigh = Color(0xFF2E2925),
    surfaceContainerHighest = Color(0xFF2A2521)
)

/**
 * Bengali-safe text style (~1.35x line height with font padding preserved)
 * so matras and conjuncts are never clipped across large titles and clocks.
 */
private fun expressiveTextStyle(
    sizeSp: Float,
    weight: FontWeight = FontWeight.Normal,
    letterSpacingSp: Float = 0f
): TextStyle = TextStyle(
    fontSize = sizeSp.sp,
    lineHeight = (sizeSp * 1.35f).sp,
    fontWeight = weight,
    letterSpacing = letterSpacingSp.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)

private val ExpressiveTypography = Typography(
    displayLarge = expressiveTextStyle(56f, FontWeight.Bold, 0f).copy(fontFeatureSettings = "tnum"),
    displayMedium = expressiveTextStyle(44f, FontWeight.SemiBold, 0f).copy(fontFeatureSettings = "tnum"),
    displaySmall = expressiveTextStyle(36f, FontWeight.Bold, 0f).copy(fontFeatureSettings = "tnum"),
    headlineLarge = expressiveTextStyle(30f, FontWeight.Bold, 0f),
    headlineMedium = expressiveTextStyle(25f, FontWeight.Bold, 0f),
    headlineSmall = expressiveTextStyle(22f, FontWeight.SemiBold),
    titleLarge = expressiveTextStyle(20f, FontWeight.Bold),
    titleMedium = expressiveTextStyle(16f, FontWeight.SemiBold),
    titleSmall = expressiveTextStyle(14f, FontWeight.SemiBold),
    bodyLarge = expressiveTextStyle(16f, FontWeight.Normal),
    bodyMedium = expressiveTextStyle(14f, FontWeight.Normal),
    bodySmall = expressiveTextStyle(12f, FontWeight.Normal),
    labelLarge = expressiveTextStyle(14f, FontWeight.SemiBold),
    labelMedium = expressiveTextStyle(12f, FontWeight.SemiBold),
    labelSmall = expressiveTextStyle(11f, FontWeight.Medium)
)

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/** Smooth Material 3 Expressive scalloped badge (inspired by MaterialShapes.Cookie9Sided). */
class ScallopBadgeShape(
    private val lobes: Int = 9,
    private val depth: Float = 0.08f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = min(cx, cy) * (1f - depth)
        val amp = min(cx, cy) * depth
        val steps = lobes * 12
        val path = Path()
        for (i in 0..steps) {
            val theta = (2.0 * PI * i) / steps
            val r = baseRadius + amp * cos(lobes * theta).toFloat()
            val x = cx + r * cos(theta).toFloat()
            val y = cy + r * sin(theta).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveAlarmTheme(
    darkTheme: Boolean,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            runCatching {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }.getOrElse { if (darkTheme) ExpressiveDarkColors else ExpressiveLightColors }
        }
        darkTheme -> ExpressiveDarkColors
        else -> ExpressiveLightColors
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = ExpressiveTypography,
        shapes = ExpressiveShapes,
        content = content
    )
}
