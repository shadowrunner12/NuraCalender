package com.nura.calendar.ui.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nura.calendar.core.calendar.PersianFormatters
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.core.calendar.ShamsiWeekday
import com.nura.calendar.core.calendar.ShamsiYearMonth
import com.nura.calendar.data.occasions.OccasionEntry
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderRepeat
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.AppThemeMode
import com.nura.calendar.ui.i18n.LocalAppLanguage
import com.nura.calendar.ui.i18n.LocalAppStrings
import com.nura.calendar.ui.theme.HolidayRedOnHeader
import com.nura.calendar.ui.theme.NuraAmberAccent
import com.nura.calendar.ui.theme.NuraAzureDark
import com.nura.calendar.ui.theme.NuraAzurePrimary
import com.nura.calendar.ui.theme.NuraAzureSurfaceBannerDark
import com.nura.calendar.ui.theme.isNuraDarkTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Locale

private val PAGER_ANCHOR_MONTH = ShamsiYearMonth(1405, 1)
private const val PAGER_TOTAL_PAGES = 2400
private const val PAGER_CENTER_PAGE = 1200

private fun yearMonthToPage(ym: ShamsiYearMonth): Int =
    (PAGER_CENTER_PAGE + PAGER_ANCHOR_MONTH.monthsUntil(ym))
        .coerceIn(0, PAGER_TOTAL_PAGES - 1)

private fun pageToYearMonth(page: Int): ShamsiYearMonth =
    PAGER_ANCHOR_MONTH.plusMonths(page - PAGER_CENTER_PAGE)

@Composable
fun CalendarMainScreen(
    uiState: CalendarUiState,
    buildMonthGrid: (ShamsiYearMonth) -> MonthGridUiModel,
    onSelectDate: (ShamsiDate) -> Unit,
    onMonthChanged: (ShamsiYearMonth) -> Unit,
    onGoToToday: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onDayLongPress: (ShamsiDate) -> Unit,
    onAddReminderForSelectedDay: () -> Unit,
    onOpenAllReminders: () -> Unit,
    onOpenDateTools: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onToggleReminderCompleted: (Reminder, Boolean) -> Unit
) {
    val language = LocalAppLanguage.current
    val isDark = isNuraDarkTheme(uiState.settings.themeMode)
    val coroutineScope = rememberCoroutineScope()
    var showJumpToDateDialog by remember { mutableStateOf(false) }
    var isCompactNumericHeader by rememberSaveable { mutableStateOf(false) }

    val initialPage = remember { yearMonthToPage(uiState.displayedMonth) }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { PAGER_TOTAL_PAGES }
    )

    LaunchedEffect(uiState.displayedMonth) {
        val targetPage = yearMonthToPage(uiState.displayedMonth)
        if (pagerState.settledPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                onMonthChanged(pageToYearMonth(settled))
            }
    }

    val bannerBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(NuraAzureSurfaceBannerDark, Color(0xFF082736))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(NuraAzurePrimary, NuraAzureDark)
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "calendar_banner") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bannerBrush)
                        .statusBarsPadding()
                        .padding(bottom = 14.dp)
                ) {
                    TopActionRow(
                        isOnToday = uiState.selectedDate == uiState.today &&
                            uiState.displayedMonth == uiState.today.yearMonth,
                        themeMode = uiState.settings.themeMode,
                        onGoToToday = onGoToToday,
                        onOpenAllReminders = onOpenAllReminders,
                        onOpenDateTools = onOpenDateTools,
                        onOpenSettings = onOpenSettings,
                        onToggleLanguage = onToggleLanguage,
                        onSetThemeMode = onSetThemeMode
                    )

                    SelectedDateHeader(
                        selectedDate = uiState.selectedDate,
                        selectedGregorian = uiState.selectedGregorianDate,
                        isSelectedHolidayOrFriday = uiState.selectedDate.weekday.isFriday ||
                            uiState.selectedDayOccasions.any { it.isHoliday },
                        language = language,
                        isCompactNumeric = isCompactNumericHeader,
                        onToggleCompactNumeric = { isCompactNumericHeader = !isCompactNumericHeader }
                    )

                    MonthNavigationRow(
                        displayedMonth = uiState.displayedMonth,
                        language = language,
                        onPreviousMonth = {
                            val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                            coroutineScope.launch { pagerState.animateScrollToPage(prev) }
                        },
                        onNextMonth = {
                            val next = (pagerState.currentPage + 1).coerceAtMost(PAGER_TOTAL_PAGES - 1)
                            coroutineScope.launch { pagerState.animateScrollToPage(next) }
                        },
                        onTitleClick = { showJumpToDateDialog = true }
                    )

                    WeekdayHeaderRow(language = language)

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.18f),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val pageMonth = pageToYearMonth(page)
                        val gridModel = buildMonthGrid(pageMonth)
                        MonthGridContent(
                            grid = gridModel,
                            language = language,
                            onDayClick = onSelectDate,
                            onDayLongClick = { date ->
                                onSelectDate(date)
                                onDayLongPress(date)
                            }
                        )
                    }
                }
            }

            item(key = "reminders_section") {
                Spacer(modifier = Modifier.height(12.dp))
                RemindersSectionCard(
                    reminders = uiState.selectedDayReminders,
                    language = language,
                    onAddReminder = onAddReminderForSelectedDay,
                    onViewAll = onOpenAllReminders,
                    onEditReminder = onEditReminder,
                    onToggleCompleted = onToggleReminderCompleted
                )
            }

            item(key = "occasions_section") {
                Spacer(modifier = Modifier.height(10.dp))
                OccasionsSectionCard(
                    occasions = uiState.selectedDayOccasions,
                    isYearVerified = uiState.isDisplayedYearOccasionsVerified,
                    language = language
                )
            }
        }
    }

    if (showJumpToDateDialog) {
        com.nura.calendar.ui.reminder.ShamsiDateTimePickerDialog(
            initialDate = uiState.selectedDate,
            initialHour = 12,
            initialMinute = 0,
            language = language,
            showTime = false,
            onDismiss = { showJumpToDateDialog = false },
            onConfirm = { picked, _, _ ->
                showJumpToDateDialog = false
                onSelectDate(picked)
            }
        )
    }
}

