# FunHouse Player Name Command & Permanent Settings Plan (Living Document)

**Status (Rev 5, 2026-12-20):** Phases 0–4, Steps 5.1, 5.3, 5.5, and `BUG-013` fix complete. All new and targeted tests pass; Android, Desktop, Web (`wasmJs`), and `:composeApp:assembleDebug` build cleanly. All changes are left **unstaged** in the working tree for owner review (`R-2`).
- **Baseline code commit:** `c13c734` (`versionName = "2.1.79"`, `versionCode = "179"` in `../gradle/libs.versions.toml`). `HEAD` is `835617e`.
- **Completed:** Phase 0 (`Step 0.1`), Phase 1 (`Steps 1.1–1.3`), Phase 2 (`Steps 2.1–2.3`), Phase 3 (`Steps 3.1–3.2`), Phase 4 (`Steps 4.1–4.4`), and Phase 5 (`Steps 5.1, 5.3, 5.5`).
- **Remaining / environment notes:**
  - `Step 5.2` (iOS compile check `compileKotlinIosSimulatorArm64 compileKotlinIosArm64`): skipped on this `macos-x86_64` host because Kotlin/Native disables iOS targets on Intel Mac (`BUG-012`). Run on an Apple Silicon Mac before release.
  - `Step 5.4` (manual desktop UI check via `./gradlew :composeApp:run`): left for the owner.
- **Active blocker / handoff note:** None for code implementation. Review unstaged changes, run `Step 5.2` on arm64 Mac and `Step 5.4` manually if desired. Do **not** fix `BUG-006` (deferred by the owner).

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths in this document are relative to `~/valdetaro/FunHouse` unless prefixed with `~/`.

---

## How to Use and Maintain This Living Document

Every agent working on this task **must** treat this file as a live state machine and handoff log so another agent can pick up and continue at any moment:

1. **Before writing code:**
   - Read the **Status** header above, **§1 (Context & Confirmed Requirements)**, **§2 (Hard Rules & Architectural Decisions)**, the end of **§8 (Change & Progress Log)**, and every row in **§9 (Bug & Issue Tracker)**.
   - Run the baseline check in **Step 0.1** to confirm `git status`, `HEAD`, and file line counts before editing anything. Do not revert or touch any pre-existing owner edits.
2. **During execution:**
   - Work sequentially from the first unchecked checkbox (`- [ ]`) in **§6 (Step-by-Step Execution Checklist)**.
   - Complete each step, run its verification command, and immediately mark its checkbox `- [x]` in this file.
   - **Log every plan modification or completed phase** by appending a row to **§8 (Change & Progress Log)** and incrementing `Rev N` in the **Status** header at line 3.
   - **Log every bug, compile error, test failure, or unexpected platform quirk** in **§9 (Bug & Issue Tracker)** using the next sequential ID (`BUG-011`, `BUG-012`, ...). Log the issue **even if you fix it immediately in the same step**, recording phase/step, symptom, root cause, fix, affected files, and status.
3. **When pausing, blocked, or finishing a session:**
   - Update the **Status** header at line 3 with the exact current step, modified files in the working tree, verification commands that passed, and what the next agent (or owner) must do next.
   - Run the repository hygiene check in **Step 5.5** so no transient test artifacts or staged changes remain.

---

## 1. Context, Root-Cause Analysis & Confirmed Requirements

### 1.1 Problem Statement
Players in the 12 FunHouse engine games (*FunHouse*, *Island*, *Space Station Aegis*, *Steam Boat*, *Pinocchio*, *Peter and the Lost Boys*, *Robin Hood*, *Winnie's Hunny*, *Nutcracker and the Mouse King*, *The Wonderful Wizard of Oz*, *The Adventures of Gulliver*, and *Alice's Adventures in Wonderland*) need an intuitive in-game command to change their player name, and that change must become **permanent in the app's Settings** (`settingsSaved.json`) across single-player, multiplayer host, and multiplayer joined-client sessions.

### 1.2 Baseline Root Causes Discovered (Pre-Logged in §9 as `BUG-001`–`BUG-008`)
1. **Unintuitive command hidden from in-game `help`:** `GengameKotlin.kt` (lines 1017–1086) intercepts `newhandle <name>`, and the 12 `.md` help files list `newhandle NAME`, but `printInstructions()` (`help` / `?`, lines 1111–1126) omits it completely, and typing `name <new_name>` fails in the parser (`"I don't understand the word ..."`).
2. **Split player name fields in `Settings` (`BUG-001`):** `Settings.kt` has both `playerNickName` and `playerHandle`. The Home Profile/Settings UI (`composeApp/.../ui/main/SettingsContent.kt`), `SettingsBanner.kt`, `BaseKotlinGame.kt`, `Blackjack.kt`, and `HangmanKotlin.kt` read and write **`playerNickName`**, whereas `GengameKotlin.kt` reads and writes **`playerHandle`**. Consequently, changing the name inside the FunHouse engine never updates the name shown in the app's Profile/Settings UI, and setting a name in the Profile/Settings UI is ignored by `GengameKotlin` at game startup (`if (settings.playerHandle.trim().isEmpty())` still prompts for a handle). Also, `Settings.restore()` sanitizes `"Unknown"` into `currentSettings` via `.copy(...)` (line 56) but returns the unsanitized `result` (line 61).
3. **Multiplayer joined clients never persist name changes locally (`BUG-002`):** When a joined player (`isClient == true`) submits a command, `GengameKotlin.sendCommand` forwards `NetworkMessage.SubmitCommand` over WebSocket to the Host. On the Host, `playerIndex != 1`, so `settings.save()` is skipped (rightfully, on the host device), and the **client device's** `settingsSaved.json` is never updated. As a secondary bug, if that client disconnects and rejoins, reconnect slot matching (`GengameKotlin.kt` line 750: `it.handle == pHandle`) fails because the client reconnects with its old `Settings` name.
4. **Save/restore & `PlayerInstance` initialization bugs (`BUG-003`):**
   - `getPlayer()` (lines 131–144) leaves Player 1's `gender`, `description`, and `infoGiven` at `""`, `""`, and `0`, causing other players in the same room to see `"There is an individual here. No description except there is a '1' tattooed in."` for the Host.
   - Single-player `autoRestore` (line 948) and manual `restore` (`restoreGame()`, lines 2191–2197) overwrite `players[1].handle` with whatever stale handle was stored inside `.sav.json`.
   - `newhandle` `continue`s at line 1085 before `if (autoSave == 1) saveGame(silent = true)` at line 1105, leaving `.sav.json` out of date if the player exits immediately after renaming.
