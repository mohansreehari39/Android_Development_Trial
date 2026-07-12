# Android_Development_Trial

Trying Out Android Development

This repo is meant as a **learning-oriented starting point** for native
Android development. It started as a one-screen "hello world" and was
grown, one deliberate commit at a time, through the standard set of
choices a real Android project has to make. Each section below
explains the *current* state, why it's built that way, and what the
alternatives were — including the ones this project used to take
before evolving past them.

## Evolution of this project

The git history *is* documentation here — each commit is a complete,
buildable step:

1. Minimal `Activity` + UI built in Java code, no dependencies
2. Migrate to AndroidX (`AppCompatActivity`)
3. Move UI into an XML layout with View Binding
4. Add a JUnit test
5. Add a second screen, navigated to with an explicit `Intent`
6. Convert both screens from Java to Kotlin
7. Migrate the UI from XML/View Binding to Jetpack Compose

Run `git log --oneline` to see them in order, or check out any commit
to see a specific stage (e.g. the plain-Views-in-Java version, before
Compose existed in this repo) in isolation.

## What is here, right now

A two-screen native Android app, written in Kotlin, UI built with
Jetpack Compose:

- **`MainActivity`** — a splash-style screen showing a title, subtitle,
  and a "See details" button.
- **`DetailsActivity`** — reached via an explicit `Intent` from the
  button, showing a static details screen.

There's still no persistence, networking, or dependency injection —
navigation and UI toolkit were the focus of this pass. The
"Suggested next steps" section at the bottom lists reasonable
follow-ups beyond that.

## Project structure

```
settings.gradle              # Declares which modules make up the build
build.gradle                 # Root/project-level build config
gradle.properties            # Global Gradle settings (JVM args, flags)
gradle/wrapper/               # The Gradle Wrapper (pins the Gradle version)
gradlew, gradlew.bat          # Wrapper launcher scripts (Linux/Mac, Windows)
local.properties               # Machine-local paths (SDK location) — gitignored
app/
  build.gradle                # App module build config (SDK versions, appId, deps)
  src/main/
    AndroidManifest.xml       # App identity: components, permissions, entry point
    java/.../MainActivity.kt    # Splash screen, built with Compose
    java/.../DetailsActivity.kt # Second screen, built with Compose
    java/.../Theme.kt           # Shared Compose color constants
    res/
      values/strings.xml      # User-facing text
      values/colors.xml       # Named color constants (also used by the icon)
      values/styles.xml       # Platform window theme (status bar, background)
      drawable/ic_launcher.xml  # App icon, as a vector drawable
  src/test/
    java/.../ExampleUnitTest.java  # A JVM-only unit test, still in Java
```

### Why a multi-module Gradle layout, even with one module?

