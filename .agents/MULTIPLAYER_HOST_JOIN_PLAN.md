# Multiplayer Host / Join Plan: FunHouse Engine Games (Living Document)

> **Document Status**: Living plan and technical specification
> **Target Application**: FunHouse Game Collection (`~/valdetaro/FunHouse`)
> **Games affected**: the multiplayer variants of the FunHouse engine games: *Fun House* (`funhouse`), *Island* and *Space Station Aegis* (`aegisquest`). Their single-player variants (`…single`) do not change.
> **Document Location**: `FunHouse/.agents/MULTIPLAYER_HOST_JOIN_PLAN.md`
> **Last Updated**: 2026-12-06 (Rev 1: plan created after the code owner approved the proposal)
> **Current Phase**: Phase 0 has not started. Next step: **0.1**.
> **Current Step Owner**: none

---

## How to use this document (read this first)

This plan has enough detail for an agent that has not seen the original conversation. It is a **living document**:

1. **Before you start**, read: the status header above, section 2 (decisions), section 10 (changelog) and section 11 (bugs). Then read `FunHouse/.agents/AGENTS.md`, `~/valdetaro/.agents/AGENTS.md` and `FunHouse/.docs/HOW_IT_WORKS.md` section 8.
2. **When you start a step**, set its checkbox to `[~]`, and update *Current Phase* and *Current Step Owner* in the header.
3. **When you finish a step**, set it to `[x]` and add one line to the changelog (section 10). Give the date, the step IDs and what you verified (the commands you ran and their results).
4. **When you find a bug, blocker or plan error**, add a `BUG-0xx` row to section 11, even if you fix it at once. If a step is blocked, mark it `[!]` and refer to the bug ID.
5. **When the design must change**, do not silently change the code. Add a row to the decision log (section 2.2), update the affected sections of this plan, and add a changelog line. If the change touches a decision that the code owner made (OD-x), ask the code owner first.
6. **Do not delete history.** Use ~~strikethrough~~ for text that is no longer correct and give the reason.
7. **Do not commit, push or stage.** The code owner reviews all changes (`AGENTS.md`).

Checkbox legend: `[ ]` not started · `[~]` in progress · `[x]` done · `[!]` blocked (see the bug tracker)

---