5. **Stale `settings` snapshot in `FunHouseIntentProcessor` (`BUG-004`):** `FunHouseIntentProcessor` snapshots `var settings = Settings.restore()` at initialization (line 48). When the user later toggles voice in-game (`FunHouseAction.ToggleVoice`, lines 542–556), `settings = settings.copy(usingVoice = ...); settings.save()` makes the stale snapshot the new `currentSettings` and writes it to `settingsSaved.json`, wiping out any in-game or Profile name change (and wallet changes) made during the session. Line 555 then replaces `currentSettings` with yet another copy. Separately, the 9 reads of `settings.usingVoice` (lines 94, 104, 237, 247, 325, 336, 383, 599, 608) go stale when voice is toggled from `SettingsBanner` or `SettingsContent`, which change `currentSettings.usingVoice` directly. *(Correction in Rev 2: `saveLastJoinAddress` (line 649) does **not** overwrite `currentSettings`; it saves `currentSettings` correctly and only updates the processor's local copy.)*
6. **Returning players are matched only by name (`BUG-008`):** On `JoinRequest`, the host finds a returning player's sleeping slot with `it.handle == pHandle` (line 750). If the player changed the name while not connected (Profile screen, single-player game, Blackjack, Hangman), or if the host restarted from a save made before an in-game rename, the name does not match. The player gets a new empty slot, and the old slot (position, points, carried objects) stays "Sleeping". Unifying the name across the app (decision 3) makes this case more likely, so a permanent player ID is added (decision 4).
7. **Names longer than the limit can enter from other paths (`BUG-007`):** The engine's first-start prompt (`"Please enter your player handle:"`, lines 411–425), the Profile text field (`SettingsContent.kt`), Blackjack, and Hangman accept names of any length. Without a shared limit these bypass `MAX_PLAYER_NAME_LENGTH` (D-4).

### 1.3 Owner-Confirmed Design Decisions
1. **Command keyword:** Primary command is **`name <new_name>`**, keeping **`newhandle <new_name>`** as a backwards-compatible alias. Typing `name` (or `newhandle`) with no argument prints the player's current name and usage.
2. **Character role & description (`HandleType` / `HandleDescription`):** **Keep current.** Changing the player's name preserves the player's existing role (`player.gender` / `settings.handleType`) and description (`player.description` / `settings.handleDescription`), only assigning a random genre-matching one if currently blank.
3. **Unified player name across the app:** Unify and synchronize `playerNickName` and `playerHandle` in `Settings` so the Home Profile/Settings screen, `SettingsBanner`, all 12 FunHouse engine games (Single-Player, Host, and Joined Client), *Blackjack*, and *Hangman* all share one permanent player name in `settingsSaved.json`. On upgrade, when both fields are set and differ, `playerHandle` (the engine name) wins (D-2). *(Kept as planned in Rev 2; the owner may change the precedence before execution.)*
4. **Permanent player ID (Rev 2):** Each device gets a permanent random `Settings.playerId`. Joined players send it in `JoinRequest`, the host stores it in the player's slot (`PlayerInstance.playerId`, also in the save file), and the host matches returning players by ID first and by name only as a fallback. This keeps a player's slot and game state after a rename made while not connected. It must stay compatible with games, save files, and apps from before the change (D-9, D-10, §4.5).
5. **Deferred (Rev 2):** A host `restore` reloads every slot from the save file, so it brings back old names of players who are still connected (`BUG-006`). This exists today. **Do not fix it in this plan.**

### 1.4 Out of Scope
- Modifying any game engine other than `:feature:funhouse-engine-kotlin` (except routing `Blackjack.kt` and `HangmanKotlin.kt` through the unified `Settings` name so they stay unified with `playerHandle`).
- Modifying `FunHouseLegacy` or `GepettoLabs` libraries.
- Bumping `versionCode` / `versionName` in `../gradle/libs.versions.toml` (owner responsibility).
- `BUG-006` (host `restore` reverts connected players' names). Pre-existing, deferred by the owner.
- Rejecting duplicate names at join time (`JoinRequest`). Pre-existing behavior; only the `name` command checks duplicates.
- Translating the 12 game help files: they exist only in English (no `_de`/`_es`/`_fr`/`_it`/`_pt` copies), so workspace Rule 6 does not apply to them. Do not edit the draft copies under `.artifacts/*/drafts/`.

---

## 2. Hard Rules & Architectural Decisions

### 2.1 Hard Rules (from Workspace & Project `../.agents/AGENTS.md`)
- **R-1 — Strict scope:** Touch only the files listed in **§3 (File Map)**. Do not add unrequested features or refactor unrelated modules. Existing tests that are not in §3 (for example `MultiplayerHostJoinTest.kt`) are regression tests: they must pass **without edits**.
- **R-2 — Never stage, commit, or push:** Never run `git add`, `git commit`, or `git push`. Leave all modified and new files unstaged in the working tree for owner inspection.
- **R-3 — Logging via `GcLog` only:** Use `club.gepetto.GcLog` (`GcLog.d`, `GcLog.w`, `GcLog.e`) for all logs. Never use `println`, `android.util.Log`, or `Timber` in production or new test code.
- **R-4 — KMP compatibility:** Keep common logic in `commonMain` free of platform-specific APIs that lack shims on `wasmJs` and `ios` (`../shared/common` provides shims only where already declared).
- **R-5 — Testing discipline:** Use `kotlin.test` (`@Test`, `assertEquals`, `assertTrue`, `assertFalse`). Place all temporary test files inside the module's `build/testfiles/` (`~/valdetaro/.agents/AGENTS.md` Rule 15 — never at module root or inside `composeResources`). New tests use their **own subfolder** (`build/testfiles/player_name/` in the engine module, `build/testfiles/settings_sync/` in `composeApp`) and delete only that subfolder, because `MultiplayerHostJoinTest.setUp()` deletes the whole `build/testfiles/` folder. Always set `AppData.packageFolder` to that subfolder **before** any `Settings.restore()`, `save()`, engine start, or `FunHouseIntentProcessor` construction: its default is `""`, and on desktop `File("", name)` resolves to `/name`, where writes fail silently. Wrap all mutations of `AppData.packageFolder` and `currentSettings` in `try-finally` blocks (`Rule 5`). If a pre-existing test fails, assume new code caused it first (`Rule 0`).
- **R-6 — Build verification:** Always use `./gradlew`. Compile/check Android, Desktop, Web (`wasmJs`), and iOS targets, plus `:composeApp:assembleDebug`, without running plain `./gradlew assemble` (to avoid building release variants).
- **R-7 — Technical writing (ASD-STE100):** All user-facing help text (`.md` files, `printInstructions()`, and `../.docs/HOW_IT_WORKS.md`) must follow ASD-STE100 Simplified Technical English and never use LaTeX/KaTeX syntax.
- **R-8 — Preserve `FunHouseIntentProcessor` no-arg constructor:** Desktop/iOS/Web Koin (`single { FunHouseIntentProcessor() }`) and Android `ViewModelProvider` reflection require every primary-constructor parameter on `FunHouseIntentProcessor` to have a default value.

### 2.2 Architectural Decisions

| ID | Decision | Rationale |
| :--- | :--- | :--- |
| **D-1** | Add `const val DEFAULT_SETTINGS_FILE = "settingsSaved.json"`, `const val MAX_PLAYER_NAME_LENGTH = 24`, `internal fun normalizeStoredPlayerName(raw: String): String`, `fun effectivePlayerName(): String`, and `fun updatePlayerName(newName: String, filename: String = DEFAULT_SETTINGS_FILE)` to `shared/common/.../models/Settings.kt`. `normalizeStoredPlayerName` strips control characters (`< 32` / `127`), collapses whitespace runs to single spaces, trims, and caps at `MAX_PLAYER_NAME_LENGTH` (safety net for upgraded files, Profile paste, Blackjack, and Hangman). | Provides a single source of truth that normalizes and synchronizes both `playerNickName` and `playerHandle` and persists to disk. Keeping both JSON fields populated preserves backwards compatibility with existing `settingsSaved.json` files and every game module reading either field (`BUG-001`, `BUG-007`). |
| **D-2** | Update `Settings.restore(filename)` and `Settings.save(filename)` so: (a) `"Unknown"` is sanitized to `""` on the returned `Settings` object itself; (b) `val unified = s.effectivePlayerName()` populates both `playerNickName` and `playerHandle` (capped and normalized); (c) global `currentSettings` is reassigned only when `filename == DEFAULT_SETTINGS_FILE`; and (d) `save(filename)` calls `saveTextToFile` only when `isWebTarget || AppData.packageFolder.isNotEmpty()`. | Fixes `BUG-001` and caps legacy over-length names on upgrade, fixes `Settings.restore()` returning an unsanitized copy, allows multi-engine unit tests using custom filenames (`host_settings.json`, `client_settings.json`) to save without clobbering global `currentSettings`, and prevents uninitialized-folder tests (such as `MultiplayerWifiCheckTest`) from attempting to write `/settingsSaved.json` at the OS root when `restore()` calls `ensurePlayerId()` (`BUG-010`). |
| **D-3** | **(Rev 2)** Remove the snapshot in `FunHouseIntentProcessor`: replace `var settings = Settings.restore()` with `init { Settings.restore() }` (same position, so it still runs before `getGamesList()`) plus a delegating property `var settings: Settings get() = currentSettings; set(value) { currentSettings = value }`. `ToggleVoice` then mutates and saves `currentSettings`; delete line 555. `saveLastJoinAddress` drops its local `copy(...)` line. | One source of truth: `ToggleVoice` can no longer overwrite an in-game `name` change or Profile edit, and all 9 `settings.usingVoice` reads see voice toggles made in `SettingsBanner`/`SettingsContent` (`BUG-004`). No `BackClicked` sync is needed. |
| **D-4** | Parse `name` and `newhandle` identically at the top of the command loop in `GengameKotlin.runGameForPlayer` via `handleNameCommand(playerIndex, rawArg)` before `numMovements++` and before the classic 2-word vocabulary parser. Enforce `MAX_PLAYER_NAME_LENGTH` (24, from `Settings.kt`) with the same `sanitizePlayerNameInput` at the first-start prompt and on the joined player's device, cap the Profile text field at the same length, strip one pair of matching surrounding quotes (`"..."` or `'...'`), reject control characters, collapse internal whitespace runs to single spaces, and in multiplayer reject names already in use (case-insensitively) by another active player. | Allows multi-word or arbitrary player names not in `verbTable`/`nounTable`, avoids charging a movement-point penalty, fits UI banners (`SettingsContent` max 200 dp) and mDNS service names (`<game>_<handle>` <= 63 bytes), and keeps player identities unique for room broadcasts and reconnect matching. |
| **D-5** | **Keep current role & description:** In `handleNameCommand`, retain `player.gender` (`handleType`) and `player.description` (`handleDescription`) when non-blank; generate a random genre-matching `HandleType` / `HandleDescription` **only** when blank. Set `player.infoGiven = 1`. | Matches owner confirmation #2 ("keep current") and fixes `Player 1` showing as an unnamed tattooed individual to other players (`BUG-003`). |
| **D-6** | **Backwards-compatible wire persistence for Joined Clients:** Add optional nullable fields `val updatedHandle: String? = null`, `val updatedHandleType: String? = null`, `val updatedHandleDescription: String? = null` to `NetworkMessage.TerminalUpdate`. When a client (`isClient == true`) runs `name <arg>`, it validates the name **locally** first: invalid or too-long names print the error on the client and send nothing; a valid name is sent as `SubmitCommand("newhandle <cleanName>")` and recorded in `pendingClientRename`; no argument sends a plain `newhandle` (the host prints the current name and usage). On receiving `TerminalUpdate`, if `updatedHandle` is non-blank (new host) — or if `updatedHandle == null`, `pendingClientRename != null`, and `msg.text` confirms legacy `"Your handle "` (old host) — persist the new name to the client's local `Settings` **before** invoking the terminal callback. | Default `Json` omits `null` defaulted properties on the wire, and `NetJson` uses `ignoreUnknownKeys = true`, so New Host <-> Old Client and New Client <-> Old Host remain 100% wire-compatible without adding a new `NetworkMessage` subclass that older peers cannot deserialize (`BUG-002`). Sending `newhandle` (not `name`) works on old hosts too. Local validation keeps an old host (which has no length limit) from accepting a name the client would never save. Persisting before `onNewTerminalDataReceived` eliminates test/UI race conditions. |
| **D-7** | Add `internal var settingsProvider: () -> Settings = { currentSettings }` and `internal var settingsFileName: String = DEFAULT_SETTINGS_FILE` on `GengameKotlin`. | Production code uses `currentSettings` and `"settingsSaved.json"` automatically, while `PlayerNameCommandTest` can run a `Host` engine and a `Client` engine concurrently in the same JVM with isolated `Settings` instances and files under `build/testfiles/` to prove client rename updates client settings without touching host settings (and vice versa). |
| **D-8** | Add `private fun syncPlayer1FromSettings()` in `GengameKotlin` and call it after `Player 1` initialization (`getPlayer()`, `startServer()`, `runGameForPlayer(1)`) and in `restoreGame()` and `restoreLegacyGame()` when `!isClient` (just before their `if (!silent)` block, which holds `describeRoom()`). This touches only Player 1; other slots keep the restore behavior of today (`BUG-006`, deferred). Also trigger `if (!isClient && autoSave == 1) saveGame(silent = true)` after a successful rename. | Ensures `.sav.json` and legacy `.gameengsav` restores never revert the player's permanent `Settings` name, while keeping auto-saved `.sav.json` files up to date (`BUG-003`). |
| **D-9** | **(Rev 2) Permanent player ID:** add `var playerId: String = ""` to `Settings` and `fun ensurePlayerId(filename: String = DEFAULT_SETTINGS_FILE): String` (creates a 16-hex-digit random ID once, saves, returns it); `restore()` calls it. Add optional `val playerId: String = ""` to `NetworkMessage.JoinRequest` and `var playerId: String = ""` to `PlayerInstance` (last field). Joined players send `ensurePlayerId(settingsFileName)` in `JoinRequest`. The host matches a sleeping remote slot **by ID first** (only slots whose `playerId` is not blank), then **by name** (only slots whose `playerId` is blank). On any match with a blank slot ID, the host stores the joiner's ID in the slot (adoption). On an ID match with a different name, the host renames the slot and tells the room. New slots store the joiner's ID. | Keeps the slot (and all game state, §4.5) after a rename made while not connected or after a host restart from an older save (`BUG-008`). The default value `""` must stay in the data class: a random default would give a new ID on every decode of an old file and on every `Settings()` made anywhere. |
| **D-10** | **(Rev 2) Compatibility rules for the player ID:** (a) old save files decode with `playerId = ""` (default), so old slots are matched by name as today and adopt an ID on the first rejoin; (b) an old joined app sends no ID, so the new host matches it by name; (c) an old host ignores the new `JoinRequest.playerId` field (`NetJson.ignoreUnknownKeys`) and matches by name; (d) a blank ID never matches anything; (e) the existing `!clientSessions.containsKey(...)` condition stays on both passes, so a copied `settingsSaved.json` (two devices, one ID) cannot take a connected slot. | Games, save files, and apps from before this change keep working. The only unsolved case is a rename made while not connected **before** the player ever rejoined with the new version (the old slot has no ID yet); that is today's behavior and can happen only once per player. |
| **D-11** | **(Rev 2) Future-proof JSON reading:** `Settings.fromJson` uses `Json { ignoreUnknownKeys = true }`, and `restoreGame()` decodes `GameSaveState` with a lenient `Json { ignoreUnknownKeys = true }`. Writing stays on default `Json`. | Older released versions still reject unknown fields (going back to an older app version would reset settings or skip a save restore), but every later version will ignore fields added in the future. |

---

## 3. File Map (Verified at Baseline Commit `c13c734`; re-verified in Rev 3 at `835617e`)

| Path (relative to `~/valdetaro/FunHouse`) | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/kotlin/models/Settings.kt` | 103 | Add `DEFAULT_SETTINGS_FILE`, `MAX_PLAYER_NAME_LENGTH`, `normalizeStoredPlayerName(...)`, `playerId` + `ensurePlayerId(...)` + `newPlayerId()`, `effectivePlayerName()`, `updatePlayerName(...)`; lenient `fromJson`; fix `restore()` to sanitize `"Unknown"`, unify `playerNickName`/`playerHandle`, and only set `currentSettings` when `filename == DEFAULT_SETTINGS_FILE`; update `save()` to only set `currentSettings = this` when `filename == DEFAULT_SETTINGS_FILE` and skip `saveTextToFile` when `!isWebTarget && AppData.packageFolder.isEmpty()`. |
| `../shared/common/src/commonMain/kotlin/jni/BaseKotlinGame.kt` | 110 | Route `greetings()` through `currentSettings.effectivePlayerName()` and `Companion.updatePlayerName(name)` through `currentSettings.updatePlayerName(name)`. |
| `../shared/common/src/commonMain/kotlin/SettingsBanner.kt` | 67 | Display `currentSettings.effectivePlayerName().ifEmpty { "Player" }` instead of raw `playerNickName`. |
| `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/SettingsContent.kt` | 254 | Initialize `nameInput` from `currentSettings.effectivePlayerName()`; in `onValueChange`, allow input when `it.length <= MAX_PLAYER_NAME_LENGTH || it.length < nameInput.length` and call `currentSettings.updatePlayerName(it)` (keeping raw `nameInput = it` while editing so spaces can be typed naturally); display `currentSettings.effectivePlayerName().ifEmpty { "Player" }` when not editing and sync `nameInput` on `onDone` and edit start. |
| `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt` | 791 | Replace the `settings` snapshot with `init { Settings.restore() }` and a property that delegates to `currentSettings`; simplify `ToggleVoice` and `saveLastJoinAddress` (D-3, `BUG-004`). |
| `../feature/blackjack/src/commonMain/kotlin/jni/Blackjack.kt` | 304 | Check `currentSettings.effectivePlayerName().isEmpty()` on start and call `currentSettings.updatePlayerName(command)` when capturing initial player name. |
| `../feature/hangman-kotlin/src/commonMain/kotlin/jni/HangmanKotlin.kt` | 512 | Read `playerName = currentSettings.effectivePlayerName()` in `restoreStats()` and refresh `playerName = currentSettings.effectivePlayerName()` right after `updatePlayerName(playerName)` in `runGameLoop()`. |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/NetworkMessage.kt` | 56 | Add optional `updatedHandle: String? = null`, `updatedHandleType: String? = null`, `updatedHandleDescription: String? = null` to `NetworkMessage.TerminalUpdate`, and optional `playerId: String = ""` (last parameter) to `NetworkMessage.JoinRequest`. |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/models/Models.kt` | 108 | Add `var playerId: String = ""` as the last field of `PlayerInstance` (D-9). |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` | 2307 | Add `settingsProvider` & `settingsFileName`; unify `effectivePlayerName()` reads; validate the first-start name prompt; add `syncPlayer1FromSettings()`; implement `name` + `newhandle` via `handleNameCommand(...)` (keeping current role/desc, validating input & duplicates, persisting for Host/Single-player & via `TerminalUpdate` for Joined Client, triggering `autoSave`, updating mDNS); client-side name validation; send `playerId` in `JoinRequest`; host matches returning players by ID then name (D-9/D-10); lenient save-file decoding (D-11); replace (not overload) `sendToClient`; add `NAME` to `printInstructions()`. |
| `../shared/common/src/commonMain/composeResources/files/funhouse.md` | 74 | Line 57: replace `* **newhandle** *NAME* - Change your player name.` with `* **name** *NAME* - Change your player name.` |
| `../shared/common/src/commonMain/composeResources/files/island.md` | 75 | Line 56: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/aegisquest.md` | 76 | Line 57: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/steamboat.md` | 88 | Line 67: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/pinocchio.md` | 90 | Line 69: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/peter.md` | 91 | Line 70: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/robinhood.md` | 88 | Line 67: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/winnie.md` | 88 | Line 67: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/nutcracker.md` | 92 | Line 71: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/oz.md` | 93 | Line 72: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/gulliver.md` | 101 | Line 80: same `newhandle` -> `name` help update. |
| `../shared/common/src/commonMain/composeResources/files/alice.md` | 97 | Line 76: same `newhandle` -> `name` help update. |
| `../feature/funhouse-engine-kotlin/src/commonTest/kotlin/com/funhouse/funhouse_engine/NetworkMessageCompatTest.kt` | 121 | Add wire-compatibility tests: default `TerminalUpdate` omits null `updatedHandle*` fields; enriched `TerminalUpdate` round-trips; `JoinRequest` without `playerId` omits the key and the legacy literal decodes with `playerId == ""`; `JoinRequest` with `playerId` round-trips. |
| `../feature/funhouse-engine-kotlin/src/commonTest/kotlin/com/funhouse/funhouse_engine/FunHouseEngineTest.kt` | 249 | Add `assertTrue(receivedOutput.contains("NAME"), ...)` to `testHelpCommand()` only. Leave the existing `println` lines as they are (`R-1`). |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/PlayerNameCommandTest.kt` | **New file** | Unit & integration tests (using `build/testfiles/player_name/` and `try-finally`) for `Settings` unification and player ID, single-player `name`/`newhandle`, keeping role/description, validation & duplicate rejection, save/restore persistence, host rename, client rename persisting to client `Settings`, client rejoin under the new name, rejoin after a rename made while not connected, and ID adoption for slots from old save files (§5.3). |
| `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/PlayerNameSettingsSyncTest.kt` | **New file** | Tests that `FunHouseIntentProcessor` keeps in-game `currentSettings` name changes across `ToggleVoice` and reads voice changes made outside the processor (§5.4). Do **not** edit `MultiplayerWifiCheckTest.kt`. |
| `../.docs/HOW_IT_WORKS.md` | 254 | Document unified `playerNickName`/`playerHandle` persistence, the player ID and how the host matches returning players, and the `name` (`newhandle`) engine command in §8 / §10 / §11 (ASD-STE100). |
| `PLAYER_NAME_COMMAND_PLAN.md` | **This file** | Living execution plan, progress log (§8), and bug tracker (§9). |

---

## 4. Detailed Technical Specification

### 4.1 Unified Player Name in `Settings.kt`, `BaseKotlinGame.kt`, `SettingsBanner.kt`, `SettingsContent.kt`, `Blackjack.kt`, `HangmanKotlin.kt`, and `FunHouseIntentProcessor.kt`

#### A. `../shared/common/src/commonMain/kotlin/models/Settings.kt`
1. Define constants, name normalizer, and a lenient reader at the bottom of the file alongside `WALLET_KEY`:
   ```kotlin
   const val DEFAULT_SETTINGS_FILE = "settingsSaved.json"
   const val MAX_PLAYER_NAME_LENGTH = 24

   private val SettingsJson = Json { ignoreUnknownKeys = true }

   internal fun normalizeStoredPlayerName(raw: String): String =
       raw.filter { it.code >= 32 && it.code != 127 }
           .trim()
           .split(Regex("\\s+"))
           .filter { it.isNotEmpty() }
           .joinToString(" ")
           .take(MAX_PLAYER_NAME_LENGTH)
           .trim()

   fun newPlayerId(): String = buildString(16) {
       repeat(16) { append("0123456789abcdef"[kotlin.random.Random.nextInt(16)]) }
   }
   ```
2. Add the field `var playerId: String = "",` as the **last** constructor parameter of `Settings` (after `lastJoinPort`). Keep the default `""` (D-9).
3. In `fromJson`, decode with `SettingsJson.decodeFromString<Settings>(jsonStr)` instead of `Json.decodeFromString` (D-11). `toJson()` keeps default `Json`.
4. Add instance methods on `Settings`:
   ```kotlin
   fun effectivePlayerName(): String {
       val handle = normalizeStoredPlayerName(playerHandle)
       if (handle.isNotEmpty()) return handle
       val nick = normalizeStoredPlayerName(playerNickName)
       if (nick.isNotEmpty() && nick != "Unknown") return nick
       return ""
   }

   fun updatePlayerName(newName: String, filename: String = DEFAULT_SETTINGS_FILE) {
       val cleaned = normalizeStoredPlayerName(newName)
       this.playerNickName = cleaned
       this.playerHandle = cleaned
       this.save(filename)
   }

   fun ensurePlayerId(filename: String = DEFAULT_SETTINGS_FILE): String {
       if (playerId.isBlank()) {
           playerId = newPlayerId()
           save(filename)
       }
       return playerId
   }
   ```
5. Update `Settings.Companion.restore` and `Settings.save`:
   ```kotlin
   fun restore(filename: String = DEFAULT_SETTINGS_FILE): Settings {
       var loaded: Settings? = null
       val savedText = com.funhouse.shared.common.utils.readTextFromFile(filename)
       if (savedText != null) {
           GcLog.v("Saved settings exist and loaded: $filename")
           loaded = fromJson(savedText)
       } else {
           GcLog.v("Saved settings do not exist: $filename. Using default settings.")
       }

       val resolved = (loaded ?: Settings()).also { s ->
           if (s.playerNickName == "Unknown") {
               s.playerNickName = ""
           }
           val unified = s.effectivePlayerName()
           s.playerNickName = unified
           s.playerHandle = unified
       }

       if (filename == DEFAULT_SETTINGS_FILE) {
           currentSettings = resolved
       }
       resolved.ensurePlayerId(filename)
       return resolved
   }
   ```
   And in `save`:
   ```kotlin
   fun save(filename: String = DEFAULT_SETTINGS_FILE) {
       if (filename == DEFAULT_SETTINGS_FILE) {
           currentSettings = this
       }
       if (com.funhouse.shared.common.utils.isWebTarget || AppData.packageFolder.isNotEmpty()) {
           com.funhouse.shared.common.utils.saveTextToFile(filename, this.toJson())
       }
   }
   ```
   *(Note: `ensurePlayerId` saves the file only the first time, when the ID is created. Skipping `saveTextToFile` when `!isWebTarget && AppData.packageFolder.isEmpty()` avoids writing `/settingsSaved.json` at the OS root in unit tests that do not initialize `AppData.packageFolder`, while Web (`isWebTarget == true`, `localStorage`) and all real app targets still persist normally (`BUG-010`).)*

#### B. `../shared/common/src/commonMain/kotlin/jni/BaseKotlinGame.kt`
- In `greetings()` (lines 52–53):
  ```kotlin
  val name = currentSettings.effectivePlayerName()
  if (name.isNotEmpty())
      myPrintf("Hello, $name!\n")
  ```
- In `Companion.updatePlayerName(name: String)` (lines 76–79):
  ```kotlin
  fun updatePlayerName(name: String) {
      currentSettings.updatePlayerName(name)
  }
  ```

#### C. `../shared/common/src/commonMain/kotlin/SettingsBanner.kt`
- Line 40:
  ```kotlin
  Text(text = currentSettings.effectivePlayerName().ifEmpty { "Player" }, fontSize = 24.sp)
  ```

#### D. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/SettingsContent.kt`
- Add `import com.funhouse.shared.common.models.MAX_PLAYER_NAME_LENGTH`.
- Line 56:
  ```kotlin
  var nameInput by remember { mutableStateOf(currentSettings.effectivePlayerName()) }
  ```
- Lines 73–91 (`BasicTextField.onValueChange` & `keyboardActions`):
  ```kotlin
  onValueChange = {
      if (it.length <= MAX_PLAYER_NAME_LENGTH || it.length < nameInput.length) {
          nameInput = it
          currentSettings.updatePlayerName(it)
      }
  },
  ```
  and:
  ```kotlin
  keyboardActions = KeyboardActions(
      onDone = {
          nameInput = currentSettings.effectivePlayerName()
          isEditingName = false
      }
  ),
  ```
- Lines 97–104 (non-editing `Text`):
  ```kotlin
  Text(
      text = currentSettings.effectivePlayerName().ifEmpty { "Player" },
      fontSize = 24.sp,
      fontWeight = FontWeight.Bold,
      color = Color.Black,
      modifier = Modifier.clickable {
          nameInput = currentSettings.effectivePlayerName()
          isEditingName = true
      }
  )
  ```
  *(Note: Keeping `nameInput = it` untrimmed while editing lets the user type spaces between words naturally, while rendering `currentSettings.effectivePlayerName().ifEmpty { "Player" }` when not editing prevents whitespace-only input from rendering as blank invisible spaces, and `it.length < nameInput.length` ensures Backspace works even if `nameInput` ever exceeded the limit.)*

#### E. `../feature/blackjack/src/commonMain/kotlin/jni/Blackjack.kt` & `feature/hangman-kotlin/src/commonMain/kotlin/jni/HangmanKotlin.kt`
- In `Blackjack.kt` line 39: `if (currentSettings.effectivePlayerName().isEmpty())`
- In `Blackjack.kt` lines 58–59: replace `currentSettings.playerNickName = command; currentSettings.save()` with `currentSettings.updatePlayerName(command)` (normalizes and caps at `MAX_PLAYER_NAME_LENGTH`).
- In `HangmanKotlin.kt` line 112: `playerName = currentSettings.effectivePlayerName()`.
- In `HangmanKotlin.kt` lines 225–227: after `updatePlayerName(playerName)`, add `playerName = currentSettings.effectivePlayerName()` so the in-memory `playerName` printed by `printScore()` reflects normalization and the 24-character cap during the current session.

#### F. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt` (`BUG-004`, D-3)
- Line 48: replace `var settings = Settings.restore()` with (same position in the class, so it runs before the `init { getGamesList() }` block):
  ```kotlin
  init {
      Settings.restore()
  }

  var settings: Settings
      get() = currentSettings
      set(value) { currentSettings = value }
  ```
  This keeps the public `settings` property (R-8 is not affected: the constructor does not change) and keeps `SettingsUpdated` (`settings = intent.settings`, line 112) compiling.
- In `FunHouseAction.ToggleVoice` (lines 542–556):
  ```kotlin
  FunHouseAction.ToggleVoice -> {
      val newUsingVoice = !currentSettings.usingVoice
      currentSettings.usingVoice = newUsingVoice
      currentSettings.save()
      when (state) {
          is FunHouseState.NativeTextGamePlay -> {
              setState(state.copy(usingVoice = newUsingVoice))
          }
          is FunHouseState.TextGamePlay -> {
              setState(state.copy(usingVoice = newUsingVoice))
          }
          else -> {}
      }
  }
  ```
  (Line 555, `currentSettings = currentSettings.copy(usingVoice = newUsingVoice)`, is deleted.)
- In `saveLastJoinAddress` (lines 649–654), delete the last line `settings = settings.copy(lastJoinAddress = address, lastJoinPort = port)`; the other three lines stay.
- The 9 `settings.usingVoice` reads need no change: they now read `currentSettings`.
- No change in `BackClicked`.

---

### 4.2 Wire Protocol Extension in `NetworkMessage.kt`

In `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/NetworkMessage.kt`, update `TerminalUpdate` (line 36):

```kotlin
    @Serializable
    data class TerminalUpdate(
        val text: String,
        val updatedHandle: String? = null,
        val updatedHandleType: String? = null,
        val updatedHandleDescription: String? = null
    ) : NetworkMessage()
```

And add `playerId` as the **last** parameter of `JoinRequest` (line 12):

```kotlin
    @Serializable
    data class JoinRequest(
        val nickname: String = "",
        val gender: String = "",
        val description: String = "",
        val gameNickName: String = "",
        val playerHandle: String = nickname,
        val handleType: String = gender,
        val handleDescription: String = description,
        val playerId: String = ""
    ) : NetworkMessage()
```

**Why this is 100% backwards-compatible:**
- Outgoing messages are encoded with `Json` (where `encodeDefaults == false`). Normal `TerminalUpdate("...")` calls emit the exact legacy JSON `{"type":"...TerminalUpdate","text":"..."}` verified by `NetworkMessageCompatTest.testExistingMessagesDecodeFromLiteralWireJson`. A `JoinRequest` with a blank `playerId` emits no `playerId` key.
- Even when `updatedHandle*` or `playerId` fields are set, older peers decode incoming frames with `NetJson = Json { ignoreUnknownKeys = true }`, so unknown properties are ignored cleanly (`text` still prints; an old host matches by name).
- A `JoinRequest` from an older app has no `playerId` key and decodes with `playerId == ""`.

---

### 4.3 Engine Implementation in `GengameKotlin.kt`

In `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`:

#### 1. Constants & Testable Settings Hooks
- Import `com.funhouse.shared.common.models.MAX_PLAYER_NAME_LENGTH` (defined in `Settings.kt`, §4.1.A). Do **not** define a second constant in the engine.
- In `companion object`:
  ```kotlin
  internal fun parseNameCommand(rawCommand: String): Pair<Boolean, String> {
      val trimmed = rawCommand.trim()
      if (trimmed.isEmpty()) return false to ""
      val firstSpace = trimmed.indexOfFirst { it.isWhitespace() }
      val head = if (firstSpace == -1) trimmed else trimmed.substring(0, firstSpace)
      if (!head.equals("name", ignoreCase = true) && !head.equals("newhandle", ignoreCase = true)) {
          return false to ""
      }
      val arg = if (firstSpace == -1) "" else trimmed.substring(firstSpace + 1)
      return true to arg
  }

  internal fun sanitizePlayerNameInput(rawArg: String): PlayerNameValidation {
      var candidate = rawArg.trim()
      if (candidate.length >= 2 &&
          ((candidate.startsWith("\"") && candidate.endsWith("\"")) ||
              (candidate.startsWith("'") && candidate.endsWith("'")))
      ) {
          candidate = candidate.substring(1, candidate.length - 1).trim()
      }
      if (candidate.any { it.code < 32 || it.code == 127 }) {
          return PlayerNameValidation.InvalidCharacters
      }
      val collapsed = candidate.split(Regex("\\s+")).filter { it.isNotEmpty() }.joinToString(" ")
      if (collapsed.isEmpty()) {
          return PlayerNameValidation.Empty
      }
      if (collapsed.length > MAX_PLAYER_NAME_LENGTH) {
          return PlayerNameValidation.TooLong(MAX_PLAYER_NAME_LENGTH)
      }
      return PlayerNameValidation.Valid(collapsed)
  }
  ```
  Define `internal sealed interface PlayerNameValidation` in `GengameKotlin.kt` (or `models/Models.kt`):
  - `data object Empty : PlayerNameValidation`
  - `data object InvalidCharacters : PlayerNameValidation`
  - `data class TooLong(val maxLength: Int) : PlayerNameValidation`
  - `data class Valid(val cleanName: String) : PlayerNameValidation`

- Add instance properties on `GengameKotlin`:
  ```kotlin
  internal var settingsProvider: () -> com.funhouse.shared.common.models.Settings = {
      com.funhouse.shared.common.models.currentSettings
  }
  internal var settingsFileName: String = com.funhouse.shared.common.models.DEFAULT_SETTINGS_FILE
  private var currentServerBindAddress: String? = null
  @kotlin.concurrent.Volatile
  private var pendingClientRename: String? = null
  ```
  *(Reset `currentServerBindAddress = null` and `pendingClientRename = null` inside `stopNetwork()`.)*
  *(Scope of `settingsProvider`: only the player name, `handleType`, `handleDescription`, and `playerId` go through `settingsProvider()`. `loadDatabase()` still reads `autoSave`, `autoRestore`, and `currentGame` from `currentSettings` directly. Do not change that; tests set those values on `currentSettings`.)*

#### 2. Consistent Player 1 Identity & Restore Sync (`syncPlayer1FromSettings`)
- Update `getPlayer()` (lines 131–144) so Player 1 always gets in-memory genre role/description defaults and `infoGiven = 1` even when `Settings.handleType` is still blank (e.g. after setting a name in Profile/Blackjack/Hangman or in `isUnitTest = true` tests):
  ```kotlin
  private fun getPlayer(): PlayerInstance {
      val idx = activePlayerIdx
      return players.getOrPut(idx) {
          if (idx == 1) {
              val s = settingsProvider()
              val genre = com.funhouse.feature.funhouseenginekotlin.utils.getGenreForNickname(gameNickName)
              val p1Name = s.effectivePlayerName().ifEmpty { "Host" }
              val p1Type = s.handleType.ifBlank {
                  com.funhouse.feature.funhouseenginekotlin.net.HandleType.random(genre).displayName
              }
              val p1Desc = s.handleDescription.ifBlank {
                  com.funhouse.feature.funhouseenginekotlin.net.HandleDescription.random(genre).text
              }
              PlayerInstance(
                  index = 1,
                  use = 1,
                  online = 1,
                  handle = p1Name,
                  gender = p1Type,
                  description = p1Desc,
                  infoGiven = 1
              )
          } else {
              PlayerInstance(
                  index = idx,
                  use = 1,
                  online = 1,
                  handle = "Player_$idx"
              )
          }
      }
  }
  ```
- Add helper:
  ```kotlin
  private fun syncPlayer1FromSettings() {
      if (isClient) return
      val s = settingsProvider()
      val savedName = s.effectivePlayerName()
      val p1 = players[1] ?: return
      if (savedName.isNotEmpty()) {
          p1.handle = savedName
      }
      val genre = com.funhouse.feature.funhouseenginekotlin.utils.getGenreForNickname(gameNickName)
      if (s.handleType.isNotEmpty()) {
          p1.gender = s.handleType
      } else if (p1.gender.isBlank()) {
          p1.gender = com.funhouse.feature.funhouseenginekotlin.net.HandleType.random(genre).displayName
      }
      if (s.handleDescription.isNotEmpty()) {
          p1.description = s.handleDescription
      } else if (p1.description.isBlank()) {
          p1.description = com.funhouse.feature.funhouseenginekotlin.net.HandleDescription.random(genre).text
      }
      if (p1.handle.isNotEmpty()) {
          p1.infoGiven = 1
      }
  }
  ```
- Wire startup settings initialization and `syncPlayer1FromSettings()` call sites:
  1. In `start(gameNickName)` startup block (lines 410–443 — note `players` was just cleared by `stopNetwork()`, so `syncPlayer1FromSettings()` is **not** called here):
     ```kotlin
     val settings = settingsProvider()
     if (settings.effectivePlayerName().isEmpty() && !isUnitTest) {
         myPrintf("Please enter your player handle:\n")
         var cleanHandle = ""
         while (cleanHandle.isEmpty()) {
             if (!networkActive) return@gcThread
             val rawInput = getLineForPlayer(1)
             if (!networkActive) return@gcThread
             when (val v = sanitizePlayerNameInput(rawInput)) {
                 is PlayerNameValidation.Empty -> Unit
                 is PlayerNameValidation.InvalidCharacters -> {
                     myPrintf("Invalid name. Please use printable characters only.\nPlease enter your player handle:\n")
                 }
                 is PlayerNameValidation.TooLong -> {
                     myPrintf("That name is too long. Please use at most %d characters.\nPlease enter your player handle:\n", v.maxLength)
                 }
                 is PlayerNameValidation.Valid -> cleanHandle = v.cleanName
             }
         }
         val genre = com.funhouse.feature.funhouseenginekotlin.utils.getGenreForNickname(gameNickName)
         if (settings.handleType.isBlank()) {
             settings.handleType = com.funhouse.feature.funhouseenginekotlin.net.HandleType.random(genre).displayName
         }
         if (settings.handleDescription.isBlank()) {
             settings.handleDescription = com.funhouse.feature.funhouseenginekotlin.net.HandleDescription.random(genre).text
         }
         settings.updatePlayerName(cleanHandle, settingsFileName)
         myPrintf("Welcome, %s the %s!\n(%s)\n\n", settings.effectivePlayerName(), settings.handleType, settings.handleDescription)
     } else if (!isUnitTest) {
         val genre = com.funhouse.feature.funhouseenginekotlin.utils.getGenreForNickname(gameNickName)
         val savedTypeEnum = com.funhouse.feature.funhouseenginekotlin.net.HandleType.entries.firstOrNull {
             it.displayName.equals(settings.handleType, ignoreCase = true)
         }
         val savedDescEnum = com.funhouse.feature.funhouseenginekotlin.net.HandleDescription.entries.firstOrNull {
             it.text.equals(settings.handleDescription, ignoreCase = true)
         }
         val typeMatches = savedTypeEnum != null && savedTypeEnum.genre == genre
         val descMatches = savedDescEnum != null && savedDescEnum.genre == genre

         if (settings.handleType.isEmpty() || !typeMatches) {
             settings.handleType = com.funhouse.feature.funhouseenginekotlin.net.HandleType.random(genre).displayName
         }
         if (settings.handleDescription.isEmpty() || !descMatches) {
             settings.handleDescription = com.funhouse.feature.funhouseenginekotlin.net.HandleDescription.random(genre).text
         }
         val unified = settings.effectivePlayerName()
         settings.playerNickName = unified
         settings.playerHandle = unified
         settings.save(settingsFileName)
     }
     ```
  2. In `startServer()` (lines 623, 653–656, 663, 678, & 717):
     - Remove the unused local `val settings = currentSettings` at line 623.
     - Store `currentServerBindAddress = bindAddress` right after `bindAddress` is computed (line 663).
     - Call `getPlayer(); syncPlayer1FromSettings()` inside the `gcSynchronized(this)` block (replacing manual `if (settings.playerHandle.isNotEmpty()) p1.handle = ...`).
     - Read `players[1]?.handle?.ifEmpty { null } ?: settingsProvider().effectivePlayerName().ifEmpty { "Host" }` for both `hostHandle` (line 678) and `HostInfoRequest` fallback (line 717).
  3. In `runGameForPlayer(playerIndex)` for `playerIndex == 1` (around line 965):
     - Ensure `getPlayer()` is materialized and call `syncPlayer1FromSettings()` right after initial setup / `autoRestore`.
  4. In `restoreGame()` (around line 2206) and `restoreLegacyGame()` (around line 2297):
     - Add `if (!isClient) syncPlayer1FromSettings()` on the line **just before** the `if (!silent) { myPrintf("Game restored successfully..."); describeRoom() }` block, so the room description already shows the synced name. Change nothing else in the restore of other slots (`BUG-006`, deferred).
  5. In `restoreGame()` (line 2154), decode with a lenient reader (D-11): add `private val SaveJson = Json { ignoreUnknownKeys = true }` to `GengameKotlin` and use `SaveJson.decodeFromString<GameSaveState>(savedText)`. `saveGame()` keeps default `Json`.

#### 3. Client Send & Receive Flow (`sendCommand`, `startClient`, `sendToClient`)
- **Replace** the existing 2-parameter `sendToClient(playerIndex, message)` (lines 288–298) with the version below. Do not add it as an overload: two functions that both accept `(Int, String)` make every existing call ambiguous and the module will not compile.
  ```kotlin
  private fun sendToClient(
      playerIndex: Int,
      message: String,
      updatedHandle: String? = null,
      updatedHandleType: String? = null,
      updatedHandleDescription: String? = null
  ) {
      val session = clientSessions[playerIndex]
      if (session != null) {
          try {
              val update = NetworkMessage.TerminalUpdate(
                  text = message,
                  updatedHandle = updatedHandle,
                  updatedHandleType = updatedHandleType,
                  updatedHandleDescription = updatedHandleDescription
              )
              serverInstance?.sendToSession(session, Json.encodeToString<NetworkMessage>(update))
          } catch (e: Exception) {
              GcLog.e("Failed to send update to client $playerIndex", e)
          }
      }
  }
  ```
- In `sendCommand(command: String)` when `isClient == true` (lines 500–515), before sending:
  ```kotlin
  var wireCommand = command
  val (isNameCmd, rawArg) = parseNameCommand(command)
  if (isNameCmd) {
      when (val v = sanitizePlayerNameInput(rawArg)) {
          is PlayerNameValidation.Valid -> {
              pendingClientRename = v.cleanName
              wireCommand = "newhandle ${v.cleanName}"   // new and old hosts both accept it
          }
          is PlayerNameValidation.Empty -> {
              pendingClientRename = null
              wireCommand = "newhandle"                  // host prints current name (new) or usage (old)
          }
          is PlayerNameValidation.InvalidCharacters -> {
              pendingClientRename = null
              myPrintf("Invalid name. Please use printable characters only.\n")
              return 0                                   // nothing is sent
          }
          is PlayerNameValidation.TooLong -> {
              pendingClientRename = null
              myPrintf("That name is too long. Please use at most %d characters.\n", v.maxLength)
              return 0                                   // nothing is sent
          }
      }
  }
  // then send NetworkMessage.SubmitCommand(wireCommand) exactly as the existing code sends `command`
  ```
  *(On the client engine `activePlayerIdx` is 1, so `myPrintf` reaches the local terminal.)*
- In `startClient(...)`:
  - Line 538 (`onOpen`): read `val settings = settingsProvider()` and `val handle = settings.effectivePlayerName().ifEmpty { "Player_" + Random.nextInt(1000) }`. Add `playerId = settings.ensurePlayerId(settingsFileName)` to the `JoinRequest(...)` call (line 560).
  - Lines 592–594 (`onMessage` -> `is NetworkMessage.TerminalUpdate`):
    ```kotlin
    is NetworkMessage.TerminalUpdate -> {
        val confirmedHandle = msg.updatedHandle?.takeIf { it.isNotBlank() }
        if (confirmedHandle != null) {
            pendingClientRename = null
            val s = settingsProvider()
            if (!msg.updatedHandleType.isNullOrBlank()) {
                s.handleType = msg.updatedHandleType
            }
            if (!msg.updatedHandleDescription.isNullOrBlank()) {
                s.handleDescription = msg.updatedHandleDescription
            }
            s.updatePlayerName(confirmedHandle, settingsFileName)
        } else {
            val pending = pendingClientRename
            if (pending != null &&
                (msg.text.contains("Your handle was changed") || msg.text.contains("Your handle is now "))
            ) {
                pendingClientRename = null
                settingsProvider().updatePlayerName(pending, settingsFileName)
            } else if (pending != null &&
                (msg.text.contains("already used") ||
                    msg.text.contains("Usage:"))
            ) {
                pendingClientRename = null
            }
        }
        callback?.onNewTerminalDataReceived(msg.text)
    }
    ```

#### 4. Executing `name` / `newhandle` on the Engine (`handleNameCommand`)
In `runGameForPlayer(playerIndex)` (replacing lines 1017–1086):
```kotlin
val (isNameCmd, rawNameArg) = parseNameCommand(cmd)
if (isNameCmd) {
    val didRename = handleNameCommand(playerIndex, rawNameArg)
    if (didRename && !isClient && autoSave == 1) {
        gcSynchronized(this) {
            activePlayerIndex.set(playerIndex)
            saveGame(silent = true)
        }
    }
    continue
}
```
And implement `private fun handleNameCommand(playerIndex: Int, rawArg: String): Boolean`:
```kotlin
private fun handleNameCommand(playerIndex: Int, rawArg: String): Boolean {
    return gcSynchronized(this) {
        activePlayerIndex.set(playerIndex)
        val player = getPlayer()
        val currentName = player.handle.ifBlank {
            if (playerIndex == 1) settingsProvider().effectivePlayerName().ifEmpty { "Player" } else "Player_$playerIndex"
        }

        when (val validation = sanitizePlayerNameInput(rawArg)) {
            is PlayerNameValidation.Empty -> {
                myPrintf("Your current name is %s.\nUsage: name <new_name>\n", currentName)
                false
            }
            is PlayerNameValidation.InvalidCharacters -> {
                myPrintf("Invalid name. Please use printable characters only.\n")
                false
            }
            is PlayerNameValidation.TooLong -> {
                myPrintf("That name is too long. Please use at most %d characters.\n", validation.maxLength)
                false
            }
            is PlayerNameValidation.Valid -> {
                val newName = validation.cleanName

                if (isMultiplayer) {
                    val takenByOther = players.values.any { other ->
                        other.use == 1 && other.index != playerIndex && other.handle.equals(newName, ignoreCase = true)
                    }
                    if (takenByOther) {
                        myPrintf("The name '%s' is already used by another player.\n", newName)
                        return@gcSynchronized false
                    }
                }

                // Keep current role & description; only generate genre defaults if currently blank (Decision D-5).
                val genre = com.funhouse.feature.funhouseenginekotlin.utils.getGenreForNickname(gameNickName)
                val pType: String
                val pDesc: String
                if (playerIndex == 1) {
                    val s = settingsProvider()
                    pType = player.gender.ifBlank {
                        s.handleType.ifBlank {
                            com.funhouse.feature.funhouseenginekotlin.net.HandleType.random(genre).displayName
                        }
                    }
                    pDesc = player.description.ifBlank {
                        s.handleDescription.ifBlank {
                            com.funhouse.feature.funhouseenginekotlin.net.HandleDescription.random(genre).text
                        }
                    }
                } else {
                    pType = player.gender.ifBlank {
                        com.funhouse.feature.funhouseenginekotlin.net.HandleType.random(genre).displayName
                    }
                    pDesc = player.description.ifBlank {
                        com.funhouse.feature.funhouseenginekotlin.net.HandleDescription.random(genre).text
                    }
                }

                val oldHandle = player.handle
                player.handle = newName
                player.gender = pType
                player.description = pDesc
                player.infoGiven = 1

                val confirmText = when {
                    oldHandle == newName -> "Your name is already $newName.\n"
                    oldHandle.isNotBlank() -> "Your name was changed from $oldHandle to $newName.\n"
                    else -> "Your name is now $newName.\n"
                }

                if (isMultiplayer && oldHandle != newName) {
                    val roomNotice = if (oldHandle.isNotBlank()) {
                        "$oldHandle is now known as $newName.\n"
                    } else {
                        "A player is now known as $newName.\n"
                    }
                    players.forEach { (idx, other) ->
                        if (idx != playerIndex && other.use == 1 && other.online == 1 && other.myPosition == player.myPosition) {
                            sendToPlayer(idx, roomNotice)
                        }
                    }
                }

                if (playerIndex == 1) {
                    val s = settingsProvider()
                    s.handleType = pType
                    s.handleDescription = pDesc
                    s.updatePlayerName(newName, settingsFileName)
                    if (isMultiplayer && !isClient && !isUnitTest && oldHandle != newName) {
                        nsdHelper?.registerService(
                            gameNickName,
                            newName,
                            networkPort,
                            currentServerBindAddress ?: getLanIpv4Addresses().firstOrNull()
                        )
                    }
                    myPrintf("%s", confirmText)
                } else {
                    sendToClient(
                        playerIndex = playerIndex,
                        message = confirmText,
                        updatedHandle = newName,
                        updatedHandleType = pType,
                        updatedHandleDescription = pDesc
                    )
                }
                true
            }
        }
    }
}
```

#### 5. Host Matching of Returning Players by Player ID (D-9, D-10)
In `startServer()` → `onMessage` → `is NetworkMessage.JoinRequest` (lines 742–823):
- After `pDesc` (line 744) add `val pId = msg.playerId.trim()`.
- Replace the slot search (lines 748–751) and the new/reconnect branches with:
  ```kotlin
  var renamedFrom: String? = null
  gcSynchronized(this@GengameKotlin) {
      // Pass 1: by player ID (only slots that have an ID)
      var idx = if (pId.isNotEmpty()) {
          players.values.find {
              it.index > 1 && !clientSessions.containsKey(it.index) &&
                  it.playerId.isNotEmpty() && it.playerId == pId
          }?.index ?: -1
      } else -1
      // Pass 2: by name (only slots without an ID: old saves, old apps)
      if (idx == -1) {
          idx = players.values.find {
              it.index > 1 && !clientSessions.containsKey(it.index) &&
                  it.playerId.isEmpty() && it.handle == pHandle
          }?.index ?: -1
      }
      if (idx == -1) {
          // ... existing new-slot code, plus `playerId = pId` in the PlayerInstance(...) call
      } else {
          val slot = players[idx]!!
          slot.online = 1
          if (slot.playerId.isEmpty() && pId.isNotEmpty()) {
              slot.playerId = pId                // adoption (D-10a)
          }
          if (slot.handle != pHandle) {
              renamedFrom = slot.handle          // renamed while not connected
              slot.handle = pHandle
              slot.infoGiven = 1
          }
          isReconnect = true
      }
      playerIndex = idx
      clientSessions[idx] = sessionId
  }
  ```
  Keep the slot's existing `gender` and `description` on reconnect (today's behavior).
- Before the existing reconnect broadcast (line 820), if `renamedFrom != null`, call `broadcastToRoom(pos, "$renamedFrom is now known as $pHandle.\n")`.
- Keep everything else (JoinResponse, thread start, status) unchanged.
- The host's Player 1 slot does not need an ID: it is never matched on join.

#### 6. In-Game `help` / `?` (`printInstructions`)
In `GengameKotlin.printInstructions()` (lines 1111–1126):
- Add one sentence before `"Available commands:\n"`:
  `"To change your player name, say 'name' followed by your new name.\n"`
- Append `, NAME` to the `"Available commands:\n"` list:
  `"... GOAL, GOALS, PLAYERS, PLACES, NAME\n"`

---

### 4.4 Help Markdown Files (All 12 Games) & `../.docs/HOW_IT_WORKS.md`

1. In all 12 files under `../shared/common/src/commonMain/composeResources/files`:
   - `funhouse.md` (line 57)
   - `island.md` (line 56)
   - `aegisquest.md` (line 57)
   - `steamboat.md` (line 67)
   - `pinocchio.md` (line 69)
   - `peter.md` (line 70)
   - `robinhood.md` (line 67)
   - `winnie.md` (line 67)
   - `nutcracker.md` (line 71)
   - `oz.md` (line 72)
   - `gulliver.md` (line 80)
   - `alice.md` (line 76)

   Replace:
   ```markdown
   * **newhandle** *NAME* - Change your player name.
   ```
   With:
   ```markdown
   * **name** *NAME* - Change your player name.
   ```

2. In `../.docs/HOW_IT_WORKS.md`:
   - In **§8 (Multiplayer)**, note that `name <new_name>` (alias `newhandle`) changes a player's name while keeping their current character role/description, broadcasts the change to players in the same room, and persists permanently to each device's `settingsSaved.json` (via optional `updatedHandle*` fields on `TerminalUpdate` for joined clients). Also note that each device has a permanent `playerId`, sent in `JoinRequest` (optional field), and that the host matches returning players by ID first and by name for slots without an ID.
   - In **§10 (Persistence and settings)**, note that `Settings.playerNickName` and `Settings.playerHandle` are unified via `Settings.updatePlayerName` / `effectivePlayerName`, that `Settings.playerId` is created once by `restore()`, and that `Settings` and save files are read with `ignoreUnknownKeys = true`.
   - In **§11 (Testing)**, list `PlayerNameCommandTest` and `PlayerNameSettingsSyncTest`.

### 4.5 Player State and Identity (Background for the Executing Agent)

- **The host keeps all game state.** In multiplayer, each joined player has one slot on the host (`PlayerInstance`, numbered 2, 3, …): position, points, moves, goal, places visited, game-over flag, name, role, description, and (new) `playerId`. Carried objects are recorded in the host's `objOwner` table by **slot number**, not by name. The joined player's device keeps only its `Settings` (name, role, description, `playerId`).
- **Disconnect:** the host sets the slot `online = 0` ("Sleeping") and keeps it, with its carried objects.
- **Rejoin:** the host looks for a sleeping slot (§4.3.5). On a match it sets `online = 1` and runs `runGameForPlayer(idx, isReconnect = true)`, which skips the reset, so the player continues where they left off. With no match it creates a new slot; the old slot stays sleeping and unchanged.
- **Host restart:** the host's `funhouse_multi.sav.json` (or the game's equivalent) holds every slot (now including `playerId`) and the object table. With auto-restore on, remote slots come back offline and wait for their players.
- **A rename** changes only `handle` in the slot. The slot number, and so all state and carried objects, stay the same.
- **Games started before this change:** their save files already hold the full state; slots have `playerId = ""`. The first rejoin (matched by name) only writes the ID into the slot. Nothing is moved or rebuilt.
- **Still lost, as today (not in scope):** progress after the last save when the host restarts without saving; a host "new game" or `restore` of an older save; joining a different host (state belongs to the host's game). `BUG-006` (host `restore` reverts connected players' names) is deferred.

