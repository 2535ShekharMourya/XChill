package com.azad.xchill.core.data.repository

import com.azad.xchill.core.data.storage.SecureStorage
import com.azad.xchill.core.domain.model.User
import com.azad.xchill.core.domain.repository.UserRepository
import com.azad.xchill.core.network.auth.AuthSource
import com.azad.xchill.core.network.db.RemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val authSource: AuthSource,
    private val remoteDataSource: RemoteDataSource,
    private val secureStorage: SecureStorage
) : UserRepository {

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override val currentUser: Flow<User?> = authSource.currentUserFlow.flatMapLatest { firebaseUser ->
        if (firebaseUser == null) {
            flowOf(null)
        } else {
            flow {
                // Try fetching profile from remote source
                val profile = remoteDataSource.fetchUserProfile(firebaseUser.uid)
                if (profile != null) {
                    emit(profile)
                } else {
                    // Create default profile if not exists
                    val defaultUser = User(
                        userId = firebaseUser.uid,
                        name = firebaseUser.displayName ?: "User",
                        email = firebaseUser.email ?: "",
                        coins = 100, // starting gift coins
                        subscription = "FREE",
                        createdAt = System.currentTimeMillis(),
                        lastLogin = System.currentTimeMillis()
                    )
                    remoteDataSource.saveUserProfile(defaultUser)
                    emit(defaultUser)
                }
            }
        }
    }

    override suspend fun loginWithEmail(email: String, password: String): Result<User> {
        return authSource.loginWithEmail(email, password).mapCatching { firebaseUser ->
            val user = remoteDataSource.fetchUserProfile(firebaseUser.uid) ?: User(
                userId = firebaseUser.uid,
                name = firebaseUser.displayName ?: "User",
                email = firebaseUser.email ?: email,
                createdAt = System.currentTimeMillis()
            )
            secureStorage.saveUserSession(user.userId, user.name, user.email)
            authSource.getFirebaseToken().getOrNull()?.let { secureStorage.saveToken(it) }
            user
        }
    }

    override suspend fun signUpWithEmail(name: String, email: String, password: String): Result<User> {
        return authSource.signUpWithEmail(name, email, password).mapCatching { firebaseUser ->
            val user = User(
                userId = firebaseUser.uid,
                name = name,
                email = email,
                coins = 100,
                subscription = "FREE",
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            remoteDataSource.saveUserProfile(user)
            secureStorage.saveUserSession(user.userId, user.name, user.email)
            authSource.getFirebaseToken().getOrNull()?.let { secureStorage.saveToken(it) }
            user
        }
    }

    override suspend fun loginWithGoogle(idToken: String): Result<User> {
        return authSource.loginWithGoogle(idToken).mapCatching { firebaseUser ->
            val user = remoteDataSource.fetchUserProfile(firebaseUser.uid) ?: User(
                userId = firebaseUser.uid,
                name = firebaseUser.displayName ?: "User",
                email = firebaseUser.email ?: "",
                coins = 100,
                subscription = "FREE",
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            remoteDataSource.saveUserProfile(user)
            secureStorage.saveUserSession(user.userId, user.name, user.email)
            authSource.getFirebaseToken().getOrNull()?.let { secureStorage.saveToken(it) }
            user
        }
    }

    override suspend fun loginAnonymously(): Result<User> {
        return authSource.loginAnonymously().mapCatching { firebaseUser ->
            val user = User(
                userId = firebaseUser.uid,
                name = "Guest",
                email = "",
                coins = 20,
                subscription = "FREE",
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            remoteDataSource.saveUserProfile(user)
            secureStorage.saveUserSession(user.userId, user.name, user.email)
            user
        }
    }

    override suspend fun forgotPassword(email: String): Result<Unit> {
        return authSource.forgotPassword(email)
    }

    override suspend fun logout() {
        authSource.logout()
        secureStorage.clearSession()
    }

    override suspend fun addCoins(amount: Int): Result<Unit> {
        val uid = authSource.currentUserId ?: return Result.failure(Exception("Not logged in"))
        return try {
            val currentProfile = remoteDataSource.fetchUserProfile(uid)
            if (currentProfile != null) {
                val newBalance = currentProfile.coins + amount
                remoteDataSource.updateUserCoins(uid, newBalance)
            } else {
                Result.failure(Exception("User profile not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deductCoins(amount: Int): Result<Unit> {
        val uid = authSource.currentUserId ?: return Result.failure(Exception("Not logged in"))
        return try {
            val currentProfile = remoteDataSource.fetchUserProfile(uid)
            if (currentProfile != null) {
                if (currentProfile.coins >= amount) {
                    val newBalance = currentProfile.coins - amount
                    remoteDataSource.updateUserCoins(uid, newBalance)
                } else {
                    Result.failure(Exception("Insufficient coins"))
                }
            } else {
                Result.failure(Exception("User profile not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateSubscription(status: String): Result<Unit> {
        val uid = authSource.currentUserId ?: return Result.failure(Exception("Not logged in"))
        return remoteDataSource.updateUserSubscription(uid, status)
    }

    override suspend fun performDailyLoginReward(): Result<Int> {
        val uid = authSource.currentUserId ?: return Result.failure(Exception("Not logged in"))
        return try {
            val profile = remoteDataSource.fetchUserProfile(uid) ?: return Result.failure(Exception("Profile not found"))
            val today = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
            val lastClaimDay = profile.lastLogin / (1000 * 60 * 60 * 24)
            if (today > lastClaimDay) {
                // Claim daily login reward (10 coins)
                val reward = 10
                val newCoins = profile.coins + reward
                remoteDataSource.updateUserCoins(uid, newCoins)
                // Update last login
                remoteDataSource.saveUserProfile(profile.copy(lastLogin = System.currentTimeMillis(), coins = newCoins))
                Result.success(reward)
            } else {
                Result.failure(Exception("Reward already claimed today"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
