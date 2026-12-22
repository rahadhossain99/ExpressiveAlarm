package com.rahat.expressivealarm

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rahat.expressivealarm.data.AlarmFormatters
import com.rahat.expressivealarm.data.AlarmItem
import com.rahat.expressivealarm.data.AlarmSettings
import com.rahat.expressivealarm.data.AlarmStore
import com.rahat.expressivealarm.data.AlarmTab
import com.rahat.expressivealarm.engine.AlarmReceiver
import com.rahat.expressivealarm.engine.AlarmScheduler
import com.rahat.expressivealarm.engine.AlarmVolume
import com.rahat.expressivealarm.engine.BedtimeReminder
import com.rahat.expressivealarm.engine.TonePreviewPlayer
import com.rahat.expressivealarm.theme.ExpressiveAlarmTheme
import com.rahat.expressivealarm.ui.AddEditAlarmSheet
import com.rahat.expressivealarm.ui.AlarmsScreen
import com.rahat.expressivealarm.ui.ExpressiveFloatingNavBar
import com.rahat.expressivealarm.ui.ExpressiveIcons
import com.rahat.expressivealarm.ui.LocalExpressiveHaptics
import com.rahat.expressivealarm.ui.SettingsScreen
import com.rahat.expressivealarm.ui.SoundsScreen
import com.rahat.expressivealarm.ui.effectiveNextTriggerMillis
import com.rahat.expressivealarm.ui.formatDayAndClockBn
import com.rahat.expressivealarm.ui.formatDurationUntilBn
import com.rahat.expressivealarm.ui.rememberExpressiveHaptics
import kotlinx.coroutines.delay
import java.util.Calendar