---

## 5. Testing Specification

All tests must use `kotlin.test`, write temporary files only under the module's `build/testfiles/<own subfolder>/`, set `AppData.packageFolder` to that subfolder before any settings or engine call, and restore all global state (`AppData.packageFolder`, and `currentSettings` including its `autoSave`, `autoRestore`, and `currentGame`) in `finally` blocks (`R-5`). Use the `waitFor { ... }` polling pattern from `MultiplayerHostJoinTest`. Engine tests set `engine.isUnitTest = true` and answer `"no"` to `"Would you like instructions?"` before sending other commands (the first reply is consumed by that prompt).

### 5.1 `NetworkMessageCompatTest.kt` (`:feature:funhouse-engine-kotlin` `commonTest`)
Add four tests:
1. `testTerminalUpdateDefaultOmitsNullHandleFields`:
   - Encode `NetworkMessage.TerminalUpdate("Hello\n")` with `Json`.
   - Assert the serialized JSON object does **not** contain keys `"updatedHandle"`, `"updatedHandleType"`, or `"updatedHandleDescription"`.
2. `testTerminalUpdateWithUpdatedHandleRoundTripsAndDecodes`:
   - Encode `NetworkMessage.TerminalUpdate(text = "Your name is now Maria.\n", updatedHandle = "Maria", updatedHandleType = "Pirate", updatedHandleDescription = "A swashbuckling buccaneer seeking plunder")`.
   - Decode with `NetJson` and assert all 4 properties match.
