package com.rahat.expressivealarm

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.rahat.expressivealarm.data.AlarmFormatters
import com.rahat.expressivealarm.data.AlarmStore
import com.rahat.expressivealarm.engine.AlarmRingingService
import com.rahat.expressivealarm.engine.AlarmScheduler
import com.rahat.expressivealarm.theme.ExpressiveAlarmTheme
import com.rahat.expressivealarm.theme.ScallopBadgeShape
import com.rahat.expressivealarm.ui.ExpressiveIcons
import com.rahat.expressivealarm.ui.LocalExpressiveHaptics
import com.rahat.expressivealarm.ui.expressivePressScale
import com.rahat.expressivealarm.ui.formatBengaliDateBn
import com.rahat.expressivealarm.ui.rememberExpressiveHaptics
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class AlarmRingActivity : ComponentActivity() {

    private var onVolumeKeySnooze: (() -> Unit)? = null

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                onVolumeKeySnooze?.invoke()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        recreate()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val settings = AlarmStore.loadSettings(this)
        val style = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        super.onCreate(savedInstanceState)

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, 101)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "অ্যালার্ম"
        val timeText = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_TIME) ?: "06:00 AM"
        val primarySnooze = AlarmRingingService.FIXED_SNOOZE_MINUTES
        val ringDuration = intent.getIntExtra(AlarmScheduler.EXTRA_RING_DURATION, settings.ringDurationMinutes)
        val vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true)
        val snoozeCount = intent.getIntExtra("snoozeCount", 0).coerceAtLeast(0)
        val maxSnoozeCount = intent.getIntExtra("maxSnoozeCount", settings.maxSnoozeCount)
        val snoozesLeft = maxSnoozeCount - snoozeCount

        var actionSent = false
        fun triggerAction(serviceAction: String, snoozeMinutes: Int = primarySnooze) {
            if (actionSent) return
            actionSent = true
            runCatching {
                startService(Intent(this, AlarmRingingService::class.java).apply {
                    action = serviceAction
                    putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                    putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
                    putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
                    putExtra(AlarmScheduler.EXTRA_RING_DURATION, ringDuration)
                    putExtra(AlarmScheduler.EXTRA_VIBRATE, vibrate)
                    putExtra("snoozeCount", snoozeCount)
                    putExtra("maxSnoozeCount", maxSnoozeCount)
                })
            }
            finish()
        }

        onVolumeKeySnooze = if (snoozesLeft > 0) {
            { triggerAction(AlarmRingingService.ACTION_SNOOZE, primarySnooze) }
        } else null

        setContent {
            ExpressiveAlarmTheme(darkTheme = true, dynamicColor = false) {
                val cs = MaterialTheme.colorScheme
                val haptics = rememberExpressiveHaptics(enabled = true)
                val badgeShape = remember { ScallopBadgeShape(lobes = 9, depth = 0.08f) }
                val pulse = rememberInfiniteTransition(label = "ringPulse")
                val haloScale by pulse.animateFloat(
                    initialValue = 0.90f,
                    targetValue = 1.26f,
                    animationSpec = infiniteRepeatable(tween(1150), RepeatMode.Reverse),
                    label = "haloScale"
                )
                val haloRotate by pulse.animateFloat(
                    initialValue = -14f,
                    targetValue = 14f,
                    animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
                    label = "haloRotate"
                )

                CompositionLocalProvider(LocalExpressiveHaptics provides haptics) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0xFF21140E), Color(0xFF0A0807))))
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(Modifier.height(40.dp))
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(136.dp)
                                        .graphicsLayer {
                                            scaleX = haloScale
                                            scaleY = haloScale
                                            rotationZ = haloRotate
                                        }
                                        .clip(badgeShape)
                                        .background(cs.primary.copy(alpha = 0.20f))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(badgeShape)
                                        .background(cs.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(ExpressiveIcons.Bell, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(36.dp))
                                }
                            }
                            Spacer(Modifier.height(28.dp))
                            Text(
                                text = timeText,
                                color = Color.White,
                                fontSize = 62.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = (-1.6).sp,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(label, color = Color.White.copy(alpha = 0.78f), fontSize = 18.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text(formatBengaliDateBn(), color = Color.White.copy(alpha = 0.50f), fontSize = 14.sp)
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (snoozesLeft > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = cs.primaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                        .expressivePressScale(onClick = {
                                            haptics.impactMedium()
                                            triggerAction(AlarmRingingService.ACTION_SNOOZE)
                                        })
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = AlarmFormatters.formatSnoozeActionLabel(primarySnooze),
                                            color = cs.onPrimaryContainer,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf(10, 20, 30).forEach { minutes ->
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.12f),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(46.dp)
                                                .expressivePressScale(onClick = {
                                                    haptics.impactMedium()
                                                    triggerAction(AlarmRingingService.ACTION_SNOOZE, minutes)
                                                })
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    AlarmFormatters.formatMinutesBn(minutes),
                                                    color = Color.White.copy(alpha = 0.90f),
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = "আর ${AlarmFormatters.toBengaliNumber(snoozesLeft)} বার স্নুজ করা যাবে",
                                    color = Color.White.copy(alpha = 0.55f),
                                    fontSize = 12.5.sp
                                )
                            } else {
                                Text(
                                    text = "স্নুজের সীমা শেষ — এবার উঠে পড়ুন",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            SlideToStopPill(onDismissed = {
                                haptics.confirm()
                                triggerAction(AlarmRingingService.ACTION_DISMISS)
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideToStopPill(onDismissed: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalExpressiveHaptics.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val trackHeight = 68.dp
    val thumbSize = 56.dp
    val pad = 6.dp

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(cs.primary.copy(alpha = 0.24f))
                .padding(pad),
            contentAlignment = Alignment.CenterStart
        ) {
            val maxDragPx = with(density) { (maxWidth - thumbSize).toPx() }.coerceAtLeast(1f)
            val dragOffset = remember { Animatable(0f) }
            var crossedMid by remember { mutableStateOf(false) }
            var done by remember { mutableStateOf(false) }
            val progress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)

            Text(
                text = "স্লাইড করে বন্ধ করুন",
                color = Color.White.copy(alpha = (0.9f * (1f - progress * 1.4f)).coerceIn(0f, 1f)),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )

            Box(
                modifier = Modifier
                    .offset { IntOffset(dragOffset.value.roundToInt(), 0) }
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(cs.primary)
                    .pointerInput(maxDragPx) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, dragAmount ->
                                if (done) return@detectHorizontalDragGestures
                                change.consume()
                                val next = (dragOffset.value + dragAmount).coerceIn(0f, maxDragPx)
                                if (!crossedMid && next > maxDragPx * 0.5f) {
                                    crossedMid = true
                                    haptics?.tick()
                                }
                                scope.launch { dragOffset.snapTo(next) }
                            },
                            onDragEnd = {
                                if (done) return@detectHorizontalDragGestures
                                if (dragOffset.value >= maxDragPx * 0.78f) {
                                    done = true
                                    scope.launch {
                                        dragOffset.animateTo(maxDragPx, spring(dampingRatio = 0.8f, stiffness = 500f))
                                        onDismissed()
                                    }
                                } else {
                                    crossedMid = false
                                    scope.launch { dragOffset.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 420f)) }
                                }
                            },
                            onDragCancel = {
                                crossedMid = false
                                scope.launch { dragOffset.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 420f)) }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(ExpressiveIcons.ChevronRight, contentDescription = "বন্ধ করুন", tint = cs.onPrimary, modifier = Modifier.size(26.dp))
            }
        }

        Text(
            text = "অথবা ট্যাপ করে বন্ধ করুন",
            color = Color.White.copy(alpha = 0.52f),
            fontSize = 12.sp,
            modifier = Modifier
                .heightIn(min = 40.dp)
                .clip(CircleShape)
                .clickable(onClick = onDismissed)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = "ট্যাপ করে অ্যালার্ম বন্ধ করুন"
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}
