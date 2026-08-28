# Islamic Prayer Hub: Android & Go JNI Integration Guide

This guide provides step-by-step instructions for establishing a workspace in **Android Studio** to maintain, compile, and run this hybrid high-performance Go-backed Kotlin Android application, and to publish the codebase to a **GitHub repository**.

---

## 🏗️ Architectural Overview

The application utilizes a **split computational-and-render architecture**:
1. **Core Solar engine (`prayer.go`)**: Compiles astronomical models (Julian dates, NOAA Meeus coordinates, Qibla geodesic trajectories) into high-performance, GC-latency-free binary code using **Go**.
2. **Native Android interface (`MainActivity.kt`, `PrayerViewModel.kt`)**: A modern Jetpack Compose interface in **Kotlin** that synchronizes clocks using low-jitter SNTP (RFC 4330), handles user coordinates, and directly makes live **JNI (Java Native Interface)** queries to the compiled Go core.

---

## Part 1: Android Studio Workspace Setup

### 1. Prerequisites Checklist
Ensure you have the following installed on your developer machine:
- **Android Studio** (Koala, Ladybug, or newer)
- **Go toolchain** (Version 1.18 or newer)
- **Android NDK & CMake**: Install inside Android Studio via *Tools > SDK Manager > SDK Tools*, checking both **NDK (Side-by-side)** and **CMake**.

### 2. Method A: Compiling Go via `gomobile` (Recommended)
The easiest way to bridge Go and Android is **Go Mobile (`gomobile`)**, which automatically generates Java/Kotlin bindings and bundles them into an `.aar` (Android Archive) package.

#### Step 1: Install Go Mobile
Open your shell terminal and install the toolchain:
```bash
go install golang.org/x/mobile/cmd/gomobile@latest
gomobile init
```

#### Step 2: Prepare Go Library
In your Go directory (e.g., `android/go/`):
Make sure your module is correctly initialized and exports the calculation structures.
```bash
cd android/go
go mod init prayer
```

#### Step 3: Compile Go into an Android Archive (`.aar`)
Compile the library for Android devices supporting ARM and x86 architectures:
```bash
gomobile bind -target=android -o go_prayer_engine.aar
```
*This produces a `go_prayer_engine.aar` library and header bindings.*

---

### 3. Creating & Configuring the Android Studio Project

1. **Launch Android Studio** and select **New Project**.
2. Choose the **Empty Activity** template (this sets up a modern **Jetpack Compose** project).
3. Configure the metadata:
   - **Name**: `Islamic Prayer Hub`
   - **Package Name**: `com.parkcircus.prayerapp`
   - **Language**: `Kotlin`
   - **Minimum SDK**: `API 26 (Android 8.0)` or higher (Required for `java.time` APIs).
4. Click **Finish** and let Gradle build the initial workspace.

---

### 4. Injecting Kotlin & Bindings

