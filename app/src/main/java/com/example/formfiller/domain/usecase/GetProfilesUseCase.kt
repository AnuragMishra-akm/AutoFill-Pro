package com.example.formfiller.domain.usecase

import com.example.formfiller.domain.model.Profile
import com.example.formfiller.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfilesUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    operator fun invoke(): Flow<List<Profile>> = repository.getProfiles()
}
