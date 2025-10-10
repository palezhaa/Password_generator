package org.example.password_manager

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform