package org.example.project

interface Platform {
    val name: String
    val greeting: String
    val apiBaseUrl: String
}

expect fun getPlatform(): Platform
