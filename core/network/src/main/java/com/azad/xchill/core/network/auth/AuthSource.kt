package com.azad.xchill.core.network.auth

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthSource {
    val currentUserFlow: Flow<FirebaseUser?>
    val currentUserId: String?
    val isUserLoggedIn: Boolean
    suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser>
    suspend fun signUpWithEmail(name: String, email: String, password: String): Result<FirebaseUser>
    suspend fun loginWithGoogle(idToken: String): Result<FirebaseUser>
    suspend fun loginAnonymously(): Result<FirebaseUser>
    suspend fun forgotPassword(email: String): Result<Unit>
    suspend fun logout()
    suspend fun getFirebaseToken(): Result<String?>
}
