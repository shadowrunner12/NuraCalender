package com.nura.calendar.ui.calendar

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.core.calendar.ShamsiWeekday
import com.nura.calendar.core.calendar.ShamsiYearMonth
import com.nura.calendar.data.occasions.OccasionEntry
import com.nura.calendar.data.occasions.OccasionRepository
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.AppThemeMode
import com.nura.calendar.data.settings.SettingsRepository
import com.nura.calendar.data.settings.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ReminderPreviewItem(
    val id: Long,
    val title: String,
    val timeLabel: String,
    val category: String,
    val color: Color
)

data class DayCellUiModel(
    val date: ShamsiDate,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isRedHolidayOrFriday: Boolean,
    val reminderDotColors: List<Color>
)

data class MonthGridUiModel(
    val yearMonth: ShamsiYearMonth,
    val leadingEmptyCount: Int,
    val days: List<DayCellUiModel>,
    val firstDayGregorian: LocalDate,
    val lastDayGregorian: LocalDate
)

data class CalendarUiState(
    val today: ShamsiDate,
    val selectedDate: ShamsiDate,
    val selectedGregorianDate: LocalDate,
    val displayedMonth: ShamsiYearMonth,
    val selectedDayOccasions: List<OccasionEntry>,
    val selectedDayReminders: List<ReminderPreviewItem>,
    val isDisplayedYearOccasionsVerified: Boolean,
    val settings: UserSettings
)

class CalendarViewModel(
    private val occasionRepository: OccasionRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val initialToday = ShamsiDate.today()
    private val todayFlow = MutableStateFlow(initialToday)
    private val selectedDateFlow = MutableStateFlow(initialToday)
    private val displayedMonthFlow = MutableStateFlow(initialToday.yearMonth)

    val uiState: StateFlow<CalendarUiState> = combine(
        todayFlow,
        selectedDateFlow,
        displayedMonthFlow,
        settingsRepository.settingsFlow
    ) { today, selectedDate, displayedMonth, settings ->
        CalendarUiState(
            today = today,
            selectedDate = selectedDate,
            selectedGregorianDate = selectedDate.toLocalDate(),
            displayedMonth = displayedMonth,
            selectedDayOccasions = occasionRepository.getOccasionsForDate(selectedDate),
            selectedDayReminders = emptyList(),
            isDisplayedYearOccasionsVerified = occasionRepository.isYearVerified(selectedDate.year),
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(
            today = initialToday,
            selectedDate = initialToday,
            selectedGregorianDate = initialToday.toLocalDate(),
            displayedMonth = initialToday.yearMonth,
            selectedDayOccasions = occasionRepository.getOccasionsForDate(initialToday),
            selectedDayReminders = emptyList(),
            isDisplayedYearOccasionsVerified = occasionRepository.isYearVerified(initialToday.year),
            settings = UserSettings()
        )
    )

    fun buildMonthGrid(
        yearMonth: ShamsiYearMonth,
        today: ShamsiDate,
        selectedDate: ShamsiDate,
        reminderDotsByDay: Map<Int, List<Color>> = emptyMap()
    ): MonthGridUiModel {
        val firstDay = yearMonth.firstDay()
        val leadingEmpty = firstDay.weekday.saturdayBasedIndex
        val holidayDays = occasionRepository.getHolidayDaysInMonth(yearMonth.year, yearMonth.month)
        val totalDays = yearMonth.daysInMonth

        val firstGregorian = firstDay.toLocalDate()
        val days = (1..totalDays).map { dayNumber ->
            val shamsiDate = ShamsiDate(yearMonth.year, yearMonth.month, dayNumber)
            val weekdayIndex = (leadingEmpty + (dayNumber - 1)) % 7
            val isFriday = weekdayIndex == ShamsiWeekday.FRIDAY.saturdayBasedIndex
            val isOfficialHoliday = dayNumber in holidayDays
            DayCellUiModel(
                date = shamsiDate,
                isToday = shamsiDate == today,
                isSelected = shamsiDate == selectedDate,
                isRedHolidayOrFriday = isFriday || isOfficialHoliday,
                reminderDotColors = reminderDotsByDay[dayNumber].orEmpty()
            )
        }
        val lastGregorian = firstGregorian.plusDays((totalDays - 1).toLong())

        return MonthGridUiModel(
            yearMonth = yearMonth,
            leadingEmptyCount = leadingEmpty,
            days = days,
            firstDayGregorian = firstGregorian,
            lastDayGregorian = lastGregorian
        )
    }

    fun selectDate(date: ShamsiDate) {
        selectedDateFlow.value = date
        if (date.yearMonth != displayedMonthFlow.value) {
            displayedMonthFlow.value = date.yearMonth
        }
    }

    fun onMonthChanged(newMonth: ShamsiYearMonth) {
        if (displayedMonthFlow.value == newMonth) return
        displayedMonthFlow.value = newMonth
        val today = todayFlow.value
        val currentSelected = selectedDateFlow.value
        if (currentSelected.yearMonth != newMonth) {
            selectedDateFlow.value = if (today.yearMonth == newMonth) {
                today
            } else {
                newMonth.atDayClamped(currentSelected.day)
            }
        }
    }

    fun stepMonth(delta: Int) {
        onMonthChanged(displayedMonthFlow.value.plusMonths(delta))
    }

    fun goToToday() {
        val freshToday = ShamsiDate.today()
        todayFlow.value = freshToday
        selectedDateFlow.value = freshToday
        displayedMonthFlow.value = freshToday.yearMonth
    }

    fun toggleLanguage() {
        val next = when (uiState.value.settings.language) {
            AppLanguage.PERSIAN -> AppLanguage.ENGLISH
            AppLanguage.ENGLISH -> AppLanguage.PERSIAN
        }
        viewModelScope.launch {
            settingsRepository.setLanguage(next)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    class Factory(
        private val occasionRepository: OccasionRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalendarViewModel(occasionRepository, settingsRepository) as T
        }
    }
}
