package com.example.carepal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.carepal.data.model.UserProfile
import com.example.carepal.data.repository.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    val currentUser: StateFlow<UserProfile?> = userRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch { userRepository.loadCurrentUser() }
    }

    fun login(email: String, password: String, onResult: (Result<UserProfile>) -> Unit) {
        viewModelScope.launch {
            onResult(userRepository.login(email, password))
        }
    }

    fun signUp(profile: UserProfile, password: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(userRepository.signUp(profile, password))
        }
    }

    fun logout() {
        userRepository.logout()
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            userRepository.updateProfile(profile)
        }
    }
}
