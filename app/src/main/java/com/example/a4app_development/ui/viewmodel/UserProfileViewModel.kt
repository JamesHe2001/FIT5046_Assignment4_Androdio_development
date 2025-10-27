package com.example.a4app_development.ui.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.a4app_development.data.local.entity.UserProfile
import com.example.a4app_development.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


class UserProfileViewModel(
    app: Application
) : AndroidViewModel(app) {

    private val repository = UserRepository(app)

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile

    val displayName: StateFlow<String> = flow {
        val user = FirebaseAuth.getInstance().currentUser
        emit(user?.displayName ?: user?.email?.substringBefore("@") ?: "Anonymous")
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    init {
        viewModelScope.launch {
            repository.profileFlow.collect {
                _profile.value = it
            }
        }
    }

    fun saveProfile(profile: UserProfile) = viewModelScope.launch(Dispatchers.IO) {
        repository.saveLocal(profile)
    }

    fun updateProfile(updated: UserProfile) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateLocal(updated)
    }

    fun updateBasicInfo(gender: String, dob: String) = viewModelScope.launch(Dispatchers.IO) {
        val uid = profile.value?.uid ?: return@launch
        repository.updateBasicInfo(uid, gender, dob)
    }

    fun updateBodyData(heightCm: Int, weightKg: Int) = viewModelScope.launch(Dispatchers.IO) {
        val uid = profile.value?.uid ?: return@launch
        repository.updateBodyData(uid, heightCm, weightKg)
    }

    fun updateGoal(steps: Int, calories: Int, weight: Int) = viewModelScope.launch(Dispatchers.IO) {
        val uid = profile.value?.uid ?: return@launch
        repository.updateGoal(uid, steps, calories, weight)
    }

    fun clearUser() = viewModelScope.launch(Dispatchers.IO) {
        repository.clear()
        _profile.value = null
    }

    fun updateFitnessTime(minutes: Int) = viewModelScope.launch(Dispatchers.IO) {
        val uid = profile.value?.uid ?: return@launch
        repository.updateFitnessTime(uid, minutes)
    }

    fun updateAvatar(uri: String) = viewModelScope.launch(Dispatchers.IO) {
        val uid = profile.value?.uid ?: return@launch
        repository.updateAvatar(uid, uri)
    }

    fun refreshProfile() = viewModelScope.launch(Dispatchers.IO) {
        _profile.value = repository.refresh()
    }

    companion object {
        fun factory(app: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UserProfileViewModel(app) as T
                }
            }
    }
}