3. `testJoinRequestWithoutPlayerIdIsLegacyCompatible`:
   - Encode a `JoinRequest(nickname = "Tester", gameNickName = "funhouse")` with `Json`; assert the JSON object has no `"playerId"` key.
   - Decode the existing legacy literal from `testExistingMessagesDecodeFromLiteralWireJson` with `NetJson`; assert `playerId == ""`. (Do not edit the existing test; add this as a new method.)
4. `testJoinRequestWithPlayerIdRoundTrips`:
   - Encode `JoinRequest(nickname = "Tester", gameNickName = "funhouse", playerId = "0123456789abcdef")`, decode with `NetJson`, assert equality.

### 5.2 `FunHouseEngineTest.kt` (`:feature:funhouse-engine-kotlin` `commonTest`)
- In `testHelpCommand`, add:
  `assertTrue(receivedOutput.contains("NAME"), "Help output should list the NAME command")`

### 5.3 `PlayerNameCommandTest.kt` (`:feature:funhouse-engine-kotlin` `desktopTest`, **new file**)
Package `com.funhouse.funhouse_engine` (same as the other engine tests, so `internal` members such as `players`, `settingsProvider`, `settingsFileName`, and `stopNetwork()` are reachable).

**Setup helper `withIsolatedTestDir(block)`:** save `AppData.packageFolder`, `currentSettings` (the object reference), and `currentSettings.autoSave/autoRestore/currentGame`; delete and recreate only `File("build/testfiles/player_name")`; set `AppData.packageFolder = "build/testfiles/player_name"` and `currentSettings = Settings()`; run `block`; in `finally` call `stopNetwork()` on every engine created and restore all saved values. Single-player save files go to `build/testfiles/player_name/funhouse/funhouse_single.sav.json` (`AppData.gameFolder` is `"funhouse"`; the `savefile` prefix in `funhouse.csv` is `funhouse`).

