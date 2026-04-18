package com.velocitytimer.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.velocitytimer.app.VelocityTimerApp
import com.velocitytimer.app.data.model.Profile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as VelocityTimerApp).profileRepository

    val profile: StateFlow<Profile?> = repo.getProfileFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    fun createProfile(username: String, avatar: String) {
        viewModelScope.launch {
            repo.saveProfile(
                Profile(
                    id       = UUID.randomUUID().toString(),
                    username = username.trim().ifBlank { "Cuber" },
                    avatar   = avatar
                )
            )
        }
    }

    fun deleteProfile() {
        viewModelScope.launch { repo.clearProfile() }
    }
}
