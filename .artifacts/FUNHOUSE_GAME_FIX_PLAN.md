# Fun House Game Audit & Fix Plan (Living Document)

**Status (Rev 4, 2026-12-19):** **Phases 0–5 executed and verified.** Ready for owner manual smoke check and sign-off (**Phase 6: `Step 6.1`–`Step 6.3`**). All edits are unstaged in the working tree (**R-2**).
- **Baseline code commit:** `afa8357`. Plan revisions were committed prior to execution (`13d832e`, `f0568a3`, and Rev 3). All files in **§4** were confirmed unchanged since `afa8357` in Step 0.1.
- **Completed:** Phases 0–5 (`Step 0.1` through `Step 5.3`). Updated `funhouse.csv`, `funhouse.json`, `funhouseplaces.csv`, `funhouseobjects.csv`, `funhousegoals.csv`, `Utils.kt`, `GengameKotlin.kt`, `funhouse.md`, `FUNHOUSE_GUIDE.md`, and added `FunHouseGameTest.kt` (14 test methods). Verification passed:
  - `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun` — **0 failures** across all engine, game, and multiplayer test suites; tracked save fixtures reverted (**R-5**).
  - `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs compileKotlinIosSimulatorArm64 compileKotlinIosArm64 :composeApp:assembleDebug` — **BUILD SUCCESSFUL** *(note: Kotlin/Native disabled `iosArm64` and `iosSimulatorArm64` on this `macos-x86_64` host; verify iOS compile on Apple Silicon if needed)*.
  - `./gradlew :composeApp:desktopTest` — 17/18 passed; only the expected pre-existing `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` (`BUG-013`) failed.
- **Remaining:** Phase 6 (`Step 6.1`–`Step 6.3`: owner desktop smoke check of Fun House, Lost Island, and Space Station Aegis, and sign-off).
- **Active blocker / handoff note:** None. All changes are unstaged for owner review.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths in this document are relative to `~/valdetaro/FunHouse` unless prefixed with `~/` or `/`. Run all shell and `./gradlew` commands from `~/valdetaro/FunHouse`.

---

## How to Use and Maintain This Living Document

Every agent working on this task **must** treat this file as a live state machine and handoff log so another agent can pick up and continue at any moment without losing context:

1. **Before editing any file:**
   - Read the **Status** header above, **§2 (Hard Rules & Design Decisions)**, **§3 (Engine Facts & Gotchas)**, the end of **§7 (Change & Progress Log)**, and every row in **§8 (Bug & Issue Tracker)**.
   - Run the baseline verification in **Step 0.1** to confirm `git status --short`, `HEAD`, and file line counts. Never revert or touch unrelated edits made by the owner.
2. **During execution:**
   - Work sequentially from the first unchecked checkbox (`- [ ]`) in **§6 (Step-by-Step Execution Checklist)**.
   - After finishing a step and passing its verification command, immediately tick its checkbox (`- [x]`) in this file.
   - **Log every plan change, design adjustment, or completed phase** by appending a row to **§7 (Change & Progress Log)** and incrementing `Rev N` in the **Status** header.
   - **Log every bug, compile error, test failure, save-file quirk, or unexpected behavior** encountered during execution in **§8 (Bug & Issue Tracker)** using the next sequential ID (`BUG-016`, `BUG-017`, …). Log it **even if you fix it immediately in the same step**, recording the phase/step, symptom, root cause, fix, affected files, and status.
3. **When pausing, blocked, or finishing a session:**
   - Update the **Status** header at line 3 with the exact current step, modified files in the working tree, verification commands that passed, and what the next agent (or owner) must do next.
   - Run the repository hygiene check in **Step 5.3** so no test-dirtied `.sav.json` fixtures or staged files remain.

---

## 1. Context, Audited Problems & Goal

The **Fun House** text adventure (`funhouse` multiplayer / `funhousesingle` single-player, powered by `../feature/funhouse-engine-kotlin`) has severe data and engine inconsistencies introduced when its 11-room `.oldversion` stub was expanded to the 22-room Version 2.0 layout without an automated walkthrough test:

1. **Opening a door, then commanding `in` fails (*"You cannot go in that direction"*):**
   - Room 5 (`Blood-shock Hall of Doom 1`, containing `an iron door`) defines its locked exit `-8` only in column 5 (`East`), leaving column 12 (`In`) as `0`, and its stub description gives no hint that the door leads East (`BUG-001`). The entrance door (Room 21 ↔ Room 1) and exit gate (Room 16 ↔ Room 22) similarly lack `In`/`Out` pathways.
2. **Descriptions state an exit leads `down`, but commanding `down` fails (*"You cannot go in that direction"*):**
   - Extra commas in **Room 4** (*Rickety Stairs*), **Room 10** (*Conspicuous Trap Door*), and **Room 15** (*Spiral Giant Slide*) shifted each room's `Down` exit (`18`, `18`, `4`) from column 11 (`Down`) into column 12 (`In`), leaving `Down = 0` and soft-locking players who slide into Room 15 (`BUG-002`).