**Isolated settings for host/client tests:** `val hostSettings = Settings(...).also { it.save("host_settings.json") }`, then `host.settingsProvider = { hostSettings }; host.settingsFileName = "host_settings.json"` (same for the client with `client_settings.json`). Read files back with `Settings.restore("host_settings.json")` (custom names do not change `currentSettings`). `autoSave` / `autoRestore` / `currentGame` are always read from `currentSettings` (§4.3.1).

**Ports:** use `8110`–`8114` (existing tests use `8094`–`8102`).

Cover these 12 test methods:
1. `testSettingsRestoreUnifiesNicknameAndHandleAndSanitizesUnknown`:
   - Case A: JSON with `{"playerNickName":"Luiz","playerHandle":""}` -> `Settings.restore(...)` sets both `playerNickName == "Luiz"` and `playerHandle == "Luiz"`.
   - Case B: JSON with `{"playerNickName":"","playerHandle":"Captain"}` -> both equal `"Captain"`.
   - Case C: JSON with `{"playerNickName":"Unknown","playerHandle":""}` -> both equal `""` on the returned instance as well as `currentSettings`.
   - Case D: JSON with an unknown key (`{"playerHandle":"Ana","futureField":1}`) -> restores `"Ana"` (D-11).
   - Case E: JSON with whitespace runs/control chars and >24 characters (`{"playerNickName":"  Captain\n  LongName1234567890  ","playerHandle":""}`) -> collapses whitespace, strips `\n`, and caps both fields to `MAX_PLAYER_NAME_LENGTH` (`24`).
