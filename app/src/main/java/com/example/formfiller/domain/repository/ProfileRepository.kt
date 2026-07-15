package com.example.formfiller.domain.repository

import com.example.formfiller.domain.model.Profile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun getProfiles(): Flow<List<Profile>>
    suspend fun saveProfile(profile: Profile)
    suspend fun deleteProfile(profileId: String)
}
