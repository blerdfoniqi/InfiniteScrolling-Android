# Infinite Scrolling Android App

A native Android application built using **Kotlin** and **Jetpack Compose**, demonstrating modern Android development practices. This project shows an Infinite Scrolling app, focusing on high-quality architecture, smooth user experience, and clean code.

## Features

- **Infinite Scrolling**: Uses Jetpack Compose `LazyColumn` to seamlessly load and display a continuous list of users.
- **Pull-to-Refresh**: Allows users to refresh the feed with a simple pull-down gesture.
- **Network Data Fetching**: Retrieves user data from the [Random User API](https://randomuser.me/) via **Retrofit**.
- **Modern UI**: Styled with **Material Design 3**, supporting dynamic theming for a premium look and feel.
- **Image Loading**: Efficient, asynchronous image fetching and caching using **Coil**.
- **Error Handling & Loading States**: Provides visual feedback for network requests, loading states, and potential errors.

## Architecture & Tech Stack

The application follows the **MVVM (Model-View-ViewModel)** architectural pattern, ensuring a clean separation of concerns and a testable codebase.

- **Language**: Kotlin
- **UI Toolkit**: Jetpack Compose
- **Architecture**: MVVM
- **State Management**: StateFlow & ViewModel
- **Networking**: Retrofit & OkHttp
- **Serialization**: Kotlinx Serialization (JSON)
- **Image Loading**: Coil
- **Asynchronous Programming**: Kotlin Coroutines
- **Testing**: JUnit 4, Kotlinx Coroutines Test, Compose UI Test

## Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (Latest stable or Koala+ recommended)
- JDK 11+
- Android SDK 36

### Installation

1. Clone the repository to your local machine:
   ```bash
   git clone <repository_url>
   ```
2. Open the project in Android Studio.
3. Sync the project with Gradle files.
4. Run the app on an emulator or physical device (Min SDK: 24).

## Project Structure

- `app/src/main/java.com.example.infinitescrolling`
  - **ui**: Contains Compose UI components, Screens, and Theme definitions.
  - **viewmodel**: Contains the ViewModel handling business logic and state management.
  - **model**: Data classes and serialization logic representing the API responses.
  - **network**: Retrofit interfaces, API service configurations, and network handling.
- `app/src/test`: Unit tests for ViewModels, Models, and Network logic.
- `app/src/androidTest`: UI tests for Compose components.

## API Reference

This app consumes the [Random User API](https://randomuser.me/documentation).
- Base URL: `https://randomuser.me/api/`
- Query Params: `?page={page_number}&results={item_count}`

## Testing

The project includes comprehensive testing to guarantee code stability:
- **Unit Tests**: Ensure individual units of logic execute correctly (e.g., ViewModel states, data parsing).
- **UI Tests**: Verify that Compose components render correctly and user interactions behave as expected.

To run the tests, use the following Gradle commands or run them directly from Android Studio:
```bash
./gradlew test
./gradlew connectedAndroidTest
```
