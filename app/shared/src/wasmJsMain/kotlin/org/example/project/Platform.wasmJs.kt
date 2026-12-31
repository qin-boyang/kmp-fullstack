package org.example.project

class WasmPlatform: Platform {
    override val name: String = "Web with Kotlin/Wasm"
    override val greeting: String = "Hello from WebAssembly"
    override val apiBaseUrl: String = "http://localhost:8081"
}

actual fun getPlatform(): Platform = WasmPlatform()
