package com.nura.calendar.ui.reminder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nura.calendar.core.calendar.PersianFormatters
import com.nura.calendar.core.calendar.ShamsiCalendar
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.reminder.AlertOffset
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderColor
import com.nura.calendar.data.reminder.ReminderRepeat
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.ui.i18n.LocalAppLanguage
import com.nura.calendar.ui.i18n.LocalAppStrings
import com.nura.calendar.ui.theme.NuraAzurePrimary
import com.nura.calendar.ui.theme.NuraAzureSurfaceBannerDark
import java.time.LocalTime
import java.util.Locale

@Composable
fun ReminderFormScreen(
    initialDate: ShamsiDate,
    existingReminder: Reminder?,
    canScheduleExactAlarms: Boolean,
    isDarkTheme: Boolean,
    onRequestExactAlarmPermission: () -> Unit,
    onSave: (Reminder) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onCancel: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current

    val defaultNow = remember { LocalTime.now().plusMinutes(10) }

    var title by rememberSaveable(existingReminder?.id) {
        mutableStateOf(existingReminder?.title ?: "")
    }
    var showTitleError by rememberSaveable { mutableStateOf(false) }

    var category by rememberSaveable(existingReminder?.id) {
        mutableStateOf(existingReminder?.category ?: "")
    }

    var shamsiYear by rememberSaveable(existingReminder?.id) {
        mutableIntStateOf(existingReminder?.shamsiYear ?: initialDate.year)
    }
    var shamsiMonth by rememberSaveable(existingReminder?.id) {
        mutableIntStateOf(existingReminder?.shamsiMonth ?: initialDate.month)
    }
    var shamsiDay by rememberSaveable(existingReminder?.id) {
        mutableIntStateOf(existingReminder?.shamsiDay ?: initialDate.day)
    }
    var hour by rememberSaveable(existingReminder?.id) {
        mutableIntStateOf(existingReminder?.hour ?: defaultNow.hour)
    }
    var minute by rememberSaveable(existingReminder?.id) {
        mutableIntStateOf(existingReminder?.minute ?: defaultNow.minute)
    }

    var alertOffset by rememberSaveable(existingReminder?.id) {
        mutableStateOf(existingReminder?.alertOffset ?: AlertOffset.AT_TIME)
    }
    var repeat by rememberSaveable(existingReminder?.id) {
        mutableStateOf(existingReminder?.repeat ?: ReminderRepeat.NONE)
    }
    var description by rememberSaveable(existingReminder?.id) {
        mutableStateOf(existingReminder?.description ?: "")
    }
    var location by rememberSaveable(existingReminder?.id) {
        mutableStateOf(existingReminder?.location ?: "")
    }
    var link by rememberSaveable(existingReminder?.id) {
        mutableStateOf(existingReminder?.link ?: "")
    }
    var selectedColor by rememberSaveable(existingReminder?.id) {
        mutableStateOf(existingReminder?.color ?: ReminderColor.RED)
    }

    var moreExpanded by rememberSaveable { mutableStateOf(true) }
    var showDescriptionField by rememberSaveable(existingReminder?.id) {
        mutableStateOf(!existingReminder?.description.isNullOrBlank())
    }
    var showLocationField by rememberSaveable(existingReminder?.id) {
        mutableStateOf(!existingReminder?.location.isNullOrBlank())
    }
    var showLinkField by rememberSaveable(existingReminder?.id) {
        mutableStateOf(!existingReminder?.link.isNullOrBlank())
    }

    var showDateTimeDialog by remember { mutableStateOf(false) }
    var showAlertMenu by remember { mutableStateOf(false) }
    var showRepeatMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val selectedShamsiDate = ShamsiDate(
        year = shamsiYear,
        month = shamsiMonth,
        day = shamsiDay.coerceAtMost(ShamsiCalendar.daysInMonth(shamsiYear, shamsiMonth))
    )
    val formattedTime = PersianFormatters.formatDigits(
        String.format(Locale.US, "%02d:%02d", hour, minute),
        language
    )
    val formattedDateTime =
        "${PersianFormatters.formatNumber(selectedShamsiDate.day, language)} " +
            "${PersianFormatters.shamsiMonthName(selectedShamsiDate.month, language)} " +
            "${PersianFormatters.formatNumber(selectedShamsiDate.year, language)} " +
            "${strings.timeAtLabel} $formattedTime"

    val topBarColor = if (isDarkTheme) NuraAzureSurfaceBannerDark else NuraAzurePrimary

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarColor)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cancelButton,
                            tint = Color.White
                        )
                    }
                    Text(
                        text = if (existingReminder == null) strings.addReminderTitle else strings.editReminderTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (existingReminder != null && onDelete != null) {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = strings.deleteButton,
                            tint = Color.White
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = strings.cancelButton,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                showTitleError = true
                            } else {
                                val reminder = Reminder(
                                    id = existingReminder?.id ?: 0L,
                                    title = title.trim(),
                                    category = category.trim(),
                                    shamsiYear = selectedShamsiDate.year,
                                    shamsiMonth = selectedShamsiDate.month,
                                    shamsiDay = selectedShamsiDate.day,
                                    hour = hour,
                                    minute = minute,
                                    alertOffset = alertOffset,
                                    repeat = repeat,
                                    description = if (showDescriptionField) description.trim() else "",
                                    location = if (showLocationField) location.trim() else "",
                                    link = if (showLinkField) link.trim() else "",
                                    color = selectedColor,
                                    isCompleted = existingReminder?.isCompleted ?: false,
                                    createdAtEpochMillis = existingReminder?.createdAtEpochMillis
                                        ?: System.currentTimeMillis()
                                )
                                onSave(reminder)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = strings.saveButton,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title field
            FormIconRow(icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Notes,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) showTitleError = false
                    },
                    label = { Text(strings.fieldTitle) },
                    isError = showTitleError,
                    supportingText = if (showTitleError) {
                        { Text(strings.fieldTitleRequiredError) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Category field + quick suggestion chips
            FormIconRow(icon = {
                Icon(
                    imageVector = Icons.Default.GridView,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text(strings.fieldCategory) },
                        singleLine = true,
                        trailingIcon = if (category.isNotEmpty()) {
                            {
                                IconButton(onClick = { category = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = null
                                    )
                                }
                            }
                        } else null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        strings.presetCategories.forEach { preset ->
                            SuggestionChip(
                                onClick = { category = preset },
                                label = { Text(preset) }
                            )
                        }
                    }
                }
            }

            // Date & time selector
            FormIconRow(icon = {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }) {
                SelectorBox(
                    label = strings.fieldDateAndTime,
                    value = formattedDateTime,
                    onClick = { showDateTimeDialog = true }
                )
            }

            // Expandable "More Details" divider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { moreExpanded = !moreExpanded }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.moreDetailsSection,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (moreExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            AnimatedVisibility(visible = moreExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Exact alarm permission notice on Android 12+ when missing
                    if (!canScheduleExactAlarms && alertOffset.isEnabled) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = strings.exactAlarmBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.exactAlarmBannerBody,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                TextButton(
                                    onClick = onRequestExactAlarmPermission,
                                    contentPadding = PaddingValues(horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = strings.exactAlarmGrantAction,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Alert offset dropdown
                    FormIconRow(icon = {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SelectorBox(
                                label = strings.fieldAlert,
                                value = strings.alertOffsetLabel(alertOffset, language),
                                onClick = { showAlertMenu = true }
                            )
                            DropdownMenu(
                                expanded = showAlertMenu,
                                onDismissRequest = { showAlertMenu = false }
                            ) {
                                AlertOffset.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(strings.alertOffsetLabel(option, language)) },
                                        onClick = {
                                            alertOffset = option
                                            showAlertMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Repeat dropdown
                    FormIconRow(icon = {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SelectorBox(
                                label = strings.fieldRepeat,
                                value = strings.repeatLabel(repeat, language),
                                onClick = { showRepeatMenu = true }
                            )
                            DropdownMenu(
                                expanded = showRepeatMenu,
                                onDismissRequest = { showRepeatMenu = false }
                            ) {
                                ReminderRepeat.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(strings.repeatLabel(option, language)) },
                                        onClick = {
                                            repeat = option
                                            showRepeatMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Toggleable Description / Location / Link chips (matching Screenshot 2)
                    FormIconRow(icon = {
                        Icon(
                            imageVector = Icons.Default.AddCircleOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = showDescriptionField,
                                onClick = { showDescriptionField = !showDescriptionField },
                                label = { Text(strings.fieldDescription) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = showLocationField,
                                onClick = { showLocationField = !showLocationField },
                                label = { Text(strings.fieldLocation) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = showLinkField,
                                onClick = { showLinkField = !showLinkField },
                                label = { Text(strings.fieldLink) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (showDescriptionField) {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(strings.fieldDescription) },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 36.dp)
                        )
                    }

                    if (showLocationField) {
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text(strings.fieldLocation) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 36.dp)
                        )
                    }

                    if (showLinkField) {
                        OutlinedTextField(
                            value = link,
                            onValueChange = { link = it },
                            label = { Text(strings.fieldLink) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 36.dp)
                        )
                    }

                    // Color swatches (Red, Green, Yellow, Blue)
                    FormIconRow(icon = {
                        Icon(
                            imageVector = Icons.Default.InvertColors,
                            contentDescription = strings.fieldColor,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ReminderColor.entries.forEach { colorOption ->
                                val isSelected = colorOption == selectedColor
                                Box(
                                    modifier = Modifier
                                        .size(if (isSelected) 38.dp else 30.dp)
                                        .clip(CircleShape)
                                        .background(colorOption.composeColor)
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(
                                                    width = 2.5.dp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    shape = CircleShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable { selectedColor = colorOption }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDateTimeDialog) {
        ShamsiDateTimePickerDialog(
            initialDate = selectedShamsiDate,
            initialHour = hour,
            initialMinute = minute,
            language = language,
            onDismiss = { showDateTimeDialog = false },
            onConfirm = { newDate, newHour, newMinute ->
                shamsiYear = newDate.year
                shamsiMonth = newDate.month
                shamsiDay = newDate.day
                hour = newHour
                minute = newMinute
                showDateTimeDialog = false
            }
        )
    }

    if (showDeleteConfirm && existingReminder != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteButton) },
            text = { Text(strings.deleteConfirmMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingReminder.id)
                    }
                ) {
                    Text(strings.deleteButton, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancelButton)
                }
            }
        )
    }
}

@Composable
private fun FormIconRow(
    icon: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

@Composable
private fun SelectorBox(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ShamsiDateTimePickerDialog(
    initialDate: ShamsiDate,
    initialHour: Int,
    initialMinute: Int,
    language: AppLanguage,
    showTime: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (ShamsiDate, Int, Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var year by remember { mutableIntStateOf(initialDate.year) }
    var month by remember { mutableIntStateOf(initialDate.month) }
    val maxDays = ShamsiCalendar.daysInMonth(year, month)
    var day by remember { mutableIntStateOf(initialDate.day.coerceAtMost(maxDays)) }
    if (day > maxDays) day = maxDays

    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.fieldDateAndTime) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    NumberStepper(
                        label = strings.yearLabel,
                        displayValue = PersianFormatters.formatNumber(year, language),
                        onIncrement = { year = (year + 1).coerceAtMost(1550) },
                        onDecrement = { year = (year - 1).coerceAtLeast(1300) }
                    )
                    NumberStepper(
                        label = strings.monthLabel,
                        displayValue = PersianFormatters.shamsiMonthName(month, language),
                        onIncrement = { month = if (month == 12) 1 else month + 1 },
                        onDecrement = { month = if (month == 1) 12 else month - 1 }
                    )
                    NumberStepper(
                        label = strings.dayLabel,
                        displayValue = PersianFormatters.formatNumber(day, language),
                        onIncrement = {
                            val mMax = ShamsiCalendar.daysInMonth(year, month)
                            day = if (day >= mMax) 1 else day + 1
                        },
                        onDecrement = {
                            val mMax = ShamsiCalendar.daysInMonth(year, month)
                            day = if (day <= 1) mMax else day - 1
                        }
                    )
                }

                if (showTime) {
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        NumberStepper(
                            label = strings.hourLabel,
                            displayValue = PersianFormatters.formatDigits(
                                String.format(Locale.US, "%02d", hour),
                                language
                            ),
                            onIncrement = { hour = (hour + 1) % 24 },
                            onDecrement = { hour = if (hour == 0) 23 else hour - 1 }
                        )
                        NumberStepper(
                            label = strings.minuteLabel,
                            displayValue = PersianFormatters.formatDigits(
                                String.format(Locale.US, "%02d", minute),
                                language
                            ),
                            onIncrement = { minute = (minute + 1) % 60 },
                            onDecrement = { minute = if (minute == 0) 59 else minute - 1 }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val safeDay = day.coerceIn(1, ShamsiCalendar.daysInMonth(year, month))
                    onConfirm(ShamsiDate(year, month, safeDay), hour, minute)
                }
            ) {
                Text(strings.confirmButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelButton)
            }
        }
    )
}

@Composable
private fun NumberStepper(
    label: String,
    displayValue: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(onClick = onIncrement) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = null)
        }
        Text(
            text = displayValue,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = onDecrement) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
        }
    }
}
