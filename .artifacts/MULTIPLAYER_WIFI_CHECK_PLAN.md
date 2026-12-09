# FunHouse Mobile Multiplayer Wi-Fi Check Plan (Living Document)

**Status (Rev 4, 2026-12-09):** Phases 0–5 implemented and verified (`Step 0.1` through `Step 5.3` complete); Android debug APK installed and launched on `Pixel 6 - 17` (`18241FDF600B9V`, `Step 6.1` item 0 passed). Ready for manual Wi-Fi ON/OFF smoke checks (**Phase 6: `Step 6.1` items 1–4, `Step 6.2`**) and owner review (**`Step 6.3`**).
- **Baseline commit:** `4699129` (updates this plan to Rev 2; all application code remains identical to `2ddbdb7` / `52a99ab`). `versionName = "2.1.69"`, `versionCode = "169"` in `../gradle/libs.versions.toml`.
- **Completed:** Phases 0–5 (`LanAddresses.kt`, `ConcurrencyHelpers.kt` common + 4 actuals, 6 `strings.xml` files, `NoWifiDialog.kt`, `FunHouseIntentProcessor.kt`, `MainLoadedState.kt`, `LanAddressSelectionTest.kt`, `MultiplayerStringsTest.kt`, `MultiplayerWifiCheckTest.kt`, `../.docs/HOW_IT_WORKS.md`, all-target compilation + `:composeApp:assembleDebug`, and `:composeApp:installDebug` + startup verification). Pre-existing `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` failure logged as `BUG-006`.
- **Remaining:** Manual device smoke checks (`Step 6.1` items 1–4 on Android, `Step 6.2` on attached iPhone 16 Pro Max `00008140-000408822646801C`) and owner sign-off (`Step 6.3`).
- **Active blocker / handoff note:** None. All edits are unstaged (`git status --short`) for owner inspection.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths in this document are relative to `~/valdetaro/FunHouse` unless prefixed with `~/`.

---

## How to Use and Maintain This Living Document

Every agent working on this task **must** treat this file as a live state machine and handoff log so another agent can pick up at any moment:

1. **Before writing code:**
   - Read the **Status** header above, **§2 (Hard Rules & Architectural Decisions)**, the end of **§9 (Change & Progress Log)**, and every row in **§10 (Bug & Issue Tracker)**.
   - Run the baseline check in **Step 0.1** to confirm `git status`, `HEAD`, and file line counts before editing anything. Do not revert or touch any pre-existing owner edits.
2. **During execution:**
   - Work sequentially from the first unchecked checkbox (`- [ ]`) in **§6 (Step-by-Step Execution Checklist)**.
   - Complete the step, run its verification command, and immediately mark the checkbox `- [x]` in this file.
   - **Log every plan modification or completed phase** by appending a row to **§9 (Change & Progress Log)** and incrementing the `Rev N` counter in the **Status** header.
   - **Log every bug, compile failure, test failure, or unexpected platform quirk** in **§10 (Bug & Issue Tracker)** using the next sequential ID (`BUG-004`, `BUG-005`, ...). Log the bug **even if you fix it immediately in the same step**, recording symptom, root cause, fix, and affected files.
3. **When pausing, blocked, or finishing a session:**
   - Update the **Status** header at line 3 with the exact current step, modified files in the working tree, verification commands that passed, and what the next agent (or owner) must do next.
   - Run the repository hygiene check in **Step 5.3** so no transient test artifacts or staged changes remain.

---

## 1. Context & Goal

Line 1 of `../.agents/TODO.txt` states:
> `[ ] when users click on the multiplayer menu button, if WIFI is not available, let them know the can't play`

### Current Behavior
On the home screen (`../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/MainLoadedState.kt` + `ui/common/NavigationButtons.kt`), tapping the **Multip** (`GameType.MULTIPLAYER`) button in the category navigation bar/rail unconditionally switches into `CategoryContent` displaying all 8 multiplayer games, even when a mobile device (Android phone/tablet or iPhone/iPad) has Wi-Fi turned off or disconnected (for example, running on cellular mobile data or offline). Currently, missing Wi-Fi is only detected later if the user picks a game, enters `MultiplayerLobbyContent`, and taps **Host a new game** (`MpHostChosen`), while tapping **Join a game** still runs a 5-second discovery scan over no Wi-Fi network.

