package com.azad.xchill.core.data.repository

import android.util.Log
import com.azad.xchill.core.data.storage.SecureStorage
import com.azad.xchill.core.domain.model.User
import com.azad.xchill.core.domain.repository.UserRepository
import com.azad.xchill.core.network.auth.AuthSource
import com.azad.xchill.core.network.db.RemoteDataSource
import com.azad.xchill.core.network.api.AuthApiService
import com.azad.xchill.core.network.model.LoginRequest
import com.azad.xchill.core.network.model.SignUpRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val authSource: AuthSource,
    private val remoteDataSource: RemoteDataSource,
    private val secureStorage: SecureStorage,
    private val authApiService: AuthApiService
) : UserRepository {

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: Flow<User?> = _currentUser.asStateFlow()

    init {
        _currentUser.value = secureStorage.getSavedUser()
    }

    override suspend fun loginWithEmail(email: String, password: String): Result<User> {
        return try {
            val response = authApiService.login(LoginRequest(email, password))
            Log.d("UserRepo", "Login response: $response")
            val user = User(
                userId = response.id.toString(),
                name = response.name,
                email = response.email,
                photo = response.profileImage ?: "",
                dob = response.dateOfBirth,
                phoneNumber = response.phone,
                coins = 100,
                subscription = "FREE",
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            secureStorage.saveUserSession(user)
          //  secureStorage.saveToken(response.token)
            _currentUser.value = user
            Result.success(user)
        } catch (e: Exception) {
            Log.d("UserRepo", "Login error: $e")
            e.stackTrace
            Result.failure(e)
        }
    }

    override suspend fun signUpWithEmail(
        id: String,
        name: String,
        dob: String,
        email: String,
        phoneNumber: String,
        password: String,
        profileImage: String?
    ): Result<User> {
        return try {
            val response = authApiService.signUp(
                SignUpRequest(
                    name = name,
                    phone = phoneNumber,
                    profileImage = profileImage,
                    dateOfBirth = dob,
                    gender = "MALE",
                    email = email,
                    password = password
                )
            )
            Log.d("UserRepo", "signUpWithEmail response: $response")
            val user = User(
                userId = response.data?.id.toString(),
                name = response.data?.name ?: " ",
                email = response.data?.email ?:" ",
                photo = response.data?.profileImage ?: "",
                dob = response.data?.dateOfBirth ?: "",
                phoneNumber = response.data?.phone ?: " ",
                coins = 100,
                subscription = "FREE",
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            secureStorage.saveUserSession(user)
          //  secureStorage.saveToken(response.token)
            _currentUser.value = user
            Result.success(user)
        } catch (e: Exception) {
            Log.d("UserRepo", "signUpWithEmail error: $e")
            e.stackTrace
            Result.failure(e)
        }
    }

    override suspend fun loginWithGoogle(idToken: String): Result<User> {
        // Implement mockup or delegate if needed, since main is retrofit email/pwd
        return Result.failure(Exception("Google login not implemented under Retrofit authentication"))
    }

    override suspend fun loginAnonymously(): Result<User> {
        return try {
            val user = User(
                userId = "guest_${System.currentTimeMillis()}",
                name = "Guest",
                email = "",
                photo = "",
                dob = "",
                phoneNumber = "",
                coins = 20,
                subscription = "FREE",
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            secureStorage.saveUserSession(user)
            _currentUser.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun forgotPassword(email: String): Result<Unit> {
        return Result.success(Unit) // Handled as successful mock action
    }

    override suspend fun logout() {
        secureStorage.clearSession()
        _currentUser.value = null
    }

    override suspend fun addCoins(amount: Int): Result<Unit> {
        val userVal = _currentUser.value ?: return Result.failure(Exception("Not logged in"))
        val updatedUser = userVal.copy(coins = userVal.coins + amount)
        secureStorage.saveUserSession(updatedUser)
        _currentUser.value = updatedUser
        return Result.success(Unit)
    }

    override suspend fun deductCoins(amount: Int): Result<Unit> {
        val userVal = _currentUser.value ?: return Result.failure(Exception("Not logged in"))
        if (userVal.coins < amount) return Result.failure(Exception("Insufficient coins"))
        val updatedUser = userVal.copy(coins = userVal.coins - amount)
        secureStorage.saveUserSession(updatedUser)
        _currentUser.value = updatedUser
        return Result.success(Unit)
    }

    override suspend fun updateSubscription(status: String): Result<Unit> {
        val userVal = _currentUser.value ?: return Result.failure(Exception("Not logged in"))
        val updatedUser = userVal.copy(subscription = status)
        secureStorage.saveUserSession(updatedUser)
        _currentUser.value = updatedUser
        return Result.success(Unit)
    }

    override suspend fun performDailyLoginReward(): Result<Int> {
        val userVal = _currentUser.value ?: return Result.failure(Exception("Not logged in"))
        val today = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        val lastClaimDay = userVal.lastLogin / (1000 * 60 * 60 * 24)
        return if (today > lastClaimDay) {
            val reward = 10
            val updatedUser = userVal.copy(
                coins = userVal.coins + reward,
                lastLogin = System.currentTimeMillis()
            )
            secureStorage.saveUserSession(updatedUser)
            _currentUser.value = updatedUser
            Result.success(reward)
        } else {
            Result.failure(Exception("Reward already claimed today"))
        }
    }
}
