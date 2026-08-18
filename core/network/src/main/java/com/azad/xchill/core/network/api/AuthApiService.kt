package com.azad.xchill.core.network.api

import com.azad.xchill.core.network.model.ApiResponse
import com.azad.xchill.core.network.model.AuthResponse
import com.azad.xchill.core.network.model.LoginRequest
import com.azad.xchill.core.network.model.SignUpRequest
import com.azad.xchill.core.network.model.UserResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/signup")
    suspend fun signUp(
        @Body request: SignUpRequest
    ): ApiResponse<UserResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): UserResponse
}
