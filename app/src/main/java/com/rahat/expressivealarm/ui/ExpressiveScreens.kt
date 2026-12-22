package com.rahat.expressivealarm.ui

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.expressivealarm.data.AlarmItem
import com.rahat.expressivealarm.data.AlarmSettings
import com.rahat.expressivealarm.data.ToneOption
import com.rahat.expressivealarm.engine.ToneCategory
import com.rahat.expressivealarm.theme.ScallopBadgeShape
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AlarmsScreen(
    alarms: List<AlarmItem>,
    canScheduleExact: Boolean,
    notificationsGranted: Boolean,
    canUseFullScreenIntent: Boolean,
    onRequestExactPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenFullScreenSettings: () -> Unit,
    onToggleAlarm: (AlarmItem, Boolean) -> Unit,
    onEditAlarm: (AlarmItem) -> Unit,
    onDeleteAlarm: (AlarmItem) -> Unit,
    onSkipNext: (AlarmItem) -> Unit,
    onUndoSkip: (AlarmItem) -> Unit,
    onAddAlarm: () -> Unit,
    onTestRingNow: (AlarmItem) -> Unit,
    onQuickAddPreset: (hour24: Int, minute: Int, label: String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val badgeShape = remember { ScallopBadgeShape(lobes = 9, depth = 0.085f) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val nextTrigger = alarms.filter { it.enabled }.minOfOrNull { effectiveNextTriggerMillis(it, nowMillis) }
    val countdownHeadline = nextTrigger?.let { formatDurationUntilBn(it, nowMillis) + " পর" } ?: "কোনো অ্যালার্ম চালু নেই"
    val countdownSub = nextTrigger?.let { "পরবর্তী: ${formatDayAndClockBn(it, nowMillis)}" } ?: "নতুন অ্যালার্ম যোগ করতে + বাটনে ট্যাপ করুন"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "title") {
            Text(
                text = "অ্যালার্ম",
                style = MaterialTheme.typography.headlineLarge,
                color = cs.onBackground,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }

        // Expressive Hero Next-Alarm Card with ScallopBadgeShape icon
        item(key = "hero_next_alarm") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(if (nextTrigger != null) cs.primaryContainer else cs.surfaceContainerHigh)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(badgeShape)
                        .background(if (nextTrigger != null) cs.primary else cs.outline.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (nextTrigger != null) ExpressiveIcons.AlarmFilled else ExpressiveIcons.Alarm,
                        contentDescription = null,
                        tint = if (nextTrigger != null) cs.onPrimary else cs.onSurfaceVariant,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = countdownHeadline,
                        transitionSpec = {
                            (slideInVertically(motion.fastSpatialSpec()) { 16 } + fadeIn(motion.fastEffectsSpec())) togetherWith
                                (slideOutVertically(motion.fastSpatialSpec()) { -16 } + fadeOut(motion.fastEffectsSpec()))
                        },
                        label = "heroCountdown"
                    ) { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (nextTrigger != null) cs.onPrimaryContainer else cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = countdownSub,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (nextTrigger != null) cs.onPrimaryContainer.copy(alpha = 0.78f) else cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Permission banner (only shown when needed)
        if (!canScheduleExact || !notificationsGranted || !canUseFullScreenIntent) {
            item(key = "permission_banner") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(cs.errorContainer.copy(alpha = 0.7f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "সঠিক সময়ে বাজাতে অনুমতি চালু করুন",
                        color = cs.onErrorContainer,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!canScheduleExact) {
                        PermissionRow("নির্ভুল সময়ের অনুমতি বন্ধ আছে", "চালু করুন", onRequestExactPermission)
                    }
                    if (!notificationsGranted) {
                        PermissionRow("নোটিফিকেশন অনুমতি বন্ধ আছে", "চালু করুন", onOpenNotificationSettings)
                    }
                    if (!canUseFullScreenIntent) {
                        PermissionRow("ফুল-স্ক্রিন অ্যালার্ম অনুমতি বন্ধ আছে", "চালু করুন", onOpenFullScreenSettings)
                    }
                }
            }
        }

        if (alarms.isEmpty()) {
            item(key = "empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(badgeShape)
                            .background(cs.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(ExpressiveIcons.Alarm, contentDescription = null, tint = cs.primary, modifier = Modifier.size(32.dp))
                    }
                    Text("এখনো কোনো অ্যালার্ম নেই", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                    Text(
                        "সকালে ঠিক সময়ে উঠতে প্রথম অ্যালার্মটি যোগ করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onAddAlarm,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary)
                    ) {
                        Icon(ExpressiveIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("অ্যালার্ম যোগ করুন", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        items(alarms, key = { it.id }) { alarm ->
            ExpressiveAlarmCard(
                alarm = alarm,
                nowMillis = nowMillis,
                onToggle = { onToggleAlarm(alarm, it) },
                onClick = { onEditAlarm(alarm) },
                onDelete = { onDeleteAlarm(alarm) },
                onSkipNext = { onSkipNext(alarm) },
                onUndoSkip = { onUndoSkip(alarm) },
                onTest = { onTestRingNow(alarm) },
                modifier = Modifier.animateItem(
                    fadeInSpec = tween(220),
                    placementSpec = motion.defaultSpatialSpec(),
                    fadeOutSpec = tween(140)
                )
            )
        }

        if (alarms.size <= 1) {
            item(key = "quick_presets") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(cs.surfaceContainerLow)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("দ্রুত যোগ করুন", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PresetChip("ফজর · ০৫:১৫") { onQuickAddPreset(5, 15, "ফজরের নামাজ") }
                        PresetChip("ব্যায়াম · ০৬:৩০") { onQuickAddPreset(6, 30, "সকালের ব্যায়াম") }
                        PresetChip("ন্যাপ · ১৫:০০") { onQuickAddPreset(15, 0, "পাওয়ার ন্যাপ") }
                    }
                    Text(
                        "টিপস: কার্ডে লং-প্রেস করলে টেস্ট, বাদ দিন ও মোছার অপশন আসবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(text: String, action: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, color = cs.onErrorContainer, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = CircleShape,
            color = cs.surfaceContainerLowest,
            modifier = Modifier.expressivePressScale(onClick = onClick)
        ) {
            Text(
                text = action,
                color = cs.error,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun PresetChip(label: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = cs.secondaryContainer,
        modifier = Modifier.expressivePressScale(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(ExpressiveIcons.Add, contentDescription = null, tint = cs.onSecondaryContainer, modifier = Modifier.size(14.dp))
            Text(label, color = cs.onSecondaryContainer, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SoundsScreen(
    tones: List<ToneOption>,
    selectedUri: String,
    playingUri: String?,
    onSelectAndTogglePlay: (ToneOption) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val badgeShape = remember { ScallopBadgeShape(lobes = 9, depth = 0.085f) }
    var selectedCategory by remember { mutableStateOf(ToneCategory.ALL) }

    val activeTone = remember(tones, selectedUri) {
        tones.firstOrNull { it.uriString == selectedUri } ?: tones.firstOrNull()
    }
    val availableCategories = remember(tones) {
        val present = tones.mapTo(HashSet()) { it.category }
        ToneCategory.entries.filter { it == ToneCategory.ALL || it in present }
    }
    val filteredTones = remember(tones, selectedCategory) {
        if (selectedCategory == ToneCategory.ALL) tones else tones.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "sounds_title") {
            Text(
                text = "সাউন্ড",
                style = MaterialTheme.typography.headlineLarge,
                color = cs.onBackground,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }

        if (activeTone != null) {
            item(key = "hero_tone") {
                val isPlaying = playingUri == activeTone.uriString
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(cs.primaryContainer)
                        .expressivePressScale(onClick = { onSelectAndTogglePlay(activeTone) })
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(badgeShape)
                            .background(cs.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPlaying) {
                            EqualizerBars(color = cs.onPrimary, barCount = 4, heightDp = 20)
                        } else {
                            Icon(ExpressiveIcons.MusicNoteFilled, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(24.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("বর্তমান টোন", fontSize = 12.sp, color = cs.onPrimaryContainer.copy(alpha = 0.72f), fontWeight = FontWeight.SemiBold)
                        Text(activeTone.title, style = MaterialTheme.typography.titleMedium, color = cs.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${activeTone.category.labelBn} · ${activeTone.durationLabel}", fontSize = 12.5.sp, color = cs.onPrimaryContainer.copy(alpha = 0.7f))
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (isPlaying) cs.primary else cs.surfaceContainerLowest
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                if (isPlaying) ExpressiveIcons.Stop else ExpressiveIcons.Play,
                                contentDescription = null,
                                tint = if (isPlaying) cs.onPrimary else cs.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                if (isPlaying) "থামান" else "শুনুন",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPlaying) cs.onPrimary else cs.primary
                            )
                        }
                    }
                }
            }
        }

        item(key = "categories") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                availableCategories.forEach { cat ->
                    val selected = cat == selectedCategory
                    val bg by animateColorAsState(
                        if (selected) cs.primary else cs.surfaceContainerHigh,
                        motion.fastEffectsSpec(),
                        label = "catBg"
                    )
                    val fg by animateColorAsState(
                        if (selected) cs.onPrimary else cs.onSurfaceVariant,
                        motion.fastEffectsSpec(),
                        label = "catFg"
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(bg)
                            .expressivePressScale(onClick = { selectedCategory = cat })
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(cat.labelBn, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        items(filteredTones, key = { it.uriString.ifBlank { it.title } }) { tone ->
            val isSelected = tone.uriString == selectedUri
            val isPlaying = playingUri == tone.uriString

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(placementSpec = motion.defaultSpatialSpec())
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (isSelected) cs.secondaryContainer.copy(alpha = 0.7f) else cs.surfaceContainerLow)
                    .expressivePressScale(onClick = { onSelectAndTogglePlay(tone) })
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isPlaying) cs.primary else cs.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPlaying) {
                        EqualizerBars(color = cs.onPrimary, barCount = 3, heightDp = 16)
                    } else {
                        Icon(
                            if (tone.isBuiltIn) ExpressiveIcons.Bell else ExpressiveIcons.MusicNote,
                            contentDescription = null,
                            tint = if (isSelected) cs.primary else cs.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tone.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${tone.subtitle} · ${tone.durationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isSelected) {
                    Icon(ExpressiveIcons.Check, contentDescription = null, tint = cs.primary, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) cs.primary else cs.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPlaying) ExpressiveIcons.Stop else ExpressiveIcons.Play,
                        contentDescription = null,
                        tint = if (isPlaying) cs.onPrimary else cs.onSurface,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EqualizerBars(color: Color, barCount: Int = 3, heightDp: Int = 18) {
    val inf = rememberInfiniteTransition(label = "eq")
    val bars = (0 until barCount).map { idx ->
        inf.animateFloat(
            initialValue = 0.28f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(340 + idx * 105), RepeatMode.Reverse),
            label = "b$idx"
        )
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(heightDp.dp)
    ) {
        bars.forEach { b ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(heightDp.dp)
                    .graphicsLayer { scaleY = b.value }
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    settings: AlarmSettings,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    onSettingsChange: (AlarmSettings) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(key = "settings_title") {
            Text(
                text = "সেটিংস",
                style = MaterialTheme.typography.headlineLarge,
                color = cs.onBackground,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // Appearance connected segmented selector
        item(key = "appearance") {
            SettingsSection("চেহারা ও রঙ") {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(cs.surfaceContainerHigh)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("SYSTEM" to "সিস্টেম", "LIGHT" to "হালকা", "DARK" to "গাঢ়").forEach { (mode, label) ->
                            val selected = settings.appearanceMode == mode
                            val bg by animateColorAsState(
                                if (selected) cs.primary else Color.Transparent,
                                motion.fastEffectsSpec(),
                                label = "modeBg"
                            )
                            val fg by animateColorAsState(
                                if (selected) cs.onPrimary else cs.onSurfaceVariant,
                                motion.fastEffectsSpec(),
                                label = "modeFg"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .expressivePressScale(onClick = {
                                        onSettingsChange(settings.copy(appearanceMode = mode, darkTheme = mode == "DARK"))
                                    })
                                    .semantics(mergeDescendants = true) {
                                        role = Role.RadioButton
                                        contentDescription = label
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = fg, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ডাইনামিক কালার", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                Text("ওয়ালপেপারের রঙ অনুযায়ী থিম পরিবর্তন", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(12.dp))
                            ExpressiveSwitch(checked = dynamicColor, onCheckedChange = onDynamicColorChange)
                        }
                    }
                }
            }
        }

        // Bedtime reminder
        item(key = "bedtime") {
            SettingsSection("ঘুমের রিমাইন্ডার") {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(ExpressiveIcons.Bedtime, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
                            Column {
                                Text("ঘুমানোর কথা মনে করিয়ে দিন", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                if (settings.bedtimeReminderEnabled) {
                                    Text(formatBengaliClockBn(settings.bedtimeHour, settings.bedtimeMinute), style = MaterialTheme.typography.bodySmall, color = cs.primary)
                                }
                            }
                        }
                        ExpressiveSwitch(
                            checked = settings.bedtimeReminderEnabled,
                            onCheckedChange = { onSettingsChange(settings.copy(bedtimeReminderEnabled = it)) }
                        )
                    }
                    if (settings.bedtimeReminderEnabled) {
                        ExpressiveWheelTimePicker(
                            initialHour12 = (settings.bedtimeHour % 12).let { if (it == 0) 12 else it },
                            initialMinute = settings.bedtimeMinute,
                            initialIsPm = settings.bedtimeHour >= 12,
                            onTimeChange = { h12, minute, isPm ->
                                val h24 = when {
                                    !isPm && h12 == 12 -> 0
                                    isPm && h12 != 12 -> h12 + 12
                                    else -> h12
                                }
                                if (h24 != settings.bedtimeHour || minute != settings.bedtimeMinute) {
                                    onSettingsChange(settings.copy(bedtimeHour = h24, bedtimeMinute = minute))
                                }
                            }
                        )
                    }
                }
            }
        }

        // About
        item(key = "about") {
            SettingsSection("সম্পর্কে") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ExpressiveAlarm", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text("Material 3 Expressive · 1.5.0", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Surface(shape = CircleShape, color = cs.secondaryContainer) {
                        Text(
                            "v1.0.0",
                            color = cs.onSecondaryContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = cs.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(cs.surfaceContainerLow)
        ) {
            content()
        }
    }
}
