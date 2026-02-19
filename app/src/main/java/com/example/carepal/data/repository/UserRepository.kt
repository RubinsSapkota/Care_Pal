package com.example.carepal.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.carepal.data.database.MedicationDatabase
import com.example.carepal.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.security.MessageDigest

private const val PREFS_AUTH = "carepal_auth"
private const val KEY_LOGGED_IN_EMAIL = "logged_in_email"

class UserRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
    private val db = MedicationDatabase.getInstance(context)
    private val userDao = db.userProfileDao()

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    suspend fun loadCurrentUser() = withContext(Dispatchers.IO) {
        val email = prefs.getString(KEY_LOGGED_IN_EMAIL, null) ?: return@withContext
        val user = userDao.getByEmail(email)
        _currentUser.value = user
    }

    fun isLoggedIn(): Boolean = prefs.getString(KEY_LOGGED_IN_EMAIL, null) != null

    suspend fun signUp(profile: UserProfile, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        val existing = userDao.getByEmail(profile.email)
        if (existing != null) return@withContext Result.failure(Exception("An account with this email already exists."))
        val hash = hashPassword(password)
        userDao.insert(profile.copy(passwordHash = hash))
        prefs.edit().putString(KEY_LOGGED_IN_EMAIL, profile.email).apply()
        _currentUser.value = profile.copy(passwordHash = hash)
        Result.success(Unit)
    }

    suspend fun login(email: String, password: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        val user = userDao.getByEmail(email.trim())
            ?: return@withContext Result.failure(Exception("No account found with this email."))
        val hash = hashPassword(password)
        if (user.passwordHash != hash) return@withContext Result.failure(Exception("Incorrect password."))
        prefs.edit().putString(KEY_LOGGED_IN_EMAIL, user.email).apply()
        _currentUser.value = user
        Result.success(user)
    }

    fun logout() {
        prefs.edit().remove(KEY_LOGGED_IN_EMAIL).apply()
        _currentUser.value = null
    }

    suspend fun refreshCurrentUser() = withContext(Dispatchers.IO) {
        loadCurrentUser()
    }

    suspend fun updateProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        userDao.insert(profile)
        if (_currentUser.value?.email == profile.email) _currentUser.value = profile
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
