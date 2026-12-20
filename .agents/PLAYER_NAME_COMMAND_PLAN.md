# FunHouse Player Name Command & Permanent Settings Plan (Living Document)

**Status (Rev 1, 2026-12-20):** Plan authored and confirmed with owner; ready for execution starting at **Phase 0 (`Step 0.1`)**. No application source files have been modified yet.
- **Baseline commit:** `c13c734` (`versionName = "2.1.79"`, `versionCode = "179"` in `gradle/libs.versions.toml`).
- **Completed:** Root-cause investigation, architectural design, owner sign-off on all 3 design questions, and creation of this living plan in `.agents/PLAYER_NAME_COMMAND_PLAN.md`.
- **Remaining:** Phases 0–5 (`Step 0.1` through `Step 5.4`).
- **Active blocker / handoff note:** None. Execute sequentially from `Step 0.1`. Remember never to stage, commit, or push changes (`R-2`).

**Owner:** Luiz Valdetaro.
**Applicable rules:** `.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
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
   - **Log every bug, compile error, test failure, or unexpected platform quirk** in **§9 (Bug & Issue Tracker)** using the next sequential ID (`BUG-006`, `BUG-007`, ...). Log the issue **even if you fix it immediately in the same step**, recording phase/step, symptom, root cause, fix, affected files, and status.
3. **When pausing, blocked, or finishing a session:**
   - Update the **Status** header at line 3 with the exact current step, modified files in the working tree, verification commands that passed, and what the next agent (or owner) must do next.
   - Run the repository hygiene check in **Step 5.4** so no transient test artifacts or staged changes remain.

---

## 1. Context, Root-Cause Analysis & Confirmed Requirements

### 1.1 Problem Statement
Players in the 12 FunHouse engine games (*FunHouse*, *Island*, *Space Station Aegis*, *Steam Boat*, *Pinocchio*, *Peter and the Lost Boys*, *Robin Hood*, *Winnie's Hunny*, *Nutcracker and the Mouse King*, *The Wonderful Wizard of Oz*, *The Adventures of Gulliver*, and *Alice's Adventures in Wonderland*) need an intuitive in-game command to change their player name, and that change must become **permanent in the app's Settings** (`settingsSaved.json`) across single-player, multiplayer host, and multiplayer joined-client sessions.

### 1.2 Baseline Root Causes Discovered (Pre-Logged in §9 as `BUG-001`–`BUG-004`)
1. **Unintuitive command hidden from in-game `help`:** `GengameKotlin.kt` (lines 1017–1086) intercepts `newhandle <name>`, and the 12 `.md` help files list `newhandle NAME`, but `printInstructions()` (`help` / `?`, lines 1111–1126) omits it completely, and typing `name <new_name>` fails in the parser (`"I don't understand the word ..."`).
2. **Split player name fields in `Settings` (`BUG-001`):** `Settings.kt` has both `playerNickName` and `playerHandle`. The Home Profile/Settings UI (`composeApp/.../ui/main/SettingsContent.kt`), `SettingsBanner.kt`, `BaseKotlinGame.kt`, `Blackjack.kt`, and `HangmanKotlin.kt` read and write **`playerNickName`**, whereas `GengameKotlin.kt` reads and writes **`playerHandle`**. Consequently, changing the name inside the FunHouse engine never updates the name shown in the app's Profile/Settings UI, and setting a name in the Profile/Settings UI is ignored by `GengameKotlin` at game startup (`if (settings.playerHandle.trim().isEmpty())` still prompts for a handle). Also, `Settings.restore()` sanitizes `"Unknown"` into `currentSettings` via `.copy(...)` (line 56) but returns the unsanitized `result` (line 61).
3. **Multiplayer joined clients never persist name changes locally (`BUG-002`):** When a joined player (`isClient == true`) submits a command, `GengameKotlin.sendCommand` forwards `NetworkMessage.SubmitCommand` over WebSocket to the Host. On the Host, `playerIndex != 1`, so `settings.save()` is skipped (rightfully, on the host device), and the **client device's** `settingsSaved.json` is never updated. As a secondary bug, if that client disconnects and rejoins, reconnect slot matching (`GengameKotlin.kt` line 750: `it.handle == pHandle`) fails because the client reconnects with its old `Settings` name.
4. **Save/restore & `PlayerInstance` initialization bugs (`BUG-003`):**
   - `getPlayer()` (lines 131–144) leaves Player 1's `gender`, `description`, and `infoGiven` at `""`, `""`, and `0`, causing other players in the same room to see `"There is an individual here. No description except there is a '1' tattooed in."` for the Host.
   - Single-player `autoRestore` (line 948) and manual `restore` (`restoreGame()`, lines 2191–2197) overwrite `players[1].handle` with whatever stale handle was stored inside `.sav.json`.
   - `newhandle` `continue`s at line 1085 before `if (autoSave == 1) saveGame(silent = true)` at line 1105, leaving `.sav.json` out of date if the player exits immediately after renaming.
5. **Stale `settings` snapshot in `FunHouseIntentProcessor` (`BUG-004`):** `FunHouseIntentProcessor` snapshots `var settings = Settings.restore()` at initialization (line 48). When the user later toggles voice in-game (`FunHouseAction.ToggleVoice`, line 543) or saves a manual join address (`saveLastJoinAddress`, line 649), `settings = settings.copy(...); settings.save()` overwrites `currentSettings` and `settingsSaved.json` with that stale snapshot, wiping out any in-game or Profile name change made during the session.

### 1.3 Owner-Confirmed Design Decisions
1. **Command keyword:** Primary command is **`name <new_name>`**, keeping **`newhandle <new_name>`** as a backwards-compatible alias. Typing `name` (or `newhandle`) with no argument prints the player's current name and usage.
2. **Character role & description (`HandleType` / `HandleDescription`):** **Keep current.** Changing the player's name preserves the player's existing role (`player.gender` / `settings.handleType`) and description (`player.description` / `settings.handleDescription`), only assigning a random genre-matching one if currently blank.
3. **Unified player name across the app:** Unify and synchronize `playerNickName` and `playerHandle` in `Settings` so the Home Profile/Settings screen, `SettingsBanner`, all 12 FunHouse engine games (Single-Player, Host, and Joined Client), *Blackjack*, and *Hangman* all share one permanent player name in `settingsSaved.json`.

### 1.4 Out of Scope
- Modifying any game engine other than `:feature:funhouse-engine-kotlin` (except routing `Blackjack.kt` through `currentSettings.updatePlayerName(...)` so it stays unified with `playerHandle`).
- Modifying `FunHouseLegacy` or `GepettoLabs` libraries.
- Bumping `versionCode` / `versionName` in `gradle/libs.versions.toml` (owner responsibility).

---

## 2. Hard Rules & Architectural Decisions

### 2.1 Hard Rules (from Workspace & Project `AGENTS.md`)
- **R-1 — Strict scope:** Touch only the files listed in **§3 (File Map)**. Do not add unrequested features or refactor unrelated modules.
- **R-2 — Never stage, commit, or push:** Never run `git add`, `git commit`, or `git push`. Leave all modified and new files unstaged in the working tree for owner inspection.
- **R-3 — Logging via `GcLog` only:** Use `club.gepetto.GcLog` (`GcLog.d`, `GcLog.w`, `GcLog.e`) for all logs. Never use `println`, `android.util.Log`, or `Timber` in production or new test code.
- **R-4 — KMP compatibility:** Keep common logic in `commonMain` free of platform-specific APIs that lack shims on `wasmJs` and `ios` (`shared/common` provides shims only where already declared).
- **R-5 — Testing discipline:** Use `kotlin.test` (`@Test`, `assertEquals`, `assertTrue`, `assertFalse`). Place all temporary test files inside `build/testfiles/` (`~/valdetaro/.agents/AGENTS.md` Rule 15 — never at module root or inside `composeResources`). Wrap all mutations of `AppData.packageFolder` and `currentSettings` in `try-finally` blocks (`Rule 5`). If a pre-existing test fails, assume new code caused it first (`Rule 0`).
- **R-6 — Build verification:** Always use `./gradlew`. Compile/check Android, Desktop, Web (`wasmJs`), and iOS targets, plus `:composeApp:assembleDebug`, without running plain `./gradlew assemble` (to avoid building release variants).
- **R-7 — Technical writing (ASD-STE100):** All user-facing help text (`.md` files, `printInstructions()`, and `.docs/HOW_IT_WORKS.md`) must follow ASD-STE100 Simplified Technical English and never use LaTeX/KaTeX syntax.
- **R-8 — Preserve `FunHouseIntentProcessor` no-arg constructor:** Desktop/iOS/Web Koin (`single { FunHouseIntentProcessor() }`) and Android `ViewModelProvider` reflection require every primary-constructor parameter on `FunHouseIntentProcessor` to have a default value.

### 2.2 Architectural Decisions

| ID | Decision | Rationale |
| :--- | :--- | :--- |
| **D-1** | Add `const val DEFAULT_SETTINGS_FILE = "settingsSaved.json"`, `fun effectivePlayerName(): String`, and `fun updatePlayerName(newName: String, filename: String = DEFAULT_SETTINGS_FILE)` to `Settings` in `shared/common/.../models/Settings.kt`. | Provides a single source of truth that trims and synchronizes both `playerNickName` and `playerHandle` and persists to disk. Keeping both JSON fields populated preserves backwards compatibility with existing `settingsSaved.json` files and every game module reading either field (`BUG-001`). |
| **D-2** | Update `Settings.restore(filename)` and `Settings.save(filename)` so: (a) `"Unknown"` is sanitized to `""` on the returned `Settings` object itself; (b) `val unified = playerHandle.trim().ifEmpty { playerNickName.trim() }` populates both `playerNickName` and `playerHandle`; and (c) global `currentSettings` is reassigned only when `filename == DEFAULT_SETTINGS_FILE`. | Fixes `BUG-001` on upgrade for existing users regardless of which field was previously populated, fixes `Settings.restore()` returning an unsanitized copy, and allows multi-engine unit tests using custom filenames (e.g. `host_settings.json`, `client_settings.json`) to save without clobbering global `currentSettings`. |
| **D-3** | Fix `FunHouseIntentProcessor` (`ToggleVoice`, `saveLastJoinAddress`, and `usingVoice` reads) to synchronize `this.settings` with `currentSettings` before mutating/saving rather than copying a stale startup snapshot. | Prevents `ToggleVoice` or `MpHostPicked`/`MpManualConnect` from overwriting an in-game `name` change or Profile `SettingsContent` edit with stale startup values (`BUG-004`). |
| **D-4** | Parse `name` and `newhandle` identically at the top of the command loop in `GengameKotlin.runGameForPlayer` via `handleNameCommand(playerIndex, rawArg)` before `numMovements++` and before the classic 2-word vocabulary parser. Enforce `MAX_PLAYER_NAME_LENGTH = 24`, strip one pair of matching surrounding quotes (`"..."` or `'...'`), reject control characters, collapse internal whitespace runs to single spaces, and in multiplayer reject names already in use (case-insensitively) by another active player. | Allows multi-word or arbitrary player names not in `verbTable`/`nounTable`, avoids charging a movement-point penalty, fits UI banners (`SettingsContent` max 200 dp) and mDNS service names (`<game>_<handle>` <= 63 bytes), and keeps player identities unique for room broadcasts and reconnect matching. |
| **D-5** | **Keep current role & description:** In `handleNameCommand`, retain `player.gender` (`handleType`) and `player.description` (`handleDescription`) when non-blank; generate a random genre-matching `HandleType` / `HandleDescription` **only** when blank. Set `player.infoGiven = 1`. | Matches owner confirmation #2 ("keep current") and fixes `Player 1` showing as an unnamed tattooed individual to other players (`BUG-003`). |
| **D-6** | **Backwards-compatible wire persistence for Joined Clients:** Add optional nullable fields `val updatedHandle: String? = null`, `val updatedHandleType: String? = null`, `val updatedHandleDescription: String? = null` to `NetworkMessage.TerminalUpdate`. When a client (`isClient == true`) runs `name <arg>`, send `SubmitCommand("newhandle <arg>")` on the wire and record `pendingClientRename`. On receiving `TerminalUpdate`, if `updatedHandle` is non-blank (new host) — or if `updatedHandle == null`, `pendingClientRename != null`, and `msg.text` confirms legacy `"Your handle "` (old host) — persist the new name to the client's local `Settings` **before** invoking the terminal callback. | Default `Json` omits `null` defaulted properties on the wire, and `NetJson` uses `ignoreUnknownKeys = true`, so New Host <-> Old Client and New Client <-> Old Host remain 100% wire-compatible without adding a new `NetworkMessage` subclass that older peers cannot deserialize (`BUG-002`). Persisting before `onNewTerminalDataReceived` eliminates test/UI race conditions. |
| **D-7** | Add `internal var settingsProvider: () -> Settings = { currentSettings }` and `internal var settingsFileName: String = DEFAULT_SETTINGS_FILE` on `GengameKotlin`. | Production code uses `currentSettings` and `"settingsSaved.json"` automatically, while `PlayerNameCommandTest` can run a `Host` engine and a `Client` engine concurrently in the same JVM with isolated `Settings` instances and files under `build/testfiles/` to prove client rename updates client settings without touching host settings (and vice versa). |
| **D-8** | Add `private fun syncPlayer1FromSettings()` in `GengameKotlin` and call it after `Player 1` initialization (`getPlayer()`, `startServer()`, `runGameForPlayer(1)`) and at the end of `restoreGame()` and `restoreLegacyGame()` when `!isClient`. Also trigger `if (!isClient && autoSave == 1) saveGame(silent = true)` after a successful rename. | Ensures `.sav.json` and legacy `.gameengsav` restores never revert the player's permanent `Settings` name, while keeping auto-saved `.sav.json` files up to date (`BUG-003`). |

---

## 3. File Map (Verified at Baseline Commit `c13c734`)

| Path (relative to `~/valdetaro/FunHouse`) | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `shared/common/src/commonMain/kotlin/models/Settings.kt` | 103 | Add `DEFAULT_SETTINGS_FILE`, `effectivePlayerName()`, `updatePlayerName(...)`; fix `restore()` to sanitize `"Unknown"`, unify `playerNickName`/`playerHandle`, and only set `currentSettings` when `filename == DEFAULT_SETTINGS_FILE`; update `save()` to only set `currentSettings = this` when `filename == DEFAULT_SETTINGS_FILE`. |
| `shared/common/src/commonMain/kotlin/jni/BaseKotlinGame.kt` | 110 | Route `greetings()` through `currentSettings.effectivePlayerName()` and `Companion.updatePlayerName(name)` through `currentSettings.updatePlayerName(name)`. |
| `shared/common/src/commonMain/kotlin/SettingsBanner.kt` | 67 | Display `currentSettings.effectivePlayerName().ifEmpty { "Player" }` instead of raw `playerNickName`. |
| `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/SettingsContent.kt` | 254 | Initialize `nameInput` from `currentSettings.effectivePlayerName()`; call `currentSettings.updatePlayerName(it)` in `onValueChange` (keeping raw `nameInput = it` so spaces can be typed naturally). |
| `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt` | 791 | Keep `settings` synchronized with `currentSettings` in `ToggleVoice`, `saveLastJoinAddress`, and game-start/resume `usingVoice` reads so stale snapshots never overwrite `currentSettings` (`BUG-004`). |
| `feature/blackjack/src/commonMain/kotlin/jni/Blackjack.kt` | 304 | Check `currentSettings.effectivePlayerName().isEmpty()` on start and call `currentSettings.updatePlayerName(command)` when capturing initial player name. |
| `feature/hangman-kotlin/src/commonMain/kotlin/jni/HangmanKotlin.kt` | 512 | Read `playerName = currentSettings.effectivePlayerName()` in `restoreStats()`. |
| `feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/NetworkMessage.kt` | 56 | Add optional `updatedHandle: String? = null`, `updatedHandleType: String? = null`, `updatedHandleDescription: String? = null` to `NetworkMessage.TerminalUpdate`. |
| `feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` | 2307 | Add `settingsProvider` & `settingsFileName`; unify `effectivePlayerName()` reads; add `syncPlayer1FromSettings()`; implement `name` + `newhandle` via `handleNameCommand(...)` (keeping current role/desc, validating input & duplicates, persisting for Host/Single-player & via `TerminalUpdate` for Joined Client, triggering `autoSave`, updating mDNS); add `NAME` to `printInstructions()`. |
| `shared/common/src/commonMain/composeResources/files/funhouse.md` | 74 | Line 57: replace `* **newhandle** *NAME* - Change your player name.` with `* **name** *NAME* - Change your player name.` |
| `shared/common/src/commonMain/composeResources/files/island.md` | 75 | Line 56: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/aegisquest.md` | 76 | Line 57: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/steamboat.md` | 88 | Line 67: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/pinocchio.md` | 90 | Line 69: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/peter.md` | 91 | Line 70: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/robinhood.md` | 88 | Line 67: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/winnie.md` | 88 | Line 67: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/nutcracker.md` | 92 | Line 71: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/oz.md` | 93 | Line 72: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/gulliver.md` | 101 | Line 80: same `newhandle` -> `name` help update. |
| `shared/common/src/commonMain/composeResources/files/alice.md` | 97 | Line 76: same `newhandle` -> `name` help update. |
| `feature/funhouse-engine-kotlin/src/commonTest/kotlin/com/funhouse/funhouse_engine/NetworkMessageCompatTest.kt` | 121 | Add wire-compatibility tests verifying default `TerminalUpdate` omits null `updatedHandle*` fields and enriched `TerminalUpdate` round-trips cleanly. |
| `feature/funhouse-engine-kotlin/src/commonTest/kotlin/com/funhouse/funhouse_engine/FunHouseEngineTest.kt` | 249 | Remove `println` in existing assertions only if untouched? **Keep unrelated lines untouched (`R-1`)**; add `assertTrue(receivedOutput.contains("NAME"), ...)` to `testHelpCommand()`. |
| `feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/PlayerNameCommandTest.kt` | **New file** | Comprehensive unit & integration tests (using `build/testfiles/` and `try-finally`) for `Settings` unification, single-player `name`/`newhandle`, keeping role/description, validation & duplicate rejection, save/restore persistence, host rename, client rename persisting to client `Settings`, and client rejoin under the new name. |
| `composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/MultiplayerWifiCheckTest.kt` | 217 | Add a focused test (or new `SettingsSyncTest.kt` in `composeApp/src/desktopTest/.../intentprocessors/`) verifying `FunHouseAction.ToggleVoice` does not overwrite an in-game `currentSettings.updatePlayerName(...)` change (`BUG-004`). Prefer a separate small test file `PlayerNameSettingsSyncTest.kt` to keep `MultiplayerWifiCheckTest.kt` focused. |
| `composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/PlayerNameSettingsSyncTest.kt` | **New file** | Tests that `FunHouseIntentProcessor` preserves in-game `currentSettings` player name updates across `ToggleVoice` and `BackClicked`. |
| `.docs/HOW_IT_WORKS.md` | 254 | Document unified `playerNickName`/`playerHandle` persistence and the `name` (`newhandle`) engine command in §8 / §10 / §11 (ASD-STE100). |
| `.agents/PLAYER_NAME_COMMAND_PLAN.md` | **This file** | Living execution plan, progress log (§8), and bug tracker (§9). |

