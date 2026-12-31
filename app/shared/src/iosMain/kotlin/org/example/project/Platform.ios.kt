package org.example.project

import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
    override val greeting: String = "Hello from iOS"
    override val apiBaseUrl: String = "http://localhost:8081"
}

actual fun getPlatform(): Platform = IOSPlatform()