2. `testSettingsRestoreCreatesPlayerIdOnce`:
   - Restore from a file without `playerId` -> `playerId` is 16 hex digits and is now saved in the file. Restore again -> same ID. `Settings().playerId == ""`.
3. `testSinglePlayerNameCommandPersistsToSettingsAndKeepsRoleAndDescription`:
   - Pre-populate `currentSettings` with `playerNickName = "OldName"`, `playerHandle = "OldName"`, `handleType = "Wizard"`, `handleDescription = "A master of arcane spells and ancient lore"` and save it.
   - Start `funhousesingle` (`isMultiplayer = false`), answer `no`, run `name Captain Luiz`.
   - Right after the confirmation appears, assert `engine.players[1]!!.numMovements == 0` (the `name` command costs no move). *(Rev 2 fix: do not use `score` for this — `score` itself adds 1 to the move count before it prints.)*
   - Assert terminal prints `"Your name was changed from OldName to Captain Luiz."`, `players` command shows `"Captain Luiz"`, `settingsSaved.json` on disk decodes with `playerNickName == "Captain Luiz"`, `playerHandle == "Captain Luiz"`, and **`handleType == "Wizard"` & `handleDescription == "A master of arcane spells and ancient lore"` (unchanged!)**.
4. `testNewhandleAliasAndQuotedNamesWork`:
   - Test `newhandle "Sir Robin"` -> sets name to `"Sir Robin"` and saves to `settingsSaved.json`.
5. `testNameWithoutArgsPrintsCurrentNameAndUsage`:
   - Send `name` -> output contains `"Your current name is"` and `"Usage: name <new_name>"`; saved name is unchanged.
6. `testNameValidationRejectsTooLong`:
   - Send `name` with a 25-character string -> output contains `"too long"` and `"24"`; saved name is unchanged.
7. `testSaveAndRestorePreservesUpdatedSettingsName`:
   - Set `currentSettings.autoSave = true` (restored in `finally`). Start `funhousesingle` with `"InitialName"` and answer `no`.
   - **Check A (post-rename `autoSave`):** Run `name AutoSavedName` (without running manual `save`) and wait for confirmation -> assert `build/testfiles/player_name/funhouse/funhouse_single.sav.json` already exists on disk and contains `"AutoSavedName"`.
   - **Check B (`restore` over a stale `.sav.json`):** Run `save slot1` (writes `"AutoSavedName"` to `funhouse_single_slot1.sav.json`), then run `name PermanentName` (which auto-saves only `funhouse_single.sav.json`, leaving `funhouse_single_slot1.sav.json` with `"AutoSavedName"`). Verify `funhouse_single_slot1.sav.json` still contains `"AutoSavedName"` and not `"PermanentName"`, then run `restore slot1` -> assert `players` still shows `"PermanentName"` (proving `syncPlayer1FromSettings()` overrides stale handles stored inside `.sav.json`).
8. `testMultiplayerHostRenamePersistsToHostSettingsAndNotifiesRoom`:
   - Start `Host` (`host_settings.json` = `"HostOne"`, `handleType = "Ghost"`, `handleDescription = "A spooky phantom drifting between rooms"`) on port `8110` and `Client` (`client_settings.json` = `"Guest"`, `handleType = "Pirate"`, `handleDescription = "A swashbuckling buccaneer seeking plunder"`). Wait for `"Would you like instructions?"` on both `Host` and `Client` and answer `no` on `Host` (wait for `"You are"`).
   - Put both in the same room: set `host.players[2]!!.myPosition = host.players[1]!!.myPosition`.
   - Host sends `name MasterHost`; **`waitFor`** host output `"Your name was changed from HostOne to MasterHost."` and **`waitFor`** client output `"HostOne is now known as MasterHost."`.
   - Assert `host_settings.json` on disk has `playerNickName == "MasterHost"`, `playerHandle == "MasterHost"`, and preserved `"Ghost"`, `client_settings.json` still has `"Guest"`, and `probeHostInfo("127.0.0.1", 8110)` reports `hostHandle == "MasterHost"`.
9. `testMultiplayerClientRenamePersistsToClientSettingsAndAllowsRejoin`:
   - Host `"HostOne"` and Client `"Guest"` (`handleType = "Pirate"`, `handleDescription = "A swashbuckling buccaneer seeking plunder"`) on port `8111`.
   - **Wait for Client output `"Would you like instructions?"`, have Client send `no`, and wait for `"You are"`** (so `runGameForPlayer` has finished its `myPoints = 0` initialization and is at the command prompt). Then set `host.players[2]!!.myPosition = 5` and `host.players[2]!!.myPoints = 42`.
   - Client sends `name ExplorerMaria`; wait for client output `"Your name was changed from Guest to ExplorerMaria."`.
   - Assert `client_settings.json` on disk immediately has `playerNickName == "ExplorerMaria"`, `playerHandle == "ExplorerMaria"`, `handleType == "Pirate"`, and **`host_settings.json` is still `"HostOne"`**.
   - `client.stopNetwork()`; wait until the host reports 1 player. Create `client2` with `val s2 = Settings.restore("client_settings.json"); client2.settingsProvider = { s2 }` (read once, not on every call) and `settingsFileName = "client_settings.json"`; join port `8111` -> assert the host has exactly one remote slot, index `2`, `myPosition == 5`, `myPoints == 42`, handle `"ExplorerMaria"`.
10. `testMultiplayerRejectsDuplicatePlayerNameCaseInsensitive`:
    - Host `"HostOne"` and Client `"Guest"` on port `8112`; **wait for Client output `"Would you like instructions?"`, have Client send `no`, and wait for `"You are"`**, then Client sends `name hostone`.
    - Wait for and assert the client receives `"already used by another player"`, `host.players[2]?.handle` remains `"Guest"`, and `client_settings.json` remains `"Guest"`.
11. `testRejoinAfterOfflineRenameReclaimsSlotByPlayerId` (D-9, `BUG-008`):
    - Host `"HostOne"` and Client `"Guest"` on port `8113`. **Wait for Client output `"Would you like instructions?"`** (so `runGameForPlayer` is past `myPoints = 0`). Record `val id = Settings.restore("client_settings.json").playerId` (non-blank) and assert `host.players[2]!!.playerId == id`. Set `host.players[2]!!.myPosition = 5`, `myPoints = 42`, and put the host in the same room (`host.players[1]!!.myPosition = 5`).
    - `client.stopNetwork()`; wait for 1 player. Rename **offline**: `Settings.restore("client_settings.json").updatePlayerName("Maria", "client_settings.json")`.
    - `client2` joins with those settings; wait for `client2` Connected and host `playerCount == 2`, and **`waitFor`** host output `"Guest is now known as Maria."` -> assert host still has exactly one remote slot, index `2`, `myPoints == 42`, handle `"Maria"`, `playerId == id`.
12. `testLegacySlotWithoutPlayerIdAdoptsIdOnNameRejoin` (D-10a):
    - Set `currentSettings.autoRestore = false`. Host1 `"HostOne"` + Client `"Guest"` on port `8114`; set `host1.players[2]!!.myPosition = 5`; host1 runs `save`; stop both.
    - Remove every `"playerId":"..."` entry from `build/testfiles/player_name/funhouse/funhouse_multi.sav.json` (regex replace) to simulate a save from before this change.
    - Set `currentSettings.autoRestore = true`; start host2 on `8114`; assert `host2.players[2]!!.playerId == ""` and `online == 0`.
    - Client2 (same `client_settings.json`, name `"Guest"`) joins -> reclaims slot `2` (`myPosition == 5`), and `host2.players[2]!!.playerId` now equals the client's ID.

### 5.4 `PlayerNameSettingsSyncTest.kt` (`:composeApp:desktopTest`, **new file**)
Package `com.gepetto.funhouse.intentprocessors`. In `try-finally`, save and restore `AppData.packageFolder` and `currentSettings`; use `build/testfiles/settings_sync/` (delete and recreate only that folder).
1. `testToggleVoiceKeepsInGameRename`:
   - Set `AppData.packageFolder = "build/testfiles/settings_sync"` **before** creating the processor (its `init` calls `Settings.restore()`).
   - Create `val processor = FunHouseIntentProcessor(loadInitialGames = false)`.
   - Simulate an in-game rename: `currentSettings.updatePlayerName("InGameRenamed")`.
   - Dispatch: `processor.onIntentCommand(FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.ToggleVoice), processor.peekStateStack())`.
   - Assert `currentSettings.playerNickName == "InGameRenamed"`, `currentSettings.playerHandle == "InGameRenamed"`, `usingVoice` flipped, and `Settings.restore()` from disk still has `"InGameRenamed"` and the flipped `usingVoice`.
