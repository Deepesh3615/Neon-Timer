package com.velocitytimer.app.data.repository

import com.velocitytimer.app.data.db.ProfileDao
import com.velocitytimer.app.data.model.Profile
import kotlinx.coroutines.flow.Flow

class ProfileRepository(private val dao: ProfileDao) {

    fun getProfileFlow(): Flow<Profile?> = dao.getProfileFlow()

    suspend fun getProfile(): Profile? = dao.getProfile()

    suspend fun saveProfile(profile: Profile) = dao.insert(profile)

    suspend fun clearProfile() = dao.clearAll()
}
