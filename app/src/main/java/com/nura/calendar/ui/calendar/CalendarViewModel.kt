package com.nura.calendar.ui.calendar

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nura.calendar.alarms.ReminderAlarmScheduler
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.core.calendar.ShamsiWeekday
import com.nura.calendar.core.calendar.ShamsiYearMonth
import com.nura.calendar.core.reminder.ReminderOccurrenceCalculator
import com.nura.calendar.data.occasions.OccasionEntry
import com.nura.calendar.data.occasions.OccasionRepository
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderRepository
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.AppThemeMode
import com.nura.calendar.data.settings.SettingsRepository
import com.nura.calendar.data.settings.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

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
    val selectedDayReminders: List<Reminder>,
    val allReminders: List<Reminder>,
    val searchedReminders: List<Reminder>,
    val searchQuery: String,
    val canScheduleExactAlarms: Boolean,
    val isDisplayedYearOccasionsVerified: Boolean,
    val settings: UserSettings
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val occasionRepository: OccasionRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderRepository: ReminderRepository,
    private val alarmScheduler: ReminderAlarmScheduler
) : ViewModel() {

    private val initialToday = ShamsiDate.today()
    private val todayFlow = MutableStateFlow(initialToday)
    private val selectedDateFlow = MutableStateFlow(initialToday)
    private val displayedMonthFlow = MutableStateFlow(initialToday.yearMonth)
    private val searchQueryFlow = MutableStateFlow("")
    private val exactAlarmAllowedFlow = MutableStateFlow(alarmScheduler.canScheduleExactAlarms())

    private val allRemindersFlow = reminderRepository.observeAllReminders()
    private val searchedRemindersFlow = searchQueryFlow.flatMapLatest { q ->
        reminderRepository.searchReminders(q)
    }

    private data class CoreDateState(
        val today: ShamsiDate,
        val selectedDate: ShamsiDate,
        val displayedMonth: ShamsiYearMonth,
        val settings: UserSettings
    )

    private val coreDateFlow = combine(
        todayFlow,
        selectedDateFlow,
        displayedMonthFlow,
        settingsRepository.settingsFlow
    ) { today, selectedDate, displayedMonth, settings ->
        CoreDateState(today, selectedDate, displayedMonth, settings)
    }

    val uiState: StateFlow<CalendarUiState> = combine(
        coreDateFlow,
        allRemindersFlow,
        searchedRemindersFlow,
        searchQueryFlow,
        exactAlarmAllowedFlow
    ) { core, allReminders, searchedReminders, query, exactAllowed ->
        val dayReminders = allReminders
            .filter { ReminderOccurrenceCalculator.occursOnDate(it, core.selectedDate) }
            .sortedWith(compareBy<Reminder>({ it.hour }, { it.minute }, { it.id }))

        CalendarUiState(
            today = core.today,
            selectedDate = core.selectedDate,
            selectedGregorianDate = core.selectedDate.toLocalDate(),
            displayedMonth = core.displayedMonth,
            selectedDayOccasions = occasionRepository.getOccasionsForDate(core.selectedDate),
            selectedDayReminders = dayReminders,
            allReminders = allReminders,
            searchedReminders = searchedReminders,
            searchQuery = query,
            canScheduleExactAlarms = exactAllowed,
            isDisplayedYearOccasionsVerified = occasionRepository.isYearVerified(core.selectedDate.year),
            settings = core.settings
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
            allReminders = emptyList(),
            searchedReminders = emptyList(),
            searchQuery = "",
            canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms(),
            isDisplayedYearOccasionsVerified = occasionRepository.isYearVerified(initialToday.year),
            settings = UserSettings()
        )
    )

    fun refreshExactAlarmCapability() {
        exactAlarmAllowedFlow.value = alarmScheduler.canScheduleExactAlarms()
    }

    fun buildMonthGrid(
        yearMonth: ShamsiYearMonth,
        today: ShamsiDate,
        selectedDate: ShamsiDate,
        allReminders: List<Reminder>
    ): MonthGridUiModel {
        val firstDay = yearMonth.firstDay()
        val leadingEmpty = firstDay.weekday.saturdayBasedIndex
        val holidayDays = occasionRepository.getHolidayDaysInMonth(yearMonth.year, yearMonth.month)
        val totalDays = yearMonth.daysInMonth
        val lastDay = ShamsiDate(yearMonth.year, yearMonth.month, totalDays)

        // Compute colored reminder dots per day in this month
        val dotsByDay = HashMap<Int, MutableList<Color>>()
        for (reminder in allReminders) {
            if (reminder.isCompleted) continue
            val occurrences = ReminderOccurrenceCalculator.occurrencesInRange(
                reminder = reminder,
                startDate = firstDay,
                endDate = lastDay
            )
            for (occ in occurrences) {
                val list = dotsByDay.getOrPut(occ.day) { mutableListOf() }
                if (list.size < 4) {
                    list.add(reminder.color.composeColor)
                }
            }
        }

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
                reminderDotColors = dotsByDay[dayNumber].orEmpty()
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

    fun goToToday() {
        val freshToday = ShamsiDate.today()
        todayFlow.value = freshToday
        selectedDateFlow.value = freshToday
        displayedMonthFlow.value = freshToday.yearMonth
    }

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun saveReminder(reminder: Reminder, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            reminderRepository.saveReminder(reminder)
            selectDate(reminder.anchorShamsiDate)
            onSaved()
        }
    }

    fun toggleReminderCompleted(reminder: Reminder, completed: Boolean) {
        viewModelScope.launch {
            reminderRepository.toggleCompleted(reminder, completed)
        }
    }

    fun deleteReminder(id: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            reminderRepository.deleteReminder(id)
            onDeleted()
        }
    }

    fun setLanguage(language: AppLanguage, onUpdated: (suspend () -> Unit)? = null) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
            onUpdated?.invoke()
        }
    }

    fun toggleLanguage(onUpdated: (suspend () -> Unit)? = null) {
        val next = when (uiState.value.settings.language) {
            AppLanguage.PERSIAN -> AppLanguage.ENGLISH
            AppLanguage.ENGLISH -> AppLanguage.PERSIAN
        }
        setLanguage(next, onUpdated)
    }

    fun setPersistentNotificationEnabled(
        enabled: Boolean,
        onUpdated: (suspend () -> Unit)? = null
    ) {
        viewModelScope.launch {
            settingsRepository.setPersistentNotificationEnabled(enabled)
            onUpdated?.invoke()
        }
    }

    fun setCalendarSyncConfig(
        enabled: Boolean,
        calendarId: Long?,
        onUpdated: (suspend () -> Unit)? = null
    ) {
        viewModelScope.launch {
            settingsRepository.setCalendarSyncConfig(enabled, calendarId)
            onUpdated?.invoke()
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    class Factory(
        private val occasionRepository: OccasionRepository,
        private val settingsRepository: SettingsRepository,
        private val reminderRepository: ReminderRepository,
        private val alarmScheduler: ReminderAlarmScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalendarViewModel(
                occasionRepository = occasionRepository,
                settingsRepository = settingsRepository,
                reminderRepository = reminderRepository,
                alarmScheduler = alarmScheduler
            ) as T
        }
    }
}
