package com.azad.xchill.core.data.storage

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureStorage @Inject constructor(
    @ApplicationContext context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_nanoplay_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveToken(token: String) {
        sharedPreferences.edit().putString("auth_token", token).apply()
    }

    fun getToken(): String? {
        return sharedPreferences.getString("auth_token", null)
    }

    fun clearToken() {
        sharedPreferences.edit().remove("auth_token").apply()
    }

    fun saveUserSession(userId: String, name: String, email: String) {
        sharedPreferences.edit()
            .putString("user_id", userId)
            .putString("user_name", name)
            .putString("user_email", email)
            .apply()
    }

    fun saveUserSession(user: com.azad.xchill.core.domain.model.User) {
        sharedPreferences.edit()
            .putString("user_id", user.userId)
            .putString("user_name", user.name)
            .putString("user_email", user.email)
            .putString("user_photo", user.photo)
            .putString("user_dob", user.dob)
            .putString("user_phone", user.phoneNumber)
            .putInt("user_coins", user.coins)
            .putString("user_subscription", user.subscription)
            .apply()
    }

    fun getSavedUser(): com.azad.xchill.core.domain.model.User? {
        val userId = sharedPreferences.getString("user_id", null) ?: return null
        return com.azad.xchill.core.domain.model.User(
            userId = userId,
            name = sharedPreferences.getString("user_name", "") ?: "",
            email = sharedPreferences.getString("user_email", "") ?: "",
            photo = sharedPreferences.getString("user_photo", "") ?: "",
            dob = sharedPreferences.getString("user_dob", "") ?: "",
            phoneNumber = sharedPreferences.getString("user_phone", "") ?: "",
            coins = sharedPreferences.getInt("user_coins", 0),
            subscription = sharedPreferences.getString("user_subscription", "FREE") ?: "FREE"
        )
    }

    fun getSavedUserId(): String? {
        return sharedPreferences.getString("user_id", null)
    }

    fun clearSession() {
        sharedPreferences.edit()
            .remove("auth_token")
            .remove("user_id")
            .remove("user_name")
            .remove("user_email")
            .remove("user_photo")
            .remove("user_dob")
            .remove("user_phone")
            .remove("user_coins")
            .remove("user_subscription")
            .apply()
    }
}
