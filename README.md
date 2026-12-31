This is a Kotlin Multiplatform POC with Android and iOS Compose clients, shared domain/API contract types, and a Ktor server. The Ktor server also renders a responsive Kotlin HTML page for browser use.

* [/app/androidApp](./app/androidApp) and [/app/iosApp](./app/iosApp/iosApp) contain the native app entry points.

* [/app/shared](./app/shared/src) holds the Compose UI and API client shared by the native apps. Platform-specific HTTP clients and API base URLs live in `androidMain` and `iosMain`.

* [/app/webApp](./app/webApp) remains as a separate Kotlin/Wasm web client POC.

* [/core](./core/src) contains shared domain models and API contract types.

* [/server](./server/src/main/kotlin) contains Ktor routes, the Kotlin HTML page, Exposed persistence, and the SQLite database.

### Running the apps

Use JDK 21 and run the commands from the repository root. The Gradle wrapper downloads the configured Gradle version the first time it runs.

To start the Ktor server and its browser UI together, run:

```bash
./gradlew :server:run
```

Open `http://localhost:8081/` for the responsive HTML pick queue. Confirming a pick submits a form to Ktor and updates SQLite. The API listens on port `8081` by default (`PORT` can override it). Use `http://localhost:8081/health` for a health check and `http://localhost:8081/api/picks` to view the JSON API. The tracked database is `server/warehouse.db`; a fresh database is seeded with three demo tasks on first startup.

The original WebAssembly client is still available separately. Start the server above, then run this in another terminal:

```bash
./gradlew :app:webApp:wasmJsBrowserDevelopmentRun
```

Use the localhost URL printed by Gradle (typically `http://localhost:8080`).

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
  - The server uses the tracked `server/warehouse.db` file and seeds three demo tasks if the table is empty.
  - Set `WAREHOUSE_DB` to use a different SQLite database file.
  - `GET /api/picks` reads persisted tasks; `POST /api/picks/{id}/complete` accepts `{"associate":"Alex"}` and marks a task picked.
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
