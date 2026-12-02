# iOS Port Plan: FunHouse Game Collection (Living Document)

> **Document Status**: Living Roadmap & Technical Specification  
> **Target Application**: FunHouse Game Collection (`~/valdetaro/FunHouse`)  
> **Workspace**: `~/valdetaro`  
> **Document Location**: `IOS_PORT_PLAN.md`  
> **Last Updated**: 2026-12-02 (Rev 14 — iOS game sounds implemented (BUG-036); FunHouse does show ads on Android, so Phase 5B (AdMob on iOS) is now needed: new section 6.7 and rewritten 5B checklist (BUG-035). Rev 9.1 — added iPhone 16 device testing (3.5, steps 4.10–4.12, 6.8). Rev 9 — Review against the code: fixed 4 plan errors that stop the build or crash the app (BUG-023 to BUG-026) and 4 runtime errors (BUG-027 to BUG-030); re-checked library versions and iOS dependency availability)  
> **Current Phase**: Phase 4 — Phases 1–3 done and steps 4.1–4.7 verified on the iPhone 17 simulator (2026-11-30, Rev 10). Next: 4.8 (baseline comparison), then 4.10–4.12 (iPhone 16, needs the code owner). Step 0.7 is still open. Phase 5B (ads, section 6.7) is planned; the agent bumps `gcadslib` to `0.4.3` and publishes it to `mavenLocal()` only; the code owner publishes to Maven Central at the end (5B.8).

---

