package com.nura.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nura.calendar.ui.calendar.CalendarMainScreen
import com.nura.calendar.ui.calendar.CalendarViewModel
import com.nura.calendar.ui.theme.NuraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val app = application as NuraApplication

        setContent {
            val calendarViewModel: CalendarViewModel = viewModel(
                factory = CalendarViewModel.Factory(
                    occasionRepository = app.occasionRepository,
                    settingsRepository = app.settingsRepository
                )
            )
            val uiState by calendarViewModel.uiState.collectAsStateWithLifecycle()

            NuraTheme(
                language = uiState.settings.language,
                themeMode = uiState.settings.themeMode
            ) {
                CalendarMainScreen(
                    uiState = uiState,
                    buildMonthGrid = { ym ->
                        calendarViewModel.buildMonthGrid(
                            yearMonth = ym,
                            today = uiState.today,
                            selectedDate = uiState.selectedDate
                        )
                    },
                    onSelectDate = calendarViewModel::selectDate,
                    onMonthChanged = calendarViewModel::onMonthChanged,
                    onGoToToday = calendarViewModel::goToToday,
                    onToggleLanguage = calendarViewModel::toggleLanguage,
                    onSetThemeMode = calendarViewModel::setThemeMode
                )
            }
        }
    }
}
