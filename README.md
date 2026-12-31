This is a Kotlin Multiplatform project targeting Android, iOS, Web, Server.

* [/app/iosApp](./app/iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/app/shared](./app/shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./app/shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./app/shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./app/shared/src/jvmMain/kotlin)
    folder is the appropriate location.

* [/core](./core/src) is for the code that will be shared between all targets in the project.
  The most important subfolder is [commonMain](./core/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/server](./server/src/main/kotlin) is for the Ktor server application.

### Running the apps

Use JDK 21 and run the commands from the repository root. The Gradle wrapper downloads the configured Gradle version the first time it runs.

To start the web app locally, run:

```bash
./gradlew :app:webApp:wasmJsBrowserDevelopmentRun
```

Gradle starts the web development server and opens the app in your browser. If it does not open automatically, use the localhost URL printed in the Gradle output (typically `http://localhost:8080`). Leave this command running while you test; stop it with `Ctrl+C`.

The UI fetches the pick queue from Ktor and saves confirmations to SQLite. Start the API in another terminal from the repository root:

```bash
./gradlew :server:run
```

The API listens at `http://localhost:8081` by default (`PORT` can override it). Open `http://localhost:8081/` for a simple health check; it should respond with `Vision warehouse API · try GET /api/picks`. Open `http://localhost:8081/api/picks` to verify the API is returning the seeded pick tasks as JSON. Start both commands to use the connected UI; the API creates `warehouse.db` and seeds three tasks on first startup.

### Run the Android app

Install Android Studio with the Android SDK and create or start an emulator. You can also connect an Android device with USB debugging enabled. Use JDK 21 for Gradle. From the repository root, install and launch the debug app with:

```bash
./gradlew :app:androidApp:installDebug
```

Start the Ktor API first with `./gradlew :server:run`; leave it running. Gradle builds the debug APK and installs it on the running emulator or connected device. The app is named **kmp-fullstack** in the launcher. The Android emulator connects to the host API through `10.0.2.2:8081`. On Android 17 (API 37), allow the app’s **Nearby devices** prompt at first launch so it can connect to the local Ktor server. To start the app directly from the terminal, run:

```bash
adb shell am start -n org.example.project/.MainActivity
```

If more than one device is connected, run `adb devices` and set `ANDROID_SERIAL` to choose one before installing or launching. In Android Studio, you can instead open the project, wait for Gradle sync, select the `androidApp` run configuration, and press **Run**.

Other app commands:

- Android APK build only: `./gradlew :app:androidApp:assembleDebug`
- Server: `./gradlew :server:run`
  - The server creates `warehouse.db` in its working directory and seeds three demo pick tasks on first startup.
  - Set `WAREHOUSE_DB` to use a different SQLite database file.
  - `GET /api/picks` reads persisted tasks; `POST /api/picks/{id}/complete` accepts `{"associate":"Alex"}` and marks a task picked.
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :app:shared:testAndroidHostTest`
- Server tests: `./gradlew :server:test`
- Web tests:
  - Wasm target: `./gradlew :app:shared:wasmJsTest`
  - JS target: `./gradlew :app:shared:jsTest`
- iOS tests: `./gradlew :app:shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).