2. `testProcessorSettingsReflectsExternalVoiceToggle`:
   - With the same setup, set `currentSettings.usingVoice = !currentSettings.usingVoice` directly (as `SettingsBanner` does) and assert `processor.settings.usingVoice == currentSettings.usingVoice` and `processor.settings === currentSettings`.

---

## 6. Step-by-Step Execution Checklist

Work sequentially from the first unchecked item. Mark `- [x]` only after its verification command passes.

### Phase 0: Baseline Verification
- [x] **Step 0.1 — Confirm git baseline and file line counts:**
  - From `~/valdetaro/FunHouse`, run `git rev-parse --short HEAD` (`835617e` at Rev 3, or a later commit) and `git status --short`.
  - Run `git diff --stat c13c734 HEAD -- . ':!.agents'`: it must be empty (no source change since the baseline). If not, re-check the line numbers in §3–§4 for every changed file before editing, and log the differences in §8.
  - Confirm none of the target files have unexpected uncommitted edits.

### Phase 1: Unified `Settings` Model & App Shell Integration
- [x] **Step 1.1 — Update `Settings.kt`:**
  - Implement `DEFAULT_SETTINGS_FILE`, `MAX_PLAYER_NAME_LENGTH`, `SettingsJson` (lenient `fromJson`), `normalizeStoredPlayerName(...)`, `playerId` + `newPlayerId()` + `ensurePlayerId(...)`, `effectivePlayerName()`, `updatePlayerName(...)`, and updated `restore()` / `save()` (including the `isWebTarget || AppData.packageFolder.isNotEmpty()` write guard) in `../shared/common/src/commonMain/kotlin/models/Settings.kt` per **§4.1.A**.
- [x] **Step 1.2 — Update `BaseKotlinGame.kt`, `SettingsBanner.kt`, `SettingsContent.kt`, `Blackjack.kt`, `HangmanKotlin.kt`, and `FunHouseIntentProcessor.kt`:**
  - Apply the exact edits in **§4.1.B–F**.
- [x] **Step 1.3 — Compile check for Phase 1:**
  - Run `./gradlew :shared:common:compileKotlinDesktop :composeApp:compileKotlinDesktop` from `~/valdetaro/FunHouse` and verify zero errors.

### Phase 2: Wire Protocol & FunHouse Engine (`name` / `newhandle`)
- [x] **Step 2.1 — Extend `NetworkMessage` and `PlayerInstance`:**
  - Add optional `updatedHandle`, `updatedHandleType`, and `updatedHandleDescription` defaulted to `null` to `TerminalUpdate`, and `playerId: String = ""` as the last parameter of `JoinRequest`, in `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/NetworkMessage.kt` per **§4.2**.
  - Add `var playerId: String = ""` as the last field of `PlayerInstance` in `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/models/Models.kt` (D-9).
- [x] **Step 2.2 — Update `GengameKotlin.kt`:**
  - Implement (importing `MAX_PLAYER_NAME_LENGTH` from `Settings.kt`) `parseNameCommand`, `sanitizePlayerNameInput`, `settingsProvider`/`settingsFileName`, the validated first-start prompt, `syncPlayer1FromSettings()`, lenient save-file decoding, the replaced `sendToClient`, client-side validation in `sendCommand`, `playerId` in `JoinRequest`, `TerminalUpdate` persistence in `startClient`, `handleNameCommand(...)` (keeping current role/description, duplicate check, room notification, `autoSave`, mDNS re-registration), host matching by player ID then name, and `NAME` in `printInstructions()` per **§4.3**.
- [x] **Step 2.3 — Compile check for Phase 2:**
  - Run `./gradlew :feature:funhouse-engine-kotlin:compileKotlinDesktop` and verify zero errors.

### Phase 3: Help Files & Technical Documentation
- [x] **Step 3.1 — Update all 12 game `.md` help files:**
  - Replace `* **newhandle** *NAME* - Change your player name.` with `* **name** *NAME* - Change your player name.` in `funhouse.md`, `island.md`, `aegisquest.md`, `steamboat.md`, `pinocchio.md`, `peter.md`, `robinhood.md`, `winnie.md`, `nutcracker.md`, `oz.md`, `gulliver.md`, and `alice.md` per **§4.4.1**.
  - Verify with `grep -rn "newhandle" shared/common/src/commonMain/composeResources/files/*.md` that 0 occurrences remain.
- [x] **Step 3.2 — Update `../.docs/HOW_IT_WORKS.md`:**
  - Document the `name` (`newhandle`) command, client wire persistence, unified `Settings` fields, permanent `playerId` & host returning-player matching, lenient JSON reading, and new test suites in `../.docs/HOW_IT_WORKS.md` per **§4.4.2** (ASD-STE100, no LaTeX/KaTeX).

### Phase 4: Automated Unit & Integration Tests
- [x] **Step 4.1 — Update `NetworkMessageCompatTest.kt` and `FunHouseEngineTest.kt`:**
  - Add the 4 wire-compatibility tests in `NetworkMessageCompatTest.kt` (**§5.1**) and `NAME` assertion in `FunHouseEngineTest.testHelpCommand` (**§5.2**).
- [x] **Step 4.2 — Create `PlayerNameCommandTest.kt`:**
  - Write all 12 tests in `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/PlayerNameCommandTest.kt` (**§5.3**).
- [x] **Step 4.3 — Create `PlayerNameSettingsSyncTest.kt`:**
  - Write `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/PlayerNameSettingsSyncTest.kt` (**§5.4**).
- [x] **Step 4.4 — Run test suites & verify clean test artifacts:**
  - Ran `./gradlew :feature:funhouse-engine-kotlin:desktopTest :feature:wander-engine-kotlin:desktopTest` — `PlayerNameCommandTest` (12/12), `MultiplayerHostJoinTest`, `NetworkMessageCompatTest`, and `FunHouseEngineTest` all passed; 8 pre-existing baseline failures in unrelated game CSV/save-path tests (`BUG-011`).
  - Ran `./gradlew :composeApp:desktopTest --tests "com.gepetto.funhouse.intentprocessors.*"` — PASSED (`PlayerNameSettingsSyncTest` and `MultiplayerWifiCheckTest`).
  - Reverted engine-test save file side effects with `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.

### Phase 5: Multiplatform Target Verification & Repository Hygiene
- [x] **Step 5.1 — Compile Android, Desktop, and Web (`wasmJs`) targets:**
  - Ran `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` — PASSED.
- [ ] **Step 5.2 — Compile iOS targets (`iosSimulatorArm64` and `iosArm64`):**
  - Blocked on this `macos-x86_64` host: Kotlin/Native disables `iosArm64`/`iosSimulatorArm64` on Intel Mac (`BUG-012`). Run on an Apple Silicon Mac.
- [x] **Step 5.3 — Assemble Android Debug APK (do NOT run plain `assemble`):**
  - Ran `./gradlew :composeApp:assembleDebug` — PASSED.
- [ ] **Step 5.4 — Manual check in the desktop app (owner preference: test FunHouse on desktop, not web):**
  - Run `./gradlew :composeApp:run` from `~/valdetaro/FunHouse` and drive the app:
    1. In the Profile/Settings banner, set the name to `Ana`. Start *Fun House* (single player): no name prompt appears, and `players` shows `Ana`.
    2. Type `help`: the list includes `NAME`. Type `name Captain Ana`: the confirmation appears.
    3. Go back to Home: the Profile banner shows `Captain Ana`. Toggle voice in the game, go back: the name is still `Captain Ana`.
    4. Quit and restart the app: the name is still `Captain Ana`.
  - Log any difference in §9.
- [x] **Step 5.5 — Final repository hygiene & Status header update:**
  - Run `git status --short` and `git diff --cached --name-only` in `~/valdetaro/FunHouse`:
    - Confirm `git diff --cached --name-only` is **empty** (nothing staged, `R-2`).
    - Confirm only files from **§3 (File Map)** appear in `git status --short` (no leftover temporary files outside `../build`).
  - Update the **Status** header at line 3 and append the final completion entry in **§8 (Change & Progress Log)**.

---

## 7. Quick Reference Verification Commands

Run all commands from `~/valdetaro/FunHouse`:

```bash
# 1. Engine unit & multiplayer integration tests
./gradlew :feature:funhouse-engine-kotlin:desktopTest :feature:wander-engine-kotlin:desktopTest

# 2. App MVI / Settings sync tests
./gradlew :composeApp:desktopTest --tests "com.gepetto.funhouse.intentprocessors.*"

# 3. Compile Android, Desktop, and Web
./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs

# 4. Compile iOS (Simulator + Device)
./gradlew compileKotlinIosSimulatorArm64 compileKotlinIosArm64

# 5. Build Android Debug APK
./gradlew :composeApp:assembleDebug

# 6. Manual check in the desktop app (Step 5.4)
./gradlew :composeApp:run