3. **Widespread CSV column shifts, unreachable rooms, soft-locks, and unwinnable goals:**
   - **14 of 22 rooms** in `funhouseplaces.csv` have shifted columns (`BUG-003`), wiping out descriptions in 10 rooms and putting `"10"` into Room 21's `Message` (printing `"10"` when hitting a wall).
   - **Room 17 (*Mystic Fortune Teller's Booth* / Zoltar)** is unreachable because Room 12 (*Mirror Maze*) sets `South = 12` instead of `17` (`BUG-004`).
   - **Room 21 (*Abandoned Ticket Booth*)** is unreachable because `Start Places` is set to `1` while Room 1 sets `South = -21` with no key whose `Place to drop/open == 21`, trapping `sign` and `ticket` (`BUG-005`).
   - **Room 16 (*Haunted Carousel Clearing*)** puts its return exit to Room 8 in `South` instead of `West`, and **Room 22 (*The Funhouse Exit Gate*)** has `0` exits in all 12 directions, permanently trapping players who unlock the gate and walk east (`BUG-006`).
   - **Object 16 (*a ringmaster key*)** shares nickname `key` with Object 2 (*a golden key*); the parser always resolves `key` to Object 2, making the exit key impossible to pick up (`BUG-007`).
   - **Goals 2, 3, and 4 (Victory)** require verb `start`, but Objects 14 (`switch`), 15 (`safe`), and 18 (`gate`) lack `start` in `Verbs`, and all 4 goals put their narrative completion text in the unused `text` column (col 8) instead of `Description` (col 14) (`BUG-008`, `BUG-009`).
   - **Engine quirks affecting Fun House:** `about` in `"funhousesingle"` prints Lost Island's info (`BUG-010`), `turn lamp` fails outside dark rooms (`BUG-011`), `restoreGame()` overwrites all 12 room exits from `placesM` in `*.sav.json` and zeroes object slots `> 18` (`BUG-012`), auto-save (`saveGame(silent = true)`) treats `argv[1]` on every 2+ word command as a named save slot (`funhouse_single_ticket.sav.json`, etc.) instead of updating `funhouse_single.sav.json` (`BUG-014`), and the empty `.gameengsav` file written by `startNewGame()` makes `restoreGame()` spawn into non-existent Room `0` whenever no `.sav.json` exists (`BUG-015`).
   - *Not a Fun House defect:* `dig()` checks `gameNickName == "funhouse"` before its Room 16 grave scene. That scene is Lost Island content (shovel = object 5, grave = object 18, both in Lost Island Room 16), but in Fun House object 5 is the sign, which cannot be carried, so `dig` always prints the sand-castle message first and never reaches that branch. Fixing it would only change Lost Island, so it is **out of scope** (see `BUG-010`).

### Goal
Fix all Fun House CSV definitions, help/guide documentation, and the targeted `GengameKotlin.kt` save-restore / Fun House bugs so that:
1. Every doorway, gate, staircase, trap door, slide, dark room, item, and mission in **Fun House** works consistently and can be completed from start to finish without dead ends or soft-locks.
2. **Games already in progress (`*.sav.json`) restore cleanly** and immediately benefit from all fixed exits (`in`, `out`, `down`, Mirror Maze → Zoltar, Room 16 `west`, Room 22 exits), while preserving unlocked doors, player position, carried items, and score.
3. A dedicated automated desktop test suite (`FunHouseGameTest.kt`) verifies data invariants, every mission walkthrough, `in`/`out`/`down`/`turn lamp` regressions, and in-progress save-file restoration.

### Out of Scope
- Modifying any of the other 11 games powered by `funhouse-engine-kotlin` (*Lost Island*, *Space Station Aegis*, *Steam Boat*, *Pinocchio*, *Peter*, *Robin Hood*, *Winnie's Hunny*, *Nutcracker*, *Oz*, *Gulliver*, *Alice*) or breaking any of their existing tests. The shared engine changes in **§5.5.B** (`turnAction()`, `restoreGame()`, `restoreLegacyGame()`, `startNewGame()`) do reach those games; **D-8** and **D-9** say exactly how, and **Step 6.2** smoke-checks the two games that have no tests.
- Modifying UI screens, `GepettoLabs` libraries, or `../gradle/libs.versions.toml` version numbers (owner bumps versions at release time).
- Known issues found during the Rev 2 review that belong to other work (do **not** fix them here; mention them to the owner):
  - `dig()` Room 16 grave scene is gated on `"funhouse"` instead of Lost Island (`GengameKotlin.kt` line 1768). Restoring it changes Lost Island gameplay, and Lost Island has no tests.
  - `sendCommand("about")` has no `"aegisquest", "aegisquestsingle"` entry, so Space Station Aegis also prints the Lost Island text.
  - `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` fails because `website/version.json` was renamed to `../website/versions.json` (`BUG-013`); the workspace `~/valdetaro/.agents/AGENTS.md` §13a table still names `FunHouse/website/version.json`.

---

## 2. Hard Rules & Design Decisions

### 2.1 Hard Rules (from Workspace & App `../.agents/AGENTS.md`)
- **R-1 — Strict scope:** Only modify or create the files listed in **§4 (File Map)**. Do not add unrequested features or refactor unrelated modules.
- **R-2 — Never commit, stage, or push:** Never run `git add`, `git commit`, or `git push`. Leave all edits unstaged in the working tree for owner review.
- **R-3 — Logging via `GcLog` only:** Use `club.gepetto.GcLog` (`GcLog.d`, `GcLog.e`) in Kotlin code; never use `println` or `android.util.Log` in production code.
- **R-4 — Preserve existing tests (Rule 0 & Rule 15):** If any pre-existing test in `:feature:funhouse-engine-kotlin:desktopTest` or `:composeApp:desktopTest` fails after an edit, assume the new edit caused the regression first. Do not weaken or alter existing tests (`FunHouseEngineTest`, `AliceGameTest`, `OzGameTest`, etc.).
- **R-5 — Revert test-dirtied save fixtures:** Running `:feature:funhouse-engine-kotlin:desktopTest` (`FunHouseEngineTest`) rewrites tracked files `../feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_single.sav.json` and `funhouse_multi.sav.json`. Always revert them with `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/` after running engine tests.
- **R-6 — Build commands:** Always use `./gradlew`. Never run plain `./gradlew assemble` (avoids building release variants) and never run `globalsdkgradlew`.
- **R-7 — No `%` specifiers in game data:** `myPrintf` formats strings C-style; no text in any Fun House CSV file may contain `%`.
- **R-8 — Technical writing (ASD-STE100, no LaTeX):** Write `funhouse.md`, `FUNHOUSE_GUIDE.md`, and any documentation updates in clear ASD-STE100 Simplified Technical English without LaTeX/KaTeX syntax (`\rightarrow`, `$...$`, `\le`, etc.).
- **R-9 — Game help is English-only:** Text-adventure help files (`alice.md`, `oz.md`, `island.md`, `funhouse.md`, …) have no translated copies; there is no `funhouse_de.md` etc. Do **not** create translations of `funhouse.md`. The six-language rule applies to app documents such as `about_*.md` and `privacy_*.md`, which this plan does not touch.
- **R-10 — Tests isolate save files under `build/testfiles`:** Every test that starts an engine session or runs `save`/`restore` must set `AppData.packageFolder` to a fresh temporary directory under `File("build/testfiles")` (workspace rule 15 `'testfiles'` subdirectory, gitignored under `../build`) and restore `AppData.packageFolder` and delete that directory in `finally` (workspace rule 5). Fold this into `withTestSettings` so no test can skip it. `FunHouseEngineTest` sets `AppData.packageFolder` to the repository path in `@BeforeTest` and never resets it, so an unisolated test would write into the tracked fixtures (or `/funhouse/` when `""`), depending on test order.
- **R-11 — Check the running app on desktop:** For manual checks, run the desktop app (`./gradlew :composeApp:run`), not the web dev server (owner preference).

### 2.2 Design Decisions

*Note: If the owner requests a different preference on any item below, update the corresponding row here, log the revision in **§7**, and apply the noted adjustment.*

| ID | Decision | Rationale & How to Adjust if Requested |
| :--- | :--- | :--- |
| **D-1** | **Spawn at Room 21 (`at the Abandoned Ticket Booth`)** (`Start Places = "21"` in `funhouse.csv`, `startPlaces = [21]` in `funhouse.json` and `Utils.kt`). Room 21 has `North = -1, In = -1` (unlocked by `ticket`, Object 8, `Place to drop/open = 1`). Room 1 has **unlocked** `South = 21, Out = 21`. | Matches `sign` (#5), `ticket` (#8), and `FUNHOUSE_GUIDE.md`. Keeping Room 1 → Room 21 (`South = 21, Out = 21`) unlocked from the inside ensures an **in-progress restored player** who originally spawned in Room 1 can walk `south` or `out` to Room 21, grab the `ticket`, and continue to Zoltar. *(To add multiplayer variety later, `Start Places` can be set to `"21,1,6,9"`.)* |
| **D-2** | **Wire `In` / `Out` alongside cardinal directions on all doorways and gates:** Room 21 (`North = -1, In = -1`) ↔ Room 1 (`South = 21, Out = 21`); Room 5 (`East = -8, In = -8`) ↔ Room 8 (`West = 5, Out = 5`); Room 16 (`East = -22, In = -22, Out = -22`) ↔ Room 22 (`West = 16, In = 16`). | `openDoor()` loops across all 12 exit slots `0..11` and negates every negative exit matching `-locationToDrop`. Putting the negative destination in both the cardinal column and `In` (and `Out` for the exit gate) unlocks all natural movement commands simultaneously. |
| **D-3** | **Fix all shifted `Down` and cardinal exits:** Room 4 `Down = 18` (`In = 0`), Room 10 `Down = 18` (`In = 0`), Room 15 `Down = 4` (`In = 0`), Room 12 `South = 17`, Room 16 `West = 8` (`South = 0`). | Aligns every room's actual exit array `m[0..11]` with its text description and eliminates the Room 15 slide soft-lock and Room 17 unreachability. |
| **D-4** | **Support escaping both via `start gate` in Room 16 AND via `open gate` → `east`/`in`/`out` → `start turnstile` in Room 22:** Keep Object 18 (`an exit gate`, nickname `gate`, `Verbs = "start"`) and Goal 4 (`Finish Game = y`) in Room 16, and add Object 19 (`an exit turnstile`, nickname `turnstile`, `Verbs = "start"`) and Goal 5 (`Finish Game = y`) in Room 22 (`West = 16, In = 16`). | Prevents soft-locking players who unlock the exit gate with `open gate` and walk into Room 22 expecting to escape there, while also allowing `start gate` directly in Room 16. Keeping Goals `1..4` at their original IDs preserves saved `player.goal` indices in existing saves. |
| **D-5** | **Rename Object 16 to `a ringmaster passkey` with unique nickname `passkey`**, while keeping Object 2 (`a golden key`) at nickname `key`. | Fixes the fatal nickname collision (`BUG-007`) where `get key` in Room 19 always resolved to Object 2. Ending the visible name `"a ringmaster passkey"` with the exact noun `passkey` makes the command `get passkey` immediately obvious. |
| **D-6** | **Enforce puzzle progression via `Dependent`:** Set `Dependent = 8` (`ticket`) on Object 13 (`a copper coin`) and `Dependent = 13` (`coin`) on Object 16 (`a ringmaster passkey`). Set `Verbs = "start"` on Objects 12 (`teller`), 14 (`switch`), 15 (`safe`), 18 (`gate`), and 19 (`turnstile`), and `Verbs = ""` on fixed scenery Object 11 (`a music box`). Give carryable items non-zero `Weight` (`1..3`). | `getObj()` refuses an object whose `Dependent` object is not being carried (`objPosition[dep] != 0` → `"You are not ready."`), so `get coin` needs the `ticket` in hand and `get passkey` needs the `coin` in hand (same mechanism as `fuel` depending on `can` in *Lost Island*). It does **not** check that Zoltar or the safe was started: `get coin` in Room 17 itself re-runs Goal 1 (see **§3.8**). Removing `open` from `box` is data hygiene only: `open box` still prints `"This action has no meaning here."` because `openDoor()` only looks at the room's locked exits, never at the named object. Weight only matters in multiplayer fights. |
| **D-7** | **Prefix all 22 place names with lowercase prepositions (`in the …`, `on the …`, `at the …`)** while keeping the core room titles intact (e.g. `in the Hall of Optical Illusions`, `in the Makeshift Klown Kart Racing Chamber`). | Makes `"You are %s\n"` in `describeRoom()` and `arrived()` read grammatically (matching *Alice* and *Oz*) while preserving substring matches in `FunHouseEngineTest.testPlacesCommand`. |
| **D-8** | **Save-compatible `restoreGame()` and auto-save / `startNewGame()` fixes in `GengameKotlin.kt`:** Store `initialPlacesM` when loading the CSV database. On `restoreGame()` (and `restoreLegacyGame()`), start each room's exits from `initialPlacesM` and unlock any negative exit `-dest` whose positive destination `+dest` appeared in the saved exits of that room. For `objPosition`, reset every object to its CSV defaults (in both `restoreGame()` and `restoreLegacyGame()`), then only overwrite slot `i` when `state.objPosition[i] != 0 \|\| state.objOwner[i] != -1`. In `saveGame()` and `restoreGame()`, only use `argv[1]` as a named save slot when `!silent && argv.size > 1` (`BUG-014`), skip redundant auto-save after an explicit `save` (`iverb != 14 && iverb != 19`), and ignore blank `.sav.json` / `.gameengsav` files (`!legacyText.isNullOrBlank()`) so an empty `.gameengsav` cleared by `startNewGame()` never triggers a phantom legacy restore into Room `0` (`BUG-015`). In `startNewGame()`, reset `places` exits (and `disc`) from `initialPlacesM`, **do not** clear or delete the JSON save file, and call `if (autoSave == 1) saveGame(silent = true)` at the end so auto-save mode persists the fresh game state over the previous `gameover = 1` save without touching manual saves when `autoSave == 0`. | Guarantees that restoring an already-in-progress `.sav.json` game immediately picks up all fixed CSV directions (`in`, `out`, `down`, Mirror Maze `South = 17`, Room 16 `West = 8`, Room 22 exits) **and** keeps doors unlocked if the player already unlocked that destination (e.g. `+8` in Room 5 unlocks both `East` and `In`), while preserving new Object 19 (`turnstile`) at Room 22 and still re-locking doors properly when restoring an earlier mid-session save. Fixing `!silent && argv.size > 1` restores the original `gengame.c` auto-save behavior (`if (o) is[ins].argc = 1`) so 2-word commands update `funhouse_single.sav.json` instead of littering `funhouse_single_<word>.sav.json` files. **Effect on the other 11 games:** for a game whose CSV did not change since the save, the restore merge gives the exact old result, because (a) `openDoor()` unlocks every exit of a room that leads to the same place at once, (b) no engine path leaves an object at position `0` with owner `-1` unless its CSV location is `0`, and (c) no room has a locked and an open exit to the same place (**§3.9**; verified across all 12 games on 2026-12-19). The `startNewGame()`, auto-save slot, and blank `.gameengsav` fixes apply cleanly to all 12 games without altering manual saves. |
| **D-9** | **Targeted `GengameKotlin.kt` fixes for `about` and `turnAction()`:** (1) Match `"funhouse", "funhousesingle"` in `sendCommand("about")`; (2) in `turnAction()`, reject an explicitly named non-`turnable` object (`iobj != 0 && objects[iobj]?.turnable != true`), resolve a named `turnable` object from `iobj` or `argv` before falling back to `places[myPosition]?.obj_dep` (for `turn on` / `turn off`), and compute `turnOn` from `"off"` / `"on"` tokens in `argv.drop(1)` instead of `argc >= 3`. **No `dig()` change** (out of scope, see **§1**). | Fixes `BUG-010` and `BUG-011`, and avoids `argc >= 3` edge-case bugs on `turn old lamp`, `turn the lamp off`, `turn off`, and `turn <non-turnable>`. The `about` change affects Fun House only. The `turnAction()` change is engine-wide: in every game a carried light can now be switched on or off in any room, and `turn <name>` switches that named light instead of always the room's `obj_dep` light. Verified across all 9 existing `*GameTest.kt` suites that tests only pass actual `turnable` light nicknames to `turn`. |
| **D-10** | **Locked-exit messages must be true whether the exit is locked or open:** Rooms 5, 16 and 21 use the wording *"You cannot go that way. The … opens with the …: carry the …, type open …, then go …"*. | `cantGo()` prints `Place.message` for **every** blocked direction in the room, also for plain walls (`0`) and also after the door is unlocked. A message such as *"The heavy iron door to the east is locked"* would be false when a player types `up` in Room 5 after opening the door. |

---

## 3. Engine Facts & Gotchas (Verified Against `GengameKotlin.kt` & `DatabaseLoader.kt`)

1. **Exact CSV column counts are mandatory:**
   - `Places` (`DatabaseLoader.loadPlaces`, line 70): requires **`row.size >= 20`** (`0..19`). Rows with `< 20` columns are **silently skipped**; columns `>= 20` are **silently ignored** (which is why 21-column rows had blank `descr`!).
   - `Objects` (`DatabaseLoader.loadObjects`, line 115): requires **`row.size >= 14`** (`0..13`).
   - `Goals` (`DatabaseLoader.loadGoals`, line 187): requires **`row.size >= 15`** (`0..14`).
2. **Exit index mapping (`Place.m[0..11]` from CSV columns `2..13`):**
   - `m[0]` = `South` (col 2), `m[1]` = `North` (col 3), `m[2]` = `West` (col 4), `m[3]` = `East` (col 5), `m[4]` = `SW` (col 6), `m[5]` = `SE` (col 7), `m[6]` = `NW` (col 8), `m[7]` = `NE` (col 9), `m[8]` = `Up` (col 10), `m[9]` = `Down` (col 11), `m[10]` = `In` (col 12), `m[11]` = `Out` (col 13).
3. **`cantGo()` prints `Place.message` for ALL blocked directions in a room with a `Message`:**
   - `if (locked || !p?.message.isNullOrBlank()) myPrintf("%s\n", p?.message)` (`GengameKotlin.kt` line 1414). Always start `Place.message` with `"You cannot go that way. …"` (never `"You cannot enter."`) so hitting any `0` wall in that room still makes sense, and never claim the exit **is** locked: the same message also prints after the door is open (**D-10**). Leave `Place.message` empty (`""`) on rooms that have no negative exits.
4. **`open` requires a 2-word command (`open <known_noun>`):**
   - Typing 1-word `open` fails in `checkForErrors()` (line 1293) with `"Please be more specific."`. A fixed scenery object (`door` in Room 5, `gate` in Room 16) or carried object (`ticket` in Room 21; note `door` also exists globally in `objects`, so `open door` parses cleanly in Room 21 too!) must exist in `objects` so `open door` and `open gate` parse with `myErr = 0`.
5. **Object nicknames must be unique single lowercase words and not in parser tables:**
   - `checkForErrors()` scans `for (i in 1..objects.size)` and returns on the first nickname match. Never duplicate a nickname and never use words from `verbTable`, `conjuTable`, `pronTable`, or `nounTable` (for example, `"exit"`, `"old"`, `"iron"`, `"golden"`, `"heavy"`, `"wooden"`, `"small"` are reserved!).
6. **Goal completion prints `14:Description` (`goal.descr`) or `13:Non owner text` (`goal.noOwnerText`), NEVER `8:text` (`goal.text`):**
   - Leave column `8` (`text`) empty `""`, and put complete, satisfying narrative sentences in **both** column `13` (`Non owner text`) and column `14` (`Description`), because single-player sessions randomly assign `goalIndex` in `1..totalGoals` at start.
7. **At most one `start` goal per room:**
   - For `start` goals (`GOAL_LOCATION`), `checkGoal()` matches the first goal where `goal.location == myPosition`. Never place two goals in the same `Location`.
8. **`get` or `drop` inside a `start`-goal room also runs that room's goal:**
   - `getObj()` and `dropObj()` call `checkGoal()`. For `start` goals, `checkGoal()` matches by room only and does **not** check the verb. So in Rooms 14, 16, 17, 19 and 22, any successful `get` or `drop`:
     - prints the goal's `Error text` when the player does not carry every `Obj Dependency` item (for example `drop ticket` in Room 17 prints *"You need a ticket to start the fortune teller machine."*), or
     - completes the goal again (prints the text and adds the points again) when they do. Goals are not marked as done, so `start teller` twice also scores twice.
   - Consequence: any `get` or `drop` in Room 16 or Room 22 while carrying the `passkey` **wins the game** (Goals 4 and 5 have `Finish Game = y`). Walkthroughs and tests must never drop items in Rooms 14, 16, 17, 19 or 22 unless that is the point of the test.
   - In Room 17 (Goal 1, depends on `8` `ticket`) and Room 19 (Goal 3, depends on `13` `coin`), setting `Dependent = 8` on `coin` (#13) and `Dependent = 13` on `passkey` (#16) ensures `get coin` / `get passkey` cannot succeed unless the goal's dependency is carried. A successful `get coin` then also re-runs Goal 1, and `get passkey` re-runs Goal 3 (harmless: the text prints a second time).
9. **No room may have a locked and an open exit to the same place:**
   - The **D-8** restore merge unlocks `-X` when the saved exits of that room contain `+X`. If a room had both `+X` and `-X` in its CSV row, restoring would unlock the door. `FunHouseGameTest` asserts this for Fun House. All 12 engine games satisfied it on 2026-12-19.
10. **A room's `Description` only prints on first arrival and on `look`:**
    - `arrived()` prints `descr` the first time a lit room is entered; `look` (1 word) prints it always. `describeRoom()` (used after `turn`, `restore`, a new game, and later visits) prints only `"You are <name>"`, the objects, and other players. In a dark room without light it prints `altdescr` and the name. Tests that check for a lit room should check for `"You are <name>"` without `altdescr`, or send `look`.
11. **`about` is answered outside the game loop:**
    - `sendCommand("about")` prints at once and never queues a command, so no new `"\n>"` prompt follows. The `Session.send()` helper of the existing tests then waits for its full timeout (3 s). This is expected; do not "fix" it.
12. **Settings and paths in desktop tests:**
    - `Settings()` defaults to `autoSave = true` and `autoRestore = true`. Wrap new tests in a `withTestSettings` helper (as in `AliceGameTest.kt`) that sets both to `false` and sets `currentGame = defaultFunhouseGameSingle`.
    - Saves are named from the master CSV `savefile` value (`funhouse`), **not** from the game nickname or `Game.saveFilePrefix` (`"funhousesingle"` is never used): the single-player file is `"$gameFolder/funhouse_single.sav.json"`, the multiplayer file `"$gameFolder/funhouse_multi.sav.json"`. `saveTextToFile()` / `readTextFromFile()` resolve that path against `AppData.packageFolder`, and `AppData.gameFolder` is `"funhouse"` in tests. So the single-player save is `<packageFolder>/funhouse/funhouse_single.sav.json`.
    - `FunHouseEngineTest` (in `commonTest`, run by `desktopTest`) uses the default settings, so it auto-restores the tracked pre-fix fixture `../feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_single.sav.json` and auto-saves over it (**R-5**). Keep those fixtures at their committed (pre-fix) content: restoring them on every run is a free regression check of **D-8**.
13. **The help text of the engine is not the truth; the parser is:**
    - Verified behavior of the words a player might try: `?` prints the instructions (not `look`); `i` is a noun → `"Please be more specific."`; `ask`, `load` and `leave` → `"Command not implemented yet."`; `quit` alone → `"Please be more specific."` and `quit game` only prints the score; `close <x>` → `"How can you close that ?"`; `where` only describes the room again (use `players` to list players); `go` and `move` need a direction (`go north`); `dig <x>` in Fun House always prints the sand-castle message. Working words: the 12 directions and `northeast` etc., `enter`/`inside` (= `in`), `outside` (= `out`), `look`, `look <x>`, `get`/`take`/`grab`, `drop`, `open`/`unlock`, `read`, `start`, `turn` (also `turn on <x>` / `turn <x> off`), `inventory`, `score`, `goal`/`goals`, `players`, `places`, `save`/`restore` (optionally with a name), `help`, `newhandle <name>`, `about`.
14. **Item limit:**
    - `maximum objects carried` is `5`. `getObj()` refuses when 5 items are already carried. Plan every route so it never needs a 6th item (the **§5.8** walkthrough peaks at exactly 5).

---

## 4. File Map (Verified at Commit `afa8357`; unchanged through `f0568a3`)

| Path (relative to `~/valdetaro/FunHouse`) | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/composeResources/files/funhouse.csv` | 10 | Move `Greeting` text into column 1; set `Start Places` to `"21"` (**§5.1**). |
| `../shared/common/src/commonMain/composeResources/files/funhouse.json` | 40 | Update `"startPlaces"` from `[1]` to `[21]` (**§5.1**). |
| `../shared/common/src/commonMain/composeResources/files/funhouseplaces.csv` | 23 | Fix all 22 room rows to exact 20-column schema, add prepositions, fix `Down`/`In`/`Out`/`West`/`South` exits, unlock Room 1 → 21, add Room 22 return exits, and complete descriptions/messages (**§5.2**). |
| `../shared/common/src/commonMain/composeResources/files/funhouseobjects.csv` | 19 | Fix all object rows to exact 14-column schema, rename Object 16 to `a ringmaster passkey` (`passkey`), add `start` verbs to goal objects, set `Dependent` on `coin`/`passkey`, set weights, and add Object 19 `turnstile` in Room 22 (**§5.3**). |
| `../shared/common/src/commonMain/composeResources/files/funhousegoals.csv` | 4 | Fix all goals to exact 15-column schema with narrative text in `Non owner text` (col 13) and `Description` (col 14), and add Goal 5 for Object 19 (`turnstile`) in Room 22 (**§5.4**). |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt` | 824 | Update `startPlaces = listOf(21)` and fix `"Escaped if you can!"` → `"Escape if you can!"` on `defaultFunhouseGame` and `defaultFunhouseGameSingle` (**§5.5.A**). |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` | 2269 | (1) Store `initialPlacesM` in `loadDatabase()`; (2) add `"funhousesingle"` to `about`; (3) allow `turnAction()` to toggle a carried `turnable` light in any room; (4) fix `!silent && argv.size > 1` auto-save/restore slot resolution and blank `.gameengsav`/JSON guards; (5) save-compatible `restoreGame()` / `restoreLegacyGame()` and exit reset (+ auto-save refresh) in `startNewGame()`, with the `objPosition` guard for new objects (**§5.5.B**). **No `dig()` change.** |
| `../shared/common/src/commonMain/composeResources/files/funhouse.md` | 79 | Rewrite Fun House player help in ASD-STE100 Simplified Technical English with accurate commands (including `turn`), `*ITEM*`/`*OBJECT*` placeholders (no raw `<...>` HTML tags), and gameplay tips (**§5.6**). English only (**R-9**). |
| `../feature/funhouse-engine-kotlin/FUNHOUSE_GUIDE.md` | 117 | Update developer map, item table, and walkthrough to match the fixed game, using the **§5.8** commands word for word; replace the broken absolute links (**§5.6**). |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/FunHouseGameTest.kt` | **New file** | Data-consistency test including `funhouse.json` (written first, Step 1.5), then config/help, walkthrough, regression, `startNewGame()` door re-lock, auto-save 2-word command, empty `.gameengsav` fallback, and pre-fix `.sav.json` save-restore tests (Step 4.1, **§5.7**). |
| `FUNHOUSE_GAME_FIX_PLAN.md` | **This file** | Living execution checklist (**§6**), change log (**§7**), and bug tracker (**§8**). |

*Files that tests touch but that must end up unchanged:* `../feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_single.sav.json` and `funhouse_multi.sav.json` (rewritten by `FunHouseEngineTest`; revert per **R-5**).

---

## 5. Detailed Technical Specification

### 5.1 Master Config (`funhouse.csv` and `funhouse.json`)

Replace `../shared/common/src/commonMain/composeResources/files/funhouse.csv` with:

```csv
Title,Fun House adventure,This is the title of the adventure
Places file,funhouseplaces,This defines the excel command-delimited-file that contains the places of the game
Objects file,funhouseobjects,This defines the excel command-delimited-file that contains the objects of the game
Goals file,funhousegoals,This defines the excel comma-delimited-file that contains the goals of the game
savefile,funhouse,This is the prefix of the filename of files for saved games
maximum objects carried,5,This is the maximum number of objects that the player can carry
Greeting,Welcome to the Fun House!,This is printed when the game starts
Description,It is a fun house with lots of entertainment. I hope you can escape alive!,
helpfile,funhouse.md,This is the filename of the markdown help file
Start Places,"21","These are possible starting locations, randomly selected"
```

In `../shared/common/src/commonMain/composeResources/files/funhouse.json`, change line 11 from:
```json
  "startPlaces": [1],
```
to:
```json
  "startPlaces": [21],
```

---

### 5.2 Places Table (`funhouseplaces.csv` — 20 Columns per Row)

Replace `../shared/common/src/commonMain/composeResources/files/funhouseplaces.csv` with the exact 23 lines below (every row has 20 columns `0..19`). The `Message` texts of Rooms 5, 16 and 21 follow **D-10** (true whether the exit is locked or open). Note that Room 4 `Down = 18` and Room 18 `Down = 4` form a loop; this is the original layout, keep it.

```csv
Number,Place,South,North,West,East,SW,SE,NW,NE,Up,Down,In,Out,Points,Status,Object dependency,Message,Alternate description,Description
1,in the Hall of Optical Illusions,21,3,12,2,0,0,0,0,0,0,0,21,10,,0,,,"A grand hall lined with warping mirrors and optical illusions. Exits lead North, East, West, and South (or Out) to the ticket booth."
2,in the Makeshift Klown Kart Racing Chamber,0,0,1,0,0,0,0,0,0,0,0,0,10,,0,,,Makeshift Klown Kart Racing Chamber with a couple of rusted karts on tracks. Exits lead West.
3,in the Hall of Ghostly Frivolity and Art,1,5,4,13,0,0,0,0,0,0,0,0,10,dark,6,,"This gallery is pitch dark. Carry the lamp and type turn lamp to see. Faint drafts lead South, North, West, and East.","A dimly lit gallery of haunted clown paintings. Exits lead South, North, West, and East."
4,on the Rickety Stairs to the Basement,0,0,0,3,0,0,0,0,0,18,0,0,10,,0,,,Rickety Stairs to the Basement leading down. Exits lead East and Down.
5,in the Blood-shock Hall of Doom 1,3,6,7,-8,0,0,0,0,0,0,-8,0,10,,0,"You cannot go that way. The iron door to the east opens with the golden key: carry the key, type open door, then go east or in.",,"Blood-shock Hall of Doom 1. A heavy iron door stands to the East. Exits lead South, North, West, and East (or In)."
6,in the Blood-shock Hall of Doom 2,5,9,10,11,0,0,0,0,0,0,0,0,10,,0,,,"Blood-shock Hall of Doom 2, a central junction. Stairs lead North to the second floor. Exits lead South, North, West, and East."
7,in the Bemusing Musical Room of Merry Amusement,0,0,0,5,0,0,0,0,0,0,0,0,10,,0,,,The Bemusing Musical Room of Merry Amusement. Out-of-tune calliope pipes line the walls. Exits lead East.
8,in the Hellhound's Enclosure,0,0,5,16,0,0,0,0,0,0,0,5,10,,0,,,The Hellhound's Enclosure. An archway leads East toward a clearing and the iron doorway leads West (or Out).
9,on the Upstairs Landing to the Second Floor,6,0,20,19,0,0,0,0,0,15,0,0,10,,0,,,"Upstairs landing on the second floor. A polished wooden slide drops downward. Exits lead South, East, West, and Down."
10,at the Conspicuous Trap Door,0,0,0,6,0,0,0,0,0,18,0,0,10,,0,,,Conspicuous Trap Door in the floorboards leading down. Exits lead East and Down.
11,in the Scorching Cell,0,0,6,0,0,0,0,0,0,0,0,0,10,,0,,,The Scorching Cell. Heat lamps radiate from the ceiling. Exits lead West.
12,in the Mirror Maze of Infinite Reflections,17,12,12,1,0,0,0,0,0,0,0,0,10,,0,,,A labyrinth of mirrors reflecting your image infinitely. Passages loop unless you head South toward a booth or East to the main hall.
13,in the Chamber of Creepy Puppets,0,0,3,0,0,0,0,0,0,0,0,0,10,,0,,,A chilling chamber filled with hanging puppets and marionettes. Exits lead West.
14,in the Old Control Room,0,0,0,18,0,0,0,0,0,0,0,0,10,,0,,,A dusty mechanical room containing the generator switchboard. Exits lead East.
15,on the Spiral Giant Slide,0,0,0,0,0,0,0,0,0,4,0,0,10,,0,,,A polished wooden spiral slide curving steeply down. Exits lead Down.
16,in the Haunted Carousel Clearing,0,0,8,-22,0,0,0,0,0,0,-22,-22,10,,0,"You cannot go that way. The exit gate to the east opens with the ringmaster passkey: carry the passkey, type open gate, then go east or out. Or type start gate to escape at once.",,"An open clearing featuring a silent dark carousel. The heavy exit gate lies to the East, and an archway leads West. Exits lead West and East (or Out)."
17,in the Mystic Fortune Teller's Booth,0,12,0,0,0,0,0,0,0,0,0,0,10,,0,,,A small velvet-draped booth housing the mechanical fortune teller Zoltar. Exits lead North.
18,in the Secret Mechanical Shaft,0,0,14,0,0,0,0,0,10,4,0,0,10,,0,,,"A tight mechanical shaft connecting parts of the funhouse. Exits lead West, Up, and Down."
19,in the Ringmaster's Private Den,0,0,9,0,0,0,0,0,0,0,0,0,10,,0,,,The Ringmaster's private office decorated with faded circus posters. Exits lead West.
20,in the Hall of Vertigo,0,0,0,9,0,0,0,0,0,0,0,0,10,,0,,,A rotating tunnel chamber that causes extreme disorientation. Exits lead East.
21,at the Abandoned Ticket Booth,0,-1,0,0,0,0,0,0,0,0,-1,0,10,,0,"You cannot go that way. The Fun House entrance door to the north opens with the ticket: carry the ticket, type open door, then go north or in.",,"The entrance ticket booth outside the Fun House. A boarded doorway leads North into the building. Exits lead North (or In)."
22,at the Funhouse Exit Gate,0,0,16,0,0,0,0,0,0,0,16,0,20,,0,,,"The heavy iron exit gate stands open to safety! Push through the exit turnstile (type start turnstile) to escape, or go West (or In) back to the clearing."
```

---

### 5.3 Objects Table (`funhouseobjects.csv` — 14 Columns per Row)

Replace `../shared/common/src/commonMain/composeResources/files/funhouseobjects.csv` with the exact 20 lines below (every row has 14 columns `0..13`; IDs `1..18` keep their original starting rooms so existing saves remain valid, and Object `19` is added in Room 22). The `Status` column only matters for the lamp (`off`); `locked` on `box`, `safe` and `gate` has no engine effect. Descriptions of the door and gate do not say "locked" (**D-10**: `look door` must stay true after the door is open):

```csv
Number,Object Name,Nickname,Location,Weight,Points dropping,Place to drop/open,Points Taking,Status,Verbs,Text,Dependent,Incompatible,Description
1,a heavy engine,engine,6,3,0,0,10,,get,,0,0,It is a MERCURY 720 generator engine.
2,a golden key,key,2,1,0,8,10,,"get,open",,0,0,A tarnished golden key that fits an iron door.
3,an iron can,can,18,2,0,0,10,,get,,0,0,It is a medium-size green army fuel can.
4,some food,food,10,1,0,0,10,,get,,0,0,It smells like fried chicken.
5,a sign,sign,21,0,0,0,0,,read,"The ticket booth is boarded up. Enter at your own risk! Take the ticket, type open door, then go north or in.",0,0,A weathered warning sign nailed to the ticket booth wall.
6,a lamp,lamp,1,1,0,0,10,off,"get,turn",,0,0,It is a battery-powered electric lamp. Type turn lamp to switch it on or off.
7,an iron door,door,5,0,0,0,0,,,,0,0,A heavy iron door in the eastern passage. The golden key opens it.
8,a ticket,ticket,21,1,0,1,10,,"get,open",,0,0,An old unused funhouse admission ticket. Carry it to open the entrance door and to consult Zoltar.
9,a mirror,mirror,12,0,0,0,0,,,,0,0,A giant warping mirror reflecting your face infinitely.
10,a string,string,13,1,0,0,10,,get,,0,0,A tangled marionette puppet string.
11,a music box,box,13,0,0,0,0,locked,,,0,0,A locked puppet music box with its keyhole rusted shut.
12,a teller,teller,17,0,0,0,0,,start,,0,0,Zoltar the mechanical fortune teller behind a glass case. Carry a ticket and type start teller.
13,a copper coin,coin,17,1,0,0,10,,get,,8,0,A shiny copper token resting in Zoltar's coin tray. You must consult Zoltar with a ticket first.
14,a generator switch,switch,14,0,0,0,0,,start,,0,0,A heavy generator switchboard handle. Carry the engine and fuel can and type start switch.
15,a safe,safe,19,0,0,0,0,locked,start,,0,0,A heavy circus Ringmaster's safe with a copper coin slot. Carry the copper coin and type start safe.
16,a ringmaster passkey,passkey,19,1,0,22,20,,"get,open",,13,0,A large silver passkey embossed with the circus logo. Carry the copper coin to claim it from the safe.
17,a wooden horse,horse,16,0,0,0,0,,,,0,0,A painted wooden carousel horse frozen mid-gallop.
18,an exit gate,gate,16,0,0,0,0,locked,start,,0,0,A heavy iron gate leading East to freedom. Carry the ringmaster passkey and type open gate or start gate.
19,an exit turnstile,turnstile,22,0,0,0,0,,start,,0,0,A heavy one-way brass turnstile leading out of the Fun House grounds. Type start turnstile to escape!
```

---

### 5.4 Goals Table (`funhousegoals.csv` — 15 Columns per Row)

Replace `../shared/common/src/commonMain/composeResources/files/funhousegoals.csv` with the exact 6 lines below (every row has 15 columns `0..14`, narrative completion text placed in both `13:Non owner text` and `14:Description`):

```csv
Number,Obectivename,Finish Game,Points Awarded to owner,Ponts awared to non-owner,Verbs,Location,Object,text,Loc Dep,Obj Dependency,Obj Incompatible,Error text,Non owner text,Description
1,Consult Zoltar,n,100,20,start,17,12,,17,8,,You need a ticket to start the fortune teller machine.,"Zoltar's eyes light up and a mechanical voice cackles: 'Take the copper coin from the tray!' The glass tray clicks open.","Zoltar's eyes light up! A mechanical voice cackles: 'Your future is brief! Take the copper coin from the tray.' The glass case clicks open."
2,Start the generator,n,100,20,start,14,14,,14,"1,3",,The generator is missing the heavy engine and the iron fuel can.,The generator sputters to life and humming sounds fill the Fun House! Power has been restored to the Haunted Carousel.,The generator sputters to life! Humming sounds fill the Fun House. Power has been restored to the Haunted Carousel.
3,Open the safe,n,150,30,start,19,15,,19,13,,The safe requires Zoltar's copper coin in its slot to open.,With a heavy clunk the Ringmaster's safe swings open to reveal the ringmaster passkey!,You insert the copper coin into the safe slot. With a heavy clunk the safe door swings open to reveal the ringmaster passkey!
4,Escape the Funhouse,y,400,70,start,16,18,,16,16,,The exit gate is locked. You need the ringmaster passkey to escape.,The heavy iron exit gate swings wide open and you step out of the Fun House into safety!,You insert the ringmaster passkey into the exit gate lock. It turns with a satisfying click! The gate swings wide open and you step out into safety.
5,Step through the exit turnstile to freedom,y,400,70,start,22,19,,22,16,,You need the ringmaster passkey to pass through the final exit turnstile.,The brass exit turnstile clicks open and you step out of the Fun House grounds into safety!,You push through the brass exit turnstile beyond the unlocked gate and step out into the fresh night air. You have escaped the Fun House!
```

---

### 5.5 Kotlin Engine & Game Config Changes (`Utils.kt` and `GengameKotlin.kt`)

#### A. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt`
In `defaultFunhouseGame` (lines 172–173) and `defaultFunhouseGameSingle` (lines 200–201), update `about` and `startPlaces`:
```kotlin
    about = "Fun House Adventure\nEscape if you can!\nConverted to Kotlin in 2026.\n",
    startPlaces = listOf(21),
```

#### B. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`
Apply these 5 targeted updates. Line numbers refer to the unmodified file (`afa8357`) and shift as soon as you edit, so find each spot by its code. Do **not** touch `dig()` (out of scope, see **§1**).

1. **Store initial CSV exits (`initialPlacesM`) on `loadDatabase()`:**
   - Near `private val places = mutableMapOf<Int, Place>()` (line 105), declare:
     ```kotlin
     private val initialPlacesM = mutableMapOf<Int, IntArray>()
     ```
   - In `loadDatabase()`, replace lines 906–909 (`places.clear()` … `DatabaseLoader.loadPlaces(placesContent).forEach { places[it.num] = it }`) to record each room's initial CSV exit array:
     ```kotlin
     places.clear()
     initialPlacesM.clear()
     val placesPath = if (currentBaseFolder.isNotEmpty()) "$currentBaseFolder/$placeFile.csv" else "$placeFile.csv"
     val placesContent = com.funhouse.shared.common.utils.readAssetFile(placesPath) ?: ""
     DatabaseLoader.loadPlaces(placesContent).forEach {
         places[it.num] = it
         initialPlacesM[it.num] = it.m.copyOf()
     }
     ```

2. **Fix `about` for `"funhousesingle"` (`sendCommand`, line 482):** replace the `"funhouse" -> …` line with:
   ```kotlin
   "funhouse", "funhousesingle" -> "Fun House Adventure\nVersion 2.0\nEscape if you can!"
   ```
   Do not add other games to this `when` (the missing Space Station Aegis entry is out of scope, **§1**).

3. **Allow `turnAction()` to toggle a carried light source in any room:** replace the whole function (lines 1843–1874) with the code below. If the player explicitly named a non-`turnable` object (`iobj != 0`, e.g. `turn ticket`), it prints `"I can't quite do this."`; `turn lamp` and `turn old lamp` resolve `iobj`; `turn on lamp` / `turn off lamp` leave `iobj = 0` (the parser stops at `on`/`off`), so the `argv` scan finds `lamp`; 2-word `turn on` / `turn off` inside a dark room falls back to `places[myPosition]?.obj_dep`; and `turnOn` checks `"off"` / `"on"` across `argv.drop(1)` instead of `argc >= 3`.
   ```kotlin
   private fun turnAction() {
       if (iobj != 0 && objects[iobj]?.turnable != true) {
           myPrintf("I can't quite do this.\n")
           return
       }
       val namedTurnable = when {
           iobj != 0 -> iobj
           else -> argv.drop(1).firstNotNullOfOrNull { word ->
               objects.values.firstOrNull { it.turnable && it.nickname.equals(word, ignoreCase = true) }?.num
           }
       }
       val o = namedTurnable ?: (places[myPosition]?.obj_dep ?: 0)
       if (o == 0 || objects[o]?.turnable != true) {
           myPrintf("I can't quite do this.\n")
           return
       }

       if (objOwner[o] != activePlayerIdx) {
           myPrintf("I can't quite do this.\n")
           return
       }

       val turnOn = when {
           argv.drop(1).any { it.equals("off", ignoreCase = true) } -> false
           argv.drop(1).any { it.equals("on", ignoreCase = true) } -> true
           else -> objStatus[o] != 0
       }

       objStatus[o] = if (turnOn) 0 else 1
       myPrintf("OK.\n")
       describeRoom()
   }
   ```

4. **Fix auto-save named-slot resolution (`BUG-014`) and blank `.gameengsav` / JSON handling (`BUG-015`) (lines 1099–1101, 2080–2135):**
   - In `runGameForPlayer()` (lines 1099–1101), skip redundant auto-save when the command just executed was already `save` (`iverb == 14`) or `restore` (`iverb == 19`):
     ```kotlin
     if (autoSave == 1 && iverb != 14 && iverb != 19) {
         saveGame(silent = true)
     }
     ```
   - In `saveGame(silent: Boolean = false)` (lines 2080–2082), only treat `argv[1]` as a named save slot when `!silent && argv.size > 1` (so auto-save after 2-word commands like `get ticket` updates `funhouse_single.sav.json` instead of writing `funhouse_single_ticket.sav.json`):
     ```kotlin
     private fun saveGame(silent: Boolean = false) {
         val modeSuffix = if (isMultiplayer) "_multi" else "_single"
         val slotSuffix = if (!silent && argv.size > 1) "_${argv[1]}" else ""
         val filename = "${saveFile}${modeSuffix}${slotSuffix}.sav.json"
     ```
   - In `restoreGame(silent: Boolean = false)` (lines 2106–2135), use the same `slotSuffix` and require non-blank content for both JSON and `.gameengsav` files (preventing an empty `.gameengsav` written by `startNewGame()` from triggering a phantom legacy restore into Room `0`):
     ```kotlin
     private fun restoreGame(silent: Boolean = false): Boolean {
         val modeSuffix = if (isMultiplayer) "_multi" else "_single"
         val slotSuffix = if (!silent && argv.size > 1) "_${argv[1]}" else ""
         val filename = "${saveFile}${modeSuffix}${slotSuffix}.sav.json"
         var savedText = com.funhouse.shared.common.utils.readTextFromFile("$gameFolder/$filename")
             ?.takeIf { it.isNotBlank() }
         if (savedText == null) {
             val oldFilename = "${saveFile}${modeSuffix}${slotSuffix}.json"
             val oldText = com.funhouse.shared.common.utils.readTextFromFile("$gameFolder/$oldFilename")
             if (oldText != null && oldText.trim().startsWith("{\"objPosition\"")) {
                 savedText = oldText
             }
         }
         if (savedText == null) {
             val fallbackFilename = "${saveFile}${slotSuffix}.json"
             val fallbackText = com.funhouse.shared.common.utils.readTextFromFile("$gameFolder/$fallbackFilename")
             if (fallbackText != null && fallbackText.trim().startsWith("{\"objPosition\"")) {
                 savedText = fallbackText
             }
         }
         if (savedText == null) {
             val legacyFilename = "${saveFile}${slotSuffix}.gameengsav"
             val legacyText = com.funhouse.shared.common.utils.readTextFromFile("$gameFolder/$legacyFilename")
             if (!legacyText.isNullOrBlank()) {
                 return restoreLegacyGame(legacyText, silent)
             }
             if (!silent) {
                 myPrintf("Error restoring game.\n")
                 myPrintf("No saved game file found.\n")
             }
             return false
         }
     ```

5. **Save-compatible `restoreGame()`, `restoreLegacyGame()`, and `startNewGame()` (lines 2053–2078, 2138–2154, 2191–2258):**
   - In `startNewGame()`: keep the existing first line (it clears only the legacy `"$gameFolder/${saveFile}.gameengsav"` file). **Do not** clear or delete the JSON `.sav.json` file (**D-8**). Directly after the existing `objects.values.forEach { … }` reset block (before `myPrintf("\nNew game started!\n")`), reset room exits/discovery and, when `autoSave == 1`, immediately persist the fresh game state over the previous `gameover = 1` auto-save (leaving manual saves untouched when `autoSave == 0`):
     ```kotlin
     places.values.forEach { p ->
         initialPlacesM[p.num]?.copyInto(p.m)
         p.disc = 0
     }
     if (autoSave == 1) {
         saveGame(silent = true)
     }
     ```
   - In `restoreGame()`, inside the `try` block after `val state = Json.decodeFromString<GameSaveState>(savedText)`: replace the `for (i in 0 until minOf(state.objPosition.size, objPosition.size)) { … }` loop (lines 2139–2144) and the `state.placesM.forEach { … }` block (lines 2147–2154) with the two blocks below. Keep the `placesStatus` and `placesDisc` lines (2145–2146) and everything from `val livePlayers` on unchanged.
     - Guard `objPosition` restoration so newly added CSV objects (whose saved slot in older 2048-length saves has `objPosition == 0 && objOwner == -1`) keep their CSV starting location, while first resetting `objects` to their CSV defaults before applying saved positions:
       ```kotlin
       objects.values.forEach {
           objPosition[it.num] = it.location
           objStatus[it.num] = it.status
           objOwner[it.num] = -1
           objTaken[it.num] = 0
       }
       for (i in 1 until minOf(state.objPosition.size, objPosition.size)) {
           if (state.objPosition[i] != 0 || state.objOwner[i] != -1) {
               objPosition[i] = state.objPosition[i]
               objOwner[i] = state.objOwner[i]
               objStatus[i] = state.objStatus[i]
               objTaken[i] = state.objTaken[i]
           }
       }
       ```
     - Restore `placesM` by resetting every room's `p.m` from `initialPlacesM` (so CSV exit repairs always take effect!) and then unlocking any negative CSV exit `-dest` whose positive destination `+dest` was unlocked in `state.placesM[num]`:
       ```kotlin
       places.values.forEach { p ->
           initialPlacesM[p.num]?.copyInto(p.m)
       }
       state.placesM.forEach { (num, exits) ->
           val p = places[num]
           if (p != null) {
               val unlockedDests = exits.filter { it > 0 }.toSet()
               for (d in p.m.indices) {
                   if (p.m[d] < 0 && (-p.m[d]) in unlockedDests) {
                       p.m[d] = -p.m[d]
                   }
               }
           }
       }
       ```
   - In `restoreLegacyGame()` (only reached when a non-blank `.gameengsav` exists and no JSON save exists):
     - As the first statements inside its `try` block, reset all exits and objects to their CSV defaults:
       ```kotlin
       places.values.forEach { p -> initialPlacesM[p.num]?.copyInto(p.m) }
       objects.values.forEach {
           objPosition[it.num] = it.location
           objStatus[it.num] = it.status
           objOwner[it.num] = -1
           objTaken[it.num] = 0
       }
       ```
     - Replace the whole `"plcmov"` branch (lines 2244–2255) so that it unlocks instead of overwriting (do **not** keep `p.m[dir] = dest`):
       ```kotlin
       "plcmov" -> {
           val parts = valStr.split(" ")
           if (parts.size >= 3) {
               val idx = parts[0].toIntOrNull() ?: 0
               val dest = parts[2].toIntOrNull() ?: 0
               val p = places[idx]
               if (p != null && dest > 0) {
                   for (d in p.m.indices) {
                       if (p.m[d] == -dest) p.m[d] = dest
                   }
               }
           }
       }
       ```
   - Leave the `GameSaveState` JSON schema unchanged, so saves written before and after this change stay readable both ways.

---

### 5.6 Player Help (`funhouse.md`) & Developer Walkthrough (`FUNHOUSE_GUIDE.md`)

1. **`../shared/common/src/commonMain/composeResources/files/funhouse.md`** (ASD-STE100 Simplified Technical English, no LaTeX, English only per **R-9**). Rewrite the whole file cleanly (the current file has many blank lines made of spaces):
   - **Placeholder formatting (critical for `GcMarkdown`):** `GameHelp.kt` renders markdown via `GcMarkdown` (`com.mikepenz.markdown` / CommonMark), which parses unquoted angle-bracket tokens like `*<item>*`, `<object>`, `<direction>`, `<name>` as raw inline HTML tags and renders them **blank**. Follow `alice.md` and `gulliver.md`: write uppercase italic placeholders `*ITEM*`, `*OBJECT*`, `*DIRECTION*`, `*NAME*` with **zero raw `<...>` angle brackets** anywhere in `funhouse.md`.
   - Explain the premise and goal clearly. Remove claims that the game does not support (the current intro says "climb ladders" and "dig up hidden areas").
   - Include practical **Tips** modeled on `alice.md`:
     - Read the sign at the ticket booth (**read sign**).
     - Carry the lamp and type **turn lamp** to switch it on or off. It works in any room. The Hall of Ghostly Frivolity and Art is dark without it.
     - Three doorways open only when you carry the right item and open them:
       - At the ticket booth, carry the `ticket`, type **open door**, and go **north** or **in**.
       - In Blood-shock Hall of Doom 1, carry the golden `key`, type **open door**, and go **east** or **in**.
       - In the Haunted Carousel Clearing, carry the ringmaster `passkey`, type **open gate**, and go **east** or **out** (or type **start gate**).
     - Use **start** *OBJECT* to operate machines, safes, and exit mechanisms (for example: **start teller**, **start switch**, **start safe**, **start gate**, **start turnstile**).
     - You can carry at most 5 items at a time; drop items you no longer need.
   - **Commands section:** list only words that work (verified list in **§3.13**). Remove or correct every wrong entry in the current file, and **add `turn`** (which the current file omitted from Commands):
     - **turn** *lamp* (also **turn on** *lamp* / **turn off** *lamp*) → switch the lamp on or off while carrying it.
     - `look` (or `?`) → `?` shows the instructions; list **look** alone, and **look** *OBJECT* to examine an object.
     - `inventory` (or `i`) → `i` does not work; list **inventory** only.
     - `drop` / `leave` → `leave` does not work; list **drop** *ITEM* only.
     - `restore` / `load` → `load` does not work; list **restore** only (**save** *NAME* / **restore** *NAME* also work).
     - `close`, `ask`, `dig` and `quit` → remove (they never work in Fun House; `quit` alone gives an error and `quit game` only shows the score).
     - `where` → remove, or describe it as "describe the room again". Use **players** to list players.
     - `move`, `go` → show them only as **go** *DIRECTION* (for example **go north**).
     - **help**, **score**, **goal** / **goals**, **players**, **places**, **save**, **newhandle** *NAME*, **enter** / **inside** / **outside**, **about** → keep.
   - Keep the **Playing with other players** section unchanged.
2. **`../feature/funhouse-engine-kotlin/FUNHOUSE_GUIDE.md`** (developer guide):
   - Replace the two broken absolute links (`file:///Users/luizvaldetaro/valdetaro/FunHouse/feature/funhouse-engine/src/main/assets/…`) with relative links: `../../shared/common/src/commonMain/composeResources/files/funhouseplaces.csv` and `../../shared/common/src/commonMain/composeResources/files/funhouseobjects.csv`. Add `funhousegoals.csv` the same way.
   - Update the item table to the 19 items of **§5.3** (`passkey` nickname for Object 16, `turnstile` for Object 19, `start` verbs, a `Dependent` column).
   - Update the 22-room exit table to **§5.2**, with `In`, `Out`, `Up` and `Down` columns, locked exits marked, and the start room (21) marked. Remove "Starts here" from Room 1.
   - Replace the walkthrough with the **§5.8** commands, word for word and in the same order (group them into the same steps). Show both endings.

---

### 5.7 Automated Test Suite (`FunHouseGameTest.kt`)

Create `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/FunHouseGameTest.kt`. Write test 1 in **Step 1.5** (right after the data changes) and the rest in **Step 4.1**.

**Helpers** (copy the shape of `AliceGameTest.kt`; test names follow workspace rule 5):
- `loadText(name)`, the `Session` class (start it with `engine.start("funhousesingle", isMultiplayer = false)`), and the same `parserErrors` list as `AliceGameTest.kt`.
  - **Important fix in `Session.send(command)`:** check `output.substring(from).contains("Would you like to start a new game?")` inside `waitFor` (do **not** use `output.contains(...)` on the full cumulative buffer as `AliceGameTest.kt` does, or commands sent *after* winning — such as `"yes"` to test `startNewGame()` — return immediately before the engine processes them).
- `withTestSettings(block: (File) -> T): T`: create a fresh directory under `File("build/testfiles").apply { mkdirs() }` via `java.nio.file.Files.createTempDirectory(File("build/testfiles").apply { mkdirs() }.toPath(), "funhouse_game_test_").toFile()` (workspace rule 15 `'testfiles'` subdirectory, gitignored under `../build`), and in `try`/`finally` save and restore `AppData.packageFolder`, `currentSettings.autoSave` (`false`), `currentSettings.autoRestore` (`false`), and `currentSettings.currentGame` (`defaultFunhouseGameSingle`, imported from `com.funhouse.feature.funhouseenginekotlin.utils`), deleting the temp directory in `finally` (**R-10**, **§3.12**). Passing `dir` to `block` ensures every gameplay and save/restore test is automatically isolated.
- `play(commands)`: inside `withTestSettings`, start a session, assert the opening text contains `"You are at the Abandoned Ticket Booth"` (the only start place), send the commands, return the transcript (`">" + command + output` per command, as in Alice).
- `assertMission(goalNum, commands): String`: calls `play(commands)`, asserts no `parserErrors` in the transcript, one `"Ok. You got it."` per `get` command, and that the transcript contains the goal's `descr` **or** `noOwnerText` (the player's own goal is random, **§3.6**), and **returns `transcript`** so callers can assert additional details without re-running the walkthrough.
- Constants for the routes of **§5.8**: `entry`, `walkthrough`, `endingA`, `endingB`.

Do not drop items in Rooms 14, 16, 17, 19 or 22 in any route (**§3.8**). All routes below were checked against a model of the engine logic during the Rev 2 and Rev 3 reviews.

1. **`testFunHouseDataFilesAreConsistent`** (Step 1.5 — only checks Phase 1 files so it passes before Phases 2–3):
   - Asserts 22 places (`1..22`), 19 objects (`1..19`), 5 goals (`1..5`), numbers without gaps, title `"Fun House adventure"`, `start places == [21]`, and in `funhouse.json` (`Json.parseToJsonElement(loadText("funhouse.json")).jsonObject`) `"startPlaces"` is `[21]` and `"maxObjects"` is `5`.
   - Asserts every place has a non-blank name starting with `in ` / `on ` / `at `, non-blank `descr`, valid exit targets, dark room (`3`) has valid `turnable && moveable` light (`6`) and `altdescr`, and every negative exit has a non-blank `message` and a matching `openable && moveable` key object (`locationToDrop == -locked`). Exactly one dark place, and 7 negative exit entries in total (Room 5: 2, Room 16: 3, Room 21: 2).
   - Asserts **no room has both `+X` and `-X`** in its exits (**§3.9**), and no `message` contains `"is locked"` (**D-10**).
   - Asserts objects `1..18` are still in their original rooms `6, 2, 18, 10, 21, 1, 5, 21, 12, 13, 13, 17, 17, 14, 19, 19, 16, 16` and object 19 is in Room 22 (save compatibility, **§5.3**).
   - Asserts all 19 object nicknames are unique and none collide with `reservedWords` (copy the set from `AliceGameTest.kt`); `passkey` and `turnstile` are present; every object has a description; readable objects have text.
   - Asserts one goal per room, every goal uses `start` only, on a `startable` object located in that room, its dependencies are carryable objects, `descr` / `noOwnerText` / `errorText` are all non-blank, `text` (col 8) is blank, exactly 2 goals finish the game (4 and 5), and **zero `%` characters** exist in any place, object, or goal string.
2. **Game config & help markdown test** (Step 4.1, after Phases 2–3):
   - `testFunHouseGameConfigAndHelpMarkdown`:
     - Asserts `defaultFunhouseGame.startPlaces == listOf(21)` and `defaultFunhouseGameSingle.startPlaces == listOf(21)`, and both `about` strings contain `"Escape if you can!"` (not `"Escaped"`).
     - Reads `loadText("funhouse.md")` and asserts: non-blank; contains no `%`, no LaTeX (`\rightarrow`, `\le`, `\ge`, `$$`), and **no raw `<tag>` HTML-like placeholders** (`!Regex("<[a-zA-Z][^>]*>").containsMatchIn(helpMd)`); mentions `turn lamp`, `open door`, `open gate`, `passkey`, `turnstile`; and every Fun House object nickname taught in `funhouse.md` (`sign`, `lamp`, `ticket`, `door`, `key`, `passkey`, `gate`, `teller`, `switch`, `safe`, `turnstile`) exists in `funhouseobjects.csv`.
3. **Walkthrough & mission tests** (via `assertMission`; `entry` = `read sign, get ticket, open door, in`):
   - `testMissionConsultZoltar` (Goal 1): `entry + west, south, start teller, get coin`.
   - `testMissionStartTheGenerator` (Goal 2): `entry + north, north, north, get engine, west, down, get can, west, start switch`.
   - `testMissionOpenTheSafe` (Goal 3): `entry + west, south, get coin, north, east, north, north, north, north, east, start safe, get passkey`.
   - `testEscapeViaStartGateInCarouselClearingAndStartNewGameRelocksDoors` (Goal 4 + `startNewGame()` reset): runs `val transcript = assertMission(4, walkthrough + endingA)` and asserts `"CONGRATULATIONS!!!"` and that the texts of Goals 1, 2 and 3 appear (each as `descr` or `noOwnerText`); then in a fresh `Session` (or at the end of the winning session), after `"Would you like to start a new game?"`, sends `"yes"` (asserts `"New game started!"` and `"You are at the Abandoned Ticket Booth"`) followed by `"north"` (asserts `"The Fun House entrance door to the north opens with the ticket"`, proving `startNewGame()` re-locks doors).
   - `testEscapeViaOpenGateAndTurnstileInRoom22` (Goal 5): runs `val transcript = assertMission(5, walkthrough + listOf("open gate", "east", "west", "out", "start turnstile"))` and asserts `transcript` contains `"You are at the Funhouse Exit Gate"`, `"There is an exit turnstile here."`, `"You are in the Haunted Carousel Clearing"`, and `"CONGRATULATIONS!!!"`.
4. **Reported-bug regression tests** (check the output of each single command):
   - `testIronDoorSupportsInAndOutAfterOpen`: `entry + east, get key, west, north, north`, then `in` prints `"The iron door to the east opens with the golden key"` (locked); `open door` prints `"Done."`; `in` → `"You are in the Hellhound's Enclosure"`; `out` → `"You are in the Blood-shock Hall of Doom 1"`; `east` → Hellhound's Enclosure; `west` → Doom 1.
   - `testAllDownExitsAndSpiralSlideWork`: `entry + north, west` (Room 4), then `down` → `"You are in the Secret Mechanical Shaft"`, `up` → `"You are at the Conspicuous Trap Door"`, `down` → Secret Mechanical Shaft, `up` → Trap Door, `east`, `north` (Room 9), `down` → `"You are on the Spiral Giant Slide"`, `down` → `"You are on the Rickety Stairs to the Basement"`.
   - `testTurnLampWorksBeforeAndInsideDarkRoom`: `entry + get lamp`, then `turn lamp` prints `"OK."` (not `"I can't quite do this"`); `north` prints `"You are in the Hall of Ghostly Frivolity and Art"` and `"A dimly lit gallery"` and not `"pitch dark"`; `turn ticket` inside dark Room 3 prints `"I can't quite do this."` (does not toggle the lamp); `turn lamp off` prints `"This gallery is pitch dark"`; `turn on lamp` prints the room name without `"pitch dark"` (**§3.10**: `describeRoom()` does not print `descr`).
   - `testReadSignMissingDependenciesAndAboutSinglePlayer`: `read sign` prints `"It reads"` and the sign text; then `get ticket, open door, in, drop ticket, west, south`; `get coin` prints `"You are not ready."`; then `north, east, north, north, north, north, east`; `get passkey` prints `"You are not ready."`; `about` prints `"Fun House Adventure\nVersion 2.0"` and not `"Lost Island"` (it waits the full 3 s, **§3.11**). Do not apply `parserErrors` to this test.
5. **Save-restore & auto-save tests** (inside `withTestSettings { dir -> … }`):
   - **`testRestoreInProgressBrokenSaveAppliesExitAndObjectFixes`:**
     - Build the old save in Kotlin and write `Json.encodeToString(state)` to `File(dir, "funhouse/funhouse_single.sav.json")` (create the parent folder). The file name comes from the CSV `savefile` value, **not** `funhousesingle` (**§3.12**). Do **not** read the tracked fixture: `FunHouseEngineTest` rewrites it in the same test run.
     - `GameSaveState` (package `jni`) and `PlayerInstance` (package `com.funhouse.feature.funhouseenginekotlin.models`) are public and `@Serializable`. Use `goal = 4` (matching real pre-fix 4-goal saves):
       ```kotlin
       val objPosition = MutableList(2048) { 0 }
       val objOwner = MutableList(2048) { -1 }
       val objStatus = MutableList(2048) { 0 }
       val objTaken = MutableList(2048) { 0 }
       // Pre-fix starting rooms of objects 1..18. Slot 19 stays (0, -1): object 19 did not exist before the fix.
       listOf(6, 2, 18, 10, 21, 1, 5, 21, 12, 13, 13, 17, 17, 14, 19, 19, 16, 16)
           .forEachIndexed { i, room -> objPosition[i + 1] = room }
       listOf(11, 15, 18).forEach { objStatus[it] = 2 } // locked
       // The player carries the golden key (2), the lamp (6, switched ON = status 0) and the passkey (16).
       listOf(2, 6, 16).forEach { objPosition[it] = 0; objOwner[it] = 1; objTaken[it] = 1 }
       val player = PlayerInstance(
           index = 1, use = 1, online = 1, handle = "Tester",
           myPosition = 5, numObjsCarried = 3, goal = 4, helped = 1
       ).also { it.placeVisited[5] = 1 }
       // Exact pre-fix exits, from the tracked fixture at afa8357, with the iron door already unlocked (Room 5 East = +8).
       val preFixPlacesM = mapOf(
           1 to listOf(-21, 3, 12, 2, 0, 0, 0, 0, 0, 0, 0, 0),
           2 to listOf(0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
           3 to listOf(1, 5, 4, 13, 0, 0, 0, 0, 0, 0, 0, 0),
           4 to listOf(0, 0, 0, 3, 0, 0, 0, 0, 0, 0, 18, 0),
           5 to listOf(3, 6, 7, 8, 0, 0, 0, 0, 0, 0, 0, 0),
           6 to listOf(5, 9, 10, 11, 0, 0, 0, 0, 0, 0, 0, 0),
           7 to listOf(0, 0, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0),
           8 to listOf(0, 0, 5, 16, 0, 0, 0, 0, 0, 0, 0, 0),
           9 to listOf(6, 0, 20, 19, 0, 0, 0, 0, 0, 15, 0, 0),
           10 to listOf(0, 0, 0, 6, 0, 0, 0, 0, 0, 0, 18, 0),
           11 to listOf(0, 0, 6, 0, 0, 0, 0, 0, 0, 0, 0, 0),
           12 to listOf(12, 12, 12, 1, 0, 0, 0, 0, 0, 0, 0, 0),
           13 to listOf(0, 0, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0),
           14 to listOf(0, 0, 0, 18, 0, 0, 0, 0, 0, 0, 0, 0),
           15 to listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 0),
           16 to listOf(8, 0, 0, -22, 0, 0, 0, 0, 0, 0, 0, 0),
           17 to listOf(0, 12, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
           18 to listOf(0, 0, 14, 0, 0, 0, 0, 0, 10, 4, 0, 0),
           19 to listOf(0, 0, 9, 0, 0, 0, 0, 0, 0, 0, 0, 0),
           20 to listOf(0, 0, 0, 9, 0, 0, 0, 0, 0, 0, 0, 0),
           21 to listOf(0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
           22 to listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
       )
       val state = GameSaveState(
           objPosition = objPosition, objOwner = objOwner, objStatus = objStatus, objTaken = objTaken,
           placesStatus = (1..22).associateWith { if (it == 3) 1 else 0 },
           placesDisc = (1..22).associateWith { 0 },
           placesM = preFixPlacesM,
           players = listOf(player)
       )
       ```
     - Start a session (new game in Room 21), send `restore`: expect `"Game restored successfully."` and `"You are in the Blood-shock Hall of Doom 1"`.
     - Then send these commands and assert each output contains the room shown (`"You are " + name`): `in` → in the Hellhound's Enclosure (the old unlocked `+8` now also opens `In`); `east` → in the Haunted Carousel Clearing; `west` → Hellhound's Enclosure (Room 16 `West` fixed); `out` → Blood-shock Hall of Doom 1; `south` → Hall of Ghostly Frivolity and Art; `west` → on the Rickety Stairs to the Basement; `down` → in the Secret Mechanical Shaft (`Down` fixed); `up` → at the Conspicuous Trap Door; `east` → Blood-shock Hall of Doom 2; `south` → Doom 1; `south` → Ghostly; `south` → in the Hall of Optical Illusions; `out` → at the Abandoned Ticket Booth (Room 1 `Out`); `north` → Hall of Optical Illusions (the old save had Room 21 `North = +1`, so the entrance stays open); `west` → Mirror Maze; `south` → in the Mystic Fortune Teller's Booth (Mirror Maze fixed); `north` → Mirror Maze; `east` → Optical Illusions; `north` → Ghostly; `north` → Doom 1; `east` → Hellhound's Enclosure; `east` → Haunted Carousel Clearing; `open gate` → `"Done."`; `out` → at the Funhouse Exit Gate, with `"There is an exit turnstile here."` (object 19 kept at Room 22 by the guard); `start turnstile` → `"CONGRATULATIONS!!!"`.
     - Assert no `parserErrors` in the whole transcript.
   - **`testRestoreRelocksDoorWhenRestoringSaveTakenBeforeUnlock`:** new game, then `get ticket, open door, in, east, get key, west, north, north`; `save` → `"Game saved successfully (JSON)."` and the file `File(dir, "funhouse/funhouse_single.sav.json")` exists; `open door` → `"Done."`; `east` → Hellhound's Enclosure; `west` → Doom 1; `restore` → `"Game restored successfully."`; `east` and `in` each print `"The iron door to the east opens with the golden key"` (locked again).
   - **`testAutoSaveTwoWordCommandAndEmptyLegacySaveFallback` (`BUG-014`, `BUG-015`):**
     1. Inside `withTestSettings { dir -> … }`, set `currentSettings.autoSave = true`, start a session, and send `"get ticket"`. Assert `File(dir, "funhouse/funhouse_single.sav.json").exists()` and `!File(dir, "funhouse/funhouse_single_ticket.sav.json").exists()`. Stop the session.
     2. Delete `File(dir, "funhouse/funhouse_single.sav.json")`, write `""` to `File(dir, "funhouse/funhouse.gameengsav")`, set `currentSettings.autoSave = false` and `currentSettings.autoRestore = true`, and start a new session: assert the opening output contains `"You are at the Abandoned Ticket Booth"` (does not restore into void Room `0`), and sending `"restore"` prints `"No saved game file found."`.

---

### 5.8 Canonical Walkthrough (Single Source for the Guide and the Tests)

Checked during the Rev 2 review against a model of the engine logic, on the **§5.2–§5.4** tables. It completes Goals 1, 2 and 3 and then wins with Goal 4 (ending A) or Goal 5 (ending B). It never needs more than 5 items (peak: lamp, key, coin, engine, can) and never drops an item in a goal room. `FUNHOUSE_GUIDE.md` must use these commands word for word; the tests use them as `entry` (group 1), `walkthrough` (groups 1–6), `endingA` and `endingB`.

```text
# 1. Enter the Fun House (Room 21 -> 1)
read sign
get ticket
open door
in
# 2. Lamp and golden key (Room 1 -> 2 -> 1)
get lamp
turn lamp
east
get key
west
# 3. Consult Zoltar, Goal 1 (Room 1 -> 12 -> 17 -> 12)
west
south
start teller
get coin
north
drop ticket
# 4. Start the generator, Goal 2 (Room 12 -> 1 -> 3 -> 5 -> 6 -> 10 -> 18 -> 14 -> 18)
east
north
north
north
get engine
west
down
get can
west
start switch
east
drop engine
drop can
# 5. Open the safe, Goal 3 (Room 18 -> 10 -> 6 -> 9 -> 19)
up
east
north
east
start safe
get passkey
# 6. Iron door to the clearing (Room 19 -> 9 -> 6 -> 5 -> 8 -> 16)
west
south
south
open door
east
east
# 7a. Ending A, Goal 4 (Room 16)
start gate
# 7b. Ending B, Goal 5 (instead of 7a: Room 16 -> 22)
open gate
east
start turnstile
```

---

## 6. Step-by-Step Execution Checklist

### Phase 0 — Baseline Verification
- [x] **Step 0.1:** From `~/valdetaro/FunHouse`:
  - `git status --short` shows nothing unexpected (never revert the owner's own edits).
  - The files in **§4** are unchanged since the baseline code commit. `HEAD` itself is **not** `afa8357` (the plan was committed later), so check with:
    ```bash
    git diff --stat afa8357 HEAD -- shared/common/src/commonMain/composeResources/files/funhouse.csv shared/common/src/commonMain/composeResources/files/funhouse.json shared/common/src/commonMain/composeResources/files/funhouseplaces.csv shared/common/src/commonMain/composeResources/files/funhouseobjects.csv shared/common/src/commonMain/composeResources/files/funhousegoals.csv shared/common/src/commonMain/composeResources/files/funhouse.md feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt feature/funhouse-engine-kotlin/src/commonMain/kotlin/util/DatabaseLoader.kt feature/funhouse-engine-kotlin/FUNHOUSE_GUIDE.md
    ```
    It must print nothing. If it prints changes, stop: compare them with **§3**, **§4** and **§5**, update this plan (log it in **§7**), then continue.
  - The line counts match **§4** (`wc -l` on the **§4** files; read-only `DatabaseLoader.kt` is `253` lines).
  - The engine test passes, then revert the fixtures (**R-5**):
    ```bash
    ./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.FunHouseEngineTest"
    ```
    ```bash
    git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/
    ```

### Phase 1 — Fun House CSV & JSON Data Fixes (`:shared:common`)
- [x] **Step 1.1:** Update `../shared/common/src/commonMain/composeResources/files/funhouse.csv` and `shared/common/src/commonMain/composeResources/files/funhouse.json` per **§5.1**.
- [x] **Step 1.2:** Replace `../shared/common/src/commonMain/composeResources/files/funhouseplaces.csv` with the 20-column, 22-place table in **§5.2**.
- [x] **Step 1.3:** Replace `../shared/common/src/commonMain/composeResources/files/funhouseobjects.csv` with the 14-column, 19-object table in **§5.3**.
- [x] **Step 1.4:** Replace `../shared/common/src/commonMain/composeResources/files/funhousegoals.csv` with the 15-column, 5-goal table in **§5.4**.
- [x] **Step 1.5 (data check):** Create `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/FunHouseGameTest.kt` with the helpers and `testFunHouseDataFilesAreConsistent` from **§5.7** (test 1 only), then run it:
  ```bash
  ./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.FunHouseGameTest"
  ```
  It must pass before Phase 2. A failure here means a table was copied wrong (check column counts first, **§3.1**).

### Phase 2 — Engine & Game Config Fixes (`:feature:funhouse-engine-kotlin`)
- [x] **Step 2.1:** Update `defaultFunhouseGame` and `defaultFunhouseGameSingle` (`startPlaces = listOf(21)` and `"Escape if you can!"`) in `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt` per **§5.5.A**.
- [x] **Step 2.2:** Apply the 5 targeted updates (`initialPlacesM`, `"funhousesingle"` `about`, `turnAction()` carried-light resolution, `!silent && argv.size > 1` auto-save slot & blank `.gameengsav`/JSON guards, and save-compatible `restoreGame()` / `restoreLegacyGame()` / `startNewGame()` without clearing the JSON save) in `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` per **§5.5.B**. Do **not** change `dig()`.
- [x] **Step 2.3 (engine check):** Run the existing engine test (it auto-restores the tracked **pre-fix** fixture, so it also exercises the new restore merge) and the data test, then revert the fixtures (**R-5**):
  ```bash
  ./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.FunHouseEngineTest" --tests "com.funhouse.funhouse_engine.FunHouseGameTest"
  ```
  ```bash
  git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/
  ```

### Phase 3 — Player Help & Developer Guide
- [x] **Step 3.1:** Update `../shared/common/src/commonMain/composeResources/files/funhouse.md` per **§5.6.1** (ASD-STE100, no LaTeX, English only, accurate commands including `turn`, `*ITEM*`/`*OBJECT*` placeholders with **no raw `<...>` HTML tags**, and Fun House tips). Check: no word from the "remove" list of **§5.6.1** is offered as a command, no raw `<tag>` exists, and no LaTeX (`\rightarrow`, `$…$`, `\le`, `\ge`).
- [x] **Step 3.2:** Update `../feature/funhouse-engine-kotlin/FUNHOUSE_GUIDE.md` per **§5.6.2**. Check: the walkthrough commands are exactly the **§5.8** list, and all three relative links (`funhouseplaces.csv`, `funhouseobjects.csv`, `funhousegoals.csv`) resolve (`ls` them from `feature/funhouse-engine-kotlin/`).

### Phase 4 — Automated Walkthrough & Save-Restore Tests
- [x] **Step 4.1:** Add the remaining tests of **§5.7** (config & help markdown, walkthrough & missions + `startNewGame()` door re-lock, regressions, save-restore, auto-save 2-word command & empty `.gameengsav` fallback) to `FunHouseGameTest.kt`.
- [x] **Step 4.2:** Run the full FunHouse engine test suite (`--rerun` forces Gradle to run tests that are up to date):
  ```bash
  ./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun
  ```
  Confirm **0 failures** across `FunHouseGameTest`, `FunHouseEngineTest`, `AliceGameTest`, `GulliverGameTest`, `OzGameTest`, `NutcrackerGameTest`, `WinnieGameTest`, `RobinHoodGameTest`, `PeterGameTest`, `PinocchioGameTest`, `SteamboatGameTest`, `MultiplayerHostJoinTest`, and `MultiplayerStringsTest`. *Lost Island and Space Station Aegis have no automated tests; Step 6.2 covers them.* Then revert test-dirtied fixtures:
  ```bash
  git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/
  ```
  If a test of another game fails, assume the **§5.5.B** engine change caused it (**R-4**); the most likely cause is `turnAction()`.

### Phase 5 — Multiplatform Compilation & Repository Hygiene
- [x] **Step 5.1:** Compile all non-release targets across Android, Desktop, Web (`wasmJs`), and iOS (simulator + device), and assemble the Android debug APK (workspace rule 9 — never run plain `./gradlew assemble`):
  ```bash
  ./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs compileKotlinIosSimulatorArm64 compileKotlinIosArm64
  ```
  ```bash
  ./gradlew :composeApp:assembleDebug
  ```
- [x] **Step 5.2:** Run `:composeApp:desktopTest`:
  ```bash
  ./gradlew :composeApp:desktopTest
  ```
  **Expected pre-existing failure (not caused by this plan, do not fix here):** `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema`, because it looks for `website/version.json` and the file is now `../website/versions.json` (`BUG-013`). Any other failure is new: investigate it per **R-4**.
- [x] **Step 5.3:** Run `git status --short` and `git diff --stat`: confirm `feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_*.sav.json` are clean, no transient files exist (no temporary save folders), nothing is staged, and only files listed in **§4** are modified/untracked. Update the **Status** header and **§7** of this living document.

### Phase 6 — Manual Smoke Check & Owner Sign-Off (desktop app, **R-11**)
- [ ] **Step 6.1 (Owner / Interactive Smoke Check of Fun House):**
  1. **Old save:** **Before** opening Fun House in the desktop app, back up any `funhouse_single.sav.json` in the desktop app data folder (macOS: `~/Library/Application Support/com.gepetto.gamescollection/funhouse/`) and copy in the tracked pre-fix save:
     ```bash
     mkdir -p "$HOME/Library/Application Support/com.gepetto.gamescollection/funhouse"
     git show afa8357:feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_single.sav.json > "$HOME/Library/Application Support/com.gepetto.gamescollection/funhouse/funhouse_single.sav.json"
     ```
     Now run `./gradlew :composeApp:run` and open **Fun House (Single Player)**. With auto-restore on (the default), the game opens in the Hall of Optical Illusions. Check: `south` (or `out`) reaches the ticket booth and `north` comes back; `west` then `south` reaches Zoltar's booth; then `north`, `east`, `north`, `west`, `down` reaches the Secret Mechanical Shaft. Exit Fun House back to the Home screen **first**, then restore the backup (or delete `funhouse_single.sav.json`) and verify no `funhouse_single_<word>.sav.json` files were created.
  2. **New game:** Re-open **Fun House (Single Player)** (starts at the Abandoned Ticket Booth) and play the **§5.8** walkthrough to the end (either ending). At *"Would you like to start a new game?"* answer `yes`, then type `north` at the ticket booth: it must print the entrance-door message (doors lock again for a new game).
  3. **Help:** Open the help screen and confirm the new `funhouse.md` displays all command placeholders (`ITEM`, `OBJECT`, `DIRECTION`, `NAME`) visibly in light and dark mode.
- [ ] **Step 6.2 (Owner / Smoke Check of Games Without Tests):** In the same desktop app, open **Lost Island** and **Space Station Aegis** (Single Player). In each: walk a few rooms, `get` an item, `save`, walk on, `restore`, and confirm the room and `inventory` match the save. If the game has a light item, carry it and type `turn <item>`: it must print `OK.`.
- [ ] **Step 6.3 (Owner Sign-Off):** Owner reviews unstaged diff, bumps `versionCode` / `versionName` when ready for release, and commits.

---

## 7. Change & Progress Log

Append a row here whenever this plan is revised or a phase is executed, and bump `Rev N` in the header at line 3.

| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living execution plan created in `FUNHOUSE_GAME_FIX_PLAN.md` following full codebase and CSV audit of **Fun House** (`afa8357`), including full replacement CSV tables, save-compatible `restoreGame()` design, and `FunHouseGameTest` specification. |
| **Rev 2** | 2026-12-19 | Claude (Opus 5.5), review requested by owner | Reviewed the plan against the code (unchanged since `afa8357`; plan committed in `13d832e`). Verified the audit (BUG-001…009, 011, 012), the replacement tables, all routes and the restore merge (Python copy of `DatabaseLoader` plus a model of the engine logic; no Gradle run). Changes: **(1)** fixed the save-restore test spec (file is `<packageFolder>/funhouse/funhouse_single.sav.json`, not `funhousesingle_single.sav.json`; temporary `packageFolder` for every saving test, **R-10**; old save built in Kotlin with exact pre-fix exits and required player fields). **(2)** Step 0.1 checks the §4 files with `git diff afa8357 HEAD` instead of expecting `HEAD == afa8357`. **(3)** Removed the `dig()` change (no effect in Fun House, changes Lost Island; moved to Out of Scope). **(4)** Removed clearing the JSON save in `startNewGame()` (harmful in all 12 games); kept the exit reset. **(5)** Completed the list of wrong help commands (§3.13, §5.6.1). **(6)** Named the pre-existing `DesktopUpdaterTest` failure (`BUG-013`). **(7)** D-9 now states the engine-wide effect of `turnAction()`; D-8 states why restore is unchanged for unchanged CSVs. **(8)** Added §3.9–§3.14 (no `+X`/`-X` in one room, get/drop re-runs goals, `descr` printing, `about`, test settings and save paths, verified commands, item limit). **(9)** Added **D-10** and reworded the locked-exit messages of Rooms 5, 16, 21 and the door/gate descriptions so they stay true after opening. **(10)** Corrected the `open box` expectation (BUG-008). **(11)** Added §5.8 canonical walkthrough used by the guide and tests; fixed the guide's broken links. **(12)** Added R-9 (help is English-only) and R-11 (check on desktop). **(13)** Added Step 1.5 and Step 2.3 test gates, exact `restoreLegacyGame()` code, a desktop smoke check for Lost Island and Space Station Aegis (Step 6.2), and an old-save recipe (Step 6.1). |
| **Rev 3** | 2026-12-19 | Antigravity (Carbon High), review requested by owner | Re-reviewed Rev 2 (`f0568a3`) against `FunHouse`, `FunHouseLegacy/…/gengame.c`, `GepettoLabs/gepetto-utils` (`GcMarkdown`, `getAppDataDir`), and all 12 games' CSVs and tests. Changes: **(1)** Fixed C-port auto-save regression (`BUG-014`): `saveGame(silent = true)` checked `argv.size > 1` without `!silent`, writing bogus `funhouse_single_<word>.sav.json` files on every 2+ word command instead of updating `funhouse_single.sav.json`; guarded `slotSuffix = if (!silent && argv.size > 1) "_${argv[1]}" else ""` in `saveGame()`/`restoreGame()` and skipped redundant auto-save on `iverb == 14`. **(2)** Fixed phantom legacy restore into void Room `0` (`BUG-015`): `startNewGame()` writes `""` to `funhouse.gameengsav`, which `restoreGame()` treated as non-null when no `.sav.json` existed; required `!legacyText.isNullOrBlank()` and non-blank `savedText`, added CSV object reset to `restoreLegacyGame()`, and added `if (autoSave == 1) saveGame(silent = true)` at the end of `startNewGame()`. **(3)** Fixed two `turnAction()` edge cases (§5.5.B.3): rejected explicitly named non-`turnable` objects (`iobj != 0`) before `obj_dep` fallback, and replaced `argc >= 3` with `"off"`/`"on"` token detection across `argv.drop(1)`. **(4)** Prevented `GcMarkdown` from swallowing `<item>`/`<object>` as raw HTML tags in `funhouse.md` (§5.6.1): mandated `*ITEM*`/`*OBJECT*`/`*DIRECTION*`/`*NAME*` placeholders (matching `alice.md`) and explicitly added `turn` to Commands. **(5)** Hardened `FunHouseGameTest.kt` (§2.1 R-10, §5.7): moved temp save dirs under `build/testfiles` inside `withTestSettings` (Workspace Rule 15), fixed `Session.send()` cumulative-buffer wait (`output.substring(from)`), returned `transcript` from `assertMission`, set realistic `goal = 4` on the pre-fix save fixture, and added automated assertions for `funhouse.json`, `Utils.kt`, `funhouse.md`, `startNewGame()` door re-locking, 2-word auto-save, and empty `.gameengsav` fallback. **(6)** Clarified Step 0.1 (`DatabaseLoader.kt` 253 lines), Step 3.2 (3 links), and Step 6.1 smoke-check ordering/route. |
| **Rev 4** | 2026-12-19 | Antigravity | Executed **Phases 0–5** (`Step 0.1` through `Step 5.3`). Applied all CSV/JSON fixes (`funhouse.csv`, `funhouse.json`, `funhouseplaces.csv`, `funhouseobjects.csv`, `funhousegoals.csv`), `Utils.kt` and `GengameKotlin.kt` fixes, rewrote `funhouse.md` and `FUNHOUSE_GUIDE.md`, and created `FunHouseGameTest.kt` (14 test methods). Verified `:feature:funhouse-engine-kotlin:desktopTest --rerun` (0 failures across all game/engine/multiplayer tests), multiplatform compile + `:composeApp:assembleDebug` (BUILD SUCCESSFUL; iOS Kotlin/Native targets disabled on `macos-x86_64`), and `:composeApp:desktopTest` (17/18 passed; only pre-existing `BUG-013` failed). Reverted tracked save fixtures (**R-5**) and verified clean unstaged diff matching **§4**. Handed off **Phase 6** to owner. |

---

## 8. Bug & Issue Tracker

Log every bug discovered during the audit and review (`BUG-001` … `BUG-015`) **and** every bug, compile error, test failure, or unexpected quirk encountered during plan execution (`BUG-016+`), even if fixed immediately in the same step.

| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | Player unlocks the iron door with the golden key (`open door` → `"Done."`), then types `in` and gets `"You cannot go in that direction"`. | Room 5 (`Blood-shock Hall of Doom 1`) only sets `-8` in column 5 (`East`) and leaves column 12 (`In`) blank (`0`), with no exit hint in `Description`. Rooms 21 ↔ 1 and 16 ↔ 22 also omit `In`/`Out`. | Populate `In`/`Out` alongside cardinal exits on all doorways/gates (`D-2`) and document exits clearly in room descriptions and locked messages. | `funhouseplaces.csv` | Fixed (Step 1.2, verified) |
| **BUG-002** | Plan Audit | Room descriptions say exits lead `Down`, but typing `down` prints `"You cannot go in that direction"` (and traps players on the Spiral Giant Slide). | Extra commas before column 11 in Rooms 4, 10, and 15 shifted destinations `18`, `18`, and `4` from `11:Down` into `12:In`, leaving `Down = 0`. | Align all 20 columns in Rooms 4, 10, and 15 so `11:Down` holds `18`, `18`, and `4`, and `12:In` is `0` (`D-3`). | `funhouseplaces.csv` | Fixed (Step 1.2, verified) |
| **BUG-003** | Plan Audit | 10 rooms print blank descriptions on entry/`look`; walking into a blocked wall in Room 21 prints `"10"`; every room except Room 3 awards `0` discovery points (Rooms 1 and 16 because of shifted columns, the rest because column 14 is empty); place names print `"You are Hall of Optical Illusions"`. | 14 of 22 rows in `funhouseplaces.csv` have 21–24 columns (pushing `Description` past `row[19]` and `'10'` into `Status` or `Message`), and room names lack `in`/`on`/`at` prepositions. | Reformat all 22 rows to exact 20-column CSV and prefix place names with `in the` / `on the` / `at the` (`D-7`). | `funhouseplaces.csv` | Fixed (Step 1.2, verified) |
| **BUG-004** | Plan Audit | Room 17 (*Mystic Fortune Teller's Booth* / Zoltar and `copper coin`) is completely unreachable. | Room 12 (*Mirror Maze*) sets `South = 12` instead of `17` despite its description stating *"Directions loop unless you head South."* | Set Room 12 `South = 17` (`D-3`). | `funhouseplaces.csv` | Fixed (Step 1.2, verified) |
| **BUG-005** | Plan Audit | Room 21 (*Abandoned Ticket Booth*, containing `sign` and `ticket`) is completely unreachable; going `south` from Room 1 prints a blank line. | `Start Places` is `"1"` while Room 1 has `South = -21` with empty `Message` and no object has `Place to drop/open = 21` (`ticket` in Room 21 has `Place to drop/open = 1`). | Set `Start Places` to `"21"`, lock Room 21 `North = -1, In = -1` (opened by `ticket`), and unlock Room 1 `South = 21, Out = 21` (`D-1`). | `funhouse.csv`, `funhouse.json`, `Utils.kt`, `funhouseplaces.csv` | Fixed (Steps 1.1–1.2, 2.1, verified) |
| **BUG-006** | Plan Audit | Walking `east` from Room 8 to Room 16 and then `west` fails; unlocking the exit gate in Room 16 and walking `east` into Room 22 permanently soft-locks the player. | Room 16 puts `8` in `South` instead of `West`, and Room 22 has `0` in all 12 exit columns and no victory trigger object. | Set Room 16 `West = 8`, set Room 22 `West = 16, In = 16`, and add Object 19 (`turnstile`) + Goal 5 in Room 22 (`D-3`, `D-4`). | `funhouseplaces.csv`, `funhouseobjects.csv`, `funhousegoals.csv` | Fixed (Steps 1.2–1.4, verified) |
| **BUG-007** | Plan Audit | Object 16 (`a ringmaster key` in Room 19) can never be picked up or inspected (`get key` does nothing or says `"You can't see that here."`). | Both Object 2 and Object 16 use `Nickname = key`; `checkForErrors()` always returns the first match (`i = 2`). | Rename Object 16 to `a ringmaster passkey` with unique nickname `passkey` (`D-5`). | `funhouseobjects.csv` | Fixed (Step 1.3, verified) |
| **BUG-008** | Plan Audit | Goals 2 (`start switch`), 3 (`start safe`), and 4 (`start gate`) reject `start` with `"You cannot do that to a …"`; `open box` prints `"This action has no meaning here."`; 14 objects have shifted columns; `coin` and exit key sit unlocked on the floor. | Objects 14, 15, and 18 lack `start` in `Verbs`; Object 11 (`box`) advertises `open` in a room with no locked exit; extra commas shifted `Points Taking` and `Description`; `Dependent` is `0`. | Reformat all objects to 14 columns, add `start` to goal objects, remove `open` from `box`, and set `Dependent = 8` on `coin` and `13` on `passkey` (`D-6`). *Rev 2:* `open box` will **still** print `"This action has no meaning here."` after the fix, because `openDoor()` only checks the room's locked exits; that message is correct for a room with no locked exit. | `funhouseobjects.csv` | Fixed (Step 1.3, verified) |
| **BUG-009** | Plan Audit | Completing any Fun House goal only prints `"Consult Zoltar."` / `"Player escaped!"` instead of the story text. | Narrative text in `funhousegoals.csv` was placed in column 8 (`text`), which `GengameKotlin` never reads; `checkGoal()` prints column 14 (`Description`) or column 13 (`Non owner text`). | Move rich completion texts into columns 13 and 14 across all goals (`§5.4`). | `funhousegoals.csv` | Fixed (Step 1.4, verified) |
| **BUG-010** | Plan Audit | Typing `about` in Fun House Single Player prints `"Lost Island Adventure…"`; `dig()` in Room 16 checks `gameNickName == "funhouse"` for Lost Island's grave. | `sendCommand("about")` matched `"funhouse"` without `"funhousesingle"`; `dig()` misattributed Lost Island's Room 16 grave to `"funhouse"` (the original C code had no game check). | Add `"funhousesingle"` to `about` (`D-9`). *Rev 2:* the `dig()` part is **not** fixed here: in Fun House object 5 is the uncarriable sign, so `dig` always prints the sand-castle message and never reaches the grave branch; changing it would only alter Lost Island, which has no tests (Out of Scope, **§1**). | `GengameKotlin.kt` | `about`: Fixed (Step 2.2, verified). `dig()`: Out of scope |
| **BUG-011** | Plan Audit | Typing `turn lamp` in Room 1 right after picking up the lamp fails with `"I can't quite do this."` | `turnAction()` only checked `places[myPosition]?.obj_dep` (which is `0` outside dark rooms) instead of checking `iobj` / `argv` for a carried `turnable` item. | Resolve carried `turnable` object from `iobj` / `argv` before falling back to `places[myPosition]?.obj_dep` (`D-9`). | `GengameKotlin.kt` | Fixed (Step 2.2, verified) |
| **BUG-012** | Plan Audit | Restoring an in-progress `*.sav.json` game overwrites fixed CSV room exits (`in`, `down`, Mirror Maze `South = 17`, Room 22 exits) with old broken `placesM` arrays and zeroes new Object 19 (`objPosition[19] = 0`). | `restoreGame()` blindly copied all 12 exit integers from `state.placesM` and all 2048 slots of `state.objPosition` over freshly loaded CSV data; `startNewGame()` also never reset `places` exits. | Track `initialPlacesM` from CSVs; on restore, start from `initialPlacesM` and unlock negative exits whose positive target was unlocked in `state.placesM`, and skip empty (`pos == 0 && owner == -1`) object slots; reset exits in `startNewGame()` (`D-8`). *Rev 2:* `startNewGame()` must **not** clear the JSON save. | `GengameKotlin.kt` | Fixed (Step 2.2, verified) |
| **BUG-013** | Rev 2 Review (pre-existing, not caused by this plan) | `./gradlew :composeApp:desktopTest` fails in `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` with *"Expected website/version.json to exist"*. | The test looks for `website/version.json`, `../website/version.json` or `FunHouse/website/version.json`; the file was renamed to `../website/versions.json`. The workspace `~/valdetaro/.agents/AGENTS.md` §13a table also still names `FunHouse/website/version.json`. | None in this plan (out of scope). Record it as expected in Step 5.2; the owner decides separately whether to fix the test or the file name. | `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/updater/DesktopUpdaterTest.kt` (not changed) | Pre-existing, out of scope |
| **BUG-014** | Rev 3 Review | With `autoSave = true` (default), every 2+ word command (`get ticket`, `open door`, `turn lamp`, `get passkey`, `turn on lamp`) fails to update `funhouse_single.sav.json` and instead writes bogus `funhouse_single_<word>.sav.json` files; closing the app after a 2-word action loses that turn's progress. | Original C `save_game(ins, o)` set `if (o) is[ins].argc = 1;` so auto-save never treated `argv[1]` as a save-slot name. `GengameKotlin.saveGame(silent)` checked `if (argv.size > 1)` without `!silent`. | Compute `val slotSuffix = if (!silent && argv.size > 1) "_${argv[1]}" else ""` in `saveGame()` and `restoreGame()`, and skip redundant auto-save when `iverb == 14` (`D-8`, **§5.5.B.4**). | `GengameKotlin.kt` | Fixed (Step 2.2, verified) |
| **BUG-015** | Rev 3 Review | After `startNewGame()` writes `""` to `funhouse.gameengsav`, starting or restoring when no `.sav.json` exists (e.g. first Multiplayer host after winning Single Player, deleting `.sav.json` in Step 6.1, or `restore` with `autoSave = false`) restores 0 fields and traps the player in non-existent Room `0` with `goalIndex = 0`; exiting right after answering `yes` to a new game with `autoSave = true` also leaves the old `gameover = 1` JSON save on disk. | `restoreGame()` checked `if (legacyText != null)` instead of `if (!legacyText.isNullOrBlank())` (and did not ignore blank `savedText`), and `startNewGame()` did not refresh the auto-save file when `autoSave == 1`. | Require `!legacyText.isNullOrBlank()` and non-blank `savedText` in `restoreGame()`, reset objects to CSV defaults in `restoreLegacyGame()`, and call `if (autoSave == 1) saveGame(silent = true)` at the end of `startNewGame()` (`D-8`, **§5.5.B.4–5**). | `GengameKotlin.kt` | Fixed (Step 2.2, verified) |
