package com.example.carepal.data.repository

import com.example.carepal.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

private const val USERS_COLLECTION = "users"

/**
 * Auth and user profile via Firebase Auth + Firestore.
 * Profile is stored at users/{uid}; password is only in Firebase Auth.
 */
class FirebaseAuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                firestore.collection(USERS_COLLECTION).document(user.uid).get()
                    .addOnSuccessListener { doc ->
                        _currentUser.value = doc.toUserProfile(user) ?: user.toMinimalProfile()
                    }
                    .addOnFailureListener { _currentUser.value = user.toMinimalProfile() }
            } else {
                _currentUser.value = null
            }
        }
    }

    fun getCurrentFirebaseUser(): FirebaseUser? = auth.currentUser

    suspend fun login(email: String, password: String): Result<UserProfile> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: throw Exception("Sign in failed")
        val profile = fetchProfile(user.uid) ?: user.toMinimalProfile()
        _currentUser.value = profile
        profile
    }.fold(
        onSuccess = { Result.success(it) },
        onFailure = { Result.failure(it) }
    )

    suspend fun signUp(profile: UserProfile, password: String): Result<Unit> = runCatching {
        val result = auth.createUserWithEmailAndPassword(profile.email.trim(), password).await()
        val user = result.user ?: throw Exception("Sign up failed")
        val firestoreProfile = profile.toFirestoreMap(user.uid)
        firestore.collection(USERS_COLLECTION).document(user.uid).set(firestoreProfile).await()
        _currentUser.value = profile.copy(uid = user.uid, passwordHash = "")
        Unit
    }.fold(
        onSuccess = { Result.success(it) },
        onFailure = { Result.failure(it) }
    )

    fun logout() {
        auth.signOut()
        _currentUser.value = null
    }

    suspend fun updateProfile(profile: UserProfile): Result<Unit> = runCatching {
        val uid = profile.uid ?: auth.currentUser?.uid ?: throw Exception("Not logged in")
        val map = profile.toFirestoreMap(uid)
        firestore.collection(USERS_COLLECTION).document(uid).set(map).await()
        if (_currentUser.value?.email == profile.email) _currentUser.value = profile
        Unit
    }.fold(
        onSuccess = { Result.success(it) },
        onFailure = { Result.failure(it) }
    )

    suspend fun loadCurrentUser() {
        val user = auth.currentUser ?: run {
            _currentUser.value = null
            return
        }
        val profile = fetchProfile(user.uid) ?: user.toMinimalProfile()
        _currentUser.value = profile
    }

    private suspend fun fetchProfile(uid: String): UserProfile? {
        val doc = firestore.collection(USERS_COLLECTION).document(uid).get().await()
        val user = auth.currentUser ?: return null
        return doc.toUserProfile(user)
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toUserProfile(firebaseUser: FirebaseUser): UserProfile? {
        if (!exists()) return null
        return UserProfile(
            uid = firebaseUser.uid,
            email = firebaseUser.email ?: getString("email") ?: return null,
            passwordHash = "",
            fullName = getString("fullName") ?: "",
            dateOfBirth = getString("dateOfBirth"),
            bloodType = getString("bloodType"),
            allergies = getString("allergies"),
            chronicConditions = getString("chronicConditions"),
            currentMedications = getString("currentMedications"),
            emergencyContactName = getString("emergencyContactName"),
            emergencyContactPhone = getString("emergencyContactPhone"),
            height = getString("height"),
            weight = getString("weight")
        )
    }

    private fun FirebaseUser.toMinimalProfile(): UserProfile = UserProfile(
        uid = uid,
        email = email ?: "",
        passwordHash = "",
        fullName = displayName?.takeIf { it.isNotBlank() } ?: email?.substringBefore("@") ?: "User"
    )

    private fun UserProfile.toFirestoreMap(uid: String): Map<String, Any?> = mapOf(
        "email" to email,
        "fullName" to fullName,
        "dateOfBirth" to dateOfBirth,
        "bloodType" to bloodType,
        "allergies" to allergies,
        "chronicConditions" to chronicConditions,
        "currentMedications" to currentMedications,
        "emergencyContactName" to emergencyContactName,
        "emergencyContactPhone" to emergencyContactPhone,
        "height" to height,
        "weight" to weight
    )
}