class MainActivity : ComponentActivity() {

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("expressive_ui", Context.MODE_PRIVATE) }
            var dynamicColor by remember { mutableStateOf(prefs.getBoolean("dynamic_color", false)) }
            var settings by remember {
                mutableStateOf(runCatching { AlarmStore.loadSettings(context) }.getOrDefault(AlarmSettings()))
            }
            val alarms = remember {
                mutableStateListOf<AlarmItem>().apply {
                    addAll(runCatching { AlarmStore.loadAlarms(context) }.getOrDefault(emptyList()))
                }
            }
            val tones = remember {
                runCatching { TonePreviewPlayer.loadAllTones(context) }.getOrDefault(emptyList())
            }
            val uiScope = rememberCoroutineScope()

            var feedbackMessage by remember { mutableStateOf<String?>(null) }
            var pendingUndo by remember { mutableStateOf<Pair<AlarmItem, Int>?>(null) }
            var canScheduleExact by remember { mutableStateOf(AlarmScheduler.canScheduleExact(context)) }
            var notificationsGranted by remember { mutableStateOf(areNotificationsGranted(context)) }
            var canUseFullScreen by remember { mutableStateOf(canUseFullScreenIntent(context)) }
            var playingUri by remember { mutableStateOf<String?>(null) }
            var selectedTab by remember { mutableStateOf(AlarmTab.ALARMS) }
            var showEditor by remember { mutableStateOf(false) }
            var editingAlarm by remember { mutableStateOf<AlarmItem?>(null) }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        canScheduleExact = AlarmScheduler.canScheduleExact(context)
                        notificationsGranted = areNotificationsGranted(context)
                        canUseFullScreen = canUseFullScreenIntent(context)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    TonePreviewPlayer.stop()
                }
            }

            LaunchedEffect(feedbackMessage, pendingUndo) {
                if (feedbackMessage != null) {
                    val waitMs = if (pendingUndo != null) 4_800L else 2_800L
                    delay(waitMs)
                    feedbackMessage = null
                    pendingUndo = null
                }
            }

            fun showFeedback(message: String) {
                pendingUndo = null
                feedbackMessage = message
            }

            fun deleteWithUndo(target: AlarmItem) {
                val index = alarms.indexOfFirst { it.id == target.id }.coerceAtLeast(0)
                AlarmScheduler.cancelAlarm(context, target.id)
                alarms.removeAll { it.id == target.id }
                AlarmStore.saveAlarms(context, alarms)
                pendingUndo = target to index
                feedbackMessage = "অ্যালার্ম মুছে ফেলা হয়েছে"
            }

            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (settings.appearanceMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> if (settings.darkTheme) true else systemDark
            }

            DisposableEffect(darkTheme) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
                onDispose {}
            }

            ExpressiveAlarmTheme(darkTheme = darkTheme, dynamicColor = dynamicColor) {
                val cs = MaterialTheme.colorScheme
                val motion = MaterialTheme.motionScheme
                val haptics = rememberExpressiveHaptics(enabled = true)

                BackHandler(enabled = selectedTab != AlarmTab.ALARMS && !showEditor) {
                    TonePreviewPlayer.stop()
                    playingUri = null
                    selectedTab = AlarmTab.ALARMS
                }

                CompositionLocalProvider(LocalExpressiveHaptics provides haptics) {
                    Box(modifier = Modifier.fillMaxSize().background(cs.background)) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val dir = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                val enter = slideInHorizontally(motion.defaultSpatialSpec()) { (it * 0.22f * dir).toInt() } +
                                    fadeIn(motion.fastEffectsSpec()) +
                                    scaleIn(initialScale = 0.97f, animationSpec = motion.defaultSpatialSpec())
                                val exit = slideOutHorizontally(motion.defaultSpatialSpec()) { (-it * 0.16f * dir).toInt() } +
                                    fadeOut(motion.fastEffectsSpec()) +
                                    scaleOut(targetScale = 0.98f, animationSpec = motion.defaultSpatialSpec())
                                (enter togetherWith exit).using(SizeTransform(clip = false))
                            },
                            label = "tabTransition"
                        ) { tab ->
                            when (tab) {
                                AlarmTab.ALARMS -> AlarmsScreen(
                                    alarms = alarms,
                                    canScheduleExact = canScheduleExact,
                                    notificationsGranted = notificationsGranted,
                                    canUseFullScreenIntent = canUseFullScreen,
                                    onRequestExactPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            runCatching {
                                                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                    data = Uri.parse("package:$packageName")
                                                })
                                            }
                                        }
                                    },
                                    onOpenNotificationSettings = {
                                        runCatching {
                                            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                                            })
                                        }
                                    },
                                    onOpenFullScreenSettings = {
                                        if (Build.VERSION.SDK_INT >= 34) {
                                            runCatching {
                                                startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                                    data = Uri.parse("package:$packageName")
                                                })
                                            }
                                        }
                                    },
                                    onToggleAlarm = { item, enabled ->
                                        val idx = alarms.indexOfFirst { it.id == item.id }
                                        if (idx >= 0) {
                                            val updated = item.copy(enabled = enabled)
                                            alarms[idx] = updated
                                            AlarmStore.saveAlarms(context, alarms)
                                            if (enabled) {
                                                val ok = runCatching { AlarmScheduler.scheduleAlarm(context, updated) }.getOrDefault(false)
                                                if (!ok) showFeedback("নির্ভুল সময়ের অনুমতি নেই — উপরের বার্তা দেখুন")
                                            } else {
                                                AlarmScheduler.cancelAlarm(context, updated.id)
                                            }
                                        }
                                    },
                                    onEditAlarm = { item ->
                                        editingAlarm = item
                                        showEditor = true
                                    },
                                    onDeleteAlarm = { target -> deleteWithUndo(target) },
                                    onSkipNext = { item ->
                                        val idx = alarms.indexOfFirst { it.id == item.id }
                                        if (idx >= 0) {
                                            val skipped = effectiveNextTriggerMillis(item)
                                            val updated = item.copy(skipNextTriggerMillis = skipped)
                                            alarms[idx] = updated
                                            AlarmStore.saveAlarms(context, alarms)
                                            runCatching { AlarmScheduler.scheduleAlarm(context, updated) }
                                            showFeedback("পরেরবার বাদ যাবে · ${formatDayAndClockBn(skipped)}")
                                        }
                                    },
                                    onUndoSkip = { item ->
                                        val idx = alarms.indexOfFirst { it.id == item.id }
                                        if (idx >= 0) {
                                            val updated = item.copy(skipNextTriggerMillis = null)
                                            alarms[idx] = updated
                                            AlarmStore.saveAlarms(context, alarms)
                                            runCatching { AlarmScheduler.scheduleAlarm(context, updated) }
                                            showFeedback("বাদ দেওয়া ফিরিয়ে আনা হয়েছে")
                                        }
                                    },
                                    onAddAlarm = {
                                        editingAlarm = null
                                        showEditor = true
                                    },
                                    onTestRingNow = { item ->
                                        val (t, p) = AlarmFormatters.formatTime12h(item.hour24, item.minute)
                                        val defaults = AlarmSettings()
                                        showFeedback("টেস্ট অ্যালার্ম চালু হচ্ছে: ${item.label}")
                                        runCatching {
                                            sendBroadcast(Intent(context, AlarmReceiver::class.java).apply {
                                                action = AlarmScheduler.ACTION_TRIGGER_ALARM
                                                putExtra(AlarmScheduler.EXTRA_ALARM_ID, item.id)
                                                putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, item.label)
                                                putExtra(AlarmScheduler.EXTRA_ALARM_TIME, "$t $p")
                                                putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, defaults.primarySnoozeMinutes)
                                                putExtra(AlarmScheduler.EXTRA_RING_DURATION, defaults.ringDurationMinutes)
                                                putExtra(AlarmScheduler.EXTRA_VIBRATE, true)
                                            })
                                        }.onFailure {
                                            showFeedback("টেস্ট অ্যালার্ম চালু করা যায়নি")
                                        }
                                    },
                                    onRepeatDaysChange = { item, newDays ->
                                        val idx = alarms.indexOfFirst { it.id == item.id }
                                        if (idx >= 0) {
                                            val updated = item.copy(repeatDays = newDays, skipNextTriggerMillis = null)
                                            alarms[idx] = updated
                                            AlarmStore.saveAlarms(context, alarms)
                                            if (updated.enabled) {
                                                runCatching { AlarmScheduler.scheduleAlarm(context, updated) }
                                            }
                                        }
                                    },
                                    onQuickAddPreset = { h24, m, label ->
                                        val newId = (alarms.maxOfOrNull { it.id } ?: 100) + 1
                                        val created = AlarmItem(
                                            id = newId,
                                            hour24 = h24,
                                            minute = m,
                                            label = label,
                                            enabled = true,
                                            repeatDays = setOf(
                                                Calendar.SATURDAY, Calendar.SUNDAY, Calendar.MONDAY,
                                                Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY
                                            )
                                        )
                                        alarms.add(0, created)
                                        AlarmStore.saveAlarms(context, alarms)
                                        runCatching { AlarmScheduler.scheduleAlarm(context, created) }
                                        showFeedback("যোগ হয়েছে · ${formatDayAndClockBn(effectiveNextTriggerMillis(created))}")
                                    }
                                )

                                AlarmTab.SOUNDS -> SoundsScreen(
                                    tones = tones,
                                    selectedUri = settings.selectedRingtoneUri,
                                    playingUri = playingUri,
                                    onSelectAndTogglePlay = { tone ->
                                        val updated = settings.copy(
                                            selectedRingtoneUri = tone.uriString,
                                            selectedRingtoneTitle = tone.title
                                        )
                                        settings = updated
                                        AlarmStore.saveSettings(context, updated)
                                        if (playingUri == tone.uriString) {
                                            TonePreviewPlayer.stop()
                                            playingUri = null
                                        } else {
                                            if (AlarmVolume.isAlarmVolumeZero(context)) {
                                                showFeedback("অ্যালার্মের ভলিউম শূন্য আছে")
                                            }
                                            playingUri = tone.uriString
                                            TonePreviewPlayer.playPreview(context, tone.uriString, uiScope) { playingUri = null }
                                        }
                                    }
                                )

                                AlarmTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    dynamicColor = dynamicColor,
                                    onDynamicColorChange = {
                                        dynamicColor = it
                                        prefs.edit().putBoolean("dynamic_color", it).apply()
                                    },
                                    onSettingsChange = { updated ->
                                        val bedtimeChanged =
                                            updated.bedtimeReminderEnabled != settings.bedtimeReminderEnabled ||
                                                updated.bedtimeHour != settings.bedtimeHour ||
                                                updated.bedtimeMinute != settings.bedtimeMinute
                                        settings = updated
                                        AlarmStore.saveSettings(context, updated)
                                        if (bedtimeChanged) {
                                            if (updated.bedtimeReminderEnabled) BedtimeReminder.schedule(context, updated)
                                            else BedtimeReminder.cancel(context)
                                        }
                                    }
                                )
                            }
                        }

                        // Floating feedback toast + Undo button
                        AnimatedVisibility(
                            visible = feedbackMessage != null,
                            enter = fadeIn(motion.fastEffectsSpec()) + scaleIn(initialScale = 0.92f, animationSpec = motion.fastSpatialSpec()),
                            exit = fadeOut(motion.fastEffectsSpec()) + scaleOut(targetScale = 0.92f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 96.dp, start = 20.dp, end = 20.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cs.inverseSurface,
                                contentColor = cs.inverseOnSurface,
                                shadowElevation = 6.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        feedbackMessage ?: "",
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    val undo = pendingUndo
                                    if (undo != null) {
                                        Box(
                                            modifier = Modifier
                                                .height(40.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    val (alarm, index) = undo
                                                    alarms.add(index.coerceIn(0, alarms.size), alarm)
                                                    AlarmStore.saveAlarms(context, alarms)
                                                    if (alarm.enabled) runCatching { AlarmScheduler.scheduleAlarm(context, alarm) }
                                                    showFeedback("অ্যালার্ম ফিরিয়ে আনা হয়েছে")
                                                }
                                                .padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("ফিরিয়ে আনুন", color = cs.inversePrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // Expressive Floating Navigation Bar + paired FAB
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExpressiveFloatingNavBar(
                                selectedTab = selectedTab,
                                onSelectTab = { tab ->
                                    if (tab != AlarmTab.SOUNDS) {
                                        TonePreviewPlayer.stop()
                                        playingUri = null
                                    }
                                    selectedTab = tab
                                },
                                modifier = Modifier.weight(1f)
                            )
                            FloatingActionButton(
                                onClick = {
                                    haptics.impactMedium()
                                    editingAlarm = null
                                    showEditor = true
                                },
                                shape = RoundedCornerShape(20.dp),
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary,
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                                modifier = Modifier
                                    .size(64.dp)
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = "নতুন অ্যালার্ম যোগ করুন"
                                    }
                            ) {
                                Icon(ExpressiveIcons.Add, contentDescription = null, modifier = Modifier.size(26.dp))
                            }
                        }

                        if (showEditor) {
                            key(editingAlarm?.id ?: -1) {
                                AddEditAlarmSheet(
                                    editingAlarm = editingAlarm,
                                    existingAlarms = alarms.toList(),
                                    onDismiss = { showEditor = false },
                                    onSave = { saved ->
                                        val idx = alarms.indexOfFirst { it.id == saved.id }
                                        if (idx >= 0) alarms[idx] = saved else alarms.add(0, saved)
                                        AlarmStore.saveAlarms(context, alarms)
                                        val ok = runCatching { AlarmScheduler.scheduleAlarm(context, saved) }.getOrDefault(false)
                                        val msg = if (!saved.enabled) {
                                            "সেভ হয়েছে (অ্যালার্ম বন্ধ আছে)"
                                        } else if (!ok) {
                                            "সেভ হয়েছে, তবে নির্ভুল সময়ের অনুমতি নেই"
                                        } else {
                                            val trigger = effectiveNextTriggerMillis(saved)
                                            "সেভ হয়েছে · ${formatDurationUntilBn(trigger)} পর বাজবে"
                                        }
                                        showFeedback(msg)
                                        showEditor = false
                                    },
                                    onDelete = { target ->
                                        deleteWithUndo(target)
                                        showEditor = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun areNotificationsGranted(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
}

private fun canUseFullScreenIntent(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 34) return true
    val manager = context.getSystemService(NotificationManager::class.java) ?: return true
    return runCatching { manager.canUseFullScreenIntent() }.getOrDefault(true)
}
