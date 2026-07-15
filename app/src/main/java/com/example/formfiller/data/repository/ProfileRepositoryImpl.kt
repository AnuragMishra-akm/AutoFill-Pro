package com.example.formfiller.data.repository

import com.example.formfiller.data.local.ProfileDao
import com.example.formfiller.data.local.ProfileEntity
import com.example.formfiller.domain.model.Profile
import com.example.formfiller.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val profileDao: ProfileDao
) : ProfileRepository {

    override fun getProfiles(): Flow<List<Profile>> {
        return profileDao.getAllProfiles().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveProfile(profile: Profile) {
        profileDao.insertProfile(ProfileEntity.fromDomain(profile))
    }

    override suspend fun deleteProfile(profileId: String) {
        profileDao.deleteProfile(profileId)
    }
}
