# Multiplayer Host / Join Plan: FunHouse Engine Games (Living Document)

> **Document Status**: Living plan and technical specification
> **Target Application**: FunHouse Game Collection (`~/valdetaro/FunHouse`)
> **Games affected**: the multiplayer variants of the FunHouse engine games: *Fun House* (`funhouse`), *Island* and *Space Station Aegis* (`aegisquest`). Their single-player variants (`…single`) do not change.
> **Document Location**: `FunHouse/.agents/MULTIPLAYER_HOST_JOIN_PLAN.md`
> **Last Updated**: 2026-12-07 (Rev 20: Phase 7 done — `iOS-3` / `M9` verified by code owner (`iOS` hosting and joining confirmed); all Phase 0–7 items complete except optional `0.3` and deferred Phase 8 Bonjour.)
> **Current Phase**: Phase 7 done (Phase 8 iOS Bonjour deferred per OD-3)
> **Current Step Owner**: Code owner (ready for git review)

---

## How to use this document (read this first)

This plan has enough detail for an agent that has not seen the original conversation. It is a **living document**:

1. **Before you start**, read: the status header above, section 2 (decisions), section 10 (changelog) and section 11 (bugs). Then read `FunHouse/.agents/AGENTS.md`, `~/valdetaro/.agents/AGENTS.md` and `FunHouse/.docs/HOW_IT_WORKS.md` section 8.
2. **When you start a step**, set its checkbox to `[~]`, and update *Current Phase* and *Current Step Owner* in the header.
3. **When you finish a step**, set it to `[x]` and add one line to the changelog (section 10). Give the date, the step IDs and what you verified (the commands you ran and their results).
4. **When you find a bug, blocker or plan error**, add a `BUG-0xx` row to section 11, even if you fix it at once. If a step is blocked, mark it `[!]` and refer to the bug ID.
5. **When the design must change**, do not silently change the code. Add a row to the decision log (section 2.2), update the affected sections of this plan, and add a changelog line. If the change touches a decision that the code owner made (OD-x), ask the code owner first.
6. **Do not delete history.** Use ~~strikethrough~~ for text that is no longer correct and give the reason.
7. **Do not commit, push or stage.** The code owner reviews all changes (`../.agents/AGENTS.md`).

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
   - [7B. Missing / remaining steps (handoff checklist)](#7b-missing--remaining-steps-handoff-checklist)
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
| D-6 | 2026-12-06 | The handle prompt ("Please enter your player handle") stays in the terminal and runs before hosting or joining (except the `NO_WIFI` check on `Host`, see D-8). | Out of scope; it already works. |
| D-7 | 2026-12-06 | Help files `funhouse.md`, `island.md` and `aegisquest.md` are English-only today. Add the new "Playing with other players" section in English only. | The help files have no translations. If the code owner wants translations, that is a separate task (see OQ-1). |
| D-8 | 2026-12-06 | When `role is Host`, check `NO_WIFI` *before* the terminal handle prompt, and run `loadDatabase()` inside `startServer()` *before* `server.start(...)`. | A phone user without Wi‑Fi must not type a handle only to get `mp_error_no_wifi`; `HostInfo` and `JoinRequest` need `gameTitle`, `gameStarts` and `totalGoals` ready as soon as the server listens (`BUG-007`). |
| D-9 | 2026-12-06 | `probeHostInfo` is a `suspend fun` using `kotlinx.coroutines.withTimeoutOrNull`, and `HostBrowser`'s 5 s timer uses `kotlinx.coroutines.delay` (not `gcSleep` or extra timer `gcThread`s). ~~It waits on `GcQueue.take()`.~~ (Rev 3: it waits on a `CompletableDeferred`, see D-13.) | ~~`GcQueue.take()` is `suspend`;~~ (Rev 3: wrong reason, see `BUG-014`) `gcSleep` is a no-op on `wasmJs`; on iOS each `gcThread` allocates an 8 MB `NSThread` whose `Thread.sleep` (`usleep`) ignores `interrupt()` (`BUG-010`). |
| D-10 | 2026-12-06 | `JoinRequest` reconnect lookup never matches the host's Player 1 (`index == 1`). ~~It matches only **offline remote** players (`index > 1 && online == 0 && handle == pHandle`).~~ (Rev 3: the `online == 0` test fails for players restored from a save; the match uses live connections instead, see D-15.) | Matching `index == 1` lets a client with the same handle (two desktop instances on one Mac in M1, or two engines in `MultiplayerHostJoinTest`) hijack and interrupt the host's Player 1 thread (`BUG-006`). |
| D-11 | 2026-12-06 | `FunHouseIntentProcessor` tags each game run with an incrementing `gameSessionId` and only calls `setState(TextGamePlay(...))` / `NativeTextGamePlay(...)` from background terminal or status callbacks when `state` is already `TextGamePlay` or `NativeTextGamePlay`. | Prevents late `onClose` output from overwriting `MultiplayerLobby` errors, and prevents player join/leave events from yanking the user out of `GameHelpState`, `AboutGameState` or `GameNotes` (`BUG-008`). |
| D-12 | 2026-12-06 | `HostBrowser` step 2 also probes each IP in `getLanIpv4Addresses()`. | On iOS Simulator, the host binds `<Mac LAN IP>:8082` (not `127.0.0.1`) and has no Bonjour until Phase 8; Desktop on the same Mac skips its own LAN IP in the subnet scan and would otherwise miss the simulator host in M9 (`BUG-012`). |
| D-13 | 2026-12-06 | `probeHostInfo` completes a `kotlinx.coroutines.CompletableDeferred<HostProbeResult>` from the socket callbacks (the first `complete()` wins) and waits with `withTimeoutOrNull(timeoutMs) { deferred.await() }`. It does not use `GcQueue`. | On Android and desktop, `GcQueue.take()` calls the blocking `LinkedBlockingQueue.take()`; coroutine cancellation cannot stop it, so the timeout never fires and a host that never answers hangs the probe (`BUG-014`). `await()` can be cancelled on every platform. `kotlinx-coroutines` is already on the engine classpath (the platform `gcThread`s use it). |
| D-14 | 2026-12-06 | `InterfaceAddress` and `selectLanAddresses` go in `net/LanAddresses.kt`. The two `expect` functions (`getLanIpv4Addresses`, `bindServerToLanAddressOnly`) go in the common `ENGINE/commonMain/kotlin/util/ConcurrencyHelpers.kt` (package `com.funhouse.feature.funhouseenginekotlin.util`), next to `getLocalIps()`, which they replace. | An `actual` must be in the same package as its `expect`. Rev 2 put the `expect`s in package `…net` and the `actual`s in the platform `util/ConcurrencyHelpers.kt` files (package `…util`), which does not compile (`BUG-015`). |
| D-15 | 2026-12-06 | A remote player counts as online only while it has a live connection (`clientSessions`). (a) `JoinRequest` reconnect lookup: `players.values.find { it.index > 1 && !clientSessions.containsKey(it.index) && it.handle == pHandle }`. (b) `onlineCount() = 1 + clientSessions.size` (the host plus the live connections). (c) After `restoreGame()` restores a multiplayer game on the host, ~~set `online = 0` on every restored player with `index > 1` that has no live connection, and keep (do not overwrite) the players that already have one.~~ (Rev 4, D-25: set `online = if (clientSessions.containsKey(it.index)) 1 else 0` on every restored player with `index > 1`, and keep a pre-restore connected player only when `state.players` has no entry at its index.) | Saved games store remote players with `online = 1` (the tracked `funhouse_multi.sav.json` has `Player2 online=1`). After a restore, the Rev 2 match (`online == 0`) never finds them: a returning player gets a second entry at a new start position, and `onlineCount()` and the `PLAYERS` command count players who are not there. `restoreGame` also calls `players.clear()`, which drops a client that joined before Player 1 restored (`BUG-017`). (Rev 4: `autoRestore` now runs before `server.start`, and manual `restore` must not overwrite restored progress with pre-restore state, `BUG-027`.) This changes only network state (who is online); it does not change game rules. |
| D-16 | 2026-12-06 | Tests that open sockets, use `runBlocking` or read files with `java.io` (`MultiplayerHostJoinTest`, `MultiplayerStringsTest`) go in the engine's `src/desktopTest/kotlin/...`. Pure tests (`LanAddressSelectionTest`, `NetworkMessageCompatTest`) stay in `src/commonTest/kotlin/...`. `MultiplayerHostJoinTest` sets `currentSettings.autoSave = false` and `currentSettings.autoRestore = false` (restored in `finally`). | `runBlocking` and `java.*` do not exist on `wasmJs`. With the default `autoRestore = true`, a second test run restores the save file that the first run wrote in `build/testfiles`, so results depend on earlier runs (`BUG-018`). |
| D-17 | 2026-12-06 | The manual address and port text lives in the composable (`rememberSaveable`, first value from `MultiplayerLobby.manualAddress` / `manualPort`). `MpManualConnect(address: String, port: String)` carries the values; there is no `MpManualAddressChanged` action. `MultiplayerLobby` gets `addressError: Boolean` and `portError: Boolean`. The processor keeps `lastJoinWasManual: Boolean`. | Circum's `setState` pushes every state onto its state stack, so one state per keystroke grows the stack. Rev 2 used `manualEntryWasUsed` but never defined it, and had no field for the validation errors (`BUG-020`). |
| D-18 | 2026-12-06 | To remember the last join address: set `currentSettings.lastJoinAddress` and `currentSettings.lastJoinPort`, call `currentSettings.save()`, and copy the two values into the processor's `settings` **without** calling `settings.save()`. The lobby reads its first values from `currentSettings`. | The processor's `settings` and the global `currentSettings` can be different objects (`ToggleVoice` copies each). The engine writes the player handle only into `currentSettings`, so `settings.save()` would write an old handle to disk and make `currentSettings` point to it (`BUG-021`). |
| D-19 | 2026-12-06 | All terminal text from the engine goes through `sendIntentCommand(TerminalTextReceived(sid, text))`. The `printDelay` pause stays in the callback, on the engine's thread, before `sendIntentCommand`. This replaces the Rev 2 option "or guard it identically". | Circum's `sendIntentCommand` runs `onIntentCommand` on `Dispatchers.Main`, and its state stack is an unsynchronized `ArrayDeque`. One route through the main thread removes today's race between background `setState` calls and the UI (`BUG-022`). |
| D-20 | 2026-12-06 | `HostBrowser` probes `10.0.2.2:port` on every platform except web (not "on Android only"). Before it calls `probeHostInfo` for a candidate from step 2 ~~or step 3~~ (Rev 4, D-27: step 2 only; step 3 already connects via TCP), it checks the port with `isHostPortAvailable(ip, port)` (200 ms TCP). | Common code has no platform check for Android, and the current engine probes `10.0.2.2` on every platform. The TCP check is cheaper than a WebSocket probe (`BUG-023`, `BUG-031`). |
| D-21 | 2026-12-06 | `HostInfo` gets `hostId: String` (a new random ID each time a server starts). `HostBrowser` removes duplicates by `hostId` (keep a private LAN address, not `127.0.0.1`), then by `address:port`. New code decodes every incoming `NetworkMessage` with one shared `NetJson = Json { ignoreUnknownKeys = true }`; it encodes with the default `Json`. `HostInfoRequest` and `HostInfo` are nested in `sealed class NetworkMessage`, like the existing classes. | A host on the same computer answers on `127.0.0.1` and on its LAN address, so it showed twice; `hostId` must be in `HostInfo` from the first version so that every new host can be matched. D-3 still applies to the existing classes, because peers from before this work decode them strictly. Only peers built from this work decode `HostInfo`, and they use `NetJson`, so a later version can add fields to `HostInfo` (and to other new classes) without breaking them. Old peers see no change. Nesting gives the serial name `…net.NetworkMessage.HostInfo`, the same pattern as the existing messages. |
| D-22 | 2026-12-06 | `MpHostChosen` checks `bindServerToLanAddressOnly() && getLanIpv4Addresses().isEmpty()` before it starts the engine. If true, it stays in the lobby (`CHOOSE`) with the `NO_WIFI` error. The engine keeps its own check (D-8) as a backup. | Without this, a phone without Wi‑Fi shows the game screen for a moment, then goes back to the lobby (`BUG-024`). |
| D-23 | 2026-12-06 | Manual address validation trims input, rejects empty strings, requires a strict IPv4 dotted quad (`0..255` × 4) whenever the text contains only digits and dots, and otherwise requires an RFC-1123 hostname (labels of 1–63 `[A-Za-z0-9-]` characters, not starting or ending with `-`; no `:`, `/` or spaces). The address field uses `KeyboardType.Uri` (auto-correct off, capitalization none), never `Number` or `Decimal`. `GameSocketClient.connect` catches synchronous setup errors (`URISyntaxException`, JS `SyntaxError`) and reports `onClose()` once; `GameSocketIos.connect` cancels `scope` in `finally`. | Allowing "any string with no spaces" lets `192.168.1.999` and `192.168.1.20:8082` pass validation, and `URI("ws://...")` throws uncaught before `onClose` can fire (`BUG-025`). On iOS, `KeyboardType.Number` has no `.` key and `Decimal` types `,` in `de/es/fr/it/pt` (`BUG-033`). |
| D-24 | 2026-12-06 | Reset `isClient = false` in `stopNetwork()` and at the start of `start()` before the terminal handle prompt. | The reused `GengameKotlin` object keeps `isClient = true` after a `Join` session; if a later session prompts for a handle before the role switch sets `isClient`, `sendCommand()` drops the input (`clientSocket == null`) and deadlocks `getLineForPlayer(1)` (`BUG-026`). |
| D-25 | 2026-12-06 | Run Player 1 initial setup (`activePlayerIndex.set(1)`, `if (autoRestore == 1) restoreGame(silent = true)`, else fresh start position/goal, plus syncing `players[1]?.handle = currentSettings.playerHandle` if non-empty) inside `startServer()` right after `loadDatabase()` **before** `server.start(...)`, tracked by `player1InitializedForSession` (reset in `stopNetwork()`). During host `restoreGame()`, set `online = if (clientSessions.containsKey(it.index)) 1 else 0` on restored remote players and keep a pre-restore connected entry only if `state.players` has no entry at its index. | Running `autoRestore` on `Player_1_Thread` after `server.start()` without `gcSynchronized` races early `HostInfoRequest` / `JoinRequest` and lets a stale saved `"Host"` handle overwrite `players[1].handle`. Overwriting restored entries with pre-restore live entries on manual `restore` desynchronizes `objOwner` from player state (`BUG-027`). |
| D-26 | 2026-12-06 | Share one `AtomicBoolean` across `onStart()`, `onError(conn == null)` and `catch` in `GameSocketServer.start` on Android/desktop; call `server?.stop(500)` on Android/desktop; snapshot and `clientSessions.clear()` before closing sessions in `stopNetwork()`, and guard server `onClose` broadcast/`Hosting` updates with `if (networkActive)`. | Prevents post-start server errors from emitting `Failed` and hiding the host subtitle; ensures the listening port is released before `stop()` returns on quick restarts and test port reuse; prevents async `onClose` during shutdown from overwriting `Idle` (`BUG-029`). |
| D-27 | 2026-12-06 | Null-check `bindAddress ?: getLanIpv4Addresses().firstOrNull()` before `InetAddress.getByName`, and serialize desktop JmDNS start/stop on a single-thread executor with an active flag; unregister any active NSD service at the top of `NsdHelper.registerService` and advance its resolve queue on `onResolveFailed` and `catch` too; run `HostBrowser` blocking scans on **one** `gcThread` and `delay(5_000)` / `probeHostInfo` on **one** `CoroutineScope(SupervisorJob() + Dispatchers.Default)`; merge late mDNS `hostHandle`/`gameNickName` into `NoAnswer` entries and keep at most one entry per non-null `hostId`. | `InetAddress.getByName(null)` returns `127.0.0.1`; unserialized JmDNS start/stop and NSD re-registration leak sockets/services (`BUG-030`); extra `gcThread`s allocate 8 MB `NSThread`s on iOS, TCP scans beat mDNS on older hosts, and multi-homed hosts can answer on two private IPs with one `hostId` (`BUG-031`). |
| D-28 | 2026-12-06 | `startTextGame` supports both `composableTextGame` (`TextGamePlay`) and `else` (`NativeTextGamePlay`, used by all 4 Wander games); terminal callback catches `InterruptedException` around `Thread.sleep` and re-interrupts the thread; `MpManualEntryOpened`, `MpSearchAgain` and `JOIN → CHOOSE` cleanup are explicitly specified; `MultiplayerLobbyContent` passes `customNav = NavigationSuiteType.None` to `GcAdaptiveScaffold`, wraps cards in `verticalScroll` + `imePadding()`, and imports `androidx.compose.ui.tooling.preview.{Preview, PreviewLightDark}`; `FunHouseTopBar` subtitle uses `12.sp` on compact widths and up to 2 lines in portrait; Compose `strings.xml` files never use `\'` (use `’` or `&#x27;`). | Fixes Wander regression, `BaseKotlinGame.myPrintf` swallowing thread interrupts (`BUG-032`), empty 80 dp scaffold bar/rail, landscape clipping, portrait phone subtitle truncation (`BUG-033`), and literal `\'` backslashes in Compose Multiplatform resources (`BUG-034`). |

### 2.3 Open questions for the code owner

| ID | Question | Default if there is no answer |
|---|---|---|
| OQ-1 | Should the game help files (`funhouse.md`, `island.md`, `aegisquest.md`) get translations? | No (D-7). |
| OQ-2 | When an iPhone shares its connection (Personal Hotspot), its address is on `bridge100` (usually `172.20.10.1`). Lap Counter excludes `bridge*`. Should an iPhone hotspot be allowed to host? | No: exclude `bridge*`, the same as Lap Counter. The iPhone shows "connect to Wi‑Fi". Android hotspots (`ap0`, `swlan0`) are allowed. |

---

## 3. Current behavior (baseline)

All file paths are relative to `~/valdetaro/FunHouse`. `ENGINE` = `../feature/funhouse-engine-kotlin/src`.

### 3.1 Start of a game
- `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`, `FunHouseAction.GameStartClicked` (about line 177). The multiplayer games have `composableTextGame = true` and `gameClass = GengameKotlin()` (definitions in `ENGINE/commonMain/kotlin/utils/Utils.kt`: `defaultFunhouseGame`, island, aegis). The processor calls `engine.registerTerminalCallback { updateState(it) }`, then `engine.start(currentGame.nickName, currentGame.multiPlayer)`, then `setState(FunHouseState.TextGamePlay(...))`.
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
- Android: `~/valdetaro/LapCounter/LapCounter/common/src/androidMain/kotlin/com/valdetaro/common/viewmodel/AppViewModelAndroid.kt` → `getLocalIpAddress()`. It first asks `ConnectivityManager` for the networks with `TRANSPORT_WIFI` or `TRANSPORT_ETHERNET` and takes their IPv4 `linkAddresses` (private ranges first). Note: `LapCounter/LapCounter/common/src/main/AndroidManifest.xml` declares `android.permission.ACCESS_NETWORK_STATE` for `ConnectivityManager`, and wraps the query in `try/catch`. Fallback: `NetworkInterface` scan with `isExcludedInterface()` / `isPreferredInterface()` scoring. The same code is in `~/valdetaro/LapCounter/RaceDirector/server/src/androidMain/kotlin/com/gepettoracedirector/util/ServerNetworkUtils.android.kt`.
- iOS: `.../common/src/iosMain/kotlin/com/valdetaro/common/viewmodel/AppViewModelIos.kt` → `getLocalIpAddress()`: `getifaddrs`, excludes `lo`, `utun`, `pdp_ip`, `awdl`, `llw`; prefers `en0`, then `en*`, then private ranges.
- Desktop: ~~`.../broadcast-producer/src/desktopMain/.../DesktopBroadcaster.kt`~~ (Rev 2: exact paths) `~/valdetaro/LapCounter/LapCounter/broadcast-producer/src/desktopMain/kotlin/com/valdetaro/gepettoslotcarlapcounter/viewmodel/DesktopBroadcaster.kt` → `getLocalInetAddress()` (excludes `bridge`, `vmnet`, `vmenet`, `vboxnet`, `vnic`, `utun`, `awdl`, `llw`, `gif`, `stf`, and creates `JmDNS.create(localAddress)`), and `~/valdetaro/LapCounter/RaceDirector/composeApp/src/desktopMain/kotlin/com/gepettoracedirector/platform/ServerDiscovery.desktop.kt` → `getLocalPhysicalAddress()` (also filters Windows virtual/VPN adapters via `iface.displayName`: `virtual`, `vethernet`, `hyper-v`, `vmware`, `vbox`, `docker`, `wsl`, `hamachi`, `tailscale`, `wireguard`, `bluetooth`, `teredo`, `isatap`).
- Lap Counter **binds to all interfaces** and uses the selected address only for display and mDNS.

### 3.5 Other facts this plan depends on (Rev 3)
- **One engine per game.** `Utils.kt` creates `gameClass = GengameKotlin()` once in each `Game` definition, and the processor uses `currentGame.gameClass ?: gameLibrary`. The same engine object runs every session of that game, so fields such as `isClient`, `role` and `networkStatus` carry over from one session to the next unless the code sets them.
- **`isClient`** decides where `sendCommand()` puts the user's input: over the socket (`true`) or into the local Player 1 queue (`false`). `start()` sets it in both branches today (`GengameKotlin.kt` about line 470).
- **`Settings.restore()` is called 3 times in `GengameKotlin`:** `startClient` (about line 528), `startServer` (about line 608) and `loadDatabase` (about line 808). Each call replaces the global `currentSettings` with the file contents, or with defaults if there is no file (the unit tests have no file).
- **Saved multiplayer games keep remote players with `online = 1`.** `saveGame()` writes `players.values`, and `restoreGame()` calls `players.clear()` and puts the saved players back (about line 2039).
- **`GcQueue.take()` blocks the thread on Android and desktop** (`LinkedBlockingQueue.take()`). On iOS and web it uses a `Channel`, which can be cancelled.
- **Circum** (`CircumIntentProcessor`): `sendIntentCommand` runs `onIntentCommand` on `Dispatchers.Main`; `setState` pushes onto an unsynchronized `ArrayDeque`; `peekStateStack()` is public.
- **Settings objects.** `FunHouseIntentProcessor.settings` starts as the same object as `currentSettings`, but `ToggleVoice` makes a separate copy of each.
- **Android permissions.** The merged manifest already has `ACCESS_NETWORK_STATE` (a library adds it). The app targets SDK 37; `FunHouseActivity` asks at start for `ACCESS_LOCAL_NETWORK` (needed from Android 17), `NEARBY_WIFI_DEVICES` and location.
- **Web guard.** The Multiplayer category is shown on web only when `isLocalWebSocketSupported` is true (the page is served over `http:`, or the browser allows `ws://` from `https:`), see `HOW_IT_WORKS.md` section 8. This work must keep that guard.
- **Help files.** `funhouse.md`, `island.md` and `aegisquest.md` are each used by both the single-player and the multi-player version of the game.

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
- Scaffold / container (Rev 4, D-28 / `BUG-033`): pass `customNav = NavigationSuiteType.None` to `GcAdaptiveScaffold` (leaving `customNav = null` with empty `gcNavButtons` still draws an empty 80 dp bar or rail), and wrap the centered card container in `verticalScroll(rememberScrollState()).imePadding()` so buttons are never clipped in landscape or above the soft keyboard.
- Card (centered, max width 480 dp, `sysBackgroundColor()`/`sysForegroundColor()`):
  - Text `mp_lobby_question`.
  - Button **Host a new game** (`mp_host_button`) with the line `mp_host_desc` under it.
  - Button **Join a game** (`mp_join_button`) with the line `mp_join_desc` under it.
  - Text `mp_hint_same_network`.
  - If there is an error (section 4.6), an error text at the top of the card in `MaterialTheme.colorScheme.error`.
- **Web**: Host button disabled; under it show `mp_host_web_unavailable`. (Rev 3) Keep the existing guard: on web, the Multiplayer category is shown only when `isLocalWebSocketSupported` is true (section 3.5). Do not remove or bypass it.

### 4.3 Lobby, step JOIN
- While searching: a small progress indicator and `mp_join_searching`.
- List of discovered hosts (updates live). Each row: host handle (or `mp_join_unknown_host` if not known), the IP address and port, and a chevron. Tap → join. Hosts whose `HostInfo` reports another game are not shown. Hosts that did not answer `HostInfoRequest` (older app versions) are shown with `mp_join_unknown_game` under the address.
- When the search ends with no hosts: `mp_join_none_found`, and the manual entry section opens by itself.
- Buttons: **Search again** (`mp_join_search_again`, shown when the search is finished) and **Enter address** (`mp_join_enter_address`, opens the manual section).
- Manual section: text field `mp_join_address_label` (prefilled with ~~`settings.lastJoinAddress`~~ `currentSettings.lastJoinAddress` (Rev 3, D-18), ~~keyboard type URI/number~~ (Rev 4, D-23 / `BUG-033`: `KeyboardType.Uri` with `autoCorrectEnabled = false` and `KeyboardCapitalization.None` — never `Number`, which has no `.` on iOS, or `Decimal`, which types `,` in `de/es/fr/it/pt`)), text field `mp_join_port_label` (prefilled with ~~`settings.lastJoinPort`~~ `currentSettings.lastJoinPort`, default 8082, `KeyboardType.Number`), button **Connect** (`mp_join_connect`). Validation: ~~IPv4 dotted quad (four numbers 0–255) or a host name with no spaces~~ (Rev 4, D-23 / `BUG-025`: trim first and reject empty text; if every character is a digit or `.`, require a strict IPv4 dotted quad of four non-empty decimal numbers `0..255` so malformed numeric IPs such as `192.168.1.999` or `192.168.1` fail instead of matching as hostnames; otherwise require an RFC-1123 hostname of `.`-separated labels of 1–63 `[A-Za-z0-9-]` characters not starting or ending with `-`, rejecting `:`, `/` and whitespace); port 1–65535. Error texts `mp_invalid_address`, `mp_invalid_port`. (Rev 3, D-17) The field text is kept in the composable; **Connect** sends `MpManualConnect(address, port)`; the processor validates and sets `addressError` / `portError` in the state; the field shows its error text under it while its flag is true.
- **Web**: there is no search. The step opens with the manual section only.
- When a join starts, save the address and port ~~to `settings.lastJoinAddress` / `lastJoinPort`~~ (Rev 3, D-18) to `currentSettings.lastJoinAddress` / `lastJoinPort`, call `currentSettings.save()`, and copy the values into the processor's `settings` without saving it.

### 4.4 In-game subtitle (permanent, under the title)
| `NetworkStatus` | Subtitle text |
|---|---|
| `Idle` (single-player) | no subtitle |
| `Hosting(addr, port, n)` | `mp_subtitle_hosting` (plural on n): "Hosting · 192.168.1.23:8082 · 2 players" |
| `Connecting(addr, port)` | `mp_subtitle_connecting`: "Connecting to 192.168.1.23:8082…" |
| `Connected(addr, port, hostLabel)` | `mp_subtitle_connected` "Connected to Luiz · 192.168.1.23:8082", or `mp_subtitle_connected_no_name` "Connected to 192.168.1.23:8082" |
| `Disconnected(addr, port)` | `mp_subtitle_disconnected`: "Disconnected from 192.168.1.23:8082" |
| `Failed(...)` | not shown in the game: the processor goes back to the lobby (section 4.6) |

Style: ~~one line, 14 sp,~~ (Rev 4, D-28 / `BUG-033`: on a 360 dp portrait phone, 14 sp on 1 line fits ~33 characters and clips `:8082 · N players` off 42–48-character localized subtitles; use `12.sp` on compact widths and `14.sp` otherwise, with `maxLines = if (isSystemInLandscape()) 1 else 2`) ellipsis at the end, the same `foregroundColor` as the title, centered under the title. It must be readable on games with a background bitmap, in light and dark mode, and in landscape. Note: *Space Station Aegis* has an embedded `\n` in `game.title` (`"Space Station Aegis\nMulti Player"`); when `subtitle != null` in landscape (or compact height), `FunHouseTopBar` collapses `\n` to `" "` and limits the title to 1 line with ellipsis so a 3-line header does not crowd the terminal.

### 4.5 Host-side rules
- Phone (Android/iOS): the IP is the first address from `getLanIpv4Addresses()` (section 5.3). If the list is empty → `Failed(NO_WIFI)` immediately (checked before the terminal handle prompt, D-8). The server binds to that address only (OD-1). (Rev 3, D-22) The processor makes the same check in `MpHostChosen` before it starts the engine, so the lobby shows `mp_error_no_wifi` without opening the game screen first.
- Desktop: the server binds to all interfaces. The subtitle shows the first LAN address, or `127.0.0.1` if there is none.
- Port: `networkPort` (8082). If the port is in use → `Failed(PORT_IN_USE)`.
- `loadDatabase()` (and, in Rev 4 / D-25, Player 1 initial setup / `autoRestore`) runs before `server.start(...)` so `gameTitle`, `gameStarts`, `totalGoals` and restored `players` are ready as soon as the server listens (D-8, `BUG-007`, `BUG-027`). Player 1's game loop starts only after the server reports that it started.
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

### 5.1 New shared types: `../shared/common/src/commonMain/kotlin/models/Multiplayer.kt`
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

### 5.2 `GameInterface` (`../shared/common/src/commonMain/kotlin/jni/GameInterface.kt`)
Add, with defaults so that no other game changes:
```kotlin
fun start(gameNickName: String, role: MultiplayerRole) {
    start(gameNickName, role !is MultiplayerRole.SinglePlayer)
}
fun registerNetworkStatusCallback(callback: ((NetworkStatus) -> Unit)?) {}
```
Check `jni/BaseKotlinGame.kt`: it overrides `start(gameNickName, isMultiplayer)`. Make sure the new default does not cause an ambiguous call or a loop.

`Settings` (`../shared/common/src/commonMain/kotlin/models/Settings.kt`): add `var lastJoinAddress: String = ""` and `var lastJoinPort: Int = DEFAULT_GAME_PORT`. Defaults are needed so that old `settingsSaved.json` files still load.

### 5.3 LAN (Wi‑Fi/Ethernet) address selection
New common file `ENGINE/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/LanAddresses.kt`:
```kotlin
data class InterfaceAddress(
    val interfaceName: String,
    val ipv4: String,
    val osSaysWifiOrEthernet: Boolean = false,
    val displayName: String = ""
)

/** Pure, unit-tested. Returns usable IPv4 addresses, best first, without mobile-data, VPN, virtual or link-local addresses. */
fun selectLanAddresses(candidates: List<InterfaceAddress>): List<String>
```
~~The two `expect` functions below were in `net/LanAddresses.kt`.~~ (Rev 3, D-14 / `BUG-015`: an `actual` must be in the same package as its `expect`.) Declare them in the common `ENGINE/commonMain/kotlin/util/ConcurrencyHelpers.kt` (package `com.funhouse.feature.funhouseenginekotlin.util`), next to `getLocalIps()`:
```kotlin
expect fun getLanIpv4Addresses(): List<String>      // collects candidates per platform, then calls selectLanAddresses
expect fun bindServerToLanAddressOnly(): Boolean     // android/ios: true; desktop/wasm: false (OD-1)
```
`selectLanAddresses` rules (combine the Lap Counter lists, section 3.4):
- Drop the address if it starts with `127.`, `169.254.`, `192.0.0.`, or is `0.0.0.0`.
- Drop the interface (case-insensitive) if `interfaceName` starts with: `lo`, `rmnet`, `ccmni`, `pdp`, `wwan`, `radio`, `clat`, `v4-`, `dummy`, `docker`, `vbox`, `vmnet`, `vmenet`, `vnic`, `bridge`, `tun`, `utun`, `tap`, `p2p`, `aware`, `awdl`, `llw`, `bond`, `sit`, `ip6tnl`, `gif`, `stf`; or if `"$interfaceName $displayName"` contains `vpn`, `cellular`, `virtual`, `vethernet`, `hyper-v`, `vmware`, `vbox`, `docker`, `wsl`, `tailscale`, `wireguard`, `hamachi`, `bluetooth`, `teredo`, `isatap`, `npcap`, or `loopback` (Windows JDK `iface.name` is generic like `eth2` on Hyper-V/WSL while `iface.displayName` identifies the virtual adapter — `BUG-011`). Exception: an address with `osSaysWifiOrEthernet = true` is never dropped by name.
- Score: `osSaysWifiOrEthernet` +200; name `en0` +100; name starts with `wlan`, `wifi`, `wl`, `swlan`, `ap`, `eth`, `en` +80; private range (`10.`, `192.168.`, `172.16–31.`) +50; `192.168.` +10. Sort by score (highest first), then keep the original order. Remove duplicates.

Platform `getLanIpv4Addresses()` and `bindServerToLanAddressOnly()` actuals (put them in the existing `util/ConcurrencyHelpers.kt` of each platform, next to `getLocalIps()`; same package as the `expect`s, D-14):
- **Android**: First add `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>` to `../composeApp/src/androidMain/AndroidManifest.xml` ~~(missing today; `ConnectivityManager` throws `SecurityException` without it — `BUG-009`)~~ (Rev 3 correction: the merged manifest already gets this permission from a library, so `ConnectivityManager` works today; declare it explicitly so the app does not depend on that library, `BUG-009`). (a) In a `try / catch (_: Throwable)` block, get `ConnectivityManager` from `(AppData.applicationContext as? Context) ?: (club.gepetto.utils.GcAppInfo.application_Context as? Context)`: for each network with `TRANSPORT_WIFI` or `TRANSPORT_ETHERNET`, add each IPv4 link address with `osSaysWifiOrEthernet = true` and `interfaceName = linkProperties.interfaceName.orEmpty()`. (b) Add every IPv4 from `NetworkInterface` (up, not loopback, not virtual) with `osSaysWifiOrEthernet = false` and `displayName = iface.displayName.orEmpty()`. This finds hotspot interfaces (`ap0`, `swlan0`) and serves as the fallback if `ConnectivityManager` fails. Then `selectLanAddresses`.
- **Desktop**: `NetworkInterface` scan (up, not loopback, not virtual), `osSaysWifiOrEthernet = false`, `displayName = iface.displayName.orEmpty()`.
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
  - Server: `InetSocketAddress(bindAddress, port)` or `InetSocketAddress(port)`; set `isReuseAddr = true`. ~~In `onStart()` call `onStartResult(null)`. In `onError(conn, ex)`: if `conn == null` (server-level error, which includes bind errors), call `onStartResult(ex?.message ?: "error")` once (use a flag so that it is called only once).~~ (Rev 4, D-26 / `BUG-029`) Share a single `AtomicBoolean(false)` across `onStart()`, `onError(conn == null, ex)` and a `try / catch` around `InetSocketAddress(...)` + `server.start()`, so `onStartResult` is called at most once total (`null` on start, or `ex?.message ?: "error"` on startup/bind failure; post-start server errors must never emit `Failed` and clear the host subtitle). In `stop()`, call `try { server?.stop(500) } catch (_: Exception) {} finally { server = null }` (`stop()` with no timeout calls `stop(0)` and returns before the selector thread releases the listening socket, which causes `BindException` on quick restarts and test port reuse).
  - Client: use the constructor `WebSocketClient(uri, Draft_6455(), null, CONNECT_TIMEOUT_MS)` so that an IP that does not answer fails in 5 s. Replace `ex?.printStackTrace()` with `GcLog.e`. (Rev 4, D-23 / `BUG-025`) Wrap `URI("ws://$host:$port/game")` and `client?.connect()` in `try / catch (t: Throwable)`: on synchronous failure, log with `GcLog.e` and call `onClose()` once (share an `AtomicBoolean` with `WebSocketClient.onClose`).
- **iOS (Ktor)**: configure `embeddedServer(ServerCIO, configure = { reuseAddress = true; connector { host = bindAddress ?: "0.0.0.0"; this.port = port } })` (import `io.ktor.server.engine.connector`; matching Lap Counter's `IosBroadcaster.kt` so quick host restarts do not fail with `EADDRINUSE` during `TIME_WAIT`). Wrap `engine.start(wait = false)` and `runBlocking { engine.engine.resolvedConnectors() }` in `try`; success → `onStartResult(null)`; exception → `onStartResult(e.message ?: "bind error")` (and stop/null the failed engine). Client: configure Ktor CIO `HttpClient(ClientCIO) { engine { endpoint { connectTimeout = CONNECT_TIMEOUT_MS.toLong(); connectAttempts = 1 } }; install(ClientWebSockets) { pingIntervalMillis = 10_000 } }` — do **not** wrap the whole `httpClient.webSocket { ... }` session block in `withTimeout`, or active games will disconnect after 5 s. (Rev 4, D-23 / `BUG-025`) Also call `scope.cancel()` inside `connect`'s `finally` block so a failed or closed connection does not leak its `SupervisorJob` when `close()` was not called explicitly.
- **Web**: server `start` → `onStartResult("not supported")`. Client: (Rev 4, D-23 / `BUG-025`) wrap `WebSocket("ws://$host:$port/game")` in `try / catch (t: Throwable)` and call the guarded `onClose` on synchronous `SyntaxError`; `window.setTimeout(CONNECT_TIMEOUT_MS)`; if the socket is not open by then, `close()` it; `onClose` must be called only once (`onerror` and `onclose` both fire today, which calls `onClose` twice — guard it with a flag).

### 5.5 Protocol additions (`net/NetworkMessage.kt`) (do not change the existing classes, D-3)
(Rev 3, D-21) Put both classes **inside** `sealed class NetworkMessage { ... }`, like the existing messages, so their serial names are `com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.HostInfoRequest` / `….NetworkMessage.HostInfo`. Rev 3 adds `hostId` to `HostInfo`, so that every new host can be matched when it answers on two addresses.
```kotlin
// inside sealed class NetworkMessage
@Serializable data object HostInfoRequest : NetworkMessage()
@Serializable data class HostInfo(
    val protocolVersion: Int = 1,
    val hostId: String,          // Rev 3: new random ID each time a server starts (D-21)
    val gameNickName: String,
    val gameTitle: String,
    val hostHandle: String,
    val playerCount: Int
) : NetworkMessage()

// net/NetworkMessage.kt, top level (Rev 3, D-21): used by new code to DECODE every incoming message.
// Encode with the default Json, as today, so old peers see no change.
val NetJson = Json { ignoreUnknownKeys = true }
```
- (Rev 3, D-21) Replace each `Json.decodeFromString<NetworkMessage>(...)` in `GengameKotlin` (client `onMessage` and server `onMessage`) and in `HostProbe` with `NetJson.decodeFromString<NetworkMessage>(...)`. Keep `Json.encodeToString<NetworkMessage>(...)` for sending. An unknown message class still throws; the existing `try/catch` blocks log it and ignore it.
- Server: on `HostInfoRequest`, reply with `HostInfo` (`hostId` = the ID created in `startServer()`; `hostHandle` = `players[1]?.handle?.ifEmpty { null } ?: currentSettings.playerHandle.ifEmpty { "Host" }` so `newhandle` changes are reflected; `gameTitle` = loaded `gameTitle`; `playerCount` = `onlineCount()`), then `closeSession`. Do not create a player.
- New common helper in `net/HostProbe.kt`: ~~`fun probeHostInfo(address: String, port: Int, timeoutMs: Long = 1_500): HostProbeResult` (blocking; call it from a `gcThread`)~~ `suspend fun probeHostInfo(address: String, port: Int, timeoutMs: Long = 1_500): HostProbeResult` (Rev 2, D-9 / `BUG-010`: ~~`GcQueue.take()` is `suspend`,~~ `gcSleep` is a no-op on Web, and iOS `gcThread` allocates an 8 MB `NSThread`). It connects with `GameSocketClient` and sends `HostInfoRequest` in `onOpen`. ~~It pushes the outcome into a `GcQueue`, and awaits it with `kotlinx.coroutines.withTimeoutOrNull(timeoutMs) { queue.take() }`, closing the socket in `finally`.~~ (Rev 3, D-13 / `BUG-014`: on Android and desktop `GcQueue.take()` blocks the thread, so the timeout never fires.) It keeps `var opened = false` (set in `onOpen`) and a `CompletableDeferred<HostProbeResult>`; `onMessage` completes it with `Info(...)` when it decodes a `HostInfo`; `onClose` completes it with `NoAnswer` if `opened`, else `Unreachable`; only the first `complete()` counts. It waits with `withTimeoutOrNull(timeoutMs) { deferred.await() } ?: if (opened) NoAnswer else Unreachable`, and closes the socket in `finally`. Results: `Info(HostInfo)`, `NoAnswer` (the socket opened — `onOpen` fired — but the timeout elapsed or `onClose` arrived without `HostInfo`, e.g. an older FunHouse host), `Unreachable` (`onClose` or timeout before `onOpen` ever fired, e.g. closed port or non-WebSocket HTTP server).
- **Android R8 / ProGuard (`../composeApp/proguard-rules.pro`)**: add `-keep class com.funhouse.feature.funhouseenginekotlin.net.** { *; }`. `composeApp` sets `isMinifyEnabled = true` in `release`, and `proguard-rules.pro` currently does not keep `com.funhouse.feature.funhouseenginekotlin.net.**`~~; minifying `NetworkMessage` subclass names would break the full-class-name JSON discriminator (`D-3`, `BUG-013`)~~. (Rev 3 correction, `BUG-013`: the serialization plugin writes each serial name as a string constant at build time, so R8 renaming classes does not change the `"type"` value. Keep the rule as cheap protection against R8 removing generated serializers, and check a release build with manual test M12.)
- A JSON compatibility test is required (section 8).

### 5.6 Engine changes (`ENGINE/commonMain/kotlin/jni/GengameKotlin.kt`)
1. Fields: `private var role: MultiplayerRole = MultiplayerRole.SinglePlayer`, `private var networkStatus: NetworkStatus = NetworkStatus.Idle`, `private var statusCallback: ((NetworkStatus) -> Unit)? = null`, `private var databaseLoadedForSession = false`, (Rev 4, D-25) `private var player1InitializedForSession = false`, (Rev 3, D-21) `private var hostId: String = ""`, and a `setStatus(s)` helper that saves the status, calls the callback and writes a `GcLog.d` line.
2. `override fun registerNetworkStatusCallback(cb)`: save it; if not null, call it at once with the current status.
3. `override fun start(gameNickName, role)`: save the role, set `isMultiplayer = role !is SinglePlayer`, then the existing `start(gameNickName)`. `start(nick, isMultiplayer)` maps `true → Host(networkPort)`, `false → SinglePlayer` (D-5). `start(nick)` alone uses the saved role. (Rev 4, D-24 / `BUG-026`) At the top of `start(gameNickName)` (and inside `stopNetwork()`), reset `isClient = false` so `sendCommand()` always feeds `playerInputQueues[1]` during the terminal handle prompt even if the previous session was a `Join`.
4. In `GameNetworkInitThread`:
   - **Before** the terminal handle prompt (D-8): if `role is MultiplayerRole.Host && bindServerToLanAddressOnly() && getLanIpv4Addresses().isEmpty()`, print `No Wi-Fi network. Cannot host.` and `setStatus(Failed(NO_WIFI))`, and `return@gcThread`.
   - After the handle block: `when (val r = role)` → `SinglePlayer`: as now (`isClient = false`). `Host`: `isClient = false; networkPort = r.port; startServer()`. `Join`: `isClient = true; startClient(r.address, r.port, r.hostLabel)`. (Rev 3, `BUG-019`: set `isClient` in every branch, after the handle prompt, as the current code does. `sendCommand()` uses it to send input over the socket; without it a client's commands go into its own local queue. The engine object is reused between sessions (section 3.5), so a value left from an earlier session must not carry over.) **Delete** the whole discovery block and the web IP/port terminal prompts (they move to the lobby).
5. `startClient(address, port, hostLabel)`:
   - Read `com.funhouse.shared.common.models.currentSettings` instead of calling `Settings.restore()` (which overwrites in-memory `currentSettings` in unit tests when `settingsSaved.json` does not exist).
   - `setStatus(Connecting(address, port))`.
   - On `JoinResponse(success = true)` → `setStatus(Connected(address, port, hostLabel))`.
   - On `JoinResponse(success = false)` → reason `WRONG_GAME` if `errorMessage` starts with `"No server found for game"`, else `REJECTED` (detail = `errorMessage ?: ""`); ~~`setStatus(Failed(...))`~~ (Rev 4, `BUG-028`: pass `address` and `port` so `mp_error_wrong_game` and **Change address** receive them) `setStatus(Failed(reason, address, port, msg.errorMessage ?: ""))`; close the socket.
   - `onClose`: if it never joined and the status is not already `Failed` → `setStatus(Failed(CONNECT_FAILED, address, port))` (do **not** print `Disconnected from server.` when `!joinedSuccessfully` or `!networkActive`, so late terminal output cannot clobber the lobby — `BUG-008`). If `joinedSuccessfully && networkActive` → keep the terminal line `Disconnected from server.` and `setStatus(Disconnected(address, port))`. **Delete the fallback to `startServer()`.**
6. `startServer()`:
   - Read `currentSettings` instead of `Settings.restore()`.
   - `val lan = getLanIpv4Addresses()`. If `bindServerToLanAddressOnly() && lan.isEmpty()` → print `No Wi-Fi network. Cannot host.` and `setStatus(Failed(NO_WIFI))`; return.
   - Call `loadDatabase()` and set `databaseLoadedForSession = true` **before** `server.start(...)` so `gameTitle`, `gameStarts` and `totalGoals` are initialized before any `HostInfoRequest` or `JoinRequest` can arrive (D-8, `BUG-007`). In `runGameForPlayer(1)`, only call `loadDatabase()` if `!databaseLoadedForSession` (reset `databaseLoadedForSession = false` in `stopNetwork()`).
   - (Rev 4, D-25 / `BUG-027`) Immediately after `loadDatabase()` — still **before** `server.start(...)` — initialize Player 1 under `gcSynchronized(this)`: call `activePlayerIndex.set(1)`, run `var restored = false; if (autoRestore == 1) restored = restoreGame(silent = true)`, if `!restored` initialize Player 1's fresh start position/goal/counters (the block currently in `runGameForPlayer(1)` lines 847–860), if `currentSettings.playerHandle.isNotEmpty()` set `players[1]?.handle = currentSettings.playerHandle` (so a stale `"Host"` handle from an old save does not mismatch discovery/`HostInfo`), and set `player1InitializedForSession = true`. In `runGameForPlayer(1)`, skip the `loadDatabase` + `autoRestore` + fresh-init block when `player1InitializedForSession` is true. Single-player still runs that block in `runGameForPlayer(1)` as today.
   - (Rev 3, `BUG-016`) In `loadDatabase()`, replace `val settings = Settings.restore()` (about line 808) with `com.funhouse.shared.common.models.currentSettings` for `autoSave` / `autoRestore`. Because `loadDatabase()` now runs in `startServer()`, the old call would replace `currentSettings` before any client joins; in `MultiplayerHostJoinTest` it would reset `playerHandle = "Tester"` to `""`, so `testJoinConnects` would not test the same-handle case. After this change `GengameKotlin` has no `Settings.restore()` call left (`grep -n "Settings.restore" GengameKotlin.kt` must return nothing).
   - (Rev 3, D-21) Set `hostId` to a new random ID (for example 16 hex characters from `kotlin.random.Random`) before `server.start(...)`.
   - `bindAddress = if (bindServerToLanAddressOnly()) lan.first() else null`; `displayAddress = lan.firstOrNull() ?: "127.0.0.1"`.
   - `server.start(bindAddress, networkPort, onStartResult = { err -> ... })`:
     - `err == null` → print `Hosting game at <displayAddress> port <port>`; if `!isUnitTest`, register discovery (5.7) with `currentSettings.playerHandle.ifEmpty { "Host" }` (not `playerNickName`) and `bindAddress ?: lan.firstOrNull()` (skipping discovery when `isUnitTest == true` avoids real `JmDNS` multicast traffic and 1–2 s delays in unit tests); Ensure Player 1 exists in `players[1]` before computing `onlineCount()`, `setStatus(Hosting(displayAddress, networkPort, onlineCount()))`; **start the player 1 thread here** (move it from the end of `startServer()`). Also, if Player 1 changes handle via `newhandle` while hosting (`playerIndex == 1 && isMultiplayer && !isClient && !isUnitTest`, Rev 4 `BUG-030`), re-register discovery with the new handle.
     - `err != null` → reason `PORT_IN_USE` if `err` contains "in use" or "EADDRINUSE" (case-insensitive), else `SERVER_START_FAILED`; `setStatus(Failed(reason, displayAddress, networkPort, err))`.
   - **Fix `JoinRequest` reconnect lookup (`D-10`, `BUG-006`)**: change `players.values.find { it.handle == pHandle }?.index ?: -1` to ~~`players.values.find { it.index > 1 && it.online == 0 && it.handle == pHandle }?.index ?: -1`~~ (Rev 3, D-15 / `BUG-017`: players restored from a save keep `online = 1`, so they never matched) `players.values.find { it.index > 1 && !clientSessions.containsKey(it.index) && it.handle == pHandle }?.index ?: -1`. Player 1 (`index == 1`) is always the local host player and must never be matched or interrupted by a remote client with the same handle. A remote player that still has a live connection is not matched either: a second client with the same handle gets a new index.
   - After each successful `JoinRequest` and in `onClose` of a session (Rev 4, D-26 / `BUG-029`: in `onClose`, guard both `broadcastToRoom` and `setStatus` with `if (networkActive)`) → `setStatus(Hosting(..., onlineCount()))`, where `onlineCount()` = ~~`maxOf(1, players.values.count { it.use == 1 && it.online == 1 })`~~ (Rev 3, D-15) `1 + clientSessions.size` while hosting (the host plus the live connections).
   - (Rev 3, D-15 / `BUG-017`; Rev 4, D-25 / `BUG-027`) **Restore on the host.** In `restoreGame()`, JSON path, when `isMultiplayer && !isClient`: before `players.clear()`, copy the entries whose index is in `clientSessions` (players connected now); after the saved players are put back, ~~set `online = 0` on every restored player with `index > 1` that is not in `clientSessions`, then put the copied live entries back over the restored ones~~ set `online = if (clientSessions.containsKey(it.index)) 1 else 0` on every restored player with `index > 1`, and put a copied live entry back **only if `players` does not already contain that index** (so a manual `restore` keeps the saved progress of connected players instead of overwriting it with pre-restore state). Single-player and client restores do not change. This changes only who is online, not the game rules (`../.agents/AGENTS.md`: do not change classic game behavior).
   - Handle `HostInfoRequest` (5.5).
7. `stopNetwork()`: reset `isClient = false` (Rev 4, D-24), `databaseLoadedForSession = false` and `player1InitializedForSession = false` (Rev 4, D-25); snapshot `val sessions = clientSessions.values.toList()` and call `clientSessions.clear()` **before** closing those sessions (Rev 4, D-26 / `BUG-029`, so async `onClose` cannot see a session and emit `Hosting` after `Idle`); unregister discovery and `setStatus(Idle)`. Note: when the processor stops the engine after a `Failed` status, `Idle` arrives after `Failed`. The processor detaches the callback before `stop()` and ignores stale session IDs (5.8).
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
- Service type stays `_funhouse-game._tcp` and the name stays `<gameNickName>_<hostHandle>`, so older Android apps still find new hosts. Clean the handle for the name: keep letters, digits, `-` and `_`; limit the whole name to 63 bytes. Add TXT records `game=<gameNickName>`, `handle=<hostHandle>` (original text), `v=1`, and (when `bindAddress` is non-null/IPv4) `ip=<bindAddress>`.
- **Android** (`DiscoveryHelperAndroid` and `NsdHelper`): in `DiscoveryHelperAndroid`, look up context safely via `(AppData.applicationContext as? android.content.Context) ?: (club.gepetto.utils.GcAppInfo.application_Context as? android.content.Context)` (if `null`, make `DiscoveryHelper` a no-op instead of throwing `NullPointerException`). In `NsdHelper`, (Rev 4, D-27 / `BUG-030`) call `unregisterService()` at the top of `registerService(...)` if `registrationListener != null` so `newhandle` re-registration does not leave the previous service registered, and use `serviceInfo.setAttribute(...)` for the TXT records. In discovery, resolve **all** services whose name starts with `<game>_`, **one at a time** (a queue): old Android versions return `FAILURE_ALREADY_ACTIVE (3)` if two resolves run together; (Rev 4, D-27) advance the queue in `onServiceResolved`, `onResolveFailed` **and** the `catch` around `resolveService`, and clear the queue + `resolving` flag in `stopDiscovery()`. In `onServiceResolved`, prefer an IPv4 address (`Inet4Address`) from `resolvedServiceInfo.hostAddresses` on API >= 34 (`NsdServiceInfo.host` is deprecated at `compileSdk = 37`) or `resolvedServiceInfo.host as? Inet4Address` on API < 34, falling back to TXT `attributes["ip"]`; skip link-local IPv6 (`fe80::...`), which breaks `URI("ws://$host:$port/game")` (`BUG-009`). Read `attributes["handle"]` (bytes → UTF-8); if it is missing, take the handle from the service name after `<game>_`.
- **Desktop**: new JmDNS actual. Add `implementation(libs.jmdns)` to `desktopMain` in `../feature/funhouse-engine-kotlin/build.gradle.kts` (the catalog already has `jmdns = org.jmdns:jmdns:3.6.5`). ~~`JmDNS.create(InetAddress.getByName(bindAddress ?: getLanIpv4Addresses().firstOrNull()))`, or `JmDNS.create()` if there is no address.~~ (Rev 4, D-27 / `BUG-030`: `InetAddress.getByName(null)` returns `127.0.0.1`, not `null`; check `val addr = bindAddress ?: getLanIpv4Addresses().firstOrNull()` first and call `if (addr != null) JmDNS.create(InetAddress.getByName(addr)) else JmDNS.create()`.) Register `ServiceInfo.create("_funhouse-game._tcp.local.", name, port, 0, 0, props)`. Discover with `addServiceListener` + `requestServiceInfo` on `serviceAdded`; report each non-loopback, non-link-local IPv4 in `serviceResolved` (or TXT `ip`). ~~Create and close JmDNS in a `gcThread` (it blocks for about 1 s).~~ (Rev 4, D-27 / `BUG-030`) Serialize JmDNS start and stop/close on a single-thread executor (`Executors.newSingleThreadExecutor`) with an `AtomicBoolean` active flag so `stopDiscovery()` / `unregisterService()` cannot race an in-flight `JmDNS.create()` and leak a multicast socket. Use Lap Counter's `DesktopBroadcaster.kt` and `ServerDiscovery.desktop.kt` as references (section 3.4).
- **iOS / Web**: stubs (iOS gets Bonjour in Phase 8).

**`HostBrowser`** (new common class `net/HostBrowser.kt`, used by the lobby):
```kotlin
data class DiscoveredHost(val address: String, val port: Int, val hostHandle: String?, val gameNickName: String?, val gameKnown: Boolean, val hostId: String? = null /* Rev 3, D-21 */)
class HostBrowser(private val gameNickName: String, private val port: Int = DEFAULT_GAME_PORT) {
    fun start(onHostsChanged: (List<DiscoveredHost>) -> Unit, onSearchFinished: () -> Unit)
    fun stop()
}
```
- Web (`isWebPlatform()`): call `onSearchFinished()` at once and do nothing else.
- Otherwise, ~~in `gcThread`s~~ (Rev 4, D-27 / `BUG-031`: use **one** `gcThread` for the blocking TCP scans in steps 2–3 so iOS allocates only one 8 MB `NSThread`, and **one** `CoroutineScope(SupervisorJob() + Dispatchers.Default)` — cancelled in `stop()` — for the `delay(5_000)` timer and `probeHostInfo` coroutines):
  1. `DiscoveryHelper.discoverServices(gameNickName)`; each service becomes a candidate (no extra `isHostPortAvailable` check).
  2. Probe `127.0.0.1:port`, ~~on Android also~~ (Rev 3, D-20: on every platform except web; common code has no Android check) `10.0.2.2:port` (emulator host), **and each IP in `getLanIpv4Addresses()`** (`D-12`, `BUG-012`: a device in the `JOIN` lobby is not hosting locally, and probing own LAN IPs finds an iOS Simulator or second app instance bound to `<LAN IP>:8082` on the same Mac). (Rev 3, D-20; Rev 4, D-27: step 2 only) For each of these, first check `isHostPortAvailable(ip, port)` (200 ms TCP); only an open port becomes a candidate. `isHostPortAvailable` blocks, so call it inside the scan `gcThread`, never on the main thread.
  3. `scanSubnetForHosts(ip, port)` for each IP from `getLanIpv4Addresses()`. This is a **new** function that reports **every** open port, not only the first (keep the 32-parallel / 200 ms / 3 s limits). Replace `scanSubnetForHost` in all 4 actuals; skip `myIp` inside `scanSubnetForHosts` since step 2 already probes `getLanIpv4Addresses()`.
  4. For each new candidate (remove duplicates by `address:port`; mDNS and the scan can report the same host — Rev 4, D-27 / `BUG-031`: if mDNS reports non-null `hostHandle` / `gameNickName` for an `address:port` already recorded as `NoAnswer` from the faster TCP scan, merge those fields into the existing entry instead of dropping them), run `probeHostInfo` on the browser `CoroutineScope`. `Info` with another `gameNickName` → drop. `Info` with the same game → `gameKnown = true`, take the handle and (Rev 3) `hostId` from `HostInfo`. `NoAnswer` → keep, `gameKnown = false` (older host; keep `hostHandle` from mDNS if present). `Unreachable` → drop. (Rev 3, D-21; Rev 4, D-27) Then remove duplicates by non-null `hostId`, keeping **at most one** entry per `hostId`: sort private non-loopback LAN addresses ahead of `127.0.0.1` and keep the first entry for each `hostId` (handles both `127.0.0.1` + LAN IP on one computer and multi-homed / emulator hosts with two private IPs).
  5. After each change, call `onHostsChanged(sorted list)` (known game first, then by address).
  6. After `kotlinx.coroutines.delay(5_000)` (never `gcSleep`), call `onSearchFinished()` once. mDNS keeps running and can still add hosts until `stop()`.
- `stop()` stops discovery, cancels the browser `CoroutineScope` (Rev 4, D-27), and makes all later callbacks do nothing (use a generation counter, so that a late callback from an old search is ignored).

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
    val manualAddress: String = "",      // first value of the address field (Rev 3, D-17: the field text lives in the composable)
    val manualPort: String = DEFAULT_GAME_PORT.toString(),
    val addressError: Boolean = false,   // Rev 3, D-17: show mp_invalid_address
    val portError: Boolean = false,      // Rev 3, D-17: show mp_invalid_port
    val error: LobbyError? = null,
    val canHost: Boolean = true          // false on web
) : FunHouseState
```
Add `val networkStatus: NetworkStatus = NetworkStatus.Idle` to `FunHouseState.TextGamePlay` and `NativeTextGamePlay`. The processor keeps a `networkStatus` field; **every** `setState(FunHouseState.TextGamePlay(...))` / `NativeTextGamePlay(...)` call must pass it (`grep -n "FunHouseState.TextGamePlay(\|NativeTextGamePlay(" FunHouseIntentProcessor.kt`).

**Actions** (`FunHouseAction`): `MpHostChosen`, `MpJoinChosen`, `MpHostPicked(host: DiscoveredHost)`, `MpManualEntryOpened`, ~~`MpManualAddressChanged(address: String, port: String)`, `MpManualConnect`~~ (Rev 3, D-17) `MpManualConnect(address: String, port: String)`, `MpSearchAgain`, `MpRetry`. ("Host instead" uses `MpHostChosen`. "Change address" uses `MpManualEntryOpened`.)
**Intent commands** (`FunHouseIntentCommand`, for callbacks from background threads): `MpHostsUpdated(list)`, `MpSearchFinished`, `NetworkStatusChanged(sessionId: Long, status: NetworkStatus)`, `TerminalTextReceived(sessionId: Long, text: String)` (route `updateState` terminal text through this intent command ~~or guard it identically with `sessionId` and current `state`~~, D-11; Rev 3, D-19: this route is required, because `sendIntentCommand` runs on the main thread and Circum's state stack is not thread-safe).

**Flow**:
- Keep `private var gameSessionId: Long = 0L`, `private var networkStatus: NetworkStatus = NetworkStatus.Idle`, `private var establishedConnectionInSession: Boolean = false`, ~~and~~ `private var lastJoinRole: MultiplayerRole.Join? = null`, (Rev 3, D-17) `private var lastJoinWasManual: Boolean = false` and `private var hostBrowser: HostBrowser? = null` on `FunHouseIntentProcessor`. Add a helper `private fun stopActiveEngine()` that increments `gameSessionId`, calls `engine.registerNetworkStatusCallback(null)`, and calls `engine.stop()`. The engine is always `currentGame.gameClass ?: gameLibrary`, as in the current code.
- `GameStartClicked(game)`: if `game.multiPlayer` → `currentGame = game; currentSettings.currentGame = game; setState(MultiplayerLobby(game, manualAddress = currentSettings.lastJoinAddress, manualPort = currentSettings.lastJoinPort.toString(), canHost = !isWebTarget))` and return (Rev 3, D-18: Rev 2 read `settings.lastJoinAddress` / `settings.lastJoinPort`; read them from `currentSettings`). Do this after the existing `AnalyticsTracker.logScreenView(...)` call, so the lobby is logged as today. Otherwise the existing code, unchanged.
- Move the "start a text game" part of `GameStartClicked` (both the `composableTextGame` branch and the `else` `NativeTextGamePlay` branch used by the 4 Wander games, Rev 4 D-28 / `BUG-032`) into `private fun startTextGame(game: Game, role: MultiplayerRole)`: increment `val sid = ++gameSessionId`, reset `networkStatus = NetworkStatus.Idle` and `establishedConnectionInSession = false`, clear `textView = ""` (Rev 3) and call `com.funhouse.shared.common.utils.clearTerminalText()` (Retry and "Host instead" start a new session without passing through `GameStartClicked`), pick `val engine = if (game.composableTextGame) (game.gameClass ?: gameLibrary) else gameLibrary`, register terminal callback ~~`{ newData -> updateState(sid, newData) }`~~ ~~(Rev 3, D-19) `{ newData -> Thread.sleep(currentGame.printDelay.toLong()); sendIntentCommand(TerminalTextReceived(sid, newData)) }`~~ (Rev 4, D-28 / `BUG-032`: guard `InterruptedException` so `BaseKotlinGame.myPrintf` does not clear the thread interrupt or log/re-emit unformatted `fmt`) `{ newData -> try { Thread.sleep(currentGame.printDelay.toLong()) } catch (_: InterruptedException) { Thread.currentThread().interrupt(); return@registerTerminalCallback }; sendIntentCommand(TerminalTextReceived(sid, newData)) }` and `engine.registerNetworkStatusCallback { sendIntentCommand(NetworkStatusChanged(sid, it)) }` **before** `engine.start(game.nickName, role)`, then call `setState(if (game.composableTextGame) FunHouseState.TextGamePlay(..., networkStatus = networkStatus) else FunHouseState.NativeTextGamePlay(..., networkStatus = networkStatus))`. Single-player text games call it with `SinglePlayer`.
- `MpHostChosen` → stop the `HostBrowser` if it runs → (Rev 3, D-22) if `bindServerToLanAddressOnly() && getLanIpv4Addresses().isEmpty()`, `setState(MultiplayerLobby(currentGame, step = CHOOSE, error = LobbyError(NO_WIFI), ...))` and return → else `startTextGame(game, Host())`.
- `MpJoinChosen` → `step = JOIN`; on web, `manualEntryOpen = true` with values from ~~settings~~ `currentSettings` (Rev 3); otherwise `searching = true` and start `HostBrowser(game.nickName)`.
- `MpHostPicked(h)` → stop the browser, save the address/port ~~to `settings` and `currentSettings`~~ (Rev 3, D-18: set on `currentSettings`, call `currentSettings.save()`, copy into `settings` without saving it), remember `lastJoinRole`, set `lastJoinWasManual = false`, `startTextGame(game, Join(h.address, h.port, h.hostHandle))`.
- (Rev 4, D-28 / `BUG-032`) `MpManualEntryOpened` → if `state is MultiplayerLobby`, `setState(state.copy(manualEntryOpen = true, addressError = false, portError = false))` (keeps any prefilled or failed `manualAddress` / `manualPort`).
- (Rev 4, D-28 / `BUG-032`) `MpSearchAgain` → if `state is MultiplayerLobby`, stop any active `hostBrowser`, set `setState(state.copy(hosts = emptyList(), searching = true, error = null))`, and start a new `HostBrowser(currentGame.nickName)`.
- `MpManualConnect(address, port)` → validate (4.3, D-23); if invalid, ~~show the field errors~~ (Rev 3, D-17) `setState(lobby.copy(manualEntryOpen = true, manualAddress = address, manualPort = port, addressError = !addressValid, portError = !portValid))`; else stop the browser, save ~~to `settings` and `currentSettings`~~ (Rev 3, D-18: as in `MpHostPicked`), remember `lastJoinRole`, set `lastJoinWasManual = true`, and `startTextGame(game, Join(address.trim(), port.toInt()))`.
- `MpRetry` → `lastJoinRole?.let { startTextGame(game, it) }`.
- `NetworkStatusChanged(sid, s)`:
  - If `sid != gameSessionId`, ignore it (prevents stale `Idle` or `Failed` from an earlier session, D-11).
  - If `s is NetworkStatus.Hosting || s is NetworkStatus.Connected`, set `establishedConnectionInSession = true`.
  - If `s is NetworkStatus.Failed` and `!establishedConnectionInSession` → call `stopActiveEngine()`, clear `textView = ""` and `clearTerminalText()`, then `setState(MultiplayerLobby(currentGame, step = CHOOSE for host errors or JOIN for join errors, error = …, manualEntryOpen = join error && lastJoinWasManual, manualAddress/port = failed values, canHost = !isWebTarget))`. (Rev 3, D-17: Rev 2 wrote `manualEntryWasUsed`, which was never defined.)
  - Otherwise → save `this.networkStatus = s`, and **only if `state` is `FunHouseState.TextGamePlay` or `FunHouseState.NativeTextGamePlay`** emit `setState(...)` with the updated `networkStatus` (if the user is viewing `GameNotes`, `GameHelpState` or `AboutGameState`, keep `this.networkStatus` updated without switching screens — `BUG-008`).
- ~~`updateState(sid, text)` /~~ `TerminalTextReceived(sid, text)` (Rev 3, D-19: the only route for terminal text; the old `updateState(text)` is removed or reduced to the callback shown in `startTextGame`):
  - If `sid != gameSessionId`, ignore it (`BUG-008`).
  - Append to `textView`, keep the `printDelay` sleep on the background producer thread (not on the main UI thread), and **only emit `setState(TextGamePlay(...))` / `NativeTextGamePlay(...)` if the current `state` is `TextGamePlay` or `NativeTextGamePlay`**.
- `BackClicked` in the lobby: JOIN → CHOOSE (stop the browser, clear `error`, and reset `searching = false, hosts = emptyList(), manualEntryOpen = false, addressError = false, portError = false`, Rev 4 D-28); CHOOSE → `Loaded` (also call `hostBrowser?.stop(); hostBrowser = null`). Back in a game: call `stopActiveEngine()`, reset `networkStatus = NetworkStatus.Idle`. Put the lobby branch before the existing generic branch, which calls `System.exit(0)` on `Loaded` and otherwise goes to `Loaded`.
- `GameResumeClicked` and `NotesExited`: transition back to `TextGamePlay` / `NativeTextGamePlay` passing both the latest `textView` and the saved `networkStatus` (replace `popState()` in `NotesExited` so terminal text and player counts updated while Notes was open are not lost). (Rev 3, D-19 / `BUG-022`) `GameResumeClicked` registers the terminal callback again; it must use the current `gameSessionId` (`val sid = gameSessionId`) and the same callback body as `startTextGame`, so text that arrives after a resume is not ignored as stale.
- (Rev 3, `BUG-022`) `onCleared()`: call `hostBrowser?.stop()` before it stops the engine.
- (Rev 3) `MpHostsUpdated` / `MpSearchFinished`: apply them only if the current state is `MultiplayerLobby` with `step == JOIN`; `HostBrowser`'s generation counter (5.7) already drops callbacks from an old search.

**UI**:
- New file `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/game/MultiplayerLobbyContent.kt` (sections 4.2 and 4.3). Write stateless composables (`LobbyChooseCard`, `LobbyJoinCard`, `DiscoveredHostRow`, `ManualAddressSection`), each with `@PreviewLightDark` and `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` wrapped in `GcTheme {}` (Rev 4, D-28 / `BUG-033`: import `androidx.compose.ui.tooling.preview.Preview` and `PreviewLightDark`, not `org.jetbrains.compose.ui.tooling.preview.Preview` or `com.funhouse.shared.common.utils.Preview`; pass `customNav = NavigationSuiteType.None` to `GcAdaptiveScaffold`; wrap the card container in `verticalScroll(rememberScrollState()).imePadding()`; set both `focusedTextColor = sysForegroundColor()` and `unfocusedTextColor = sysForegroundColor()` on `OutlinedTextField`s). Use `sysBackgroundColor()` / `sysForegroundColor()`. (Rev 3, D-17) `ManualAddressSection` keeps the field text in `rememberSaveable(state.manualAddress, state.manualPort) { mutableStateOf(...) }`, uses `KeyboardType.Uri` (`autoCorrectEnabled = false`, `KeyboardCapitalization.None`) for the address and `KeyboardType.Number` for the port (Rev 4, D-23), shows `mp_invalid_address` / `mp_invalid_port` under a field while `addressError` / `portError` is true, and sends `MpManualConnect(address, port)` from **Connect** and from the keyboard Done action.
- `MainContent.kt`: add `is FunHouseState.MultiplayerLobby -> MultiplayerLobbyContent(state, onClickAction, modifier = e2eModifier)`, and pass `state.networkStatus` to both `TextGamePlay(...)` calls.
- `TextGamePlay.kt`: new parameter `networkStatus: NetworkStatus = NetworkStatus.Idle`; build the subtitle text with `stringResource` / `pluralStringResource` (4.4) and pass it to `FunHouseTopBar(subtitle = …)`.
- `FunHouseTopBar.kt`: new parameter `subtitle: String? = null`. Put the title `Text` in a `Column` (with `Modifier.weight(1f).padding(horizontal = 8.dp)`, `horizontalAlignment = Alignment.CenterHorizontally`) and when `subtitle != null` add the subtitle `Text` (~~14 sp, `maxLines = 1`~~ Rev 4, D-28 / `BUG-033`: `fontSize = if (isCompact()) 12.sp else 14.sp`, `maxLines = if (isSystemInLandscape()) 1 else 2`, `overflow = TextOverflow.Ellipsis`, `textAlign = TextAlign.Center`, same `foregroundColor`). When `subtitle != null && isSystemInLandscape()`, display `label.replace("\n", " ")` with `maxLines = 1, overflow = TextOverflow.Ellipsis` so multi-line titles (*Space Station Aegis*) do not push the terminal down. Add previews with and without a subtitle.

---

## 6. String resources

Files (6 copies, keep all in step): `shared/common/src/commonMain/composeResources/values{,-de,-es,-fr,-it,-pt}/strings.xml`. Import: `com.funhouse.shared.common.generated.resources.*`. Check `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/R.kt`: it maps legacy int IDs; new strings do **not** need entries there unless legacy code uses them.

Rules (`../.agents/AGENTS.md` section 6): only positional typed specifiers (`%1$s`, `%2$d`); the same specifiers in all 6 languages; for `pluralStringResource` / `getPluralString`, pass the quantity as the selector **and** as the format argument. (Rev 4, D-28 / `BUG-034`) **Never write Android-escaped apostrophes (`\'`)** in `composeResources/values*/strings.xml` (especially `values-fr` and `values-it`): Compose Multiplatform resources do not strip the backslash, so `\'` renders literally on desktop, iOS and web; use the typographic apostrophe `’` (or `&#x27;`). Before adding a key, check that it does not already exist (for example `retry` exists: reuse it).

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
Port numbers are formatted with `%d`. ~~Make sure no grouping separator appears (8082, not 8.082). If a platform adds one, format the port as a string (`%2$s` with `port.toString()`) and record a BUG row.~~ (Rev 4: verified in Compose Multiplatform 1.12.2 `StringResourcesUtils.kt` — `replaceWithArgs` converts each argument with `.toString()`, so `%2$d` never adds grouping separators; `libs.versions.toml` is now at Compose Multiplatform `1.13.0` / Kotlin `2.5.0`.)

---

## 7. Phase-by-phase execution plan

Commands run from `~/valdetaro/FunHouse`. Never run plain `./gradlew assemble`.
**Build check** (used below):
```
./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs compileKotlinIosSimulatorArm64
./gradlew :feature:funhouse-engine-kotlin:desktopTest
```
- Note 1: `debug` in `../composeApp/build.gradle.kts` uses `signingConfigs.getByName("release")`. On a machine without `release.keystore`, substitute `:composeApp:compileDebugKotlinAndroid` for `:composeApp:assembleDebug` (`README.md`).
- Note 2: `FunHouseEngineTest` rewrites tracked `feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_*.sav.json` (`HOW_IT_WORKS.md` section 11). Always run `git status` after `desktopTest` and revert those `.sav.json` files (`git checkout -- feature/shared/...`) so the working tree stays clean.
- Note 3: If a task name is wrong, find it with `./gradlew :composeApp:tasks --all | grep -i compile`, fix it here, and log the fix.
- Note 4: On an Intel Mac (`x86_64`) or a machine without full `Xcode.app` (`xcodebuild -version` fails), omit `compileKotlinIosSimulatorArm64` from the per-phase build check (still write/update the `iosMain` source files in each phase) and leave step `7.5` (`linkDebugFrameworkIosSimulatorArm64`) and manual check `M9` open for the Apple Silicon Mac with Xcode.

### Phase 0: Baseline
- [x] 0.1 Read the documents listed in "How to use this document". Read `GengameKotlin.kt` from `start()` to `startServer()`, and all `net/` and `util/ConcurrencyHelpers.kt` files of the engine.
- [x] 0.2 Run the build check. Record pass/fail and the test counts in the changelog. Tests that fail now are **pre-existing**: record them as BUG rows so that later phases do not get the blame.
- [ ] 0.3 Optional, but recommended: record the current behavior. Run two desktop instances (`./gradlew :composeApp:run` twice). Open Fun House multiplayer in both. Record what each terminal prints.

### Phase 1: Shared types and settings
- [x] 1.1 Create `../shared/common/src/commonMain/kotlin/models/Multiplayer.kt` (5.1).
- [x] 1.2 Add `start(gameNickName, role)` and `registerNetworkStatusCallback` defaults to `GameInterface` (5.2). Check `BaseKotlinGame.kt` and all `GameInterface` implementers (`grep -rn ": GameInterface\|GameInterface {" --include=*.kt`).
- [x] 1.3 Add `lastJoinAddress` and `lastJoinPort` to `Settings`.
- [x] 1.4 Build check. Done when everything compiles and the tests pass as in 0.2.

### Phase 2: LAN address selection
- [x] 2.1 Create `net/LanAddresses.kt` with `InterfaceAddress` (including `displayName`) and `selectLanAddresses`. ~~and the two `expect` functions (5.3)~~ (Rev 3, D-14) Declare the two `expect` functions in the common `util/ConcurrencyHelpers.kt` (5.3).
- [x] 2.2 Add `android.permission.ACCESS_NETWORK_STATE` to `../composeApp/src/androidMain/AndroidManifest.xml` (explicit; the merged manifest already has it from a library, `BUG-009`). Write the Android, desktop, iOS and wasm actuals in each platform's `util/ConcurrencyHelpers.kt`.
- [x] 2.3 Write `LanAddressSelectionTest` (section 8.1), including Windows `displayName` virtual-adapter filtering.
- [x] 2.4 Replace `getLocalIps()` in `GengameKotlin` with `getLanIpv4Addresses()`. Delete `getLocalIps()` if nothing else uses it.
- [x] 2.5 Build check.

### Phase 3: Socket layer
- [x] 3.1 Change `GameSocketServer.start` (bind address, shared-`AtomicBoolean` `onStartResult` across `onStart`/`onError(conn == null)`/`catch`, `isReuseAddr = true` + `server?.stop(500)` on JVM/Android, `reuseAddress = true` on iOS Ktor CIO; D-26) in common and in the 4 actuals (5.4). Update the one caller in `GengameKotlin` (it is changed again in Phase 4).
- [x] 3.2 Add the client connect timeout and synchronous `connect()` `try/catch` guard in the 4 actuals (CIO `endpoint { connectTimeout }` + `scope.cancel()` in `finally` on iOS; D-23). On web, guard `onClose` so it is called only once.
- [x] 3.3 Build check. Then run the existing `testSaveAndRestoreMultiplayer` alone; it starts and stops a server on port 8093 twice.

### Phase 4: Protocol and engine roles
- [x] 4.1 Add `HostInfoRequest` and `HostInfo` (5.5), nested in `sealed class NetworkMessage`, with `hostId` (Rev 3, D-21); add `NetJson` and use it for every decode in `GengameKotlin`; and add `-keep class com.funhouse.feature.funhouseenginekotlin.net.** { *; }` to `../composeApp/proguard-rules.pro`. Write `NetworkMessageCompatTest` (8.1).
- [x] 4.2 Write `suspend fun probeHostInfo` (`net/HostProbe.kt`) using `withTimeoutOrNull` (Rev 3, D-13: around `CompletableDeferred.await()`, not `GcQueue.take()`). Write `testProbeTimesOutOnSilentHost` with 4.4.
- [x] 4.3 Refactor `GengameKotlin` (5.6, steps 1–8): early `NO_WIFI` check, `loadDatabase()` and Player 1 initial setup / `autoRestore` before `server.start` (Rev 4, D-25), `currentSettings` instead of `Settings.restore()` (Rev 3: in `startClient`, `startServer` **and `loadDatabase`**, `BUG-016`), ~~offline-remote-only reconnect match (`index > 1 && online == 0`)~~ (Rev 3, D-15) reconnect match on remote players with no live connection, `onlineCount() = 1 + clientSessions.size`, restored remote players' `online` flag synced with `clientSessions` without overwriting restored progress (Rev 4, D-25), (Rev 3, `BUG-019`; Rev 4, D-24) `isClient = false` reset before the handle prompt and in `stopNetwork()` plus set in every role branch, `address`/`port` passed to `Failed` on `WRONG_GAME`/`REJECTED` (Rev 4, `BUG-028`), `clientSessions` cleared before closing sessions in `stopNetwork()` and `onClose` guarded by `networkActive` (Rev 4, D-26), `hostId` per server start, `!isUnitTest` guard on discovery (and multiplayer guard on `newhandle` re-register), and delete the discovery block, the web prompts and the fallback to `startServer()`.
- [x] 4.4 Write `MultiplayerHostJoinTest` (8.1) in `src/desktopTest` (Rev 3, D-16).
- [x] 4.5 Build check. Done when all old and new engine tests pass.

### Phase 5: Discovery
- [x] 5.1 Change the `DiscoveryHelper` expect class and the 4 actuals (5.7). Android: safe context lookup, unregister-before-register in `NsdHelper`, TXT records (including `ip`), API 34+ IPv4 selection (skip `fe80::`), and a serial resolve queue that advances on `onResolveFailed` / `catch` too (Rev 4, D-27).
- [x] 5.2 Desktop JmDNS actual (null-checked LAN address, single-thread executor + active flag, Rev 4 D-27) and the `jmdns` dependency in the engine's `desktopMain`.
- [x] 5.3 `scanSubnetForHosts` (all hits) in the 4 actuals; delete `scanSubnetForHost` if it is no longer used.
- [x] 5.4 `HostBrowser` (5.7): one scan `gcThread` + one `CoroutineScope` (Rev 4, D-27), probing `127.0.0.1`, `10.0.2.2` (on every non-web platform) and `getLanIpv4Addresses()` in step 2 with `isHostPortAvailable` (step 2 only, D-20 / D-27), `delay(5_000)` in step 6, merging late mDNS handle metadata on `NoAnswer`, and keeping at most one entry per non-null `hostId` (D-21 / D-27).
- [x] 5.5 Engine `startServer()` registers discovery (when `!isUnitTest`) with the handle, the bind/LAN address and the TXT records (and updates on `newhandle`); `stopNetwork()` unregisters.
- [x] 5.6 Build check (`[x]` done) + manual mDNS check (`[x]` verified by code owner).

### Phase 6: UI
- [x] 6.1 Add the strings to all 6 `strings.xml` files (section 6). Write the translations yourself (de, es, fr, it, pt), using ASD-STE100 style in English and never `\'` (use `’` or `&#x27;`, Rev 4 D-28). Write `MultiplayerStringsTest` (8.1) in `src/desktopTest` (Rev 3, D-16).
- [x] 6.2 `FunHouseTopBar`: `subtitle` parameter (12 sp compact / 2 lines portrait, 1 line landscape, Rev 4 D-28; wrapped in `BoxWithConstraints` for `isCompact()`) + previews.
- [x] 6.3 `TextGamePlay`: `networkStatus` parameter → subtitle.
- [x] 6.4 `MultiplayerLobbyContent.kt` (`customNav = NavigationSuiteType.None`, `verticalScroll` + `imePadding()`, `KeyboardType.Uri` / `Number`, `androidx.compose.ui.tooling.preview` imports, `@OptIn(ExperimentalMaterial3Api::class)`, Rev 4 D-23 / D-28) with previews (light, dark, landscape; CHOOSE; JOIN while searching with 2 hosts; JOIN with no hosts and the manual section open; JOIN with a `CONNECT_FAILED` error; web variant).
- [x] 6.5 Intent processor: state, actions, commands and flow (5.8). `MainContent.kt` wiring. (Rev 3 & Rev 4) Include: strict IPv4/RFC-1123 validation (D-23); `addressError` / `portError`, `MpManualConnect(address, port)`, `MpManualEntryOpened` and `MpSearchAgain` (D-17, D-28); saving through `currentSettings.save()` (D-18); `startTextGame` handling both `TextGamePlay` and `NativeTextGamePlay` (Wander), `InterruptedException` guard around `Thread.sleep`, all terminal text through `TerminalTextReceived`, and session ID in `GameResumeClicked` (D-19, D-28); `hostBrowser?.stop()` in `onCleared()` and `BackClicked`; the `NO_WIFI` check in `MpHostChosen` (D-22).
- [x] 6.6 Build check (`[x]` done: `:composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :feature:funhouse-engine-kotlin:desktopTest` — 27/27 passed) + desktop manual checks M1–M4 (`[x]` verified by code owner).

### Phase 7: Documents and full verification
- [x] 7.1 `../.docs/HOW_IT_WORKS.md` section 8: replace the "Host or client" paragraph with the role-based flow, the lobby, `HostInfo`, the LAN-address rules (OD-1) and the new discovery table (desktop: JmDNS + scan; also update the Ktor version text from `3.6.1` to `3.6.2`).
- [x] 7.2 `FunHouse/.agents/AGENTS.md`: the link `../.docs/HOW_IT_WORKS.md` was wrong; the file is at `.docs/HOW_IT_WORKS.md`. Fixed in Rev 1.
- [x] 7.3 `FunHouse/.agents/TODO.txt`: mark "multi-player games should prompt for host or join a game" as `[x]`.
- [x] 7.4 Help files `funhouse.md`, `island.md`, `aegisquest.md` (in `../shared/common/src/commonMain/composeResources/files`): add a short "Playing with other players" section in ASD-STE100 style: Host / Join, same Wi‑Fi network, the subtitle shows the address, manual entry. English only (D-7), unless OQ-1 changes this. (Rev 3) Each file is shown for both the single-player and the multi-player version (section 3.5), so start the section with a line that says it applies to the multi-player version. Also tell the user: on Android, allow the "devices on your local network" permission; on Windows and macOS, allow FunHouse when the firewall asks, or other players cannot join.
- [x] 7.5 Full build check, plus `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`.
  - **Verified on Intel Mac (`x86_64`, CommandLineTools only)**: `./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :feature:funhouse-engine-kotlin:desktopTest :feature:wander-engine-kotlin:desktopTest` → **BUILD SUCCESSFUL** (`funhouse-engine-kotlin` 27/27 passed; `wander-engine-kotlin` passed; signed debug APK produced at `../composeApp/build/outputs/apk/debug`).
  - **Verified on Apple Silicon Mac (`arm64`, `Xcode 27.2`, Kotlin `2.5.0`, Compose `1.13.0`)**: `./gradlew :feature:funhouse-engine-kotlin:desktopTest :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :composeApp:compileDebugKotlinAndroid compileKotlinIosSimulatorArm64 :composeApp:linkDebugFrameworkIosSimulatorArm64` → **BUILD SUCCESSFUL** (`funhouse-engine-kotlin` 27/27 passed), and `./gradlew compileKotlinIosArm64` → **BUILD SUCCESSFUL**.
- [x] 7.6 Manual matrix (section 8.2). The agent does the desktop, simulator and emulator rows. The code owner does the rows that need real phones, a release build (M12), a denied permission on a real Android 17 phone (M13) and a packaged desktop app (M14); record their results here.
  - **Verified**: `M1`–`M7`, `M9`–`M15` passed; `M8` (Web) bypassed per code owner instruction (`2026-12-07`).
- [x] 7.7 Update the status header: Phase 7 done. Summarize in the changelog what was verified and what was not.

### Phase 8 (later, OD-3): iOS Bonjour
- [ ] 8.1 `../iosApp/project.yml`: add `NSBonjourServices: [_funhouse-game._tcp]` to the Info.plist keys (without it, iOS 14 and later blocks browsing with error -72008). Run `xcodegen` again.
- [ ] 8.2 iOS `DiscoveryHelper` with `NSNetService` (publish, with TXT data; see `~/valdetaro/LapCounter/LapCounter/broadcast-producer/src/iosMain/kotlin/com/valdetaro/gepettoslotcarlapcounter/viewmodel/IosBroadcaster.kt` for a working Kotlin/Native reference) and `NSNetServiceBrowser` + `resolveWithTimeout`. Run the delegates on the main run loop (`dispatch_async(dispatch_get_main_queue())`).
- [ ] 8.3 Check that an iPhone can find a desktop host and an Android host, and the other way round.

### 7B. Missing / remaining steps (handoff checklist)

All source code, tests, localized strings, ProGuard rules, Android permissions, and documentation for Phases 1–7 (`7.1`–`7.4`) are written in the working tree. The items below were **not yet executed** (because the execution host is an `x86_64` Intel Mac without full `Xcode.app`, and interactive device/UI matrix runs require live app sessions):

#### A. Missing iOS build & runtime verification (run on Apple Silicon Mac with Xcode)
The `iosMain` Kotlin sources were written on the Intel Mac, **not yet compiled by Kotlin/Native**:
- `../feature/funhouse-engine-kotlin/src/iosMain/kotlin/com/funhouse/feature/funhouseenginekotlin/util/ConcurrencyHelpers.kt` (`getLanIpv4Addresses`, `bindServerToLanAddressOnly`, `scanSubnetForHosts`)
- `../feature/funhouse-engine-kotlin/src/iosMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/GameSocketIos.kt` (`bindAddress`, `onStartResult`, `reuseAddress = true`, CIO `connectTimeout`, `scope.cancel()` in `finally`)
- `../feature/funhouse-engine-kotlin/src/iosMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/DiscoveryHelperIos.kt` (4-parameter `registerService` stub)

Run these steps on the Xcode Mac (from `~/valdetaro/FunHouse`):
- [x] **iOS-1 (`7.5` Kotlin compile + framework link — agent-executable)**:
  - `[x]` `compileKotlinIosSimulatorArm64`, `compileKotlinIosArm64`, and `:composeApp:linkDebugFrameworkIosSimulatorArm64` verified (`BUILD SUCCESSFUL` with Kotlin `2.5.0`, Compose `1.13.0`, `Xcode 27.2`).
- [x] **iOS-2 (Xcode project & launch — Simulator: agent-executable; physical iPhone: code owner)**:
  - `[x]` Ran `cd iosApp && xcodegen && cd ..`, built `iosApp` with `xcodebuild` for `iPhone 17 Pro` Simulator (`** BUILD SUCCEEDED **`), installed and launched `com.gepetto.gamescollection` via `xcrun simctl`.
  - `[x]` Ran `./run-on-device.sh 00008140-000408822646801C` (`** BUILD SUCCEEDED **` in 5 min 17 s), installed and launched `com.gepetto.gamescollection` on physical `iPhone 16 Pro Max`.
- [x] **iOS-3 (`M9` Simulator ↔ Desktop & iPhone cellular check — verified)**:
  - `[x]` Physical iPhone **Join a game** (after granting first-time iOS Local Network permission and tapping **Search again**) discovers and joins the `Pixel 6` host (`192.168.9.84:8082`); manual **Enter address** (`KeyboardType.Uri` with `.`) also connects (`BUG-033`).
  - `[x]` Physical iPhone **Host a new game** verified by code owner ("iOS hosting works fine", `2026-12-07`).

#### B. Missing Android, Desktop & Web manual verification
- [x] **AND-1 (`M5`, `M6`, `M11` on connected physical Android phone — code owner)**: verified (2026-12-07).
- [x] **AND-2 (`M7` Android emulator — agent-executable)**: verified by code owner (2026-12-07).
- [x] **AND-3 (`M12` Android R8 release build — code owner)**: verified by code owner (2026-12-07).
- [x] **AND-4 (`M13` Android 17 denied local-network permission — code owner)**: verified by code owner (2026-12-07).
- [x] **DSK-1 (`5.6` mDNS advertisement + `M1`–`M4`, `M10`, `M15` on Desktop — agent-executable)**: verified by code owner (2026-12-07).
- [x] **DSK-2 (`M14` packaged desktop firewall prompt — code owner)**: verified by code owner (2026-12-07).
- [x] **WEB-1 (`M8` Web browser client — bypassed)**:
  - Bypassed per user instruction (`2026-12-07`).

#### C. Missing final sign-off (`7.7`) and deferred Phase 8
- [x] **FIN-1 (`7.7`)**: Once `iOS-1`–`iOS-3`, `AND-1`–`AND-4`, `DSK-1`–`DSK-2`, `WEB-1`, and all manual matrix rows in `8.2` are recorded, mark `5.6`, `6.6`, `7.5`, `7.6`, and `7.7` as `[x]`, update *Current Phase* in the header to `Phase 7 done`, and add a final summary row to section 10.
- [ ] **OPT-1 (`0.3`, optional)**: Baseline two-instance terminal transcript capture (only if still desired for historical comparison).
- [ ] **PH8 (`8.1`–`8.3`, deferred by OD-3)**: Native iOS Bonjour (`NSBonjourServices` in `../iosApp/project.yml` + `NSNetService` / `NSNetServiceBrowser` in `DiscoveryHelperIos.kt`).

---

## 8. Test plan

### 8.1 Automated tests (engine ~~`commonTest`~~ `commonTest` and `desktopTest`, run with `:feature:funhouse-engine-kotlin:desktopTest`)
(Rev 3, D-16) `LanAddressSelectionTest` and `NetworkMessageCompatTest` go in `feature/funhouse-engine-kotlin/src/commonTest/kotlin/...`. `MultiplayerHostJoinTest` and `MultiplayerStringsTest` go in `feature/funhouse-engine-kotlin/src/desktopTest/kotlin/...` (they use `runBlocking`, sockets and `java.io`, which do not exist on `wasmJs`). The `desktopTest` source set exists by default for the `jvm("desktop")` target and gets `kotlin("test")` from `commonTest`.
Use `kotlin.test`. Class names in PascalCase, methods `testXxx`. Use a different port for each test class (8094–8099) so that tests do not collide. Restore any changed `Settings` and `AppData` fields in `try/finally`. Put any temporary test save/settings files in `build/testfiles` (`../.agents/AGENTS.md` rule 15: never at the root of a module or in tracked resource folders).

- **`LanAddressSelectionTest`**
  - `testMobileDataExcluded`: `rmnet0 10.12.0.5` + `wlan0 192.168.1.20` → `[192.168.1.20]`.
  - `testIosCellularExcluded`: `pdp_ip0 10.40.1.2` + `en0 192.168.0.7` → `[192.168.0.7]`.
  - `testOsWifiFlagWins`: an address with `osSaysWifiOrEthernet = true` on an unknown name comes first.
  - `testLinkLocalAndLoopbackDropped`: `169.254.x`, `127.0.0.1`, `192.0.0.4` dropped.
  - `testVirtualAdaptersDropped`: `docker0`, `vmnet8`, `utun3`, `bridge100`, `awdl0` dropped.
  - `testWindowsVirtualDisplayNameExcluded`: `eth2` (`displayName = "Hyper-V Virtual Ethernet Adapter"`, `172.24.16.1`) + `wlan0` (`displayName = "Intel Wi-Fi"`, `10.0.0.15`) → `[10.0.0.15]`.
  - `testAndroidHotspotKept`: `ap0 192.168.43.1` kept.
  - `testEmptyInput`: → empty list.
  - (Rev 4, D-23 / `BUG-025`) Also unit-test the manual address validator (put the pure helper in `../shared/common` or `net/LanAddresses.kt` so `LanAddressSelectionTest` can test it directly): `192.168.1.20` and `macbook.local` pass; `""`, `"192.168.1.999"`, `"192.168.1"`, `"192.168.1.20:8082"`, `"ws://192.168.1.20"` and `"bad host"` fail.
- **`NetworkMessageCompatTest`**
  - Round-trip `HostInfoRequest` and `HostInfo` (including `hostId`).
  - (Rev 3, D-21) `testUnknownFieldIgnored`: a `HostInfo` JSON string with an extra field (for example `"maxPlayers":8`) decodes with `NetJson`.
  - (Rev 3, D-21) The serial name of `HostInfo` is `com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.HostInfo` (check the `"type"` value in the encoded JSON).
  - A **literal JSON string** of each existing message, as the current app sends it (copy from a log or build it with the current classes **before** you change anything), still decodes. This protects D-3.
- **`MultiplayerHostJoinTest`** (`isUnitTest = true`; `AppData.packageFolder = "build/testfiles"` and `currentSettings.playerHandle = "Tester"` set in `@BeforeTest` / restored in `try/finally` so that no handle prompt blocks and no tracked files are touched; (Rev 3, D-16) also set `currentSettings.autoSave = false` and `currentSettings.autoRestore = false` there, plus (Rev 4, `BUG-034`) `currentSettings.currentGame = null` so `loadDatabase()` does not override `gameNickName`, and restore all of them in `finally`; wait with polling and a timeout, the same as `waitForOutput` in `FunHouseEngineTest`)
  - `testHostReportsHosting`: `start("funhouse", Host(8094))` → status `Hosting(_, 8094, 1)`.
  - `testHostInfoProbe`: `runBlocking { probeHostInfo("127.0.0.1", 8094) }` → `Info` with `gameNickName == "funhouse"`, `gameTitle` equal to the loaded Fun House title (not `"Game Collection"`) and (Rev 3) a non-empty `hostId`.
  - (Rev 3, D-13) `testProbeTimesOutOnSilentHost`: start a plain `GameSocketServer` on 8098 that accepts connections and never answers; `runBlocking { probeHostInfo("127.0.0.1", 8098, timeoutMs = 1_500) }` returns `NoAnswer` in less than 3 s.
  - `testJoinConnects`: second engine `Join("127.0.0.1", 8094)` (sharing the same `currentSettings.playerHandle` as the host) → `Connected`; the host's status becomes `Hosting(..., 2)` and host Player 1 stays online at `index == 1` (verifies `D-10` / `BUG-006`). (Rev 3, `BUG-016`) Before the join, assert that `currentSettings.playerHandle` is still `"Tester"`, so the test really uses the same handle twice.
  - (Rev 3, D-15; Rev 4, `BUG-034`) `testRejoinReusesRemotePlayer`: a client joins with handle `"Tester"`, stops, **wait for the host's status to drop back to `Hosting(..., 1)`** (so the async socket close has removed index 2 from `clientSessions`), and a new client joins with `"Tester"` again → the host still has exactly one player with `index > 1` (read the `internal` `players` map of the host engine), and the status is `Hosting(..., 2)`.
  - (Rev 4, D-25 / `BUG-027`) `testRestoreSetsRemotePlayersOfflineAndAllowsRejoin`: host on 8099 with `Guest` connected and moved/set to a known room, run `"save"` into `build/testfiles`, stop both engines; start a second host on 8099 with `currentSettings.autoRestore = true` → status is `Hosting(_, 8099, 1)` and `players[2]?.online == 0`; then a client joins with handle `"Guest"` → reuses `index == 2` at the saved room and host status becomes `Hosting(_, 8099, 2)`.
  - (Rev 3, `BUG-019`; Rev 4, `BUG-034`) `testClientCommandReachesHost`: host on 8094, a client joins and reaches `Connected`, wait for `"Would you like instructions?"`, send `"no"`, wait for `"You are"`, clear the captured client output, and then call `sendCommand("look")` → new room-description text arrives in the client's terminal callback from the host.
  - `testJoinNoHostFailsWithoutHosting`: `Join("127.0.0.1", 8095)` (nothing listens) → `Failed(CONNECT_FAILED)` in less than 7 s, **and** `isHostPortAvailable("127.0.0.1", 8095)` is still false (no fallback server).
  - `testJoinWrongGame`: host `island` on 8096; join as `funhouse` → `Failed(WRONG_GAME)` (and assert `status.address == "127.0.0.1"` and `status.port == 8096`, `BUG-028`).
  - `testPortInUse`: two hosts on 8097 → the second reports `Failed(PORT_IN_USE)`.
  - Stop all engines in `finally` (`stopNetwork()`).
- **`MultiplayerStringsTest`** (Rev 3: in `src/desktopTest`, D-16): read the 6 `strings.xml` files ~~(paths relative to the module, as the existing tests read game files)~~ from **`../../shared/common/src/commonMain/composeResources/values{,-de,-es,-fr,-it,-pt}/strings.xml`** (Rev 2: `:feature:funhouse-engine-kotlin` is two levels below the repo root; `FunHouseEngineTest` used `../shared/...` by mistake). For every `mp_*` key: (a) it exists in all 6 files; (b) the set of `%n$x` specifiers is the same in all 6; (c) the text has no unindexed `%s` / `%d` / `%1` and (Rev 4, D-28 / `BUG-034`) no Android-escaped apostrophe `\'`; (d) format every `mp_*` string (and each plural quantity item) with sample arguments using Compose Multiplatform's `%n$s` / `%n$d` substitution and assert `assertFalse(formatted.contains("%"))` (`../.agents/AGENTS.md` section 6).
- The existing `FunHouseEngineTest` tests must pass **without changes** (AGENTS rule 0: if one breaks, assume that the new code is wrong).

### 8.2 Manual matrix
| ID | Status | Setup | Steps | Expected |
|---|---|---|---|---|
| M1 | `[x]` Passed | Desktop A + desktop B, same Mac or same LAN | A: Fun House → Host. B: Fun House → Join | A's subtitle: `Hosting · <LAN IP>:8082 · 1 player`, then 2 players. B's list shows A's handle (Rev 3, D-21: only once, with the LAN address, also on the same Mac); tap → `Connected to <handle> · …` |
| M2 | `[x]` Passed | Desktop only | Join, with no host on the network | After about 5 s: "No games found…" and the manual section opens. Enter `127.0.0.1` / `8099` → error with Retry / Change address / Host instead; no server starts |
| M3 | `[x]` Passed | Desktop A hosts Island; B opens Fun House → Join | — | A is **not** in B's list |
| M4 | `[x]` Passed | M1, then close A's game | — | B's subtitle: `Disconnected from …`; B stays in the game |
| M5 | `[x]` Passed | Android phone with Wi‑Fi **and** mobile data on | Host | The subtitle shows the Wi‑Fi IP (for example 192.168.x.x), not the mobile-data IP. `adb shell ss -ltn` shows the listener on the Wi‑Fi IP only (OD-1) |
| M6 | `[x]` Passed | Android phone, Wi‑Fi off, mobile data on | Host | Lobby error `mp_error_no_wifi`; no server |
| M7 | `[x]` Passed | Android emulator + desktop host | Emulator: Join | The list shows the desktop host (through `10.0.2.2`) |
| M8 | `[x]` Bypassed | Web (`./devserver`) + desktop host | Join | Bypassed per user instruction (2026-12-07) |
| M9 | `[x]` Passed | iOS simulator + desktop host, and the reverse | Host / Join | Verified on physical `iPhone 16 Pro Max` (Host + Join + manual IP); Simulator built & launched |
| M10 | `[x]` Passed | Old app version (a build from commit `3d6ae23`, before `ca904ad`) hosts; new app joins | Join | The old host is listed as "Unknown game" and the join works |
| M11 | `[x]` Passed | All lobby states | Light, dark, landscape, phone, tablet, desktop window | Readable; no clipped text; the subtitle does not push the title off the screen |
| M12 | `[x]` Passed | (Rev 3, `BUG-013`) Android **release** build (minified with R8) + desktop | Android hosts, desktop joins; then desktop hosts, Android joins | Both joins work; the lists show the host's handle (`HostInfo` decodes) |
| M13 | `[x]` Passed | (Rev 3) Real Android 17 phone; deny "devices on your local network" (`ACCESS_LOCAL_NETWORK`) | Host, then Join | Record what the user sees. Expected: the app does not crash, and the lobby shows an error. If the message does not help the user, add a BUG row and ask the code owner whether to add a permission hint |
| M14 | `[x]` Passed | (Rev 3) Packaged desktop apps (DMG on macOS, MSI on Windows), not `./gradlew :composeApp:run` | Host the first time; answer the firewall (and, on macOS 15 and later, the local network) prompt with "Allow"; another device joins. Repeat with "Deny" | Allow: the join works. Deny: the host still shows `Hosting`, but nobody can join; the help text (7.4) explains this |
| M15 | `[x]` Passed | (Rev 3, D-15) Desktop A hosts with auto-save on (the default); B (another computer, the Android emulator or the iOS Simulator, not a second desktop app on the same Mac, which shares A's settings file and handle) joins with the handle "Guest" and moves to another room | Close A, open A again (restores), B joins again as "Guest" | B is back in the room it was in; `PLAYERS` shows "Guest" once; A's subtitle shows 2 players |

---

## 9. Risks, gotchas and known limits

- **Strict JSON (D-3) and R8**: never add a field to an existing `NetworkMessage` class. The polymorphic discriminator is the full class name; do not rename or move `NetworkMessage` classes, and keep `com.funhouse.feature.funhouseenginekotlin.net.**` in `../composeApp/proguard-rules.pro` (`BUG-013`). (Rev 3, D-21) The rule still applies to the existing classes, because peers from before this work decode them strictly. New classes such as `HostInfo` may get fields later: only peers built from this work decode them, and those use `NetJson` (`ignoreUnknownKeys = true`). The serial names are written at build time, so R8 renaming does not change them; M12 checks a release build.
- **(Rev 3) Blocking `GcQueue.take()` on Android and desktop**: it ignores coroutine cancellation and timeouts. Never wrap it in `withTimeout` / `withTimeoutOrNull`; use `CompletableDeferred` or `Channel` (D-13, `BUG-014`).
- **(Rev 3) One engine object per game** (section 3.5): any field that one session sets (`isClient`, `role`, `hostId`, `networkStatus`, `databaseLoadedForSession`, `player1InitializedForSession`) must be set again or reset at the start of the next session.
- **(Rev 4) Escaped apostrophes in Compose Multiplatform resources**: `\'` in `composeResources/values*/strings.xml` is rendered literally with the backslash on desktop, iOS and web (`BUG-034`). Always use `’` or `&#x27;`.
- **(Rev 3) Android 17 local network permission**: the app targets SDK 37, and from Android 17 sockets to local network addresses and NSD need `ACCESS_LOCAL_NETWORK`. `FunHouseActivity` asks for it at start. If the user denies it, hosting and joining fail; M13 records what the user then sees.
- **(Rev 3) Desktop firewalls and packaged-app prompts**: Windows Defender Firewall and the macOS application firewall ask the first time the app listens on a port. If the user denies it, the host still shows `Hosting`, but other devices cannot connect. macOS 15 and later can also ask for local network access. `./gradlew :composeApp:run` runs a plain `java` process, so it does not show the same prompts as the DMG/MSI app; test them with M14. The help text (7.4) tells the user to allow FunHouse.
- **Java-WebSocket bind errors** go to `onError(conn = null, …)`, not to an exception from `start()`. `onStartResult` must be called from there.
- **`isReuseAddr = true` (JVM/Android) and `reuseAddress = true` (iOS Ktor CIO)** prevent "address in use" when a host restarts quickly (TIME_WAIT). Port-in-use detection must still work while another process really listens on the port; test `testPortInUse` checks this.
- **Binding to one IP on phones (OD-1)**: if the Wi‑Fi IP changes during a game (roaming), the server stops getting connections. This is accepted; the user starts the game again.
- **Android NSD resolve**: only one resolve at a time on older API levels; use a queue. `NsdManager` often resolves `.local` services to link-local IPv6 (`fe80::...%wlan0`), which breaks `URI("ws://...")`: always pick `Inet4Address` (`hostAddresses` on API >= 34) or TXT `ip`. `NsdServiceInfo.attributes` can be empty on some devices: fall back to the service name.
- **Android multicast lock** is already acquired in `NsdHelper`; keep it.
- **iOS local-network permission**: the first scan or connection shows the system prompt. While the prompt is open, the scan finds nothing; "Search again" solves this. `NSLocalNetworkUsageDescription` is already in `project.yml`.
- **iOS Personal Hotspot (OQ-2)**: `bridge100` is excluded, so an iPhone that shares its connection cannot host.
- **Subnet scan** covers only a /24 around each LAN IP. Larger networks (for example /16 corporate Wi‑Fi) need mDNS or the manual entry.
- **Threads on web** are coroutines; `HostBrowser` is a no-op on web; make sure no blocking call runs on the web UI thread. (Rev 3) Keep the `isLocalWebSocketSupported` guard that hides the Multiplayer category on `https:` pages where the browser blocks `ws://` (section 3.5).
- **Wander engine** games are not part of this work (they are not marked `multiPlayer`).

---

## 10. Living document changelog

| Date | Rev | Author / Agent | Summary of changes |
|---|---|---|---|
| 2026-12-06 | 1 | Planning agent | Plan created after the code owner approved the proposal with the recommended defaults (OD-1 to OD-4). Baseline studied: `GengameKotlin` auto host/join with a silent fallback to hosting; `getLocalIps()` includes mobile-data interfaces; Java-WebSocket bind errors are silent; desktop/iOS/web discovery are stubs. Lap Counter reference: it binds to all interfaces and shows/advertises only the Wi‑Fi IP. Also in this revision: linked this plan from `FunHouse/.agents/AGENTS.md`, fixed the wrong `../.docs/HOW_IT_WORKS.md` link there, and pointed the TODO.txt item to this plan. No code changed. |
| 2026-12-06 | 2 | Plan review agent | Reviewed Rev 1 against `FunHouse` (`HEAD 1f7a13f`) and `LapCounter`, and applied 15 approved updates (D-8 to D-12, BUG-006 to BUG-013): fixed same-handle `JoinRequest` hijacking host Player 1; moved `NO_WIFI` check before handle prompt and `loadDatabase()` before `server.start`; replaced `Settings.restore()` in `startClient`/`startServer` with `currentSettings`; changed `probeHostInfo` to `suspend` with `withTimeoutOrNull` and `HostBrowser` timer to `delay`; guarded MVI background callbacks with `gameSessionId` and active-screen checks (plus `NotesExited` state refresh); added `ACCESS_NETWORK_STATE` permission, Windows `displayName` virtual-adapter filtering, Android NSD IPv4/TXT `ip` resolution, R8 keep rule for `NetworkMessage`, iOS Ktor `reuseAddress = true` + CIO `connectTimeout`, `HostBrowser` own-LAN-IP probe for M9, `!isUnitTest` guard on `JmDNS`, `FunHouseTopBar` multi-line title handling, exact `../../shared/...` path + `%` assertions in `MultiplayerStringsTest`, `build/testfiles` test hygiene, and Lap Counter reference paths. No code changed. |
| 2026-12-06 | 3 | Plan review agent | Reviewed Rev 2 against `FunHouse` `HEAD e0e1060` (no code commits since Rev 1; line references still correct), Circum and `LapCounter`. The code owner approved all 16 proposed changes. Added section 3.5 (facts the plan depends on), D-13 to D-22 and BUG-014 to BUG-024: `probeHostInfo` waits on `CompletableDeferred` (blocking `GcQueue.take()` ignores timeouts on JVM); LAN `expect`s moved to the `util` package; third `Settings.restore()` (in `loadDatabase`) replaced; reconnect match and online count based on live connections, restored remote players set offline (D-10 broke rejoining a restored game); network tests moved to `desktopTest` with `autoSave` / `autoRestore` off; `isClient` set in every role branch; lobby fields `addressError` / `portError` / `lastJoinWasManual` and `MpManualConnect(address, port)`; last-join settings saved through `currentSettings.save()`; all terminal text through `TerminalTextReceived`, session ID in `GameResumeClicked`, `HostBrowser` stopped in `onCleared`; `10.0.2.2` probed on all non-web platforms with a TCP pre-check; `HostInfo.hostId`, `NetJson` lenient decoding and nested message classes; `NO_WIFI` pre-check in `MpHostChosen`. Corrected BUG-009 (the merged manifest already has `ACCESS_NETWORK_STATE`) and BUG-013 (R8 does not change serial names). Added risks (Android 17 `ACCESS_LOCAL_NETWORK`, desktop firewalls, packaged-app prompts, web guard, one engine per game), help-text items, new tests and manual rows M12 to M15. No code changed. |
| 2026-12-06 | 4 | Plan review agent | Reviewed Rev 3 against `FunHouse` `HEAD 3d6ae23`, `circum` (`CircumIntentProcessor`) and `gepetto-utils` (`GcAdaptiveScaffold`, `GcTheme`). The code owner approved all 14 proposed updates (D-23 to D-28, BUG-025 to BUG-034): strict IPv4 / RFC-1123 manual address validation, `KeyboardType.Uri`, synchronous `connect()` `try/catch` and iOS client `scope.cancel()` in `finally`; reset `isClient = false` before the handle prompt and in `stopNetwork()`; run Player 1 init / `autoRestore` before `server.start` (`player1InitializedForSession`) and preserve restored player state on manual `restore` (updating D-15) plus `testRestoreSetsRemotePlayersOfflineAndAllowsRejoin`; pass `address`/`port` in `Failed` on `WRONG_GAME`/`REJECTED`; share one `AtomicBoolean` for `onStartResult`, call `server?.stop(500)` on JVM/Android, clear `clientSessions` before closing in `stopNetwork()` and guard `onClose` with `networkActive`; null-check Desktop LAN IP before `InetAddress.getByName`, serialize JmDNS on a single-thread executor, unregister old NSD listener before re-registering, guard `newhandle` re-register for multiplayer, and advance NSD queue on failure; run `HostBrowser` scans on one `gcThread` + one `CoroutineScope`, limit `isHostPortAvailable` to step 2 (updating D-20), merge late mDNS handle on `NoAnswer`, and keep one entry per `hostId`; handle `NativeTextGamePlay` (Wander) in `startTextGame`, guard `Thread.sleep` against `InterruptedException`, specify `MpManualEntryOpened`/`MpSearchAgain`/`BackClicked` cleanup; pass `customNav = NavigationSuiteType.None` to `GcAdaptiveScaffold`, add `verticalScroll` + `imePadding()`, specify `androidx.compose.ui.tooling.preview` imports, and prevent portrait phone subtitle truncation (`12.sp` compact, 2 lines portrait); forbid `\'` in Compose `strings.xml` and make `MultiplayerHostJoinTest` deterministic (`currentGame = null`, wait for `Hosting(..., 1)` on rejoin, answer instructions prompt before `"look"`). No code changed. |
| 2026-12-06 | 5 | Execution agent | Phase 0 (`0.1`–`0.2`): added Note 4 for Intel/no-Xcode host; ran `./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :feature:funhouse-engine-kotlin:desktopTest` — BUILD SUCCESSFUL (`FunHouseEngineTest`: 4/4 passed, 0 failed); reverted `.sav.json` files. |
| 2026-12-06 | 6 | Execution agent | Phase 1 (`1.1`–`1.4`): added `Multiplayer.kt` (`MultiplayerRole`, `NetworkFailure`, `NetworkStatus`, `DEFAULT_GAME_PORT`, `isValidJoinAddress`, `isValidJoinPort`), `GameInterface` defaults, and `Settings` `lastJoinAddress`/`lastJoinPort`; ran `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :feature:funhouse-engine-kotlin:desktopTest` — BUILD SUCCESSFUL (4/4 passed); reverted `.sav.json` files. |
| 2026-12-06 | 7 | Execution agent | Phase 2 (`2.1`–`2.5`): added `LanAddresses.kt`, `getLanIpv4Addresses()`/`bindServerToLanAddressOnly()` in common and all 4 platform actuals (removed `getLocalIps()`), `ACCESS_NETWORK_STATE` in `AndroidManifest.xml`, and `LanAddressSelectionTest` (9 tests); ran build check + `desktopTest` — BUILD SUCCESSFUL (13/13 passed); reverted `.sav.json` files. |
| 2026-12-06 | 8 | Execution agent | Phase 3 (`3.1`–`3.3`): updated `GameSocket` common + 4 actuals (`CONNECT_TIMEOUT_MS = 5_000`, `bindAddress`, shared-`AtomicBoolean` `onStartResult`, `isReuseAddr = true`, `server?.stop(500)`, iOS Ktor `reuseAddress = true` + `scope.cancel()` in `finally`, Wasm single `onClose`); ran build check + `FunHouseEngineTest.testSaveAndRestoreMultiplayer` — BUILD SUCCESSFUL; reverted `.sav.json` files. |
| 2026-12-06 | 9 | Execution agent | Phase 4 (`4.1`–`4.5`): added `HostInfoRequest`/`HostInfo` + `NetJson` in `NetworkMessage.kt`, R8 keep rule in `proguard-rules.pro`, `HostProbe.kt`, role-based `GengameKotlin.kt` (also installed terminal routing callback in `init` for `BUG-035`), `NetworkMessageCompatTest` (3 tests), and `MultiplayerHostJoinTest` (10 tests); ran `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :feature:funhouse-engine-kotlin:desktopTest` — BUILD SUCCESSFUL (26/26 passed); reverted `.sav.json` files. |
| 2026-12-06 | 10 | Execution agent | Phase 5 (`5.1`–`5.6`): updated `DiscoveryHelper` + TXT records + serial Android NSD queue, added `jmdns` + `DiscoveryHelperDesktop`, replaced `scanSubnetForHost` with `scanSubnetForHosts` in all 4 actuals, added `HostBrowser`, and enabled multi-platform discovery registration in `GengameKotlin`; ran `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :feature:funhouse-engine-kotlin:desktopTest` — BUILD SUCCESSFUL (26/26 passed); reverted `.sav.json` files. |
| 2026-12-06 | 11 | Execution agent | Phase 6 (`6.1`–`6.6`): added 30 `mp_*` strings + `mp_subtitle_hosting` plural across all 6 `strings.xml` files (`en`, `de`, `es`, `fr`, `it`, `pt`) + `MultiplayerStringsTest`, `FunHouseTopBar` `subtitle` (wrapped in `BoxWithConstraints` for `isCompact()`), `TextGamePlay` `networkStatus` subtitle mapping, `MultiplayerLobbyContent` with `@PreviewLightDark` + Landscape previews, and `FunHouseIntentProcessor` + `MainContent` MVI wiring. |
| 2026-12-06 | 12 | Execution agent | Phase 7 (`7.1`, `7.3`, `7.4`, non-iOS `7.5`): updated `../.docs/HOW_IT_WORKS.md` §8, `.agents/TODO.txt`, and `funhouse.md` / `island.md` / `aegisquest.md`; ran `./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :feature:funhouse-engine-kotlin:desktopTest :feature:wander-engine-kotlin:desktopTest` — BUILD SUCCESSFUL (`funhouse-engine-kotlin`: 27/27 passed; `wander-engine-kotlin`: passed; debug Android APK built); reverted `.sav.json` files. Documented remaining iOS verification (`compileKotlinIosSimulatorArm64`, `:composeApp:linkDebugFrameworkIosSimulatorArm64`, M9) for Apple Silicon / Xcode Mac. |
| 2026-12-06 | 13 | Execution agent | Added Section 7B ("Missing / remaining steps (handoff checklist)") grouping every unexecuted step by environment (Apple Silicon / Xcode iOS compile+link+`M9`, Android/Desktop/Web manual checks, final `7.7` sign-off, and deferred Phase 8 Bonjour), marked `5.6` and `6.6` `[~]` for their pending manual checks, and added a per-row `Status` column to the Section 8.2 manual matrix. |
| 2026-12-07 | 14 | Plan review agent | Reviewed Rev 13 against `FunHouse` (`HEAD ca904ad` + uncommitted `../gradle/libs.versions.toml` bump to Kotlin `2.5.0` / Compose `1.13.0`) on Apple Silicon (`Xcode 27.2`). Verified `compileKotlinIosSimulatorArm64`, `:composeApp:linkDebugFrameworkIosSimulatorArm64`, `:composeApp:compileDebugKotlinAndroid`, `:composeApp:compileKotlinDesktop`, `:composeApp:compileKotlinWasmJs`, and `:feature:funhouse-engine-kotlin:desktopTest` (27/27 passed) — BUILD SUCCESSFUL. Updated `7.5` / `7B` (`iOS-1`), noted `run-on-device.sh` at repo root, specified pre-change commit `3d6ae23` for `M10`, tagged `7B` items as agent-executable vs. code-owner-only, and completed `FIN-1` references. |
| 2026-12-07 | 15 | Execution agent | Executed `compileKotlinIosArm64` (`BUILD SUCCESSFUL`), generated `../iosApp/iosApp.xcodeproj` via `xcodegen`, built and launched `iosApp` on `iPhone 17 Pro` Simulator (`** BUILD SUCCEEDED **`, `com.gepetto.gamescollection` running cleanly), marked `7.5` and `iOS-1` `[x]`, `iOS-2` `[~]`, and marked `WEB-1` / `M8` bypassed per user instruction. |
| 2026-12-07 | 16 | Execution agent | Installed debug APK on connected `Pixel 6` (Android 17) via `./gradlew :composeApp:installDebug` and launched Desktop via `./gradlew :composeApp:run`. Verified `Pixel 6` hosting *Space Station Aegis*: subtitle `Hosting · 192.168.9.84:8082 · 1 player`, `adb shell ss -ltn` bound strictly to `[::ffff:192.168.9.84]:8082`, `dns-sd -B _funhouse-game._tcp` advertising `aegisquest_dddfmm`, and Desktop `DiscoveryHelper` (JmDNS) resolving `aegisquest_dddfmm -> 192.168.9.84:8082`. |
| 2026-12-07 | 17 | Execution agent | Code owner confirmed Android and Desktop checks passed (`5.6`, `6.6`, `AND-1`–`AND-4`, `DSK-1`–`DSK-2`, `M1`–`M7`, `M10`–`M15`). Remaining: `iOS-2` physical iPhone (`./run-on-device.sh`), `iOS-3` / `M9` (iOS Simulator ↔ Desktop & iPhone cellular), and `7.7` (`FIN-1`) sign-off. |
| 2026-12-07 | 18 | Execution agent | Ran `./run-on-device.sh 00008140-000408822646801C` (`** BUILD SUCCEEDED **` in 5 min 17 s); installed and launched `com.gepetto.gamescollection` on physical `iPhone 16 Pro Max`. Marked `iOS-2` `[x]`. |
| 2026-12-07 | 19 | Execution agent | Verified on physical `iPhone 16 Pro Max`: after granting the first-time iOS Local Network permission and tapping **Search again**, iPhone discovered and joined the `Pixel 6` host (`192.168.9.84:8082`), and manual **Enter address** (`KeyboardType.Uri`) also connected. |
| 2026-12-07 | 20 | Execution agent | **Phase 7 done (`7.7` / `FIN-1`)**: code owner confirmed iOS hosting works fine (`iOS-3` / `M9` complete). **Verified**: all automated tests (`:feature:funhouse-engine-kotlin:desktopTest` 27/27, `:feature:wander-engine-kotlin:desktopTest`), all target builds (Android debug/release, Desktop, WasmJs, iOS Simulator + Arm64 device), and manual matrix `M1`–`M7`, `M9`–`M15`. **Not executed / deferred**: `M8` (Web, bypassed per code owner), `0.3` (optional baseline capture), and Phase 8 (`8.1`–`8.3` iOS Bonjour, deferred per OD-3). |
| 2026-12-07 | 21 | Execution agent | Added `prewarmLocalNetworkPermission()` (`util/ConcurrencyHelpers.kt` expect + 4 actuals, called from `FunHouseIntentProcessor` on entering `MultiplayerLobby`) so iOS triggers the Local Network permission prompt on the `CHOOSE` screen before **Join a game** starts the 3 s subnet scan. Re-verified `:feature:funhouse-engine-kotlin:desktopTest` (27/27) and all target compilations (`BUILD SUCCESSFUL`). |

---

## 11. Bug, blocker and issue tracker

| ID | Phase / Component | Description | Status | Workaround / Resolution |
|---|---|---|---|---|
| BUG-001 | Baseline / engine | A client that fails to join (for example, the host runs another game) starts hosting without telling the user. | Fixed in Phase 4 (`4.3`) | Remove the fallback in `startClient.onClose`; report `Failed`. |
| BUG-002 | Baseline / engine | On Android and iOS, the printed host IPs and the subnet scan include mobile-data interfaces (`rmnet*`, `pdp_ip*`). | Fixed in Phases 2 & 4 | `getLanIpv4Addresses()`. |
| BUG-003 | Baseline / sockets | Java-WebSocket server bind errors (port in use) are only printed as a stack trace; the host player still starts. | Fixed in Phases 3 & 4 | `onStartResult`; player 1 starts only after the server starts. |
| BUG-004 | Baseline / web socket | `GameSocketWasm` calls `onClose` from both `onerror` and `onclose`, so it can be called twice. | Fixed in step 3.2 | Guard with a flag. |
| BUG-005 | Baseline / engine | NSD registers the host with `playerNickName` (often empty → "Host"), not the player handle. | Fixed in step 5.5 | Use `currentSettings.playerHandle`. |
| BUG-006 | Baseline / engine | `JoinRequest` matches reconnects across *all* players (`players.values.find { it.handle == pHandle }`), including Player 1 (the host). A client with the same handle hijacks `playerIndex = 1`, interrupts `Player_1_Thread`, and leaves `onlineCount()` at 1 (breaks `testJoinConnects` and M1 on same Mac). | Fixed in Phase 4 (`4.3`, D-10, D-15) | ~~Match only offline remote players (`index > 1 && online == 0 && handle == pHandle`);~~ (Rev 3, D-15 / `BUG-017`) Match only remote players with no live connection (`index > 1 && !clientSessions.containsKey(index) && handle == pHandle`); also use `currentSettings` instead of `Settings.restore()` in `startClient`/`startServer` (Rev 3: and `loadDatabase`, `BUG-016`). |
| BUG-007 | Baseline / engine | `loadDatabase()` runs on `Player_1_Thread` after `server.start()`, so an early `HostInfoRequest` sees `gameTitle = "Game Collection"` and an early `JoinRequest` crashes on empty `gameStarts` / `totalGoals == 0`. | Fixed in Phase 4 (`4.3`, D-8) | Run `loadDatabase()` in `startServer()` before `server.start(...)`. |
| BUG-008 | Baseline + Rev 1 plan / MVI | Asynchronous `onClose` terminal output can overwrite `MultiplayerLobby` 20 ms after `Failed`; player join/leave or terminal output while viewing `GameHelpState`, `AboutGameState` or `GameNotes` yanks the screen back to `TextGamePlay`; `NotesExited` uses `popState()` with stale text/status. | Fixed in Phases 4 & 6 (`4.3`, `6.5`, D-11) | Track `gameSessionId`, suppress disconnect print when `!joinedSuccessfully`, emit `TextGamePlay` only when already on a gameplay screen, and refresh state in `NotesExited`. |
| BUG-009 | Baseline + Rev 1 plan / Android | `AndroidManifest.xml` lacks `ACCESS_NETWORK_STATE` (needed by `ConnectivityManager`) (Rev 3 correction: the app's own manifest lacks it, but the merged manifest already gets it from a library, so `ConnectivityManager` works today; the explicit line only removes the dependency on that library); `NsdHelper` resolves IPv6 `fe80::...%wlan0` addresses that throw `URISyntaxException` in `URI("ws://...")`; `DiscoveryHelperAndroid` casts `applicationContext` unsafely. | Fixed in Phases 2 & 5 (`2.2`, `5.1`) | Add `ACCESS_NETWORK_STATE`, wrap `ConnectivityManager` in `try/catch`, prefer `Inet4Address` (`hostAddresses` API 34+) or TXT `ip`, and use safe context cast. |
| BUG-010 | Rev 1 plan / `HostProbe` | Rev 1 specified a non-`suspend` `probeHostInfo` waiting on `GcQueue.take()` (which is `suspend`) with a timer `gcThread` (`gcSleep` is a no-op on Web; iOS `gcThread` allocates an 8 MB `NSThread`). | Plan fixed in Rev 2 (5.5, 5.7, D-9); Rev 2 fix itself corrected in Rev 3 (`BUG-014`, D-13) | `suspend fun probeHostInfo` with `withTimeoutOrNull`; `delay(5_000)` in `HostBrowser`. (Rev 3: wait on `CompletableDeferred`, not `GcQueue.take()`.) |
| BUG-011 | Rev 1 plan / Windows LAN | On Windows, virtual adapters (Hyper-V, WSL, VirtualBox, VPN) use generic `iface.name` (`eth2`) and would outscore or tie Wi‑Fi without checking `iface.displayName`. | Plan fixed in Rev 2 (5.3) | Filter virtual/VPN keywords on `"$interfaceName $displayName"`. |
| BUG-012 | Rev 1 plan / discovery + tests | (a) iOS Simulator binds `<Mac LAN IP>:8082` without Bonjour while Desktop on the same Mac skips its own LAN IP in `scanSubnetForHosts` (breaks M9); (b) `MultiplayerStringsTest` used `../shared/...` instead of `../../shared/...`. | Plan fixed in Rev 2 (5.7, 8.1, D-12) | Probe `getLanIpv4Addresses()` in `HostBrowser` step 2; use `../../shared/common/src/commonMain/composeResources` in `MultiplayerStringsTest`. |
| BUG-013 | Baseline / Android release | `../composeApp/proguard-rules.pro` does not keep `com.funhouse.feature.funhouseenginekotlin.net.**`~~, so R8 minification in `release` can rename `NetworkMessage` subclasses and break the polymorphic `"type"` discriminator~~. (Rev 3 correction: the serialization plugin writes serial names as string constants at build time, so R8 renaming does not change `"type"`. The real, smaller risk is R8 removing generated serializers.) | Fixed in Phase 4 (`4.1`); checked by M12 | Add `-keep class com.funhouse.feature.funhouseenginekotlin.net.** { *; }` to `proguard-rules.pro` as cheap protection; check a release build with M12. |
| BUG-014 | Rev 2 plan / `HostProbe` | D-9 waited with `withTimeoutOrNull(timeoutMs) { queue.take() }`. On Android and desktop `GcQueue.take()` calls the blocking `LinkedBlockingQueue.take()`, which coroutine cancellation cannot stop, so the timeout never fires and a host that accepts the socket but never answers hangs the probe. | Plan fixed in Rev 3 (5.5, D-13) | `CompletableDeferred` completed from the socket callbacks, awaited inside `withTimeoutOrNull`; test `testProbeTimesOutOnSilentHost`. |
| BUG-015 | Rev 2 plan / LAN addresses | `expect fun getLanIpv4Addresses` / `bindServerToLanAddressOnly` were in `net/LanAddresses.kt` (package `…net`) but the `actual`s in `util/ConcurrencyHelpers.kt` (package `…util`). This does not compile. | Plan fixed in Rev 3 (5.3, D-14) | Declare the `expect`s in the common `util/ConcurrencyHelpers.kt`. |
| BUG-016 | Baseline + Rev 2 plan / engine | `loadDatabase()` calls `Settings.restore()` (about line 808), which replaces `currentSettings`. Rev 2 moved `loadDatabase()` into `startServer()` (D-8) but replaced only the calls in `startClient` / `startServer`; in `MultiplayerHostJoinTest` the remaining call resets `playerHandle = "Tester"`, so `testJoinConnects` would not test the same-handle case. | Fixed in Phase 4 (`4.3`) | Use `currentSettings` in `loadDatabase()`; `testJoinConnects` asserts the handle before the join. |
| BUG-017 | Baseline + Rev 2 plan (D-10) / engine | Saved games keep remote players with `online = 1`. After a host restore, the D-10 match (`online == 0`) never finds a returning player, who gets a second entry at a new start position; `onlineCount()` and `PLAYERS` count players who are not connected; `restoreGame` `players.clear()` drops a client that joined before Player 1 restored. | Fixed in Phase 4 (`4.3`, D-15, D-25) | Match and count by `clientSessions`; set restored remote players offline; keep live players during a restore; test `testRejoinReusesRemotePlayer`, manual M15. |
| BUG-018 | Rev 2 plan / tests | `MultiplayerHostJoinTest` left `autoSave` / `autoRestore` on, so a second run restores the first run's save from `build/testfiles`; the socket and `runBlocking` tests were in `commonTest`, which also compiles for `wasmJs`. | Plan fixed in Rev 3 (8.1, D-16) | Turn both settings off in the test; put `MultiplayerHostJoinTest` and `MultiplayerStringsTest` in `src/desktopTest`. |
| BUG-019 | Rev 2 plan / engine | 5.6 step 4 did not set `isClient`. `sendCommand()` would put a joined client's commands into its own local queue, and the reused engine object could keep a value from an earlier session. | Plan fixed in Rev 3 (5.6) | Set `isClient` in every role branch; test `testClientCommandReachesHost`. |
| BUG-020 | Rev 2 plan / MVI | 5.8 used `manualEntryWasUsed` without defining it, had no state for the address/port validation errors, and sent one action per keystroke (`MpManualAddressChanged`), which pushes one state per keystroke onto Circum's stack. | Plan fixed in Rev 3 (5.8, D-17) | `lastJoinWasManual`, `addressError` / `portError`, field text in the composable, `MpManualConnect(address, port)`. |
| BUG-021 | Baseline + Rev 2 plan / settings | The processor's `settings` and `currentSettings` can be different objects (`ToggleVoice`). Rev 2 saved the last join address "to `settings` and `currentSettings`" without saying which one to save; `settings.save()` would write an old player handle and make `currentSettings` point to it. | Plan fixed in Rev 3 (4.3, 5.8, D-18) | Set the values on `currentSettings`, call `currentSettings.save()`, copy them into `settings` without saving. |
| BUG-022 | Baseline / MVI | `updateState` calls `setState` from engine threads, while Circum's state stack is an unsynchronized `ArrayDeque`; Rev 2 also did not say that `GameResumeClicked` must register the callback with the current session ID, or that `onCleared()` must stop the `HostBrowser`. | Fixed in Phase 6 (`6.5`, D-19) | All terminal text through `TerminalTextReceived` (runs on the main thread); session ID in `GameResumeClicked`; `hostBrowser?.stop()` in `onCleared()`. |
| BUG-023 | Rev 2 plan / discovery | `HostBrowser` step 2 probed `10.0.2.2` "on Android", but common code has no Android check; every candidate got a full WebSocket probe; a host on the same computer was listed twice (`127.0.0.1` and its LAN address). | Plan fixed in Rev 3 (5.7, D-20, D-21) | Probe `10.0.2.2` on all non-web platforms; check the port with `isHostPortAvailable` first; remove duplicates by `HostInfo.hostId`. |
| BUG-024 | Rev 2 plan / lobby | On a phone without Wi‑Fi, **Host** opened the game screen and then went back to the lobby with `NO_WIFI`. | Plan fixed in Rev 3 (4.5, 5.8, D-22) | Check in `MpHostChosen` before starting the engine; keep the engine check. |
| BUG-025 | Baseline + Rev 3 plan / validation + sockets | Manual address validation (`"IPv4 or host name with no spaces"`) accepts malformed IPs (`192.168.1.999`, `192.168.1`) and `192.168.1.20:8082` / `ws://...`; synchronous `URISyntaxException` / JS `SyntaxError` in `GameSocketClient.connect` kills `GameNetworkInitThread` before `onClose` fires, freezing `"Connecting to …"`; `GameSocketIos.connect` leaks `scope` (`SupervisorJob`) when a connection ends without `close()`. | Plan fixed in Rev 4 (4.3, 5.4, 5.8, 8.1, D-23) | Strict IPv4 (when digits/dots only) + RFC-1123 hostname validation; `try/catch` calling guarded `onClose` in `GameSocketClient.connect`; `scope.cancel()` in `GameSocketIos.connect` `finally`. |
| BUG-026 | Baseline + Rev 3 plan / engine | `stopNetwork()` never resets `isClient = false`, and 5.6 step 4 sets `isClient` after the handle prompt; if a prior session was `Join`, `sendCommand()` drops handle input (`clientSocket == null`) and deadlocks `getLineForPlayer(1)`. | Plan fixed in Rev 4 (5.6, D-24) | Reset `isClient = false` in `stopNetwork()` and at the start of `start()` before the handle prompt. |
| BUG-027 | Baseline + Rev 3 plan (D-15) / engine | `autoRestore` and Player 1 initialization ran on `Player_1_Thread` *after* `server.start(...)` outside `gcSynchronized(this)`, racing early `HostInfoRequest`/`JoinRequest` and letting a saved `"Host"` handle overwrite `players[1].handle`; D-15 also overwrote restored remote players with pre-restore live entries during manual `restore`. | Plan fixed in Rev 4 (4.5, 5.6, 8.1, D-25) | Run Player 1 init / `autoRestore` in `startServer()` before `server.start(...)` (`player1InitializedForSession`), sync `players[1]?.handle`, keep restored entries on manual `restore`, and add `testRestoreSetsRemotePlayersOfflineAndAllowsRejoin`. |
| BUG-028 | Rev 3 plan / engine | 5.6 step 5 omitted `address` and `port` in `setStatus(Failed(...))` on `JoinResponse(success = false)`, leaving `mp_error_wrong_game` without host/port and **Change address** blank. | Plan fixed in Rev 4 (5.6, 8.1) | Pass `Failed(reason, address, port, msg.errorMessage ?: "")`; assert in `testJoinWrongGame`. |
| BUG-029 | Baseline + Rev 3 plan / sockets + engine | Unshared `onStartResult` flag allows post-start `onError(null, ex)` to emit `Failed` and hide the host subtitle; `WebSocketServer.stop()` (`stop(0)`) returns before releasing the listening port (`BindException` on quick restarts and test port reuse); `stopNetwork()` closes sessions before `clientSessions.clear()`, letting async `onClose` overwrite `Idle` with `Hosting`. | Plan fixed in Rev 4 (5.4, 5.6, D-26) | Share one `AtomicBoolean` across `onStart`/`onError(null)`/`catch`; `server?.stop(500)` on JVM/Android; clear `clientSessions` first in `stopNetwork()` and guard `onClose` with `networkActive`. |
| BUG-030 | Baseline + Rev 3 plan / discovery | `InetAddress.getByName(null)` returns `127.0.0.1` on Desktop when LAN IPs are empty; unserialized `JmDNS` start/stop can leak multicast sockets; `NsdHelper.registerService` leaks zombie registrations on `newhandle` re-register, `NsdHelper` queue stalls if `onResolveFailed`/`catch` does not advance it, and `newhandle` runs in single-player unless guarded. | Plan fixed in Rev 4 (5.6, 5.7, D-27) | Null-check LAN IP before `getByName`; single-thread executor + active flag for JmDNS; unregister-before-register and queue-advance on failure in `NsdHelper`; multiplayer guard on `newhandle` re-register. |
| BUG-031 | Rev 3 plan / `HostBrowser` | Multiple `gcThread`s allocate 8 MB `NSThread`s on iOS; D-20 / 5.7 / 5.4 disagreed on `isHostPortAvailable` scope; TCP scan beating mDNS dropped NSD `hostHandle` on `NoAnswer` hosts; multi-homed hosts with two private IPs shared one `hostId`. | Plan fixed in Rev 4 (5.7, 7, D-27) | One scan `gcThread` + one `CoroutineScope`; `isHostPortAvailable` in step 2 only; merge late mDNS handle on `NoAnswer`; keep at most one entry per non-null `hostId`. |
| BUG-032 | Baseline + Rev 3 plan / MVI | `startTextGame` only emitted `TextGamePlay`, breaking all 4 Wander games (`composableTextGame = false` → `NativeTextGamePlay`) once `updateState` is removed; `MpManualEntryOpened` and `MpSearchAgain` lacked flow specs; `InterruptedException` during `Thread.sleep(printDelay)` is swallowed by `BaseKotlinGame.myPrintf`, clearing thread interrupt status and re-emitting unformatted `fmt`. | Plan fixed in Rev 4 (5.8, D-28) | Branch on `game.composableTextGame` in `startTextGame`; catch `InterruptedException` and re-interrupt; specify `MpManualEntryOpened`, `MpSearchAgain` and `JOIN → CHOOSE` cleanup. |
| BUG-033 | Rev 3 plan / UI + iOS keyboard | iOS `KeyboardType.Number` has no `.` key (and `Decimal` types `,` in `de/es/fr/it/pt`); `GcAdaptiveScaffold` with `customNav = null` draws an empty 80 dp nav bar/rail; unscrollable lobby clips buttons in landscape/IME; 14 sp 1-line subtitle clips `:8082 · N players` on 360 dp portrait phones; three `Preview` annotations exist on classpath. | Plan fixed in Rev 4 (4.2–4.4, 5.8, D-23, D-28) | `KeyboardType.Uri` for address; `customNav = NavigationSuiteType.None`; `verticalScroll` + `imePadding()`; `12.sp` compact + 2 lines portrait on subtitle; `androidx.compose.ui.tooling.preview` imports. |
| BUG-034 | Baseline + Rev 3 plan / strings + tests | Escaped apostrophes (`\'`) in Compose `strings.xml` show literal backslashes on Desktop, iOS and Web; `MultiplayerHostJoinTest` left `currentSettings.currentGame` unreset (breaking `testJoinWrongGame`), did not wait for `Hosting(..., 1)` before rejoining in `testRejoinReusesRemotePlayer`, and sent `"look"` into the `"Would you like instructions?"` prompt in `testClientCommandReachesHost`. | Plan fixed in Rev 4 (6, 8.1, 9, D-28) | Forbid `\'` (assert in `MultiplayerStringsTest`); reset `currentGame = null`, wait for `Hosting(..., 1)` on rejoin, and dismiss instructions prompt before `"look"`. |
| BUG-035 | Baseline / engine | `GengameKotlin` only installed its `super.registerTerminalCallback` client-routing wrapper inside `registerTerminalCallback(cb)`. If a headless/test host started without calling `registerTerminalCallback`, `myPrintf` on `Player_2_Thread` dropped output instead of calling `sendToClient(idx, text)`. | Fixed in Phase 4 (`4.3`) | Install the terminal routing wrapper in `GengameKotlin.init` as well as in `registerTerminalCallback`. |
