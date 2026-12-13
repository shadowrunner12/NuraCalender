package com.nura.calendar.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nura.calendar.core.calendar.AgeCalculator
import com.nura.calendar.core.calendar.PersianFormatters
import com.nura.calendar.core.calendar.ShamsiCalendar
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.ui.i18n.LocalAppLanguage
import com.nura.calendar.ui.i18n.LocalAppStrings
import com.nura.calendar.ui.reminder.ShamsiDateTimePickerDialog
import com.nura.calendar.ui.theme.NuraAzurePrimary
import com.nura.calendar.ui.theme.NuraAzureSurfaceBannerDark
import java.time.LocalDate

@Composable
fun DateToolsScreen(
    today: ShamsiDate,
    isDarkTheme: Boolean,
    onJumpToDateOnCalendar: (ShamsiDate) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val topBarColor = if (isDarkTheme) NuraAzureSurfaceBannerDark else NuraAzurePrimary

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarColor)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cancelButton,
                            tint = Color.White
                        )
                    }
                    Text(
                        text = strings.dateToolsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = topBarColor,
                    contentColor = Color.White
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(strings.tabConverter) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(strings.tabDifference) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text(strings.tabAge) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> ConverterTabContent(
                    today = today,
                    language = language,
                    onJumpToDate = onJumpToDateOnCalendar
                )
                1 -> DifferenceTabContent(
                    today = today,
                    language = language
                )
                else -> AgeCalculatorTabContent(
                    today = today,
                    language = language
                )
            }
        }
    }
}

@Composable
private fun ConverterTabContent(
    today: ShamsiDate,
    language: AppLanguage,
    onJumpToDate: (ShamsiDate) -> Unit
) {
    val strings = LocalAppStrings.current
    var shamsiInput by remember { mutableStateOf(today) }
    var showShamsiPicker by remember { mutableStateOf(false) }

    var gregorianText by rememberSaveable { mutableStateOf(today.toLocalDate().toString()) }
    val parsedGregorian = remember(gregorianText) {
        val ascii = PersianFormatters.toAsciiDigits(gregorianText.trim())
        runCatching { LocalDate.parse(ascii) }.getOrNull()
    }

    // Card 1: Shamsi -> Gregorian
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.shamsiToGregorianTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = { showShamsiPicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(PersianFormatters.formatShamsiFull(shamsiInput, language))
            }
            Text(
                text = strings.convertedResultLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = PersianFormatters.formatGregorianFull(shamsiInput.toLocalDate(), language),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { onJumpToDate(shamsiInput) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.jumpToDateButton)
            }
        }
    }

    // Card 2: Gregorian -> Shamsi
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.gregorianToShamsiTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = gregorianText,
                onValueChange = { gregorianText = it },
                label = { Text(strings.gregorianInputLabel) },
                isError = parsedGregorian == null,
                supportingText = if (parsedGregorian == null) {
                    { Text(strings.invalidGregorianDateError) }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (parsedGregorian != null) {
                val shamsiConverted = ShamsiCalendar.gregorianToShamsi(parsedGregorian)
                Text(
                    text = strings.convertedResultLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = PersianFormatters.formatShamsiFull(shamsiConverted, language),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = { onJumpToDate(shamsiConverted) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.jumpToDateButton)
                }
            }
        }
    }

    if (showShamsiPicker) {
        ShamsiDateTimePickerDialog(
            initialDate = shamsiInput,
            initialHour = 12,
            initialMinute = 0,
            language = language,
            showTime = false,
            onDismiss = { showShamsiPicker = false },
            onConfirm = { picked, _, _ ->
                shamsiInput = picked
                showShamsiPicker = false
            }
        )
    }
}

@Composable
private fun DifferenceTabContent(
    today: ShamsiDate,
    language: AppLanguage
) {
    val strings = LocalAppStrings.current
    var startDate by remember { mutableStateOf(ShamsiDate(today.year, 1, 1)) }
    var endDate by remember { mutableStateOf(today) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }

    val diff = ShamsiCalendar.differenceBetween(startDate, endDate)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.startDateLabel,
                style = MaterialTheme.typography.labelLarge
            )
            OutlinedButton(
                onClick = { pickingStart = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(PersianFormatters.formatShamsiFull(startDate, language))
            }

            Text(
                text = strings.endDateLabel,
                style = MaterialTheme.typography.labelLarge
            )
            OutlinedButton(
                onClick = { pickingEnd = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(PersianFormatters.formatShamsiFull(endDate, language))
            }

            HorizontalDivider()

            Text(
                text = strings.differenceResultSummary,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${PersianFormatters.formatNumber(diff.years, language)} ${strings.yearsUnit}، " +
                    "${PersianFormatters.formatNumber(diff.months, language)} ${strings.monthsUnit}، " +
                    "${PersianFormatters.formatNumber(diff.days, language)} ${strings.daysUnit}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${strings.totalDaysLabel} ${PersianFormatters.formatNumber(diff.totalDays, language)} ${strings.daysUnit}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }

    if (pickingStart) {
        ShamsiDateTimePickerDialog(
            initialDate = startDate,
            initialHour = 12,
            initialMinute = 0,
            language = language,
            showTime = false,
            onDismiss = { pickingStart = false },
            onConfirm = { picked, _, _ ->
                startDate = picked
                pickingStart = false
            }
        )
    }

    if (pickingEnd) {
        ShamsiDateTimePickerDialog(
            initialDate = endDate,
            initialHour = 12,
            initialMinute = 0,
            language = language,
            showTime = false,
            onDismiss = { pickingEnd = false },
            onConfirm = { picked, _, _ ->
                endDate = picked
                pickingEnd = false
            }
        )
    }
}

@Composable
private fun AgeCalculatorTabContent(
    today: ShamsiDate,
    language: AppLanguage
) {
    val strings = LocalAppStrings.current
    var birthDate by remember { mutableStateOf(ShamsiDate(1375, 1, 1)) }
    var pickingBirth by remember { mutableStateOf(false) }

    val result = AgeCalculator.calculate(birthDate, today)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.birthDateLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = { pickingBirth = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(PersianFormatters.formatShamsiFull(birthDate, language))
            }

            HorizontalDivider()

            if (result == null) {
                Text(
                    text = strings.ageFutureError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Text(
                    text = strings.ageResultHeader,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${PersianFormatters.formatNumber(result.years, language)} ${strings.yearsUnit}، " +
                        "${PersianFormatters.formatNumber(result.months, language)} ${strings.monthsUnit}، " +
                        "${PersianFormatters.formatNumber(result.days, language)} ${strings.daysUnit}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${strings.gregorianBirthDateLabel} ${PersianFormatters.formatGregorianFull(birthDate.toLocalDate(), language)}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "${strings.daysLivedLabel} ${PersianFormatters.formatNumber(result.totalDaysLived, language)} ${strings.daysUnit}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.nextBirthdayLabel,
                            style = MaterialTheme.typography.labelMedium
                        )
                        if (result.isBirthdayToday) {
                            Text(
                                text = strings.happyBirthdayTodayLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "${PersianFormatters.formatNumber(result.daysUntilNextBirthday, language)} ${strings.daysRemainingSuffix}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = PersianFormatters.formatShamsiFull(result.nextBirthdayShamsi, language),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }

    if (pickingBirth) {
        ShamsiDateTimePickerDialog(
            initialDate = birthDate,
            initialHour = 12,
            initialMinute = 0,
            language = language,
            showTime = false,
            onDismiss = { pickingBirth = false },
            onConfirm = { picked, _, _ ->
                birthDate = picked
                pickingBirth = false
            }
        )
    }
}
