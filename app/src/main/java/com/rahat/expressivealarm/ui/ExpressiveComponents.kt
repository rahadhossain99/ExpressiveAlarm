package com.rahat.expressivealarm.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.rahat.expressivealarm.data.AlarmFormatters
import com.rahat.expressivealarm.data.AlarmItem
import com.rahat.expressivealarm.data.AlarmTab
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

/**
 * Metrolist-style connected card shape (24dp outer corners, 6dp inner corners).
 * Pairs with Arrangement.spacedBy(4.dp) for a crisp, borderless Pixel/M3E stack.
 */
fun connectedItemShape(index: Int, count: Int): RoundedCornerShape = when {
    count <= 1 -> RoundedCornerShape(24.dp)
    index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    index == count - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    else -> RoundedCornerShape(6.dp)
}

@Composable
fun MetrolistSectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 16.dp, top = 8.dp, bottom = 6.dp)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FloatingCircleActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    FilledTonalIconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(),
        modifier = modifier
            .size(48.dp)
            .shadow(4.dp, CircleShape),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(22.dp))
    }
}

/**
 * Fixed-width Material 3 Expressive Floating Navigation Bar with a smooth
 * spring-animated sliding active pill (never jumps width on tab switch!).
 */
@Composable
fun ExpressiveFloatingNavBar(
    selectedTab: AlarmTab,
    onSelectTab: (AlarmTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalExpressiveHaptics.current
    val tabs = AlarmTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Surface(
        modifier = modifier.height(64.dp),
        shape = CircleShape,
        color = cs.surfaceContainerHighest,
        shadowElevation = 10.dp,
        tonalElevation = 2.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                label = "navIndicatorX"
            )

            // Smooth sliding active capsule
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(cs.primaryContainer)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val fgColor by animateColorAsState(
                        targetValue = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                        animationSpec = spring(dampingRatio = 1f, stiffness = 600f),
                        label = "navFg"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.06f else 1f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
                        label = "navIconScale"
                    )
                    val icon = when (tab) {
                        AlarmTab.ALARMS -> if (isSelected) ExpressiveIcons.AlarmFilled else ExpressiveIcons.Alarm
                        AlarmTab.SOUNDS -> if (isSelected) ExpressiveIcons.MusicNoteFilled else ExpressiveIcons.MusicNote
                        AlarmTab.SETTINGS -> ExpressiveIcons.Settings
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .expressivePressScale(
                                pressedScale = 0.93f,
                                showRipple = false,
                                onClick = {
                                    if (!isSelected) {
                                        haptics?.tick()
                                        onSelectTab(tab)
                                    }
                                }
                            )
                            .semantics(mergeDescendants = true) {
                                role = Role.Tab
                                selected = isSelected
                                contentDescription = tab.labelBn
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = fgColor,
                            modifier = Modifier
                                .size(21.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Text(
                            text = tab.labelBn,
                            color = fgColor,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

/** Smooth Material 3 Switch with check/close thumb icon and crisp haptics. */
@Composable
fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalExpressiveHaptics.current

    Switch(
        checked = checked,
        onCheckedChange = {
            haptics?.tick()
            onCheckedChange(it)
        },
        modifier = modifier.semantics {
            if (contentDescription != null) this.contentDescription = contentDescription
        },
        thumbContent = {
            Icon(
                imageVector = if (checked) ExpressiveIcons.Check else ExpressiveIcons.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize)
            )
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = cs.onPrimary,
            checkedTrackColor = cs.primary,
            checkedIconColor = cs.primary,
            uncheckedThumbColor = cs.outline,
            uncheckedTrackColor = cs.surfaceContainerHigh,
            uncheckedBorderColor = cs.outline.copy(alpha = 0.45f),
            uncheckedIconColor = cs.surfaceContainerHigh
        )
    )
}

/**
 * Editorial Material 3 Expressive alarm card with active left accent bar,
 * crisp tabular time, tactile ripple, and smooth expandable action strip.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveAlarmCard(
    alarm: AlarmItem,
    nowMillis: Long,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onSkipNext: () -> Unit,
    onUndoSkip: () -> Unit,
    onTest: () -> Unit,
    onRepeatDaysChange: (Set<Int>) -> Unit = {},
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp)
) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalExpressiveHaptics.current
    var showActions by remember(alarm.id) { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    val (timeText, period) = AlarmFormatters.formatTime12h(alarm.hour24, alarm.minute)
    val repeatSummary = AlarmFormatters.formatRepeatDaysBn(alarm.repeatDays)
    val skipActive = isSkipActive(alarm, nowMillis)

    val containerColor by animateColorAsState(
        targetValue = when {
            skipActive -> cs.tertiaryContainer.copy(alpha = 0.78f)
            showActions -> cs.surfaceContainerLowest
            alarm.enabled -> cs.surfaceContainerLow
            else -> cs.surfaceContainer.copy(alpha = 0.62f)
        },
        animationSpec = spring(dampingRatio = 1f, stiffness = 450f),
        label = "cardBg"
    )
    val timeColor by animateColorAsState(
        targetValue = if (alarm.enabled) cs.onSurface else cs.onSurfaceVariant.copy(alpha = 0.56f),
        animationSpec = spring(dampingRatio = 1f, stiffness = 450f),
        label = "timeCol"
    )
    val accentBarHeight by animateDpAsState(
        targetValue = if (alarm.enabled) 42.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 480f),
        label = "accentBarH"
    )
    val quickDayChips = remember {
        listOf(
            java.util.Calendar.SATURDAY to "শ",
            java.util.Calendar.SUNDAY to "র",
            java.util.Calendar.MONDAY to "সো",
            java.util.Calendar.TUESDAY to "ম",
            java.util.Calendar.WEDNESDAY to "বু",
            java.util.Calendar.THURSDAY to "বৃ",
            java.util.Calendar.FRIDAY to "শু"
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClickLabel = "অ্যালার্ম অপশন দেখান বা লুকান",
                onLongClickLabel = "অ্যালার্ম সময় সম্পাদনা করুন",
                onLongClick = {
                    haptics?.impactMedium()
                    onClick()
                },
                onClick = {
                    haptics?.tick()
                    showActions = !showActions
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 18.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Subtle active vertical accent indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(accentBarHeight)
                    .clip(CircleShape)
                    .background(if (skipActive) cs.tertiary else cs.primary)
            )
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildAnnotatedString {
                        append(timeText)
                        append(" ")
                        withStyle(
                            SpanStyle(
                                color = timeColor.copy(alpha = 0.68f),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.sp
                            )
                        ) { append(period) }
                    },
                    style = TextStyle(
                        color = timeColor,
                        fontSize = 46.sp,
                        lineHeight = 56.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = (-1.2).sp,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${alarm.label} · $repeatSummary",
                    color = if (alarm.enabled) cs.onSurfaceVariant else cs.onSurfaceVariant.copy(alpha = 0.55f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )

                if (alarm.enabled && alarm.repeatDays.isNotEmpty() && skipActive) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = cs.tertiary,
                            contentColor = cs.onTertiary
                        ) {
                            Text(
                                text = "পরেরবার বাদ যাবে",
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "ফিরিয়ে আনুন",
                            color = cs.onTertiaryContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .expressivePressScale(onClick = onUndoSkip)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))
            ExpressiveSwitch(
                checked = alarm.enabled,
                onCheckedChange = onToggle,
                contentDescription = "${alarm.label} অ্যালার্ম"
            )
        }

        AnimatedVisibility(
            visible = showActions,
            enter = expandVertically(spring(dampingRatio = 0.80f, stiffness = 460f)) + fadeIn(),
            exit = shrinkVertically(spring(dampingRatio = 0.86f, stiffness = 500f)) + fadeOut()
        ) {
            Column {
                // Pixel Clock-style inline quick repeat-day selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickDayChips.forEach { (dayConst, shortLabel) ->
                        val selected = dayConst in alarm.repeatDays
                        val bg by animateColorAsState(
                            if (selected) cs.primary else cs.surfaceContainerHigh,
                            spring(dampingRatio = 1f, stiffness = 500f),
                            label = "inlineDayBg"
                        )
                        val fg by animateColorAsState(
                            if (selected) cs.onPrimary else cs.onSurfaceVariant,
                            spring(dampingRatio = 1f, stiffness = 500f),
                            label = "inlineDayFg"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(CircleShape)
                                .background(bg)
                                .expressivePressScale(pressedScale = 0.90f) {
                                    haptics?.tick()
                                    val updated = if (selected) alarm.repeatDays - dayConst else alarm.repeatDays + dayConst
                                    onRepeatDaysChange(updated)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = shortLabel,
                                color = fg,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = cs.outlineVariant.copy(alpha = 0.55f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionStripButton(
                        label = "টেস্ট",
                        color = cs.primary,
                        icon = ExpressiveIcons.Play,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showActions = false
                            haptics?.impactMedium()
                            onTest()
                        }
                    )
                    if (alarm.enabled && alarm.repeatDays.isNotEmpty() && !skipActive) {
                        ActionStripButton(
                            label = "বাদ দিন",
                            color = cs.tertiary,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showActions = false
                                onSkipNext()
                            }
                        )
                    }
                    ActionStripButton(
                        label = "সময় বদলান",
                        color = cs.onSurface,
                        modifier = Modifier.weight(1.15f),
                        onClick = {
                            showActions = false
                            onClick()
                        }
                    )
                    ActionStripButton(
                        label = "মুছুন",
                        color = cs.error,
                        icon = ExpressiveIcons.Delete,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showActions = false
                            haptics?.impactMedium()
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionStripButton(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .expressivePressScale(pressedScale = 0.94f, onClick = onClick)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = label
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
            }
            Text(
                text = label,
                color = color,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/** Silky snap-scrolling wheel time picker with soft warm selection lens & fade masks. */
@Composable
fun ExpressiveWheelTimePicker(
    initialHour12: Int,
    initialMinute: Int,
    initialIsPm: Boolean,
    onTimeChange: (hour12: Int, minute: Int, isPm: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    var curHour by remember { mutableIntStateOf(initialHour12.coerceIn(1, 12)) }
    var curMinute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var curIsPm by remember { mutableStateOf(initialIsPm) }
    val currentOnTimeChange by rememberUpdatedState(onTimeChange)

    val rowHeight = 46.dp
    val pickerHeight = rowHeight * 5

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(pickerHeight)
            .clip(RoundedCornerShape(24.dp))
            .background(cs.surfaceContainerLow),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .height(rowHeight - 2.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(cs.primaryContainer.copy(alpha = 0.72f))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            WheelColumn(
                items = (1..12).map { it.toString().padStart(2, '0') },
                initialIndex = (curHour - 1).coerceIn(0, 11),
                infinite = true,
                rowHeight = rowHeight,
                modifier = Modifier.weight(1f),
                onIndexSelected = { idx ->
                    val h = (idx + 1).coerceIn(1, 12)
                    if (h != curHour) {
                        curHour = h
                        currentOnTimeChange(curHour, curMinute, curIsPm)
                    }
                }
            )
            Text(
                text = ":",
                color = cs.onPrimaryContainer,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            WheelColumn(
                items = (0..59).map { it.toString().padStart(2, '0') },
                initialIndex = curMinute.coerceIn(0, 59),
                infinite = true,
                rowHeight = rowHeight,
                modifier = Modifier.weight(1f),
                onIndexSelected = { idx ->
                    val m = idx.coerceIn(0, 59)
                    if (m != curMinute) {
                        curMinute = m
                        currentOnTimeChange(curHour, curMinute, curIsPm)
                    }
                }
            )
            Spacer(Modifier.width(8.dp))
            WheelColumn(
                items = listOf("AM", "PM"),
                initialIndex = if (curIsPm) 1 else 0,
                infinite = false,
                rowHeight = rowHeight,
                modifier = Modifier.weight(0.85f),
                onIndexSelected = { idx ->
                    val pm = idx == 1
                    if (pm != curIsPm) {
                        curIsPm = pm
                        currentOnTimeChange(curHour, curMinute, curIsPm)
                    }
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight * 1.3f)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(cs.surfaceContainerLow, cs.surfaceContainerLow.copy(alpha = 0f))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight * 1.3f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(cs.surfaceContainerLow.copy(alpha = 0f), cs.surfaceContainerLow)
                    )
                )
        )
    }
}

@Composable
private fun WheelColumn(
    items: List<String>,
    initialIndex: Int,
    infinite: Boolean,
    rowHeight: Dp,
    modifier: Modifier = Modifier,
    onIndexSelected: (Int) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalExpressiveHaptics.current
    val density = LocalDensity.current
    val count = items.size
    if (count == 0) return

    val safeInit = initialIndex.coerceIn(0, count - 1)
    val totalCount = if (infinite) count * 60 else count
    val startIdx = if (infinite) {
        val mid = (totalCount / 2) - ((totalCount / 2) % count)
        mid + safeInit
    } else safeInit

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIdx)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val currentOnSelected by rememberUpdatedState(onIndexSelected)
    val rowHeightPx = with(density) { rowHeight.toPx() }.takeIf { it.isFinite() && it > 0f } ?: 1f

    LaunchedEffect(listState, count) {
        var lastEmitted = safeInit
        snapshotFlow {
            val info = listState.layoutInfo
            if (info.visibleItemsInfo.isEmpty()) null
            else {
                val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
                info.visibleItemsInfo.minByOrNull { abs((it.offset + it.size / 2) - center) }
                    ?.index?.let { raw -> ((raw % count) + count) % count }
            }
        }
            .distinctUntilChanged()
            .collect { selected ->
                if (selected != null && selected in 0 until count && selected != lastEmitted) {
                    lastEmitted = selected
                    haptics?.tick()
                    currentOnSelected(selected)
                }
            }
    }

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior,
        contentPadding = PaddingValues(vertical = rowHeight * 2),
        modifier = modifier.height(rowHeight * 5),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(count = totalCount) { rawIdx ->
            val label = items[((rawIdx % count) + count) % count]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .graphicsLayer {
                        val info = listState.layoutInfo
                        val itemInfo = info.visibleItemsInfo.firstOrNull { it.index == rawIdx }
                        if (itemInfo != null) {
                            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                            val itemCenter = itemInfo.offset + itemInfo.size / 2f
                            val norm = ((itemCenter - center) / (rowHeightPx * 2.1f))
                                .takeIf { it.isFinite() }?.coerceIn(-1f, 1f) ?: 0f
                            val a = abs(norm)
                            scaleY = lerp(1f, 0.86f, a)
                            scaleX = lerp(1f, 0.92f, a)
                            alpha = lerp(1f, 0.28f, a)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        color = cs.onSurface,
                        fontSize = 25.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
