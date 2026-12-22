package com.rahat.expressivealarm.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.expressivealarm.data.AlarmItem
import com.rahat.expressivealarm.engine.AlarmVolume
import java.util.Calendar

private val DAY_CHIPS = listOf(
    Calendar.SATURDAY to "শনি",
    Calendar.SUNDAY to "রবি",
    Calendar.MONDAY to "সোম",
    Calendar.TUESDAY to "মঙ্গল",
    Calendar.WEDNESDAY to "বুধ",
    Calendar.THURSDAY to "বৃহঃ",
    Calendar.FRIDAY to "শুক্র"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAlarmSheet(
    editingAlarm: AlarmItem?,
    existingAlarms: List<AlarmItem>,
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit,
    onDelete: ((AlarmItem) -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalExpressiveHaptics.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val stateKey = editingAlarm?.id
    val initHour24 = (editingAlarm?.hour24 ?: 6).coerceIn(0, 23)
    val initMinute = (editingAlarm?.minute ?: 0).coerceIn(0, 59)
    val timePickerState = rememberTimePickerState(
        initialHour = initHour24,
        initialMinute = initMinute,
        is24Hour = false
    )
    var useKeyboardInput by remember(stateKey) { mutableStateOf(false) }
    var label by remember(stateKey) { mutableStateOf(editingAlarm?.label ?: "সকালের অ্যালার্ম") }
    var repeatDays by remember(stateKey) { mutableStateOf(editingAlarm?.repeatDays ?: emptySet()) }
    var enabled by remember(stateKey) { mutableStateOf(editingAlarm?.enabled ?: true) }

    val currentHour24 = timePickerState.hour.coerceIn(0, 23)
    val safeMinute = timePickerState.minute.coerceIn(0, 59)
    val duplicateAlarm = existingAlarms.firstOrNull { other ->
        other.enabled && other.id != editingAlarm?.id &&
            other.hour24 == currentHour24 && other.minute == safeMinute
    }
    val volumeIsZero = remember { runCatching { AlarmVolume.isAlarmVolumeZero(context) }.getOrDefault(false) }

    fun saveAndClose() {
        haptics?.confirm()
        val keepSkip = editingAlarm?.skipNextTriggerMillis?.takeIf { skip ->
            skip > System.currentTimeMillis() &&
                editingAlarm.hour24 == currentHour24 &&
                editingAlarm.minute == safeMinute &&
                editingAlarm.repeatDays == repeatDays
        }
        val newId = editingAlarm?.id ?: run {
            val taken = existingAlarms.mapTo(HashSet()) { it.id }
            var candidate = ((System.currentTimeMillis() % 40_000L).toInt() + 200).coerceAtLeast(200)
            while (candidate in taken) candidate++
            candidate
        }
        onSave(
            AlarmItem(
                id = newId,
                hour24 = currentHour24,
                minute = safeMinute,
                label = label.trim().ifEmpty { "অ্যালার্ম" },
                enabled = enabled,
                repeatDays = repeatDays,
                customSnoozeMinutes = null,
                customRingDurationMinutes = null,
                vibrate = true,
                skipNextTriggerMillis = keepSkip
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = cs.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("বাতিল", color = cs.onSurfaceVariant, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
                Text(
                    text = if (editingAlarm == null) "নতুন অ্যালার্ম" else "অ্যালার্ম এডিট",
                    color = cs.onSurface,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { saveAndClose() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary
                    )
                ) {
                    Text("সেভ", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Pixel-native mode switch: Clock Dial vs Keyboard TimeInput
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = cs.surfaceContainerHigh,
                    modifier = Modifier
                        .clip(CircleShape)
                        .expressivePressScale(onClick = {
                            haptics?.tick()
                            useKeyboardInput = !useKeyboardInput
                        })
                ) {
                    Text(
                        text = if (useKeyboardInput) "ঘড়ির ডায়াল ব্যবহার করুন" else "কিবোর্ডে সময় লিখুন",
                        color = cs.primary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            val pickerColors = TimePickerDefaults.colors(
                clockDialColor = cs.surfaceContainerHigh,
                selectorColor = cs.primary,
                containerColor = cs.surfaceContainer,
                periodSelectorBorderColor = cs.outlineVariant,
                periodSelectorSelectedContainerColor = cs.primaryContainer,
                periodSelectorSelectedContentColor = cs.onPrimaryContainer,
                periodSelectorUnselectedContainerColor = cs.surfaceContainerLow,
                periodSelectorUnselectedContentColor = cs.onSurfaceVariant,
                timeSelectorSelectedContainerColor = cs.primaryContainer,
                timeSelectorSelectedContentColor = cs.onPrimaryContainer,
                timeSelectorUnselectedContainerColor = cs.surfaceContainerLow,
                timeSelectorUnselectedContentColor = cs.onSurface
            )

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = useKeyboardInput,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "timePickerMode"
                ) { keyboard ->
                    if (keyboard) {
                        TimeInput(state = timePickerState, colors = pickerColors)
                    } else {
                        TimePicker(state = timePickerState, colors = pickerColors)
                    }
                }
            }

            if (duplicateAlarm != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "একই সময়ে আরেকটি অ্যালার্ম চালু আছে (${duplicateAlarm.label})।",
                    color = cs.error,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cs.surfaceContainerLow)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("অ্যালার্ম চালু থাকবে", color = cs.onSurface, fontSize = 15.5.sp, fontWeight = FontWeight.Medium)
                    ExpressiveSwitch(checked = enabled, onCheckedChange = { enabled = it })
                }
                HorizontalDivider(
                    color = cs.outlineVariant.copy(alpha = 0.55f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("নাম", color = cs.onSurfaceVariant, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (label.isEmpty()) {
                            Text(
                                "অ্যালার্মের নাম",
                                color = cs.onSurfaceVariant.copy(alpha = 0.5f),
                                fontSize = 15.5.sp,
                                modifier = Modifier.align(Alignment.CenterEnd)
                            )
                        }
                        BasicTextField(
                            value = label,
                            onValueChange = { label = it },
                            textStyle = TextStyle(
                                color = cs.onSurface,
                                fontSize = 15.5.sp,
                                lineHeight = 22.sp,
                                textAlign = TextAlign.End
                            ),
                            cursorBrush = SolidColor(cs.primary),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "কোন কোন দিন বাজবে",
                color = cs.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cs.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DAY_CHIPS.forEach { (dayConst, shortBn) ->
                    val selected = dayConst in repeatDays
                    val bg by animateColorAsState(
                        targetValue = if (selected) cs.primary else cs.surfaceContainerHigh,
                        animationSpec = spring(dampingRatio = 1f, stiffness = 500f),
                        label = "dayBg"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) cs.onPrimary else cs.onSurfaceVariant,
                        animationSpec = spring(dampingRatio = 1f, stiffness = 500f),
                        label = "dayFg"
                    )
                    val corner by animateDpAsState(
                        targetValue = if (selected) 21.dp else 11.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f),
                        label = "dayCorner"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(corner))
                            .background(bg)
                            .expressivePressScale(
                                pressedScale = 0.91f,
                                onClick = {
                                    haptics?.tick()
                                    repeatDays = if (selected) repeatDays - dayConst else repeatDays + dayConst
                                }
                            )
                            .semantics(mergeDescendants = true) {
                                role = Role.Checkbox
                                contentDescription = shortBn
                                stateDescription = if (selected) "বাছা আছে" else "বাছা নেই"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shortBn,
                            color = fg,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            if (volumeIsZero && enabled) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "সতর্কতা: ফোনের অ্যালার্ম ভলিউম এখন শূন্য আছে। শব্দ শুনতে ভলিউম বাড়িয়ে নিন।",
                    color = cs.error,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }

            if (editingAlarm != null && onDelete != null) {
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(cs.errorContainer.copy(alpha = 0.6f))
                        .expressivePressScale(onClick = {
                            haptics?.impactMedium()
                            onDelete(editingAlarm)
                        })
                        .semantics(mergeDescendants = true) {
                            role = Role.Button
                            contentDescription = "অ্যালার্ম মুছুন"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(ExpressiveIcons.Delete, contentDescription = null, tint = cs.error, modifier = Modifier.size(18.dp))
                        Text("অ্যালার্ম মুছুন", color = cs.error, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
