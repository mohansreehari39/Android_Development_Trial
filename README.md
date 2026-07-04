# Android_Development_Trial
Trying Out Android Development

## What is here

This is a tiny native Android app for testing the workflow. It opens to one simple splash-style screen that says the app launched successfully.

## Run it from WSL

For a fully WSL-native workflow, install these inside WSL:

- A Linux JDK, such as OpenJDK 17 or 21
- Android command-line tools
- Gradle, or a Gradle wrapper for this project

Set your SDK path after installing the Android command-line tools:

```bash
export ANDROID_HOME="$HOME/android-sdk"
export PATH="$HOME/Android/Sdk/cmdline-tools/bin:$ANDROID_HOME/platform-tools:$PATH"
```

Then install the required SDK packages:

```bash
sdkmanager --sdk_root="$ANDROID_HOME" "platform-tools" "platforms;android-36" "build-tools;36.0.0"
sdkmanager --licenses
```

Build the app:

```bash
./gradlew :app:assembleDebug
```

Then install and launch it on a running emulator:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.androiddevelopmenttrial/.MainActivity
```

If the emulator is running on Windows, build from WSL and use Windows `adb.exe` to install and launch:

```bash
./gradlew :app:assembleDebug
/mnt/c/Users/CoreX/AppData/Local/Android/Sdk/platform-tools/adb.exe devices
/mnt/c/Users/CoreX/AppData/Local/Android/Sdk/platform-tools/adb.exe install -r C:/Projects/Github_Projects/Android_Development_Trial/app/build/outputs/apk/debug/app-debug.apk
/mnt/c/Users/CoreX/AppData/Local/Android/Sdk/platform-tools/adb.exe shell am start -n com.example.androiddevelopmenttrial/.MainActivity
```

## Current Windows SDK fallback

This repo can also use the Windows Android SDK:

```text
C:/Users/CoreX/AppData/Local/Android/Sdk
```

For the WSL-native workflow, `local.properties` should use your Linux SDK path:

```properties
sdk.dir=/home/sreehari/Android/Sdk
```
