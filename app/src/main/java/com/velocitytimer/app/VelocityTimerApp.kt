package com.velocitytimer.app

import android.app.Application
import com.velocitytimer.app.data.db.AppDatabase
import com.velocitytimer.app.data.repository.ProfileRepository
import com.velocitytimer.app.data.repository.SettingsRepository
import com.velocitytimer.app.data.repository.SolveRepository

class VelocityTimerApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val solveRepository by lazy { SolveRepository(database.solveDao()) }
    val profileRepository by lazy { ProfileRepository(database.profileDao()) }
    val settingsRepository by lazy { SettingsRepository(this) }
}