## Table of Contents
1. [Goal](#1-goal)
2. [Decisions](#2-decisions)
3. [Current behavior (baseline)](#3-current-behavior-baseline)
4. [Target behavior (UX specification)](#4-target-behavior-ux-specification)
5. [Technical design](#5-technical-design)
6. [String resources](#6-string-resources)
7. [Phase-by-phase execution plan](#7-phase-by-phase-execution-plan)
8. [Test plan](#8-test-plan)
9. [Risks, gotchas and known limits](#9-risks-gotchas-and-known-limits)
10. [Living document changelog](#10-living-document-changelog)
11. [Bug, blocker and issue tracker](#11-bug-blocker-and-issue-tracker)

---

## 1. Goal

At present a multiplayer game decides by itself whether to host or join: it searches for a host, joins the first one it finds, and if it finds none, it hosts without telling the user. This is not user friendly. The new behavior:

- When the user opens a multiplayer game, the app **asks: Host a new game, or Join a game**.
- **Join**: the app searches the local network and shows a list of hosts that run the same game. If it finds none, the user types the **IP address and port**. If a join fails, the app shows an error and gives choices. It **never** changes to hosting by itself.
- **Host**: the host IP address and port show in a **permanent subtitle** under the game title. As in Lap Counter, the app uses only the **Wi‑Fi (or Ethernet) address, never the mobile-data address**.

TODO item: `FunHouse/.agents/TODO.txt` → "multi-player games should prompt for host or join a game".

---

## 2. Decisions

### 2.1 Code owner decisions (approved 2026-12-06)

| ID | Decision | Approved choice |
|---|---|---|
| OD-1 | Server binding | **On phones (Android, iOS)**, bind the server to the Wi‑Fi/Ethernet IP only. If there is no such IP, do not host; show "connect to Wi‑Fi". **On desktop**, bind to all interfaces (`0.0.0.0`) so `127.0.0.1` and the Android emulator's `10.0.2.2` still work, but show and advertise only the LAN IP. Note: Lap Counter itself binds to all interfaces and only *shows/advertises* the Wi‑Fi IP. OD-1 is stricter on phones. |
| OD-2 | Where to ask Host/Join | **Compose screens** (localized), not terminal prompts. |
| OD-3 | iOS Bonjour discovery | **A later phase (Phase 8)**. Until then, iOS uses the subnet scan, which already works. |
| OD-4 | Port | **Fixed at 8082 for hosting.** The Join screen lets the user type another port. |

### 2.2 Design decision log (agent decisions; add rows when the design changes)

| ID | Date | Decision | Reason |
|---|---|---|---|
| D-1 | 2026-12-06 | The lobby is its own `FunHouseState` screen (a centered card, max width 480 dp, inside `GcAdaptiveScaffold`), not a dialog drawn over the game list. | Simpler MVI state; the same code works on phone, tablet, desktop and web; back navigation is clear. It looks like the dialogs in the proposal. |
| D-2 | 2026-12-06 | The engine reports network status through a **callback** (`registerNetworkStatusCallback`) on `GameInterface`, not a `StateFlow`. | It matches `registerTerminalCallback`. `:shared:common` has no `kotlinx-coroutines-core` dependency in commonMain today. The intent processor turns each callback into an intent command, as it does for terminal text. |
| D-3 | 2026-12-06 | **Do not add fields to existing `NetworkMessage` classes.** Add only new message classes. | `Json.decodeFromString` uses the default `Json` (strict: unknown keys throw). An older peer would fail to decode a message with a new field. A new class is decoded only by new peers; old peers log a decode error and ignore it (the server `onMessage` catches it). |
| D-4 | 2026-12-06 | The host name shown on the client subtitle comes from discovery (`MultiplayerRole.Join.hostLabel`), not from `JoinResponse`. If the user typed the address, the subtitle shows only the address. | Follows from D-3. |
| D-5 | 2026-12-06 | `start(nick, isMultiplayer = true)` stays and means `Host(networkPort)`. | The existing engine tests (`testSaveAndRestoreMultiplayer`) call it and expect hosting. |
| D-6 | 2026-12-06 | The handle prompt ("Please enter your player handle") stays in the terminal and runs before hosting or joining. | Out of scope; it already works. |
| D-7 | 2026-12-06 | Help files `funhouse.md`, `island.md` and `aegisquest.md` are English-only today. Add the new "Playing with other players" section in English only. | The help files have no translations. If the code owner wants translations, that is a separate task (see OQ-1). |

### 2.3 Open questions for the code owner

| ID | Question | Default if there is no answer |
|---|---|---|
| OQ-1 | Should the game help files (`funhouse.md`, `island.md`, `aegisquest.md`) get translations? | No (D-7). |
| OQ-2 | When an iPhone shares its connection (Personal Hotspot), its address is on `bridge100` (usually `172.20.10.1`). Lap Counter excludes `bridge*`. Should an iPhone hotspot be allowed to host? | No: exclude `bridge*`, the same as Lap Counter. The iPhone shows "connect to Wi‑Fi". Android hotspots (`ap0`, `swlan0`) are allowed. |

---

## 3. Current behavior (baseline)

All file paths are relative to `~/valdetaro/FunHouse`. `ENGINE` = `feature/funhouse-engine-kotlin/src`.

### 3.1 Start of a game
- `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`, `FunHouseAction.GameStartClicked` (about line 177). The multiplayer games have `composableTextGame = true` and `gameClass = GengameKotlin()` (definitions in `ENGINE/commonMain/kotlin/utils/Utils.kt`: `defaultFunhouseGame`, island, aegis). The processor calls `engine.registerTerminalCallback { updateState(it) }`, then `engine.start(currentGame.nickName, currentGame.multiPlayer)`, then `setState(FunHouseState.TextGamePlay(...))`.
- `FunHouseState.TextGamePlay` and `NativeTextGamePlay` are drawn by `composeApp/.../ui/main/MainContent.kt` (about lines 118–150) with `ui/game/TextGamePlay.kt`. The title bar is `ui/common/FunHouseTopBar.kt` (one title line; no subtitle).

### 3.2 Engine (`ENGINE/commonMain/kotlin/jni/GengameKotlin.kt`)
- `start(gameNickName)` (about line 349) starts `GameNetworkInitThread`:
  1. If `settings.playerHandle` is empty, asks for it in the terminal.
  2. If single-player, runs player 1 and returns.
  3. **Web** (`isWebPlatform()`): asks in the terminal for the host IP (default `127.0.0.1`) and port (default `networkPort`).
  4. **Native**: NSD discovery for 2 s (only if `AppData.applicationContext != null`, which means Android), then probes `127.0.0.1:8082` and `10.0.2.2:8082`, then `scanSubnetForHost(ip, port)` for each IP from `getLocalIps()`. The scan stops at the **first** open port; it does not check which game the host runs.
  5. Host found → `startClient()`. Not found → `startServer()`.
- `startClient()` (about line 519): `onClose` without a successful join → **falls back to `startServer()`** (silent). A join to a host that runs another game is rejected (`"No server found for game …"`), and this also ends in a fallback to hosting.
- `startServer()` (about line 599): prints `Starting host server at IP(s): <all IPv4 of all up interfaces>` once; registers NSD on Android with `playerNickName` (not the handle); starts `GameSocketServer` on `networkPort` (8082) on **all interfaces**; starts the player 1 thread **whether or not the server started**. On Java-WebSocket a bind error is reported to `onError(conn = null, ex)`, which only prints a stack trace, so "port in use" is silent.

### 3.3 Platform layer (`ENGINE/<platform>Main/kotlin/com/funhouse/feature/funhouseenginekotlin/…`)
| File | Android | Desktop | iOS | Web |
|---|---|---|---|---|
| `net/GameSocket*.kt` (client + server) | Java-WebSocket; server `InetSocketAddress(port)` | same as Android | Ktor CIO, server `host = "0.0.0.0"` | browser `WebSocket` client; server is a stub |
| `net/DiscoveryHelper*.kt` | `NsdHelper` (`_funhouse-game._tcp.`, name `<game>_<nick>`, resolves only names that start with `<game>_`) | stub | stub | stub |
| `util/ConcurrencyHelpers.kt` `getLocalIps()` | all IPv4 on up, non-loopback interfaces, **including `rmnet*` (mobile data)** | same | `getifaddrs`, **including `pdp_ip*` (mobile data)** | empty |
| `scanSubnetForHost()` | 32 threads, 200 ms connect, 3 s, first hit only | same | Ktor sockets, same limits | no-op |

### 3.4 Lap Counter reference (how it picks the Wi‑Fi address)
- Android: `~/valdetaro/LapCounter/LapCounter/common/src/androidMain/kotlin/com/valdetaro/common/viewmodel/AppViewModelAndroid.kt` → `getLocalIpAddress()`. It first asks `ConnectivityManager` for the networks with `TRANSPORT_WIFI` or `TRANSPORT_ETHERNET` and takes their IPv4 `linkAddresses` (private ranges first). Fallback: `NetworkInterface` scan with `isExcludedInterface()` / `isPreferredInterface()` scoring. The same code is in `~/valdetaro/LapCounter/RaceDirector/server/src/androidMain/kotlin/com/gepettoracedirector/util/ServerNetworkUtils.android.kt`.
- iOS: `.../common/src/iosMain/kotlin/com/valdetaro/common/viewmodel/AppViewModelIos.kt` → `getLocalIpAddress()`: `getifaddrs`, excludes `lo`, `utun`, `pdp_ip`, `awdl`, `llw`; prefers `en0`, then `en*`, then private ranges.
- Desktop: `.../broadcast-producer/src/desktopMain/.../DesktopBroadcaster.kt` → `getLocalInetAddress()`: excludes `bridge`, `vmnet`, `vmenet`, `vboxnet`, `vnic`, `utun`, `awdl`, `llw`, `gif`, `stf`. JmDNS is created on that address (`JmDNS.create(localAddress)`).
- Lap Counter **binds to all interfaces** and uses the selected address only for display and mDNS.

---

## 4. Target behavior (UX specification)

All user text is a string resource in 6 languages (section 6). Text follows ASD-STE100. The terminal text printed by the engine stays English (the engine's game text is English only).

### 4.1 Flow
```
Game list ──tap multiplayer game──▶ LOBBY (step CHOOSE)
   ├─ Host a new game ─▶ engine.start(Host) ─▶ TextGamePlay, subtitle "Hosting · 192.168.1.23:8082 · 1 player"
   │       └─ host error (no Wi‑Fi / port in use / server error) ─▶ LOBBY (CHOOSE) with an error message
   └─ Join a game ─▶ LOBBY (step JOIN): search for about 5 s, live list of hosts
           ├─ tap a host ─────────┐
           ├─ Enter address ─▶ IP + port fields ─▶ Connect ─┤
           │                                                ▼
           │                engine.start(Join) ─▶ TextGamePlay, subtitle "Connecting to …"
           │                    ├─ joined ─▶ subtitle "Connected to Luiz · 192.168.1.23:8082"
           │                    ├─ join failed ─▶ LOBBY (JOIN) with error + [Retry] [Change address] [Host instead]
           │                    └─ connection lost later ─▶ stay in game, subtitle "Disconnected from …"
           └─ no host found ─▶ "No games found on your network." + manual entry fields open
```
Back from LOBBY JOIN → LOBBY CHOOSE. Back from LOBBY CHOOSE → game list. Back from the game stops the engine (as now).

### 4.2 Lobby, step CHOOSE
- Title bar: `FunHouseTopBar(label = game.title, hasBackArrow = true)`.
- Card (centered, max width 480 dp, `sysBackgroundColor()`/`sysForegroundColor()`):
  - Text `mp_lobby_question`.
  - Button **Host a new game** (`mp_host_button`) with the line `mp_host_desc` under it.
  - Button **Join a game** (`mp_join_button`) with the line `mp_join_desc` under it.
  - Text `mp_hint_same_network`.
  - If there is an error (section 4.6), an error text at the top of the card in `MaterialTheme.colorScheme.error`.
- **Web**: Host button disabled; under it show `mp_host_web_unavailable`.

### 4.3 Lobby, step JOIN
- While searching: a small progress indicator and `mp_join_searching`.
- List of discovered hosts (updates live). Each row: host handle (or `mp_join_unknown_host` if not known), the IP address and port, and a chevron. Tap → join. Hosts whose `HostInfo` reports another game are not shown. Hosts that did not answer `HostInfoRequest` (older app versions) are shown with `mp_join_unknown_game` under the address.
- When the search ends with no hosts: `mp_join_none_found`, and the manual entry section opens by itself.
- Buttons: **Search again** (`mp_join_search_again`, shown when the search is finished) and **Enter address** (`mp_join_enter_address`, opens the manual section).
- Manual section: text field `mp_join_address_label` (prefilled with `settings.lastJoinAddress`, keyboard type URI/number), text field `mp_join_port_label` (prefilled with `settings.lastJoinPort`, default 8082, number keyboard), button **Connect** (`mp_join_connect`). Validation: IPv4 dotted quad (four numbers 0–255) or a host name with no spaces; port 1–65535. Error texts `mp_invalid_address`, `mp_invalid_port`.
- **Web**: there is no search. The step opens with the manual section only.
- When a join starts, save the address and port to `settings.lastJoinAddress` / `lastJoinPort`.

### 4.4 In-game subtitle (permanent, under the title)
| `NetworkStatus` | Subtitle text |
|---|---|
| `Idle` (single-player) | no subtitle |
| `Hosting(addr, port, n)` | `mp_subtitle_hosting` (plural on n): "Hosting · 192.168.1.23:8082 · 2 players" |
| `Connecting(addr, port)` | `mp_subtitle_connecting`: "Connecting to 192.168.1.23:8082…" |
| `Connected(addr, port, hostLabel)` | `mp_subtitle_connected` "Connected to Luiz · 192.168.1.23:8082", or `mp_subtitle_connected_no_name` "Connected to 192.168.1.23:8082" |
| `Disconnected(addr, port)` | `mp_subtitle_disconnected`: "Disconnected from 192.168.1.23:8082" |
| `Failed(...)` | not shown in the game: the processor goes back to the lobby (section 4.6) |

Style: one line, 14 sp, ellipsis at the end, the same `foregroundColor` as the title, centered under the title. It must be readable on games with a background bitmap, in light and dark mode, and in landscape.

### 4.5 Host-side rules
- Phone (Android/iOS): the IP is the first address from `getLanIpv4Addresses()` (section 5.3). If the list is empty → `Failed(NO_WIFI)`. The server binds to that address only (OD-1).
- Desktop: the server binds to all interfaces. The subtitle shows the first LAN address, or `127.0.0.1` if there is none.
- Port: `networkPort` (8082). If the port is in use → `Failed(PORT_IN_USE)`.
- Player 1 starts only after the server reports that it started.
- The terminal line changes from `Starting host server at IP(s): …` to `Hosting game at <addr> port <port>`.

### 4.6 Errors (lobby error text and buttons)
| `NetworkFailure` | Back to | Text | Buttons |
|---|---|---|---|
| `NO_WIFI` | CHOOSE | `mp_error_no_wifi` | (Host / Join as usual) |
| `PORT_IN_USE` | CHOOSE | `mp_error_port_in_use` (port) | (Host / Join) |
| `SERVER_START_FAILED` | CHOOSE | `mp_error_server` (detail) | (Host / Join) |
| `CONNECT_FAILED` | JOIN | `mp_error_connect` (addr, port) | Retry · Change address · Host instead |
| `WRONG_GAME` | JOIN | `mp_error_wrong_game` (addr, port) | Retry · Change address · Host instead |
| `REJECTED` | JOIN | `mp_error_rejected` (host message) | Retry · Change address · Host instead |

- **Retry**: start the same `Join` again.
- **Change address**: open the manual section, prefilled with the failed address and port.
- **Host instead**: same as **Host a new game**.
- On web, **Host instead** is not shown.

---

## 5. Technical design

### 5.1 New shared types: `shared/common/src/commonMain/kotlin/models/Multiplayer.kt`
Package `com.funhouse.shared.common.models` (same as `Settings.kt`).
```kotlin
const val DEFAULT_GAME_PORT = 8082

sealed interface MultiplayerRole {
    data object SinglePlayer : MultiplayerRole
    data class Host(val port: Int = DEFAULT_GAME_PORT) : MultiplayerRole
    data class Join(val address: String, val port: Int = DEFAULT_GAME_PORT, val hostLabel: String? = null) : MultiplayerRole
}

enum class NetworkFailure { NO_WIFI, PORT_IN_USE, SERVER_START_FAILED, CONNECT_FAILED, WRONG_GAME, REJECTED }

sealed interface NetworkStatus {
    data object Idle : NetworkStatus
    data class Hosting(val address: String, val port: Int, val playerCount: Int) : NetworkStatus
    data class Connecting(val address: String, val port: Int) : NetworkStatus
    data class Connected(val address: String, val port: Int, val hostLabel: String?) : NetworkStatus
    data class Disconnected(val address: String, val port: Int) : NetworkStatus
    data class Failed(val reason: NetworkFailure, val address: String? = null, val port: Int? = null, val detail: String = "") : NetworkStatus
}
```

### 5.2 `GameInterface` (`shared/common/src/commonMain/kotlin/jni/GameInterface.kt`)
Add, with defaults so that no other game changes:
```kotlin
fun start(gameNickName: String, role: MultiplayerRole) {
    start(gameNickName, role !is MultiplayerRole.SinglePlayer)
}
fun registerNetworkStatusCallback(callback: ((NetworkStatus) -> Unit)?) {}
```
Check `jni/BaseKotlinGame.kt`: it overrides `start(gameNickName, isMultiplayer)`. Make sure the new default does not cause an ambiguous call or a loop.

`Settings` (`shared/common/src/commonMain/kotlin/models/Settings.kt`): add `var lastJoinAddress: String = ""` and `var lastJoinPort: Int = DEFAULT_GAME_PORT`. Defaults are needed so that old `settingsSaved.json` files still load.

### 5.3 LAN (Wi‑Fi/Ethernet) address selection
New common file `ENGINE/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/LanAddresses.kt`:
```kotlin
data class InterfaceAddress(val interfaceName: String, val ipv4: String, val osSaysWifiOrEthernet: Boolean = false)

/** Pure, unit-tested. Returns usable IPv4 addresses, best first, without mobile-data, VPN, virtual or link-local addresses. */
fun selectLanAddresses(candidates: List<InterfaceAddress>): List<String>

expect fun getLanIpv4Addresses(): List<String>      // collects candidates per platform, then calls selectLanAddresses
expect fun bindServerToLanAddressOnly(): Boolean     // android/ios: true; desktop/wasm: false (OD-1)
```
`selectLanAddresses` rules (combine the Lap Counter lists, section 3.4):
- Drop the address if it starts with `127.`, `169.254.`, `192.0.0.`, or is `0.0.0.0`.
- Drop the interface (case-insensitive) if its name starts with: `lo`, `rmnet`, `ccmni`, `pdp`, `wwan`, `radio`, `clat`, `v4-`, `dummy`, `docker`, `vbox`, `vmnet`, `vmenet`, `vnic`, `bridge`, `tun`, `utun`, `tap`, `p2p`, `aware`, `awdl`, `llw`, `bond`, `sit`, `ip6tnl`, `gif`, `stf`; or if it contains `vpn` or `cellular`. Exception: an address with `osSaysWifiOrEthernet = true` is never dropped by name.
- Score: `osSaysWifiOrEthernet` +200; name `en0` +100; name starts with `wlan`, `wifi`, `wl`, `swlan`, `ap`, `eth`, `en` +80; private range (`10.`, `192.168.`, `172.16–31.`) +50; `192.168.` +10. Sort by score (highest first), then keep the original order. Remove duplicates.

Platform `getLanIpv4Addresses()` actuals (put them in the existing `util/ConcurrencyHelpers.kt` of each platform, next to `getLocalIps()`):
- **Android**: (a) `ConnectivityManager` from `AppData.applicationContext` (or `club.gepetto.utils.GcAppInfo.application_Context`): for each network with `TRANSPORT_WIFI` or `TRANSPORT_ETHERNET`, add each IPv4 link address with `osSaysWifiOrEthernet = true` and `interfaceName = linkProperties.interfaceName`. (b) Add every IPv4 from `NetworkInterface` (up, not loopback, not virtual) with `osSaysWifiOrEthernet = false`. This finds hotspot interfaces (`ap0`, `swlan0`). Then `selectLanAddresses`.
- **Desktop**: `NetworkInterface` scan (up, not loopback, not virtual), `osSaysWifiOrEthernet = false`.
- **iOS**: the existing `getifaddrs` loop in `getLocalIps()`, but collect `(ifa_name, ip)` pairs.
- **Web**: `emptyList()`.

Then **replace every use of `getLocalIps()` in `GengameKotlin` with `getLanIpv4Addresses()`**, and delete `getLocalIps()` (expect and actuals) if nothing else uses it (`grep -rn getLocalIps`).

### 5.4 Socket layer changes (`net/GameSocket.kt` and the 4 actuals)
```kotlin
expect class GameSocketClient() {
    fun connect(host: String, port: Int, onMessage: (String) -> Unit, onOpen: () -> Unit, onClose: () -> Unit)  // unchanged signature
    fun send(message: String)
    fun close()
}
expect class GameSocketServer() {
    fun start(
        bindAddress: String?,            // NEW: null = all interfaces
        port: Int,
        onStartResult: (error: String?) -> Unit,   // NEW: null = started; else the error text
        onMessage: (session: String, message: String) -> Unit,
        onConnect: (session: String) -> Unit,
        onClose: (session: String) -> Unit
    )
    ...
}
const val CONNECT_TIMEOUT_MS = 5_000   // common
```
- **Android and desktop (Java-WebSocket)**:
  - Server: `InetSocketAddress(bindAddress, port)` or `InetSocketAddress(port)`; set `isReuseAddr = true`. In `onStart()` call `onStartResult(null)`. In `onError(conn, ex)`: if `conn == null` (server-level error, which includes bind errors), call `onStartResult(ex?.message ?: "error")` once (use a flag so that it is called only once).
  - Client: use the constructor `WebSocketClient(uri, Draft_6455(), null, CONNECT_TIMEOUT_MS)` so that an IP that does not answer fails in 5 s. Replace `ex?.printStackTrace()` with `GcLog.e`.
- **iOS (Ktor)**: server `host = bindAddress ?: "0.0.0.0"`. Wrap `engine.start(wait = false)` and `runBlocking { engine.engine.resolvedConnectors() }` in `try`; success → `onStartResult(null)`; exception → `onStartResult(e.message)`. Client: `withTimeout(CONNECT_TIMEOUT_MS)` around the connect/handshake only, not around the whole session (or use the CIO `endpoint { connectTimeout }` setting).
- **Web**: server `start` → `onStartResult("not supported")`. Client: `window.setTimeout(CONNECT_TIMEOUT_MS)`; if the socket is not open by then, `close()` it; `onClose` must be called only once (`onerror` and `onclose` both fire today, which calls `onClose` twice — guard it with a flag).

### 5.5 Protocol additions (`net/NetworkMessage.kt`) (do not change the existing classes, D-3)
```kotlin
@Serializable data object HostInfoRequest : NetworkMessage()
@Serializable data class HostInfo(
    val protocolVersion: Int = 1,
    val gameNickName: String,
    val gameTitle: String,
    val hostHandle: String,
    val playerCount: Int
) : NetworkMessage()
```
- Server: on `HostInfoRequest`, reply with `HostInfo` (`hostHandle` = player 1's handle; `playerCount` = 1 + the clients that are online), then `closeSession`. Do not create a player.
- New common helper in `net/HostProbe.kt`: `fun probeHostInfo(address: String, port: Int, timeoutMs: Long = 1_500): HostProbeResult` (blocking; call it from a `gcThread`). It connects with `GameSocketClient`, sends `HostInfoRequest`, and waits for `HostInfo` or the timeout. Results: `Info(HostInfo)`, `NoAnswer` (the socket opened but there was no `HostInfo`: an older host, or something else on that port), `Unreachable`. To wait, use a `GcQueue` (the engine already uses it) and a timer `gcThread` that puts a timeout marker. Check how `GcQueue.take()` works on each platform first; on wasm, threads are coroutines.
- A JSON compatibility test is required (section 8).

### 5.6 Engine changes (`ENGINE/commonMain/kotlin/jni/GengameKotlin.kt`)
1. Fields: `private var role: MultiplayerRole = MultiplayerRole.SinglePlayer`, `private var networkStatus: NetworkStatus = NetworkStatus.Idle`, `private var statusCallback: ((NetworkStatus) -> Unit)? = null`, and a `setStatus(s)` helper that saves the status, calls the callback and writes a `GcLog.d` line.
2. `override fun registerNetworkStatusCallback(cb)`: save it; if not null, call it at once with the current status.
3. `override fun start(gameNickName, role)`: save the role, set `isMultiplayer = role !is SinglePlayer`, then the existing `start(gameNickName)`. `start(nick, isMultiplayer)` maps `true → Host(networkPort)`, `false → SinglePlayer` (D-5). `start(nick)` alone uses the saved role.
4. In `GameNetworkInitThread`, after the handle block: `when (role)` → `SinglePlayer`: as now. `Host`: `networkPort = role.port; startServer()`. `Join`: `startClient(role.address, role.port, role.hostLabel)`. **Delete** the whole discovery block and the web IP/port terminal prompts (they move to the lobby).
5. `startClient(address, port, hostLabel)`:
   - `setStatus(Connecting(address, port))`.
   - On `JoinResponse(success = true)` → `setStatus(Connected(address, port, hostLabel))`.
   - On `JoinResponse(success = false)` → reason `WRONG_GAME` if `errorMessage` starts with `"No server found for game"`, else `REJECTED` (detail = `errorMessage`); `setStatus(Failed(...))`; close the socket.
   - `onClose`: if it never joined and the status is not already `Failed` → `setStatus(Failed(CONNECT_FAILED, address, port))`. If it joined → keep the terminal line `Disconnected from server.` and `setStatus(Disconnected(address, port))`. **Delete the fallback to `startServer()`.**
6. `startServer()`:
   - `val lan = getLanIpv4Addresses()`. If `bindServerToLanAddressOnly() && lan.isEmpty()` → print `No Wi-Fi network. Cannot host.` and `setStatus(Failed(NO_WIFI))`; return.
   - `bindAddress = if (bindServerToLanAddressOnly()) lan.first() else null`; `displayAddress = lan.firstOrNull() ?: "127.0.0.1"`.
   - `server.start(bindAddress, networkPort, onStartResult = { err -> ... })`:
     - `err == null` → print `Hosting game at <displayAddress> port <port>`; register discovery (5.7) with `settings.playerHandle` (not `playerNickName`); `setStatus(Hosting(displayAddress, networkPort, onlineCount()))`; **start the player 1 thread here** (move it from the end of `startServer()`).
     - `err != null` → reason `PORT_IN_USE` if `err` contains "in use" or "EADDRINUSE" (case-insensitive), else `SERVER_START_FAILED`; `setStatus(Failed(reason, displayAddress, networkPort, err))`.
   - After each successful `JoinRequest` and in `onClose` of a session → `setStatus(Hosting(..., onlineCount()))`, where `onlineCount()` = number of players with `online == 1`, counting player 1.
   - Handle `HostInfoRequest` (5.5).
7. `stopNetwork()`: also unregister discovery and `setStatus(Idle)`. Note: when the processor stops the engine after a `Failed` status, `Idle` arrives after `Failed`. The processor must ignore `Idle` while the lobby is shown (5.8).
8. Keep `gcSynchronized(this)` around shared state, as now.

### 5.7 Discovery
**`DiscoveryHelper` (expect) new shape** (`net/DiscoveryHelper.kt`):
```kotlin
data class DiscoveredService(val address: String, val port: Int, val serviceName: String, val gameNickName: String?, val hostHandle: String?)
expect class DiscoveryHelper() {
    var onServiceDiscovered: ((DiscoveredService) -> Unit)?
    fun registerService(gameNickName: String, hostHandle: String, port: Int, bindAddress: String?)
    fun unregisterService()
    fun discoverServices(targetGameNickName: String)
    fun stopDiscovery()
}
```
- Service type stays `_funhouse-game._tcp` and the name stays `<gameNickName>_<hostHandle>`, so older Android apps still find new hosts. Clean the handle for the name: keep letters, digits, `-` and `_`; limit the whole name to 63 bytes. Add TXT records `game=<gameNickName>`, `handle=<hostHandle>` (original text) and `v=1`.
- **Android** (`NsdHelper`): `serviceInfo.setAttribute(...)` for the TXT records. In discovery, resolve **all** services whose name starts with `<game>_`, **one at a time** (a queue): old Android versions return `FAILURE_ALREADY_ACTIVE (3)` if two resolves run together. Read `attributes["handle"]` (bytes → UTF-8); if it is missing, take the handle from the service name after `<game>_`.
- **Desktop**: new JmDNS actual. Add `implementation(libs.jmdns)` to `desktopMain` in `feature/funhouse-engine-kotlin/build.gradle.kts` (the catalog already has `jmdns = org.jmdns:jmdns:3.6.5`). `JmDNS.create(InetAddress.getByName(bindAddress ?: getLanIpv4Addresses().firstOrNull()))`, or `JmDNS.create()` if there is no address. Register `ServiceInfo.create("_funhouse-game._tcp.local.", name, port, 0, 0, props)`. Discover with `addServiceListener` + `requestServiceInfo` on `serviceAdded`; report each IPv4 in `serviceResolved`. Create and close JmDNS in a `gcThread` (it blocks for about 1 s). Use Lap Counter's `DesktopBroadcaster.kt` as the reference.
- **iOS / Web**: stubs (iOS gets Bonjour in Phase 8).

**`HostBrowser`** (new common class `net/HostBrowser.kt`, used by the lobby):
```kotlin
data class DiscoveredHost(val address: String, val port: Int, val hostHandle: String?, val gameNickName: String?, val gameKnown: Boolean)
class HostBrowser(private val gameNickName: String, private val port: Int = DEFAULT_GAME_PORT) {
    fun start(onHostsChanged: (List<DiscoveredHost>) -> Unit, onSearchFinished: () -> Unit)
    fun stop()
}
```
- Web (`isWebPlatform()`): call `onSearchFinished()` at once and do nothing else.
- Otherwise, in `gcThread`s:
  1. `DiscoveryHelper.discoverServices(gameNickName)`; each service becomes a candidate.
  2. Probe `127.0.0.1:port`, and on Android also `10.0.2.2:port` (emulator host).
  3. `scanSubnetForHosts(ip, port)` for each IP from `getLanIpv4Addresses()`. This is a **new** function that reports **every** open port, not only the first (keep the 32-parallel / 200 ms / 3 s limits). Replace `scanSubnetForHost` in all 4 actuals; skip the device's own IPs.
  4. For each new candidate (remove duplicates by `address:port`; mDNS and the scan can report the same host), run `probeHostInfo`. `Info` with another `gameNickName` → drop. `Info` with the same game → `gameKnown = true`, take the handle from `HostInfo`. `NoAnswer` → keep, `gameKnown = false` (older host). `Unreachable` → drop.
  5. After each change, call `onHostsChanged(sorted list)` (known game first, then by address).
  6. After 5 s, call `onSearchFinished()` once. mDNS keeps running and can still add hosts until `stop()`.
- `stop()` stops discovery and makes all later callbacks do nothing (use a generation counter, so that a late callback from an old search is ignored).

### 5.8 App layer (`composeApp`)
**State** (`FunHouseIntentProcessor.kt`):
```kotlin
enum class LobbyStep { CHOOSE, JOIN }
data class LobbyError(val reason: NetworkFailure, val address: String? = null, val port: Int? = null, val detail: String = "")
data class MultiplayerLobby(
    val game: Game,
    val step: LobbyStep = LobbyStep.CHOOSE,
    val hosts: List<DiscoveredHost> = emptyList(),
    val searching: Boolean = false,
    val manualEntryOpen: Boolean = false,
    val manualAddress: String = "",
    val manualPort: String = DEFAULT_GAME_PORT.toString(),
    val error: LobbyError? = null,
    val canHost: Boolean = true          // false on web
) : FunHouseState
```
Add `val networkStatus: NetworkStatus = NetworkStatus.Idle` to `FunHouseState.TextGamePlay` and `NativeTextGamePlay`. The processor keeps a `networkStatus` field; **every** `setState(FunHouseState.TextGamePlay(...))` / `NativeTextGamePlay(...)` call must pass it (`grep -n "FunHouseState.TextGamePlay(\|NativeTextGamePlay(" FunHouseIntentProcessor.kt`).

**Actions** (`FunHouseAction`): `MpHostChosen`, `MpJoinChosen`, `MpHostPicked(host: DiscoveredHost)`, `MpManualEntryOpened`, `MpManualAddressChanged(address: String, port: String)`, `MpManualConnect`, `MpSearchAgain`, `MpRetry`. ("Host instead" uses `MpHostChosen`. "Change address" uses `MpManualEntryOpened`.)
**Intent commands** (`FunHouseIntentCommand`, for callbacks from background threads, the same way `updateState` handles terminal text): `MpHostsUpdated(list)`, `MpSearchFinished`, `NetworkStatusChanged(status)`.

**Flow**:
- `GameStartClicked(game)`: if `game.multiPlayer` → `setState(MultiplayerLobby(game, canHost = !isWebTarget))` and return. Otherwise the existing code, unchanged.
- Move the "start a text game" part of `GameStartClicked` into `private fun startTextGame(game: Game, role: MultiplayerRole)`. It calls `engine.registerNetworkStatusCallback { sendIntentCommand(NetworkStatusChanged(it)) }` before `engine.start(game.nickName, role)`. Single-player games call it with `SinglePlayer` (that is, `start(nick, false)` as before).
- `MpHostChosen` → stop the `HostBrowser` if it runs → `startTextGame(game, Host())`.
- `MpJoinChosen` → `step = JOIN`; on web, `manualEntryOpen = true` with values from settings; otherwise `searching = true` and start `HostBrowser(game.nickName)`.
- `MpHostPicked(h)` → stop the browser, save the address/port to settings, `startTextGame(game, Join(h.address, h.port, h.hostHandle))`.
- `MpManualConnect` → validate (4.3); if invalid, show the field errors; else save to settings and `startTextGame(game, Join(addr, port))`.
- `MpRetry` → start the last `Join` role again.
- `NetworkStatusChanged(s)`:
  - If the current state is the lobby, ignore it (for example `Idle` after `stop()`).
  - `Failed` before any `Hosting`/`Connected` in this game session → `engine.stop()`, then `setState(MultiplayerLobby(game, step = CHOOSE for host errors or JOIN for join errors, error = …, manualAddress/port = failed values))`. Keep the terminal text, or clear it if the next start clears it anyway (check `clearTerminalText()`).
  - Otherwise → save it and `setState(TextGamePlay(..., networkStatus = s))`.
- `BackClicked` in the lobby: JOIN → CHOOSE (stop the browser); CHOOSE → `Loaded`. Back in a game: as now (`engine.stop()`, which resets the status).
- `GameResumeClicked`: pass the saved `networkStatus`.

**UI**:
- New file `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/game/MultiplayerLobbyContent.kt` (sections 4.2 and 4.3). Write stateless composables (`LobbyChooseCard`, `LobbyJoinCard`, `DiscoveredHostRow`, `ManualAddressSection`), each with `@PreviewLightDark` and `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` wrapped in `GcTheme {}`. Use `sysBackgroundColor()` / `sysForegroundColor()`.
- `MainContent.kt`: add `is FunHouseState.MultiplayerLobby -> MultiplayerLobbyContent(state, onClickAction, modifier = e2eModifier)`, and pass `state.networkStatus` to both `TextGamePlay(...)` calls.
- `TextGamePlay.kt`: new parameter `networkStatus: NetworkStatus = NetworkStatus.Idle`; build the subtitle text with `stringResource` / `pluralStringResource` (4.4) and pass it to `FunHouseTopBar(subtitle = …)`.
- `FunHouseTopBar.kt`: new parameter `subtitle: String? = null`. Put the title `Text` in a `Column` (with `Modifier.weight(1f)`) and add the subtitle `Text` (14 sp, `maxLines = 1`, `TextOverflow.Ellipsis`, centered, same color). Add previews with and without a subtitle.

---

## 6. String resources

Files (6 copies, keep all in step): `shared/common/src/commonMain/composeResources/values{,-de,-es,-fr,-it,-pt}/strings.xml`. Import: `com.funhouse.shared.common.generated.resources.*`. Check `shared/common/src/commonMain/kotlin/com/funhouse/shared/common/R.kt`: it maps legacy int IDs; new strings do **not** need entries there unless legacy code uses them.

Rules (`AGENTS.md` section 6): only positional typed specifiers (`%1$s`, `%2$d`); the same specifiers in all 6 languages; for `pluralStringResource` / `getPluralString`, pass the quantity as the selector **and** as the format argument. Before adding a key, check that it does not already exist (for example `retry` exists: reuse it).

| Key | English text |
|---|---|
| `mp_lobby_question` | Do you want to host a new game or join a game on your network? |
| `mp_host_button` | Host a new game |
| `mp_host_desc` | Other players on your Wi‑Fi network can join your game. |
| `mp_join_button` | Join a game |
| `mp_join_desc` | Join a game that another player hosts. |
| `mp_hint_same_network` | All players must be on the same Wi‑Fi network. |
| `mp_host_web_unavailable` | A web browser cannot host a game. Use the Android, iOS or desktop app to host. |
| `mp_join_searching` | Searching for games on your network… |
| `mp_join_none_found` | No games found on your network. |
| `mp_join_unknown_game` | Unknown game |
| `mp_join_unknown_host` | Unknown player |
| `mp_join_enter_address` | Enter address |
| `mp_join_search_again` | Search again |
| `mp_join_address_label` | Host IP address |
| `mp_join_port_label` | Port |
| `mp_join_connect` | Connect |
| `mp_invalid_address` | Enter a valid IP address, for example 192.168.1.20. |
| `mp_invalid_port` | Enter a port from 1 to 65535. |
| `mp_error_no_wifi` | Connect to a Wi‑Fi network to host a game. |
| `mp_error_port_in_use` | Cannot start the game server. Port %1$d is in use. |
| `mp_error_server` | Cannot start the game server: %1$s |
| `mp_error_connect` | Cannot connect to %1$s:%2$d. |
| `mp_error_wrong_game` | The host at %1$s:%2$d is not playing this game. |
| `mp_error_rejected` | The host did not accept the connection: %1$s |
| `mp_change_address` | Change address |
| `mp_host_instead` | Host instead |
| `mp_subtitle_connecting` | Connecting to %1$s:%2$d… |
| `mp_subtitle_connected` | Connected to %1$s · %2$s:%3$d |
| `mp_subtitle_connected_no_name` | Connected to %1$s:%2$d |
| `mp_subtitle_disconnected` | Disconnected from %1$s:%2$d |
| plurals `mp_subtitle_hosting` | one: `Hosting · %1$s:%2$d · %3$d player` · other: `Hosting · %1$s:%2$d · %3$d players` |

Call for the plural: `pluralStringResource(Res.plurals.mp_subtitle_hosting, count, address, port, count)`.
Port numbers are formatted with `%d`. Make sure no grouping separator appears (8082, not 8.082). If a platform adds one, format the port as a string (`%2$s` with `port.toString()`) and record a BUG row.

---

## 7. Phase-by-phase execution plan

Commands run from `~/valdetaro/FunHouse`. Never run plain `./gradlew assemble`.
**Build check** (used below):
```
./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs compileKotlinIosSimulatorArm64
./gradlew :feature:funhouse-engine-kotlin:desktopTest
```
(If a task name is wrong, find it with `./gradlew :composeApp:tasks --all | grep -i compile`, fix it here, and log the fix.)

### Phase 0: Baseline
- [ ] 0.1 Read the documents listed in "How to use this document". Read `GengameKotlin.kt` from `start()` to `startServer()`, and all `net/` and `util/ConcurrencyHelpers.kt` files of the engine.
- [ ] 0.2 Run the build check. Record pass/fail and the test counts in the changelog. Tests that fail now are **pre-existing**: record them as BUG rows so that later phases do not get the blame.
- [ ] 0.3 Optional, but recommended: record the current behavior. Run two desktop instances (`./gradlew :composeApp:run` twice). Open Fun House multiplayer in both. Record what each terminal prints.

### Phase 1: Shared types and settings
- [ ] 1.1 Create `shared/common/src/commonMain/kotlin/models/Multiplayer.kt` (5.1).
- [ ] 1.2 Add `start(gameNickName, role)` and `registerNetworkStatusCallback` defaults to `GameInterface` (5.2). Check `BaseKotlinGame.kt` and all `GameInterface` implementers (`grep -rn ": GameInterface\|GameInterface {" --include=*.kt`).
- [ ] 1.3 Add `lastJoinAddress` and `lastJoinPort` to `Settings`.
- [ ] 1.4 Build check. Done when everything compiles and the tests pass as in 0.2.

### Phase 2: LAN address selection
- [ ] 2.1 Create `net/LanAddresses.kt` with `InterfaceAddress`, `selectLanAddresses` and the two `expect` functions (5.3).
- [ ] 2.2 Write the Android, desktop, iOS and wasm actuals.
- [ ] 2.3 Write `LanAddressSelectionTest` (section 8.1).
- [ ] 2.4 Replace `getLocalIps()` in `GengameKotlin` with `getLanIpv4Addresses()`. Delete `getLocalIps()` if nothing else uses it.
- [ ] 2.5 Build check.

### Phase 3: Socket layer
- [ ] 3.1 Change `GameSocketServer.start` (bind address, `onStartResult`) in common and in the 4 actuals (5.4). Update the one caller in `GengameKotlin` (it is changed again in Phase 4).
- [ ] 3.2 Add the client connect timeout in the 4 actuals. On web, guard `onClose` so it is called only once.
- [ ] 3.3 Build check. Then run the existing `testSaveAndRestoreMultiplayer` alone; it starts and stops a server on port 8093 twice.

### Phase 4: Protocol and engine roles
- [ ] 4.1 Add `HostInfoRequest` and `HostInfo` (5.5). Write `NetworkMessageCompatTest` (8.1).
- [ ] 4.2 Write `probeHostInfo` (`net/HostProbe.kt`).
- [ ] 4.3 Refactor `GengameKotlin` (5.6, steps 1–8). Delete the discovery block, the web prompts and the fallback to `startServer()`.
- [ ] 4.4 Write `MultiplayerHostJoinTest` (8.1).
- [ ] 4.5 Build check. Done when all old and new engine tests pass.

### Phase 5: Discovery
- [ ] 5.1 Change the `DiscoveryHelper` expect class and the 4 actuals (5.7). Android: TXT records and a serial resolve queue.
- [ ] 5.2 Desktop JmDNS actual and the `jmdns` dependency in the engine's `desktopMain`.
- [ ] 5.3 `scanSubnetForHosts` (all hits) in the 4 actuals; delete `scanSubnetForHost` if it is no longer used.
- [ ] 5.4 `HostBrowser` (5.7).
- [ ] 5.5 Engine `startServer()` registers discovery with the handle, the bind address and the TXT records; `stopNetwork()` unregisters.
- [ ] 5.6 Build check. Then do a manual check: two desktop instances. Instance A hosts (call `start(nick, Host())` from a temporary test, or wait for Phase 6). Check with `dns-sd -B _funhouse-game._tcp` (macOS) that the service is visible.

### Phase 6: UI
- [ ] 6.1 Add the strings to all 6 `strings.xml` files (section 6). Write the translations yourself (de, es, fr, it, pt), using ASD-STE100 style in English. Write `MultiplayerStringsTest` (8.1).
- [ ] 6.2 `FunHouseTopBar`: `subtitle` parameter + previews.
- [ ] 6.3 `TextGamePlay`: `networkStatus` parameter → subtitle.
- [ ] 6.4 `MultiplayerLobbyContent.kt` with previews (light, dark, landscape; CHOOSE; JOIN while searching with 2 hosts; JOIN with no hosts and the manual section open; JOIN with a `CONNECT_FAILED` error; web variant).
- [ ] 6.5 Intent processor: state, actions, commands and flow (5.8). `MainContent.kt` wiring.
- [ ] 6.6 Build check. Then do the desktop manual checks M1–M4 (section 8.2).

### Phase 7: Documents and full verification
- [ ] 7.1 `.docs/HOW_IT_WORKS.md` section 8: replace the "Host or client" paragraph with the role-based flow, the lobby, `HostInfo`, the LAN-address rules (OD-1) and the new discovery table (desktop: JmDNS + scan).
- [x] 7.2 `FunHouse/.agents/AGENTS.md`: the link `../.docs/HOW_IT_WORKS.md` was wrong; the file is at `.docs/HOW_IT_WORKS.md`. Fixed in Rev 1.
- [ ] 7.3 `FunHouse/.agents/TODO.txt`: mark "multi-player games should prompt for host or join a game" as `[x]`.
- [ ] 7.4 Help files `funhouse.md`, `island.md`, `aegisquest.md` (in `shared/common/src/commonMain/composeResources/files/`): add a short "Playing with other players" section in ASD-STE100 style: Host / Join, same Wi‑Fi network, the subtitle shows the address, manual entry. English only (D-7), unless OQ-1 changes this.
- [ ] 7.5 Full build check, plus `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`.
- [ ] 7.6 Manual matrix (section 8.2). The agent does the desktop, simulator and emulator rows. The code owner does the rows that need real phones; record their results here.
- [ ] 7.7 Update the status header: Phase 7 done. Summarize in the changelog what was verified and what was not.

### Phase 8 (later, OD-3): iOS Bonjour
- [ ] 8.1 `iosApp/project.yml`: add `NSBonjourServices: [_funhouse-game._tcp]` to the Info.plist keys (without it, iOS 14 and later blocks browsing with error -72008). Run `xcodegen` again.
- [ ] 8.2 iOS `DiscoveryHelper` with `NSNetService` (publish, with TXT data) and `NSNetServiceBrowser` + `resolveWithTimeout`. Run the delegates on the main run loop (`dispatch_async(dispatch_get_main_queue())`).
- [ ] 8.3 Check that an iPhone can find a desktop host and an Android host, and the other way round.

---

## 8. Test plan

### 8.1 Automated tests (engine `commonTest`, run with `:feature:funhouse-engine-kotlin:desktopTest`)
Use `kotlin.test`. Class names in PascalCase, methods `testXxx`. Use a different port for each test class (8094–8099) so that tests do not collide. Restore any changed `Settings` in `try/finally`.

- **`LanAddressSelectionTest`**
  - `testMobileDataExcluded`: `rmnet0 10.12.0.5` + `wlan0 192.168.1.20` → `[192.168.1.20]`.
  - `testIosCellularExcluded`: `pdp_ip0 10.40.1.2` + `en0 192.168.0.7` → `[192.168.0.7]`.
  - `testOsWifiFlagWins`: an address with `osSaysWifiOrEthernet = true` on an unknown name comes first.
  - `testLinkLocalAndLoopbackDropped`: `169.254.x`, `127.0.0.1`, `192.0.0.4` dropped.
  - `testVirtualAdaptersDropped`: `docker0`, `vmnet8`, `utun3`, `bridge100`, `awdl0` dropped.
  - `testAndroidHotspotKept`: `ap0 192.168.43.1` kept.
  - `testEmptyInput`: → empty list.
- **`NetworkMessageCompatTest`**
  - Round-trip `HostInfoRequest` and `HostInfo`.
  - A **literal JSON string** of each existing message, as the current app sends it (copy from a log or build it with the current classes **before** you change anything), still decodes. This protects D-3.
- **`MultiplayerHostJoinTest`** (`isUnitTest = true`; `settings.playerHandle` set in `try/finally` so that no handle prompt blocks; wait with polling and a timeout, the same as `waitForOutput` in `FunHouseEngineTest`)
  - `testHostReportsHosting`: `start("funhouse", Host(8094))` → status `Hosting(_, 8094, 1)`.
  - `testHostInfoProbe`: `probeHostInfo("127.0.0.1", 8094)` → `Info` with `gameNickName == "funhouse"`.
  - `testJoinConnects`: second engine `Join("127.0.0.1", 8094)` → `Connected`; the host's status becomes `Hosting(..., 2)`.
  - `testJoinNoHostFailsWithoutHosting`: `Join("127.0.0.1", 8095)` (nothing listens) → `Failed(CONNECT_FAILED)` in less than 7 s, **and** `isHostPortAvailable("127.0.0.1", 8095)` is still false (no fallback server).
  - `testJoinWrongGame`: host `island` on 8096; join as `funhouse` → `Failed(WRONG_GAME)`.
  - `testPortInUse`: two hosts on 8097 → the second reports `Failed(PORT_IN_USE)`.
  - Stop all engines in `finally` (`stopNetwork()`).
- **`MultiplayerStringsTest`**: read the 6 `strings.xml` files (paths relative to the module, as the existing tests read game files). For every `mp_*` key: (a) it exists in all 6 files; (b) the set of `%n$x` specifiers is the same in all 6; (c) the text has no unindexed `%s` / `%d` / `%1`. For the plural, check each quantity item.
- The existing `FunHouseEngineTest` tests must pass **without changes** (AGENTS rule 0: if one breaks, assume that the new code is wrong).

### 8.2 Manual matrix
| ID | Setup | Steps | Expected |
|---|---|---|---|
| M1 | Desktop A + desktop B, same Mac or same LAN | A: Fun House → Host. B: Fun House → Join | A's subtitle: `Hosting · <LAN IP>:8082 · 1 player`, then 2 players. B's list shows A's handle; tap → `Connected to <handle> · …` |
| M2 | Desktop only | Join, with no host on the network | After about 5 s: "No games found…" and the manual section opens. Enter `127.0.0.1` / `8099` → error with Retry / Change address / Host instead; no server starts |
| M3 | Desktop A hosts Island; B opens Fun House → Join | — | A is **not** in B's list |
| M4 | M1, then close A's game | — | B's subtitle: `Disconnected from …`; B stays in the game |
| M5 | Android phone with Wi‑Fi **and** mobile data on | Host | The subtitle shows the Wi‑Fi IP (for example 192.168.x.x), not the mobile-data IP. `adb shell ss -ltn` shows the listener on the Wi‑Fi IP only (OD-1) |
| M6 | Android phone, Wi‑Fi off, mobile data on | Host | Lobby error `mp_error_no_wifi`; no server |
| M7 | Android emulator + desktop host | Emulator: Join | The list shows the desktop host (through `10.0.2.2`) |
| M8 | Web (`./devserver`) + desktop host | Join | No search; manual fields; Host disabled with an explanation; connect works |
| M9 | iOS simulator + desktop host, and the reverse | Host / Join | Works (iOS uses the scan until Phase 8). iPhone with mobile data: the subtitle shows the `en0` IP |
| M10 | Old app version (a build from `main` before this work) hosts; new app joins | Join | The old host is listed as "Unknown game" and the join works |
| M11 | All lobby states | Light, dark, landscape, phone, tablet, desktop window | Readable; no clipped text; the subtitle does not push the title off the screen |

---

## 9. Risks, gotchas and known limits

- **Strict JSON (D-3)**: never add a field to an existing `NetworkMessage` class. The polymorphic discriminator is the full class name; do not rename or move `NetworkMessage` classes.
- **Java-WebSocket bind errors** go to `onError(conn = null, …)`, not to an exception from `start()`. `onStartResult` must be called from there.
- **`isReuseAddr = true`** prevents "address in use" when a host restarts quickly (TIME_WAIT). Port-in-use detection must still work while another process really listens on the port; test `testPortInUse` checks this.
- **Binding to one IP on phones (OD-1)**: if the Wi‑Fi IP changes during a game (roaming), the server stops getting connections. This is accepted; the user starts the game again.
- **Android NSD resolve**: only one resolve at a time on older API levels; use a queue. `NsdServiceInfo.attributes` can be empty on some devices: fall back to the service name.
- **Android multicast lock** is already acquired in `NsdHelper`; keep it.
- **iOS local-network permission**: the first scan or connection shows the system prompt. While the prompt is open, the scan finds nothing; "Search again" solves this. `NSLocalNetworkUsageDescription` is already in `project.yml`.
- **iOS Personal Hotspot (OQ-2)**: `bridge100` is excluded, so an iPhone that shares its connection cannot host.
- **Subnet scan** covers only a /24 around each LAN IP. Larger networks (for example /16 corporate Wi‑Fi) need mDNS or the manual entry.
- **Threads on web** are coroutines; `HostBrowser` is a no-op on web; make sure no blocking call runs on the web UI thread.
- **Wander engine** games are not part of this work (they are not marked `multiPlayer`).

---

## 10. Living document changelog

| Date | Rev | Author / Agent | Summary of changes |
|---|---|---|---|
| 2026-12-06 | 1 | Planning agent | Plan created after the code owner approved the proposal with the recommended defaults (OD-1 to OD-4). Baseline studied: `GengameKotlin` auto host/join with a silent fallback to hosting; `getLocalIps()` includes mobile-data interfaces; Java-WebSocket bind errors are silent; desktop/iOS/web discovery are stubs. Lap Counter reference: it binds to all interfaces and shows/advertises only the Wi‑Fi IP. Also in this revision: linked this plan from `FunHouse/.agents/AGENTS.md`, fixed the wrong `../.docs/HOW_IT_WORKS.md` link there, and pointed the TODO.txt item to this plan. No code changed. |

---

## 11. Bug, blocker and issue tracker

| ID | Phase / Component | Description | Status | Workaround / Resolution |
|---|---|---|---|---|
| BUG-001 | Baseline / engine | A client that fails to join (for example, the host runs another game) starts hosting without telling the user. | Open, fixed by Phase 4 | Remove the fallback in `startClient.onClose`; report `Failed`. |
| BUG-002 | Baseline / engine | On Android and iOS, the printed host IPs and the subnet scan include mobile-data interfaces (`rmnet*`, `pdp_ip*`). | Open, fixed by Phases 2 and 4 | `getLanIpv4Addresses()`. |
| BUG-003 | Baseline / sockets | Java-WebSocket server bind errors (port in use) are only printed as a stack trace; the host player still starts. | Open, fixed by Phases 3 and 4 | `onStartResult`; player 1 starts only after the server starts. |
| BUG-004 | Baseline / web socket | `GameSocketWasm` calls `onClose` from both `onerror` and `onclose`, so it can be called twice. | Open, fixed by step 3.2 | Guard with a flag. |
| BUG-005 | Baseline / engine | NSD registers the host with `playerNickName` (often empty → "Host"), not the player handle. | Open, fixed by step 5.5 | Use `settings.playerHandle`. |
