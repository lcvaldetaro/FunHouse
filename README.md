# FunHouse Multiplatform 🕹️

Welcome to **FunHouse Multiplatform**, a premium Kotlin Multiplatform (KMP) rewrite of the classic **Gepetto Games Collection** (originally FunHouse Legacy). 

This project unifies a massive library of retro text adventures, classic board/card games, and interactive chatbots into a single, modern codebase that compiles for multiple platforms using Jetpack Compose Multiplatform.

---

## 📱 Supported Target Platforms
* **Android**: Optimized application layout matching Material 3 Adaptive Navigation standards.
* **Desktop**: Fully packaged native apps for **macOS** (`.dmg`, `.pkg`) and **Windows** (`.msi`, `.exe`).
* **Web (Wasm-JS)**: High-performance canvas-rendered browser target.
* **iOS**: iPhone and iPad (`iosArm64` devices, `iosSimulatorArm64` simulators on Apple Silicon Macs), wrapped by the Xcode project in `iosApp/`.

---

## 🎮 Game Directory & Architecture

The codebase is modularized using distinct feature modules located under `feature/`:

### 1. Game Engines & Adventure Collections
* **FunHouse Engine** (`:feature:funhouse-engine-kotlin`): Core CSV-driven multiplayer game engine powering:
  * *Island*
  * *FunHouse*
  * *Space Station Aegis*
  * *Steam Boat*
  * *Pinocchio*
  * *Peter and the Lost Boys*
  * *Robin Hood*
  * *Winnie's Hunny*
  * *Nutcracker and the Mouse King*
  * *The Wonderful Wizard of Oz*
  * *The Adventures of Gulliver*
  * *Alice's Adventures in Wonderland*
* **Wander Engine** (`:feature:wander-engine-kotlin`): Drive-driven logic engine powering:
  * *Wander Castle*
  * *Wander Aldebaran*
  * *Wander Library*
  * *Wander Logic Ops*

### 2. Migrated Classic Text Adventures
These games have been migrated from C/Fortran to clean, coroutine-based Kotlin:
* **Colossal Cave Adventure** (`:feature:colossal-cave-adventure-kotlin`)
* **Dinkum** (`:feature:dinkum-kotlin`)
* **Mystery Mansion** (`:feature:mistery-mansion-kotlin`)
* **Secret Forest** (`:feature:secret-forest-kotlin`)
* **Castle** (`:feature:castle-kotlin`)
* **Chimaera** (`:feature:chimaera-kotlin`)
* **Hangman** (`:feature:hangman-kotlin`)
* **Orb Of Zot** (`:feature:wizards-castle-kotlin`)

### 3. Casino & Chance Games
* **Blackjack** (`:feature:blackjack`)
* **Chess** (`:feature:chess`)
* **Craps** (`:feature:craps`)
* **Poker** (`:feature:poker`)
* **Roulette** (`:feature:roulette`)
* **Slot Machine** (`:feature:slot-machine`)

### 4. Interactive Chatbots & Arcades
* **Eliza** (`:feature:eliza-kotlin`): The classic conversational therapist chatbot.
* **Classic Arcades** (`:feature:classic-arcades`): Retro-inspired casual arcade modules.
  - Paddle Ball
  - Alien Invaders
  - Pinball
  - Retro Circuit
* **Space Wars** (`:feature:space-wars-kotlin`): Realtime space combat and strategy.

---

## 🛠️ Development & Build Tasks

Run all commands from the project root (`~/valdetaro/FunHouse`). Use `./gradlew` (or `gradlew.bat` on Windows) for
everything except the macOS installers, which use the `globalsdkgradlew` scripts. Do not run plain
`./gradlew assemble`: it also builds the release variants. For how the app is built inside, see
`.docs/HOW_IT_WORKS.md`.

### Prerequisites
* **JDK 21** (Gradle downloads it through the foojay toolchain resolver if it is missing).
* **Android**: Android SDK (`local.properties` → `sdk.dir`). Release builds also need the signing properties
  `gepetto.store_file`, `gepetto.store_psw`, `gepetto.key_alias`, `gepetto.key_psw` (for example in
  `~/.gradle/gradle.properties`).
* **iOS**: a Mac with Xcode, and XcodeGen (`brew install xcodegen`). The first iOS build downloads the
  Kotlin/Native toolchain (about 1 GB) into `~/.konan`.

