plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ktor) apply false
}

// Keep Kotlin/JS and Kotlin/Wasm package-manager lockfiles in ignored build output.
org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootExtension.get(rootProject)
    .lockFileDirectoryProperty.set(layout.buildDirectory.dir("kotlin-js-store/js"))
org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnRootExtension.get(rootProject)
    .lockFileDirectoryProperty.set(layout.buildDirectory.dir("kotlin-js-store/wasm"))