Every Android project is a Gradle build with (at minimum) a root
project and one or more **modules** (here, just `app`). `settings.gradle`
is what tells Gradle "the modules are: `app`." Even single-app projects
keep this structure because it's what lets you later add a second
module — a `core` library, a `feature` module, a widget module — without
restructuring anything. The root `build.gradle` declares which Gradle
*plugins* are available to modules (the Android Application plugin,
the Kotlin Android plugin, and the Compose compiler plugin); the
`app/build.gradle` applies those plugins and configures the module
itself.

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
plugins {
    id "com.android.application"
    id "org.jetbrains.kotlin.android"
    id "org.jetbrains.kotlin.plugin.compose"
}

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
    buildFeatures {
        compose true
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
- **`buildFeatures.compose`** — turns on the Compose compiler for this
  module; without it, `@Composable` functions won't compile.
- **Kotlin plugin(s)** — `org.jetbrains.kotlin.android` compiles `.kt`
  sources (and lets Java/Kotlin coexist in the same module — see
  `ExampleUnitTest.java`, still Java, next to Kotlin activities).
  `org.jetbrains.kotlin.plugin.compose` is a *separate* plugin because,
  since Kotlin 2.0, the Compose compiler was split out of the main
  Kotlin compiler — both plugin versions must match the Kotlin version
  in use (`2.0.21` here, set in the root `build.gradle`).

**`dependencies` block** now pulls in the Compose BOM
(`androidx.compose:compose-bom`) plus `ui`, `material3`,
`ui-tooling-preview`, and `androidx.activity:activity-compose` (for
`ComponentActivity.setContent {}`). The BOM pins consistent versions
across all Compose artifacts so you don't have to hand-match them —
this is the modern replacement for listing an explicit version on
every `androidx.compose.*` dependency.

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
<activity android:name=".DetailsActivity" android:exported="false" />
```

`MAIN` + `LAUNCHER` together are what put `MainActivity`'s icon on the
device's home screen/app drawer as an entry point. `exported="true"` is
**required** here (Android 12+ enforces this explicitly) because a
component with an intent-filter is reachable from outside the app
(e.g. the launcher), so its exported status must be stated, not
inferred. `DetailsActivity` has no intent-filter and is only ever
launched from inside this app, so it's `exported="false"` —
Android 12+ requires *every* declared activity to state this
explicitly, one way or the other.

## The UI — Jetpack Compose

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SplashScreen(onSeeDetails = {
                startActivity(Intent(this, DetailsActivity::class.java))
            })
        }
    }
}

@Composable
fun SplashScreen(onSeeDetails: () -> Unit) {
    Column(/* ... */) {
        Text(stringResource(R.string.splash_title))
        Text(stringResource(R.string.splash_subtitle))
        Button(onClick = onSeeDetails) { Text(stringResource(R.string.see_details)) }
    }
}
```

### Why `ComponentActivity`, not `AppCompatActivity`?

`AppCompatActivity` (AndroidX's Views-compatible base class) exists to
backport newer platform View behavior to older Android versions. Once
the UI is 100% Compose, that machinery is no longer needed —
`ComponentActivity` (from `androidx.activity`, a much smaller
dependency) is the standard base class for Compose-only screens.
This project used `AppCompatActivity` in an earlier commit, back when
the UI was still Views-based; switching to Compose is also what let
the `androidx.appcompat` dependency be dropped entirely.

### Why is the UI a `@Composable` function instead of an XML layout?

Compose replaces the "XML layout + `findViewById`/View Binding"
pattern with plain Kotlin functions annotated `@Composable` that
describe UI declaratively — you call `setContent { ... }` once, and
Compose handles turning that description into an actual View tree and
re-invoking your function when state changes (recomposition). There is
no `res/layout/*.xml` for either screen anymore; the structure now
lives entirely in `MainActivity.kt` / `DetailsActivity.kt`.

**This project actually used both approaches, in order** — an earlier
commit had `res/layout/activity_main.xml` + View Binding, which was
then replaced by Compose. That's a real, common progression: View
Binding is still the right choice for teams with large existing View
codebases, while Compose is where new Android UI work is headed.
`git show` on the View Binding-era commits if you want to compare the
two side by side.

### Why Kotlin, not Java?

Kotlin has been Google's **officially recommended** language for
Android since 2019 — better null-safety, more concise syntax, and a
hard requirement for Jetpack Compose (the `@Composable` compiler plugin
only works on Kotlin). This project's activities started in Java (see
early commits) specifically to prove the build worked with zero extra
tooling, then migrated once Compose was on the roadmap.

**Note:** `ExampleUnitTest.java` under `app/src/test/` is deliberately
left in Java — Kotlin and Java sources can coexist in the same Gradle
source set, which is exactly what makes an incremental,
file-by-file Kotlin migration practical on a real (larger) codebase
instead of requiring a big-bang rewrite.

## Resources — `res/values/*.xml`

- **`strings.xml`** — externalizes user-facing text from code. This
  matters for two reasons: (1) Android's resource system automatically
  picks a `values-<locale>/strings.xml` for translations if you add
  one, with no code changes required, and (2) it's referenced from
  Compose via `stringResource(R.string.foo)`, keeping translated text
  out of Kotlin source the same way it would be out of XML layouts.
- **`colors.xml`** — named color constants, referenced both from the
  launcher icon and mirrored into `Theme.kt` as Compose `Color` values
  (Compose can't read `@color/` resources directly in a `Color(...)`
  constructor the way XML can with `@color/foo`, so this project
  hand-mirrors the two — see the alternatives note below).
- **`styles.xml`** — defines `AppTheme`, applied via
  `AndroidManifest.xml`'s `android:theme="@style/AppTheme"`. Even in a
  Compose-only app, this still matters: it controls the *window*-level
  appearance (status bar color, nav bar color, initial background)
  before any Compose content has been drawn.

**Alternative — reduce the color duplication:** Compose can read
Android resources at runtime via `colorResource(R.color.splash_background)`
instead of hand-mirrored `Color(0xFF...)` constants in `Theme.kt`. This
project mirrors them instead purely to show the constant-based
`MaterialTheme`-style pattern most real Compose codebases converge on
(a single `Color.kt`/`Theme.kt` defining the palette in Kotlin).

## Alternatives at a glance

| Decision point       | What this project uses now   | What it used to use (see git history)     |
|-----------------------|-------------------------------|---------------------------------------------|
| Language               | Kotlin                        | Java                                          |
| UI toolkit             | Jetpack Compose               | Views (built in code, then via XML+View Binding) |
| Activity base class    | `ComponentActivity`           | `Activity`, then `AppCompatActivity`          |
| Screens                | Two, via explicit `Intent`    | One                                           |
| Dependency versions    | Compose BOM                   | None declared                                 |
| Gradle build files     | Groovy DSL (`.gradle`)        | — (Kotlin DSL `.gradle.kts` never adopted; still a reasonable next step) |
| Theme                  | `Theme.Material.Light`        | — (Material 3 `Theme.Material3.*` is the modern alternative; not yet adopted) |

## How the pieces fit together (build → run)

1. `./gradlew :app:assembleDebug` invokes Gradle, which reads
   `settings.gradle` to find the `app` module, applies the Android,
   Kotlin, and Compose compiler plugins from the root `build.gradle`,
   and uses `app/build.gradle` to configure the compile.
2. AGP compiles `MainActivity.kt`/`DetailsActivity.kt` (via the Kotlin
   compiler, with the Compose compiler plugin transforming
   `@Composable` functions), processes `AndroidManifest.xml` and
   everything in `res/`, generates the `R` class (constants for every
   resource, e.g. `R.string.splash_title`), and packages it all into a
   debug-signed APK at `app/build/outputs/apk/debug/app-debug.apk`.
3. `adb install` pushes that APK to a device/emulator; `adb shell am
   start -n <package>/.MainActivity` tells the OS's Activity Manager to
   launch that specific Activity, which triggers `onCreate` →
   `setContent { }`, and Compose renders the screen. Tapping "See
   details" fires an explicit `Intent` naming `DetailsActivity`, and
   the Activity Manager starts that screen the same way.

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

The original "big six" (AndroidX, XML/View Binding, a test, a second
screen, Kotlin, Compose) are all done — see the evolution list above.
From here, reasonable next steps:

1. **Adopt the Navigation Component** — replace the raw `Intent` call
   with `androidx.navigation:navigation-compose`, defining screens as
   destinations in a `NavHost` instead of separate `Activity` classes.
   This is the standard pattern once an app has more than one or two
   screens.
2. **Move to Kotlin DSL build files** (`build.gradle.kts`) — Android
   Studio's current default; adds type-checking to the build scripts
   themselves.
3. **Adopt a version catalog** (`gradle/libs.versions.toml`) — centralize
   dependency versions instead of inlining them in `app/build.gradle`,
   especially now that there are several `androidx.compose.*`
   dependencies to track.
4. **Switch to Material 3 theming properly** — a `MaterialTheme` with a
   real `ColorScheme`/`Typography` instead of the hand-rolled
   `Theme.kt` constants, plus dynamic color support.
5. **Add a Compose UI test** — `androidx.compose.ui:ui-test-junit4`
   lets you assert on rendered Compose content, the Compose equivalent
   of the Espresso tests you'd write for a Views-based screen.
6. **Add a ViewModel** — once there's any state or logic beyond static
   text, `androidx.lifecycle:lifecycle-viewmodel-compose` is the
   standard way to hold it across configuration changes.
