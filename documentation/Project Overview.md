DroidCon Global Companion App

**Goal:** Build a professional-grade, cross-platform mobile application using Kotlin Multiplatform (KMP) that runs seamlessly on both Android and iOS from a single unified codebase.

**What You Will Do:**

- **Set Up & Analyze:** Configure your KMP development environment and explore the provided starter repository to understand the project structure.
- **Implement Core Logic:** Write shared business logic in a `shared` module, including networking with Ktor and a local database with Room.
- **Build Adaptive UI:** Create a responsive user interface using Jetpack Compose that automatically adapts to both phone and tablet screen sizes.
- **Enable Offline Access:** Engineer an offline-first data repository that ensures the app works reliably without an internet connection.
- **Sync & Verify:** Integrate background data synchronization using WorkManager and verify that your shared logic correctly powers a native iOS application.

**Scenario**:

You have been hired as the Lead Mobile Engineer for DroidCon Global, a major international tech conference. The organizers have a critical problem: the venue Wi-Fi is notoriously unreliable, yet thousands of attendees need access to the schedule, speaker details, and session updates in real-time.

**The Challenge**:

Your task is to build a robust, Offline-First cross-platform application using Kotlin Multiplatform (KMP) and Compose Multiplatform. You will be starting from a pre-configured scaffold that establishes the build pipeline and module structure.

**Learning Objectives**:

By completing this project, you will demonstrate the ability to:

- **Scale Architecture:** Work within a multi-module KMP environment separating UI and Business Logic.
- **Engineer Offline-First:** Implement a repository pattern using Room and Ktor to ensure data availability without internet.
- **Unify Ecosystems:** Build a shared UI with Compose Multiplatform that runs on both Android and iOS.