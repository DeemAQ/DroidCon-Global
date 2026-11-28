## 1. Project Overviews

### Scenario

You have been hired as the Lead Mobile Engineer for **DroidCon Global**, a major international tech conference. The organizers have a critical problem: the venue Wi-Fi is notoriously unreliable, yet thousands of attendees need access to the schedule, speaker details, and session updates in real-time.

### The Challenge

Your task is to build a robust, **Offline-First** cross-platform application using **Kotlin Multiplatform (KMP)**and **Compose Multiplatform**. You will be starting from a pre-configured scaffold that establishes the build pipeline and module structure.

### Learning Objectives

By completing this project, you will demonstrate the ability to:

- **Scale Architecture:** Work within a multi-module KMP environment separating UI and Business Logic.
- **Engineer Offline-First:** Implement a repository pattern using Room and Ktor to ensure data availability without internet.
- **Unify Ecosystems:** Build a shared UI with Compose Multiplatform that runs on both Android and iOS.

## 2. Project Steps: Starter Code & Codebase Analysis

### Step 1: Acquire the Starter Code

Clone the repository to your local machine. This repository contains the essential build configuration and module structure required to start development.

- **Repo Link:** [https://github.com/udacity/cd0638-Cross-Platform-Development-Android-project(opens in a new tab)](https://github.com/udacity/cd0638-Cross-Platform-Development-Android-project)

### Step 2: Open and Sync

1. Open **Android Studio**.
    
2. Select **Open** and navigate to the cloned directory.
    
3. Allow Gradle to **Sync**. This may take a few minutes as it downloads dependencies for both Android and Multiplatform targets.
    
    - _Troubleshooting:_ If the sync fails, check the "Build" tab. Common issues often relate to JDK version mismatches (ensure Gradle is using JDK 17) or missing Android SDK tools.

### Step 3: Analyze the Project Structure

The starter code follows a modern **Compose Multiplatform** architecture. Familiarize yourself with these key directories:

- **`composeApp/`**: The Shared UI & Platform Entries.
    - `src/commonMain/kotlin`: This is where your **UI code** (Composables, Screens, Navigation) lives.
    - `src/androidMain`: Android-specific UI configuration (e.g., `MainActivity`, `AndroidManifest`).
    - `src/iosMain`: iOS-specific entry point (`MainViewController.kt`).
- **`shared/`**: The Business Logic Layer.
    - `src/commonMain/kotlin`: This is where your **Domain & Data layers** live. You will find:
        - **Networking:** `HttpClientFactory.kt` (Ktor setup).
        - **Database:** `AppDatabase.kt` (Room setup) and DAOs.
        - **Repository:** `SessionRepository` and `SpeakerRepository` interfaces.
        - **DI:** Koin modules in `di/`.
- **`iosApp/`**: The iOS Client Wrapper.
    - `iosApp.swift`: The entry point for the iOS application.
    - `ContentView.swift`: The bridge that connects SwiftUI to your Compose `MainViewController`.
- **`gradle/libs.versions.toml`**: Dependency Management.
    - Open this file to see the pre-defined versions for libraries like **Ktor**, **Room**, **Koin**, and **Compose**.

### Step 4: Run the Android Scaffold

1. Select the **composeApp** configuration in the run menu.
2. Choose an Android Emulator (API 30+ recommended).
3. Click **Run**.
4. **Expectation:** You should see the basic DroidCon Splash screen or a simple "Hello" text. This confirms the Android toolchain is working.

### Step 5: Run the iOS Scaffold (OPTIONAL)

1. Select the **iosApp** configuration in the run menu.
2. Choose an iOS Simulator (e.g., iPhone 15).
3. Click **Run**.
4. **Expectation:** The iOS Simulator should launch and display the corresponding UI. This confirms the Xcode build phases and Kotlin-to-Objective-C framework linking are functioning correctly.

⚠️ **IMPORTANT COMPLIANCE NOTE FOR NON-MAC USERS:** Local execution of the iOS simulator requires a macOS environment with Xcode. If you are developing on Windows or Linux, you can skip running the iOS app locally.

However, iOS cross-platform compatibility is still a mandatory graduation requirement for this project.

If you do not have a Mac, your code must still be fully cross-platform compliant. This means you must ensure that absolutely no platform-specific elements—such as `android.*` imports, Android `Context`, or Java I/O libraries (`java.io.*`) leak into your `shared/commonMain` source directory. Your shared logic must remain pure Kotlin. Reviewers will test your codebase on a macOS environment; if platform-specific leaks prevent the project from compiling for iOS, the submission will not pass.

### Step 6: Review the TODOs

Search the project for `// TODO` comments. These markers highlight exactly where you need to inject:

- The API Endpoint URL in `Constants.kt`.
- The Database Schema definitions in `Session.kt` and `Speaker.kt` (add `@Entity` annotations).
- The Repository caching logic in `SessionRepositoryImpl.kt`.
- The UI adaptation logic in `SessionsMasterDetail.kt` (WindowSizeClasses).
- Background sync scheduling in `MyApplication.kt`.

🎨 **UI QUALITY & PRODUCTION STANDARDS:** When resolving the UI layout TODOs, submissions that are barebones or visually "non-functional" will not pass evaluation. Do not simply spit raw data into unformatted, default text views.

Your screens must be polished and built according to **established Android/Material Design principles and best practices**. Pay close attention to:

- **Spacing and Grid Boundaries:** Ensure cohesive padding and item margins so components aren't crowded against screen edges or each other.
- **Visual Hierarchy:** Use proper typographic sizing and text weights to differentiate headings, speaker roles, and descriptions.
- **Interactive Elements:** Use buttons, chips, or cards appropriately for clickable targets rather than forcing unformatted text components to drive the layout.

## Submission Instructions

1. **Repository:** Push your work to a public GitHub repository.
2. **README:** Update the README to include screenshots of your running application on both Android (Phone & Tablet) and iOS.