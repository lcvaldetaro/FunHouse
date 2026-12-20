# Plan: FunHouse Web URL Connection Parameters & Auto-Join

> **Living Document:** Any agent executing or revising this plan **MUST** update the **Status**, **Execution Checklist**, **Change Log**, and **Bug & Issue Log** sections below as work progresses, so another agent can pick up and continue at any point.

| Field | Value |
|---|---|
| **Status** | Executed (Pending Manual Web Check & Apple Silicon iOS Compile) |
| **Revision** | Rev 3 |
| **Created** | 2026-12-20 |
| **Last Updated** | 2026-12-20 |
| **Current Phase** | Phase 4 — Automated Build, Tests & Docs Complete (4.3 iOS skipped on Intel Mac; 4.4 manual check pending) |
| **Target Repo** | `~/valdetaro/FunHouse` |
| **Git Rule** | **NEVER** run `git add`, `git commit`, or `git push` unless explicitly ordered by the code owner. Leave all changes unstaged. |

---

## 1. Goal & User Requirements

Enable the **FunHouse Web (`wasmJs`)** app (`http://gepetto.club/games/funhouse.html`) to accept a host IP address (or local hostname) and optional port number via URL parameters, matching the URL-parsing conventions used by Lap Counter's `WebConnectionParser`:

1. **URL Parameter Parsing (Web):**
   - Support IP/host and port passed via query string (`window.location.search`) or hash fragment (`window.location.hash`), e.g.:
     - `http://gepetto.club/games/funhouse.html?ip=192.168.1.50&port=8082`
     - `http://gepetto.club/games/funhouse.html?ip=192.168.1.50` (port defaults to `DEFAULT_GAME_PORT = 8082`)
     - `http://gepetto.club/games/funhouse.html?host=192.168.1.50&port=8082`
     - `http://gepetto.club/games/funhouse.html?server=192.168.1.50:8082`
     - `http://gepetto.club/games/funhouse.html?192.168.1.50:8082`
     - `http://gepetto.club/games/funhouse.html#ip=192.168.1.50&port=8082`
     - `http://gepetto.club/games/funhouse.html?port=9000` (port only — pre-fills port without auto-joining)
2. **Auto-Join Multiplayer Games on Web:**
   - When the user selects a multiplayer game on the Web version and a valid IP/host was supplied in the launch URL, **skip manual IP/port entry (and the Host/Join choice card, where Host is disabled on web)** and **go straight to joining the game** using the URL's IP address and port (defaulting to `DEFAULT_GAME_PORT = 8082` if port was omitted).
3. **Graceful Failure & Manual Override:**
   - If the auto-join connection fails (e.g., host offline, wrong game, refused), fall back cleanly to `MultiplayerLobby(step = LobbyStep.JOIN, manualEntryOpen = true)` with the error banner, **Retry** button, and pre-filled editable IP/Port fields.
   - If the URL had an IP and the user then enters a different IP/port manually in `MpManualConnect`, remember that override for the session so subsequent joins use the corrected address rather than repeatedly failing on the original URL address.
4. **No Impact on Native Targets or on Plain Web Launches:**
   - Android, Desktop (macOS/Windows), and iOS behavior must remain 100% unchanged.
   - A web launch **without** an IP in the URL must behave exactly as today: every multiplayer game start shows the lobby, even after the user has connected manually once.

### Non-Goals (Out of Scope)
- Do **not** auto-launch a specific game on page load (no `?game=...` auto-start unless requested later).
- Do **not** fall back to `window.location.hostname` as a game server IP. Unlike Lap Counter (which can be served from the camera device itself), FunHouse Web is hosted on `gepetto.club/games/funhouse.html`, so `window.location.hostname` is `gepetto.club`, not a local game host.
- Do **not** modify `gepetto.club/games/funhouse.html` or redeploy the web bundle unless explicitly asked; all parsing happens in Kotlin (`wasmJsMain`) via `kotlinx.browser.window.location`.
- Do **not** update the per-game help files (`island.md`, `funhouse.md`, etc.). See Decision D3.

### Environment facts (verified 2026-12-20)
- `http://gepetto.club/games/funhouse.html` is served over **plain HTTP** (HTTPS does not answer). A plain-HTTP page may open `ws://<LAN IP>:8082/game`, so there is no mixed-content block. Some browsers may ask the user to allow local network access the first time.
- On the live `http://gepetto.club` host (`Tiny Web Server 604`), URLs containing `?` query strings return HTTP 404 (same server constraint documented in Lap Counter / Race Director Bug `B-1`), whereas `#` hash fragments (`http://gepetto.club/games/funhouse.html#ip=192.168.1.50&port=8082`) are not sent to the HTTP server and load cleanly. Standard web servers and `./devserver` accept both `?` and `#`, and `WebConnectionParser` supports both.
- The web Multiplayer category is shown only when `isLocalWebSocketSupported` is true (`composeApp/.../ui/common/NavigationButtons.kt:53`). On plain HTTP it is always true.
- No FunHouse or `gepetto-utils` code rewrites `window.location` / `history` after startup, so the URL read at processor construction is the launch URL.

---

## 2. Decisions (accepted by code owner with Rev 2)

