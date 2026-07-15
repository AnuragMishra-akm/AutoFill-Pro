package com.example.formfiller.domain.usecase

import com.example.formfiller.domain.model.Profile
import com.example.formfiller.domain.repository.ProfileRepository
import javax.inject.Inject

class SaveProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(profile: Profile) = repository.saveProfile(profile)
}