@Composable
private fun TopActionRow(
    isOnToday: Boolean,
    themeMode: AppThemeMode,
    onGoToToday: () -> Unit,
    onOpenAllReminders: () -> Unit,
    onOpenDateTools: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit
) {
    val strings = LocalAppStrings.current
    var showThemeMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = strings.appName,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            FilledTonalButton(
                onClick = onGoToToday,
                enabled = !isOnToday,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color.White.copy(alpha = 0.20f),
                    contentColor = Color.White,
                    disabledContainerColor = Color.White.copy(alpha = 0.08f),
                    disabledContentColor = Color.White.copy(alpha = 0.50f)
                ),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Today,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = strings.goToToday,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            IconButton(onClick = onOpenAllReminders, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = strings.allRemindersTitle,
                    tint = Color.White
                )
            }

            IconButton(onClick = onOpenDateTools, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = strings.dateToolsTitle,
                    tint = Color.White
                )
            }

            TextButton(
                onClick = onToggleLanguage,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = strings.languageToggleLabel,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Box {
                IconButton(onClick = { showThemeMenu = true }, modifier = Modifier.size(38.dp)) {
                    val icon = when (themeMode) {
                        AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                        AppThemeMode.LIGHT -> Icons.Default.LightMode
                        AppThemeMode.DARK -> Icons.Default.DarkMode
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = strings.themeMenuContentDescription,
                        tint = Color.White
                    )
                }
                DropdownMenu(
                    expanded = showThemeMenu,
                    onDismissRequest = { showThemeMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(strings.themeSystem) },
                        onClick = {
                            showThemeMenu = false
                            onSetThemeMode(AppThemeMode.SYSTEM)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.themeLight) },
                        onClick = {
                            showThemeMenu = false
                            onSetThemeMode(AppThemeMode.LIGHT)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.themeDark) },
                        onClick = {
                            showThemeMenu = false
                            onSetThemeMode(AppThemeMode.DARK)
                        }
                    )
                }
            }

            IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = strings.settingsTitle,
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun SelectedDateHeader(
    selectedDate: ShamsiDate,
    selectedGregorian: java.time.LocalDate,
    isSelectedHolidayOrFriday: Boolean,
    language: AppLanguage,
    isCompactNumeric: Boolean,
    onToggleCompactNumeric: () -> Unit
) {
    val contentDirection = if (language == AppLanguage.PERSIAN) LayoutDirection.Rtl else LayoutDirection.Ltr
    val textDir = if (language == AppLanguage.PERSIAN) TextDirection.Rtl else TextDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left section: Gregorian date (position unchanged; tap to toggle DD/MM/YYYY)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleCompactNumeric)
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.Start
            ) {
                val gregorianText = if (isCompactNumeric) {
                    PersianFormatters.formatGregorianNumeric(selectedGregorian, language)
                } else {
                    PersianFormatters.formatGregorianFull(selectedGregorian, language)
                }
                Text(
                    text = gregorianText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDirection = if (isCompactNumeric) TextDirection.Ltr else textDir
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Left
                )
            }

            // Center selected day badge (unchanged)
            Box(
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.26f),
                                Color.White.copy(alpha = 0.12f)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isSelectedHolidayOrFriday) HolidayRedOnHeader else NuraAmberAccent.copy(alpha = 0.85f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = PersianFormatters.formatNumber(selectedDate.day, language),
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (isSelectedHolidayOrFriday) HolidayRedOnHeader else Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            // Right section: Shamsi date centered in its own section (tap to toggle DD/MM/YYYY)
            CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleCompactNumeric)
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = PersianFormatters.weekdayName(selectedDate.weekday, language),
                        style = MaterialTheme.typography.titleMedium.copy(textDirection = textDir),
                        color = if (isSelectedHolidayOrFriday) HolidayRedOnHeader else Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (isCompactNumeric) {
                        Text(
                            text = PersianFormatters.formatShamsiNumeric(selectedDate, language),
                            style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr),
                            color = Color.White.copy(alpha = 0.95f),
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = PersianFormatters.formatShamsiDayMonth(selectedDate, language),
                            style = MaterialTheme.typography.bodyLarge.copy(textDirection = textDir),
                            color = Color.White.copy(alpha = 0.95f),
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = PersianFormatters.formatNumber(selectedDate.year, language),
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = textDir),
                            color = Color.White.copy(alpha = 0.82f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthNavigationRow(
    displayedMonth: ShamsiYearMonth,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTitleClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val firstGregorian = displayedMonth.firstDay().toLocalDate()
    val lastGregorian = firstGregorian.plusDays((displayedMonth.daysInMonth - 1).toLong())
    val monthTitle = "${PersianFormatters.shamsiMonthName(displayedMonth.month, language)} ${PersianFormatters.formatNumber(displayedMonth.year, language)}"
    val gregorianSpan = PersianFormatters.formatGregorianMonthSpanForGrid(firstGregorian, lastGregorian, language)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                imageVector = if (language == AppLanguage.PERSIAN) Icons.Default.ChevronRight else Icons.Default.ChevronLeft,
                contentDescription = strings.previousMonth,
                tint = Color.White
            )
        }

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onTitleClick)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = gregorianSpan,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f)
            )
        }

        IconButton(onClick = onNextMonth) {
            Icon(
                imageVector = if (language == AppLanguage.PERSIAN) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                contentDescription = strings.nextMonth,
                tint = Color.White
            )
        }
    }
}

