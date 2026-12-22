package com.rahat.expressivealarm.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.rahat.expressivealarm.data.AlarmFormatters
import com.rahat.expressivealarm.data.AlarmItem
import java.util.Calendar
import kotlinx.coroutines.CancellationException

@Stable
class ExpressiveHaptics(
    private val view: View,
    context: Context,
    enabled: Boolean = true
) {
    var enabled: Boolean by mutableStateOf(enabled)
    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    fun tick() {
        if (!enabled) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && vibrator?.hasVibrator() == true) {
                vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
        }
    }

    fun impactMedium() {
        if (!enabled) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && vibrator?.hasVibrator() == true) {
                vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            }
        }
    }

    fun confirm() {
        if (!enabled) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
                vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            }
        }
    }
}

/**
 * Nullable default prevents crashes inside ModalBottomSheet, Dialogs, Popups,
 * or Compose previews when a CompositionLocal isn't explicitly bridged.
 */
val LocalExpressiveHaptics = staticCompositionLocalOf<ExpressiveHaptics?> { null }

@Composable
fun rememberExpressiveHaptics(enabled: Boolean = true): ExpressiveHaptics {
    val view = LocalView.current
    val context = LocalContext.current
    return remember(view, context) { ExpressiveHaptics(view, context, enabled) }.also {
        it.enabled = enabled
    }
}

/**
 * Buttery, tactile Material 3 Expressive press response:
 * - Instant damped scale-down on press (0.965f) with crisp spring settle on release
 * - Includes bounded Material ripple when clickable so taps feel responsive & natural
 * - Never causes jittery wobble or gesture conflicts
 */
fun Modifier.expressivePressScale(
    pressedScale: Float = 0.965f,
    enabled: Boolean = true,
    showRipple: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val resolvedSource = interactionSource ?: remember { MutableInteractionSource() }
    val scale = remember { Animatable(1f) }
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(resolvedSource, enabled) {
        if (!enabled) {
            isPressed = false
            return@LaunchedEffect
        }
        try {
            resolvedSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> isPressed = true
                    is PressInteraction.Release, is PressInteraction.Cancel -> isPressed = false
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        }
    }

    LaunchedEffect(isPressed, pressedScale, enabled) {
        val target = if (enabled && isPressed) pressedScale else 1f
        scale.animateTo(
            targetValue = target,
            animationSpec = if (isPressed) {
                spring(dampingRatio = 0.88f, stiffness = 950f)
            } else {
                spring(dampingRatio = 0.72f, stiffness = 500f)
            }
        )
    }

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = resolvedSource,
            indication = if (showRipple) ripple(bounded = true) else null,
            enabled = enabled,
            onClick = onClick
        )
    } else Modifier

    this
        .graphicsLayer {
            if (size.width <= 0f || size.height <= 0f) return@graphicsLayer
            scaleX = scale.value
            scaleY = scale.value
        }
        .then(clickMod)
}

// ---------------------------------------------------------------------------
// Shared Bengali time & date helpers + skip-aware trigger calculation
// ---------------------------------------------------------------------------

private val BN_WEEKDAYS_FULL = mapOf(
    Calendar.SATURDAY to "শনিবার",
    Calendar.SUNDAY to "রবিবার",
    Calendar.MONDAY to "সোমবার",
    Calendar.TUESDAY to "মঙ্গলবার",
    Calendar.WEDNESDAY to "বুধবার",
    Calendar.THURSDAY to "বৃহস্পতিবার",
    Calendar.FRIDAY to "শুক্রবার"
)

private val BN_MONTHS = listOf(
    "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
    "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
)

internal fun isSkipActive(alarm: AlarmItem, nowMillis: Long = System.currentTimeMillis()): Boolean {
    val skip = alarm.skipNextTriggerMillis ?: return false
    return skip > nowMillis
}

internal fun effectiveNextTriggerMillis(
    alarm: AlarmItem,
    nowMillis: Long = System.currentTimeMillis()
): Long {
    val next = AlarmFormatters.nextTriggerMillis(alarm, nowMillis)
    val skip = alarm.skipNextTriggerMillis ?: return next
    if (skip <= nowMillis) return next
    return if (next / 60_000L == skip / 60_000L) {
        AlarmFormatters.nextTriggerMillis(alarm, skip + 60_000L)
    } else {
        next
    }
}

private fun bengaliPeriodWord(hour24: Int): String = when (hour24) {
    in 4..11 -> "সকাল"
    in 12..15 -> "দুপুর"
    in 16..17 -> "বিকেল"
    in 18..19 -> "সন্ধ্যা"
    else -> "রাত"
}

internal fun formatBengaliClockBn(hour24: Int, minute: Int): String {
    val h12 = when (val h = hour24 % 12) {
        0 -> 12
        else -> h
    }
    val mm = minute.toString().padStart(2, '0')
    val hourBn = AlarmFormatters.toBengaliNumber(h12)
    val minuteBn = mm.map { ch ->
        if (ch in '0'..'9') AlarmFormatters.toBengaliNumber(ch - '0') else ch.toString()
    }.joinToString("")
    return "${bengaliPeriodWord(hour24)} $hourBn:$minuteBn"
}

internal fun formatDayAndClockBn(
    triggerMillis: Long,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val cal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
    val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val tomorrowCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }

    fun sameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    val dayWord = when {
        sameDay(cal, nowCal) -> "আজ"
        sameDay(cal, tomorrowCal) -> "আগামীকাল"
        else -> BN_WEEKDAYS_FULL[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
    }
    val clock = formatBengaliClockBn(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    return if (dayWord.isEmpty()) clock else "$dayWord $clock"
}

internal fun formatBengaliDateBn(millis: Long = System.currentTimeMillis()): String {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    val weekday = BN_WEEKDAYS_FULL[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
    val day = AlarmFormatters.toBengaliNumber(cal.get(Calendar.DAY_OF_MONTH))
    val month = BN_MONTHS.getOrElse(cal.get(Calendar.MONTH)) { "" }
    return "$weekday, $day $month"
}

internal fun formatDurationUntilBn(
    targetMillis: Long,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val diffMin = ((targetMillis - nowMillis).coerceAtLeast(0L) / 60_000L).toInt()
    if (diffMin <= 0) return "১ মিনিটেরও কম"
    val hours = diffMin / 60
    val mins = diffMin % 60
    return when {
        hours == 0 -> "${AlarmFormatters.toBengaliNumber(mins)} মিনিট"
        mins == 0 -> "${AlarmFormatters.toBengaliNumber(hours)} ঘণ্টা"
        else -> "${AlarmFormatters.toBengaliNumber(hours)} ঘণ্টা ${AlarmFormatters.toBengaliNumber(mins)} মিনিট"
    }
}
