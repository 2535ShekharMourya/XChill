package com.azad.xchill.core.domain.model

data class User(
    val userId: String = "",
    val name: String = "",
    val photo: String = "",
    val email: String = "",
    val dob: String = "",
    val phoneNumber: String = "",
    val coins: Int = 0,
    val subscription: String = "FREE",
    val country: String = "",
    val language: String = "",
    val createdAt: Long = 0,
    val lastLogin: Long = 0
)
