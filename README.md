# Android_Development_Trial

Trying Out Android Development

This repo is meant as a **learning-oriented starting point** for native
Android development. It's intentionally tiny — one screen, no
libraries — so every file in it can be read and understood in full.
Each section below explains not just what a file does, but why it's
built that way and what the alternatives are, so you can make informed
choices as you grow the project.

## What is here

A minimal native Android app that opens to one splash-style screen
showing "Android Trial" and a subtitle confirming the app launched.
There is no navigation, no data, no network calls — the goal was to
get a real APK building and running through the full toolchain before
adding any features.

## Project structure

```
settings.gradle              # Declares which modules make up the build
build.gradle                 # Root/project-level build config
gradle.properties            # Global Gradle settings (JVM args, flags)
gradle/wrapper/               # The Gradle Wrapper (pins the Gradle version)
gradlew, gradlew.bat          # Wrapper launcher scripts (Linux/Mac, Windows)
local.properties               # Machine-local paths (SDK location) — gitignored
app/
  build.gradle                # App module build config (SDK versions, appId)
  src/main/
    AndroidManifest.xml       # App identity: components, permissions, entry point
    java/.../MainActivity.java  # The only screen, built entirely in code
    res/
      values/strings.xml      # User-facing text
      values/colors.xml       # Named color constants
      values/styles.xml       # App theme
      drawable/ic_launcher.xml  # App icon, as a vector drawable
```

### Why a multi-module Gradle layout, even with one module?

Every Android project is a Gradle build with (at minimum) a root
project and one or more **modules** (here, just `app`). `settings.gradle`
is what tells Gradle "the modules are: `app`." Even single-app projects
keep this structure because it's what lets you later add a second
module — a `core` library, a `feature` module, a widget module — without
restructuring anything. The root `build.gradle` declares which Gradle
*plugins* are available to modules (here, just the Android Application
plugin); the `app/build.gradle` applies that plugin and configures the
module itself.