## Table of Contents
1. [Executive Summary & Current Architectural State](#1-executive-summary--current-architectural-state)
2. [Prerequisites & Development Tools Setup (Zero iOS Experience Guide)](#2-prerequisites--development-tools-setup-zero-ios-experience-guide)
3. [Testing Strategy: Simulator and iPhone 16](#3-testing-strategy-simulator-and-iphone-16)
4. [Apple Developer Account & App Store Approval Process](#4-apple-developer-account--app-store-approval-process)
5. [Architectural Dependency Graph & Strategy](#5-architectural-dependency-graph--strategy)
6. [Detailed Technical Specification by Module](#6-detailed-technical-specification-by-module)
   - 6.1 [Step 0: Shared Libraries (`GepettoLabs`) KMP iOS Support](#61-step-0-shared-libraries-gepettolabs-kmp-ios-support-completed--published)
   - 6.2 [Step 1: FunHouse `:shared:common` Module & Runtime Shims](#62-step-1-funhouse-sharedcommon-module--runtime-shims)
   - 6.3 [Step 2: FunHouse 20 Feature Game Modules](#63-step-2-funhouse-20-feature-game-modules)
   - 6.4 [Step 3: FunHouse Engine Networking & Concurrency (`feature:funhouse-engine-kotlin`)](#64-step-3-funhouse-engine-networking--concurrency-featurefunhouse-engine-kotlin)
   - 6.5 [Step 4: `:composeApp` Module & `iosApp` Xcode Project Wrapper](#65-step-4-composeapp-module--iosapp-xcode-project-wrapper)
   - 6.6 [Step 5: Resource & File Installation Pipeline](#66-step-5-resource--file-installation-pipeline)
   - 6.7 [Step 6: Google Mobile Ads on iOS (Phase 5B)](#67-step-6-google-mobile-ads-on-ios-phase-5b)
7. [Phase-by-Phase Execution Plan for Agents](#7-phase-by-phase-execution-plan-for-agents)
8. [Living Document Changelog](#8-living-document-changelog)
9. [Bug, Blocker & Issue Tracker](#9-bug-blocker--issue-tracker)

---

## 1. Executive Summary & Current Architectural State

The **FunHouse Game Collection** is a Kotlin Multiplatform (KMP) application built with **Compose Multiplatform**. It currently targets:
- **Android** (Phone, Tablet, TV)
- **Desktop** (macOS Apple Silicon/Intel, Windows)
- **Web** (WasmJS)

The project includes **20 games** spanning text-based adventures, interactive arcade/board/chance games, and chatbots:
- **Text Adventures / Engines**:
  - *FunHouse Engine* (`:feature:funhouse-engine-kotlin`): Powers **Island**, **FunHouse**, and **Space Station Aegis** (includes multiplayer WebSocket & discovery logic).
  - *Wander Engine* (`:feature:wander-engine-kotlin`): Powers **Wander Castle**, **Wander Aldebaran**, **Wander Library**, and **Wander Logic Ops**.
  - Classic Ports: **Colossal Cave Adventure**, **Chimaera**, **Dinkum**, **Space Wars**, **Mistery Mansion**, **Castle**, **Hangman**, **Secret Forest**, **Eliza**, **Wizard's Castle**.
- **Interactive Compose Games**:
  - **Blackjack**, **Slot Machine**, **Roulette**, **Craps**, **Poker**, **Chess**, **Classic Arcades** (PaddleBall, Alien Invaders, Pinball, Retro Circuit), and **Tetric** (secret game).

### Current Project Modularization
The Gradle build consists of 22 modules:
1. `:composeApp`: Main application entry point, adaptive windowing, navigation, and state dispatch.
2. `:shared:common`: Domain models (`Game`, `AppData`), sound player interfaces, file utilities, runtime platform shims, and common UI helpers.
3. 20 feature modules (`:feature:*`): Each housing self-contained game logic and UI.

The app depends on four shared KMP libraries. Each one is a **standalone Gradle project** under `~/valdetaro/GepettoLabs/` (the old multi-module `~/valdetaro/gepetto-utils` directory no longer exists):
| Library project | Maven coordinate | FunHouse catalog pin | Has iOS artifacts on Maven Central? | First/latest version with iOS |
|---|---|---|---|---|
| `GepettoLabs/circum` | `club.gepetto:circum` | `2.1.2` | Yes | `2.1.2` |
| `GepettoLabs/gclog` | `club.gepetto:gclog` | `0.1.2` | Yes | `0.1.2` |
| `GepettoLabs/gepetto-utils` | `club.gepetto:gepetto-utils` | `2.1.3` | Yes | `2.1.2` / `2.1.3` |
| `GepettoLabs/ads-lib` | `club.gepetto:gcadslib` | `0.4.2` | Yes | `0.4.2` |

(Verified 2026-11-22 after the dependency upgrade, against `repo1.maven.org` and `FunHouse/gradle/libs.versions.toml`. Older versions — `circum 2.1.1`, `gclog 0.1.1`, `gcadslib 0.4.1` and before — have no iOS artifacts. The `VERSION_NAME` in each library's `../gradle.properties` matches the latest column.)

> [!WARNING]
> **One gap is left before FunHouse can resolve the libraries for iOS (BUG-020).** The FunHouse pins are now correct (BUG-021 resolved). But the published iOS artifacts declare old internal dependencies: `gepetto-utils 2.1.3` requires `circum 2.1.1`, and `gcadslib 0.4.2` requires `gepetto-utils 2.1.2` and `gclog 0.1.1`. `circum 2.1.1` and `gclog 0.1.1` have no iOS artifacts. A module that does not declare `circum 2.1.2` and `gclog 0.1.2` directly gets an iOS dependency-resolution failure.
> - `composeApp` declares both, so it is safe.
> - `../shared/common` declares both since step 1.0 (`api(libs.circum)` added 2026-11-22), so it is safe too.
> - Step 0.7 fixes the libraries themselves (not done yet: re-checked 2026-11-30 — Maven Central has no `gepetto-utils 2.1.4` or `gcadslib 0.4.3`, and the library catalogs in `GepettoLabs` still have `circumVersion = "2.1.1"` and `gcLogVersion = "0.1.1"`).
>
> The FunHouse `../settings.gradle.kts` lists `mavenLocal()`. Do not depend on it for iOS: the other development machines may not have the iOS artifacts in `~/.m2` (on 2026-11-22 one machine had no `club.gepetto` iOS artifacts in `~/.m2`).

### Current Toolchain & Dependencies (Updated 2026-11-22)
- **Java/JDK**: OpenJDK 21 (`JavaVersion.VERSION_21`, `JVM_21`; Gradle provisions it through the foojay toolchain resolver if it is not installed)
- **Gradle Wrapper**: 9.9.2
- **Kotlin**: 2.4.21
- **App version**: `versionName = 2.1.64`, `versionCode = 164` (from `../gradle/libs.versions.toml` — never hardcode these in iOS code)
- **Android Gradle Plugin (AGP)**: 9.5.2
- **Android SDK**: `compileSdk` 37.2 (`compileSdk` + `compileSdkMinor` in the catalog, applied with `compileSdk { version = release(...) { minorApiLevel = ... } }` in all 22 modules), `targetSdk` 37. Android-only; no effect on iOS.
- **JetBrains Compose Multiplatform** (Gradle plugin `org.jetbrains.compose`): 1.12.2
- **Lifecycle**: 2.11.1 (`lifecycle-viewmodel-navigation3`: 2.11.0)
- **Navigation 3**: `androidx.navigation3:navigation3-runtime:1.2.2`, `org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0`; adaptive `org.jetbrains.compose.material3.adaptive:1.3.0`, navigation suite 1.9.0
- **kotlinx**: coroutines 1.11.0, serialization-json 1.13.0, collections-immutable 0.5.2
- **Koin**: 4.2.2

> [!NOTE]
> The dependency upgrade (commit `e7cc007`) also removed unused catalog entries, including `firebase-analytics` and `play-services-ads`. FunHouse still gets Firebase Analytics and Mobile Ads on Android through `gcadslib` (and `../shared/common` keeps the `firebase-bom` platform). Phase 5 is not affected.

> [!NOTE]
> **iOS availability of the other dependencies (checked 2026-11-30)**: every `commonMain` dependency at the pinned version has `iosArm64` / `iosSimulatorArm64` artifacts: AndroidX `lifecycle-viewmodel`, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` 2.11.1 (Google Maven), `navigation3-runtime` 1.2.2, JetBrains `navigation3-ui` 1.2.0, `lifecycle-viewmodel-navigation3` 2.11.0, `adaptive` 1.3.0, `material3-adaptive-navigation-suite` 1.9.0, `koin-core` 4.2.2, `kotlinx-collections-immutable` 0.5.2, and `compose.materialIconsExtended` (frozen at 1.7.3, published with the old `-uikitsimarm64` / `-uikitarm64` suffix — Gradle selects it by metadata, so the suffix does not matter). Compose 1.11+ artifacts use the suffix `-iossimulatorarm64` / `-iosarm64`.

### Current Porting Obstacle
The shared libraries support iOS (Phase 0 done). `FunHouse` does not yet declare Apple iOS targets (`iosArm64`, `iosSimulatorArm64`; `iosX64` is NOT supported — see BUG-011). To run on iOS:
1. ~~Shared libraries must build for iOS targets and publish~~ — done (Maven Central). Open: republish with corrected internal dependency versions (step 0.7).
2. ~~FunHouse must use library versions that have iOS artifacts~~ — done (commit `e7cc007` and step 1.0). Next: add iOS targets to the FunHouse Gradle configurations (step 1.1).
3. Native Apple framework bindings (`AVSpeechSynthesizer`, `NSFileManager`, `AVAudioPlayer`, `NSCalendar`) and Java/Android runtime shims (`java.io.File`, `BufferedReader`, `Thread.sleep`, `Random`) must be provided for `shared:common` and `funhouse-engine-kotlin`.
4. An `iosApp` Xcode project shell must be generated to wrap the Compose Multiplatform UI (`ComposeUIViewController`) into a native iOS application.

---

## 2. Prerequisites & Development Tools Setup (Zero iOS Experience Guide)

Because you have 0 experience developing for iOS, here is what you need to know about your development environment on macOS. You have an **iPhone 16** for testing on a real device (see 3.5); most work is still done on the simulator.

### 2.1 Hardware & macOS Environment
- **Machine**: You are running macOS on an Apple Silicon / Intel Mac.
- **JDK**: Java 21 is required for all Gradle builds and builds run with `./gradlew`.
- **Xcode**: Apple's official IDE and toolchain for iOS.
  - Verification (2026-11-13) confirms Xcode is installed at `/Applications/Xcode.app` (Xcode 27.2, build 27B52) and active developer directory points to `/Applications/Xcode.app/Contents/Developer`.
  - iOS Simulator Runtime: **iOS 26.5** is installed; available devices include iPhone 17, 17 Pro, 17 Pro Max, 17e.
  - Development happens on more than one Mac: run the Section 2.2 commands on each machine before building.
- **XcodeGen** (used to generate `iosApp.xcodeproj`, see 6.5.3): `brew install xcodegen`. (On 2026-11-30 it was not installed on the main Mac.)
- **JDK for Xcode builds**: Xcode build phases do not read your shell profile, so `JAVA_HOME` is not set there and `/usr/bin/java` picks the newest JDK in `/Library/Java/JavaVirtualMachines` (on 2026-11-30: `zulu-25`). The `preBuildScripts` in 6.5.3 set `JAVA_HOME` to JDK 21. Every machine needs a JDK 21 that `/usr/libexec/java_home -v 21` can find.
- **Kotlin/Native toolchain**: the first iOS build downloads the Kotlin/Native compiler and dependencies into `~/.konan` (about 1 GB). Kotlin 2.4.21 can print a warning that Xcode 27.2 is newer than the version it was tested with; this warning does not stop the build.

### 2.2 First-Time Setup Commands
Run these commands once in your terminal to ensure permissions and licenses are accepted:
```bash
# 1. Ensure the active developer directory is set to Xcode
sudo xcode-select -s /Applications/Xcode.app/Contents/Developer

# 2. Accept the Apple Developer License agreement (required for command-line builds)
sudo xcodebuild -license accept

# 3. Verify that xcodebuild is functional
xcodebuild -version
```

### 2.3 Why CocoaPods is NOT Needed
In older Kotlin Multiplatform tutorials, CocoaPods was frequently recommended. **You do not need CocoaPods for FunHouse.**
Compose Multiplatform supports direct Xcode framework embedding via the Gradle task `:composeApp:embedAndSignAppleFrameworkForXcode`. This produces a lightweight, native Xcode project with zero third-party package manager dependencies.

---

## 3. Testing Strategy: Simulator and iPhone 16

Do most of the build-and-test work on the **iOS Simulator** (3.1–3.4): it is fast, needs no signing, and covers iPhone and iPad screen sizes. Use the **iPhone 16** (3.5) to confirm what the simulator cannot show reliably: real touch, performance, audio and speech, the software keyboard, and the signed `iosArm64` build. Test on the iPhone at the end of Phase 4 and before every TestFlight upload. iPad layouts are tested only on the simulator.

### 3.1 What is the Xcode iOS Simulator?
The iOS Simulator runs real iOS system binaries compiled for macOS architecture (ARM64 on Apple Silicon). It accurately mimics:
- Screen sizes, aspect ratios, notches, Dynamic Islands, and safe-area insets.
- Touch input via mouse clicks and trackpad gestures (pan, pinch, swipe).
- Software virtual keyboard and physical keyboard pass-through.
- Dark mode vs. Light mode system appearance.
- Audio playback and Text-to-Speech (plays directly through Mac speakers/headphones).
- Localhost and local Wi-Fi networking.

### 3.2 Listing and Booting Simulators
You can control the simulator completely from the terminal:
```bash
# List all installed simulators
xcrun simctl list devices available

# Boot an iPhone 17 (or iPhone 16) simulator
xcrun simctl boot "iPhone 17"

# Open the Simulator visual window on your Mac desktop
open -a Simulator
```

### 3.3 Building and Running FunHouse on the Simulator
Once the iOS target and Xcode project are set up:
1. **Build iOS Simulator Framework via Gradle**:
   ```bash
   cd ~/valdetaro/FunHouse
   ./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
   ```
   > [!NOTE]
   > For physical device testing, use `./gradlew :composeApp:linkDebugFrameworkIosArm64`.
   > The output framework is located at: `../composeApp/build/bin/iosSimulatorArm64/debugFramework/composeApp.framework`.

2. **Build and Run via Terminal (`xcodebuild` + `simctl`)**:
   ```bash
   # Generate the Xcode project (see 6.5.3), then build for the simulator
   (cd iosApp && xcodegen)
   xcodebuild -project iosApp/iosApp.xcodeproj \
              -scheme iosApp \
              -destination 'platform=iOS Simulator,name=iPhone 17' \
              -configuration Debug \
              -derivedDataPath iosApp/build \
              build

   # Install the built .app onto the booted simulator
   # (-derivedDataPath fixes the output location; without it the .app goes to ~/Library/Developer/Xcode/DerivedData)
   xcrun simctl install booted iosApp/build/Build/Products/Debug-iphonesimulator/iosApp.app

   # Launch the app
   xcrun simctl launch booted com.gepetto.gamescollection
   ```
3. **Via Xcode GUI (Optional alternative)**:
   - Double-click `~/valdetaro/FunHouse/iosApp/iosApp.xcodeproj`.
   - At the top bar, select target: `iosApp` -> `iPhone 17 (Simulator)`.
   - Press **Cmd + R** (or click the **Play** button).

### 3.4 Key Simulator Shortcuts for Testing
- **Toggle Dark / Light Mode**: `Cmd + Shift + A`
- **Rotate Device (Landscape / Portrait)**: `Cmd + Left Arrow` or `Cmd + Right Arrow`
- **Toggle Virtual Keyboard**: `Cmd + K`
- **Home Screen**: `Cmd + Shift + H`
- **Take App Store Screenshot**: `Cmd + S` (Saves directly to Mac Desktop with pixel-perfect resolution).

### 3.5 Testing on Your iPhone 16
An app on a real iPhone must be **signed**. You do not need the paid Apple Developer Program for this: a free Apple ID gives a "Personal Team" that can sign apps for your own devices. The limits of free signing:
- The app stops opening **7 days** after installation. Build and install again to renew it.
- At most 3 apps from a free team can be installed on the device at the same time.
- No TestFlight, no App Store, and some capabilities are not available (FunHouse needs none of them for Phases 1–4).

After enrollment in the paid program (Phase 6), select the paid team instead; the app then stays valid for 1 year, and TestFlight becomes available.

#### 3.5.1 One-time setup
1. **Sign in to Xcode**: Xcode → **Settings** → **Accounts** → **+** → Apple ID. Xcode creates the "Personal Team".
2. **Find your Team ID**: in the same window, select the team; or after the first signed build, run `security find-identity -v -p codesigning` and read the 10-character ID in parentheses. The Team ID is account data: do not commit it and do not write it in this plan.
3. **Give the Team ID to the Xcode project without committing it**: create `iosApp/Configuration/Local.xcconfig`, which is in `../.gitignore`:
   ```
   // Local signing settings. Not committed (see .gitignore).
   DEVELOPMENT_TEAM = <your Team ID>
   ```
   `project.yml` loads it (6.5.3). Each development Mac needs its own copy.
4. **Connect the iPhone** to the Mac with a USB-C cable. Unlock it and tap **Trust This Computer**.
5. **Turn on Developer Mode** on the iPhone: **Settings** → **Privacy & Security** → **Developer Mode** → on, then restart and confirm. The switch appears only after the iPhone was connected to Xcode once. If it is not there, open Xcode → **Window** → **Devices and Simulators** with the iPhone connected, then look again.
6. **Device support**: the first time, Xcode copies debug files for the iPhone's iOS version (Devices and Simulators shows the progress). If Xcode says the iOS version is not supported, update Xcode or install the device support it asks for.
7. **Check that the Mac sees the iPhone**:
   ```bash
   xcrun devicectl list devices
   ```
   Note the device **Name** (used by `xcodebuild`) and **Identifier** (used by `devicectl`). After the first USB connection, the iPhone can also be used over Wi-Fi on the same network.
8. **Bundle ID conflict (free team only)**: if Xcode says `com.gepetto.gamescollection` "is not available" or is used by another team, build with a suffix for device testing only: add `FUNHOUSE_BUNDLE_ID = com.gepetto.gamescollection.dev` to `Local.xcconfig`. Do not change `project.yml` or `Base.xcconfig`. Remove the line after the paid account registers the real ID (4.2).

#### 3.5.2 Build, install and run
Xcode selects the `iosArm64` framework by itself: the pre-build script runs `embedAndSignAppleFrameworkForXcode`, which reads the Xcode SDK (`iphoneos`).
```bash
cd ~/valdetaro/FunHouse/iosApp
xcodegen
xcodebuild -project iosApp.xcodeproj -scheme iosApp \
           -destination 'platform=iOS,name=<device Name>' \
           -configuration Debug -derivedDataPath build \
           -allowProvisioningUpdates build
xcrun devicectl device install app --device <device Identifier> \
           build/Build/Products/Debug-iphoneos/iosApp.app
xcrun devicectl device process launch --device <device Identifier> com.gepetto.gamescollection
```
(Use `com.gepetto.gamescollection.dev` in the last command if you set the suffix in 3.5.1 step 8.)

Alternative in Xcode: open `iosApp.xcodeproj`, select the iPhone at the top, press **Cmd + R**. This also shows the app log (`GcLog` → `NSLog`) in the Xcode console.

**First launch only**: iOS blocks apps from an unknown developer. On the iPhone: **Settings** → **General** → **VPN & Device Management** → your Apple ID under "Developer App" → **Trust**. Then open the app again.

To build only the device framework, without Xcode: `./gradlew :composeApp:linkDebugFrameworkIosArm64`.

#### 3.5.3 What to check on the iPhone (the simulator is not enough for these)
- Launch time, and no blank screen while the game files are installed (6.2.3 warning).
- Scrolling, animation and touch in the arcade games (PaddleBall, Alien Invaders, Pinball, Retro Circuit) and Tetric buttons; frame rate on the 60 Hz screen.
- Text-to-speech (`AVSpeechSynthesizer`) with the ring/silent switch on and off, and with headphones.
- The software keyboard in text games: the input line stays visible, and the keyboard type and return key work.
- Dynamic Island and home indicator do not cover content, in portrait and landscape.
- Dark mode and light mode from **Settings** → **Display & Brightness**.
- Memory: play several games one after another; the app must not be closed by iOS. Check with Xcode → **Debug Navigator** → Memory while the app runs from Xcode.
- The app still opens after you close it and open it again, and after an iPhone restart (saved games and settings are kept).

---

## 4. Apple Developer Account & App Store Approval Process

To publish on the Apple App Store, Apple requires registration with the Apple Developer Program and compliance with App Store Review Guidelines.

### 4.1 Step 1: Enrolling in the Apple Developer Program
1. **Apple ID**: Standard Apple ID with Two-Factor Authentication (2FA) enabled.
2. **Enrollment**:
   - Option A (Easiest): Open the **Apple Developer app** on your Mac (install from Mac App Store), sign in, and tap **Enroll**.
   - Option B: Visit [developer.apple.com/programs/enroll](https://developer.apple.com/programs/enroll/).
3. **Account Types**:
   - **Individual ($99 USD / year)**: Recommended for starting immediately. Approval within 24–48 hours. Personal legal name as developer name.
   - **Organization ($99 USD / year)**: Displays studio name (e.g. "Gepetto"). Requires a free D-U-N-S Number (takes 1–2 weeks).

### 4.2 Step 2: Certificates, Identifiers, and Signing
Once enrolled:
1. **Bundle Identifier**: Register explicit App ID: `com.gepetto.gamescollection`.
2. **Xcode Automatic Signing**:
   - In Xcode -> **Settings** -> **Accounts**, sign in with your Apple ID (already done for the free team in 3.5.1).
   - `project.yml` sets `CODE_SIGN_STYLE: Automatic` and reads `DEVELOPMENT_TEAM` from `iosApp/Configuration/Local.xcconfig` (3.5.1). Put the paid team's ID there. Do not select the team in the Xcode UI: `xcodegen` regenerates the project and removes that choice.
   - If `Local.xcconfig` has the `.dev` bundle ID suffix from 3.5.1 step 8, remove it now.

### 4.3 Step 3: App Store Approval Guidelines & FunHouse Specific Gotchas

#### A. Game Collections (Guidelines 2.1 / 4.2)
- FunHouse contains 20 classic games compiled into one binary. This is an ordinary app. Guideline 4.7 (mini apps, HTML5 mini games, streaming games, emulators) does **not** apply, because no game code is downloaded or run outside the binary.
- Every game in the collection must be fully functional and stable (Guideline 2.1 — App Completeness). A game that crashes or shows an empty screen on iOS is a rejection risk; hide it on iOS until it works.

#### B. The "Simulated Gambling" Age Rating Gotcha (CRITICAL)
- FunHouse includes **Blackjack**, **Craps**, **Roulette**, **Slot Machine**, and **Poker**.
- In the App Store Connect Age Rating questionnaire, you **MUST** declare:
  - **Simulated Gambling**: Answer **"Frequent / Intense"** (or "Infrequent/Mild").
  - Apple calculates the rating from the answers. Apple's current rating scale (since 2025) is **4+, 9+, 13+, 16+, 18+** — the old 12+/17+ values no longer exist. Expect a 13+ or higher rating; read the result in App Store Connect after you answer.
  - **Crucial Note**: The app description must clearly state:
    > *"All casino games (Blackjack, Craps, Roulette, Slot Machine, Poker) are for entertainment purposes only. The app uses virtual chips and credits. No real money gambling or real prizes are offered or won."*
  - Failure to declare simulated gambling will result in immediate rejection under Guideline 2.3 (Accurate Metadata).

#### C. Intellectual Property & Copyrights (Guideline 5.2)
- **Tetric**: Not in the iOS app at all (Rev 13): `:feature:tetric` is linked only into the Android, desktop and web builds (`composeApp/.../models/PlatformOnlyGames.kt`). On the other platforms it stays hidden by default (secret game).
- **Classic Games**: Colossal Cave Adventure, Eliza, Castle, Wander, Dinkum, Chimaera, etc., are covered under open-source licenses (BSD, GNU, public domain). The existing in-app "About" and license files (`bsdlicense.txt`, `gnulicense.txt`, `funhouselicense.txt`, `islandlicense.txt`) provide legal attribution.

#### D. Privacy Policy & App Nutrition Labels (Guideline 5.1)
- Host `privacy_en.md` (and localized variants) on a public website.
- In App Store Connect App Privacy: Declare "Data Not Collected" (unless you wire AdMob/Analytics in Phase 5).
  - This is correct only while `gcadslib` is a no-op on iOS (see 6.1.4). On Android, FunHouse sends Firebase Analytics events (`AnalyticsTracker.logScreenView` in `FunHouseIntentProcessor`). If Phase 5A wires Firebase Analytics on iOS, change this answer (Usage Data, Diagnostics) and the privacy policy before the next upload.

#### E. Mandatory `Info.plist` Keys
```xml
<!-- Avoid complex US export compliance questionnaires -->
<key>ITSAppUsesNonExemptEncryption</key>
<false/>

<!-- Local network permission (multiplayer, Rev 11: in project.yml; NSBonjourServices is not needed because discovery uses a subnet scan) -->
<key>NSLocalNetworkUsageDescription</key>
<string>FunHouse uses the local network to discover and connect with other players for multiplayer adventure games.</string>
<key>NSBonjourServices</key>
<array>
    <!-- Must match the Android NSD type in NsdHelper.kt ("_funhouse-game._tcp.") -->
    <string>_funhouse-game._tcp</string>
</array>
```
> [!NOTE]
> The local network keys are only needed when iOS multiplayer is implemented. Phase 2 uses stubs for sockets and discovery, so leave these keys out of the first builds.

#### E.2 Mandatory Privacy Manifest (`PrivacyInfo.xcprivacy`)
Since May 2024 Apple rejects uploads that use "required reason" APIs without a privacy manifest. FunHouse (through `gcadslib` and `gepetto-utils`) uses:
- `NSUserDefaults` (`checkFirstRun` in ads-lib) → category `NSPrivacyAccessedAPICategoryUserDefaults`, reason `CA92.1`.
- File timestamps (`NSFileModificationDate` in `PlatformFile.lastModified`) → category `NSPrivacyAccessedAPICategoryFileTimestamp`, reason `C617.1`.

Add `../iosApp/iosApp/PrivacyInfo.xcprivacy` to the app target:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>NSPrivacyTracking</key>
    <false/>
    <key>NSPrivacyCollectedDataTypes</key>
    <array/>
    <key>NSPrivacyAccessedAPITypes</key>
    <array>
        <dict>
            <key>NSPrivacyAccessedAPIType</key>
            <string>NSPrivacyAccessedAPICategoryUserDefaults</string>
            <key>NSPrivacyAccessedAPITypeReasons</key>
            <array><string>CA92.1</string></array>
        </dict>
        <dict>
            <key>NSPrivacyAccessedAPIType</key>
            <string>NSPrivacyAccessedAPICategoryFileTimestamp</string>
            <key>NSPrivacyAccessedAPITypeReasons</key>
            <array><string>C617.1</string></array>
        </dict>
    </array>
</dict>
</plist>
```
Update this file in Phase 5 if AdMob is added (the Google SDK ships its own manifest, but `NSPrivacyTracking` and collected data types for the app must then be updated).

#### F. App Store Assets
- **App Icon**: 1024x1024 PNG (no transparency, square corners — iOS applies corner rounding automatically).
- **Screenshots**:
  - 6.9-inch iPhone (iPhone 17 Pro Max simulator) — 1320 x 2868 px (the 6.9" set is the required iPhone set; smaller sizes are scaled from it).
  - 13-inch iPad — 2064 x 2752 px (or 2048 x 2732 px), required only if iPad is supported.
  - Check the current required sizes in App Store Connect before capture.
  - Can be captured directly from Xcode Simulator (`Cmd + S`).

#### G. Google AdMob & App Store Privacy / ATT Compliance (Mandatory for iOS Monetization)
1. **App Tracking Transparency (ATT) — Guideline 5.1.2**:
   - `Info.plist` key: `NSUserTrackingUsageDescription`.
   - Native ATT authorization dialog must be presented before requesting personalized ads.
2. **`GADApplicationIdentifier` in `Info.plist` (CRITICAL CRASH RISK)**:
   - Google AdMob on iOS **will crash on launch** with `NSInvalidArgumentException` if `GADApplicationIdentifier` is missing.
3. **SKAdNetwork Identifiers**: Must be added to `Info.plist`.
4. **Consent (EEA/UK)**: Google requires a certified consent platform for personalized ads in the EEA/UK. Use Google's User Messaging Platform (UMP) SDK and show its form before the ATT prompt.

---

## 5. Architectural Dependency Graph & Strategy

```
+---------------------------------------------------------------------------------------+
|                                      ~/valdetaro                                      |
+---------------------------------------------------------------------------------------+
                                           |
         +---------------------------------+---------------------------------+
         |                                                                   |
         v                                                                   v
 [GepettoLabs/* (4 projects)] [DONE, 0.7 open]                      [FunHouse Project]
  Step 0.1: circum         (no deps)                                 Step 1: shared:common
  Step 0.2: gclog          (no deps)                                         (iOS actuals + runtime shims)
  Step 0.3: gepetto-utils  (depends on circum)                               |
  Step 0.4: ads-lib        (depends on gepetto-utils & gclog)                v
         |                                                           Step 2: 20 Feature Game Modules
         +------------- Maven Central (mavenLocal optional) ---------> Step 3: funhouse-engine-kotlin
                                                                             |
                                                                             v
                                                                     Step 4: composeApp (framework)
                                                                             |
                                                                             v
                                                                     Step 5: iosApp (Xcode shell)
```

### Execution Strategy
1. **Phase 0 (Foundation) [DONE, except 0.7]**: iOS targets added to the 4 libraries under `GepettoLabs/` in dependency order (`circum` -> `gclog` -> `gepetto-utils` -> `ads-lib`, as in `GepettoLabs/publishlocal`) and published (mavenLocal and Maven Central). Open item 0.7: republish `gepetto-utils` and `ads-lib` with internal dependency versions that have iOS artifacts.
2. **Phase 1 (Core Models & Shims)**: Bump the FunHouse library pins (1.0). Add iOS targets to `:shared:common` and implement native iOS actuals (TTS, files, time, sound) PLUS Java/Android runtime shims (`java.io.File`, `BufferedReader`, `Thread.sleep`, `Random`).
3. **Phase 2 (Game Features)**: Add iOS targets to all 20 `:feature:*` modules and provide iOS actuals for `funhouse-engine-kotlin`.
4. **Phase 3 (App Shell)**: Add iOS static framework target to `:composeApp` and generate the `iosApp` Xcode project.
5. **Phase 4 (Asset Pipeline & Simulator Testing)**: Verify asset file installation and test on iOS simulator.
6. **Phase 5 (Analytics & Monetization)**: Replace the iOS no-ops in `gcadslib`. 5A: Firebase Analytics (FunHouse uses it on Android). 5B: AdMob. FunHouse shows native ads on Android, so 5B is needed (section 6.7, BUG-035). Both need library work in `GepettoLabs/ads-lib` and app work in `iosApp` (when ready).
7. **Phase 6 (Distribution)**: Prepare App Store metadata, screenshots, and archive.

---

## 6. Detailed Technical Specification by Module

#### 6.1 Step 0: Shared Libraries (`GepettoLabs`) KMP iOS Support [COMPLETED & PUBLISHED]
Path: `~/valdetaro/GepettoLabs/{circum,gclog,gepetto-utils,ads-lib}` — four **standalone** Gradle projects (each has its own `gradlew` and `../gradle/libs.versions.toml`). The text below records the work as it was done in Rev 5, when the libraries were still one multi-module project at `~/valdetaro/gepetto-utils`; that directory no longer exists. Module paths such as `circum/build.gradle.kts` now mean `GepettoLabs/circum/circum/build.gradle.kts`.

> [!NOTE]
> **Phase 0 Status: COMPLETE & PUBLISHED TO MAVENLOCAL (2026-09-18)**  
> All 4 shared libraries in `gepetto-utils` have been updated with modern Apple iOS targets (`iosArm64`, `iosSimulatorArm64`), all 15 native iOS actual files implemented, all compilation targets verified cleanly, and published to `~/.m2/repository/club/gepetto/`.
> 
> **Published Version Coordinates**:
> - `club.gepetto:circum:2.1.1`
> - `club.gepetto:gepetto-utils:2.1.1`
> - `club.gepetto:gclog:0.1.1`
> - `club.gepetto:gcadslib:0.4.1`

> [!IMPORTANT]
> **Current state (Rev 7, 2026-11-22)** — the version list above is historical. The 2.1.1 / 0.1.1 / 0.4.1 artifacts on Maven Central do **not** contain iOS variants. The first versions on Maven Central with iOS variants are `circum 2.1.2`, `gclog 0.1.2`, `gepetto-utils 2.1.2` (latest `2.1.3`) and `gcadslib 0.4.2`.
>
> Open gap: the library catalogs were not updated when the iOS versions were published. `GepettoLabs/gepetto-utils/gradle/libs.versions.toml` still has `circumVersion = "2.1.1"`, and `GepettoLabs/ads-lib/gradle/libs.versions.toml` still has `gepettoUtilsVersion = "2.1.2"` and `gcLogVersion = "0.1.1"`. These old versions are in the published `.module` and `.pom` files of the iOS artifacts. Step 0.7 corrects this.
>
> What works on iOS today, per library:
> | Library | iOS state |
> |---|---|
> | `circum` | Complete (`runOnMainThread` on the main dispatch queue). |
> | `gclog` | Complete (`NSLog`). |
> | `gepetto-utils` | Complete for FunHouse. QR scanner is a placeholder (FunHouse does not use it). |
> | `gcadslib` | **No-op.** All ad composables draw nothing; `initMobileAds`, `initAnalytics`, `initAnalyticsAndAds` and all `AnalyticsTracker` methods are empty. Only `checkFirstRun` works (`NSUserDefaults`). See Phase 5. |

#### Target Architecture Decision: Modern Apple Silicon
Compose Multiplatform 1.12.x and AndroidX Lifecycle 2.11.x no longer publish `iosX64` binaries (re-checked 2026-11-22: on Maven Central the last `org.jetbrains.compose.ui:ui-uikitx64` is 1.10.3, while `ui-iossimulatorarm64` goes up to 1.13.0-rc01). Attempting to declare `iosX64()` results in Gradle dependency resolution failure. Modern iOS development is 100% ARM64:
- `iosSimulatorArm64()`: Apple Silicon Macs running iOS Simulator (iPhone 17, iOS 26.5)
- `iosArm64()`: Physical 64-bit iPhone and iPad hardware

#### Build Dependency Sequence
Correct dependency order (matches `GepettoLabs/publishlocal`):
1. `circum` (no internal deps)
2. `gclog` (no internal deps — it does **not** depend on gepetto-utils)
3. `gepetto-utils` (depends on `circum`)
4. `ads-lib` (depends on `gepetto-utils` and `gclog`)

---

#### 6.1.1 `:circum` Module
- **`circum/build.gradle.kts`**: Added `iosArm64()` and `iosSimulatorArm64()`.
- **`circum/src/iosMain/kotlin/club/gepetto/circum/CircumIntentProcessorFunctions.ios.kt`**:
  ```kotlin
  package club.gepetto.circum

  import platform.darwin.dispatch_async
  import platform.darwin.dispatch_get_main_queue

  internal actual fun runOnMainThread(action: () -> Unit) {
      dispatch_async(dispatch_get_main_queue()) {
          action()
      }
  }
  ```

---

#### 6.1.2 `:gepetto-utils` Module
- **`gepetto-utils/build.gradle.kts`**:
  - Configured `applyDefaultHierarchyTemplate()` inside `kotlin { ... }`.
  - Added `iosArm64()` and `iosSimulatorArm64()`.
  - Added `named("iosMain") { dependencies { implementation(libs.ktor.client.darwin) } }`.
- **`../gradle/libs.versions.toml`**:
  - Added `ktor-client-darwin = { module = "io.ktor:ktor-client-darwin", version.ref = "ktorClientCore" }`.
  - Synced library version properties: `circumVersion = "2.1.1"`, `gepettoUtilsVersion = "2.1.1"`, `gcLogVersion = "0.1.1"`, `gepettoAdsLib = "0.4.1"`.
- **Created 11 iOS Actual Files in `gepetto-utils/src/iosMain/kotlin/`**:
  1. `club/gepetto/composeutils/PlatformFile.ios.kt`: Complete iOS file system actual using `NSFileManager` and `NSData`. Includes `@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)`, empty byte array guard before `pinned.addressOf(0)`, and path normalization in constructors and `parentFile`.
  2. `club/gepetto/composeutils/PlatformBitmap.ios.kt`: `actual class PlatformBitmap(val imageBitmap: ImageBitmap)` with `toImageBitmap()` extension.
  3. `club/gepetto/composeutils/PlatformHttpClient.ios.kt`: `createPlatformHttpClient` configured with `Darwin` engine.
  4. `club/gepetto/composeutils/GcCurrentTimeMillis.ios.kt`: `gcCurrentTimeMillis()` via `(NSDate().timeIntervalSince1970 * 1000.0).toLong()`.
  5. `club/gepetto/composeutils/Actuals.ios.kt`: `Context`, `QrCodeView`, `isAndroidPlatform = false`, `BackHandler`, drawable/asset stubs, and `textAsBitmap`.
  6. `club/gepetto/composeutils/GcQrCodeScanner.ios.kt`: Composable UI placeholder for iOS QR scanning.
  7. `club/gepetto/composeutils/image/ImageActuals.ios.kt`: `LegacyImageResource`, `GcFullImagePopup`, and Coil3 `gCnewImageLoader(PlatformContext.INSTANCE)`.
  8. `club/gepetto/composeutils/webpage/WebComposeUtils.ios.kt`: `GcHtmlView`, `GcHtmlText`, and `GcHtmlFile`.
  9. `club/gepetto/utils/Dispatcher.ios.kt`: `actual val ioDispatcher: CoroutineDispatcher = Dispatchers.Default`.
  10. `club/gepetto/utils/Utils.ios.kt`: `gCSpeak` using lazy `AVSpeechSynthesizer()` to prevent audio engine initialization before app runloop is active; `isRunningOnChromebook = false`.
  11. `club/gepetto/utils/GcAppInfo.ios.kt`: `actual object GcAppInfo` application metadata holder.

---

#### 6.1.3 `:gclog` Module
- **`gclog/build.gradle.kts`**: Added `iosArm64()` and `iosSimulatorArm64()`.
- **`gclog/src/iosMain/kotlin/club/gepetto/GcLog.kt`**:
  - Implemented under `package club.gepetto` (matching common expect package).
  - Implemented `formatString` with regex specifier replacement (`%[\\d\\.]*[a-zA-Z]`), `getStackTag() = "GcLogIos"`, and format-string-safe `NSLog("%s", fullMessage)`.

---

#### 6.1.4 `:ads-lib` Module
- **`ads-lib/build.gradle.kts`**: Added `iosArm64()` and `iosSimulatorArm64()`.
- **`ads-lib/src/iosMain/kotlin/club/gepetto/gcadslib/Actuals.ios.kt`**:
  - Implemented `Bundle`, `initMobileAds`, `initAnalytics`, `initAnalyticsAndAds`.
  - Implemented persistent first-launch detection in `checkFirstRun(context)` via `NSUserDefaults.standardUserDefaults`.
  - Implemented `actual object AnalyticsTracker` with all tracking methods.
- **`ads-lib/src/iosMain/kotlin/club/gepetto/gcadslib/ui/ActualsUi.ios.kt`**:
  - Implemented `NativeAd`, `AdInterstitial`, `InterstitialAd`, and composable stubs for all ad sizes (`QuarterScreen`, `EightScreen`, `HalfScreen`, `Banner`, `LargeBanner`, `FullBanner`, `Leaderboard`, `MediumRectangle`, `AdNative`, `AdBanner`, `AdBannerAdaptive`, `GcAd`).

> [!NOTE]
> "Implemented" above means "compiles". Except for `checkFirstRun`, every `ads-lib` iOS function has an empty body: no ads show and no analytics events are sent. This is acceptable for Phases 1–4 (on iOS, the ad slots are empty and `AnalyticsTracker.logScreenView` does nothing). Phase 5 replaces the no-ops. Rev 9 said "FunHouse shows no ads"; this was wrong: FunHouse shows native ads on Android in 6 places (BUG-035, section 6.7).
>
> Do not try to call the Google Mobile Ads or Firebase iOS SDKs directly from `ads-lib` Kotlin code. They are Swift/Objective-C packages that the app links through Swift Package Manager; a published Kotlin library cannot link them without a cinterop setup that every consumer would have to repeat. Use the bridge design in Phase 5: `ads-lib` declares a Kotlin interface, and Swift code in `iosApp` implements it with the SDK and registers it at startup.

---

#### 6.1.5 Publishing to `mavenLocal()` & Target Verification
- **Publish Command (current layout)**:
  ```bash
  cd ~/valdetaro/GepettoLabs
  ./publishlocal
  ```
  (`publishlocal` runs `./gradlew publishToMavenLocal` in `circum`, `gclog`, `gepetto-utils`, `ads-lib`, in that order.) In Rev 5 all 4 modules were published (`BUILD SUCCESSFUL in 46s`). Verified presence of both `iossimulatorarm64` and `iosarm64` klib, metadata, and POM files under `~/.m2/repository/club/gepetto/`.

- **Regression & iOS Verification**:
  ```bash
  # Existing targets (Android, Desktop, WasmJs)
  ./gradlew --no-daemon compileDebugKotlinAndroid compileKotlinDesktop compileKotlinWasmJs
  # Result: BUILD SUCCESSFUL in 19s

  # iOS targets across all 4 modules
  ./gradlew --no-daemon compileKotlinIosSimulatorArm64 compileKotlinIosArm64
  # Result: BUILD SUCCESSFUL in 6s
  ```

---

## 6.2 Step 1: FunHouse `:shared:common` Module & Runtime Shims
Path: `~/valdetaro/FunHouse/shared/common`

### 6.2.0 Library Versions (do this first)
`FunHouse/gradle/libs.versions.toml` already uses library versions that have iOS artifacts (done in the dependency upgrade, commit `e7cc007`):
```toml
gepettoUtilsVersion = "2.1.3"
gcLogVersion = "0.1.2"
gepettoAdsLib = "0.4.2"
circumVersion = "2.1.2"
```
Until step 0.7 is published, `../shared/common` must also declare `circum` and `gclog` directly, so that Gradle selects `circum 2.1.2` and `gclog 0.1.2` instead of the `2.1.1` / `0.1.1` that `gepetto-utils 2.1.3` and `gcadslib 0.4.2` request. Done 2026-11-22: `shared/common/build.gradle.kts` `commonMain` has `api(libs.gepetto.gclog)` and `api(libs.circum)`. (`composeApp` also declares `libs.circum`.) After step 0.7, bump to the republished versions; the extra `api(libs.circum)` can then stay or go.

Check the result after step 1.1 adds the iOS targets:
```bash
./gradlew :shared:common:dependencies --configuration iosSimulatorArm64CompileKlibraries | grep club.gepetto
```
Every `club.gepetto` line must resolve to a version from the table (look for `2.1.1 -> 2.1.2` and `0.1.1 -> 0.1.2`), with no `FAILED`.

Run the regression check in step 1.10 after the bump: the new library versions also apply to Android, Desktop and Web.

### 6.2.1 `../build.gradle.kts` Updates
Add iOS targets to `../shared/common/build.gradle.kts`.
> [!IMPORTANT]
> Do NOT add `binaries.framework` here. Only `:composeApp` produces the final application framework.
> Put `-Xallow-kotlin-package` in the **top-level** `kotlin { compilerOptions { ... } }` block, NOT on each iOS target (BUG-023). With two iOS targets, the shared `iosMain` folder is also compiled by the metadata task `compileIosMainKotlinMetadata`. A per-target flag does not reach that task, and it fails with "Only the Kotlin standard library is allowed to use the 'kotlin' package". (Reproduced with Kotlin 2.4.21 on 2026-11-30; the top-level form compiled cleanly.) The flag is harmless for the Android and desktop compilations. Keep the existing flag inside `wasmJs { }` as it is.

```kotlin
kotlin {
    // Applies to all compilations, including the shared iosMain metadata compilation (BUG-023).
    compilerOptions {
        freeCompilerArgs.add("-Xallow-kotlin-package")
    }

    androidTarget { ... }
    jvm("desktop") { ... }
    wasmJs { ... }   // unchanged

    // iosX64 is NOT supported by Compose 1.12.x / Lifecycle 2.11.x (BUG-011) — do not add it.
    iosArm64()
    iosSimulatorArm64()
}
```

> [!NOTE]
> Every iOS source file below that calls Foundation or `kotlinx.cinterop` starts with
> `@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)`.
> `NSString.create(...)` and `NSData.create(...)` can require `BetaInteropApi`; an opt-in that is not needed is harmless.

### 6.2.2 Critical Runtime Shims in `../shared/common/src/iosMain/kotlin`
Game modules use JVM APIs (`java.io.*`, `java.util.Random`, `Thread`, `Math`, `System`, `removeIf`, `ticker`) in `commonMain`. The web build already solves this with shims in `../shared/common/src/wasmJsMain/kotlin`. The iOS shims follow the same packages and the same API surface. **Rule: every public declaration in the wasm shims that common code uses must also exist in the iOS shims.** Before Phase 2, diff the two folders.

Usages in common code that the shims must cover (found 2026-11-13):
| API | Used in |
|---|---|
| `java.io.File`, `BufferedReader`, `BufferedWriter`, `FileReader`, `IOException`, `Serializable` | many modules (14 `import java.io.File`) |
| `java.io.*` wildcard: `StreamTokenizer`, `FileWriter`, `PrintWriter` | `AdventureKotlin.kt:11` (`import java.io.*`), `StreamTokenizer` at `AdventureKotlin.kt:703` (BUG-024) |
| `File.printWriter().use { writer.println(...) }` | `WizardsCastleKotlin.kt:1651` |
| `java.util.Random(seed)` | `ChimaeraKotlin.kt:543`, `WizardsCastleKotlin.kt:716` |
| `Thread.sleep` | castle, chimaera, colossal-cave, dinkum, wizards-castle, `FunHouseIntentProcessor.kt:400` |
| `InterruptedException("…")` (String constructor) | `CastleKotlin.kt:1084` and the other `myExit` functions |
| `System.err.println` | `AdventureKotlin.kt:345` |
| `Math.abs/min/max` (Int), `Math.toRadians` | chess `ChessAI.kt`, dinkum, `PinballView.kt:443` |
| `MutableCollection.removeIf` | `InvadersView.kt:154` |
| `kotlinx.coroutines.channels.ticker` (JVM-only API) | tetric `GameButton.kt:50` |
| `android.content.Context`, `android.media.*`, `SuppressLint`, `LocalContext` | various |

`kotlinx.coroutines.IO` does **not** need a shim on iOS: `Dispatchers.IO` is public on Kotlin/Native (import `kotlinx.coroutines.IO`, as `FunHouseIntentProcessor` already does). Do **not** copy `wasmJsMain/kotlin/kotlinx/coroutines/DispatchersIO.kt` to iOS — it would clash with the real declaration.

`kotlin.concurrent.thread` and `java.util.concurrent.LinkedBlockingQueue` exist in the wasm shims but are not used by common code today (games use coroutines and `GcInputQueue`). Do not port them unless a compile error asks for them. The same applies to the wasm-only `Thread` companion helpers `setCurrentThread`, `register` and `interruptAll` (they exist only to support the wasm `thread {}` shim; checked 2026-11-30, no common code calls them).

Threading note: text games run their loop in `CoroutineScope(Dispatchers.Default)`, so a blocking `Thread.sleep` (via `usleep`) blocks a worker thread, not the UI thread. This matches desktop behavior.

#### A. `java/io/File.kt`:
> [!IMPORTANT]
> Start from a copy of `../shared/common/src/wasmJsMain/kotlin/java/io/File.kt` and change only the storage calls (`FileImpl`). Keep every other declaration from the wasm file, including `StreamTokenizer` (Colossal Cave needs it — BUG-024) and all `PrintWriter.println` overloads. The listing below is the complete iOS result.

```kotlin
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)
package java.io

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.*

interface Serializable

interface File {
    val path: String
    val absolutePath: String
    val isAbsolute: Boolean
    val name: String
    fun exists(): Boolean
    fun mkdir(): Boolean
    fun mkdirs(): Boolean
    fun delete(): Boolean
    fun readText(): String
    fun writeText(text: String)
    fun readBytes(): ByteArray
    fun bufferedReader(): BufferedReader
    fun bufferedWriter(): BufferedWriter
    fun copyTo(target: File, overwrite: Boolean = false): File
    fun forEachLine(action: (String) -> Unit)
    fun printWriter(): PrintWriter
}

class FileImpl(override val path: String) : File {
    override val absolutePath: String get() = path
    override val isAbsolute: Boolean get() = path.startsWith("/")
    override val name: String get() = path.substringAfterLast('/')

    override fun exists(): Boolean = NSFileManager.defaultManager.fileExistsAtPath(path)
    override fun mkdir(): Boolean =
        NSFileManager.defaultManager.createDirectoryAtPath(path, withIntermediateDirectories = false, attributes = null, error = null)
    override fun mkdirs(): Boolean =
        NSFileManager.defaultManager.createDirectoryAtPath(path, withIntermediateDirectories = true, attributes = null, error = null)
    override fun delete(): Boolean = NSFileManager.defaultManager.removeItemAtPath(path, error = null)

    override fun readText(): String {
        val data = NSData.dataWithContentsOfFile(path) ?: return ""
        return NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString() ?: ""
    }

    override fun writeText(text: String) {
        val nsStr = NSString.create(string = text)
        nsStr.writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
    }

    // Binary-safe: do NOT go through readText() (it corrupts images and other binary files).
    override fun readBytes(): ByteArray {
        val data = NSData.dataWithContentsOfFile(path) ?: return ByteArray(0)
        val size = data.length.toInt()
        if (size == 0) return ByteArray(0)
        return ByteArray(size).apply {
            usePinned { pinned -> platform.posix.memcpy(pinned.addressOf(0), data.bytes, data.length) }
        }
    }
    override fun bufferedReader(): BufferedReader = BufferedReader(this)
    override fun bufferedWriter(): BufferedWriter = BufferedWriter(this)
    // Binary-safe copy through NSFileManager.
    override fun copyTo(target: File, overwrite: Boolean): File {
        val fm = NSFileManager.defaultManager
        if (fm.fileExistsAtPath(target.path)) {
            if (!overwrite) return target
            fm.removeItemAtPath(target.path, error = null)
        }
        fm.copyItemAtPath(path, toPath = target.path, error = null)
        return target
    }
    override fun forEachLine(action: (String) -> Unit) {
        val text = readText()
        if (text.isNotEmpty()) text.lines().forEach(action)
    }
    override fun printWriter(): PrintWriter = PrintWriter(this)
}

fun File(path: String): File = FileImpl(path)
fun File(parent: String?, child: String): File = FileImpl(if (parent != null) "$parent/$child" else child)
fun File(parent: File?, child: String): File = FileImpl(if (parent != null) "${parent.path}/$child" else child)

class FileReader(val file: File)
class FileWriter(val file: File)

class IOException : Exception {
    constructor() : super()
    constructor(message: String) : super(message)
    constructor(message: String, cause: Throwable) : super(message, cause)
    constructor(cause: Throwable) : super(cause)
}

class BufferedReader(val source: Any) : AutoCloseable {
    private val content: String = when (source) {
        is FileReader -> source.file.readText()
        is File -> source.readText()
        else -> ""
    }
    private val lines = content.lines()
    private var index = 0
    private var charIndex = 0

    fun readLine(): String? = if (index < lines.size) lines[index++] else null
    fun read(): Int = if (charIndex < content.length) content[charIndex++].code else -1
    override fun close() {}
}

class BufferedWriter(val source: Any?) : AutoCloseable {
    private val file: File? = when (source) {
        is FileWriter -> source.file
        is File -> source
        else -> null
    }
    private val sb = StringBuilder()
    fun write(str: String) { sb.append(str) }
    fun newLine() { sb.append("\n") }
    override fun close() { file?.writeText(sb.toString()) }
    fun flush() { file?.writeText(sb.toString()) }
}

class PrintWriter(val source: Any?) : AutoCloseable {
    private val file: File? = when (source) {
        is File -> source
        else -> null
    }
    private val sb = StringBuilder()
    fun println(x: Any?) { sb.append(x.toString()).append("\n") }
    fun println(x: String?) { sb.append(x ?: "null").append("\n") }
    fun println(x: Int) { sb.append(x).append("\n") }
    fun println(x: Long) { sb.append(x).append("\n") }
    fun println(x: Double) { sb.append(x).append("\n") }
    fun println(x: Float) { sb.append(x).append("\n") }
    fun println(x: Char) { sb.append(x).append("\n") }
    fun println(x: Boolean) { sb.append(x).append("\n") }
    override fun close() { file?.writeText(sb.toString()) }
}

// Copied from the wasm shim. Used by AdventureKotlin.quickIO() (import java.io.*).
class StreamTokenizer(val reader: BufferedReader) {
    private var tokens: List<String> = emptyList()
    private var tokenIndex = 0

    var sval: String = "0"
    var tval: Int = 0
    var nval: Double = 0.0

    fun resetSyntax() {}
    fun whitespaceChars(low: Int, hi: Int) {}
    fun wordChars(low: Int, hi: Int) {}

    fun nextToken(): Int {
        if (tokens.isEmpty()) {
            val builder = StringBuilder()
            var c = reader.read()
            while (c != -1) {
                builder.append(c.toChar())
                c = reader.read()
            }
            tokens = builder.toString().split(Regex("\\s+")).filter { it.isNotEmpty() }
        }
        if (tokenIndex < tokens.size) {
            sval = tokens[tokenIndex++]
            return 0
        }
        sval = "0"
        return -1
    }
}
```

#### B. `java/util/Random.kt`:
```kotlin
package java.util

import kotlin.random.Random as KotlinRandom

// The seed MUST be honored: Chimaera and Wizard's Castle create seeded generators.
// (The sequence differs from java.util.Random's LCG, but the same seed gives the same sequence on iOS.)
class Random {
    private val rnd: KotlinRandom
    constructor() { rnd = KotlinRandom.Default }
    constructor(seed: Long) { rnd = KotlinRandom(seed) }
    fun nextInt(): Int = rnd.nextInt()
    fun nextInt(bound: Int): Int = rnd.nextInt(bound)
    fun nextDouble(): Double = rnd.nextDouble()
    fun nextFloat(): Float = rnd.nextFloat()
    fun nextLong(): Long = rnd.nextLong()
    fun nextBoolean(): Boolean = rnd.nextBoolean()
}

class Locale {
    companion object { fun getDefault(): Locale = Locale() }
    val language: String get() = "en"
}
```

#### C. `kotlin/SystemAndThread.kt`:
```kotlin
package kotlin

import java.io.PrintWriter
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import kotlin.math.pow as kotlinPow
import kotlin.math.round as kotlinRound

class Thread {
    private var interrupted = false
    fun interrupt() { interrupted = true }
    val isInterrupted: Boolean get() = interrupted

    companion object {
        fun sleep(millis: Long) {
            if (millis <= 0) return
            // Sleep in chunks below 1 s: usleep() may reject values >= 1,000,000 µs.
            var remaining = millis
            while (remaining > 0) {
                val chunk = minOf(remaining, 900L)
                platform.posix.usleep((chunk * 1000L).toUInt())
                remaining -= chunk
            }
        }
        fun currentThread(): Thread = Thread()
    }
}

// Games call both forms, e.g. throw InterruptedException("Game Restarted") in CastleKotlin.myExit().
class InterruptedException : Exception {
    constructor() : super()
    constructor(message: String) : super(message)
}

object System {
    fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()
    val err = PrintWriter(null)   // used by AdventureKotlin.kt (System.err.println)
    fun exit(status: Int) {}
}

// Same surface as wasmJsMain/kotlin/kotlin/SystemAndThread.kt
object Math {
    fun abs(x: Int): Int = kotlin.math.abs(x)
    fun abs(x: Long): Long = kotlin.math.abs(x)
    fun abs(x: Float): Float = kotlin.math.abs(x)
    fun abs(x: Double): Double = kotlin.math.abs(x)
    fun min(a: Int, b: Int): Int = kotlin.math.min(a, b)
    fun min(a: Long, b: Long): Long = kotlin.math.min(a, b)
    fun min(a: Float, b: Float): Float = kotlin.math.min(a, b)
    fun min(a: Double, b: Double): Double = kotlin.math.min(a, b)
    fun max(a: Int, b: Int): Int = kotlin.math.max(a, b)
    fun max(a: Long, b: Long): Long = kotlin.math.max(a, b)
    fun max(a: Float, b: Float): Float = kotlin.math.max(a, b)
    fun max(a: Double, b: Double): Double = kotlin.math.max(a, b)
    fun pow(a: Double, b: Double): Double = a.kotlinPow(b)
    fun sqrt(x: Double): Double = kotlin.math.sqrt(x)
    fun random(): Double = kotlin.random.Random.nextDouble()
    fun round(x: Double): Long = kotlinRound(x).toLong()
    fun floor(x: Double): Double = kotlin.math.floor(x)
    fun ceil(x: Double): Double = kotlin.math.ceil(x)
    fun toRadians(angdeg: Double): Double = angdeg / 180.0 * kotlin.math.PI   // PinballView.kt
}
```

#### C.2 `kotlin/collections/CollectionsCompat.kt` (copy of the wasm shim — used by `InvadersView.kt`):
```kotlin
package kotlin.collections

inline fun <T> MutableCollection<T>.removeIf(filter: (T) -> Boolean): Boolean {
    val iterator = iterator()
    var removed = false
    while (iterator.hasNext()) {
        if (filter(iterator.next())) { iterator.remove(); removed = true }
    }
    return removed
}
```

#### C.3 `kotlinx/coroutines/channels/TickerShim.kt` (copy of the wasm shim — `ticker` is JVM-only; used by tetric `GameButton.kt`):
```kotlin
package kotlinx.coroutines.channels

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.ObsoleteCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@ObsoleteCoroutinesApi
fun ticker(
    delayMillis: Long,
    initialDelayMillis: Long = 0,
    context: kotlin.coroutines.CoroutineContext = kotlin.coroutines.EmptyCoroutineContext,
    mode: Any? = null
): ReceiveChannel<Unit> {
    val channel = Channel<Unit>(Channel.CONFLATED)
    @OptIn(DelicateCoroutinesApi::class)
    GlobalScope.launch(context) {
        delay(initialDelayMillis)
        while (true) { channel.send(Unit); delay(delayMillis) }
    }
    return channel
}
```
> [!NOTE]
> This shim (like the wasm one) never stops the coroutine after `channel.cancel()`; `send` then throws and ends it. That matches web behavior, so keep it for parity.

#### D. `android/` and `androidx/` shims:
- `android/content/Context.kt`:
  ```kotlin
  package android.content
  class Context { val resources: Resources = Resources() }
  class Resources { fun getIdentifier(name: String, defType: String, defPackage: String): Int = 0 }
  ```
- `android/media/MediaMocks.kt`:
  ```kotlin
  package android.media
  object AudioManager { const val STREAM_MUSIC = 3 }
  class SoundPool {
      fun load(context: Any?, resId: Int, priority: Int): Int = 0
      fun play(soundID: Int, leftVolume: Float, rightVolume: Float, priority: Int, loop: Int, rate: Float): Int = 0
      fun release() {}
      class Builder { fun setMaxStreams(maxStreams: Int): Builder = this; fun build(): SoundPool = SoundPool() }
  }
  ```
- `android/annotation/SuppressLint.kt` (same as the wasm and desktop shims; used as `@SuppressLint("StaticFieldLeak")` on `object SoundUtil` in tetric):
  ```kotlin
  package android.annotation
  annotation class SuppressLint(val value: String)
  ```
- `androidx/compose/ui/platform/LocalContext.kt`:
  ```kotlin
  package androidx.compose.ui.platform
  import androidx.compose.runtime.Composable
  object LocalContext { val current: Any? @Composable get() = null }
  ```

### 6.2.3 Platform Helpers & Game Sounds Actuals
> [!NOTE]
> Implemented on 2026-11-30 (Rev 10). The code in `../shared/common/src/iosMain` is now the source of truth; small differences from the listings below: `loadImageBitmapFromFile` uses the common `decodeToImageBitmap()` (Compose Resources) instead of Skia, and the terminal-text functions are no-ops as on desktop.

All paths below are under `../shared/common/src/iosMain/kotlin`, in the same folders as the desktop and wasm actuals.

1. `com/funhouse/shared/common/utils/PlatformHelpersIos.kt`:

Behavior to match (from `desktopMain/.../PlatformHelpersDesktop.kt`):
- `readAssetFile` reads the files **bundled with the app**, not the installed copies (BUG-029). Some files are read but never installed: `dictionary.txt` (Hangman, `HangmanKotlin.kt:143`). If `readAssetFile` returns `null`, Hangman uses the word "randomize" every time. The FunHouse engine first asks for `"funhouse/<name>.csv"` and then for `"<name>.csv"` (`GengameKotlin.kt:780`); the first call must return `null`, not throw.
- `saveTextToFile` creates the parent folder (callers pass `"funhouse/<file>"`).
- `isLocalWebSocketSupported = false` (BUG-027). `true` shows the Multiplayer category (`NavigationButtons.kt:54`), but sockets and discovery are stubs on iOS (6.4.2). Set it to `true` only when iOS multiplayer is implemented.

```kotlin
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)
package com.funhouse.shared.common.utils

import com.funhouse.shared.common.AppData
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.Foundation.*
import org.jetbrains.skia.Image
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi
import com.funhouse.shared.common.generated.resources.Res
import club.gepetto.GcLog

// Lazy: do not start the audio engine before the app run loop is active (same as gepetto-utils Utils.ios.kt).
private val speechSynthesizer by lazy { AVSpeechSynthesizer() }

actual fun speakText(text: String) {
    if (text.isBlank()) return
    speechSynthesizer.speakUtterance(AVSpeechUtterance(string = text))
}

// Same as desktop: read the bundled resource first, then fall back to the installed copy.
@OptIn(ExperimentalResourceApi::class)
actual fun readAssetFile(fileName: String): String? {
    val bundled: ByteArray? = runBlocking {
        try { Res.readBytes("files/$fileName") } catch (e: Exception) { null }
    }
    if (bundled != null) return bundled.decodeToString()

    val folder = AppData.gameFolderFile as? java.io.File ?: return null
    val data = NSData.dataWithContentsOfFile("${folder.path}/$fileName") ?: return null
    return NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString()
}

actual fun saveTextToFile(fileName: String, text: String) {
    val fullPath = "${AppData.packageFolder}/$fileName"
    val parent = fullPath.substringBeforeLast('/')
    NSFileManager.defaultManager.createDirectoryAtPath(parent, withIntermediateDirectories = true, attributes = null, error = null)
    val nsString = NSString.create(string = text)
    if (!nsString.writeToFile(fullPath, atomically = true, encoding = NSUTF8StringEncoding, error = null)) {
        GcLog.e("saveTextToFile: write failed: $fullPath")
    }
}

actual fun readTextFromFile(fileName: String): String? {
    val folder = AppData.packageFolder
    val fullPath = "$folder/$fileName"
    val data = NSData.dataWithContentsOfFile(fullPath) ?: return null
    return NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString()
}

// Do NOT guess bundle paths. The desktop build stores files under
// "composeResources/com.funhouse.shared.common.generated.resources/files/"; the old candidate list
// left out the "composeResources/" segment, so no path matched and the function returned silently.
// Use the Compose Resources API instead (the same API the wasm entry point uses).
@OptIn(ExperimentalResourceApi::class, ExperimentalForeignApi::class)
actual fun installFile(name: String, overwrite: Boolean) {
    val fileManager = NSFileManager.defaultManager
    val destFolder = AppData.gameFolderFile as? java.io.File ?: return
    if (!fileManager.fileExistsAtPath(destFolder.path)) destFolder.mkdirs()
    val destPath = "${destFolder.path}/$name"
    if (fileManager.fileExistsAtPath(destPath) && !overwrite) return

    val bytes: ByteArray = runBlocking {
        try {
            Res.readBytes("files/$name")
        } catch (e: Exception) {
            try { Res.readBytes("drawable/$name") } catch (e2: Exception) { null }
        }
    } ?: run {
        GcLog.e("installFile: resource not found: $name")
        return
    }
    // addressOf(0) throws on an empty array: write an empty NSData instead.
    val data = if (bytes.isEmpty()) NSData() else bytes.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
    }
    if (!data.writeToFile(destPath, atomically = true)) {
        GcLog.e("installFile: write failed: $destPath")
    }
}

@OptIn(ExperimentalForeignApi::class)
actual fun loadImageBitmapFromFile(fileName: String): ImageBitmap? {
    val folder = AppData.gameFolderFile as? java.io.File ?: return null
    val fullPath = "${folder.path}/$fileName"
    val data = NSData.dataWithContentsOfFile(fullPath) ?: return null
    if (data.length.toInt() == 0) return null
    val bytes = ByteArray(data.length.toInt()).apply {
        usePinned { pinned ->
            platform.posix.memcpy(pinned.addressOf(0), data.bytes, data.length)
        }
    }
    return try {
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    } catch (e: Exception) {
        null
    }
}

actual fun stopGameThread() {}

private val terminalLines = mutableListOf<String>()
actual fun appendTerminalText(text: String) {
    terminalLines.addAll(text.lines().map { it.trim() }.filter { it.isNotEmpty() })
    while (terminalLines.size > 20) terminalLines.removeAt(0)
}
actual fun getLatestTerminalText(): String = terminalLines.joinToString("\n")
actual fun clearTerminalText() { terminalLines.clear() }

actual val isWebTarget: Boolean = false
// false until iOS multiplayer exists: true would show a Multiplayer menu that cannot connect (BUG-027).
actual val isLocalWebSocketSupported: Boolean = false
```

> [!WARNING]
> `installFile` and `readAssetFile` call `runBlocking { Res.readBytes(...) }`. `installAssetFiles()` runs on the main thread in `MainViewController()` (6.5.2). If the app shows a blank screen or hangs at launch in Phase 4, the resource reader is waiting for the main thread: move `installAssetFiles()` into a `LaunchedEffect` that runs before `MainView()` is shown, the same way the wasm `main.kt` loads its files.

2. `jni/BaseKotlinGameSoundsIos.kt` (same folder as `androidMain/kotlin/jni/` and `wasmJsMain/kotlin/jni/`; the package is still `com.funhouse.shared.common.jni`).
   - Rev 10 left all 13 functions empty, so Roulette, Slot Machine and the other games had no sound on iOS (BUG-036).
   - Rev 14 implements them with `AVAudioPlayer`, the same way as Android `MediaPlayer`:
     - one player per sound, created on first use;
     - `play()` continues a sound that is playing and restarts one that has finished;
     - `haltBicycle()` pauses;
     - all calls run on the main queue;
     - audio session category `Playback` with `MixWithOthers`.
   - The file in the repository is the source of truth.
   - The mp3 files are not copied: `iosApp/project.yml` adds `../shared/common/src/androidMain/res/raw` to the app's resources, and the code loads them with `NSBundle.mainBundle.URLForResource(name, "mp3")`.
   - Sound is off until the player taps the speaker icon (`Settings.usingVoice = false`), on all platforms.
   - Desktop and Web are still silent (no-op actuals).

3. `com/funhouse/shared/common/utils/TimeHelpersIos.kt`, `BackHandlerIos.kt`, `CacheHelper.ios.kt` — three separate files, each starting with `package com.funhouse.shared.common.utils`:
```kotlin
// TimeHelpersIos.kt
package com.funhouse.shared.common.utils

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSDate

actual fun getCurrentTime(): Pair<Int, Int> {
    val c = NSCalendar.currentCalendar.components(NSCalendarUnitHour or NSCalendarUnitMinute, fromDate = NSDate())
    return c.hour.toInt() to c.minute.toInt()
}

// BackHandlerIos.kt — no system back button; iOS uses on-screen navigation.
@androidx.compose.runtime.Composable
actual fun CommonBackHandler(enabled: Boolean, onBack: () -> Unit) {}

// CacheHelper.ios.kt — filled once by initStringCache() (MainView), then only read.
actual fun getCacheMap(): MutableMap<org.jetbrains.compose.resources.StringResource, String> = mutableMapOf()
```

---

## 6.3 Step 2: FunHouse 20 Feature Game Modules
Path: `~/valdetaro/FunHouse/feature/*`

Add iOS targets to all 20 feature modules in `feature/*/build.gradle.kts`:
```kotlin
kotlin {
    androidTarget { ... }
    jvm("desktop") { ... }
    wasmJs { ... }

    // Add iOS targets (no iosX64 — BUG-011):
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies { ... }
    }
}
```

19 modules have only `commonMain`; `funhouse-engine-kotlin` also has platform source sets (6.4). The 19 modules depend on `:shared:common` and use its shims, so they compile for iOS without code changes **only if** the shims in 6.2.2 are complete (including `InterruptedException(String)`, `System.err`, all `Math` overloads, `removeIf`, and `ticker`). If a feature module fails to compile, fix the shim in `../shared/common/src/iosMain`, not the game code (classic games must not change).

> [!IMPORTANT]
> **Engine tests on iOS (BUG-030).** `funhouse-engine-kotlin` and `wander-engine-kotlin` have `commonTest` sources. When those modules get iOS targets, Gradle also creates `iosSimulatorArm64Test`, which runs these tests in the simulator, and `check` / `allTests` include it. The tests cannot pass there: they set `AppData.packageFolder = "../shared/common/src/commonMain/composeResources/files"` (a path relative to the module folder on the Mac) and load game files through `readAssetFile`, which reads the desktop classpath. Do not change the tests. Turn off the iOS test task in both modules' `../build.gradle.kts`:
> ```kotlin
> // commonTest reads game files from a Mac path relative to the module; it cannot run in the simulator (iOS plan BUG-030).
> // Turns off the iOS test compile, link and run tasks: commonTest also uses java.lang, so it does not even compile for iOS.
> tasks.matching { it.name.contains("Test") && it.name.contains("Ios") }.configureEach { enabled = false }
> ```
> The engine tests stay on desktop (`desktopTest`), as before.

---

## 6.4 Step 3: FunHouse Engine Networking & Concurrency (`feature:funhouse-engine-kotlin`)
Path: `~/valdetaro/FunHouse/feature/funhouse-engine-kotlin`

### 6.4.1 `ConcurrencyHelpersIos.kt`
```kotlin
package com.funhouse.feature.funhouseenginekotlin.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

actual class GcConcurrentMap<K, V> actual constructor() {
    private val map = mutableMapOf<K, V>()
    actual fun put(key: K, value: V): V? = gcSynchronized(this) { map.put(key, value) }
    actual fun remove(key: K): V? = gcSynchronized(this) { map.remove(key) }
    actual operator fun get(key: K): V? = gcSynchronized(this) { map[key] }
    actual operator fun set(key: K, value: V) { gcSynchronized(this) { map[key] = value } }
    actual fun clear() = gcSynchronized(this) { map.clear() }
    actual fun containsKey(key: K): Boolean = gcSynchronized(this) { map.containsKey(key) }
    actual val values: Collection<V> get() = gcSynchronized(this) { map.values.toList() }
    actual val entries: Set<Map.Entry<K, V>> get() = gcSynchronized(this) { map.entries.toSet() }
    actual fun forEach(action: (Map.Entry<K, V>) -> Unit) = gcSynchronized(this) { map.entries.forEach(action) }
    actual fun getOrPut(key: K, defaultValue: () -> V): V = gcSynchronized(this) { map.getOrPut(key, defaultValue) }
    actual operator fun iterator(): Iterator<Map.Entry<K, V>> = gcSynchronized(this) { map.toMap().iterator() }
}

actual class GcQueue<T> actual constructor() {
    private val channel = Channel<T>(Channel.UNLIMITED)
    actual fun put(element: T) { channel.trySend(element) }
    actual suspend fun take(): T = channel.receive()
    actual fun poll(): T? = channel.tryReceive().getOrNull()
    actual fun clear() {
        while (true) {
            val res = channel.tryReceive()
            if (res.isFailure || res.isClosed) break
        }
    }
}

actual class GcThreadLocal<T> actual constructor() {
    private var value: T? = null
    actual fun get(): T? = value
    actual fun set(value: T) { this.value = value }
}

actual fun <T> gcThreadLocal(initial: () -> T): GcThreadLocal<T> =
    GcThreadLocal<T>().apply { set(initial()) }

actual class GcThreadRef(val job: Job? = null) {
    actual fun interrupt() { job?.cancel() }
}

actual fun GcThreadRef.isCurrentThread(): Boolean = true

actual fun gcThread(name: String, block: suspend () -> Unit): GcThreadRef {
    val job = CoroutineScope(Dispatchers.Default).launch {
        try { block() } catch (t: Throwable) {}
    }
    return GcThreadRef(job)
}

// Do NOT use objc_sync_enter/exit on Kotlin objects: they are not Objective-C objects, and the bridge
// wrapper is not a reliable lock identity. Use one process-wide reentrant lock from atomicfu instead.
// Coarse, but safe: the engine only locks short sections, and the lock is reentrant for nested calls.
private val engineLock = kotlinx.atomicfu.locks.reentrantLock()

actual fun <R> gcSynchronized(lock: Any, block: () -> R): R {
    engineLock.lock()
    try {
        return block()
    } finally {
        engineLock.unlock()
    }
}

actual fun getLocalIps(): List<String> = emptyList()
actual fun isHostPortAvailable(ip: String, port: Int): Boolean = false
actual fun scanSubnetForHost(myIp: String, networkPort: Int, onHostDiscovered: (String) -> Unit) {}
actual fun gcSleep(ms: Long) { Thread.sleep(ms) } // kotlin.Thread shim from :shared:common (chunked usleep)
actual fun isWebPlatform(): Boolean = false
```
> [!IMPORTANT]
> - Add atomicfu through the catalog (rule 8): in `../gradle/libs.versions.toml` add `atomicfu = "<latest from Maven Central>"` (0.33.0 on 2026-11-30) and `kotlinx-atomicfu = { module = "org.jetbrains.kotlinx:atomicfu", version.ref = "atomicfu" }`, then `iosMain.dependencies { implementation(libs.kotlinx.atomicfu) }` in `feature/funhouse-engine-kotlin/build.gradle.kts`.
> - `gcSleep`: `Thread.sleep(ms)` resolves to the `kotlin.Thread` shim from `:shared:common`. Do not call `usleep` with values >= 1 s directly.
> - `GcThreadLocal` is a plain field and `isCurrentThread()` always returns true. This is only correct while multiplayer is stubbed (one player). `GengameKotlin` uses `gcThreadLocal { 1 }` for `activePlayerIndex` and `isCurrentThread()` for player-thread cleanup, so real thread identity is required before iOS multiplayer is enabled.

### 6.4.2 `DiscoveryHelperIos.kt` & `GameSocketIos.kt`
> [!IMPORTANT]
> **Superseded by Rev 11 (2026-11-30): iOS multiplayer is implemented.** The stubs below are history. Current design (code in `../feature/funhouse-engine-kotlin/src/iosMain`):
> - `GameSocketIos.kt`: Ktor 3.6.1 WebSockets — CIO server on `0.0.0.0:<port>`, route `/game`; CIO client to `ws://<host>:<port>/game`. Same JSON `NetworkMessage` protocol as Android/desktop. One outgoing channel per connection keeps message order.
> - Discovery: same path as desktop. On iOS `AppData.applicationContext` is null, so `GengameKotlin` skips NSD and probes `127.0.0.1`, `10.0.2.2`, then scans the /24 subnet (`scanSubnetForHost`, 32 parallel 200 ms probes, about 3 s). `DiscoveryHelperIos` stays a stub; Bonjour is not used, so `NSBonjourServices` is not needed.
> - `ConcurrencyHelpers.kt`: `gcThread` runs each block in `runBlocking` on its own `NSThread` (8 MB stack); `GcThreadLocal` is keyed by `pthread_self()`; `isCurrentThread()` compares `NSThread`s; `interrupt()` cancels the coroutine. `getLocalIps` uses `getifaddrs`; `isHostPortAvailable` uses Ktor sockets.
> - `isLocalWebSocketSupported = true`; `Info.plist` has `NSLocalNetworkUsageDescription` (translated in `iosApp/iosApp/<lang>.lproj/InfoPlist.strings`).

Stubs, so the single-player games (*Island*, *FunHouse*, *Space Station Aegis*) run immediately. Only `DiscoveryHelperDesktop.kt` is a stub on desktop; `GameSocketDesktop.kt` is a real Java-WebSocket implementation (Java-WebSocket is JVM-only), so do not copy it (BUG-028). Use this code, in `src/iosMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/`:

```kotlin
// DiscoveryHelperIos.kt — same as the desktop and wasm stubs.
package com.funhouse.feature.funhouseenginekotlin.net

actual class DiscoveryHelper actual constructor() {
    actual var onHostDiscovered: ((String, Int) -> Unit)? = null
    actual fun registerService(gameNickName: String, hostNickname: String, port: Int) {}
    actual fun unregisterService() {}
    actual fun discoverServices(targetGameNickName: String) {}
    actual fun stopDiscovery() {}
}
```

```kotlin
// GameSocketIos.kt — no networking on iOS yet.
package com.funhouse.feature.funhouseenginekotlin.net

import club.gepetto.GcLog

actual class GameSocketClient actual constructor() {
    actual fun connect(
        host: String,
        port: Int,
        onMessage: (message: String) -> Unit,
        onOpen: () -> Unit,
        onClose: () -> Unit
    ) {
        GcLog.e("GameSocketClient: multiplayer is not supported on iOS yet")
        onClose()   // report the failure, so a caller that waits for onOpen/onClose does not wait forever
    }
    actual fun send(message: String) {}
    actual fun close() {}
}

actual class GameSocketServer actual constructor() {
    actual fun start(
        port: Int,
        onMessage: (session: String, message: String) -> Unit,
        onConnect: (session: String) -> Unit,
        onClose: (session: String) -> Unit
    ) {
        GcLog.e("GameSocketServer: multiplayer is not supported on iOS yet")
    }
    actual fun sendToSession(session: String, message: String) {}
    actual fun closeSession(session: String) {}
    actual fun stop() {}
}
```

Because these are stubs, `isLocalWebSocketSupported` is `false` on iOS (6.2.3), so the Multiplayer category is not shown.

When iOS multiplayer is implemented later: advertise and browse `_funhouse-game._tcp` (the Android NSD type in `androidMain/.../NsdHelper.kt`), implement the sockets (for example with Ktor, which `gepetto-utils` already uses on iOS through `ktor-client-darwin`), add the local network keys from 4.3.E, replace `GcThreadLocal` / `isCurrentThread()` with real per-thread implementations, and set `isLocalWebSocketSupported = true`.

---

## 6.5 Step 4: `:composeApp` Module & `iosApp` Xcode Project Wrapper
Path: `~/valdetaro/FunHouse/composeApp`

### 6.5.1 Update `../composeApp/build.gradle.kts`
```kotlin
kotlin {
    // Android, JVM desktop, WasmJs...  (no iosX64 — BUG-011)
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            // Must equal the Gradle project name (BUG-033): Kotlin 2.4 embedAndSignAppleFrameworkForXcode
            // copies the framework into the app as "<project name>.framework"; the iOS file system is case-sensitive.
            baseName = "composeApp"
            // Dynamic (BUG-032): embedAndSign copies the framework into the app's Frameworks folder;
            // a static framework there (an ar archive) makes the app fail to install.
            isStatic = false
            // No export(...): composeApp declares :shared:common as `implementation`, and export()
            // requires an `api` dependency (the build fails otherwise). Swift only calls
            // MainViewController(), so nothing needs to be exported.
        }
    }
}
```

Also add an iOS version code to the generated `CommonConfig` (in the `generateCommonConfig` task), so the iOS build never hardcodes the version:
```kotlin
// inside the generated object CommonConfig { ... }
const val iosVersionCode = ${vCode*10+7}L
```
Keep `CFBundleShortVersionString` / `CFBundleVersion` in `Info.plist` in sync with `libs.versions.toml` (`versionName`, `versionCode`); see 6.5.3 (XcodeGen reads them from build settings).

### 6.5.2 Create `../composeApp/src/iosMain/kotlin/Main.kt`
`Constants` is `com.gepetto.funhouse.Constants` (in `../composeApp/src/commonMain`), the same object the desktop `Main.kt` uses. There is no `com.funhouse.shared.common.Constants` (BUG-025). Because this file is in package `com.gepetto.funhouse`, `Constants` needs no import. Swift sees the function as `MainKt.MainViewController()` (the class name comes from the file name, not the package).

```kotlin
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
package com.gepetto.funhouse

import androidx.compose.ui.window.ComposeUIViewController
import androidx.compose.foundation.isSystemInDarkTheme
import platform.UIKit.UIViewController
import platform.Foundation.*
import com.funhouse.shared.common.AppData
import com.gepetto.gamescollection.CommonConfig
import com.gepetto.funhouse.models.installAssetFiles
import com.gepetto.funhouse.ui.main.MainView
import club.gepetto.utils.GcAppInfo
import club.gepetto.GcLog
import org.koin.mp.KoinPlatformTools
import org.koin.core.context.startKoin
import org.koin.dsl.module
import com.gepetto.funhouse.intentprocessors.FunHouseIntentProcessor
import java.io.File

fun MainViewController(): UIViewController {
    // 1. Guard Koin from re-initialization crashes
    // org.koin.core.context.GlobalContext is JVM-only (BUG-031); KoinPlatformTools.defaultContext() is the common API.
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            modules(module {
                single { FunHouseIntentProcessor() }
            })
        }
    }

    // 2. Prepare iOS Sandbox File Directory
    val fileManager = NSFileManager.defaultManager
    val docUrl = fileManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask).first() as NSURL
    val basePath = docUrl.path ?: ""
    val gamePath = "$basePath/${Constants.GAMES_FOLDER}"
    fileManager.createDirectoryAtPath(gamePath, withIntermediateDirectories = true, attributes = null, error = null)

    // 3. Initialize AppData with File instance to prevent ClassCastException
    AppData.appPackage = "com.gepetto.gamescollection"
    AppData.appName = "FunHouse"
    AppData.packageFolder = basePath
    AppData.packageFolderFile = File(basePath)
    AppData.gameFolder = Constants.GAMES_FOLDER
    AppData.gameFolderFile = File(gamePath)

    val vCode = CommonConfig.iosVersionCode   // generated; never hardcode (was 163, app is now 164)
    GcAppInfo.versionName = CommonConfig.versionName
    GcAppInfo.versionCode = vCode
    GcAppInfo.appPackageFolder = "$basePath/" // iOS default is "" — must be set; trailing "/" as on desktop
    GcAppInfo.releaseVersion = true

    AppData.version = "${CommonConfig.versionName}/ios"
    AppData.versionCode = vCode
    AppData.releaseVersion = true
    AppData.secretGamesEnabled = false

    GcLog.plant(GcLog.DebugTree())
    installAssetFiles()

    return ComposeUIViewController {
        AppData.darkMode = isSystemInDarkTheme()
        MainView()
    }
}
```

### 6.5.3 Xcode Project Generation (XcodeGen)
The Rev 4 Python script did not work: it wrote `iOSApp.swift` and `Info.plist` but never wrote `project.pbxproj`, so Xcode could not open the project. Do not hand-write `project.pbxproj`. Use **XcodeGen** (`brew install xcodegen`) with a checked-in spec. Commit the spec and sources; add the generated `../iosApp/iosApp.xcodeproj` to `.gitignore` (rule 10) and regenerate it with `xcodegen`.

Files to create:
```
iosApp/
  project.yml
  Configuration/
    Base.xcconfig              (committed)
    Local.xcconfig             (NOT committed — Team ID; see 3.5.1)
  iosApp/
    iOSApp.swift
    Info.plist
    PrivacyInfo.xcprivacy      (see 4.3.E.2)
    Assets.xcassets/AppIcon.appiconset/   (1024x1024 PNG, no transparency)
```

`../iosApp/project.yml`:
```yaml
name: iosApp
options:
  bundleIdPrefix: com.gepetto
  deploymentTarget:
    iOS: "16.0"
settings:
  base:
    MARKETING_VERSION: "2.1.64"        # = versionName in gradle/libs.versions.toml
    CURRENT_PROJECT_VERSION: "1647"    # = CommonConfig.iosVersionCode
    CODE_SIGN_STYLE: Automatic         # signing for the iPhone (3.5) and App Store (4.2)
# Base.xcconfig is committed; it includes the uncommitted Local.xcconfig (DEVELOPMENT_TEAM, see 3.5.1).
configFiles:
  Debug: Configuration/Base.xcconfig
  Release: Configuration/Base.xcconfig
targets:
  iosApp:
    type: application
    platform: iOS
    sources: [iosApp]
    info:
      path: iosApp/Info.plist
      properties:
        CFBundleDisplayName: FunHouse
        CFBundleShortVersionString: $(MARKETING_VERSION)
        CFBundleVersion: $(CURRENT_PROJECT_VERSION)
        ITSAppUsesNonExemptEncryption: false
        # Required by Compose Multiplatform: ComposeUIViewController checks this key at launch
        # and stops the app if it is missing (BUG-026). It also enables 120 Hz on ProMotion screens.
        CADisableMinimumFrameDurationOnPhone: true
        UILaunchScreen: {}
        UISupportedInterfaceOrientations:
          - UIInterfaceOrientationPortrait
          - UIInterfaceOrientationLandscapeLeft
          - UIInterfaceOrientationLandscapeRight
        UISupportedInterfaceOrientations~ipad:
          - UIInterfaceOrientationPortrait
          - UIInterfaceOrientationPortraitUpsideDown
          - UIInterfaceOrientationLandscapeLeft
          - UIInterfaceOrientationLandscapeRight
    settings:
      base:
        PRODUCT_BUNDLE_IDENTIFIER: $(FUNHOUSE_BUNDLE_ID)   # = com.gepetto.gamescollection, set in Base.xcconfig
        TARGETED_DEVICE_FAMILY: "1,2"
        FRAMEWORK_SEARCH_PATHS: "$(SRCROOT)/../composeApp/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)"
        OTHER_LDFLAGS: ["-framework", "composeApp"]   # = baseName (BUG-033)
        ENABLE_USER_SCRIPT_SANDBOXING: NO
    preBuildScripts:
      - name: Compile Kotlin Framework
        basedOnDependencyAnalysis: false
        script: |
          # Xcode does not read the shell profile: select JDK 21 explicitly so every Mac builds the same way.
          export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
          cd "$SRCROOT/.."
          ./gradlew :composeApp:embedAndSignAppleFrameworkForXcode
```
> [!NOTE]
> `CURRENT_PROJECT_VERSION` must increase for every App Store upload. Update both version settings whenever `libs.versions.toml` changes.
>
> Optional, to remove the hardcoded values: add a Gradle task in `../composeApp/build.gradle.kts` (next to `generateCommonConfig`) that writes `iosApp/Configuration/Version.xcconfig` with `MARKETING_VERSION = <versionName>` and `CURRENT_PROJECT_VERSION = <versionCode*10+7>`. Then remove the two lines from `settings.base` and add `#include "Version.xcconfig"` to `Base.xcconfig`. Commit the generated file, or run the task before `xcodegen`.

`../iosApp/Configuration/Base.xcconfig` (committed):
```
// Shared settings for iosApp.
FUNHOUSE_BUNDLE_ID = com.gepetto.gamescollection

// Optional, not committed: DEVELOPMENT_TEAM, and for a free team only a
// FUNHOUSE_BUNDLE_ID override. See plan section 3.5.1. Must stay the last line.
#include? "Local.xcconfig"
```
`#include?` (with the question mark) does not fail when the file is missing, so simulator builds work on a Mac without `Local.xcconfig`. Settings in `project.yml` target `settings` have higher priority than `.xcconfig` files. So do not set `DEVELOPMENT_TEAM` in `project.yml`, and keep `PRODUCT_BUNDLE_IDENTIFIER` as `$(FUNHOUSE_BUNDLE_ID)` so `Local.xcconfig` can change it.

`../iosApp/iosApp/iOSApp.swift`:
```swift
import SwiftUI
import composeApp

@main
struct iOSApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView().ignoresSafeArea(.all)
        }
    }
}

struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainKt.MainViewController()
    }
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
```
`ignoresSafeArea(.all)` hands all insets to Compose. Screens must then apply `WindowInsets.safeDrawing` (or `systemBarsPadding()` / `displayCutoutPadding()`, which common code already uses) and `imePadding()` on text-game input fields, so the notch, home indicator and keyboard do not cover content. Verify this in Phase 4.

Generate and build:
```bash
cd ~/valdetaro/FunHouse/iosApp
xcodegen
xcodebuild -project iosApp.xcodeproj -scheme iosApp \
           -destination 'platform=iOS Simulator,name=iPhone 17' \
           -configuration Debug -derivedDataPath build build
xcrun simctl install booted build/Build/Products/Debug-iphonesimulator/iosApp.app
xcrun simctl launch booted com.gepetto.gamescollection
```

---

## 6.6 Step 5: Resource & File Installation Pipeline

FunHouse relies on game data files (CSV, JSON, Markdown, text files) located in `composeResources/files/`:
- In Desktop/Android, `installAssetFiles()` copies them to `AppData.gameFolderFile`.
- On iOS, `PlatformHelpersIos.installFile()` reads each file with `Res.readBytes("files/<name>")` (fallback `drawable/<name>`) and writes it into the iOS sandbox `Documents/<Constants.GAMES_FOLDER>/` directory. It must not guess bundle paths (see 6.2.3).
- All 96 data files live in one place: `../shared/common/src/commonMain/composeResources/files`.
- Not every file is installed. Files that are only read through `readAssetFile` (for example `dictionary.txt`) come from the app bundle (6.2.3, BUG-029).
- Old bug, not iOS-specific (do not fix in this plan): `classic-arcades` `utils/Utils.kt:41` installs `aliens.md`, which does not exist, and `alieninvaders.md` is never installed. On iOS, `installFile` logs `installFile: resource not found: aliens.md` at every launch. Desktop ignores it without a log.
- Verification (Phase 4): after first launch, list the sandbox folder and confirm the files exist:
  ```bash
  ls "$(xcrun simctl get_app_container booted com.gepetto.gamescollection data)/Documents/"*
  ```
- Because `AppData.gameFolderFile` is an instance of `java.io.File(gamePath)`, calls like:
  ```kotlin
  val licenseFile = File(AppData.gameFolderFile as File, game.licenseFile!!.fileName)
  ```
  succeed with zero modifications to common game logic.

---

## 6.7 Step 6: Google Mobile Ads on iOS (Phase 5B)

### 6.7.1 What FunHouse does today (checked 2026-12-02)

**Android shows native ads in 6 places.** They show while `currentSubscription == GepettoSubscription.NONE`, which today is always (`shared/common/.../Constants.kt:58`).

| Where | Composables |
|---|---|
| `composeApp/.../ui/game/TextGamePlay.kt:183-187` (text games) | `AdNativeBanner`, `AdNativeFullBanner`, `AdNativeLeaderboard`, `AdNativeLargeBanner` |
| `feature/poker/.../utils/Utils.kt:95,97` | `AdNativeLeaderboard`, `AdNativeLargeBanner` |
| `feature/chess/.../utils/Utils.kt:89,91` | `AdNativeLeaderboard`, `AdNativeLargeBanner` |
| `feature/classic-arcades/.../utils/Utils.kt:227,229` | `AdNativeLeaderboard`, `AdNativeLargeBanner` |
| `feature/roulette/.../utils/Utils.kt:84,96,98` | `AdNativeBanner`, `AdNativeLeaderboard`, `AdNativeLargeBanner` |
| `feature/slot-machine/.../utils/Utils.kt:72` | `AdNativeLargeBanner` |

**Sizes.** The Android native layouts have fixed sizes (`GepettoLabs/ads-lib/.../androidMain/.../NativeAdViewCompose*.kt`):

| Composable | Size (dp) | Standard Google size |
|---|---|---|
| `AdNativeBanner` | 320 × 50 | Banner |
| `AdNativeLargeBanner` | 320 × 100 | Large banner |
| `AdNativeFullBanner` | 468 × 60 | Full banner |
| `AdNativeLeaderboard` | 728 × 90 | Leaderboard |

**Callers.**
- Every caller passes `refreshTimer = ADS_REFRESH` (60 s, `Constants.kt:55`).
- No caller passes `adUnit`, so every call uses the default `AD_UNIT_ID_NATIVE`. That is Google's **Android test** native unit (`ads-lib/.../Constants.kt`).
- The Android AdMob app ID is Google's test app ID (`ads-lib/src/androidMain/AndroidManifest.xml`).
- So Android shows Google test ads today.

**iOS.** On iOS, every one of these composables draws an empty `Box` (`ads-lib/src/iosMain/.../ui/ActualsUi.ios.kt`). That is why no ads show (BUG-035).

### 6.7.2 Code owner decisions

| ID | Decision | Default (used if the owner does not answer) |
|---|---|---|
| OD-5B-1 | Ad format on iOS | **Decided 2026-12-02: B, native ads**, like Android (see 6.7.7). The defaults first built were A, standard banner ads (`BannerView`); `AdBanner` still uses them. |
| OD-5B-2 | Tracking prompt (ATT) | **A: ask.** Show Google's consent form (UMP, EEA/UK/Switzerland only), then Apple's ATT prompt, then start ads; personalized ads where allowed. B: no ATT prompt; ads never use the IDFA (lower revenue, no `NSUserTrackingUsageDescription`). |
| OD-5B-3 | Production AdMob IDs | The owner creates an **iOS app** in AdMob (separate from the Android one) and one banner ad unit. Until then, Google's iOS test IDs are used. Debug builds always use test ad units. |
| OD-5B-4 | Where to put "Privacy choices" (needed only when UMP says so, EEA/UK) | **Profile screen**, a text button shown only on iOS and only when required. |

> [!IMPORTANT]
> **Library version: the agent bumps it and publishes locally; the code owner publishes to Maven Central.**
> - Before FunHouse needs the new `ads-lib` code (step 5B.2), the agent bumps `VERSION_NAME` in `GepettoLabs/ads-lib/ads-lib/gradle.properties` from `0.4.2` to `0.4.3`. Bump it once; later fixes are republished under the same `0.4.3` until the owner releases it.
> - The agent publishes only to `mavenLocal()`: run `./publishlocal` (`./gradlew publishToMavenLocal`) in `GepettoLabs/ads-lib`. Never publish to Maven Central; the owner does that at the end, once iOS ads are verified (5B.8).
> - The agent sets `gepettoAdsLib = "0.4.3"` in `FunHouse/gradle/libs.versions.toml`. This works only on this Mac until the owner publishes `0.4.3` to Maven Central.
> - Never republish under the old version `0.4.2`. FunHouse lists `mavenLocal()` first (`settings.gradle.kts`), so a local `0.4.2` would replace the Maven Central `0.4.2` for every project on this Mac.
> - Step 0.7 (BUG-020) also plans `gcadslib 0.4.3`, with corrected `gepetto-utils`/`gclog` versions in the ads-lib catalog. The owner decides whether those catalog fixes go into the same release; the agent does not change them.
> - A composite build (`includeBuild("../GepettoLabs/ads-lib")` with dependency substitution) was tried on 2026-12-02 and rejected. It works for iOS, but the Android compile fails ("Could not resolve project ':ads-lib:ads-lib'"), and the owner chose the simpler version bump.

### 6.7.3 Design

- **The bridge (as in 6.1.4).**
  - `ads-lib` declares Kotlin interfaces.
  - Swift code in `iosApp` implements them with the Google Mobile Ads SDK (Swift Package Manager) and registers them at startup.
  - `ads-lib` never links the SDK.
  - Apps without a bridge (Lap Counter, Toy Collection, Scanner) keep the empty boxes.
- **Showing the banner.** Each ad composable asks the bridge for a `UIView` (a `BannerView`) and shows it with `UIKitView`.
- **Refresh.** As on Android, the composable reloads the banner every `refreshTimer` seconds while it is on screen. The Swift side skips the reload when the app is not active or the view has no window.
  - Turn **off** automatic refresh for the iOS banner ad unit in the AdMob console, so ads are not refreshed twice.
- **Ad unit IDs.** The composables still get the Android test IDs as defaults. On iOS, `ads-lib` replaces `AD_UNIT_ID_NATIVE` and `AD_UNIT_ID_BANNER` with `IosAds.defaultBannerAdUnitId`.
  - Swift sets that value from `Info.plist` key `GCBannerAdUnitId`, which comes from the xcconfig (6.7.5).
  - Any other ID is used as given. Callers must not pass Android production IDs to iOS. FunHouse passes none.
- **Start order.**
  1. Google's consent form (UMP).
  2. ATT prompt (OD-5B-2 A).
  3. `MobileAds.shared.start`.
  4. Banners created before step 3 wait in a list and load when the SDK has started.
- **Visibility to Swift.** Swift must see the Kotlin types, so `composeApp` exports `gcadslib` from the iOS framework (6.7.5).

### 6.7.4 `GepettoLabs/ads-lib` changes (iOS source set only)

Android, desktop and wasm code does not change.

1. **New file `ads-lib/src/iosMain/kotlin/club/gepetto/gcadslib/IosAds.kt`:**
```kotlin
package club.gepetto.gcadslib

import platform.UIKit.UIView

/** Implemented in Swift by the app with the Google Mobile Ads SDK, and set in [IosAds.bridge] at startup. */
interface IosAdsBridge {
    /** A banner view of [widthDp] x [heightDp] points for [adUnitId]. It loads as soon as ads have started. */
    fun createBanner(adUnitId: String, widthDp: Int, heightDp: Int, listener: IosAdListener): UIView
    /** Loads a new ad into a view from [createBanner]. Does nothing if the app is not active or the view is not on screen. */
    fun reloadBanner(view: UIView)
    /** Shows Google's privacy options form (UMP). */
    fun showPrivacyOptions()
}

interface IosAdListener {
    fun onAdLoaded()
    fun onAdImpression()
    fun onAdClicked()
    fun onAdFailed(message: String)
}

object IosAds {
    /** Null: no ads; the ad composables draw empty boxes (apps that do not register a bridge). */
    var bridge: IosAdsBridge? = null
    /** Used instead of the Android default IDs AD_UNIT_ID_NATIVE and AD_UNIT_ID_BANNER. Set by the app. */
    var defaultBannerAdUnitId: String = IOS_TEST_BANNER_AD_UNIT_ID
    /** Set by the app after the consent check: true when the user must be able to change consent (EEA/UK). */
    var privacyOptionsRequired: Boolean = false
}

/** Google's iOS test ad unit for fixed-size banners. */
const val IOS_TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/2934735716"

internal fun iosAdUnit(adUnit: String): String =
    if (adUnit == AD_UNIT_ID_NATIVE || adUnit == AD_UNIT_ID_BANNER) IosAds.defaultBannerAdUnitId else adUnit
```
   - `privacyOptionsRequired` is a plain field, not Compose state. That is enough because the Profile screen reads it when it is shown, after the consent check has finished.
   - If the owner wants it to update live, use a `StateFlow` instead.

2. **`ads-lib/src/iosMain/kotlin/club/gepetto/gcadslib/ui/ActualsUi.ios.kt`.**
   - Add one private composable, `IosBannerAd`, and use it in these 5 composables:

     | Composable | Size (points) |
     |---|---|
     | `AdNativeBanner` | 320 × 50 |
     | `AdNativeLargeBanner` | 320 × 100 |
     | `AdNativeFullBanner` | 468 × 60 |
     | `AdNativeLeaderboard` | 728 × 90 |
     | `AdNativeMediumRectangle` | 300 × 250 |

   - Everything else stays as it is today: `AdNative`, the `NativeAdViewCompose*` composables, `AdBanner*`, `GcAd` and interstitials. FunHouse does not use them; extend them later if another app needs iOS ads.
   - `title` and `darkMode` have no effect on banners.
   - Compose 1.12's `UIKitView` / `UIKitInteropProperties` parameters can differ from this sketch. Compile and follow the API, keeping the banner tappable.
```kotlin
@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
@Composable
private fun IosBannerAd(
    modifier: Modifier, adUnit: String, widthDp: Int, heightDp: Int, refreshTimer: Int,
    onAdLoaded: () -> Unit, onAdImpression: () -> Unit, onAdClicked: () -> Unit, onError: () -> Unit,
) {
    val bridge = IosAds.bridge
    if (bridge == null) { Box(modifier); return }
    val loaded by rememberUpdatedState(onAdLoaded)
    val impression by rememberUpdatedState(onAdImpression)
    val clicked by rememberUpdatedState(onAdClicked)
    val error by rememberUpdatedState(onError)
    val listener = remember {
        object : IosAdListener {
            override fun onAdLoaded() = loaded()
            override fun onAdImpression() = impression()
            override fun onAdClicked() = clicked()
            override fun onAdFailed(message: String) { GcLog.e("IosBannerAd: $message"); error() }
        }
    }
    val view = remember(bridge, adUnit, widthDp, heightDp) {
        bridge.createBanner(iosAdUnit(adUnit), widthDp, heightDp, listener)
    }
    if (refreshTimer > 0) {
        LaunchedEffect(view, refreshTimer) {
            while (true) { delay(refreshTimer * 1000L); bridge.reloadBanner(view) }
        }
    }
    UIKitView(
        factory = { view },
        modifier = modifier.size(widthDp.dp, heightDp.dp),
        properties = UIKitInteropProperties(isNativeAccessibilityEnabled = true),
    )
}

@Composable actual fun AdNativeLargeBanner(
    modifier: Modifier, adUnit: String, title: String,
    darkMode: Boolean?, refreshTimer: Int,
    adImpressionTag: String, adUnitTag: String, adErrorTag: String,
    onAdLoaded: () -> Unit, onAdImpression: () -> Unit,
    onAdClicked: () -> Unit, onError: () -> Unit
) = IosBannerAd(modifier, adUnit, 320, 100, refreshTimer, onAdLoaded, onAdImpression, onAdClicked, onError)
// AdNativeBanner 320x50, AdNativeFullBanner 468x60, AdNativeLeaderboard 728x90, AdNativeMediumRectangle 300x250: same pattern.
```

3. **`initMobileAds` and `initAnalyticsAndAds` stay empty on iOS.** The app starts the SDK itself after consent (6.7.5), and nothing in FunHouse calls them on iOS. Analytics is Phase 5A.

4. **Gates (from `GepettoLabs/ads-lib`):**
   - `./gradlew :ads-lib:compileKotlinIosSimulatorArm64 :ads-lib:compileKotlinIosArm64`, then
   - `./gradlew build`: all targets, which proves the Android, desktop and wasm code is unchanged.
   - Use JDK 21, as for the other libraries (6.1.5).

### 6.7.5 FunHouse and `iosApp` changes (after the local release, 6.7.6 step 2)

1. **`composeApp/build.gradle.kts`.**
   > [!NOTE]
   > **Done differently (2026-12-02).** With `export(libs.gepetto.adslib)` the framework compiles, but `linkDebugFrameworkIosSimulatorArm64` fails: "Undefined symbols" for every exported `gcadslib` function that takes `club.gepetto.composeutils.Context` (`checkFirstRun`, `initMobileAds`, `AdInterstitial.load`, …).
   > - The export and the `iosMain` `api` dependency were removed; `build.gradle.kts` is unchanged.
   > - Instead, `composeApp/src/iosMain/kotlin/IosAdsSetup.kt` has `registerIosAdsBridge(bridge, bannerAdUnitId)` and `setIosAdPrivacyOptionsRequired(required)`. Swift calls them as `IosAdsSetupKt.…`.
   > - Kotlin/Native still puts the types these functions use in the header, under a prefix: Swift sees `Ads_libIosAdsBridge` and `Ads_libIosAdListener`.
   >
   > The text below is the original plan, kept for reference.
   - In the `iosTarget.binaries.framework { }` block, add `export(libs.gepetto.adslib)`.
   - Replace the comment `// No export(...)` with a comment that says why the export is needed (Swift implements `IosAdsBridge`).
   - Add `val iosMain by getting { dependencies { api(libs.gepetto.adslib) } }` (export needs an `api` dependency in that source set, BUG-015).
   - Check with `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`. Then look in `composeApp/build/bin/iosSimulatorArm64/debugFramework/composeApp.framework/Headers/composeApp.h`: it must declare `IosAdsBridge`, `IosAdListener` and `IosAds`. Kotlin/Native may add a prefix to these names; use the names the header shows.

2. **`iosApp/project.yml` — packages.**
   - Add the packages and add both to the target's `dependencies` (`- package: GoogleMobileAds`, `- package: GoogleUserMessagingPlatform`):
```yaml
packages:
  GoogleMobileAds:
    url: https://github.com/googleads/swift-package-manager-google-mobile-ads.git
    from: 13.0.0          # use the newest 13.x when you do this; check the release notes
  GoogleUserMessagingPlatform:
    url: https://github.com/googleads/swift-package-manager-google-user-messaging-platform.git
    from: 3.0.0           # newest at execution time; it may already come with GoogleMobileAds
```
   - Swift names: SDK 12 and later use names without the `GAD` prefix (`MobileAds`, `BannerView`, `Request`, `AdSizeBanner`, `BannerViewDelegate`). The sketches below use those names; follow the SDK's own quick-start pages if a name differs.

3. **`iosApp/project.yml` — Info.plist.** Add to `info.properties`:
   - `GADApplicationIdentifier: $(GAD_APPLICATION_ID)`. Without it the app crashes at launch (BUG-005).
   - `GCBannerAdUnitId: $(GC_BANNER_AD_UNIT_ID)`.
   - `SKAdNetworkItems`: copy the full, current list from Google's iOS quick-start page ("Update your Info.plist"). Each item is `- SKAdNetworkIdentifier: cstr6suwn9.skadnetwork`, and so on.
   - OD-5B-2 A only: `NSUserTrackingUsageDescription: FunHouse uses this to show ads that are more relevant to you.` Add the translations to `iosApp/<lang>.lproj/InfoPlist.strings` for de, es, fr, it and pt (same files as `NSLocalNetworkUsageDescription`).

4. **`iosApp/Configuration/Base.xcconfig`.** xcconfig treats `//` as a comment; a single `/` is fine.
```
// Google test IDs. Replace with the owner's iOS AdMob IDs (OD-5B-3) before TestFlight.
GAD_APPLICATION_ID = ca-app-pub-3940256099942544~1458002511
GC_BANNER_AD_UNIT_ID = ca-app-pub-3940256099942544/2934735716
// GC_BANNER_AD_UNIT_ID[config=Release] = <owner's iOS banner ad unit>
```
   - Debug builds must keep the test ad unit: clicking real ads during development can get the AdMob account suspended.
   - Keep the `#include? "Local.xcconfig"` line last.

5. **New `iosApp/iosApp/AdsBridge.swift`** (sketch):
```swift
import GoogleMobileAds
import UIKit
import composeApp

final class AdsBridge: NSObject, IosAdsBridge {
    static let shared = AdsBridge()
    private var started = false
    private var pending: [BannerView] = []

    func createBanner(adUnitId: String, widthDp: Int32, heightDp: Int32, listener: IosAdListener) -> UIView {
        let size = adSizeFor(cgSize: CGSize(width: CGFloat(widthDp), height: CGFloat(heightDp)))
        let banner = BannerView(adSize: size)
        banner.adUnitID = adUnitId
        let delegate = BannerDelegate(listener)
        banner.delegate = delegate   // weak: keep the delegate alive with the banner
        objc_setAssociatedObject(banner, &BannerDelegate.key, delegate, .OBJC_ASSOCIATION_RETAIN)
        if started { load(banner) } else { pending.append(banner) }
        return banner
    }

    func reloadBanner(view: UIView) {
        guard started, let banner = view as? BannerView, banner.window != nil,
              UIApplication.shared.applicationState == .active else { return }
        load(banner)
    }

    func showPrivacyOptions() { AdsConsent.showPrivacyOptions() }

    /** Called once by AdsConsent after MobileAds has started. */
    func adsStarted() {
        started = true
        pending.forEach(load)
        pending.removeAll()
    }

    private func load(_ banner: BannerView) {
        banner.rootViewController = banner.window?.rootViewController ?? AdsConsent.rootViewController()
        banner.load(Request())
    }
}

private final class BannerDelegate: NSObject, BannerViewDelegate {
    static var key = 0
    let listener: IosAdListener
    init(_ listener: IosAdListener) { self.listener = listener }
    func bannerViewDidReceiveAd(_ bannerView: BannerView) { listener.onAdLoaded() }
    func bannerViewDidRecordImpression(_ bannerView: BannerView) { listener.onAdImpression() }
    func bannerViewDidRecordClick(_ bannerView: BannerView) { listener.onAdClicked() }
    func bannerView(_ bannerView: BannerView, didFailToReceiveAdWithError error: Error) {
        listener.onAdFailed(message: error.localizedDescription)
    }
}
```

6. **New `iosApp/iosApp/AdsConsent.swift`** (sketch):
   - `start()` runs once, when the app first becomes active (ATT can only be shown to an active app):
     1. `ConsentInformation.shared.requestConsentInfoUpdate(with: RequestParameters())`.
     2. `ConsentForm.loadAndPresentIfRequired(from: rootViewController())`.
     3. OD-5B-2 A only: `ATTrackingManager.requestTrackingAuthorization` (import `AppTrackingTransparency`).
     4. If `ConsentInformation.shared.canRequestAds`: `MobileAds.shared.start { _ in AdsBridge.shared.adsStarted() }`, run only once.
     5. Set `IosAds.shared.privacyOptionsRequired = ConsentInformation.shared.privacyOptionsRequirementStatus == .required`.
   - Also call step 4 right away if `canRequestAds` is already true from an earlier launch, so ads do not wait for the network check.
   - `showPrivacyOptions()` calls `ConsentForm.presentPrivacyOptionsForm(from: rootViewController())`.
   - `rootViewController()` returns the key window's root view controller (from `UIApplication.shared.connectedScenes`).

7. **`iosApp/iosApp/iOSApp.swift`.**
   - Add an `init()` that registers the bridge before Compose starts:
     - `IosAds.shared.bridge = AdsBridge.shared`;
     - `IosAds.shared.defaultBannerAdUnitId = Bundle.main.object(forInfoDictionaryKey: "GCBannerAdUnitId") as? String ?? IosAds.shared.defaultBannerAdUnitId`.
   - On the `WindowGroup` content, call `AdsConsent.start()` from `.onReceive(NotificationCenter.default.publisher(for: UIApplication.didBecomeActiveNotification))`, guarded to run once.

8. **Privacy choices (OD-5B-4).**
   - On the Profile screen, add a text button "Privacy choices", translated in all 6 languages (`Res.string`).
   - Show it only when an `expect val adPrivacyOptionsRequired: Boolean` is true. Its iOS actual is `IosAds.privacyOptionsRequired`; on the other platforms it is `false`.
   - On tap, call an `expect fun showAdPrivacyOptions()`. Its iOS actual is `IosAds.bridge?.showPrivacyOptions()`; on the other platforms it does nothing.
   - Put the `expect`/`actual` declarations in `:shared:common` (`utils/`), next to the other platform helpers.
   - Android's consent flow is not part of this step.

9. **Privacy (OD-5B-2 A).**
   - In `iosApp/iosApp/PrivacyInfo.xcprivacy`, set `NSPrivacyTracking` to true. Do not list Google's tracking domains: the Google SDK's own manifest covers its domains and data types.
   - Phase 6.5's App Privacy answers (owner) must declare what AdMob collects: Identifiers (Device ID), Usage Data (Advertising Data), Diagnostics, Location (coarse); "used for tracking" if ATT A.
   - The privacy policy (6.6) must mention AdMob.

### 6.7.6 Order of work and gates

1. `ads-lib` iOS code (6.7.4), then its gates.
2. **Local release (agent, no stop).**
   - Bump `ads-lib` to `0.4.3` and run `./publishlocal`.
   - Set the FunHouse pin to `0.4.3` (see the box in 6.7.2).
   - Check `~/.m2/repository/club/gepetto/gcadslib-iossimulatorarm64/0.4.3/` exists.
   - After each later `ads-lib` fix, run `./publishlocal` again, then refresh FunHouse (`./gradlew --refresh-dependencies` or rebuild).
3. FunHouse changes (6.7.5).
4. Gates:
   - `./gradlew :composeApp:compileKotlinIosSimulatorArm64`;
   - `xcodegen` and the simulator build (3.3);
   - the Android, desktop and wasm compile tasks (to prove the common `expect` declarations did not break them).
5. Simulator test (iPhone 17 and an iPad), using Google test ads ("Test Ad" label):
   - Slot Machine: 320 × 100 banner.
   - Roulette and Poker in landscape on iPad: 728 × 90 leaderboard.
   - A text game with the keyboard open: 320 × 50 on iPhone.
   - The ad reloads after 60 s (log).
   - Tapping it opens the ad, and returning to the game works.
   - Leaving a game and coming back works.
   - Rotation works.
   - With the speaker on, game sounds still play: the SDK must not stop the `Playback` audio session.
6. Consent test (temporary code, not kept):
   - Set `RequestParameters().debugSettings.geography = .EEA` and reset with `ConsentInformation.shared.reset()`.
   - The form shows, then the ATT prompt.
   - "Privacy choices" shows on Profile.
   - Denying ATT still shows ads.
7. iPhone 16 (3.5): repeat step 5 on the device. The simulator does not show the ATT prompt the same way.
8. Before TestFlight (Phase 6.7):
   - the owner's iOS AdMob app ID and the Release ad unit are in `Base.xcconfig`;
   - the iOS app is linked to the App Store listing in AdMob (`app-ads.txt` on the developer website).

---


### 6.7.7 Native ads (owner decision OD-5B-1 = B, 2026-12-02)

The `AdNative*` composables show Google **native** ads on iOS, as on Android. `AdBanner` (5 fixed sizes) shows banner ads; FunHouse does not use it.

- **ads-lib (iosMain, still 0.4.3, republished to mavenLocal only):**
  - `IosAdsBridge` gains `createNativeAd(adUnitId, style, title, darkMode, listener)` and `reloadNativeAd(view)`.
  - `enum class IosNativeAdStyle(widthDp, heightDp)`: `Banner` 320 × 50, `LargeBanner` 320 × 100, `FullBanner` 468 × 60, `Leaderboard` 728 × 90, `MediumRectangle` 300 × 250.
  - `IosAds.defaultNativeAdUnitId` (default: Google's iOS native test unit `ca-app-pub-3940256099942544/3986624511`). `iosNativeAdUnit()` uses it in place of `AD_UNIT_ID_NATIVE`.
  - `ActualsUi.ios.kt`: one helper, `IosAdView`, runs both kinds (empty box without a bridge, the reload loop, `UIKitView`). `IosNativeAd` resolves `darkMode ?: isDark()` and clips the view to `RoundedCornerShape(12.dp)`. Without the clip, the corners outside the rounded card show the window background (white), because Compose cuts a rectangular hole for interop views.
- **iosApp:**
  - `NativeAdHost.swift`: a `UIView` that holds Google's `NativeAdView` and loads with an `AdLoader`. Its layouts copy `ads-lib/.../androidMain/.../NativeAdViewCompose*.kt` (sizes, font sizes, spacing, colors, 12 pt corners, "title • advertiser" line, "View" when there is no call to action). It is hidden until the first ad arrives. The call-to-action label does not take touches; the SDK handles clicks.
  - `AdsBridge.swift`: `createNativeAd` / `reloadNativeAd`, with the same rules as banners (wait for consent, reload only when active and on screen).
  - `GCNativeAdUnitId` in `Info.plist` from `GC_NATIVE_AD_UNIT_ID` in `Base.xcconfig`; `registerIosAdsBridge(bridge, bannerAdUnitId, nativeAdUnitId)`.
- **Production:** the owner creates a **native** ad unit in the iOS AdMob app and sets `GC_NATIVE_AD_UNIT_ID[config=Release]` (5B.8).

## 7. Phase-by-Phase Execution Plan for Agents

Any agent picking up this plan can execute the phases sequentially using these exact steps:

### Phase 0: Shared Libraries (`GepettoLabs`, then named `gepetto-utils`) [COMPLETED & PUBLISHED]
> Historical record. Paths below refer to the old `~/valdetaro/gepetto-utils` layout; today use `~/valdetaro/GepettoLabs/<lib>` and `GepettoLabs/publishlocal`.
- [x] 0.0: Update `gepetto-utils/gradle/libs.versions.toml` with `ktor-client-darwin` and sync versions (`circum:2.1.1`, `gepetto-utils:2.1.1`, `gclog:0.1.1`, `gcadslib:0.4.1`).
- [x] 0.1: Add iOS targets (`iosArm64`, `iosSimulatorArm64`) and implement `CircumIntentProcessorFunctions.ios.kt` in `gepetto-utils/circum`.
- [x] 0.2: Add iOS targets, `applyDefaultHierarchyTemplate()`, `ktor-client-darwin`, and implement 11 actual files (`PlatformFile.ios.kt`, `PlatformBitmap.ios.kt`, `PlatformHttpClient.ios.kt`, `GcCurrentTimeMillis.ios.kt`, `Actuals.ios.kt`, `GcQrCodeScanner.ios.kt`, `ImageActuals.ios.kt`, `WebComposeUtils.ios.kt`, `Dispatcher.ios.kt`, `Utils.ios.kt`, `GcAppInfo.ios.kt`) in `gepetto-utils/gepetto-utils`.
- [x] 0.3: Add iOS targets and implement `GcLog.kt` (in `package club.gepetto`) with regex format specifiers and safe `NSLog("%s", ...)` in `gepetto-utils/gclog`.
- [x] 0.4: Add iOS targets and implement `Actuals.ios.kt` (with persistent `NSUserDefaults` first-run) and `ActualsUi.ios.kt` in `gepetto-utils/ads-lib`.
- [x] 0.5: Run `./gradlew --no-daemon publishToMavenLocal` inside `~/valdetaro/gepetto-utils` and verify artifacts under `~/.m2/repository/club/gepetto/`.
- [x] 0.6: Verify regression-free compilation: `./gradlew --no-daemon compileDebugKotlinAndroid compileKotlinDesktop compileKotlinWasmJs` and `./gradlew --no-daemon compileKotlinIosSimulatorArm64 compileKotlinIosArm64`.
- [ ] 0.7: Fix internal dependency versions in the libraries and republish (BUG-020). Work in `~/valdetaro/GepettoLabs`:
  - `gepetto-utils/gradle/libs.versions.toml`: `circumVersion = "2.1.2"`. Bump `gepetto-utils/gepetto-utils/gradle.properties` `VERSION_NAME` to `2.1.4`.
  - `ads-lib/gradle/libs.versions.toml`: `gepettoUtilsVersion = "2.1.4"`, `gcLogVersion = "0.1.2"`. Bump `ads-lib/ads-lib/gradle.properties` `VERSION_NAME` to `0.4.3`.
  - Publish to mavenLocal (`./publishlocal`), then to Maven Central.
  - Check the published iOS `.module` files: `gepetto-utils-iosarm64-2.1.4.module` must require `circum 2.1.2`; `gcadslib-iosarm64-0.4.3.module` must require `gepetto-utils 2.1.4` and `gclog 0.1.2`.
  - Library change rule: build all targets of Lap Counter, Toy Collection, FunHouse and Scanner with the new versions.

### Phase 1: FunHouse `:shared:common` Module & Shims
- [x] 1.0: Bump the library pins in `FunHouse/gradle/libs.versions.toml` to versions with iOS artifacts (commit `e7cc007`) and add `api(libs.circum)` to `../shared/common` `commonMain` (done 2026-11-22, see 6.2.0). Remaining check, after 1.1: the iOS dependency report shows no `2.1.1`/`0.1.1` versions left and no failures.
- [x] 1.1: Add iOS targets (`iosArm64`, `iosSimulatorArm64` only) to `FunHouse/shared/common/build.gradle.kts`, and add `-Xallow-kotlin-package` in the top-level `kotlin { compilerOptions { } }` block, not per target (BUG-023, see 6.2.1).
- [x] 1.2: Implement `java.io.File` (binary-safe `readBytes`/`copyTo`), `BufferedReader`, `BufferedWriter`, `FileReader`, `FileWriter`, `IOException`, `PrintWriter` (all overloads incl. `Float`/`Char`), `StreamTokenizer` (BUG-024), `Serializable` shims in `src/iosMain/kotlin/java/io/`. Start from a copy of the wasm `File.kt`.
- [x] 1.3: Implement `java.util.Random` (seed honored) and `Locale` in `src/iosMain/kotlin/java/util/`.
- [x] 1.4: Implement `Thread.sleep` (chunked), `InterruptedException(String)`, `System` (with `err`), and full `Math` (incl. `toRadians`, Long/Float/Double overloads) in `src/iosMain/kotlin/kotlin/`.
- [x] 1.5: Copy `kotlin/collections/CollectionsCompat.kt` (`removeIf`) and `kotlinx/coroutines/channels/TickerShim.kt` (`ticker`) from `wasmJsMain`. Do NOT copy `DispatchersIO.kt`.
- [x] 1.6: Implement `android/content/Context`, `MediaMocks`, `SuppressLint`, and `LocalContext` in `src/iosMain/kotlin/android/` and `androidx/`.
- [x] 1.7: Implement `PlatformHelpersIos.kt` (`readAssetFile` from the bundle first — BUG-029; `installFile` via `Res.readBytes` with the empty-file guard; `saveTextToFile` creates the parent folder; `isLocalWebSocketSupported = false` — BUG-027; lazy `AVSpeechSynthesizer`), `TimeHelpersIos.kt`, `BackHandlerIos.kt`, `CacheHelper.ios.kt`, and `jni/BaseKotlinGameSoundsIos.kt`.
- [x] 1.8: Diff the public declarations in `src/wasmJsMain/kotlin/{java,kotlin,kotlinx,android,androidx}` against `src/iosMain/kotlin/`; every shim used by common code must exist on iOS. Expected differences only: no `DispatchersIO.kt`, no `kotlin/concurrent/Thread.kt`, no `LinkedBlockingQueue`, no `Thread` companion helpers `setCurrentThread`/`register`/`interruptAll`.
- [x] 1.9: Verify compilation: `./gradlew :shared:common:compileIosMainKotlinMetadata :shared:common:compileKotlinIosSimulatorArm64 :shared:common:compileKotlinIosArm64` (the metadata task is the one that fails if the flag from 1.1 is set per target). Then, as an early check of the shims, add `iosArm64()` and `iosSimulatorArm64()` to these four modules now (this does part of step 2.1 early) and compile them: `./gradlew :feature:castle-kotlin:compileKotlinIosSimulatorArm64 :feature:classic-arcades:compileKotlinIosSimulatorArm64 :feature:colossal-cave-adventure-kotlin:compileKotlinIosSimulatorArm64 :feature:tetric:compileKotlinIosSimulatorArm64`.
- [x] 1.10: Regression check (rule 9): `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs`.

### Phase 2: Feature Modules (20 Games)
- [x] 2.1: Add iOS targets (`iosArm64`, `iosSimulatorArm64`) to the remaining 15 feature `../build.gradle.kts` files (19 modules have no platform source sets; 4 of them were done in 1.9). In `wander-engine-kotlin`, also turn off `iosSimulatorArm64Test` (BUG-030, see 6.3).
- [x] 2.2: Add iOS targets to `../feature/funhouse-engine-kotlin/build.gradle.kts`, plus atomicfu (via the catalog) in `iosMain`, and turn off `iosSimulatorArm64Test` (BUG-030).
- [x] 2.3: Implement `ConcurrencyHelpersIos.kt` (atomicfu lock, not `objc_sync_enter`), `DiscoveryHelperIos.kt`, and `GameSocketIos.kt` (the stub code in 6.4.2, not a copy of the desktop socket code — BUG-028) in `../feature/funhouse-engine-kotlin`.
- [x] 2.4: Verify compilation: `./gradlew compileKotlinIosSimulatorArm64 compileKotlinIosArm64`. If a game fails, fix the shim, not the game.
- [x] 2.5: Regression check: Android, Desktop and WasmJs compile tasks (as in 1.10) and existing tests (`:feature:funhouse-engine-kotlin:desktopTest`, `:feature:wander-engine-kotlin:desktopTest`; the tests are in `commonTest` and run on desktop).

### Phase 3: `:composeApp` & `iosApp` Xcode Wrapper
- [x] 3.1: Add iOS framework target to `FunHouse/composeApp/build.gradle.kts` (no `export(...)`), and add `iosVersionCode` to `generateCommonConfig`.
- [x] 3.2: Implement `../composeApp/src/iosMain/kotlin/Main.kt` with safe Koin initialization, `File(gamePath)`, `CommonConfig.iosVersionCode`, `GcAppInfo.appPackageFolder`, and `com.gepetto.funhouse.Constants` (BUG-025).
- [x] 3.3: Install XcodeGen if needed (`brew install xcodegen`). Create `../iosApp/project.yml` (with `CADisableMinimumFrameDurationOnPhone: true` — BUG-026 — and `JAVA_HOME` in the pre-build script), `Configuration/Base.xcconfig`, `iOSApp.swift`, `Info.plist`, `PrivacyInfo.xcprivacy`, `Assets.xcassets`; run `xcodegen`; add `iosApp/iosApp.xcodeproj/`, `xcuserdata/` and `iosApp/Configuration/Local.xcconfig` to `.gitignore` (`iosApp/build/` is already covered by the existing `build/` rule).
- [x] 3.4: Build standalone debug framework: `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`. (`embedAndSignAppleFrameworkForXcode` only works when Xcode runs it, because it reads Xcode environment variables; check it through the `xcodebuild` build in 4.2.)

### Phase 4: Simulator Launch & Gameplay Verification
- [x] 4.1: Boot simulator: `xcrun simctl boot "iPhone 17" && open -a Simulator`.
- [x] 4.2: Build and run `iosApp` via `xcodebuild` targeting booted simulator.
- [x] 4.3: Verify game category navigation (Skill, Arcade, Chatbots, Chance, Adventure). The Multiplayer category must NOT show (BUG-027).
- [~] 4.4: Verify test games (2026-11-30: Eliza, Colossal Cave, Island, Hangman, Blackjack, Pinball, Alien Invaders start and respond; Chess, Slot Machine, Castle, Wander, FunHouse not yet opened):
  - Compose games: Blackjack, Chess, Slot Machine, Classic Arcades.
  - Text games: Eliza, Adventure, FunHouse, Wander, Castle.
- [x] 4.5: Verify dark mode toggle (`Cmd + Shift + A`) and landscape orientation (`Cmd + Arrow`).
- [~] 4.6: (2026-11-30: 85 files installed; Hangman OK; no launch hang. Chimaera and Wizard's Castle not yet opened.) Verify the game files were installed in the sandbox (command in 6.6), that seeded games (Chimaera, Wizard's Castle) start, and that Hangman picks different words (not always "randomize" — BUG-029). If the app hangs or stays blank at launch, see the warning in 6.2.3 about `runBlocking`.
- [~] 4.7: Verify safe areas and the software keyboard: text-game input stays visible above the keyboard on iPhone 17 (done 2026-11-30) and on an iPad simulator (not done).
- [ ] 4.8: Run each text game (Eliza, Adventure, Castle, Dinkum, Chimaera, Wizard's Castle, FunHouse, Wander) with the same commands as the desktop baseline and compare the output.
- [ ] 4.9: Hide any game that does not work on iOS before Phase 6 (Guideline 2.1).
- [ ] 4.10: iPhone 16 setup (the code owner does this, once per Mac): sign in to Xcode, create `iosApp/Configuration/Local.xcconfig` with the Team ID, connect and trust the iPhone, turn on Developer Mode (3.5.1). An agent must not create Apple accounts or type credentials; it asks the code owner for these steps.
- [ ] 4.11: `./gradlew :composeApp:linkDebugFrameworkIosArm64`, then build, install and launch on the iPhone 16 (3.5.2). Trust the developer on the iPhone at the first launch.
- [ ] 4.12: Run the iPhone checklist in 3.5.3, and repeat 4.4 and 4.8 on the iPhone. Add any problem found only on the device to the bug tracker.
- [x] 4.13: iOS multiplayer on simulators (Rev 11): iOS host + script client; iOS host + iOS client.
- [x] 4.14: Multiplayer across platforms (2026-11-30): desktop host + iOS client, and iOS host + desktop client (Island, simulator and desktop app on the same Mac); Android tested by the code owner.
- [ ] 4.15: On the iPhone 16 over Wi-Fi: accept the Local Network prompt at the first multiplayer game, and confirm that a host on another device is found by the subnet scan. Also try multiplayer FunHouse and Aegis.

### Phase 5: Analytics & Google Mobile Ads (AdMob) on iOS (`gcadslib`)
Today every `gcadslib` iOS function is a no-op (6.1.4). FunHouse on Android uses Firebase Analytics (`initAnalyticsAndAds` in `App.kt`, `AnalyticsTracker.logScreenView` in `FunHouseIntentProcessor`) and shows native ads in 6 places (6.7.1). On iOS the ad slots are empty (BUG-035). 5B (ads) is specified in 6.7; 5A (analytics) is still open.

Bridge design (both parts): `gcadslib` iOS code cannot link the Swift SDKs (see 6.1.4). Instead:
- In `GepettoLabs/ads-lib/ads-lib/src/iosMain`, declare an interface that Swift can implement, for example `interface IosAdsBridge { fun initAnalytics(); fun logEvent(name: String, params: Map<String, Any>); fun initAds(); fun bannerView(adUnitId: String, sizeName: String): platform.UIKit.UIView? }`, and a setter `fun setIosAdsBridge(bridge: IosAdsBridge)`.
- The iOS actuals forward to the bridge if one is set, and stay no-ops if not. Other apps that use `gcadslib` keep working without a bridge.
- Ad composables use `UIKitView` to show the `UIView` that the bridge returns.
- `iosApp` implements the bridge in Swift with the SDKs from Swift Package Manager and calls `setIosAdsBridge` in `iOSApp.swift` before it creates `MainViewController`.
- This is a library change. The agent bumps `gcadslib` to `0.4.3`, publishes it to `mavenLocal()` and sets the FunHouse pin; the code owner publishes to Maven Central once iOS ads work (6.7.2). After that release, build all targets of Lap Counter, Toy Collection, FunHouse and Scanner.
- 5B uses its own interfaces (`IosAdsBridge`, `IosAdListener`, `IosAds` in 6.7.4). When 5A is done, add the analytics methods to the same bridge, or add a second interface.

**5A: Firebase Analytics**
- [ ] 5A.1: Add the bridge interface and forwarding actuals (`initAnalytics`, `initAnalyticsAndAds`, all `AnalyticsTracker` methods) to `ads-lib` iOS code; publish a new `gcadslib` version; bump FunHouse.
- [ ] 5A.2: Register an iOS app in the Firebase project; add `GoogleService-Info.plist` to `iosApp` (handle it in git the same way as `../composeApp/google-services.json`, which is tracked today).
- [ ] 5A.3: Add `FirebaseAnalytics` through Swift Package Manager (`project.yml`), implement the analytics half of the bridge, and call `FirebaseApp.configure()` in `iOSApp.swift`.
- [ ] 5A.4: Verify screen-view events in Firebase DebugView (`-FIRDebugEnabled` launch argument in the simulator).
- [ ] 5A.5: Update `PrivacyInfo.xcprivacy` collected data types, the App Privacy answers (4.3.D) and the privacy policy.

**5B: AdMob (section 6.7; do the steps in this order)**
- [x] 5B.0 (defaults used, 2026-12-02): Ask the code owner for OD-5B-1 to OD-5B-4 (6.7.2). Without an answer, use the defaults: banners, ATT prompt, Google test IDs, "Privacy choices" on Profile.
- [x] 5B.1 (done 2026-12-02; `./gradlew build` fails on an existing Compose Preview test setting unrelated to this change, so the gate was `./gradlew assemble :ads-lib:desktopTest`, passed): `ads-lib` iOS: add `IosAds.kt` and the `IosBannerAd` composable for the 5 composables (6.7.4). Gates: the iOS compile tasks and `./gradlew build`.
- [x] 5B.2 (done: 0.4.3 in mavenLocal, FunHouse pinned): Local release, no stop: bump `ads-lib` `VERSION_NAME` to `0.4.3`, run `./publishlocal`, and set `gepettoAdsLib = "0.4.3"` in FunHouse (6.7.2, 6.7.6 step 2). Never publish to Maven Central.
- [x] 5B.3 (done differently, see 6.7.5.1): `composeApp` gives Swift access to the bridge.
- [x] 5B.4 (done; SPM resolved GoogleMobileAds 13.13.0 and UMP 3.1.0; 50 SKAdNetwork IDs from Google's list of 2026-01-30): `project.yml`: the `GoogleMobileAds` and `GoogleUserMessagingPlatform` packages; Info.plist keys `GADApplicationIdentifier`, `GCBannerAdUnitId`, `SKAdNetworkItems`, `NSUserTrackingUsageDescription` (plus its 5 translations); test IDs in `Base.xcconfig` (6.7.5.2–4).
- [x] 5B.5 (done): Swift: `AdsBridge.swift`, `AdsConsent.swift`, and the bridge registration and consent start in `iOSApp.swift` (6.7.5.5–7).
- [x] 5B.6 (done): "Privacy choices" on Profile (`expect`/`actual` in `:shared:common`, strings in 6 languages) and `NSPrivacyTracking` in `PrivacyInfo.xcprivacy` (6.7.5.8–9).
- [ ] 5B.7: Builds and simulator tests (6.7.6 steps 4–6), then the iPhone 16 (6.7.6 step 7). Done on 2026-12-02 (iPhone 17 simulator): Android, desktop, wasm and iOS compile; Google's tracking explainer and the ATT prompt show; with tracking denied, Slot Machine shows the 320 × 100 test banner; with EEA debug geography, the consent form shows, "Privacy choices" shows on Profile and opens the form, and Roulette shows the 320 × 100 banner after "Do not consent" and the 728 × 90 leaderboard in landscape. Then (banner ads, same day): a new ad every 60 s; tapping an ad opens Safari and the back link returns to the game as it was; Colossal Cave shows its 320 × 50 ad above the keyboard and typing works; game sounds play while ads run; the iPad consent flow works with "Allow". The iPad Roulette leaderboard first showed a 468 × 60 ad in the 728 × 90 slot (`adSizeFor(cgSize:)` picks the closest smaller ad); `AdsBridge` now asks for Google's named sizes. That fix built but was not re-checked, because FunHouse now shows native ads (5B.7b). Not checked yet: the iPhone 16.
- [x] 5B.7b (done 2026-12-02, owner decision OD-5B-1 = B): native ads on iOS (6.7.7). iPhone 17 simulator: Slot Machine shows the 320 × 100 dark native ad, Castle Adventure the 320 × 50 light one, Google's native ad validator says "No implementation issues found", tapping INSTALL opens the store sheet. iPad simulator: Roulette shows the 728 × 90 native leaderboard. Not checked: the 60 s reload of native ads, the 468 × 60 and 300 × 250 layouts (FunHouse shows 468 × 60 only on iPad with the keyboard open, and never shows 300 × 250), and the iPhone 16.
- [ ] 5B.8: Code owner, at the end:
  - publish `gcadslib 0.4.3` to Maven Central;
  - before TestFlight: production IDs in `Base.xcconfig` (the app ID, and for Release the banner and the **native** ad units; create a native ad unit in the iOS AdMob app) and `app-ads.txt` (6.7.6 step 8).

### Phase 6: App Store Connect & Distribution Preparation
- [ ] 6.1: Create Apple Developer Account ($99/year individual enrollment).
- [ ] 6.2: Create App record in App Store Connect with bundle ID `com.gepetto.gamescollection`.
- [ ] 6.3: Capture simulator screenshots (`Cmd + S`) for 6.9" iPhone (iPhone 17 Pro Max) and 13" iPad.
- [ ] 6.4: Complete Age Rating questionnaire (declaring Simulated Gambling for Casino games; ratings are 4+/9+/13+/16+/18+).
- [ ] 6.4b: Confirm `PrivacyInfo.xcprivacy` is in the app target and matches the APIs in use (Xcode → Product → Archive → Generate Privacy Report).
- [ ] 6.5: Complete App Store Privacy questionnaire to match what Phase 5 wired: "Data Not Collected" if Phase 5 is not done; analytics data types for 5A; Tracking/Identifiers/Diagnostics for 5B (AdMob).
- [ ] 6.6: Publish Privacy Policy URL.
- [ ] 6.7: Put the paid team's ID in `Local.xcconfig` and remove any `.dev` bundle ID suffix (4.2). Create release archive via Xcode and submit to TestFlight.
- [ ] 6.8: Install the TestFlight build on the iPhone 16 (TestFlight app) and repeat the 3.5.3 checklist before you submit for review.

---

## 8. Living Document Changelog

| Date | Author / Agent | Summary of Changes |
|---|---|---|
| 2026-09-17 | Initial Agent | Rev 1: Created living document `IOS_PORT_PLAN.md`. Detailed tools, testing without physical device, Apple Developer setup, App Store approval guidelines (simulated gambling), module technical specs, and 6-phase execution plan. |
| 2026-09-17 | Initial Agent | Rev 2: Clarified Google Mobile Ads (AdMob) iOS SDK support, explaining native Apple SDK vs Android AAR, phased integration, ATT prompt, and Info.plist requirements. |
| 2026-09-17 | Initial Agent | Rev 3: Full Google AdMob iOS integration added into the plan: complete code samples (stubs vs SPM/UIKitView bridge), ATT authorization Swift code, GADApplicationIdentifier crash prevention, SKAdNetworkItems, App Store Privacy Nutrition Labels, and dedicated Phase 5 execution checklist. |
| 2026-09-18 | Review Agent | Rev 4: Comprehensive audit & update: (1) Synchronized with recent JDK 21 / Kotlin 2.4.20 / Compose 1.12.0 migrations; (2) Fixed `gclog` package mismatch (`club.gepetto`); (3) Corrected `circumIntentProcessor` signature with `@Composable` and `koinInject`; (4) Supplied complete expect/actual stubs for `ads-lib` matching `ExpectationsUi.kt`; (5) Documented full `gepetto-utils` iOS actuals (`PlatformFile`, `createPlatformHttpClient` with `ktor-client-darwin`, `PlatformBitmap`); (6) Reordered Phase 0 build order (`circum` -> `gepetto-utils` -> `gclog` -> `ads-lib`); (7) Added missing `java.io.*` and `Thread` shims to allow 20 game modules to compile; (8) Fixed runtime `ClassCastException` on `AppData.gameFolderFile` by using `File(gamePath)`; (9) Fixed Koin re-initialization crash with `GlobalContext.getOrNull()`; (10) Added automated Python generator for `iosApp.xcodeproj`. |
| 2026-09-18 | Execution Agent | Rev 5: Phase 0 Completed & Verified. Added modern Apple iOS targets (`iosArm64`, `iosSimulatorArm64`) to all 4 libraries in `gepetto-utils` (`circum:2.1.1`, `gepetto-utils:2.1.1`, `gclog:0.1.1`, `gcadslib:0.4.1`), created all 15 native iOS actual files, published all klibs and artifacts to `mavenLocal()`, verified existing Android/Desktop/WasmJs and iOS targets cleanly without regressions. Advanced roadmap to Phase 1. |
| 2026-11-13 | Audit Agent | Rev 6: Audit against the codebase. (1) Library paths moved to `GepettoLabs/` (4 standalone projects); corrected build order (gclog has no deps); iOS libs confirmed on Maven Central. (2) Removed `iosX64` from all code samples (contradicted BUG-011). (3) Completed iOS shims: `InterruptedException(String)`, `System.err`, full `Math`, `removeIf`, `ticker`, seeded `Random`, binary-safe `File.readBytes/copyTo`, chunked `Thread.sleep`; added usage table and wasm-parity rule. (4) `installFile` now uses `Res.readBytes` (old bundle paths missed `composeResources/`). (5) Removed invalid `export(project(":shared:common"))`. (6) Version code from generated `CommonConfig.iosVersionCode`; set `GcAppInfo.appPackageFolder`. (7) `gcSynchronized` uses atomicfu lock, not `objc_sync_enter`. (8) Bonjour type `_funhouse-game._tcp` to match Android. (9) Replaced non-functional Python generator with XcodeGen `project.yml`. (10) Added `PrivacyInfo.xcprivacy`, UMP consent, new App Store age ratings and screenshot sizes; Guideline 4.7 reference corrected. (11) Toolchain: Xcode 27.2, Kotlin 2.4.21, app 2.1.64/164. (12) Expanded Phase 1–4 checklists. |
| 2026-11-22 | Audit Agent | Rev 7: Gepetto library gaps. (1) Checked Maven Central: only `circum 2.1.2`, `gclog 0.1.2`, `gepetto-utils 2.1.2/2.1.3`, `gcadslib 0.4.2` have iOS artifacts; FunHouse pins older versions (BUG-021, new step 1.0 and 6.2.0). (2) Published iOS artifacts depend on `circum 2.1.1` / `gclog 0.1.1`, which have no iOS artifacts (BUG-020, new step 0.7). (3) Documented that `gcadslib` is a no-op on iOS (BUG-022); Phase 5 split into 5A Firebase Analytics and 5B AdMob, with a Swift bridge registered from `iosApp`, and library-side tasks. (4) Paths changed to `~/valdetaro` so the plan works on every machine. (5) Fixed TOC link for 6.1, stale BUG-002 lock note and BUG-003 rating values. |
| 2026-11-22 | Audit Agent | Rev 8: Refresh after the dependency upgrade (commits `e7cc007`, `66e8ca1`). (1) FunHouse now pins `circum 2.1.2`, `gclog 0.1.2`, `gepetto-utils 2.1.3`, `gcadslib 0.4.2`, which all have iOS artifacts: BUG-021 resolved; step 1.0 reduced to adding `api(libs.circum)` to `../shared/common`. (2) BUG-020 still open: Maven Central has no republished `gepetto-utils 2.1.4` / `gcadslib 0.4.3`. (3) Toolchain: Gradle 9.9.2, AGP 9.5.2, Compose Multiplatform 1.12.2, Lifecycle 2.11.1, Navigation 3 runtime 1.2.2, serialization 1.13.0, `compileSdk` 37.2. (4) Re-checked BUG-011: Compose still publishes no `iosX64` artifacts. (5) Noted the removed `firebase-analytics` / `play-services-ads` catalog entries (no effect: they come through `gcadslib`). |
| 2026-11-30 | Review Agent | Rev 9: Review against the code (no FunHouse code changed since Rev 8). Plan errors that stop the build or crash the app: (1) `-Xallow-kotlin-package` moved to the top-level `kotlin { compilerOptions }` block — per-target flag fails `compileIosMainKotlinMetadata`, reproduced with Kotlin 2.4.21 (BUG-023); (2) added `StreamTokenizer` and the `Float`/`Char` `println` overloads to the `java.io` shim (BUG-024); (3) `Main.kt` imported a non-existent `com.funhouse.shared.common.Constants` (BUG-025); (4) added `CADisableMinimumFrameDurationOnPhone` to `project.yml` (BUG-026). Runtime errors: (5) `isLocalWebSocketSupported = false` on iOS (BUG-027); (6) explicit socket/discovery stub code — desktop sockets are real, not stubs (BUG-028); (7) iOS `readAssetFile` reads the bundle first, as desktop does (BUG-029, Hangman); (8) iOS test tasks off for the two engine modules (BUG-030). Other: `JAVA_HOME` in the Xcode pre-build script; `saveTextToFile` creates parent folders; empty-file guards; `BetaInteropApi` opt-in; code for `getCurrentTime`; `SuppressLint` copied from wasm; sound actuals path `jni/`; step 1.9 / 2.1 order clarified; optional generated `Version.xcconfig`; re-checked BUG-020 (still open) and iOS availability of all dependencies; noted old `aliens.md` install bug. |
| 2026-12-02 | Execution Agent | Rev 14: (1) iOS game sounds implemented with `AVAudioPlayer`; the Android mp3 files are added to the app bundle by `project.yml` (BUG-036, 6.2.3). Verified on the iPhone 17 simulator; the code owner confirmed the sound. (2) Phase 5B planned. FunHouse shows native ads on Android (Rev 9 said it does not), so iOS ads are needed (BUG-035). New section 6.7: owner decisions OD-5B-1 to OD-5B-4; banner ads in the 4 sizes FunHouse uses; Swift bridge (`IosAdsBridge`) registered from `iosApp`; UMP consent, then ATT; Google test IDs from `Base.xcconfig`; "Privacy choices" on Profile. Library version (updated the same day at the owner's request): the agent bumps `gcadslib` to `0.4.3` and publishes it to `mavenLocal()` only; the owner publishes to Maven Central at the end. Nothing committed. |
| 2026-11-30 | Execution Agent | Rev 13: Tetric removed from the iOS distribution only. `:feature:tetric` moved from `composeApp` commonMain to the androidMain/desktopMain/wasmJsMain dependencies; its iOS targets removed; common code uses `expect` `platformOnlyGames` / `PlatformOnlyGameRoot` / `installPlatformOnlyFiles` (empty on iOS). Verified: Android, desktop, web compile; iOS framework links and contains no Tetric code (BUG-004 resolved). |
| 2026-11-30 | Execution Agent | Rev 12: Cross-platform multiplayer verified: desktop app (Java-WebSocket) hosting with the iOS simulator joining, and the reverse; a client shows "Disconnected from server." when the host leaves. Android tested by the code owner. New docs: `../.docs/HOW_IT_WORKS.md`; README build commands for all platforms, including iOS. |
| 2026-11-30 | Execution Agent | Rev 11: iOS multiplayer. Ktor 3.6.1 (`ktor-client-cio`, `ktor-server-cio`, `ktor-server-websockets`, iOS only) WebSocket client and server; subnet-scan discovery as on desktop; real per-player threads (BUG-034); `isLocalWebSocketSupported = true` (BUG-027 resolved); `NSLocalNetworkUsageDescription` in 6 languages. Verified on simulators: iOS hosts and a script client joins, plays and gets only its own output; a second iOS simulator finds the host on 127.0.0.1, joins and shares the world. Not verified: iOS with Android or desktop, two real devices on Wi-Fi (local-network permission prompt), multiplayer FunHouse and Aegis. Regression: Android, desktop, web compile; engine `desktopTest` passes; `linkDebugFrameworkIosArm64` builds. |
| 2026-11-30 | Execution Agent | Rev 10: Executed Phases 1–3 and most of Phase 4 on the iPhone 17 simulator (iOS 26.5). All 22 modules compile for `iosSimulatorArm64` and `iosArm64`; the app launches, installs 85 game files, shows no Multiplayer category, and Eliza, Colossal Cave, Island, Hangman (real dictionary words), Blackjack, Pinball and Alien Invaders work; dark mode, landscape and the keyboard are correct. Regression: Android debug APK, desktop JAR, web distribution build; engine `desktopTest` passes (4 + 8 tests). Four new plan errors fixed in code and plan: Koin `GlobalContext` is JVM-only (BUG-031); static framework cannot be embedded (BUG-032); embedded framework name must equal the Gradle project name (BUG-033); engine `commonTest` does not compile for iOS (BUG-030 widened). Added atomicfu 0.33.0 to the catalog; installed XcodeGen 2.49.0; app icon made from the desktop `icon.icns` (1024 px, alpha removed). |
| 2026-11-30 | Review Agent | Rev 9.1: The code owner has an iPhone 16. Section 3 now covers simulator and device; new 3.5 (free Personal Team signing and its 7-day limit, Developer Mode, `devicectl` install/launch, first-launch Trust, device-only checklist); signing through committed `Configuration/Base.xcconfig` + uncommitted `Local.xcconfig` (Team ID, optional `.dev` bundle ID for a free team); `CODE_SIGN_STYLE: Automatic`; new steps 4.10–4.12 and 6.8; 6.7 switches to the paid team. |

---

## 9. Bug, Blocker & Issue Tracker

| ID | Module / Component | Description | Status | Workaround / Resolution |
|---|---|---|---|---|
| BUG-001 | `gepetto-utils` | iOS targets not declared in `gepetto-utils` library | Resolved in Phase 0 | Implemented `iosArm64()` and `iosSimulatorArm64()` in all 4 libraries and published to `mavenLocal()` (now also on Maven Central). |
| BUG-002 | `funhouse-engine-kotlin` | Platform-specific WebSocket & Concurrency code on JVM/Android | Open (Phase 2) | Implement Coroutine Channel queue, usleep, an atomicfu lock (not `objc_sync_enter/exit`, see BUG-017), and stubs for discovery/sockets. |
| BUG-003 | App Store Review | Risk of rejection due to undeclared casino games | Documented (Phase 6) | Declare "Simulated Gambling" in Age Rating questionnaire (expect 13+ or higher; scale is 4+/9+/13+/16+/18+). |
| BUG-004 | App Store Review | Risk of rejection if "Tetric" infringes Tetris trademark | Resolved (Rev 13) | Tetric is removed from the iOS app: the module is not linked into the iOS framework (checked: no `feature:tetric` symbols in `composeApp.framework`). |
| BUG-005 | Google AdMob iOS | Crash on launch if GADApplicationIdentifier is missing | Documented (Phase 5) | Ensure valid GADApplicationIdentifier key is present in Info.plist. |
| BUG-006 | `circum` | `circumIntentProcessor` signature mismatch | Resolved in Rev 4 | Use `@Composable actual inline fun <reified CIP : CircumViewModel> circumIntentProcessor(initialState: Any?, initialCommand: Any?): CIP` with `koinInject`. |
| BUG-007 | `shared:common` | 12+ games fail to compile due to missing `java.io.File` and `Thread.sleep` | Resolved in Rev 4 | Added iOS shims in `src/iosMain/kotlin/` with compiler flag `-Xallow-kotlin-package`. |
| BUG-008 | `composeApp` | `ClassCastException` on `AppData.gameFolderFile as File` | Resolved in Rev 4 | Set `AppData.gameFolderFile = File(gamePath)` using the iOS `File` shim instead of raw `String`. |
| BUG-009 | `composeApp` | `KoinAppAlreadyStartedException` when SwiftUI recreates `MainViewController` | Resolved in Rev 4 | Guard `startKoin` with `if (GlobalContext.getOrNull() == null)`. |
| BUG-010 | `gclog` | Package mismatch between `club.gepetto.gclog` and common `club.gepetto` | Resolved in Rev 4 | Use `package club.gepetto` for iOS actuals. |
| BUG-011 | Modern KMP / Compose 1.12.x | `iosX64` targets fail dependency resolution (still true with Compose 1.12.2, re-checked in Rev 8) | Resolved in Phase 0 | Target modern Apple Silicon: `iosSimulatorArm64` (simulator) and `iosArm64` (device). |
| BUG-012 | `gepetto-utils` / coroutines | ~~`Dispatchers.IO` is internal in Kotlin/Native coroutines~~ — incorrect: `Dispatchers.IO` is public on Kotlin/Native (needs `import kotlinx.coroutines.IO`). | Resolved in Phase 0 (no change needed) | `Dispatchers.Default` for iOS `ioDispatcher` works; switching to `Dispatchers.IO` is optional. Do not port the wasm `DispatchersIO.kt` shim to iOS. |
| BUG-013 | `shared:common` shims | Rev 5 shims miss APIs used by games: `InterruptedException(String)`, `System.err`, `Math.toRadians` + overloads, `removeIf`, `ticker`. Phase 2 would not compile. | Fixed in plan (Rev 6) | See 6.2.2 usage table; keep iOS shims in parity with `wasmJsMain`. |
| BUG-014 | `shared:common` | `installFile` bundle paths left out `composeResources/`, so no game file would be installed (silent `return`). | Fixed in plan (Rev 6) | Use `Res.readBytes("files/$name")`. |
| BUG-015 | `composeApp` | `export(project(":shared:common"))` fails: export requires an `api` dependency. | Fixed in plan (Rev 6) | Removed `export`. |
| BUG-016 | `shared:common` shims | `java.util.Random(seed)` ignored the seed; `File.readBytes()`/`copyTo()` went through text and corrupted binary files. | Fixed in plan (Rev 6) | Seeded `kotlin.random.Random`; NSData / NSFileManager copies. |
| BUG-017 | `funhouse-engine-kotlin` | `objc_sync_enter` on Kotlin objects is not a reliable lock. | Fixed in plan (Rev 6) | atomicfu reentrant lock. |
| BUG-018 | `iosApp` | Rev 4 Python generator never wrote `project.pbxproj`. | Fixed in plan (Rev 6) | XcodeGen `project.yml`. |
| BUG-019 | App Store | Missing privacy manifest (NSUserDefaults, file timestamps are required-reason APIs). | Fixed in plan (Rev 6) | `PrivacyInfo.xcprivacy` in 4.3.E.2. |
| BUG-020 | `gepetto-utils`, `ads-lib` (published) | iOS artifacts declare internal dependencies without iOS variants: `gepetto-utils 2.1.3` → `circum 2.1.1`; `gcadslib 0.4.2` → `gepetto-utils 2.1.2`, `gclog 0.1.1`. iOS dependency resolution fails unless the consumer declares newer versions. | Open (step 0.7) | Workaround: declare `circum 2.1.2` and `gclog 0.1.2` directly in the consumer (6.2.0). Fix: update library catalogs and republish (`gepetto-utils 2.1.4`, `gcadslib 0.4.3`). |
| BUG-021 | FunHouse catalog | FunHouse pinned `circum 2.1.1`, `gclog 0.1.1`, `gcadslib 0.4.1`; these have no iOS artifacts. | Resolved (commit `e7cc007`, Rev 8) | Pins are now `circum 2.1.2`, `gclog 0.1.2`, `gepetto-utils 2.1.3`, `gcadslib 0.4.2`. Move to the 0.7 versions when they are published. |
| BUG-022 | `gcadslib` iOS | All ads and analytics functions are empty on iOS (only `checkFirstRun` works). Android FunHouse sends Firebase Analytics events; iOS sends none. | Open (Phase 5) | Accept for Phases 1–4 and declare "Data Not Collected". Phase 5: Swift bridge registered from `iosApp`. |
| BUG-023 | `shared:common` build | `-Xallow-kotlin-package` set per iOS target does not reach the shared `iosMain` metadata compilation; `compileIosMainKotlinMetadata` fails ("Only the Kotlin standard library is allowed to use the 'kotlin' package"). | Fixed in plan (Rev 9) | Set the flag in the top-level `kotlin { compilerOptions { } }` block (6.2.1). |
| BUG-024 | `shared:common` shims | iOS `java.io` shim had no `StreamTokenizer` (used by `AdventureKotlin.kt:703`) and fewer `PrintWriter.println` overloads than wasm. Colossal Cave would not compile. | Fixed in plan (Rev 9) | Copy the wasm `File.kt` and change only `FileImpl` (6.2.2.A). |
| BUG-025 | `composeApp` iOS `Main.kt` | Imported `com.funhouse.shared.common.Constants`, which does not exist. | Fixed in plan (Rev 9) | Use `com.gepetto.funhouse.Constants` (same package, no import). |
| BUG-026 | `iosApp` | `Info.plist` had no `CADisableMinimumFrameDurationOnPhone`; Compose stops the app at launch without it. | Fixed in plan (Rev 9) | Key added to `project.yml` `info.properties`. |
| BUG-027 | `shared:common` iOS | `isLocalWebSocketSupported = true` showed the Multiplayer category while sockets and discovery are stubs (App Store Guideline 2.1 risk). | Resolved (Rev 11) | Multiplayer implemented on iOS (6.4.2); the flag is `true` again. |
| BUG-028 | `funhouse-engine-kotlin` iOS | Plan said "match the desktopMain stubs", but `GameSocketDesktop.kt` is a real Java-WebSocket implementation (JVM-only). | Fixed in plan (Rev 9) | Explicit stub code in 6.4.2; client stub calls `onClose()`. |
| BUG-029 | `shared:common` iOS | iOS `readAssetFile` read only installed files; desktop reads the bundle. `dictionary.txt` is never installed, so Hangman always chose "randomize". | Fixed in plan (Rev 9) | Read `Res.readBytes("files/<name>")` first, then the installed copy. |
| BUG-031 | `composeApp` iOS `Main.kt` | `org.koin.core.context.GlobalContext` is not public on Kotlin/Native (Koin 4.2.2): `Unresolved reference 'GlobalContext'`. | Fixed (Rev 10) | `KoinPlatformTools.defaultContext().getOrNull()`. |
| BUG-032 | `composeApp` / `iosApp` | With `isStatic = true`, Kotlin 2.4 `embedAndSignAppleFrameworkForXcode` copies the static framework (an `ar` archive) into `iosApp.app/Frameworks`; the simulator refuses to install the app ("Failed to iterate on macho slices"). | Fixed (Rev 10) | `isStatic = false` (dynamic framework). |
| BUG-033 | `composeApp` / `iosApp` | The embed step copies the framework as `composeApp.framework` (Gradle project name), but `baseName = "ComposeApp"` makes the app load `ComposeApp.framework`; dyld fails on the case-sensitive iOS file system. | Fixed (Rev 10) | `baseName = "composeApp"`, `-framework composeApp`, `import composeApp` in Swift. |
| BUG-034 | `funhouse-engine-kotlin` iOS | Rev 10 iOS concurrency ran `gcThread` blocks as coroutines on `Dispatchers.Default` and kept `GcThreadLocal` as one shared field: in multiplayer, output for one player could go to another. | Fixed (Rev 11) | Real `NSThread` per `gcThread`, per-thread `GcThreadLocal`. Verified: a remote player's output went only to that player. |
| BUG-030 | Engine tests | Adding iOS targets creates `iosSimulatorArm64Test` for the engines' `commonTest`; the tests use a Mac-relative path and classpath reads, so they cannot pass in the simulator and would break `check`. Rev 10: `commonTest` also uses `java.lang`, so even `compileTestKotlinIosSimulatorArm64` fails. | Fixed (Rev 10) | Turn off every iOS test task (name contains `Test` and `Ios`) in both engine modules; keep `desktopTest`. |
| BUG-035 | `gcadslib` iOS / plan | No ads on iOS. Rev 9 said "FunHouse shows no ads", but FunHouse shows native ads on Android in 6 places (`AdNativeBanner`, `AdNativeLargeBanner`, `AdNativeFullBanner`, `AdNativeLeaderboard`), and the iOS actuals draw empty boxes. | Planned (Rev 14, Phase 5B) | Section 6.7: banner ads through a Swift bridge; the agent bumps `gcadslib` to `0.4.3` and publishes it locally; the owner publishes it to Maven Central. |
| BUG-036 | `shared:common` iOS | No game sounds on iOS (Roulette, Slot Machine, Craps…): all 13 `BaseKotlinGameSoundsIos.kt` actuals were empty. | Fixed (Rev 14), confirmed by the code owner on the simulator | `AVAudioPlayer` per sound; the Android mp3 files in `res/raw` are added to the app bundle by `project.yml` (6.2.3). Desktop and Web are still silent. |

*(Agents executing this plan: Add new entries above whenever a bug or obstacle is encountered during implementation)*
