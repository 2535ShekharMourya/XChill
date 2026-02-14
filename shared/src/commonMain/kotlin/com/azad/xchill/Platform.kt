package com.azad.xchill

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform