package org.example.project

import web.navigator.navigator

class JsPlatform: Platform {
    private val userAgent = navigator.userAgent
    private val browserList = listOf("Chrome", "Firefox", "Safari", "Edge")

    override val name: String = userAgent.findAnyOf(browserList, ignoreCase = true)
            ?.let { (startIndex) -> userAgent.substring(startIndex).substringBefore(" ") }
            ?: "Unknown"
    override val greeting: String = "Hello from web ($name)"
    override val apiBaseUrl: String = "http://localhost:8081"
}

actual fun getPlatform(): Platform = JsPlatform()
