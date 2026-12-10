package com.nura.calendar

import android.app.Application
import com.nura.calendar.data.occasions.OccasionRepository
import com.nura.calendar.data.settings.SettingsRepository

class NuraApplication : Application() {

    lateinit var occasionRepository: OccasionRepository
        private set

    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        occasionRepository = OccasionRepository(this)
        settingsRepository = SettingsRepository(this)
    }
}