### Android
| Task | Command | Output |
| :--- | :--- | :--- |
| Debug APK | `./gradlew :composeApp:assembleDebug` | `composeApp/build/outputs/apk/debug/` |
| Install debug on a connected device/emulator | `./gradlew :composeApp:installDebug` | — |
| Release bundle (Play Store) | `./gradlew :composeApp:bundleRelease` | `composeApp/build/outputs/bundle/release/` |
| Release APK | `./gradlew :composeApp:assembleRelease` | `composeApp/build/outputs/apk/release/` |

### Desktop (macOS, Windows)
| Task | Command | Output |
| :--- | :--- | :--- |
| Run the app | `./gradlew :composeApp:run` | — |
| App bundle without installer (current OS) | `./gradlew :composeApp:createDistributable` | `composeApp/build/compose/binaries/main/app/` |
| macOS installer, Apple Silicon (on an Apple Silicon Mac) | `./globalsdkgradlew :composeApp:packageDmg` | `composeApp/build/outputs/dmg/funhouse-m1.dmg` |
| macOS installer, Intel (on an Apple Silicon Mac) | `./globalsdkgradlew_intel :composeApp:packageDmg` | `composeApp/build/outputs/dmg/funhouse-intel.dmg` |
| macOS installer, Intel (on an Intel Mac) | `./globalsdkgradlew :composeApp:packageDmg` | `composeApp/build/outputs/dmg/funhouse-intel.dmg` |
| Windows installer (on Windows) | `gradlew.bat :composeApp:packageMsi` | `composeApp/build/outputs/msi/funhouse.msi` |

### Web (Wasm-JS)
| Task | Command | Output |
| :--- | :--- | :--- |
| Development server | `./devserver` (runs `:composeApp:wasmJsBrowserDevelopmentRun`) | served locally |
| Production bundle | `./compweb` (runs `:composeApp:wasmJsBrowserDistribution`) | `composeApp/build/dist/wasmJs/productionExecutable/` |

### iOS
| Task | Command | Output |
| :--- | :--- | :--- |
| Compile all modules (simulator / device) | `./gradlew compileKotlinIosSimulatorArm64` / `./gradlew compileKotlinIosArm64` | — |
| Kotlin framework only (simulator / device) | `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` / `./gradlew :composeApp:linkDebugFrameworkIosArm64` | `composeApp/build/bin/<target>/debugFramework/composeApp.framework` |
| Generate the Xcode project | `cd iosApp && xcodegen` | `iosApp/iosApp.xcodeproj` (not committed) |
| Build the app for the simulator | `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 17' -configuration Debug -derivedDataPath iosApp/build build` | `iosApp/build/Build/Products/Debug-iphonesimulator/iosApp.app` |
| Install and start on the booted simulator | `xcrun simctl install booted iosApp/build/Build/Products/Debug-iphonesimulator/iosApp.app` then `xcrun simctl launch booted com.gepetto.gamescollection` | — |
| Build for an iPhone | `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS,name=<device name>' -configuration Debug -derivedDataPath iosApp/build -allowProvisioningUpdates -allowProvisioningDeviceRegistration build` | `iosApp/build/Build/Products/Debug-iphoneos/iosApp.app` |
| Install and start on an iPhone | `xcrun devicectl device install app --device <device id> iosApp/build/Build/Products/Debug-iphoneos/iosApp.app` then `xcrun devicectl device process launch --device <device id> com.gepetto.gamescollection` | — |

Xcode builds the Kotlin framework itself (the pre-build script runs `:composeApp:embedAndSignAppleFrameworkForXcode`).
Building for an iPhone needs signing: put your Team ID in `iosApp/Configuration/Local.xcconfig`
(`DEVELOPMENT_TEAM = …`; this file is not committed). See `.artifacts/IOS_PORT_PLAN.md` section 3.5 for the
one-time iPhone setup. You can also open `iosApp/iosApp.xcodeproj` in Xcode and press **Cmd + R**.

### Checks
| Task | Command |
| :--- | :--- |
| Compile Android, desktop and web | `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` |
| Desktop updater tests | `./gradlew :composeApp:desktopTest` |
| Engine tests (desktop) | `./gradlew :feature:funhouse-engine-kotlin:desktopTest :feature:wander-engine-kotlin:desktopTest` |

---

## 📐 Architecture & Libraries
This repository uses the latest KMP ecosystem standards:
* **UI Framework**: Compose Multiplatform with **Material 3 Adaptive Suite**.
* **State Management**: **Circum (MVI)** for state flow where designated.
* **Logging**: `club.gepetto.GcLog` (avoid standard println/Log/Timber).
* **Localization**: Partially localized across German (`de`), Spanish (`es`), French (`fr`), Italian (`it`), Portuguese (`pt`), and English (`en`).