# 7. Revert engine-test side effects, then verify nothing is staged and no transient files exist
git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/
git diff --cached --name-only
git status --short
```

---

## 8. Change & Progress Log

| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :---: | :--- | :--- |
| **Rev 1** | 2026-12-20 | Planning Agent | Initial detailed living plan authored at baseline commit `c13c734` (`2.1.79` / `179`) after owner confirmed: (1) `name <new_name>` primary command with `newhandle` alias, (2) keep current role & description on rename, and (3) unify `playerNickName` and `playerHandle` across the app's Settings. Pre-logged baseline issues `BUG-001` through `BUG-005`. |
| **Rev 2** | 2026-12-20 | Review Agent | Reviewed against the code (no source change since `c13c734`; `HEAD` `1bf7e23` adds only this plan). **Fixed plan errors:** test 3 (old test 2) move-count check used `score`, which adds a move itself; `PlayerNameSettingsSyncTest` must set `AppData.packageFolder` before creating the processor and now names the dispatch call; new tests use their own `build/testfiles/` subfolder (`MultiplayerHostJoinTest` deletes the whole folder); `settingsProvider` scope stated (`autoSave`/`autoRestore`/`currentGame` stay on `currentSettings`); `sendToClient` is replaced, not overloaded; `BUG-004` description corrected (`saveLastJoinAddress` was not the cause; `usingVoice` reads were stale). **Design changes:** D-3 now removes the processor's settings snapshot; `MAX_PLAYER_NAME_LENGTH` moved to `Settings.kt` and enforced at the first-start prompt, Profile field, and `updatePlayerName` (`BUG-007`); joined players validate names locally and always send `newhandle` (D-6); exact `syncPlayer1FromSettings()` position in restore. **Owner decisions:** permanent player ID with host matching by ID then name, plus compatibility rules (D-9, D-10, `BUG-008`); lenient JSON reading (D-11, `BUG-009`); `BUG-006` (host `restore` reverts connected players' names) deferred, not fixed. **Other:** §4.5 player-state background; Step 5.4 manual desktop check (hygiene moved to 5.5); exact path to revert engine-test save files; removed the `MultiplayerWifiCheckTest.kt` row (not edited) and the stray `println` text in the `FunHouseEngineTest` row; noted help files are English-only; corrected `MultiplayerWifiCheckTest.kt` line count (183). D-2 precedence (`playerHandle` wins) kept as planned. |
| **Rev 3** | 2026-12-20 | Review Agent | Second-pass accuracy & completeness review at `HEAD` `835617e` (still no source change since `c13c734`). **Test fixes (§5.3):** fixed `Test 7` (`autoSave = true` overwrote `funhouse_single.sav.json` on rename before `restore`, leaving `syncPlayer1FromSettings()` untested — now verifies post-rename `autoSave` first, then `save slot1` -> `name PermanentName` -> `restore slot1`); added explicit client `"Would you like instructions?"` -> `"no"` handshakes and `waitFor` synchronization in `Test 8`–`Test 11` so client commands aren't consumed by the instructions prompt and `myPoints = 42` isn't wiped by `runGameForPlayer` init. **Settings & UI hardening (§4.1):** guarded `Settings.save()` with `isWebTarget || AppData.packageFolder.isNotEmpty()` (`BUG-010`) so `restore()` -> `ensurePlayerId()` never writes `/settingsSaved.json` at the OS root in uninitialized-folder tests (`MultiplayerWifiCheckTest`); added `normalizeStoredPlayerName` (control-char strip, whitespace collapse, 24-char cap) used by `effectivePlayerName()`, `updatePlayerName()`, and `restore()`; updated `SettingsContent.kt` to render `currentSettings.effectivePlayerName().ifEmpty { "Player" }` when not editing, normalize `nameInput` on `onDone`/edit start, and allow Backspace shortening when `it.length < nameInput.length`; refreshed `HangmanKotlin.playerName` from `currentSettings.effectivePlayerName()` after `updatePlayerName`. **Engine & checklist (§4.3, §6):** `getPlayer()` and `syncPlayer1FromSettings()` now fall back in memory to genre `HandleType`/`HandleDescription` and set `infoGiven = 1` even when `Settings.handleType` is blank; provided exact code block for `start(gameNickName)` lines 410–443; added `oldHandle != newName` guard before mDNS re-registration; aligned `Step 0.1`, `Step 1.1`, and `Step 3.2` checklist summaries with Rev 2/Rev 3 specs. |
| **Rev 4** | 2026-12-20 | Execution Agent | Executed Phases 0–4 and Steps 5.1, 5.3, 5.5 (all changes unstaged). All new tests (`PlayerNameCommandTest` 12/12, `PlayerNameSettingsSyncTest` 2/2, 4 new `NetworkMessageCompatTest` methods, `FunHouseEngineTest.testHelpCommand` `NAME` assertion), `MultiplayerHostJoinTest`, and `MultiplayerWifiCheckTest` passed. Android, Desktop, Web (`wasmJs`), and `:composeApp:assembleDebug` built cleanly. Logged 8 pre-existing unrelated engine test failures (`BUG-011`) and `macos-x86_64` Kotlin/Native iOS compile limitation (`BUG-012`). Left `Step 5.2` (iOS on Apple Silicon) and `Step 5.4` (manual desktop run) for the owner. |
| **Rev 5** | 2026-12-20 | Execution Agent | Fixed `BUG-013` (discovered during owner manual test on Android host + Mac client with an old save): Pass 2 legacy slot matching in `GengameKotlin.kt` (`JoinRequest`) now compares `it.handle.equals(pHandle, ignoreCase = true)` and suppresses the `"is now known as"` room broadcast when only capitalization changed. Added regression test `testLegacySlotWithoutPlayerIdMatchesCaseInsensitiveOnRejoin` in `PlayerNameCommandTest.kt` (13 tests total). |

---

## 9. Bug & Issue Tracker

Log **every** bug, test failure, or platform quirk discovered before or during execution here, even if fixed immediately.

| ID | Phase / Step | Symptom | Root Cause | Fix / Planned Fix | Affected Files | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Pre-Execution Audit | Changing player name in FunHouse (`newhandle`) does not update the name shown in the Home Profile/Settings banner, and editing the name in Profile/Settings still prompts `"Please enter your player handle:"` in FunHouse. Also `Settings.restore()` returns `"Unknown"` on its return value even though `currentSettings` got a sanitized `.copy(...)`. | `Settings.kt` has two disconnected fields: UI/Blackjack/Hangman use `playerNickName`, while `GengameKotlin` uses `playerHandle`. `Settings.restore()` line 56 mutates `currentSettings` via `.copy(playerNickName = "")` but line 61 returns original `result`. | Unify via `Settings.effectivePlayerName()` and `Settings.updatePlayerName(...)`, and sync both fields in `Settings.restore()` (**§4.1**, Phase 1). | `Settings.kt`, `SettingsContent.kt`, `SettingsBanner.kt`, `BaseKotlinGame.kt`, `Blackjack.kt`, `HangmanKotlin.kt`, `GengameKotlin.kt` | Planned (Phase 1 & 2) |
| **BUG-002** | Pre-Execution Audit | When a player **joins** a multiplayer game (`isClient == true`) and changes their name, their local app Settings (`settingsSaved.json`) are never updated, and disconnecting/rejoining fails to reclaim their player slot. | `sendCommand` sends `SubmitCommand` to the Host where `playerIndex != 1`; Host skips `settings.save()` and sends plain `TerminalUpdate` text back without notifying the client device to persist the new name. | Add optional `updatedHandle*` fields to `NetworkMessage.TerminalUpdate` (wire-compatible via `NetJson` `ignoreUnknownKeys = true`) and persist on the client upon confirmation (**§4.2–4.3**, Phase 2). | `NetworkMessage.kt`, `GengameKotlin.kt` | Planned (Phase 2) |
| **BUG-003** | Pre-Execution Audit | Single-player `autoRestore` and manual `restore` revert `players[1].handle` to old `.sav.json` values; `Player 1` lacks `gender`/`description`/`infoGiven` in `getPlayer()` (appearing as an unnamed tattooed individual to other players); and renaming skips `autoSave`. | `getPlayer()` leaves `gender`/`description`/`infoGiven` at defaults, `restoreGame()` replaces `players[1]` from `.sav.json` without re-applying `currentSettings`, and the rename branch `continue`s before the `autoSave` check. | Add `syncPlayer1FromSettings()` called at init and after `restoreGame()`/`restoreLegacyGame()`, populate `infoGiven = 1`, and run `saveGame(silent = true)` when `autoSave == 1` after rename (**§4.3**, Phase 2). | `GengameKotlin.kt` | Planned (Phase 2) |
| **BUG-004** | Pre-Execution Audit (corrected Rev 2) | Toggling Voice (`FunHouseAction.ToggleVoice`) after changing the player name wipes out the new name (and any wallet change) in `currentSettings` and `settingsSaved.json`. The processor's `settings.usingVoice` goes stale when voice is toggled in `SettingsBanner`/`SettingsContent`. | `FunHouseIntentProcessor` holds `var settings = Settings.restore()` snapshotted at startup; `ToggleVoice` calls `settings = settings.copy(...); settings.save()`, making the stale snapshot the new `currentSettings`, then replaces `currentSettings` with a copy (line 555). (`saveLastJoinAddress` is **not** a cause.) | Replace the snapshot with a property that delegates to `currentSettings`; `ToggleVoice` mutates and saves `currentSettings` (**§4.1.F**, D-3, Phase 1). | `FunHouseIntentProcessor.kt` | Planned (Phase 1) |
| **BUG-005** | Pre-Execution Audit | Running `:composeApp:desktopTest` unfiltered fails in `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` (`Expected website/version.json to exist`). | Pre-existing repo state: `../website` contains `versions.json` (plural), not `version.json` (also documented in `.artifacts/MULTIPLAYER_WIFI_CHECK_PLAN.md` `BUG-006`). Unrelated to player name changes (`R-1`). | Do not touch `DesktopUpdaterTest.kt` or `../website/versions.json` (`R-1`). Run intent-processor tests via `--tests "com.gepetto.funhouse.intentprocessors.*"`, or note pre-existing failure if full `:composeApp:desktopTest` is run. | `composeApp/src/desktopTest/.../DesktopUpdaterTest.kt`, `../website/versions.json` | Open (Pre-existing, out of scope) |
| **BUG-006** | Rev 2 Review | After a joined player renames, a host `restore` (or auto-restore from an older save) brings back the old name in that player's slot while the player is still connected; the player's device keeps the new name. | `restoreGame()` clears `players` and reloads every slot from the save file; live slots are re-added only if absent from the file. | **Deferred by the owner — do not fix in this plan.** Pre-existing. `syncPlayer1FromSettings()` covers only Player 1. The player ID (D-9) still lets the player reclaim the slot on the next rejoin (the host renames the slot then). | `GengameKotlin.kt` (`restoreGame`) | Open (Deferred) |
| **BUG-007** | Rev 2 Review | Names of any length enter through the engine's first-start prompt, the Profile text field, Blackjack, and Hangman, bypassing the 24-character limit (UI banner width, mDNS service name <= 63 bytes). | No shared limit; only the `name` command validates. | `MAX_PLAYER_NAME_LENGTH` in `Settings.kt`; validate the first-start prompt with `sanitizePlayerNameInput`; cap the Profile field; `updatePlayerName` caps as a safety net (**§4.1.A, §4.1.D, §4.3.2**). | `Settings.kt`, `SettingsContent.kt`, `GengameKotlin.kt` | Planned (Phase 1 & 2) |
| **BUG-008** | Rev 2 Review | A player who renames while not connected (or whose host restarts from a save made before an in-game rename) gets a new empty slot on rejoin; the old slot with position, points, and carried objects stays "Sleeping". | The host matches returning players only by `handle == pHandle` (line 750). | Permanent `playerId` in `Settings`, `JoinRequest`, and `PlayerInstance`; host matches by ID, then by name for slots without an ID; adopts the ID on first rejoin (**§4.3.5**, D-9, D-10). | `Settings.kt`, `NetworkMessage.kt`, `Models.kt`, `GengameKotlin.kt` | Planned (Phase 1 & 2) |
| **BUG-009** | Rev 2 Review | A settings file or save file with a field unknown to the running version fails to decode (settings reset to defaults; restore skipped). | `Settings.fromJson` and `restoreGame()` use strict default `Json`. | Read both with `Json { ignoreUnknownKeys = true }` (D-11). Already-released versions stay strict; going back to an older app version after this change can still reset settings (accepted risk). | `Settings.kt`, `GengameKotlin.kt` | Planned (Phase 1 & 2) |
| **BUG-010** | Rev 3 Review | Calling `Settings.restore()` when `AppData.packageFolder` is uninitialized (`""`) on non-Web platforms (e.g. `MultiplayerWifiCheckTest` constructing `FunHouseIntentProcessor` 7 times) triggers `ensurePlayerId()` -> `save()`, attempting to write `/settingsSaved.json` at the OS/drive root. | `File("", "settingsSaved.json")` resolves to `/settingsSaved.json` on macOS/Linux (printing `Read-only file system` stack traces) or `\settingsSaved.json` on the current Windows drive. | Guard `saveTextToFile` in `Settings.save()` with `if (isWebTarget || AppData.packageFolder.isNotEmpty())` while still updating `currentSettings` in memory (**§4.1.A**, D-2, Phase 1). | `Settings.kt` | Fixed (Phase 1) |
| **BUG-011** | Phase 4 / Step 4.4 | 8 tests in `:feature:funhouse-engine-kotlin:desktopTest` fail (`AliceGameTest.testAliceDataFilesAreConsistent`, `OzGameTest.testOzDataFilesAreConsistent`, `RobinHoodGameTest.testLockedDoorsDarkPlaceAndMissingItems`, `PinocchioGameTest.testLockedDoorsDarkPlaceAndMissingItems`, `PinocchioGameTest.testTheSnailOpensTheFairysHouseForLettuce`, `IslandGameTest.testRestoreInProgressSaveAndDigAndDoor`, `IslandGameTest.testDigGraveAndSandInSinglePlayer`, `AegisQuestGameTest.testAboutAndRoom102UnlockWithDisk`). | Pre-existing baseline mismatches unrelated to player-name changes: Alice/Oz CSVs have 4 shut ways vs expected 3; Robin Hood/Pinocchio CSV messages differ from assertions; Island/Aegis tests write save fixtures to `File(AppData.gameFolder)` instead of `File(AppData.packageFolder, AppData.gameFolder)`. | Out of scope (`R-1`). Do not edit unrelated tests or CSVs. | `AliceGameTest.kt`, `OzGameTest.kt`, `RobinHoodGameTest.kt`, `PinocchioGameTest.kt`, `IslandGameTest.kt`, `AegisQuestGameTest.kt` | Open (Pre-existing, out of scope) |
| **BUG-012** | Phase 5 / Step 5.2 | Cannot compile `iosArm64` / `iosSimulatorArm64` on this machine. | Host platform is `macos-x86_64`, which Kotlin/Native does not support. | Run `./gradlew compileKotlinIosSimulatorArm64 compileKotlinIosArm64` on an Apple Silicon Mac. | Environment (`macos-x86_64`) | Open (Environment limitation) |
| **BUG-013** | Manual Test (Android host + Mac client) | Rejoining an old save containing sleeping slot `goblin` from a Mac client whose Settings had `Goblin` created a duplicate slot `Goblin`, so `name Elmo` renamed the new slot to `Elmo` while leaving `goblin (Sleeping)` behind in `players` and `look`. | `JoinRequest` Pass 2 (`GengameKotlin.kt` line 934) matched legacy slots (`playerId.isEmpty()`) with case-sensitive `it.handle == pHandle`. | Changed Pass 2 to `it.handle.equals(pHandle, ignoreCase = true)`, suppressed the room `"is now known as"` notice on case-only updates, and added `testLegacySlotWithoutPlayerIdMatchesCaseInsensitiveOnRejoin` in `PlayerNameCommandTest.kt`. | `GengameKotlin.kt`, `PlayerNameCommandTest.kt` | Fixed (Rev 5) |
