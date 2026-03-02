package com.example.carepal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.carepal.data.model.UserProfile
import com.example.carepal.data.repository.FirebaseAuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val firebaseAuthRepository = FirebaseAuthRepository()

    val currentUser: StateFlow<UserProfile?> = firebaseAuthRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch { firebaseAuthRepository.loadCurrentUser() }
    }

    fun login(email: String, password: String, onResult: (Result<UserProfile>) -> Unit) {
        viewModelScope.launch {
            onResult(firebaseAuthRepository.login(email, password))
        }
    }

    fun signUp(profile: UserProfile, password: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(firebaseAuthRepository.signUp(profile, password))
        }
    }

    fun logout() {
        firebaseAuthRepository.logout()
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            firebaseAuthRepository.updateProfile(profile)
        }
    }
}