@Composable
private fun WeekdayHeaderRow(language: AppLanguage) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            for (weekday in ShamsiWeekday.entries) {
                Text(
                    text = PersianFormatters.weekdayGridHeader(weekday, language),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = if (weekday.isFriday) HolidayRedOnHeader else Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MonthGridContent(
    grid: MonthGridUiModel,
    language: AppLanguage,
    onDayClick: (ShamsiDate) -> Unit,
    onDayLongClick: (ShamsiDate) -> Unit
) {
    val totalSlots = grid.leadingEmptyCount + grid.days.size
    val rowCount = 6

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (row in 0 until rowCount) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val slot = row * 7 + col
                        if (slot < grid.leadingEmptyCount || slot >= totalSlots) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            )
                        } else {
                            val cell = grid.days[slot - grid.leadingEmptyCount]
                            DayGridCell(
                                cell = cell,
                                language = language,
                                modifier = Modifier.weight(1f),
                                onClick = { onDayClick(cell.date) },
                                onLongClick = { onDayLongClick(cell.date) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayGridCell(
    cell: DayCellUiModel,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val circleBg = if (cell.isSelected) Color(0xFFD6EEF9) else Color.Transparent
    val textColor = when {
        cell.isSelected && cell.isRedHolidayOrFriday -> Color(0xFFC62828)
        cell.isSelected -> Color(0xFF06374B)
        cell.isRedHolidayOrFriday -> HolidayRedOnHeader
        else -> Color.White
    }

    Column(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(circleBg)
                .then(
                    if (cell.isToday && !cell.isSelected) {
                        Modifier.border(1.4.dp, NuraAmberAccent, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = PersianFormatters.formatNumber(cell.date.day, language),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                color = textColor,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.height(7.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            cell.reminderDotColors.take(4).forEach { dotColor ->
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}

@Composable
private fun RemindersSectionCard(
    reminders: List<Reminder>,
    language: AppLanguage,
    onAddReminder: () -> Unit,
    onViewAll: () -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onToggleCompleted: (Reminder, Boolean) -> Unit
) {
    val strings = LocalAppStrings.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.remindersSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onViewAll,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = strings.viewAllReminders,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    IconButton(
                        onClick = onAddReminder,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = strings.addReminderTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (reminders.isEmpty()) {
                Text(
                    text = strings.remindersEmptyState,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.addReminderHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
            } else {
                reminders.forEachIndexed { index, reminder ->
                    if (index > 0) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    }
                    val formattedTime = PersianFormatters.formatDigits(
                        String.format(Locale.US, "%02d:%02d", reminder.hour, reminder.minute),
                        language
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEditReminder(reminder) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = reminder.isCompleted,
                            onCheckedChange = { checked -> onToggleCompleted(reminder, checked) }
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(reminder.color.composeColor)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reminder.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (reminder.isCompleted) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                }
                            )
                            val subParts = buildList {
                                if (reminder.category.isNotBlank()) add(reminder.category)
                                if (reminder.repeat != ReminderRepeat.NONE) {
                                    add(strings.repeatLabel(reminder.repeat, language))
                                }
                                if (reminder.location.isNotBlank()) add(reminder.location)
                            }
                            if (subParts.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (reminder.repeat != ReminderRepeat.NONE) {
                                        Icon(
                                            imageVector = Icons.Default.Repeat,
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = subParts.joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OccasionsSectionCard(
    occasions: List<OccasionEntry>,
    isYearVerified: Boolean,
    language: AppLanguage
) {
    val strings = LocalAppStrings.current
    val holidayColor = MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.occasionsSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isYearVerified && occasions.isNotEmpty()) {
                    Text(
                        text = strings.officialCalendarBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!isYearVerified) {
                Text(
                    text = strings.unverifiedYearOccasionsNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (occasions.isEmpty()) {
                Text(
                    text = strings.occasionsEmptyState,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                occasions.forEachIndexed { index, occasion ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = occasion.localizedTitle(language),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (occasion.isHoliday) holidayColor else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (occasion.isHoliday) FontWeight.SemiBold else FontWeight.Normal
                        )
                        if (occasion.isHoliday) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = holidayColor.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = strings.officialHolidayBadge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = holidayColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
