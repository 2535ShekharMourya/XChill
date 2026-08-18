package com.azad.xchill.core.domain.repository

import com.azad.xchill.core.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    val currentUser: Flow<User?>
    suspend fun loginWithEmail(email: String, password: String): Result<User>
    suspend fun signUpWithEmail(
        id: String,
        name: String,
        dob: String,
        email: String,
        phoneNumber: String,
        password: String,
        profileImage: String?
    ): Result<User>
    suspend fun loginWithGoogle(idToken: String): Result<User>
    suspend fun loginAnonymously(): Result<User>
    suspend fun forgotPassword(email: String): Result<Unit>
    suspend fun logout()
    suspend fun addCoins(amount: Int): Result<Unit>
    suspend fun deductCoins(amount: Int): Result<Unit>
    suspend fun updateSubscription(status: String): Result<Unit>
    suspend fun performDailyLoginReward(): Result<Int>
}
