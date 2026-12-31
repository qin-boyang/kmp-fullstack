package org.example.project

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
    override val greeting: String = "Hello from Android"
    override val apiBaseUrl: String = "http://10.0.2.2:8081"
}

actual fun getPlatform(): Platform = AndroidPlatform()