#### Step 1: Import the Go Library
Move the compiled `go_prayer_engine.aar` library into your project files:
1. In Android Studio, copy your compiled `go_prayer_engine.aar` into the physical app directory at:
   `/app/libs/go_prayer_engine.aar` (Create `/libs` folder if it doesn't exist).
2. Open `/app/build.gradle.kts` (Module-level Gradle config) and declare the dependency:
```kotlin
dependencies {
    // Standard Compose Dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)

    // Link our compiled high-performance Go Engine
    implementation(files("libs/go_prayer_engine.aar"))
}
```

#### Step 2: Implement the Kotlin Classes
Overwrite or create the primary companion codebases in your project directories:
1. Copy `/android/kotlin/PrayerViewModel.kt` into the directory:
   `/app/src/main/java/com/parkcircus/prayerapp/PrayerViewModel.kt`
2. Copy `/android/kotlin/MainActivity.kt` into:
   `/app/src/main/java/com/parkcircus/prayerapp/MainActivity.kt`

#### Step 3: Declare Permissions
Open `/app/src/main/AndroidManifest.xml` and add permissions above the `<application>` tag:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

---

### 5. Alternative Method B: Direct JNI C-Shared Compiler
If you prefer raw native runtime linking (`System.loadLibrary`) without `gomobile`:

1. Define matching **JNI-compatible export signatures** inside `prayer.go` that align with your ViewModel packages:
```go
package main

import "C"
//export Java_com_parkcircus_prayerapp_PrayerViewModel_nativeCalculatePrayers
func Java_com_parkcircus_prayerapp_PrayerViewModel_nativeCalculatePrayers(env *C.JNIEnv, clazz C.jclass, lat C.jdouble, lng C.jdouble, epochSeconds C.jlong, method C.jint, madhab C.jint) C.jdoubleArray {
    // Perform standard computations and map array memory
}
```
2. Compile the Shared Object (`.so`) using Go's Android cross-compilers:
```bash
GOOS=android GOARCH=arm64 CGO_ENABLED=1 CC=aarch64-linux-android29-clang go build -buildmode=c-shared -o jniLibs/arm64-v8a/libgo_prayer_engine.so
```
3. Place `.so` files of targeted architectures in:
   `/app/src/main/jniLibs/arm64-v8a/libgo_prayer_engine.so`

---

## Part 2: Publishing the App to a GitHub Repository

This section walks through staging the project codebase and pushing it safely to GitHub, ensuring no build output or local keys are exposed.

### 1. Configure the `.gitignore` File
Create or verify that your `.gitignore` file exists in the directory root. It should exclude heavy build directories, Gradle configurations, and keys:
```text
# Local files & system logs
.gradle
gradlew.bat
local.properties
.idea
build/
app/build/
.cxx/
*.iml

# Node / Web UI build logs
node_modules/
dist/
.env

# Binary Libraries & Outputs
*.aar
*.so
```

### 2. Method 1: Using the Command Line Interface (CLI)
Open your terminal inside the root directory (`/`):

#### Step 1: Initialize Git Local Workspace
```bash
git init
```

#### Step 2: Stage and Commit Workspace Source Files
```bash
git add .
git commit -m "feat: Initial commit of hybrid Go-Kotlin precision astronomical prayer tracker"
```

#### Step 3: Link Git to a Remote Repository
Create a blank public/private repository on your [GitHub Dashboard](https://github.com/new). Once created, run:
```bash
# Set default branch name to 'main'
git branch -M main

# Link your local repo to GitHub (replace with your actual username/repo name)
git remote add origin https://github.com/your-username/islamic-prayer-hub.git
```

#### Step 4: Push the Project Source Files
```bash
git push -u origin main
```

---

### 3. Method 2: Using the Android Studio Graphical User Interface (GUI)

Android Studio has full native Git integration out of the box:

#### Step 1: Initialize Local Repository
1. Navigate to the top menu bar and select **VCS > Enable Version Control Integration** (or **Version Control > Create Git Repository**).
2. Choose **Git** from the dropdown menu and click **OK**.
3. All file names in the file tree will turn red, indicating they are untracked.

#### Step 2: Commit Files Locally
1. Press `Ctrl + K` (Windows/Linux) or `Cmd + K` (macOS) to open the **Commit tool window**.
2. Check the **Unversioned Files** checkbox (Android Studio automatically parses your `.gitignore` and omits blocked folders).
3. Type a descriptive commit message (e.g., `Initial commit of Go JNI Prayer tracker`).
4. Click the **Commit** button (or click the dropdown list and select **Commit and Push**).

#### Step 3: Link GitHub Account & Push
If you selected Commit and Push:
1. In the Push popup window, under the Remote branch heading, click **Define Remote**.
2. Paste the remote repository URL (`https://github.com/your-username/islamic-prayer-hub.git`) and click **OK**.
3. Click the **Push** button. If prompted to login, authenticate via your web browser or enter a **Personal Access Token (PAT)**.

---

## 🛠️ Testing, Verification, and Deployment 

- **Executing in Simulator**: Direct compilation inside Android Studio (via Run button `Shift + F10`) automatically side-loads the selected native architecture onto active Virtual Devices.
- **Validating SNTP logs**: Run the utility app while connected to logcat. System standard output filters (tag: `PrayerVM`) will monitor live low-jitter clock alignments with remote server pools in real-time.
- **Continuous maintenance**: To update calculating rules, modify `/android/go/prayer.go`, re-run `gomobile bind`, and replace the current `.aar` library in Android Studio. Compose updates inside `MainActivity.kt` compile instantly.
