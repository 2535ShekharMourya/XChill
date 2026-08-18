package com.azad.xchill.core.network.api

import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody
import org.json.JSONObject

class MockInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url().toString()

        if (url.contains("api/auth/signup") || url.contains("api/auth/login")) {
            val responseString = when {
                url.contains("api/auth/signup") -> {
                    // Simulating a successful signup response
                    try {
                        val buffer = okio.Buffer()
                        request.body()?.writeTo(buffer)
                        val requestJson = JSONObject(buffer.readUtf8())
                        val id = requestJson.optString("id", "user_123")
                        val name = requestJson.optString("name", "User")
                        val dob = requestJson.optString("dob", "2000-01-01")
                        val email = requestJson.optString("email", "")
                        val phoneNumber = requestJson.optString("phoneNumber", "")
                        val profileImage = requestJson.optString("profileImage", "")

                        JSONObject().apply {
                            put("token", "mock_jwt_token_signup_${System.currentTimeMillis()}")
                            put("user", JSONObject().apply {
                                put("id", id)
                                put("name", name)
                                put("dob", dob)
                                put("email", email)
                                put("phoneNumber", phoneNumber)
                                put("profileImage", profileImage)
                            })
                        }.toString()
                    } catch (e: Exception) {
                        // Fallback response in case of reading error
                        JSONObject().apply {
                            put("token", "mock_jwt_token_signup")
                            put("user", JSONObject().apply {
                                put("id", "user_123")
                                put("name", "Registered User")
                                put("dob", "2000-01-01")
                                put("email", "registered@example.com")
                                put("phoneNumber", "+1234567890")
                                put("profileImage", "")
                            })
                        }.toString()
                    }
                }
                url.contains("api/auth/login") -> {
                    // Simulating a successful login response
                    try {
                        val buffer = okio.Buffer()
                        request.body()?.writeTo(buffer)
                        val requestJson = JSONObject(buffer.readUtf8())
                        val email = requestJson.optString("email", "")

                        JSONObject().apply {
                            put("token", "mock_jwt_token_login_${System.currentTimeMillis()}")
                            put("user", JSONObject().apply {
                                put("id", "user_${email.hashCode()}")
                                put("name", email.substringBefore("@").replaceFirstChar { it.uppercase() })
                                put("dob", "1998-05-15")
                                put("email", email)
                                put("phoneNumber", "+18005550199")
                                put("profileImage", "")
                            })
                        }.toString()
                    } catch (e: Exception) {
                        JSONObject().apply {
                            put("token", "mock_jwt_token_login")
                            put("user", JSONObject().apply {
                                put("id", "user_456")
                                put("name", "Logged In User")
                                put("dob", "1995-12-25")
                                put("email", "user@example.com")
                                put("phoneNumber", "+18005550199")
                                put("profileImage", "")
                            })
                        }.toString()
                    }
                }
                else -> ""
            }

            val mediaType = MediaType.parse("application/json")
            val responseBody = ResponseBody.create(mediaType, responseString)

            return Response.Builder()
                .code(200)
                .message("OK")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(responseBody)
                .addHeader("content-type", "application/json")
                .build()
        }

        return chain.proceed(request)
    }
}
