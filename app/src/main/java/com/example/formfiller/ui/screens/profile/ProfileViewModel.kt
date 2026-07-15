package com.example.formfiller.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.formfiller.domain.model.Profile
import com.example.formfiller.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _profiles = MutableStateFlow<List<Profile>>(emptyList())
    val profiles: StateFlow<List<Profile>> = _profiles.asStateFlow()

    private val _currentProfile = MutableStateFlow<Profile?>(null)
    val currentProfile: StateFlow<Profile?> = _currentProfile.asStateFlow()

    init {
        loadProfiles()
    }

    private fun loadProfiles() {
        viewModelScope.launch {
            repository.getProfiles().collect {
                _profiles.value = it
            }
        }
    }

    fun selectProfile(profileId: String?) {
        if (profileId == null) {
            _currentProfile.value = Profile()
        } else {
            _currentProfile.value = _profiles.value.find { it.id == profileId }
        }
    }

    fun updateProfile(profile: Profile) {
        _currentProfile.value = profile
    }

    fun saveProfile() {
        val profile = _currentProfile.value ?: return
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    fun deleteProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
        }
    }

    fun addCustomField() {
        val current = _currentProfile.value ?: return
        val newList = current.customFields + com.example.formfiller.domain.model.CustomField("", "")
        _currentProfile.value = current.copy(customFields = newList)
    }

    fun updateCustomField(index: Int, label: String, value: String) {
        val current = _currentProfile.value ?: return
        val newList = current.customFields.toMutableList()
        if (index in newList.indices) {
            newList[index] = com.example.formfiller.domain.model.CustomField(label, value)
            _currentProfile.value = current.copy(customFields = newList)
        }
    }

    fun removeCustomField(index: Int) {
        val current = _currentProfile.value ?: return
        val newList = current.customFields.toMutableList()
        if (index in newList.indices) {
            newList.removeAt(index)
            _currentProfile.value = current.copy(customFields = newList)
        }
    }
}