### Desired Behavior (Confirmed with Owner)
1. **Mobile-only check (Android & iOS):**
   - **Desktop (macOS/Windows) and Web (`wasmJs`) perform NO Wi-Fi check at all.** Clicking **Multip** on Desktop or Web immediately opens the Multiplayer category as before (preserving Web's existing `isLocalWebSocketSupported` visibility guard).
   - **Android and iOS** check live whether Wi-Fi (or wired Ethernet on Android TV / USB-C Ethernet adapter) is connected with a usable local IPv4 address each time the user taps the **Multip** menu button. Cellular/mobile data (`4G`/`5G`), cellular IMS tunnels (`ipsec*`), VPNs (`tun*`/`utun*`/`ppp*`), loopback (`127.*`), and link-local (`169.254.*`) do **not** count as Wi-Fi.
2. **When Wi-Fi is NOT available on Android or iOS:**
   - Do **not** switch into `GameType.MULTIPLAYER`. Keep the user on the Home screen or whichever category (`SKILL`, `ADVENTURE`, etc.) was previously open, and ensure the **Multip** navigation item does not remain visually selected/highlighted in `GcAdaptiveScaffold` (`BUG-003`).
   - Display a themed Compose `AlertDialog` (`NoWifiDialog`, styled with `sysBackgroundColor()` and `sysForegroundColor()` matching `UpdateDialog.kt`, localized across all 6 languages `en`, `de`, `es`, `fr`, `it`, `pt`) with a clear title, short message telling the user to connect to Wi-Fi to play multiplayer games, and an **OK** button to dismiss.
3. **When Wi-Fi IS available (or after the user connects to Wi-Fi and taps Multip again):**
   - Proceed normally into the `GameType.MULTIPLAYER` category list without requiring an app restart.
4. **Mid-session safety net preserved:**
   - Keep the existing `NO_WIFI` check in `MpHostChosen` (`FunHouseIntentProcessor.kt`) and `GengameKotlin.kt` untouched in case Wi-Fi drops *after* the user has already entered the Multiplayer category.

### Out of Scope
- Any network/online check on Desktop or Web (`wasmJs`).
- Modifying `GepettoLabs/gepetto-utils` or any other library/app outside `~/valdetaro/FunHouse`.
- Bumping `versionCode` / `versionName` in `../gradle/libs.versions.toml` or ticking `[x]` on line 1 of `.agents/TODO.txt` (owner responsibility after code review).

---

## 2. Hard Rules & Architectural Decisions

### 2.1 Hard Rules (from Workspace & Project `../.agents/AGENTS.md`)
- **R-1 — Strict scope:** Touch only the files listed in **§3 (File Map)**. Do not refactor unrelated games, modules, or `GepettoLabs` libraries.
- **R-2 — Never commit, stage, or push:** Never run `git add`, `git commit`, or `git push`. Leave all modified and new files unstaged in the working tree for owner inspection.
- **R-3 — Logging via `GcLog` only:** Use `club.gepetto.GcLog` (`GcLog.d(...)`, `GcLog.e(throwable, "...")`) for all logging. Never use `println`, `android.util.Log`, or `Timber`.
- **R-4 — Compose theming & previews:** Use `sysBackgroundColor()` and `sysForegroundColor()` from `club.gepetto.composeutils`. Ensure readability in both light and dark modes. Add `@PreviewLightDark` and `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` previews wrapped in `GcTheme {}` for `NoWifiDialog`.
- **R-5 — Localization & strict placeholders:** Define all user-facing dialog text in all 6 Compose resource files (`values`, `values-de`, `values-es`, `values-fr`, `values-it`, `values-pt`) under `../shared/common/src/commonMain/composeResources`. Never use Android-escaped apostrophes (`\'` — use plain `'` or `&#x27;`) and never leave raw `%` characters. Validate all 6 locales with automated unit tests (`MultiplayerStringsTest` and `MultiplayerWifiCheckTest`).
- **R-6 — Testing discipline:** Use `kotlin.test` (`@Test`, `assertEquals`, `assertTrue`, `assertFalse`). Wrap any global state mutation (`Locale.setDefault`) in `try-finally`. Revert any engine-test side effects on the tracked files `feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_*.sav.json` (note the `../feature` prefix — `BUG-005`) after running `:feature:funhouse-engine-kotlin:desktopTest`. If a pre-existing test fails, assume new code caused the failure first.
- **R-7 — Build rules:** Always use `./gradlew`. Never run plain `./gradlew assemble` (which builds release variants) and never use `globalsdkgradlew` except when explicitly generating release `.dmg` installers.
- **R-8 — Technical writing (ASD-STE100):** English UI strings and `../.docs/HOW_IT_WORKS.md` updates must follow ASD-STE100 Simplified Technical English and never contain LaTeX/KaTeX markup.
- **R-9 — `FunHouseIntentProcessor` must keep a no-argument constructor:** Desktop, iOS, and Web create the processor with Koin `single { FunHouseIntentProcessor() }` (`../composeApp/src/desktopMain/kotlin/Main.kt`, `composeApp/src/iosMain/kotlin/Main.kt`, `composeApp/src/wasmJsMain/kotlin/main.kt`). **Android has no Koin entry:** `MainView.kt` calls `circumIntentProcessor<FunHouseIntentProcessor>()`, which on Android uses `ViewModelProvider(activity).get(FunHouseIntentProcessor::class.java)` (default reflection factory, needs a JVM no-arg constructor). Kotlin generates that constructor only when **every** primary-constructor parameter has a default value. Never add a constructor parameter without a default; Step 6.1 verifies that the Android app still opens.

### 2.2 Architectural Decisions

| ID | Decision | Rationale |
| :--- | :--- | :--- |
| **D-1** | Declare `expect fun isMultiplayerWifiAvailable(): Boolean` in `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/util/ConcurrencyHelpers.kt` (package `com.funhouse.feature.funhouseenginekotlin.util`), with platform `actual`s in `androidMain`, `iosMain`, `desktopMain`, and `wasmJsMain`. | `ConcurrencyHelpers.kt` already hosts `getLanIpv4Addresses()` and `bindServerToLanAddressOnly()`, and `composeApp` already imports them in `FunHouseIntentProcessor.kt`. Keeping all LAN/Wi-Fi detection in one place avoids duplicating platform network code in `../shared/common`. |
| **D-2** | Desktop (`desktopMain`) and Web (`wasmJsMain`) implement `actual fun isMultiplayerWifiAvailable(): Boolean = true`. | Owner requirement: Desktop and Web need no Wi-Fi checks at all; only mobile devices (Android and iOS) that can have Mobile + Wi-Fi networking are checked. |
| **D-3** | Add pure function `isMobileWifiInterfaceCandidate(candidates: List<InterfaceAddress>, hasAuthoritativeConnectivityManager: Boolean): Boolean` and expand `excludedInterfacePrefixes` (`"ipsec"`, `"ppp"`, `"epdg"`, `"seth_lte"`, `"qmi"`, `"rev_rmnet"`) in `LanAddresses.kt`. | Fixes `BUG-001` (Android `NetworkInterface` fallback accepting unrecognized OEM cellular interfaces when `ConnectivityManager` already knows Wi-Fi is off, while still allowing explicit Wi-Fi Hotspot AP interfaces `ap*`/`wlan*`/`swlan*`) and `BUG-002` (iOS `ipsec*` IMS/VoLTE or `ppp*` interfaces passing `selectLanAddresses` when `en0` Wi-Fi is off). Being pure in `commonMain`, every mobile scenario is deterministic and unit-tested. |
| **D-4** | Model the dialog visibility in MVI on `FunHouseState.Loaded` (`val showNoWifiDialog: Boolean = false`) with two new actions, `FunHouseAction.MultiplayerWifiUnavailable` (opens the dialog) and `FunHouseAction.DismissNoWifiDialog` (closes it). Add one constructor parameter with a default, `loadInitialGames: Boolean = true`, so tests can skip the asynchronous `getGamesList()` in `init`. The processor does **not** check Wi-Fi itself. | Follows FunHouse's Circum MVI architecture (`../.agents/AGENTS.md`), keeps the no-arg constructor needed by Koin (Desktop/iOS/Web) and Android's `ViewModelProvider` (`R-9`), prevents `BackClicked` from calling `System.exit(0)` while the dialog is open, and enables fast, synchronous unit testing in `:composeApp:desktopTest`. |
| **D-5** | **Single Wi-Fi check, in the UI (`BUG-004`).** In `MainLoadedState.kt`, `onCategoryChosen` calls `isWifiAvailable()` exactly once when `type == GameType.MULTIPLAYER`. If it returns `false`: do not change `choice`/`categoryClicked`, increment `scaffoldResetKey`, and send `FunHouseAction.MultiplayerWifiUnavailable`. If `true` (or any other category): behave exactly as today (`UpdateGameType(type)`). Wrap `GcAdaptiveScaffold` in `key(scaffoldResetKey)` and render `NoWifiDialog` when `state.showNoWifiDialog` is true. | One decision point means the UI and the processor can never disagree (Rev 1 checked twice; Wi-Fi changing between the two calls produced "nothing happens but `currentGameType` = MULTIPLAYER" or "Multiplayer list plus dialog"). Prevents a 1-frame flash of `CategoryContent(GameType.MULTIPLAYER)`, preserves the previously selected category, and resets `GcAdaptiveScaffold`'s internal `rememberSaveable` destination index (`BUG-003`) without modifying `gepetto-utils`. |
| **D-6** | Name the 3 new string resources `mp_no_wifi_title`, `mp_no_wifi_message`, and `mp_no_wifi_ok`, and register them in `MultiplayerStringsTest.expectedStringKeys`. | `MultiplayerStringsTest` automatically enforces that every `mp_*` key in `values/strings.xml` matches `expectedStringKeys` and exists across all 6 locales without `\'` or invalid `%` specifiers. |
| **D-7** | Leave `FunHouseIntentCommand.UpdateGameType` handling **unchanged** (it only sets `currentGameType`; it does not call `setState`). | Circum's `setState` pushes onto the processor's state stack and re-emits the state. Rev 1 added a `setState` to every category tap, which is an unrequested behavior change. |

---

## 3. File Map (Verify Before Editing)

Line counts below were verified at commit `2ddbdb7` on 2026-12-09 and re-verified unchanged at `52a99ab` (Rev 2 review):

| Path (relative to `~/valdetaro/FunHouse`) | Current State | Planned Change |
| :--- | :--- | :--- |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/LanAddresses.kt` | 75 lines | Expand `excludedInterfacePrefixes` with `"ipsec"`, `"ppp"`, `"epdg"`, `"seth_lte"`, `"qmi"`, `"rev_rmnet"` (`BUG-001`, `BUG-002`); add pure helper `isMobileWifiInterfaceCandidate(...)`. |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/util/ConcurrencyHelpers.kt` | 54 lines | Declare `expect fun isMultiplayerWifiAvailable(): Boolean`. |
| `../feature/funhouse-engine-kotlin/src/androidMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt` | 201 lines | Extract shared candidate collector helper and implement `actual fun isMultiplayerWifiAvailable(): Boolean` using `ConnectivityManager` (`TRANSPORT_WIFI` / `TRANSPORT_ETHERNET`) + `isMobileWifiInterfaceCandidate(..., hasAuthoritativeConnectivityManager = cm != null)` (`BUG-001`). |
| `../feature/funhouse-engine-kotlin/src/iosMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt` | 256 lines | Extract private `collectIosInterfaceCandidates()` helper (shared with `getLanIpv4Addresses()`) and implement `actual fun isMultiplayerWifiAvailable(): Boolean` using `isMobileWifiInterfaceCandidate(candidates, hasAuthoritativeConnectivityManager = false)` (`BUG-002`). |
| `../feature/funhouse-engine-kotlin/src/desktopMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt` | 164 lines | Implement `actual fun isMultiplayerWifiAvailable(): Boolean = true`. |
| `../feature/funhouse-engine-kotlin/src/wasmJsMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt` | 101 lines | Implement `actual fun isMultiplayerWifiAvailable(): Boolean = true`. |
| `../shared/common/src/commonMain/composeResources/values/strings.xml` | 242 lines | Add `mp_no_wifi_title`, `mp_no_wifi_message`, and `mp_no_wifi_ok` before `</resources>`. |
| `../shared/common/src/commonMain/composeResources/values-de/strings.xml` | 88 lines | Add German translations of `mp_no_wifi_title`, `mp_no_wifi_message`, `mp_no_wifi_ok`. |
| `../shared/common/src/commonMain/composeResources/values-es/strings.xml` | 88 lines | Add Spanish translations of `mp_no_wifi_title`, `mp_no_wifi_message`, `mp_no_wifi_ok`. |
| `../shared/common/src/commonMain/composeResources/values-fr/strings.xml` | 88 lines | Add French translations of `mp_no_wifi_title`, `mp_no_wifi_message`, `mp_no_wifi_ok`. |
| `../shared/common/src/commonMain/composeResources/values-it/strings.xml` | 88 lines | Add Italian translations of `mp_no_wifi_title`, `mp_no_wifi_message`, `mp_no_wifi_ok`. |
| `../shared/common/src/commonMain/composeResources/values-pt/strings.xml` | 88 lines | Add Portuguese translations of `mp_no_wifi_title`, `mp_no_wifi_message`, `mp_no_wifi_ok`. |
| `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/NoWifiDialog.kt` | **New file** | Compose Multiplatform `NoWifiDialog` (`AlertDialog` styled with `sysBackgroundColor()` / `sysForegroundColor()`) + `@PreviewLightDark` and `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` wrapped in `GcTheme {}`. |
| `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt` | 767 lines | Add default-arg constructor param `loadInitialGames: Boolean = true` (`R-9`); add `showNoWifiDialog: Boolean = false` to `FunHouseState.Loaded`; add `FunHouseAction.MultiplayerWifiUnavailable` and `FunHouseAction.DismissNoWifiDialog` with handlers in `onActionClicked`; guard `BackClicked`. `UpdateGameType` stays unchanged (`D-7`). |
| `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/MainLoadedState.kt` | 182 lines | Add `isWifiAvailable: () -> Boolean = ::isMultiplayerWifiAvailable`; on a `GameType.MULTIPLAYER` tap, call it once and, when `false`, keep `choice`/`categoryClicked`, increment `scaffoldResetKey` (key around `GcAdaptiveScaffold`, `BUG-003`) and send `FunHouseAction.MultiplayerWifiUnavailable` (`D-5`, `BUG-004`); display `NoWifiDialog` when `state.showNoWifiDialog` is true. |
| `../feature/funhouse-engine-kotlin/src/commonTest/kotlin/com/funhouse/funhouse_engine/LanAddressSelectionTest.kt` | 131 lines | Add unit tests for `isMobileWifiInterfaceCandidate` and excluded cellular/IMS/VPN prefixes (`ipsec0`, `ppp0`, `epdg0`, `seth_lte0`, `qmi0`, `rev_rmnet0`, Android hotspot `ap0`, iOS `en0`). |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/MultiplayerStringsTest.kt` | 173 lines | Add `"mp_no_wifi_title"`, `"mp_no_wifi_message"`, `"mp_no_wifi_ok"` to `expectedStringKeys`. |
| `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/MultiplayerWifiCheckTest.kt` | **New file** | Unit tests covering MVI transitions (dialog opened from Home, dialog opened from another category, dismiss, Back button while dialog open, `UpdateGameType` does not push a state, desktop `isMultiplayerWifiAvailable() == true`, and 6-locale `getString` check). See **§5.2** for the synchronous test harness. |
| `../.docs/HOW_IT_WORKS.md` | 249 lines | Update §8 (Multiplayer) to document the mobile Wi-Fi check on the **Multip** category button, and §11 (Testing) to list `MultiplayerWifiCheckTest`, in ASD-STE100 Simplified Technical English. |
| `../.agents/TODO.txt` | 13 lines | **Already done** in commit `52a99ab` (line 1 references this plan). No change; keep `[ ]` unchecked until owner sign-off. |
| `MULTIPLAYER_WIFI_CHECK_PLAN.md` | **This file** | Living execution plan, progress log (§9), and bug tracker (§10). |

---

## 4. Detailed Technical Specification

### 4.1 Mobile Wi-Fi Candidate Logic in `LanAddresses.kt`

In `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/LanAddresses.kt`:

1. Update `excludedInterfacePrefixes` (lines 10–14) to include mobile IMS/VoWiFi, PPP, and non-Qualcomm cellular prefixes (`BUG-001`, `BUG-002`):
   ```kotlin
   private val excludedInterfacePrefixes = listOf(
       "lo", "rmnet", "rev_rmnet", "ccmni", "pdp", "wwan", "radio", "clat", "v4-",
       "seth_lte", "qmi", "epdg", "ipsec", "ppp", "dummy",
       "docker", "vbox", "vmnet", "vmenet", "vnic", "bridge", "tun", "utun",
       "tap", "p2p", "aware", "awdl", "llw", "bond", "sit", "ip6tnl", "gif", "stf"
   )
   ```
2. Add `wifiApInterfacePrefixes` and `isMobileWifiInterfaceCandidate`:
   ```kotlin
   private val wifiApInterfacePrefixes = listOf(
       "wlan", "wifi", "wl", "swlan", "ap"
   )

   /**
    * Pure, unit-tested mobile Wi-Fi / local-LAN availability check used on Android and iOS.
    *
    * - If the OS explicitly tagged an interface as Wi-Fi or Ethernet (`osSaysWifiOrEthernet == true`,
    *   e.g. Android `ConnectivityManager` with `TRANSPORT_WIFI` or `TRANSPORT_ETHERNET`) and its IPv4
    *   is valid according to `selectLanAddresses`, returns `true`.
    * - Otherwise, when `hasAuthoritativeConnectivityManager` is `true` (Android with a live
    *   `ConnectivityManager` that reported NO active Wi-Fi/Ethernet network), accepts fallback
    *   `NetworkInterface` entries ONLY if their interface name starts with an explicit Wi-Fi / hotspot AP
    *   prefix (`wlan*`, `wifi*`, `wl*`, `swlan*`, `ap*`) so Android Wi-Fi Hotspot hosting still works
    *   while unrecognized OEM cellular/USB interfaces cannot produce false positives (`BUG-001`).
    * - When `hasAuthoritativeConnectivityManager` is `false` (iOS `getifaddrs`, where Wi-Fi/Ethernet
    *   interfaces are `en*`, or Android without `ConnectivityManager`), requires the interface name to
    *   start with one of `preferredInterfacePrefixes` (`wlan*`, `wifi*`, `wl*`, `swlan*`, `ap*`, `eth*`, `en*`)
    *   and pass `selectLanAddresses` (`BUG-002`).
    */
   fun isMobileWifiInterfaceCandidate(
       candidates: List<InterfaceAddress>,
       hasAuthoritativeConnectivityManager: Boolean
   ): Boolean {
       val osVerified = candidates.filter { it.osSaysWifiOrEthernet }
       if (selectLanAddresses(osVerified).isNotEmpty()) {
           return true
       }

       val allowedPrefixes = if (hasAuthoritativeConnectivityManager) {
           wifiApInterfacePrefixes
       } else {
           preferredInterfacePrefixes
       }

       val fallbackWifiCandidates = candidates.filter { candidate ->
           val nameLower = candidate.interfaceName.trim().lowercase()
           allowedPrefixes.any { prefix -> nameLower.startsWith(prefix) }
       }
       return selectLanAddresses(fallbackWifiCandidates).isNotEmpty()
   }
   ```

### 4.2 Platform `expect` / `actual` `isMultiplayerWifiAvailable()`

1. **Common (`../feature/funhouse-engine-kotlin/src/commonMain/kotlin/util/ConcurrencyHelpers.kt`):**
   ```kotlin
   expect fun isMultiplayerWifiAvailable(): Boolean
   ```
2. **Android (`../feature/funhouse-engine-kotlin/src/androidMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt`):**
   Extract a private helper `collectAndroidInterfaceCandidates(): Pair<List<InterfaceAddress>, Boolean>` from `getLanIpv4Addresses()` that returns `(candidates, cmAvailable)` where `cmAvailable = (cm != null)` (set `true` once `ConnectivityManager` is queried without throwing).
   - Keep `getLanIpv4Addresses()` returning `selectLanAddresses(collectAndroidInterfaceCandidates().first)` (now benefiting from the expanded `excludedInterfacePrefixes`).
   - Implement:
     ```kotlin
     actual fun isMultiplayerWifiAvailable(): Boolean {
         val (candidates, cmAvailable) = collectAndroidInterfaceCandidates()
         return com.funhouse.feature.funhouseenginekotlin.net.isMobileWifiInterfaceCandidate(
             candidates = candidates,
             hasAuthoritativeConnectivityManager = cmAvailable
         )
     }
     ```
   *Note on permissions:* `../composeApp/src/androidMain/AndroidManifest.xml` already declares `android.permission.ACCESS_NETWORK_STATE` (line 4) and `android.permission.ACCESS_WIFI_STATE` (line 11); both are normal (install-time) permissions requiring no runtime prompt.
3. **iOS (`../feature/funhouse-engine-kotlin/src/iosMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt`):**
   Extract a private helper `collectIosInterfaceCandidates(): List<InterfaceAddress>` from `getLanIpv4Addresses()` (using `getifaddrs`, `AF_INET`, `IFF_UP`, non-`IFF_LOOPBACK` — note `getifaddrs` only reads local NIC state and does **not** trigger the iOS Local Network permission dialog).
   - Keep `getLanIpv4Addresses()` returning `selectLanAddresses(collectIosInterfaceCandidates())`.
   - Implement:
     ```kotlin
     actual fun isMultiplayerWifiAvailable(): Boolean {
         val candidates = collectIosInterfaceCandidates()
         return com.funhouse.feature.funhouseenginekotlin.net.isMobileWifiInterfaceCandidate(
             candidates = candidates,
             hasAuthoritativeConnectivityManager = false
         )
     }
     ```
4. **Desktop (`../feature/funhouse-engine-kotlin/src/desktopMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt`):**
   ```kotlin
   actual fun isMultiplayerWifiAvailable(): Boolean = true
   ```
5. **Web (`../feature/funhouse-engine-kotlin/src/wasmJsMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt`):**
   ```kotlin
   actual fun isMultiplayerWifiAvailable(): Boolean = true
   ```

### 4.3 Localized Strings Across All 6 Languages

Add the following 3 entries before `</resources>` in each `strings.xml` under `../shared/common/src/commonMain/composeResources` (no `%` placeholders needed, no `\'` escapes; ASD-STE100 compliant English):

- **`values/strings.xml` (English):**
  ```xml
      <string name="mp_no_wifi_title">Wi‑Fi Not Available</string>
      <string name="mp_no_wifi_message">Multiplayer games need a Wi‑Fi connection. Connect to Wi‑Fi and try again.</string>
      <string name="mp_no_wifi_ok">OK</string>
  ```
- **`values-de/strings.xml` (German):**
  ```xml
      <string name="mp_no_wifi_title">WLAN nicht verfügbar</string>
      <string name="mp_no_wifi_message">Mehrspieler-Spiele benötigen eine WLAN-Verbindung. Verbinden Sie sich mit einem WLAN und versuchen Sie es erneut.</string>
      <string name="mp_no_wifi_ok">OK</string>
  ```
- **`values-es/strings.xml` (Spanish):**
  ```xml
      <string name="mp_no_wifi_title">Wi‑Fi no disponible</string>
      <string name="mp_no_wifi_message">Los juegos multijugador necesitan una conexión Wi‑Fi. Conéctate a una red Wi‑Fi e inténtalo de nuevo.</string>
      <string name="mp_no_wifi_ok">Aceptar</string>
  ```
- **`values-fr/strings.xml` (French):**
  ```xml
      <string name="mp_no_wifi_title">Wi‑Fi non disponible</string>
      <string name="mp_no_wifi_message">Les jeux multijoueurs nécessitent une connexion Wi‑Fi. Connectez-vous au Wi‑Fi et réessayez.</string>
      <string name="mp_no_wifi_ok">OK</string>
  ```
- **`values-it/strings.xml` (Italian):**
  ```xml
      <string name="mp_no_wifi_title">Wi‑Fi non disponibile</string>
      <string name="mp_no_wifi_message">I giochi multigiocatore richiedono una connessione Wi‑Fi. Connettiti al Wi‑Fi e riprova.</string>
      <string name="mp_no_wifi_ok">OK</string>
  ```
- **`values-pt/strings.xml` (Portuguese):**
  ```xml
      <string name="mp_no_wifi_title">Wi‑Fi indisponível</string>
      <string name="mp_no_wifi_message">Os jogos multiplayer precisam de uma conexão Wi‑Fi. Conecte-se ao Wi‑Fi e tente novamente.</string>
      <string name="mp_no_wifi_ok">OK</string>
  ```

### 4.4 `NoWifiDialog.kt` Composable

Create `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/NoWifiDialog.kt`:

```kotlin
package com.gepetto.funhouse.ui.main

import androidx.compose.foundation.border
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import club.gepetto.composeutils.GcTheme
import club.gepetto.composeutils.sysBackgroundColor
import club.gepetto.composeutils.sysForegroundColor
import com.funhouse.shared.common.generated.resources.Res
import com.funhouse.shared.common.generated.resources.mp_no_wifi_message
import com.funhouse.shared.common.generated.resources.mp_no_wifi_ok
import com.funhouse.shared.common.generated.resources.mp_no_wifi_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoWifiDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = sysForegroundColor()
    AlertDialog(
        modifier = modifier.border(width = 2.dp, color = textColor, shape = MaterialTheme.shapes.medium),
        containerColor = sysBackgroundColor(),
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.mp_no_wifi_title),
                color = textColor
            )
        },
        text = {
            Text(
                text = stringResource(Res.string.mp_no_wifi_message),
                color = textColor
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.mp_no_wifi_ok),
                    color = textColor
                )
            }
        }
    )
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun NoWifiDialogPreview() {
    GcTheme {
        NoWifiDialog(onDismiss = {})
    }
}
```

### 4.5 MVI Changes in `FunHouseIntentProcessor.kt`

In `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`:

The processor does **not** check Wi-Fi (`D-5`). Do **not** import `isMultiplayerWifiAvailable` here.

1. Leave `is FunHouseIntentCommand.UpdateGameType -> { currentGameType = intent.gameType }` (lines 68–70) exactly as it is (`D-7`).
2. Update class header and `init` block (lines 40, 58–60). The parameter **must** keep its default (`R-9`):
   ```kotlin
   class FunHouseIntentProcessor(
       loadInitialGames: Boolean = true
   ) : CircumIntentProcessor<FunHouseState, FunHouseIntentCommand, CircumEffect>() {
   ```
   and:
   ```kotlin
   init {
       if (loadInitialGames) {
           getGamesList()
       }
   }
   ```
3. Update `FunHouseState.Loaded` (lines 685–690):
   ```kotlin
   data class Loaded(
       val gameList: GameList,
       val cached: Boolean = false,
       val gameType: GameType? = null,
       val forceType: Boolean? = null,
       val showNoWifiDialog: Boolean = false
   ) : FunHouseState
   ```
4. Add the two actions to `FunHouseAction` (around line 760):
   ```kotlin
   data object MultiplayerWifiUnavailable : FunHouseAction
   data object DismissNoWifiDialog : FunHouseAction
   ```
   `onActionClicked` (line 193) is the only `when` over `FunHouseAction` in the codebase; it is a sealed-interface `when`, so both new actions **must** get a branch there or compilation fails.
5. Handle both actions in `onActionClicked`. Use `state.copy(...)` only — never build a new `Loaded` from separate fields:
   ```kotlin
   is FunHouseAction.MultiplayerWifiUnavailable -> {
       GcLog.d("Multiplayer menu clicked while Wi-Fi is not available")
       if (state is FunHouseState.Loaded && !state.showNoWifiDialog) {
           setState(state.copy(showNoWifiDialog = true, forceType = null))
       }
   }

   is FunHouseAction.DismissNoWifiDialog -> {
       if (state is FunHouseState.Loaded && state.showNoWifiDialog) {
           setState(state.copy(showNoWifiDialog = false, forceType = null))
       }
   }
   ```
   `forceType = null` matters: `HomeClicked` sets `forceType = true`, and `MainLoadedState` line 72 then forces `categoryClicked = state.gameType` on every recomposition.
6. Safeguard `FunHouseAction.BackClicked` (`else ->` branch, around line 277) so a Back that reaches the processor while `showNoWifiDialog` is true closes the dialog instead of calling `System.exit(0)`. On Android the `AlertDialog` window normally consumes Back itself (it calls `onDismissRequest`), so this guard is a safety net for Desktop/iOS and for timing edge cases:
   ```kotlin
   if (state is FunHouseState.Loaded) {
       if (state.showNoWifiDialog) {
           setState(state.copy(showNoWifiDialog = false, forceType = null))
           return
       }
       System.exit(0)
   }
   ```

### 4.6 Home Screen Navigation Integration in `MainLoadedState.kt`

In `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/MainLoadedState.kt`:

1. Import `androidx.compose.runtime.key`, `com.funhouse.feature.funhouseenginekotlin.util.isMultiplayerWifiAvailable`, and `com.funhouse.shared.common.models.GameType`.
2. Add optional parameter `isWifiAvailable: () -> Boolean = ::isMultiplayerWifiAvailable` to `MainLoadedState(...)` and add `var scaffoldResetKey by remember { mutableStateOf(0) }`.
3. Update `onCategoryChosen` (lines 119–124). This is the **only** place that checks Wi-Fi (`D-5`, `BUG-004`); call `isWifiAvailable()` once per tap and only for `GameType.MULTIPLAYER`:
   ```kotlin
   onCategoryChosen = { ch, type ->
       showProfile = false
       if (type == GameType.MULTIPLAYER && !isWifiAvailable()) {
           scaffoldResetKey++
           onClickAction(FunHouseAction.MultiplayerWifiUnavailable)
       } else {
           choice = ch
           categoryClicked = type
           onIntentCommand(FunHouseIntentCommand.UpdateGameType(type))
       }
   },
   ```
   (`onClickAction` is wired in `MainView.kt` line 51 to `sendIntentCommand(FunHouseActionClickedCommand(it))`.)
4. Wrap `GcAdaptiveScaffold(...)` (lines 138–150) in `key(scaffoldResetKey) { ... }` so `GcAdaptiveScaffold`'s internal `rememberSaveable` destination selection index resets when a `Multip` tap is blocked (`BUG-003`), while `NavigationButtons` continues highlighting the actual active button via `currentChoice = choice`.
   **Accepted trade-off (owner-approved, Rev 2):** the reset also rebuilds `CategoryContent` inside the scaffold, so the user loses the scroll position of the open category, and the Material "selected" pill indicator disappears from the open category (index `-1`) until the next tap. The `GcNavButton` highlight driven by `choice` stays correct. A full fix needs a `gepetto-utils` change (out of scope).
5. Render `NoWifiDialog` at the bottom of `BoxWithConstraints` (after `if (showProfile) ...`):
   ```kotlin
   if (state.showNoWifiDialog) {
       NoWifiDialog(
           onDismiss = { onClickAction(FunHouseAction.DismissNoWifiDialog) }
       )
   }
   ```

---

## 5. Testing & Verification Specification

### 5.1 Engine Unit Tests (`../feature/funhouse-engine-kotlin`)
1. **`LanAddressSelectionTest.kt`:**
   - `testMobileWifiCheckAndroidWifiOffCellularOn`: `hasAuthoritativeConnectivityManager = true` with `rmnet0` (`10.12.0.5`) and unrecognized OEM cellular `seth_lte0` / `oem_cell0` (`10.99.1.2`, `osSaysWifiOrEthernet = false`) → `assertFalse(...)`.
   - `testMobileWifiCheckAndroidWifiConnected`: `hasAuthoritativeConnectivityManager = true` with `wlan0` (`192.168.1.20`, `osSaysWifiOrEthernet = true`) → `assertTrue(...)`.
   - `testMobileWifiCheckAndroidHotspotAllowed`: `hasAuthoritativeConnectivityManager = true` with `ap0` (`192.168.43.1`, `osSaysWifiOrEthernet = false`) → `assertTrue(...)`.
   - `testMobileWifiCheckIosCellularImsAndVpnExcluded`: `hasAuthoritativeConnectivityManager = false` with `pdp_ip0` (`10.40.1.2`), `ipsec0` (`10.50.0.8`), `epdg0` (`10.60.0.4`), `ppp0` (`10.70.0.2`), `utun2` (`10.8.0.2`), and `awdl0` (`192.168.5.1`) → `assertFalse(...)`, and `selectLanAddresses(...)` also returns `emptyList()`.
   - `testMobileWifiCheckIosWifiConnectedAndLinkLocalRejected`: `hasAuthoritativeConnectivityManager = false` with `en0` (`192.168.0.7`) → `assertTrue(...)`; with only link-local `en0` (`169.254.12.34`) → `assertFalse(...)`.
2. **`MultiplayerStringsTest.kt`:**
   - Add `"mp_no_wifi_title"`, `"mp_no_wifi_message"`, `"mp_no_wifi_ok"` to `expectedStringKeys`.

### 5.2 App MVI & Localization Unit Tests (`../composeApp/src/desktopTest`)
Create `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/MultiplayerWifiCheckTest.kt`.

**Test harness (synchronous — required):**
- Create the processor with `FunHouseIntentProcessor(loadInitialGames = false)` so `init` does not launch `getGamesList()`.
- **Do not** use `sendIntentCommand(...)` in tests: Circum launches it on `CoroutineScope(Dispatchers.Main)`, so the result is asynchronous. Instead call the public `processor.onIntentCommand(cmd, processor.peekStateStack())` directly, and read the result with `processor.peekStateStack()` (top of the Circum state stack). Actions go through `FunHouseIntentCommand.FunHouseActionClickedCommand(action)`.
- Seed a `Loaded` state first: `processor.onIntentCommand(FunHouseIntentCommand.GotoLoaded(GameList(gameFiles = emptyList(), games = emptyList()), false), null)`.
- `setState` → `emitState` still launches on `viewModelScope` (`Dispatchers.Main.immediate`). `desktopTest` inherits `kotlinx-coroutines-swing` from `desktopMain`, which provides `Dispatchers.Main`. If the tests fail with "Module with the Main dispatcher is missing" (for example on a headless machine), log a `BUG-xxx`, stop, and ask the owner before adding `kotlinx-coroutines-test` to `../gradle/libs.versions.toml` and `composeApp/build.gradle.kts` (both outside §3).
- Field initializers run `Settings.restore()` (reads `settingsSaved.json`) and `GengameKotlin()`. If construction fails in the test JVM, log it in §10 before changing anything.
- If the `BackClicked` guard is wrong, the processor calls `System.exit(0)` and Gradle reports the test JVM as crashed — treat that as a failure of the new code, not of the test.

**Test cases:**
1. `testWifiUnavailableActionFromHomeShowsDialogAndStaysOnHome` — seeded `Loaded(gameType = null)` → `MultiplayerWifiUnavailable` → top state is `Loaded` with `showNoWifiDialog == true`, `gameType == null`; `currentGameType == null`.
2. `testWifiUnavailableActionFromSkillCategoryPreservesSkillCategory` — `UpdateGameType(SKILL)` then `MultiplayerWifiUnavailable` → `showNoWifiDialog == true`, `currentGameType == GameType.SKILL`.
3. `testDismissNoWifiDialogClearsFlagAndPreservesCategory` — after test 2's steps, `DismissNoWifiDialog` → `showNoWifiDialog == false`, `currentGameType == GameType.SKILL`.
4. `testBackClickedWhileNoWifiDialogOpenDismissesDialogWithoutExiting` — dialog open → `BackClicked` → `showNoWifiDialog == false` (and the JVM is still alive).
5. `testUpdateGameTypeDoesNotPushState` (`D-7`) — record the top state, send `UpdateGameType(GameType.MULTIPLAYER)` and `UpdateGameType(GameType.ARCADE)`; assert `currentGameType` changes each time and `peekStateStack()` is still the same instance (no new state pushed).
6. `testDismissWithoutDialogIsNoOp` — `DismissNoWifiDialog` with `showNoWifiDialog == false` → top state is the same instance.
7. `testDesktopIsMultiplayerWifiAvailableAlwaysTrue` — `isMultiplayerWifiAvailable()` returns `true` on desktop.
8. `testNoWifiDialogStringsLocalizedInAllSixLanguagesWithNoRawPercent` (iterating `Locale.ENGLISH`, `Locale.GERMAN`, `Locale.forLanguageTag("es")`, `Locale.FRENCH`, `Locale.ITALIAN`, `Locale.forLanguageTag("pt")` inside `try-finally` restoring `Locale.getDefault()`, calling `org.jetbrains.compose.resources.getString(...)` inside `runBlocking`, asserting non-blank text and `assertFalse(text.contains("%"))`; follow the pattern in `DesktopUpdaterTest.kt`).

The UI-side decision (`MainLoadedState` calls `isWifiAvailable()` once) is covered by the pure `isMobileWifiInterfaceCandidate` tests (§5.1) and the manual checks in Phase 6.

---

## 6. Step-by-Step Execution Checklist

Work sequentially. After each step passes its verification, change `- [ ]` to `- [x]`, update **§9**, and log any issue encountered in **§10**.

### Phase 0 — Baseline Verification
- [x] **Step 0.1:** From `~/valdetaro/FunHouse`, run `git status --short`, `git rev-parse --short HEAD` (expect `4699129` or a later owner commit), and verify the file line counts in **§3**. If HEAD moved, run `git diff --stat 4699129 HEAD` and re-check every file in §3 that changed. Record any pre-existing uncommitted files so they are never reverted.

### Phase 1 — Mobile Wi-Fi Detection & Platform Actuals (`:feature:funhouse-engine-kotlin`)
- [x] **Step 1.1:** Update `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/LanAddresses.kt` with the expanded `excludedInterfacePrefixes` and `isMobileWifiInterfaceCandidate(...)` (**§4.1**).
- [x] **Step 1.2:** Declare `expect fun isMultiplayerWifiAvailable(): Boolean` in `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/util/ConcurrencyHelpers.kt` and implement all 4 `actual`s in `androidMain`, `iosMain`, `desktopMain`, and `wasmJsMain` (**§4.2**).
- [x] **Step 1.3:** Add the new mobile Wi-Fi candidate unit tests in `../feature/funhouse-engine-kotlin/src/commonTest/kotlin/com/funhouse/funhouse_engine/LanAddressSelectionTest.kt` (**§5.1**). Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest` (and revert `feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_*.sav.json` if modified by existing `FunHouseEngineTest`).

### Phase 2 — Localized Strings & String Validation Tests (`:shared:common` & `:feature:funhouse-engine-kotlin`)
- [x] **Step 2.1:** Add `mp_no_wifi_title`, `mp_no_wifi_message`, and `mp_no_wifi_ok` to all 6 `strings.xml` files (`values`, `values-de`, `values-es`, `values-fr`, `values-it`, `values-pt`) under `../shared/common/src/commonMain/composeResources` (**§4.3**).
- [x] **Step 2.2:** Add `"mp_no_wifi_title"`, `"mp_no_wifi_message"`, and `"mp_no_wifi_ok"` to `expectedStringKeys` in `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/MultiplayerStringsTest.kt` (**§5.1**).
- [x] **Step 2.3:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.MultiplayerStringsTest" --tests "com.funhouse.funhouse_engine.LanAddressSelectionTest"` and confirm 100% pass.

### Phase 3 — Dialog UI & MVI Integration (`:composeApp`)
- [x] **Step 3.1:** Create `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/NoWifiDialog.kt` with `NoWifiDialog` and `@PreviewLightDark` + landscape previews wrapped in `GcTheme {}` (**§4.4**).
- [x] **Step 3.2:** Update `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt` with `loadInitialGames` (with default, `R-9`), `Loaded.showNoWifiDialog`, `FunHouseAction.MultiplayerWifiUnavailable` and `FunHouseAction.DismissNoWifiDialog` handlers, and the `BackClicked` dialog dismissal guard. Leave `UpdateGameType` unchanged (**§4.5**, `D-7`).
- [x] **Step 3.3:** Update `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/MainLoadedState.kt`: single `isWifiAvailable()` check on a Multiplayer tap; when `false`, keep `choice`/`categoryClicked`, increment `scaffoldResetKey`, and send `FunHouseAction.MultiplayerWifiUnavailable`; wrap `GcAdaptiveScaffold` in `key(scaffoldResetKey)`; display `NoWifiDialog` when `state.showNoWifiDialog` is true (**§4.6**, `D-5`).

### Phase 4 — `:composeApp:desktopTest` Suite
- [x] **Step 4.1:** Create `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/MultiplayerWifiCheckTest.kt` using the synchronous harness and all 8 test cases in **§5.2**.
- [x] **Step 4.2:** Run `./gradlew :composeApp:desktopTest` and verify both `DesktopUpdaterTest` and `MultiplayerWifiCheckTest` pass completely. *(Note: `MultiplayerWifiCheckTest` passes 8/8 and 9/10 `DesktopUpdaterTest` methods pass; `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` fails due to pre-existing `BUG-006`.)*

### Phase 5 — Multiplatform Compilation & Hygiene Verification
- [x] **Step 5.1:** Compile all non-release targets across Android, Desktop, Web (`wasmJs`), and iOS (simulator + device), and assemble the Android debug APK (workspace rule 9: assemble all targets, but never plain `assemble`, which builds release variants; the iOS tasks are intentionally unprefixed so Gradle compiles all KMP modules including `:feature:funhouse-engine-kotlin`, `:shared:common`, and `:composeApp`):
  ```bash
  ./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs compileKotlinIosSimulatorArm64 compileKotlinIosArm64
  ```
  ```bash
  ./gradlew :composeApp:assembleDebug
  ```
- [x] **Step 5.2:** Run the full unit test suites:
  ```bash
  ./gradlew :composeApp:desktopTest :feature:funhouse-engine-kotlin:desktopTest
  ```
  Then check `git diff feature/shared/common/src/commonMain/composeResources/files/funhouse/` and run `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_*.sav.json` if `FunHouseEngineTest` dirtied the tracked save fixtures.
- [x] **Step 5.3:** Update `../.docs/HOW_IT_WORKS.md` in ASD-STE100 Simplified Technical English: §8 (Multiplayer) documents the mobile Wi-Fi check on the **Multip** menu button (Android/iOS only, single check in `MainLoadedState`, dialog state in `FunHouseState.Loaded`); §11 (Testing) adds `MultiplayerWifiCheckTest` to the `:composeApp:desktopTest` line. Then run `git status --short` to verify all changes are unstaged and only expected files are touched.

### Phase 6 — Manual Device/Emulator Smoke Checks & Owner Review
- [ ] **Step 6.1 (Android emulator/device smoke check, if connected/booted):** Install debug APK (`./gradlew :composeApp:installDebug`):
  0. Confirm the app starts and the home screen loads (verifies the Android `ViewModelProvider` no-arg constructor, `R-9`).
  1. Turn Wi-Fi **OFF** (keep Mobile Data ON or Airplane mode ON) → tap **Multip** → confirm `NoWifiDialog` appears, category does **not** switch to Multiplayer, **Multip** is not highlighted, and tapping **OK** returns cleanly to the current screen.
  2. Open **Skills**, scroll down, turn Wi-Fi **OFF**, tap **Multip** → dialog appears; after **OK** the Skills list is still shown. Note the accepted trade-off (§4.6 step 4): the scroll position resets and the Material selection pill is gone until the next tap.
  3. With the dialog open, press the system **Back** button → the dialog closes and the app does **not** exit.
  4. Turn Wi-Fi **ON** → tap **Multip** → confirm Multiplayer game list opens immediately.
- [ ] **Step 6.2 (iOS physical device — owner has an iPhone 16):** The iOS Simulator uses the host Mac's `en0`, so it always reports Wi-Fi and **cannot** test the no-Wi-Fi path. Connect the iPhone and run `./run-on-device.sh` (from `~/valdetaro/FunHouse`; optional UDID argument), then:
  1. Settings → Wi-Fi **OFF**, Cellular **ON** → tap **Multip** → `NoWifiDialog` appears and the category does not change; **OK** closes it.
  2. Wi-Fi **ON** (joined to a network) → tap **Multip** → Multiplayer game list opens.
  3. Optional: Personal Hotspot **ON** with Wi-Fi OFF → dialog appears (known limitation, §8 item 9).
  If no iPhone is connected, mark this step blocked in the Status header and hand it to the owner.
- [ ] **Step 6.3 (Handoff to Owner):** Update the **Status** header at line 3 and **§9**, leave all edits unstaged (`git status`), and report readiness for owner review (owner ticks `../.agents/TODO.txt` and commits when satisfied).

---

## 7. Quick Reference Verification Commands

Run all commands from `~/valdetaro/FunHouse`:

| Check | Command |
| :--- | :--- |
| Fast targeted tests | `./gradlew :composeApp:desktopTest :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.LanAddressSelectionTest" --tests "com.funhouse.funhouse_engine.MultiplayerStringsTest"` |
| All unit tests | `./gradlew :composeApp:desktopTest :feature:funhouse-engine-kotlin:desktopTest` |
| Compile Android + Desktop + Web | `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` |
| Compile iOS (Simulator + Device, all KMP modules) | `./gradlew compileKotlinIosSimulatorArm64 compileKotlinIosArm64` |
| Assemble Android debug APK | `./gradlew :composeApp:assembleDebug` |
| Run on attached iPhone | `./run-on-device.sh` |
| Revert engine test `.sav.json` side effects | `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_*.sav.json` |
| Inspect unstaged diff | `git status --short && git diff --stat` |

---

## 8. Risks & Edge Cases Accounted For

1. **Android Wi-Fi OFF + Mobile Data ON on non-Qualcomm chipsets (`BUG-001`):** Handled by making `ConnectivityManager` (`TRANSPORT_WIFI` / `TRANSPORT_ETHERNET`) authoritative on Android and restricting `NetworkInterface` fallback to explicit Wi-Fi/AP interface prefixes (`wlan*`, `wifi*`, `wl*`, `swlan*`, `ap*`).
2. **Android Wi-Fi Hotspot mode (`ap0` / `swlan0`):** Preserved — when one phone creates a local Wi-Fi hotspot for nearby friends to connect and play FunHouse together, `ap*`/`wlan*`/`swlan*` is up with a private IPv4 (`192.168.43.1`), so `isMobileWifiInterfaceCandidate` returns `true`.
3. **iOS Wi-Fi OFF + Cellular IMS/VoLTE `ipsec0` active (`BUG-002`):** Handled by excluding `ipsec*`, `ppp*`, `epdg*` in `LanAddresses.kt` and requiring BSD `en*` Wi-Fi/Ethernet interfaces on iOS.
4. **iOS Local Network permission prompt timing:** `getifaddrs` only inspects the device's own network interfaces and does **not** trigger Apple's `NSLocalNetworkUsageDescription` prompt; the prompt continues to prewarm only when entering `MultiplayerLobby` (`prewarmLocalNetworkPermission()`).
5. **Desktop & Web (`wasmJs`) unaffected:** `isMultiplayerWifiAvailable()` is hardcoded `true` on `desktopMain` and `wasmJsMain` per owner instruction.
6. **Android system Back button while dialog is open:** Guarded in both `AlertDialog(onDismissRequest = ...)` and `FunHouseIntentProcessor` (`BackClicked`) so `System.exit(0)` is never triggered by dismissing the dialog.
7. **Wi-Fi changes between checks (`BUG-004`):** Avoided by checking once, in `MainLoadedState.onCategoryChosen`; the processor only stores the result as `showNoWifiDialog`.
8. **Scaffold reset side effects (`BUG-003` trade-off):** `key(scaffoldResetKey)` resets the open category's scroll position and removes the Material selection pill until the next tap. Accepted by the owner in Rev 2; fixing it needs a `gepetto-utils` change.
9. **iOS Personal Hotspot (known limitation, not fixed):** When an iPhone shares its connection with Wi-Fi OFF, the other devices join through `bridge100`, which `excludedInterfacePrefixes` rejects (`"bridge"`). The dialog appears even though local play could work. This matches current behavior: `getLanIpv4Addresses()` already rejects `bridge100`, so hosting there fails today. Android hotspot (`ap*`/`swlan*`/`wlan*`) is supported (item 2).
10. **Android no-arg constructor (`R-9`):** Android creates `FunHouseIntentProcessor` by reflection; a constructor parameter without a default would crash the app at start on Android only. Step 6.1 item 0 checks this.

---

## 9. Change & Progress Log

| Date | Rev | Agent / Author | Summary of Changes |
| :--- | :---: | :--- | :--- |
| 2026-12-09 | 1 | Planning agent | Created initial living execution plan after auditing `FunHouse` at commit `2ddbdb7` (`2.1.69`, code `169`) and confirming mobile-only scope, `AlertDialog` UX, and `MULTIPLAYER_WIFI_CHECK_PLAN.md` path with the owner. Documented `BUG-001`, `BUG-002`, and `BUG-003` uncovered during audit. No application code modified yet. |
| 2026-12-09 | 2 | Review agent | Re-verified all §3 line counts at `52a99ab` (code unchanged since `2ddbdb7`). Fixed `.sav.json` path to `feature/shared/common/...` (`BUG-005`); corrected entry-point facts (3 Koin `single {}` + Android `ViewModelProvider` reflection) and added `R-9`; marked the `../.agents/TODO.txt` change as already done; unified the iOS helper name to `collectIosInterfaceCandidates()`. Redesigned to a single Wi-Fi check in `MainLoadedState` with new `FunHouseAction.MultiplayerWifiUnavailable`, removed `wifiAvailabilityChecker` from the processor, and kept `UpdateGameType` unchanged (`D-5`, `D-7`, `BUG-004`). Documented the `key(scaffoldResetKey)` trade-off and the iOS Personal Hotspot limitation (§8). Added the synchronous test harness (§5.2), `HOW_IT_WORKS.md` §11 update, `:composeApp:assembleDebug`, and a real iPhone checklist (Step 6.2). No application code modified. |
| 2026-12-09 | 3 | Review agent | Verified `4699129` (`HEAD`), all §3 line counts, `AndroidManifest.xml` permissions, `../composeApp/build.gradle.kts` dependencies, `PreviewLightDark` availability in `commonMain`, and `MainLoadedState`/`FunHouseIntentProcessor` wiring. Updated baseline commit reference to `4699129`, reordered `D-6` before `D-7` in §2.2, clarified unprefixed iOS Gradle tasks in Step 5.1 and §7, and made the `DesktopUpdaterTest.kt` `Locale` pattern explicit in §5.2 test 8. No application code modified. |
| 2026-12-09 | 4 | Execution agent | Executed Phases 0–5 (`Steps 0.1–5.3`). Implemented mobile Wi-Fi check (`LanAddresses.kt`, `ConcurrencyHelpers.kt` common + android/ios/desktop/wasmJs), 6-locale strings, `NoWifiDialog.kt`, `FunHouseIntentProcessor.kt` MVI state/actions, `MainLoadedState.kt` single-check + `key(scaffoldResetKey)`, `LanAddressSelectionTest.kt`, `MultiplayerStringsTest.kt`, `MultiplayerWifiCheckTest.kt`, and `../.docs/HOW_IT_WORKS.md`. Verified `LanAddressSelectionTest`, `MultiplayerStringsTest`, `MultiplayerWifiCheckTest`, full `:feature:funhouse-engine-kotlin:desktopTest`, all-target compilation (`Android`, `Desktop`, `WasmJs`, `iOS` simulator + device), `:composeApp:assembleDebug`, and `:composeApp:installDebug` + startup on `Pixel 6 - 17`. Reverted test-dirtied `funhouse_*.sav.json` fixtures. Logged pre-existing `BUG-006` (`DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema`). |

---

## 10. Bug & Issue Tracker

Log every bug, compile error, test failure, or platform quirk discovered during planning or execution here (even if fixed immediately).

| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit (Rev 1) | On Android with Wi-Fi OFF and Mobile Data ON, an OEM cellular interface not starting with `rmnet`/`ccmni`/`pdp` (e.g. `seth_lte0`, `qmi0`, `rev_rmnet0`) could pass `selectLanAddresses` and falsely report Wi-Fi as available. | `androidMain` `getLanIpv4Addresses()` ran `NetworkInterface.getNetworkInterfaces()` for all active interfaces unconditionally even after `ConnectivityManager` found zero `TRANSPORT_WIFI`/`TRANSPORT_ETHERNET` networks. | Add `seth_lte`, `qmi`, `rev_rmnet`, `epdg` to `excludedInterfacePrefixes` and add `isMobileWifiInterfaceCandidate(..., hasAuthoritativeConnectivityManager = cm != null)` restricting Android's non-`ConnectivityManager` fallback to explicit Wi-Fi/AP prefixes (`wlan*`, `wifi*`, `wl*`, `swlan*`, `ap*`). | `LanAddresses.kt`, `androidMain/.../ConcurrencyHelpers.kt` | Planned (Steps 1.1–1.2) |
| **BUG-002** | Plan Audit (Rev 1) | On iOS (iPhone/iPad) with Wi-Fi OFF and Cellular ON, `ipsec0`/`ipsec1` (carrier VoLTE/IMS tunnel or IKEv2 VPN) or `ppp0` can remain `IFF_UP` with a private `10.x.x.x` IPv4 address and falsely pass `selectLanAddresses`. | `"ipsec"`, `"ppp"`, and `"epdg"` were not in `excludedInterfacePrefixes` in `LanAddresses.kt`, and iOS did not require `en*` Wi-Fi/Ethernet prefix for mobile Wi-Fi checks. | Add `"ipsec"`, `"ppp"`, `"epdg"` to `excludedInterfacePrefixes` and require `preferredInterfacePrefixes` (`en*` on iOS) in `isMobileWifiInterfaceCandidate(..., hasAuthoritativeConnectivityManager = false)`. | `LanAddresses.kt`, `iosMain/.../ConcurrencyHelpers.kt` | Planned (Steps 1.1–1.2) |
| **BUG-003** | Plan Audit (Rev 1) | Tapping the outer Material3 navigation pill area of the **Multip** button when Wi-Fi is unavailable can leave **Multip** visually highlighted in the navigation bar/rail even when `MainLoadedState` refuses to switch `categoryClicked`. | `GcAdaptiveScaffold` (`gepetto-utils`) stores `val currentDestinationChoice = rememberSaveable { mutableStateOf(-1) }` internally and sets `currentDestinationChoice.value = index` inside `NavigationSuiteScaffold`'s `item(onClick = ...)` before calling `gcButton.onClick`. | Wrap `GcAdaptiveScaffold` in `key(scaffoldResetKey)` in `MainLoadedState.kt` and increment `scaffoldResetKey` whenever a `GameType.MULTIPLAYER` click is blocked by `!isWifiAvailable()`, resetting the internal state cleanly without editing `gepetto-utils`. Accepted side effects (Rev 2): the open category's scroll position resets and the Material selection pill is cleared until the next tap. | `MainLoadedState.kt` | Planned (Step 3.3) |
| **BUG-004** | Plan Review (Rev 2) | Rev 1 design: tapping **Multip** while Wi-Fi is changing could either do nothing visible (but set `currentGameType = MULTIPLAYER`) or open the Multiplayer list with the no-Wi-Fi dialog on top. | Rev 1 checked Wi-Fi twice — once in `MainLoadedState` (`isWifiAvailable()`) and once in `FunHouseIntentProcessor` (`wifiAvailabilityChecker()`) — and the two results could differ. Rev 1 also added a `setState` to every `UpdateGameType`. | Check once in `MainLoadedState`; send `FunHouseAction.MultiplayerWifiUnavailable` when blocked; leave `UpdateGameType` unchanged; remove `wifiAvailabilityChecker` (`D-5`, `D-7`). | `MainLoadedState.kt`, `FunHouseIntentProcessor.kt` | Planned (Steps 3.2–3.3) |
| **BUG-005** | Plan Review (Rev 2) | Rev 1 revert command `git checkout -- shared/common/.../funhouse_*.sav.json` fails with "pathspec did not match". | The tracked save fixtures are under `../feature/shared/common/src/commonMain/composeResources/files/funhouse`, not `shared/common/...`. | Corrected the path in `R-6`, Step 1.3, Step 5.2, and §7. | `MULTIPLAYER_WIFI_CHECK_PLAN.md` | Fixed (Rev 2) |
| **BUG-006** | Phase 4 (Step 4.2) | `:composeApp:desktopTest` reports `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` FAILED (`AssertionError` at `DesktopUpdaterTest.kt:255`: `Expected website/version.json to exist`). | Pre-existing repo state: `~/valdetaro/FunHouse/website/` contains `versions.json` (plural), not `version.json`. Unrelated to the Wi-Fi check changes (`R-1` strict scope). | Logged for owner awareness; did not touch `DesktopUpdaterTest.kt` or `../website/versions.json` per `R-1`. `MultiplayerWifiCheckTest` (8/8) and all other `DesktopUpdaterTest` cases pass. | `composeApp/src/desktopTest/.../DesktopUpdaterTest.kt`, `../website/versions.json` | Open (Pre-existing, out of scope) |
