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

// Curated Material 3 Expressive Indigo/Iris static fallback palette
private val ExpressiveLightColors = expressiveLightColorScheme().copy(
    primary = Color(0xFF4338CA),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF5B5F7A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4E7F5),
    onSecondaryContainer = Color(0xFF181B2E),
    tertiary = Color(0xFF9333EA),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3E8FF),
    onTertiaryContainer = Color(0xFF3B0764),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    background = Color(0xFFF6F6FB),
    onBackground = Color(0xFF111322),
    surface = Color(0xFFF6F6FB),
    onSurface = Color(0xFF111322),
    surfaceVariant = Color(0xFFE6E8F4),
    onSurfaceVariant = Color(0xFF494D68),
    outline = Color(0xFF7A7E99),
    outlineVariant = Color(0xFFD6D9EA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEEF0F9),
    surfaceContainerHigh = Color(0xFFE6E8F4),
    surfaceContainerHighest = Color(0xFFDDDFEE)
)

private val ExpressiveDarkColors = darkColorScheme(
    primary = Color(0xFFA5B4FC),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFC2C6E0),
    onSecondary = Color(0xFF282B42),
    secondaryContainer = Color(0xFF2A2D42),
    onSecondaryContainer = Color(0xFFE4E7F5),
    tertiary = Color(0xFFD8B4FE),
    onTertiary = Color(0xFF3B0764),
    tertiaryContainer = Color(0xFF581C87),
    onTertiaryContainer = Color(0xFFF3E8FF),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = Color(0xFF0E0F17),
    onBackground = Color(0xFFE8EAF6),
    surface = Color(0xFF0E0F17),
    onSurface = Color(0xFFE8EAF6),
    surfaceVariant = Color(0xFF232638),
    onSurfaceVariant = Color(0xFFA7ACC7),
    outline = Color(0xFF6B708E),
    outlineVariant = Color(0xFF2C2F45),
    surfaceContainerLowest = Color(0xFF090A10),
    surfaceContainerLow = Color(0xFF161824),
    surfaceContainer = Color(0xFF1B1E2C),
    surfaceContainerHigh = Color(0xFF232638),
    surfaceContainerHighest = Color(0xFF2C3045)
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
    lineHeight = (sizeSp * 1.34f).sp,
    fontWeight = weight,
    letterSpacing = letterSpacingSp.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)

private val ExpressiveTypography = Typography(
    displayLarge = expressiveTextStyle(56f, FontWeight.Bold, -1.2f),
    displayMedium = expressiveTextStyle(44f, FontWeight.SemiBold, -0.8f),
    displaySmall = expressiveTextStyle(36f, FontWeight.Bold, -0.5f),
    headlineLarge = expressiveTextStyle(32f, FontWeight.Bold, -0.4f),
    headlineMedium = expressiveTextStyle(26f, FontWeight.Bold, -0.2f),
    headlineSmall = expressiveTextStyle(22f, FontWeight.SemiBold),
    titleLarge = expressiveTextStyle(20f, FontWeight.SemiBold),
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
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Smooth Material 3 Expressive scalloped cookie-badge shape (inspired by
 * MaterialShapes.Cookie9Sided) for hero alarm icons and the ringing halo.
 */
class ScallopBadgeShape(
    private val lobes: Int = 9,
    private val depth: Float = 0.085f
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
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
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