**Alternative:** a single-module app could technically inline
everything into one `build.gradle`, but the root/module split is
standard even for one-module apps, so tutorials and tooling (Android
Studio's project wizard) assume it — deviating buys you nothing.

### Why the Gradle Wrapper (`gradlew`)?

The wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`) pins an exact
Gradle version (`8.10.2`, see `gradle-wrapper.properties`) and
downloads it on first run if missing. This means anyone who clones the
repo builds with the *same* Gradle version you used, regardless of
what (if anything) is installed on their machine — no "works on my
machine" build breakage from version drift.

**Alternative:** relying on a globally-installed `gradle` binary. This
is what the wrapper exists specifically to avoid — always prefer
`./gradlew` over a bare `gradle` command.

### Why Groovy DSL (`build.gradle`) instead of Kotlin DSL (`build.gradle.kts`)?

Both are just two syntaxes for the same underlying Gradle build model.
Groovy DSL is what's used here because it's slightly shorter for a
project this small and is still extremely common in existing
tutorials/StackOverflow answers.

**Alternative — Kotlin DSL (`.kts`):** Google's current default for
*new* projects created in Android Studio. It gives you type-checking
and IDE autocomplete inside the build files themselves. For anything
beyond a toy project, `.kts` is generally the better choice today; you'd
rename `build.gradle` → `build.gradle.kts` and adjust the syntax
(`plugins { id("com.android.application") }` becomes typed rather than
string-based in places).

### `app/build.gradle` — the module config

```groovy
android {
    namespace "com.example.androiddevelopmenttrial"
    compileSdk 36
    defaultConfig {
        applicationId "com.example.androiddevelopmenttrial"
        minSdk 23
        targetSdk 36
        versionCode 1
        versionName "1.0"
    }
}
```

- **`namespace`** — the package your generated `R` class (resource IDs)
  lives in. Introduced by AGP to be decoupled from `applicationId`.
- **`applicationId`** — the unique ID the Play Store / Android package
  manager uses to identify this app on a device. Can differ from
  `namespace` (e.g. to ship `com.example.app.debug` alongside
  `com.example.app` release builds).
- **`compileSdk`** — which Android API level's code you compile
  against. Always safe to set to the latest stable SDK; it doesn't
  affect which devices can install the app.
- **`minSdk` / `targetSdk`** — the oldest Android version the app
  will install on, and the version you've tested/optimized behavior
  against. `minSdk 23` = Android 6.0 (2015), a common "reasonably
  modern but still broad reach" floor.
- **`versionCode` / `versionName`** — an internal monotonically
  increasing build number (`versionCode`, used by app stores to
  detect updates) and a human-readable string (`versionName`).

**No `dependencies { }` block yet** — this project uses zero
libraries, not even AndroidX. That's unusual (real-world apps almost
always pull in AndroidX at minimum) but was a deliberate choice here
to keep the build graph, and therefore what you need to understand,
as small as possible.

## The Manifest — `AndroidManifest.xml`

This file is the OS's contract with your app: it declares what
components (activities, services, receivers) exist, what permissions
are needed, and — via `<intent-filter>` — how the app can be launched.

```xml
<activity android:name=".MainActivity" android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

`MAIN` + `LAUNCHER` together are what put this Activity's icon on the
device's home screen/app drawer as an entry point. `exported="true"` is
**required** here (Android 12+ enforces this explicitly) because a
component with an intent-filter is reachable from outside the app
(e.g. the launcher), so its exported status must be stated, not
inferred.

## The UI — `MainActivity.java`

```java
public class MainActivity extends Activity {
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        ...
        setContentView(root);
    }
}
```

### Why `Activity`, not `AppCompatActivity`?

`Activity` is the raw Android SDK base class for a single screen.
`AppCompatActivity` (from AndroidX) is a subclass that backports newer
platform UI behavior to older Android versions and is what nearly
every real app uses. This project uses plain `Activity` specifically
*because* it has zero dependencies — `AppCompatActivity` requires
adding the `androidx.appcompat:appcompat` library.

**Alternative — and the practical recommendation once you add any UI
complexity:** switch to `AppCompatActivity` + AndroidX. It's the
de facto standard; almost all View-based tutorials and libraries
assume it.

### Why is the UI built in Java code instead of an XML layout?

Android traditionally separates UI (declared in `res/layout/*.xml`)
from behavior (Java/Kotlin code), inflating the XML at runtime with
`setContentView(R.layout.activity_main)` and looking up views with
`findViewById`. `MainActivity.java` skips that here and constructs the
`LinearLayout`/`TextView` tree directly in code with `new LinearLayout(this)`.

This was done to avoid needing a `res/layout/` file for a screen this
trivial — there's exactly one screen and its structure never changes,
so an XML file would be pure overhead. It also means there is nothing
to "inflate," which is one less concept to explain for something this
small.

**Alternatives, roughly in order of "what you'd actually use":**

1. **XML layout + `findViewById`** — the traditional approach. Put the
   `LinearLayout`/`TextView`s in `res/layout/activity_main.xml`, call
   `setContentView(R.layout.activity_main)`, then
   `findViewById(R.id.title)`. Separates structure from logic and lets
   you preview the UI in Android Studio's layout editor.
2. **XML layout + View Binding** — same XML, but instead of
   `findViewById` you get a generated `ActivityMainBinding` class with
   typed, null-safe references to every view. This is the current
   recommended way to use the View system; enable it with
   `buildFeatures { viewBinding true }` in `app/build.gradle`.
3. **Jetpack Compose** — Google's modern, recommended-by-default UI
   toolkit. UI is declarative Kotlin functions instead of XML or
   imperative `new View(...)` calls:
   ```kotlin
   @Composable
   fun Splash() {
       Column(horizontalAlignment = Alignment.CenterHorizontally) {
           Text("Android Trial", fontSize = 30.sp, color = Color.White)
           Text("Workflow check: app launched successfully.")
       }
   }
   ```
   Compose requires Kotlin (see below) and the Compose compiler/runtime
   libraries — a bigger jump from this project's current zero-dependency
   state, but it's where new Android development is headed.

### Why Java, not Kotlin?

Java needs no extra Gradle plugin and is what this project's build
currently assumes. Kotlin has been Google's **officially recommended**
language for Android since 2019, with better null-safety, more concise
syntax, and it's a prerequisite for Jetpack Compose.

**Alternative — switch to Kotlin:** add `id "org.jetbrains.kotlin.android" version "..."` to
the root `build.gradle` plugins block, rename `MainActivity.java` →
`MainActivity.kt`, and rewrite the class using Kotlin syntax. This is
a very common "day one" migration once you're past the "does the build
even work" stage this project is currently proving out.

## Resources — `res/values/*.xml`

- **`strings.xml`** — externalizes user-facing text from code. This
  matters for two reasons: (1) Android's resource system automatically
  picks a `values-<locale>/strings.xml` for translations if you add
  one, with no code changes required, and (2) lint/tooling flags
  hardcoded strings in layouts as a maintainability smell.
- **`colors.xml`** — named color constants (`splash_background`,
  `splash_accent`) referenced from both the theme (`styles.xml`) and
  the launcher icon, so the palette only needs to change in one place.
- **`styles.xml`** — defines `AppTheme`, applied to the whole app via
  `AndroidManifest.xml`'s `android:theme="@style/AppTheme"`. It sets
  the base Material theme, status/nav bar colors, and accent color
  globally rather than per-screen.

**Alternative:** modern projects increasingly use `themes.xml` (same
mechanism, renamed by convention) plus **Material 3** (`Theme.Material3.*`)
instead of the older `Theme.Material.*` used here — Material 3 is
the current design-system generation, with dynamic color and updated
components.

## Alternatives at a glance

| Decision point       | What this project uses      | The modern/common alternative                  |
|-----------------------|------------------------------|--------------------------------------------------|
| Language               | Java                          | Kotlin (official recommendation)                  |
| UI toolkit             | Views, built in code          | Jetpack Compose (declarative)                     |
| Layout definition      | Programmatic (`new View(...)`) | XML + View Binding                               |
| Activity base class    | `Activity`                    | `AppCompatActivity` (AndroidX)                    |
| Gradle build files     | Groovy DSL (`.gradle`)        | Kotlin DSL (`.gradle.kts`)                        |
| Dependency versions    | None declared                 | Version catalog (`libs.versions.toml`)            |
| Theme                  | `Theme.Material.Light`        | `Theme.Material3.*`                               |
| Screens                | Single Activity, no nav       | Single Activity + Navigation Component, or multiple Activities |

None of these are "wrong" — the choices here were made to keep the
build graph and file count minimal while everything is being proven
out. As you extend this project, each row above is a reasonable next
step to explore.

## How the pieces fit together (build → run)

1. `./gradlew :app:assembleDebug` invokes Gradle, which reads
   `settings.gradle` to find the `app` module, applies the Android
   Gradle Plugin from the root `build.gradle`, and uses
   `app/build.gradle` to configure the compile.
2. AGP compiles `MainActivity.java`, processes `AndroidManifest.xml`
   and everything in `res/`, generates the `R` class (constants for
   every resource, e.g. `R.string.splash_title`), and packages it all
   into an unsigned-then-debug-signed APK at
   `app/build/outputs/apk/debug/app-debug.apk`.
3. `adb install` pushes that APK to a device/emulator; `adb shell am
   start -n <package>/.MainActivity` tells the OS's Activity Manager to
   launch that specific Activity, which triggers `onCreate` and shows
   the screen described above.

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

## Suggested next steps, if you want to keep learning

Roughly in order of how much they change:

1. **Add an XML layout + View Binding** instead of building the UI in
   code — the most common real-world pattern for View-based UIs.
2. **Migrate to AndroidX** (`AppCompatActivity`, `androidx.appcompat`)
   — needed before adding almost any other library.
3. **Add a second screen** and navigate to it, to see `Intent`-based
   navigation or the Navigation Component.
4. **Switch to Kotlin** — rename the file, convert the syntax, drop
   the Kotlin Gradle plugin in.
5. **Try Jetpack Compose** — once on Kotlin, this is the biggest
   conceptual leap and the direction the Android ecosystem is moving.
6. **Add a test** — even one JUnit test under `app/src/test/` shows
   how the test source set and `./gradlew test` fit into the build.
