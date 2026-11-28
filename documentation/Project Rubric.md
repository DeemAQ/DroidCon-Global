Use this project rubric to understand and assess the project criteria.

## Section 1: Setup & Architecture

|Criteria|Submission Requirements|
|---|---|
|Architect a multi-module KMP application separating shared UI and business logic.|composeApp/src/commonMain contains UI code with @Composable functions<br><br>- shared/src/commonMain contains business logic (repositories, use cases) and data layer (database, networking)<br>- shared/src/commonMain contains no platform-specific imports (android.*, UIKit, java.io.*) in Kotlin files \|<br><br>**Specific Checks:**<br><br>* Verify composeApp has commonMain, androidMain, and iosMain.<br><br>* Verify shared has commonMain, androidMain, and iosMain.<br><br>* Check for @Composable annotations in shared/src/commonMain (should be none).<br><br>**Common Failure: Platform Leaks:**<br><br>Check the imports in shared files. If you see import android.content.Context or import java.io.File in the commonMain source set, the project will fail to compile on iOS.|
|Configure build files using Version Catalogs for dependency management|File gradle/libs.versions.toml exists and defines version variables for project dependencies<br><br>• composeApp/build.gradle.kts and shared/build.gradle.kts reference dependencies using version catalog accessors (libs.*)|

## Section 2: Offline-First Data Implementation

|Criteria|Submission Requirements|
|---|---|
|Configure a KMP networking client to consume remote API data|• Shared module creates an HttpClient instance for network requests<br><br>• HttpClient configures JSON serialization for API responses<br><br>• Data classes use @Serializable annotation<br><br>• Network configuration uses the remote API URL from project instructions|
|Implement a local database schema for offline data access|• Database schema is defined with entity classes in shared module<br><br>• Database access objects provide query methods for entities (sessions and speakers minimum)<br><br>• Platform-specific source sets provide database instantiation<br><br>• Build configuration includes annotation processing for database code generation|
|Implement a repository pattern enforcing offline-first data flow|• Repository exposes observable data streams to UI layer<br><br>• Repository retrieves data from local database first<br><br>• Repository updates local database with network responses<br><br>• App displays cached data when launched without network connectivity|
|Implement background synchronization to refresh data without user intervention|• Application initializes a background task for data synchronization at startup<br><br>• Background task triggers repository data refresh<br><br>• Background task executes on Android platform|

## Section 3: Adaptive and Cross-Platform UI

|Criteria|Submission Requirements|
|---|---|
|Build adaptive layouts that respond to different screen sizes using WindowSizeClasses.|• Phone layout displays session data in vertical list format<br><br>• Tablet layout displays multi-pane or grid format visibly different from phone layout<br><br>• UI detects screen size classification to determine layout adaptation<br><br>• Layout restructures content arrangement for expanded screens, not just scaling|
|Design the user interface according to established Android design principles and Material best practices|• UI components adhere to core Material Design guidelines regarding intuitive component layout, clear typography hierarchies, and interactive element spacing.<br><br>• Layouts respect platform-specific safe areas (e.g., proper edge-to-edge execution without UI elements drawing blindly underneath system bars or navigation lines).|
|Manage UI state using reactive, unidirectional data flow|• UI observes ViewModel state using reactive streams<br><br>• UI state observation respects component lifecycle<br><br>• UI displays appropriate feedback for loading, success, and error states|
|Integrate shared Compose UI into the native iOS application|• iOS application launches and displays content<br><br>• iOS application renders shared Compose UI components<br><br>• iOS integration layer connects Swift application to shared Compose UI<br><br>• Navigation and data display work on iOS platform|

## Section 4: Asynchronous Operations and Code Quality

|Criteria|Submission Requirements|
|---|---|
|Implement safe asynchronous operations using Kotlin coroutines|• Network and database operations use suspend functions<br><br>• UI layer launches coroutines using lifecycle-aware scopes<br><br>• Coroutines are scoped appropriately (viewModelScope, lifecycleScope, not GlobalScope in UI code)|
|Maintain repository hygiene by excluding generated build artifacts|• Repository excludes generated build artifacts (build/, .gradle/, .idea/)<br><br>• .gitignore file properly configured to exclude generated files<br><br>• Code follows consistent formatting without large commented sections|

## Suggestions to Make Your Project Stand Out

## **1. Hybrid AI Session Assistant (Cloud + On-Device Fallback)**

**Concept:** Implement an AI-powered "Session Summarizer" that balances power with offline reliability.

**Implementation Idea:** Add a "Summarize" button to the Session Detail screen.

1. **Primary Strategy (Cloud):** Attempt to call the **Google Gemini API** (using the free tier via Google AI Studio) to generate a concise summary of the session.
2. **Fallback Strategy (On-Device):** If the network is unavailable or the API call fails, seamlessly fall back to an **on-device NLP implementation**. This could be Google's **Gemini Nano** (via AI Edge SDK on supported Android devices) or a lightweight local library (like MediaPipe Text Tasks) to extract key phrases.

**Why it stands out:** It demonstrates a production-grade "Hybrid AI" architecture. It shows the student understands how to handle network unreliability while still delivering intelligent features, effectively combining the "Cloud" and "Offline-First" paradigms.  

## **2. Compose for Desktop Target (True Multiplatform)**

- **Concept:** Prove the portability of the Kotlin Multiplatform architecture by running the application on a desktop environment (macOS, Windows, or Linux) with zero UI code duplication.
- **Implementation Idea:** Configure the Gradle build files to add a jvm("desktop") target. Create a basic main.kt entry point that launches the existing App composable from the composeApp module. The app should run in a resizeable window on a laptop/desktop.

**Why it stands out:** This is a stronger demonstration of KMP than a Wear OS app (which is Android-only). It proves the separation of concerns is perfect: the exact same UI and Business Logic code runs natively on a Mac (alongside the iOS Simulator) and a PC.  

## **3. Global Localization (i18n)**

**Concept:** Make the conference app accessible to a global audience by fully localizing the UI strings and date formats into a second language (e.g., Spanish or French).

**Implementation Idea:** Utilize the **Compose Multiplatform Resources** library (or Moko-Resources) to abstract string resources.

- **Resources:** specific values-es/strings.xml (or equivalent) for translations.
- **Logic:** Ensure date formatting (e.g., "Oct 25, 2024") respects the device's locale settings automatically.
- **UI:** The app should automatically switch languages based on the device's system settings.

**Why it stands out:** Internationalization is often overlooked in student projects but is a critical requirement for production apps. Successfully implementing resource switching across Android and iOS in a KMP environment demonstrates high attention to detail and framework mastery.