| ID | Decision |
|---|---|
| D1 | **Host validation stays aligned with Lap Counter:** URL values accept only IPv4, `localhost`, and `*.local` names. Plain host names such as `mypc` or `mypc.lan` are rejected in the URL, even though the manual entry field (`isValidJoinAddress`) accepts them. This difference is intentional. |
| D2 | **Analytics seam:** `FunHouseIntentProcessor` gets a `screenViewLogger` constructor parameter (default calls `AnalyticsTracker.logScreenView`). Tests pass `{}` so they do not send real GA4 events (the desktop `AnalyticsTracker` POSTs to Google Analytics on a daemon thread and has no off switch). |
| D3 | **Help files unchanged:** the English-only multiplayer help sections (`island.md` etc.) are not updated in this plan. Only developer docs (`../.docs/HOW_IT_WORKS.md`) are updated. |
| D4 | **No production test hook for starting games:** tests intercept `startTextGame` with a fake `GameInterface` passed through `Game.gameClass` (see 4.4). The Rev 1 `startGameHandler` parameter is dropped. |

---

## 3. Reference Architecture & Existing Code Map

Before making edits, verify these files (line numbers verified 2026-12-20 against commit `cd7eed6`):

| File | Current Role |
|---|---|
| `~/valdetaro/LapCounter/LapCounter/common/src/commonMain/kotlin/com/valdetaro/common/network/WebConnectionParser.kt` | Reference URL parser (`parseLinkParameters`, `parseCandidateHostAndPort`, `validateAndNormalizeHost`, `normalizeIpv4`, `validatePort`, `percentDecode`). Also see `~/valdetaro/LapCounter/RaceDirector/common/src/commonMain/kotlin/com/gepettoracedirector/client/network/WebConnectionParser.kt` (lines 308–344) for the stricter `percentDecode`. Copy the logic; do **not** copy `WebLocationSources`, `PrefillSource`, `WebConnectionDefaults`, `parseHostAndPort`, `sources`, or `resolveInitialValues` (they serve the URL-hostname fallback, which is a non-goal). |
| `../shared/common/src/commonMain/kotlin/models/Multiplayer.kt` | Package `com.funhouse.shared.common.models`. Defines `DEFAULT_GAME_PORT = 8082`, `MultiplayerRole`, `NetworkFailure`, `NetworkStatus`, `isValidJoinAddress`, `isValidJoinPort`. |
| `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/utils/PlatformHelpers.kt` | `expect` declarations (`isWebTarget`, `isLocalWebSocketSupported`, etc.). |
| `../shared/common/src/wasmJsMain/kotlin/com/funhouse/shared/common/utils/PlatformHelpersWasm.kt` | `wasmJs` `actual` implementations. Already has `import kotlinx.browser.window`. |
| `../shared/common/src/androidMain/kotlin/com/funhouse/shared/common/utils/PlatformHelpersAndroid.kt` | `android` `actual` implementations. |
| `../shared/common/src/desktopMain/kotlin/com/funhouse/shared/common/utils/PlatformHelpersDesktop.kt` | `desktop` `actual` implementations. |
| `../shared/common/src/iosMain/kotlin/com/funhouse/shared/common/utils/PlatformHelpersIos.kt` | `ios` `actual` implementations (shared by `iosArm64` and `iosSimulatorArm64`). |
| `../shared/common/src/commonMain/kotlin/jni/GameInterface.kt` | Package `com.funhouse.shared.common.jni` (note directory is `kotlin/jni/`, without the `com/funhouse/shared/common/` prefix). Engine interface: `start(gameNickName, role: MultiplayerRole)`, `registerNetworkStatusCallback`, `stop()` have default bodies, so a fake only needs `sendCommand`, `start()`, `start(gameNickName)`, `registerTerminalCallback`. |
| `../shared/common/src/commonMain/kotlin/models/Game.kt` | `Game` data class: `multiPlayer`, `composableTextGame`, `@Transient gameClass: GameInterface?`. |
| `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt` | MVI processor. Constructor (line 40–42), `gameSessionId` (59), `lastJoinRole` / `lastJoinWasManual` (62–63), `NetworkStatusChanged` (139–184), `BackClicked` (275–318), `GameStartClicked` (350–410, analytics call at 356, multiplayer branch 368–381), `MpHostChosen` (412–428), `MpJoinChosen` (430–459), `MpSearchAgain` (483–495), `MpManualConnect` (497–522), `MpRetry` (524–529), `startTextGame` (583–618), `saveLastJoinAddress` (654–658). |
| `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/game/MultiplayerLobbyContent.kt` | UI for `LobbyStep.CHOOSE` (`LobbyChooseCard`, Host button disabled when `canHost = false`) and `LobbyStep.JOIN` (`ManualAddressSection`). No UI change is needed. |
| `../composeApp/src/wasmJsMain/kotlin/main.kt`, `composeApp/src/desktopMain/kotlin/Main.kt`, `composeApp/src/iosMain/kotlin/Main.kt`, `composeApp/src/androidMain/kotlin/com/gepetto/funhouse/App.kt` | Desktop, Web, and iOS start Koin with `single { FunHouseIntentProcessor() }`. Android does **not** start Koin; `circumIntentProcessor` resolves `FunHouseIntentProcessor` via `ViewModelProvider(activity).get(CIP::class.java)` reflection (`CircumIntentProcessorFunctions.android.kt:116`), which requires Kotlin's synthetic JVM zero-arg constructor. **Every** primary constructor parameter must have a default value so all 4 platforms and existing tests stay unchanged. |
| `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/MultiplayerWifiCheckTest.kt` | Pattern for driving `FunHouseIntentProcessor` synchronously with `onIntentCommand(..., peekStateStack())`. |
| `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/PlayerNameSettingsSyncTest.kt` | `withIsolatedSettingsDir { }` pattern: saves `AppData.packageFolder` and `currentSettings`, sets `currentSettings = Settings()`, restores both in `finally`. Use the same pattern. |
| `../.docs/HOW_IT_WORKS.md` | Section 8 (Multiplayer) platform table (Web row) and the `isLocalWebSocketSupported` paragraph; section 11 (Testing) `:composeApp:desktopTest` line. Update in Phase 4. |