---

## 4. Detailed Technical Specification

### 4.1 Unified Player Name in `Settings.kt`, `BaseKotlinGame.kt`, `SettingsBanner.kt`, `SettingsContent.kt`, `Blackjack.kt`, `HangmanKotlin.kt`, and `FunHouseIntentProcessor.kt`

#### A. `shared/common/src/commonMain/kotlin/models/Settings.kt`
1. Define constant at bottom of file alongside `WALLET_KEY`:
   ```kotlin
   const val DEFAULT_SETTINGS_FILE = "settingsSaved.json"
   ```
2. Add instance methods on `Settings`:
   ```kotlin
   fun effectivePlayerName(): String {
       val handle = playerHandle.trim()
       if (handle.isNotEmpty()) return handle
       val nick = playerNickName.trim()
       if (nick.isNotEmpty() && nick != "Unknown") return nick
       return ""
   }

   fun updatePlayerName(newName: String, filename: String = DEFAULT_SETTINGS_FILE) {
       val cleaned = newName.trim()
       this.playerNickName = cleaned
       this.playerHandle = cleaned
       this.save(filename)
   }
   ```
3. Update `Settings.Companion.restore` and `Settings.save`:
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
       return resolved
   }
   ```
   And in `save`:
   ```kotlin
   fun save(filename: String = DEFAULT_SETTINGS_FILE) {
       if (filename == DEFAULT_SETTINGS_FILE) {
           currentSettings = this
       }
       com.funhouse.shared.common.utils.saveTextToFile(filename, this.toJson())
   }
   ```

#### B. `shared/common/src/commonMain/kotlin/jni/BaseKotlinGame.kt`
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

#### C. `shared/common/src/commonMain/kotlin/SettingsBanner.kt`
- Line 40:
  ```kotlin
  Text(text = currentSettings.effectivePlayerName().ifEmpty { "Player" }, fontSize = 24.sp)
  ```

#### D. `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/main/SettingsContent.kt`
- Line 56:
  ```kotlin
  var nameInput by remember { mutableStateOf(currentSettings.effectivePlayerName()) }
  ```
- Lines 73–77 (`BasicTextField.onValueChange`):
  ```kotlin
  onValueChange = {
      nameInput = it
      currentSettings.updatePlayerName(it)
  },
  ```
  *(Note: Keep `nameInput = it` untrimmed so the user can type spaces between words in the text field while `currentSettings.updatePlayerName(it)` trims what is persisted to `playerNickName`/`playerHandle`.)*

#### E. `feature/blackjack/src/commonMain/kotlin/jni/Blackjack.kt` & `feature/hangman-kotlin/src/commonMain/kotlin/jni/HangmanKotlin.kt`
- In `Blackjack.kt` line 39: `if (currentSettings.effectivePlayerName().isEmpty())`
- In `Blackjack.kt` lines 58–59: replace `currentSettings.playerNickName = command; currentSettings.save()` with `currentSettings.updatePlayerName(command)`.
- In `HangmanKotlin.kt` line 112: `playerName = currentSettings.effectivePlayerName()`.

#### F. `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt` (`BUG-004`)
- In `FunHouseAction.ToggleVoice` (lines 542–556):
  ```kotlin
  FunHouseAction.ToggleVoice -> {
      val newUsingVoice = !currentSettings.usingVoice
      currentSettings.usingVoice = newUsingVoice
      currentSettings.save()
      settings = currentSettings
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
- In `saveLastJoinAddress` (lines 649–654):
  ```kotlin
  private fun saveLastJoinAddress(address: String, port: Int) {
      currentSettings.lastJoinAddress = address
      currentSettings.lastJoinPort = port
      currentSettings.save()
      settings = currentSettings
  }
  ```
- In `FunHouseAction.BackClicked` right before returning to `FunHouseState.Loaded` from gameplay (around line 308): sync `settings = currentSettings` so `processor.settings` always reflects any in-game changes.

---

### 4.2 Wire Protocol Extension in `NetworkMessage.kt`

In `feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/NetworkMessage.kt`, update `TerminalUpdate` (line 36):

```kotlin
    @Serializable
    data class TerminalUpdate(
        val text: String,
        val updatedHandle: String? = null,
        val updatedHandleType: String? = null,
        val updatedHandleDescription: String? = null
    ) : NetworkMessage()
```

**Why this is 100% backwards-compatible:**
- Outgoing messages are encoded with `Json` (where `encodeDefaults == false`). Normal `TerminalUpdate("...")` calls emit the exact legacy JSON `{"type":"...TerminalUpdate","text":"..."}` verified by `NetworkMessageCompatTest.testExistingMessagesDecodeFromLiteralWireJson`.
- Even when `updatedHandle*` fields are non-null (on a client rename confirmation), older clients decode incoming frames with `NetJson = Json { ignoreUnknownKeys = true }`, so unknown properties are ignored cleanly and `text` still prints.

---

### 4.3 Engine Implementation in `GengameKotlin.kt`

In `feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`:

#### 1. Constants & Testable Settings Hooks
- In `companion object`:
  ```kotlin
  const val MAX_PLAYER_NAME_LENGTH = 24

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

#### 2. Consistent Player 1 Identity & Restore Sync (`syncPlayer1FromSettings`)
- Update `getPlayer()` (lines 131–144):
  ```kotlin
  private fun getPlayer(): PlayerInstance {
      val idx = activePlayerIdx
      return players.getOrPut(idx) {
          val s = settingsProvider()
          val p1Name = s.effectivePlayerName().ifEmpty { "Host" }
          PlayerInstance(
              index = idx,
              use = 1,
              online = 1,
              handle = if (idx == 1) p1Name else "Player_$idx",
              gender = if (idx == 1) s.handleType else "",
              description = if (idx == 1) s.handleDescription else "",
              infoGiven = if (idx == 1 && s.effectivePlayerName().isNotEmpty() && s.handleType.isNotEmpty()) 1 else 0
          )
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
      if (s.handleType.isNotEmpty()) {
          p1.gender = s.handleType
      }
      if (s.handleDescription.isNotEmpty()) {
          p1.description = s.handleDescription
      }
      if (p1.handle.isNotEmpty() && p1.gender.isNotEmpty()) {
          p1.infoGiven = 1
      }
  }
  ```
- Call `syncPlayer1FromSettings()`:
  1. In `start(gameNickName)` startup block (lines 410–443):
     - Replace `settings.playerHandle.trim().isEmpty()` with `settings.effectivePlayerName().isEmpty()`.
     - When prompting at startup (`!isUnitTest`), assign `handleType`/`handleDescription` if blank and call `settings.updatePlayerName(handleInput, settingsFileName)`.
     - In the `else if (!isUnitTest)` branch, ensure `val unified = settings.effectivePlayerName()` is synced to both `playerNickName` and `playerHandle` before `settings.save(settingsFileName)`.
  2. In `startServer()` (lines 653–656 & 678 & 717):
     - Store `currentServerBindAddress = bindAddress`.
     - Call `syncPlayer1FromSettings()` after `getPlayer()` (replacing manual `if (settings.playerHandle.isNotEmpty()) p1.handle = ...`).
     - Read `settingsProvider().effectivePlayerName().ifEmpty { "Host" }` for `hostHandle` and `HostInfoRequest` fallback.
  3. In `runGameForPlayer(playerIndex)` for `playerIndex == 1` (around line 965):
     - Ensure `getPlayer()` is materialized and call `syncPlayer1FromSettings()` right after initial setup / `autoRestore`.
  4. In `restoreGame()` (around line 2206) and `restoreLegacyGame()` (around line 2297):
     - Call `if (!isClient) syncPlayer1FromSettings()` right before returning `true` (and before `describeRoom()`).

#### 3. Client Send & Receive Flow (`sendCommand`, `startClient`, `sendToClient`)
- Overload/update `sendToClient`:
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
- In `sendCommand(command: String)` when `isClient == true` (lines 500–515):
  - Check `val (isNameCmd, rawArg) = parseNameCommand(command)`.
  - Determine wire text:
    - If `isNameCmd`:
      - Validate `when (val v = sanitizePlayerNameInput(rawArg))`:
        - `is PlayerNameValidation.Valid`: set `pendingClientRename = v.cleanName` and send `"newhandle ${v.cleanName}"` (so both new and older hosts accept it!).
        - Otherwise: set `pendingClientRename = null` and send `command` as-is (so the host prints current name + usage or the validation message).
    - If not `isNameCmd`, leave `wireCommand = command`.
- In `startClient(...)`:
  - Line 538 (`onOpen`): read `val settings = settingsProvider()` and `val handle = settings.effectivePlayerName().ifEmpty { "Player_" + Random.nextInt(1000) }`.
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
                    msg.text.contains("too long") ||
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
                    if (isMultiplayer && !isClient && !isUnitTest) {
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

#### 5. In-Game `help` / `?` (`printInstructions`)
In `GengameKotlin.printInstructions()` (lines 1111–1126):
- Add one sentence before `"Available commands:\n"`:
  `"To change your player name, say 'name' followed by your new name.\n"`
- Append `, NAME` to the `"Available commands:\n"` list:
  `"... GOAL, GOALS, PLAYERS, PLACES, NAME\n"`

---

### 4.4 Help Markdown Files (All 12 Games) & `.docs/HOW_IT_WORKS.md`

1. In all 12 files under `shared/common/src/commonMain/composeResources/files/`:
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

2. In `.docs/HOW_IT_WORKS.md`:
   - In **§8 (Multiplayer)**, note that `name <new_name>` (alias `newhandle`) changes a player's name while keeping their current character role/description, broadcasts the change to players in the same room, and persists permanently to each device's `settingsSaved.json` (via optional `updatedHandle*` fields on `TerminalUpdate` for joined clients).
   - In **§10 (Persistence and settings)**, note that `Settings.playerNickName` and `Settings.playerHandle` are unified via `Settings.updatePlayerName` / `effectivePlayerName`.
   - In **§11 (Testing)**, list `PlayerNameCommandTest` and `PlayerNameSettingsSyncTest`.

---

## 5. Testing Specification

All tests must use `kotlin.test`, write temporary files exclusively under `build/testfiles/`, and restore all global state (`AppData.packageFolder`, `currentSettings`) in `finally` blocks (`R-5`).

### 5.1 `NetworkMessageCompatTest.kt` (`:feature:funhouse-engine-kotlin` `commonTest`)
Add two tests:
1. `testTerminalUpdateDefaultOmitsNullHandleFields`:
   - Encode `NetworkMessage.TerminalUpdate("Hello\n")` with `Json`.
   - Assert the serialized JSON object does **not** contain keys `"updatedHandle"`, `"updatedHandleType"`, or `"updatedHandleDescription"`.
2. `testTerminalUpdateWithUpdatedHandleRoundTripsAndDecodes`:
   - Encode `NetworkMessage.TerminalUpdate(text = "Your name is now Maria.\n", updatedHandle = "Maria", updatedHandleType = "Pirate", updatedHandleDescription = "A swashbuckling buccaneer seeking plunder")`.
   - Decode with `NetJson` and assert all 4 properties match.

### 5.2 `FunHouseEngineTest.kt` (`:feature:funhouse-engine-kotlin` `commonTest`)
- In `testHelpCommand`, add:
  `assertTrue(receivedOutput.contains("NAME"), "Help output should list the NAME command")`

### 5.3 `PlayerNameCommandTest.kt` (`:feature:funhouse-engine-kotlin` `desktopTest`, **new file**)
Use a `withIsolatedTestDir` helper creating a temp directory inside `File("build/testfiles")` and restoring `AppData.packageFolder` and `currentSettings` in `finally`. Cover these 9 test methods:
1. `testSettingsRestoreUnifiesNicknameAndHandleAndSanitizesUnknown`:
   - Case A: JSON with `{"playerNickName":"Luiz","playerHandle":""}` -> `Settings.restore(...)` sets both `playerNickName == "Luiz"` and `playerHandle == "Luiz"`.
   - Case B: JSON with `{"playerNickName":"","playerHandle":"Captain"}` -> both equal `"Captain"`.
   - Case C: JSON with `{"playerNickName":"Unknown","playerHandle":""}` -> both equal `""` on the returned instance as well as `currentSettings`.
2. `testSinglePlayerNameCommandPersistsToSettingsAndKeepsRoleAndDescription`:
   - Pre-populate `Settings` with `playerNickName = "OldName"`, `playerHandle = "OldName"`, `handleType = "Wizard"`, `handleDescription = "A master of arcane spells and ancient lore"`.
   - Start `funhousesingle`, run `name Captain Luiz`.
   - Assert terminal prints `"Your name was changed from OldName to Captain Luiz."`, `players` command shows `"Captain Luiz"`, `settingsSaved.json` on disk decodes with `playerNickName == "Captain Luiz"`, `playerHandle == "Captain Luiz"`, and **`handleType == "Wizard"` & `handleDescription == "A master of arcane spells and ancient lore"` (unchanged!)**.
   - Assert `score` shows `0` movement points lost (`numMovements == 0`).
3. `testNewhandleAliasAndQuotedNamesWork`:
   - Test `newhandle "Sir Robin"` -> sets name to `"Sir Robin"` and saves to `settingsSaved.json`.
4. `testNameWithoutArgsPrintsCurrentNameAndUsage`:
   - Send `name` -> output contains `"Your current name is"` and `"Usage: name <new_name>"`; saved name is unchanged.
5. `testNameValidationRejectsTooLong`:
   - Send `name` with a 25-character string -> output contains `"too long"` and `"24"`; saved name is unchanged.
6. `testSaveAndRestorePreservesUpdatedSettingsName`:
   - Start game with `"InitialName"`, run `save`, then run `name PermanentName`, then run `restore`.
   - Assert `players` still shows `"PermanentName"` (not reverted to `"InitialName"`), and with `autoSave = true`, `funhouse_single.sav.json` records `"PermanentName"`.
7. `testMultiplayerHostRenamePersistsToHostSettingsAndNotifiesRoom`:
   - Start `Host` (`hostSettings` in `host_settings.json` = `"HostOne"`, `handleType = "Ghost"`, `handleDescription = "A spooky phantom drifting between rooms"`) and `Client` (`clientSettings` in `client_settings.json` = `"Guest"`, `handleType = "Pirate"`, `handleDescription = "A swashbuckling buccaneer seeking plunder"`) on a free test port (e.g. `8110`), put both in the same room.
   - Host sends `name MasterHost`.
   - Assert `host_settings.json` on disk has `playerNickName == "MasterHost"` and `playerHandle == "MasterHost"` and preserved `"Ghost"`, `client_settings.json` still has `"Guest"`, Client terminal receives `"HostOne is now known as MasterHost."`, and `probeHostInfo` reports `hostHandle == "MasterHost"`.
8. `testMultiplayerClientRenamePersistsToClientSettingsAndAllowsRejoin`:
   - Using isolated `host_settings.json` (`"HostOne"`) and `client_settings.json` (`"Guest"`, `handleType = "Pirate"`, `handleDescription = "A swashbuckling buccaneer seeking plunder"`) on port `8111`:
   - Move Client or set `host.players[2]?.myPosition = 5` and `myPoints = 42`.
   - Client sends `name ExplorerMaria`.
   - Wait for Client terminal output `"Your name was changed from Guest to ExplorerMaria."`.
   - Assert `client_settings.json` on disk immediately has `playerNickName == "ExplorerMaria"`, `playerHandle == "ExplorerMaria"`, `handleType == "Pirate"`, and **`host_settings.json` is still `"HostOne"`**.
   - Disconnect Client (`client.stopNetwork()`), create `client2` reading the persisted `client_settings.json`, reconnect to Host on `8111` -> assert `client2` reclaims player slot `2` (`myPosition == 5`, `myPoints == 42`) under `"ExplorerMaria"`!
9. `testMultiplayerRejectsDuplicatePlayerNameCaseInsensitive`:
   - With Host `"HostOne"` and Client `"Guest"` connected on port `8112`, Client sends `name hostone`.
   - Assert Client receives `"already used by another player"`, `host.players[2]?.handle` remains `"Guest"`, and `client_settings.json` remains `"Guest"`.

### 5.4 `PlayerNameSettingsSyncTest.kt` (`:composeApp:desktopTest`, **new file**)
- Create `FunHouseIntentProcessor(loadInitialGames = false)`.
- Simulate an in-game rename via `currentSettings.updatePlayerName("InGameRenamed", ...)` (using a temp dir under `build/testfiles/` in `try-finally`).
- Dispatch `FunHouseAction.ToggleVoice`.
- Assert `currentSettings.playerNickName == "InGameRenamed"`, `currentSettings.playerHandle == "InGameRenamed"`, and `Settings.restore()` from disk still equals `"InGameRenamed"`.

---

## 6. Step-by-Step Execution Checklist

Work sequentially from the first unchecked item. Mark `- [x]` only after its verification command passes.

### Phase 0: Baseline Verification
- [ ] **Step 0.1 — Confirm git baseline and file line counts:**
  - From `~/valdetaro/FunHouse`, verify `git rev-parse --short HEAD` (`c13c734`), `git status --short`, and confirm none of the target files have unexpected conflicting edits.

### Phase 1: Unified `Settings` Model & App Shell Integration
- [ ] **Step 1.1 — Update `Settings.kt`:**
  - Implement `DEFAULT_SETTINGS_FILE`, `effectivePlayerName()`, `updatePlayerName(...)`, and updated `restore()` / `save()` in `shared/common/src/commonMain/kotlin/models/Settings.kt` per **§4.1.A**.
- [ ] **Step 1.2 — Update `BaseKotlinGame.kt`, `SettingsBanner.kt`, `SettingsContent.kt`, `Blackjack.kt`, `HangmanKotlin.kt`, and `FunHouseIntentProcessor.kt`:**
  - Apply the exact edits in **§4.1.B–F**.
- [ ] **Step 1.3 — Compile check for Phase 1:**
  - Run `./gradlew :shared:common:compileKotlinDesktop :composeApp:compileKotlinDesktop` from `~/valdetaro/FunHouse` and verify zero errors.

### Phase 2: Wire Protocol & FunHouse Engine (`name` / `newhandle`)
- [ ] **Step 2.1 — Extend `NetworkMessage.TerminalUpdate`:**
  - Add optional `updatedHandle`, `updatedHandleType`, and `updatedHandleDescription` defaulted to `null` in `feature/funhouse-engine-kotlin/src/commonMain/kotlin/com/funhouse/feature/funhouseenginekotlin/net/NetworkMessage.kt` per **§4.2**.
- [ ] **Step 2.2 — Update `GengameKotlin.kt`:**
  - Implement `MAX_PLAYER_NAME_LENGTH`, `parseNameCommand`, `sanitizePlayerNameInput`, `settingsProvider`/`settingsFileName`, `syncPlayer1FromSettings()`, client `sendCommand` / `startClient` `TerminalUpdate` persistence, `handleNameCommand(...)` (keeping current role/description, duplicate check, room notification, `autoSave`, mDNS re-registration), and `NAME` in `printInstructions()` per **§4.3**.
- [ ] **Step 2.3 — Compile check for Phase 2:**
  - Run `./gradlew :feature:funhouse-engine-kotlin:compileKotlinDesktop` and verify zero errors.

### Phase 3: Help Files & Technical Documentation
- [ ] **Step 3.1 — Update all 12 game `.md` help files:**
  - Replace `* **newhandle** *NAME* - Change your player name.` with `* **name** *NAME* - Change your player name.` in `funhouse.md`, `island.md`, `aegisquest.md`, `steamboat.md`, `pinocchio.md`, `peter.md`, `robinhood.md`, `winnie.md`, `nutcracker.md`, `oz.md`, `gulliver.md`, and `alice.md` per **§4.4.1**.
  - Verify with `grep -rn "newhandle" shared/common/src/commonMain/composeResources/files/*.md` that 0 occurrences remain.
- [ ] **Step 3.2 — Update `.docs/HOW_IT_WORKS.md`:**
  - Document the `name` (`newhandle`) command, client wire persistence, unified `Settings` fields, and new test suites in `.docs/HOW_IT_WORKS.md` per **§4.4.2** (ASD-STE100, no LaTeX/KaTeX).

### Phase 4: Automated Unit & Integration Tests
- [ ] **Step 4.1 — Update `NetworkMessageCompatTest.kt` and `FunHouseEngineTest.kt`:**
  - Add the 2 `TerminalUpdate` wire-compatibility tests in `NetworkMessageCompatTest.kt` (**§5.1**) and `NAME` assertion in `FunHouseEngineTest.testHelpCommand` (**§5.2**).
- [ ] **Step 4.2 — Create `PlayerNameCommandTest.kt`:**
  - Write all 9 tests in `feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/PlayerNameCommandTest.kt` (**§5.3**).
- [ ] **Step 4.3 — Create `PlayerNameSettingsSyncTest.kt`:**
  - Write `composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/intentprocessors/PlayerNameSettingsSyncTest.kt` (**§5.4**).
- [ ] **Step 4.4 — Run test suites & verify clean test artifacts:**
  - Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest :feature:wander-engine-kotlin:desktopTest`.
  - Run `./gradlew :composeApp:desktopTest --tests "com.gepetto.funhouse.intentprocessors.*"`. *(Note: see `BUG-005` in §9 regarding the pre-existing `DesktopUpdaterTest` `website/versions.json` failure if running `:composeApp:desktopTest` unfiltered.)*
  - Check `git status --short` and revert any pre-existing engine-test side effect on `funhouse_*.sav.json` under `composeResources/files` if generated by `FunHouseEngineTest`.

### Phase 5: Multiplatform Target Verification & Repository Hygiene
- [ ] **Step 5.1 — Compile Android, Desktop, and Web (`wasmJs`) targets:**
  - Run `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs`.
- [ ] **Step 5.2 — Compile iOS targets (`iosSimulatorArm64` and `iosArm64`):**
  - Run `./gradlew compileKotlinIosSimulatorArm64 compileKotlinIosArm64`.
- [ ] **Step 5.3 — Assemble Android Debug APK (do NOT run plain `assemble`):**
  - Run `./gradlew :composeApp:assembleDebug`.
- [ ] **Step 5.4 — Final repository hygiene & Status header update:**
  - Run `git status --short` and `git diff --cached --name-only` in `~/valdetaro/FunHouse`:
    - Confirm `git diff --cached --name-only` is **empty** (nothing staged, `R-2`).
    - Confirm only files from **§3 (File Map)** appear in `git status --short` (no leftover temporary files outside `build/`).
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

# 6. Verify nothing is staged and no transient files exist
git diff --cached --name-only
git status --short
```

---

## 8. Change & Progress Log

| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :---: | :--- | :--- |
| **Rev 1** | 2026-12-20 | Planning Agent | Initial detailed living plan authored at baseline commit `c13c734` (`2.1.79` / `179`) after owner confirmed: (1) `name <new_name>` primary command with `newhandle` alias, (2) keep current role & description on rename, and (3) unify `playerNickName` and `playerHandle` across the app's Settings. Pre-logged baseline issues `BUG-001` through `BUG-005`. |

---

## 9. Bug & Issue Tracker

Log **every** bug, test failure, or platform quirk discovered before or during execution here, even if fixed immediately.

| ID | Phase / Step | Symptom | Root Cause | Fix / Planned Fix | Affected Files | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Pre-Execution Audit | Changing player name in FunHouse (`newhandle`) does not update the name shown in the Home Profile/Settings banner, and editing the name in Profile/Settings still prompts `"Please enter your player handle:"` in FunHouse. Also `Settings.restore()` returns `"Unknown"` on its return value even though `currentSettings` got a sanitized `.copy(...)`. | `Settings.kt` has two disconnected fields: UI/Blackjack/Hangman use `playerNickName`, while `GengameKotlin` uses `playerHandle`. `Settings.restore()` line 56 mutates `currentSettings` via `.copy(playerNickName = "")` but line 61 returns original `result`. | Unify via `Settings.effectivePlayerName()` and `Settings.updatePlayerName(...)`, and sync both fields in `Settings.restore()` (**§4.1**, Phase 1). | `Settings.kt`, `SettingsContent.kt`, `SettingsBanner.kt`, `BaseKotlinGame.kt`, `Blackjack.kt`, `HangmanKotlin.kt`, `GengameKotlin.kt` | Planned (Phase 1 & 2) |
| **BUG-002** | Pre-Execution Audit | When a player **joins** a multiplayer game (`isClient == true`) and changes their name, their local app Settings (`settingsSaved.json`) are never updated, and disconnecting/rejoining fails to reclaim their player slot. | `sendCommand` sends `SubmitCommand` to the Host where `playerIndex != 1`; Host skips `settings.save()` and sends plain `TerminalUpdate` text back without notifying the client device to persist the new name. | Add optional `updatedHandle*` fields to `NetworkMessage.TerminalUpdate` (wire-compatible via `NetJson` `ignoreUnknownKeys = true`) and persist on the client upon confirmation (**§4.2–4.3**, Phase 2). | `NetworkMessage.kt`, `GengameKotlin.kt` | Planned (Phase 2) |
| **BUG-003** | Pre-Execution Audit | Single-player `autoRestore` and manual `restore` revert `players[1].handle` to old `.sav.json` values; `Player 1` lacks `gender`/`description`/`infoGiven` in `getPlayer()` (appearing as an unnamed tattooed individual to other players); and renaming skips `autoSave`. | `getPlayer()` leaves `gender`/`description`/`infoGiven` at defaults, `restoreGame()` replaces `players[1]` from `.sav.json` without re-applying `currentSettings`, and the rename branch `continue`s before the `autoSave` check. | Add `syncPlayer1FromSettings()` called at init and after `restoreGame()`/`restoreLegacyGame()`, populate `infoGiven = 1`, and run `saveGame(silent = true)` when `autoSave == 1` after rename (**§4.3**, Phase 2). | `GengameKotlin.kt` | Planned (Phase 2) |
| **BUG-004** | Pre-Execution Audit | Toggling Voice (`FunHouseAction.ToggleVoice`) or connecting manually (`saveLastJoinAddress`) after changing the player name wipes out the new player name in `currentSettings` and `settingsSaved.json`. | `FunHouseIntentProcessor` holds `var settings = Settings.restore()` snapshotted at startup; `ToggleVoice` calls `settings = settings.copy(...); settings.save()`, overwriting `currentSettings` with the stale snapshot. | Mutate and save `currentSettings` directly in `ToggleVoice` and `saveLastJoinAddress`, keeping `this.settings = currentSettings` synced (**§4.1.F**, Phase 1). | `FunHouseIntentProcessor.kt` | Planned (Phase 1) |
| **BUG-005** | Pre-Execution Audit | Running `:composeApp:desktopTest` unfiltered fails in `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` (`Expected website/version.json to exist`). | Pre-existing repo state: `website/` contains `versions.json` (plural), not `version.json` (also documented in `.artifacts/MULTIPLAYER_WIFI_CHECK_PLAN.md` `BUG-006`). Unrelated to player name changes (`R-1`). | Do not touch `DesktopUpdaterTest.kt` or `website/versions.json` (`R-1`). Run intent-processor tests via `--tests "com.gepetto.funhouse.intentprocessors.*"`, or note pre-existing failure if full `:composeApp:desktopTest` is run. | `composeApp/src/desktopTest/.../DesktopUpdaterTest.kt`, `website/versions.json` | Open (Pre-existing, out of scope) |