**Circum note:** `CircumIntentProcessor.sendIntentCommand()` runs `onIntentCommand` later on `Dispatchers.Main` (the Swing thread in `desktopTest`). Engine callbacks (`registerNetworkStatusCallback`) use it, so tests must **not** rely on engine callbacks to deliver `NetworkStatusChanged`. Tests call `onIntentCommand(...)` directly instead (see 4.4).

---

## 4. Detailed Technical Design

### 4.1 Pure-KMP URL Parser (`../shared/common`)

Create: `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/network/WebConnectionParser.kt`

```kotlin
package com.funhouse.shared.common.network

import com.funhouse.shared.common.models.DEFAULT_GAME_PORT

data class WebConnectionParams(
    val ip: String? = null,
    val port: Int? = null
) {
    val hasAddress: Boolean get() = !ip.isNullOrBlank()
    fun effectivePort(fallback: Int = DEFAULT_GAME_PORT): Int = port ?: fallback
}
```

`object WebConnectionParser` methods (pure KMP, zero JVM/Android/JS dependencies):
- `fun parseQueryString(search: String?): WebConnectionParams` → delegates to `parseLinkParameters(search, null)`.
- `fun parseLinkParameters(search: String?, hash: String?): WebConnectionParams`:
  - Strips leading `?` / `#` in sequence (`search?.trim()?.removePrefix("?")?.removePrefix("#")` and `hash?.trim()?.removePrefix("#")?.removePrefix("?")`, so `#?ip=...` also works), splits non-empty segments on `&` (`search` segments processed before `hash` segments).
  - Recognizes keys (case-insensitive): `ip`, `host`, `server`, `port`, plus shorthand segments without `=` (e.g. `?192.168.1.50:8082` or `#192.168.1.50`). Unknown keys are ignored.
  - **Key priority:** `ip` > `host` > `server` > shorthand. First valid occurrence per key wins.
  - **Port priority:** explicit `port=` overrides `:port` attached to the chosen host candidate. If neither is present, `port` is `null` (caller uses `effectivePort()` → `DEFAULT_GAME_PORT = 8082`). If no host candidate is valid, return `WebConnectionParams(ip = null, port = explicitPort)`.
  - **Validation rules (aligned with Lap Counter's `WebConnectionParser`, Decision D1):**
    - Reject values > 255 chars or empty after percent-decoding and trimming.
    - Reject `http://` or `https://` prefixes (case-insensitive).
    - Reject values with > 1 colon (no IPv6).
    - If `host:port` has 1 colon, an invalid port drops the whole candidate.
    - Reject hosts containing whitespace.
    - Valid hosts:
      1. IPv4 (4 parts, each 1–3 ASCII digits, `0..255`; reject `0.0.0.0`; normalize leading zeros, e.g. `192.168.001.005` → `192.168.1.5`).
      2. `localhost` (case-insensitive, normalized to `"localhost"`).
      3. `*.local` mDNS hostnames (non-empty prefix; each label 1–63 chars of `[a-zA-Z0-9-]`, no leading/trailing `-`; normalized to lowercase).
    - Valid ports: 1–5 ASCII digits only (the raw `port=` value must not contain `+` or `-`), integer in `1..65535`.
  - `fun percentDecode(input: String): String?`: pure-KMP UTF-8 percent decoder (`+` → space, `%XX` → byte; returns `null` on truncated sequences). **Stricter than Lap Counter (matching Race Director `WebConnectionParser.kt:308–344`):** both characters after `%` must be hex digits (`0-9`, `a-f`, `A-F`); do not rely on `toIntOrNull(16)` alone, because `"-1".toIntOrNull(16)` and `"+1".toIntOrNull(16)` succeed. Wrap `bytes.toByteArray().decodeToString()` in `try / catch (_: Throwable)` returning `null`. Never throws.

### 4.2 Platform Hook (`expect` / `actual`)

1. **`../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/utils/PlatformHelpers.kt`** — add:
   ```kotlin
   expect fun getWebLaunchConnectionParams(): com.funhouse.shared.common.network.WebConnectionParams?
   ```
2. **`../shared/common/src/wasmJsMain/kotlin/com/funhouse/shared/common/utils/PlatformHelpersWasm.kt`** — `kotlinx.browser.window` is already imported there:
   ```kotlin
   actual fun getWebLaunchConnectionParams(): WebConnectionParams? = try {
       val parsed = WebConnectionParser.parseLinkParameters(
           search = window.location.search,
           hash = window.location.hash
       )
       if (parsed.ip != null || parsed.port != null) parsed else null
   } catch (e: Throwable) {
       club.gepetto.GcLog.e(e, "Failed to parse web launch connection params")
       null
   }
   ```
   (Add imports for `com.funhouse.shared.common.network.WebConnectionParams` and `WebConnectionParser`.)
3. **`PlatformHelpersAndroid.kt`, `PlatformHelpersDesktop.kt`, `PlatformHelpersIos.kt`** — add:
   ```kotlin
   actual fun getWebLaunchConnectionParams(): com.funhouse.shared.common.network.WebConnectionParams? = null
   ```

### 4.3 `FunHouseIntentProcessor` Auto-Join & Prefill Flow

In `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`:

1. **Constructor parameters (all defaulted, so the 3 Koin call sites, Android's `ViewModelProvider` zero-arg reflection constructor, and existing tests stay unchanged):**
   ```kotlin
   class FunHouseIntentProcessor(
       loadInitialGames: Boolean = true,
       private val isWeb: Boolean = isWebTarget,
       webLaunchParamsProvider: () -> WebConnectionParams? = { getWebLaunchConnectionParams() },
       private val screenViewLogger: (String) -> Unit = { AnalyticsTracker.logScreenView(it) }
   ) : CircumIntentProcessor<FunHouseState, FunHouseIntentCommand, CircumEffect>()
   ```
   - Add imports for `com.funhouse.shared.common.network.WebConnectionParams` and `com.funhouse.shared.common.utils.getWebLaunchConnectionParams`.
   - Replace `AnalyticsTracker.logScreenView(currentGame.nickName)` (line 356) with `screenViewLogger(currentGame.nickName)`.
   - Replace `isWebTarget` with `isWeb` at exactly these lines: **163, 172** (`NetworkStatusChanged`), **377** (`GameStartClicked` lobby), **422** (`MpHostChosen`), **432** (`MpJoinChosen`), **484** (`MpSearchAgain`). Leave **383** (`isThreadBasedGame` web block) on `isWebTarget`. After the change, the `isWebTarget` import is still used (line 383) — keep it.

2. **Session state (declare next to `lastJoinRole`, read once at construction):**
   ```kotlin
   private val webLaunchParams: WebConnectionParams? =
       if (isWeb) {
           webLaunchParamsProvider()
               ?.takeIf { it.ip != null || it.port != null }
               ?.also { params ->
                   GcLog.d("Web launch connection params: ip=${params.ip}, port=${params.port}")
               }
       } else {
           null
       }
   private val hasUrlAddress: Boolean get() = webLaunchParams?.hasAddress == true
   private var sessionManualJoinOverride: Pair<String, Int>? = null

   /** Test-only view of the current game session id (desktopTest is in the same module). */
   internal val activeGameSessionId: Long get() = gameSessionId
   ```

3. **Helper methods:**
   ```kotlin
   private fun resolveAutoJoinTarget(): Pair<String, Int>? {
       if (!isWeb || !hasUrlAddress) return null          // never auto-join without a URL IP
       sessionManualJoinOverride?.let { return it }
       val params = webLaunchParams ?: return null
       val ip = params.ip ?: return null
       return ip to params.effectivePort()
   }

   private fun resolveInitialManualAddress(): String =
       sessionManualJoinOverride?.first ?: webLaunchParams?.ip ?: currentSettings.lastJoinAddress

   private fun resolveInitialManualPort(): String =
       (sessionManualJoinOverride?.second
           ?: webLaunchParams?.port
           ?: if (hasUrlAddress) DEFAULT_GAME_PORT else currentSettings.lastJoinPort).toString()

   private fun joinMultiplayerDirectly(game: Game, address: String, port: Int) {
       stopHostBrowser()
       saveLastJoinAddress(address, port)
       val role = MultiplayerRole.Join(address, port)
       lastJoinRole = role
       lastJoinWasManual = true
       GcLog.d("Auto-joining ${game.nickName} at $address:$port from web URL params")
       startTextGame(game, role)
   }
   ```
   On native targets `webLaunchParams` and `sessionManualJoinOverride` are always `null`, so the resolve helpers return the same values as today; still, only call them in `isWeb` branches.

4. **State transitions:**
   - **`FunHouseAction.GameStartClicked` (multiplayer branch, lines 368–381):**
     ```kotlin
     if (currentGame.multiPlayer) {
         stopHostBrowser()
         prewarmLocalNetworkPermission()
         if (isWeb) {
             resolveAutoJoinTarget()?.let { (address, port) ->
                 joinMultiplayerDirectly(currentGame, address, port)
                 return
             }
         }
         setState(
             FunHouseState.MultiplayerLobby(
                 game = currentGame,
                 step = LobbyStep.CHOOSE,
                 manualAddress = if (isWeb) resolveInitialManualAddress() else currentSettings.lastJoinAddress,
                 manualPort = if (isWeb) resolveInitialManualPort() else currentSettings.lastJoinPort.toString(),
                 canHost = !isWeb
             )
         )
         return
     }
     ```
     - URL IP present → joins directly (skips `CHOOSE` and `JOIN`).
     - No URL IP (plain launch, or `?port=9000` only) → lobby `CHOOSE` as today, with the URL port pre-filled if given.
   - **`FunHouseAction.MpJoinChosen` (web branch):** same state as today, but `manualAddress = resolveInitialManualAddress()`, `manualPort = resolveInitialManualPort()`. It does **not** auto-join: with a URL IP, the user only reaches `CHOOSE` → Join after a failed auto-join and **Back**, so showing the editable fields avoids a failing auto-join loop. Native branch unchanged.
   - **`FunHouseAction.MpManualConnect`:** after `cleanAddr` / `cleanPort` are computed, add:
     ```kotlin
     if (isWeb && webLaunchParams != null) {
         sessionManualJoinOverride = cleanAddr to cleanPort
     }
     ```
     `resolveAutoJoinTarget()` already guards auto-join with `if (!isWeb || !hasUrlAddress) return null`, so neither plain web launches (`webLaunchParams == null`) nor port-only launches (`?port=9000`, `hasUrlAddress == false`) ever auto-join after a manual connect (Requirement 4). Using `webLaunchParams != null` here ensures a port-only launch (`?port=9000`) also remembers a user's manually changed port for subsequent lobby opens instead of pairing the newly saved address with the stale URL port `"9000"`.
   - **`FunHouseIntentCommand.NetworkStatusChanged`:** no logic change, only `isWebTarget` → `isWeb`. A failed auto-join lands on `LobbyStep.JOIN`, `manualEntryOpen = true`, fields pre-filled from `lastJoinRole`, error banner and **Retry** (`MpRetry` re-uses `lastJoinRole`).
   - **`MpHostChosen`, `MpSearchAgain`:** only `isWebTarget` → `isWeb`.

### 4.4 Test Approach (no production hooks beyond D2 and `activeGameSessionId`)

- **Fake engine through `Game.gameClass`:** `startTextGame` uses `game.gameClass ?: gameLibrary` when `composableTextGame = true`, so:
  ```kotlin
  private class FakeEngine : GameInterface {
      val startedRoles = mutableListOf<MultiplayerRole>()
      var stopCount = 0
      override fun sendCommand(command: String): Int = 0
      override fun start() {}
      override fun start(gameNickName: String) {}
      override fun start(gameNickName: String, role: MultiplayerRole) { startedRoles += role }
      override fun registerTerminalCallback(callback: TerminalDataCallback) {}
      override fun stop() { stopCount++ }
  }

  val engine = FakeEngine()
  val mpGame = Game(nickName = "mptest", title = "MP Test", multiPlayer = true, composableTextGame = true, gameClass = engine)
  ```
- **Processor under test:**
  ```kotlin
  FunHouseIntentProcessor(
      loadInitialGames = false,
      isWeb = true,
      webLaunchParamsProvider = { WebConnectionParser.parseLinkParameters("?ip=192.168.1.50&port=8082", null) },
      screenViewLogger = {}
  )
  ```
- **Drive synchronously:** `processor.onIntentCommand(FunHouseIntentCommand.FunHouseActionClickedCommand(action), processor.peekStateStack())`, then read `processor.peekStateStack()`.
- **Failure:** `processor.onIntentCommand(FunHouseIntentCommand.NetworkStatusChanged(processor.activeGameSessionId, NetworkStatus.Failed(NetworkFailure.CONNECT_FAILED, "192.168.1.50", 8082)), processor.peekStateStack())`.
- **Settings isolation:** wrap every test in the `withIsolatedSettingsDir { }` pattern from `PlayerNameSettingsSyncTest.kt` (own folder, e.g. `build/testfiles/web_url_autojoin`), because `GameStartClicked` sets `currentSettings.currentGame` and joins call `saveLastJoinAddress`.
- **`Settings.restore()` in `init`:** `FunHouseIntentProcessor` calls `Settings.restore()` in its `init` block (line 49), which overwrites unsaved in-memory `currentSettings` with whatever is on disk (defaults `""` / `8082` in a fresh test folder). Any test checking fallback to `currentSettings.lastJoinAddress` / `lastJoinPort` **must** seed non-default values (e.g. `"10.0.0.77"` / `8099`) and call `currentSettings.save()` **before** constructing `FunHouseIntentProcessor`.
- **`lateinit var currentGame` & native `HostBrowser`:** `MpManualConnect` reads `currentGame`, which is initialized by `GameStartClicked`; always dispatch `GameStartClicked(mpGame)` before `MpManualConnect` in tests. When testing `isWeb = false`, do **not** dispatch `MpJoinChosen` (it starts `HostBrowser` LAN/mDNS scanning).

---

## 5. Execution Checklist

Mark each item `[x]` as you complete it, and log changes in Section 6.

### Phase 1 — URL Parser (`../shared/common`)
- [x] **1.1** Create `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/network/WebConnectionParser.kt` with `WebConnectionParams` and `WebConnectionParser` (4.1), including the stricter `percentDecode`.
- [x] **1.2** Add `expect fun getWebLaunchConnectionParams(): WebConnectionParams?` to `PlatformHelpers.kt`.
- [x] **1.3** Implement `actual fun getWebLaunchConnectionParams()` in:
  - [x] `PlatformHelpersWasm.kt` (parses `window.location.search` + `window.location.hash`)
  - [x] `PlatformHelpersAndroid.kt` (`null`)
  - [x] `PlatformHelpersDesktop.kt` (`null`)
  - [x] `PlatformHelpersIos.kt` (`null`)

### Phase 2 — Auto-Join & Prefill (`composeApp`)
- [x] **2.1** Add constructor parameters `isWeb`, `webLaunchParamsProvider`, `screenViewLogger` (4.3.1); replace the analytics call at line 356.
- [x] **2.2** Replace `isWebTarget` → `isWeb` at lines 163, 172, 377, 422, 432, 484 (not 383).
- [x] **2.3** Add `webLaunchParams`, `hasUrlAddress`, `sessionManualJoinOverride`, `activeGameSessionId`, and the 4 helper methods (4.3.2–4.3.3).
- [x] **2.4** Wire `GameStartClicked`, `MpJoinChosen`, `MpManualConnect` as in 4.3.4.

### Phase 3 — Automated Unit Tests (`../composeApp/src/desktopTest`)
`../shared/common` has no test source set; do not add one. Put all tests in `composeApp/src/desktopTest`.

- [x] **3.1** Create `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/network/WebConnectionParserTest.kt` (class `WebConnectionParserTest`, methods prefixed `test`) covering:
  - `?ip=192.168.1.50&port=8082` → `ip="192.168.1.50", port=8082`
  - `?ip=192.168.1.50` → `ip="192.168.1.50", port=null`, `effectivePort() == 8082`
  - `?host=192.168.1.50:9000` → `ip="192.168.1.50", port=9000`
  - `?server=myhost.local&port=8085` → `ip="myhost.local", port=8085`; `?server=MyHost.LOCAL` → `"myhost.local"`
  - `?localhost:8082` (shorthand) → `ip="localhost", port=8082`
  - `#ip=192.168.1.50&port=8082` and `#?ip=192.168.1.50&port=8082` (hash fragments, via `parseLinkParameters(null, "#...")`) → `ip="192.168.1.50", port=8082`
  - Search + hash combined: search value wins over hash value for the same key
  - Key priority: `?server=10.0.0.1&host=10.0.0.2&ip=10.0.0.3` → `10.0.0.3`; discarded candidate's `:port` does not leak (`?server=10.0.0.3:9000&host=10.0.0.2` → `ip="10.0.0.2", port=null`)
  - Explicit `port=` overrides `:port` on host (`?ip=10.0.0.1:9000&port=8085` → `8085`)
  - `?port=9000` (port only) → `ip=null, port=9000, hasAddress=false`
  - Percent-encoded value: `?ip=192.168.1.50%3A9000` → `ip="192.168.1.50", port=9000`
  - IPv4 leading-zero normalization (`192.168.001.005` → `192.168.1.5`)
  - Plain host names rejected (Decision D1): `?ip=mypc`, `?ip=mypc.lan` → `ip=null`
  - Rejection of invalid inputs: `0.0.0.0`, `999.1.1.1`, `http://192.168.1.50`, `[::1]`, `?ip=10.0.0.1:0`, port `0`, port `70000`, port `+8082`, port `-1`, `%ZZ`, `%-1`, truncated `%4`, empty string, `null` → no `ip` (and no `port` where the port is the bad part)
- [x] **3.2** Create `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/WebUrlAutoJoinTest.kt` using the approach in 4.4, covering:
  - Web + `?ip=192.168.1.50&port=8082` + `GameStartClicked(mpGame)` → `engine.startedRoles == [MultiplayerRole.Join("192.168.1.50", 8082)]`, top state is `TextGamePlay` (no lobby), `currentSettings.lastJoinAddress == "192.168.1.50"`.
  - Web + `?ip=192.168.1.50` (no port) → joins with `MultiplayerRole.Join("192.168.1.50", DEFAULT_GAME_PORT)`.
  - Web + `?port=9000` (no IP) → no join; `MultiplayerLobby(step = CHOOSE, manualPort = "9000", canHost = false)`; then `MpJoinChosen` → `MultiplayerLobby(step = JOIN, manualEntryOpen = true, manualPort = "9000")`; then `MpManualConnect("192.168.1.20", "8085")` → next `GameStartClicked(mpGame)` still shows `MultiplayerLobby(step = CHOOSE, manualAddress = "192.168.1.20", manualPort = "8085")` (no auto-join, and port override beats URL port).
  - Web + no URL params (provider returns `null`, or `WebConnectionParams()`) with pre-saved `lastJoinAddress = "10.0.0.77"`, `lastJoinPort = 8099` (`currentSettings.save()` before processor construction) → `MultiplayerLobby(CHOOSE, manualAddress = "10.0.0.77", manualPort = "8099")`.
  - **Web + no URL params + `GameStartClicked(mpGame)` → `MpJoinChosen` → `MpManualConnect("192.168.1.99", "8085")` → next `GameStartClicked(mpGame)` still shows `MultiplayerLobby(CHOOSE)`** (no auto-join; guards Requirement 4).
  - Web + auto-join fails (`NetworkStatusChanged(activeGameSessionId, Failed(CONNECT_FAILED, "192.168.1.50", 8082))`) → `MultiplayerLobby(step = JOIN, manualEntryOpen = true, manualAddress = "192.168.1.50", manualPort = "8082", error != null, canHost = false)` and `engine.stopCount == 1`.
  - After that failure, `MpRetry` → second `Join("192.168.1.50", 8082)` in `engine.startedRoles`.
  - After that failure, `BackClicked` (JOIN → CHOOSE) then `MpJoinChosen` → `LobbyStep.JOIN` with the URL address pre-filled, and **no** new entry in `engine.startedRoles`.
  - Web + URL IP + `GameStartClicked(mpGame)` → `NetworkStatusChanged(activeGameSessionId, Failed(...))` → `MpManualConnect("192.168.1.99", "8085")` → next `GameStartClicked(mpGame)` joins `Join("192.168.1.99", 8085)`; and after `NetworkStatusChanged(activeGameSessionId, Failed(...))` → `BackClicked` → `MpJoinChosen`, pre-fills `"192.168.1.99"` / `"8085"` (override beats URL).
  - Native (`isWeb = false`) + provider returning a URL IP, with pre-saved `lastJoinAddress = "10.0.0.77"`, `lastJoinPort = 8099` (`currentSettings.save()` before processor construction) → no join; `MultiplayerLobby(CHOOSE, canHost = true, manualAddress = "10.0.0.77", manualPort = "8099")` (do not dispatch `MpJoinChosen`).

### Phase 4 — Build, Verification & Docs
- [x] **4.1** Run unit tests (all existing `desktopTest` tests must stay green — see `ISSUE-002` for pre-existing `DesktopUpdaterTest` failure; all new + multiplayer tests pass):
  ```bash
  ./gradlew :composeApp:desktopTest
  ```
- [x] **4.2** Compile Android, desktop and web (README "Checks"; avoid `./gradlew assemble`):
  ```bash
  ./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs
  ```
- [ ] **4.3** Compile the iOS targets for `:shared:common` and `:composeApp` (the app has an iOS target — `SKIPPED` on this Intel `macos-x86_64` host, see `ISSUE-001`; run on Apple Silicon Mac):
  ```bash
  ./gradlew :composeApp:compileKotlinIosArm64
  ```
  If the host cannot run Kotlin/Native iOS compiles, record it in the Bug & Issue Log and ask the code owner to run it on an Apple Silicon Mac. Do not assume in advance that it fails.
- [ ] **4.4** Manual check — web client against a desktop host. The live `gepetto.club` bundle is **not** redeployed (non-goal), so test the local build. This feature exists only on web, so this is an explicit exception to the usual "verify FunHouse on desktop only" rule. *(Note: since `bld 181`, `GengameKotlin.start()` prompts `"Please enter your player handle:"` before opening the client WebSocket whenever `localStorage` has no saved player name yet — on a fresh `localhost:8080` origin, enter a handle at that prompt or set one in Profile first so the WebSocket connect / timeout runs.)*
  1. Start the desktop app: `./gradlew :composeApp:run`. Open a multiplayer game (e.g. Island), select **Host a game**, note the IP shown below the title (e.g. `192.168.1.20:8082`).
  2. Start the web dev server: `./devserver`. Open `funhouse.html` on the URL Gradle prints (usually `http://localhost:8080/funhouse.html`).
  3. `...funhouse.html?ip=<HOST_IP>&port=8082` (and `#ip=<HOST_IP>&port=8082`) → Multiplayer → same game → joins directly, no lobby. Allow local network access if the browser asks.
  4. `...funhouse.html?ip=<HOST_IP>` → joins directly on port `8082`.
  5. `...funhouse.html?ip=192.168.1.250&port=8082` (no host there) → after entering a handle (if first run) and waiting for the connect timeout, `JOIN` step with error, **Retry**, and editable pre-filled fields.
  6. `...funhouse.html` (no params) → lobby behavior unchanged, including after one manual connect.
- [x] **4.5** Update `../.docs/HOW_IT_WORKS.md` section 8: qualify the "Lobby and role-based flow" opening sentence (`line 148`) to note the Web launch-URL auto-join exception; update the Web row (`line 177`) → "browser `WebSocket` client only; lobby manual IP/port entry (Host disabled); launch URL `?`/`#` `ip=`/`host=`/`server=`/shorthand + `port=` auto-joins multiplayer games"; and add one paragraph naming `WebConnectionParser` (`shared/common/.../network/`), `getWebLaunchConnectionParams()`, and the session override rule. Also add `WebConnectionParserTest` and `WebUrlAutoJoinTest` to the `:composeApp:desktopTest` line in section 11 (Testing).
- [x] **4.6** Verify `git status` shows only intended files and nothing is staged or committed. Expected files: the new parser, 5 `PlatformHelpers*` files, `FunHouseIntentProcessor.kt`, 2 new test files, `../.docs/HOW_IT_WORKS.md`, and this plan.

---

## 6. Change Log

| Date | Rev | Agent / Author | Summary of Changes |
|---|---|---|---|
| 2026-12-20 | Rev 1 | Antigravity | Created initial detailed plan after inspecting Lap Counter's `WebConnectionParser.kt` and FunHouse's `FunHouseIntentProcessor.kt`, `MultiplayerLobbyContent.kt`, `Multiplayer.kt`, and `PlatformHelpers*.kt`. |
| 2026-12-20 | Rev 2 | Claude (Opus 5.5) | Review against commit `cd7eed6`. Fixed: session override now only applies when the URL had an IP (plain web launches no longer auto-join after a manual connect); dropped `startGameHandler` in favor of a fake engine via `Game.gameClass`; added `internal activeGameSessionId` so failure tests are synchronous; added `screenViewLogger` seam so tests send no GA4 events; listed exact `isWebTarget` → `isWeb` lines; URL read at construction instead of `lazy`; port prefill defaults to 8082 when the URL had an IP; stricter `percentDecode` hex check; tests fixed to `composeApp/desktopTest` with `withIsolatedSettingsDir`; more tests (plain-launch regression, Retry, Back→Join, override precedence, percent-encoding, plain host names); iOS compile step; manual check moved to desktop host + `./devserver`; `HOW_IT_WORKS.md` update step; added Decisions D1–D4 and verified environment facts. |
| 2026-12-20 | Rev 3 | Antigravity (Carbon High) | Independent review against `FunHouse` `cd7eed6` (`bld 181`), `GepettoLabs`, and `LapCounter`/`RaceDirector`. Fixed `GameInterface.kt` path (`kotlin/jni/GameInterface.kt`); fixed `GcLog.e(e, ...)` argument order in `PlatformHelpersWasm.kt` so exceptions are not dropped; documented Android `ViewModelProvider` zero-arg reflection constraint; referenced Race Director's `percentDecode` and `#?` dual-prefix stripping; normalized `webLaunchParams` with `takeIf` and updated `MpManualConnect` to record `sessionManualJoinOverride` when `webLaunchParams != null` so `?port=9000` launches keep manually changed ports in sync without auto-joining; fixed test sequences in 3.2 to initialize `lateinit currentGame` via `GameStartClicked` first, seed/save non-default settings before `FunHouseIntentProcessor` `init { Settings.restore() }`, and avoid `MpJoinChosen` when `isWeb = false`; expanded iOS compile check to `:composeApp:compileKotlinIosArm64`; noted `bld 181` first-run player-handle prompt and `Tiny Web Server 604` `#` fragment note for manual checks; aligned `HOW_IT_WORKS.md` section 8 update. |
| 2026-12-20 | Rev 3 (Exec) | Antigravity | Executed Phases 1–3, Phase 4.1–4.2, and Phase 4.5–4.6: created `WebConnectionParser.kt`, added `getWebLaunchConnectionParams()` across all 5 `PlatformHelpers*` files, wired `FunHouseIntentProcessor.kt`, added `WebConnectionParserTest.kt` and `WebUrlAutoJoinTest.kt`, updated `../.docs/HOW_IT_WORKS.md`, verified Android/Desktop/Web compilation and unit tests, and logged `ISSUE-001` / `ISSUE-002`. |

---

## 7. Bug & Issue Log

Log every bug, build error, edge case, or unexpected behavior encountered during execution here.

| ID | Date | Status | Description & Root Cause | Fix / Workaround |
|---|---|---|---|---|
| ISSUE-001 | 2026-12-20 | Open (Host Limit) | `./gradlew :composeApp:compileKotlinIosArm64` skipped (`Task :composeApp:compileKotlinIosArm64 SKIPPED`) because this host is `macos-x86_64` (Intel Mac), which Kotlin/Native does not support. | Code owner to run `./gradlew :composeApp:compileKotlinIosArm64` on an Apple Silicon Mac. |
| ISSUE-002 | 2026-12-20 | Open (Pre-existing) | `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` failed (`Expected website/version.json to exist` at `DesktopUpdaterTest.kt:255`). `FunHouse/website/` only contains `versions.json`, not `version.json` (unrelated to this plan). | Left untouched (out of scope). All 41 other `desktopTest` tests — including all new `WebConnectionParserTest` and `WebUrlAutoJoinTest` tests — pass. |

---

## 8. Agent Handoff Notes

- **How to resume:** Check the **Status** table at the top and the first unchecked item in **Section 5 (Execution Checklist)**. Read the **Decisions**, **Change Log** and **Bug & Issue Log** before editing any files.
- **Known workspace constraints:**
  - The iOS target exists (`iosArm64`, `iosSimulatorArm64`). `PlatformHelpersIos.kt` must get the matching `actual fun`, or the iOS build breaks.
  - Never stage, commit, or push git changes without explicit owner instruction.
  - Use `club.gepetto.GcLog` for all logging (never `println`).
  - `Settings.save()` writes only when `isWebTarget || AppData.packageFolder.isNotEmpty()` (`Settings.kt:102`), and `FunHouseIntentProcessor`'s `init` calls `Settings.restore()` (`FunHouseIntentProcessor.kt:49`), overwriting unsaved in-memory `currentSettings`. Always use `withIsolatedSettingsDir` and call `currentSettings.save()` when seeding pre-existing settings before constructing `FunHouseIntentProcessor`.
  - The desktop `AnalyticsTracker` sends real GA4 events; always pass `screenViewLogger = {}` in tests that trigger `GameStartClicked`.
  - If a pre-existing test fails after your change, assume your change is at fault first (workspace rule 0 / 15).
