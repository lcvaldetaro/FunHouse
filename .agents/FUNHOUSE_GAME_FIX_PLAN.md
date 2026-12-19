# Fun House Game Audit & Fix Plan (Living Document)

**Status (Rev 1, 2026-12-19):** Plan created and ready for execution (**Phase 0: `Step 0.1`** is next). Zero application or data files have been modified yet.
- **Baseline commit:** `afa8357` (`HEAD` on `main`).
- **Completed:** In-depth audit of `funhouse.csv`, `funhouseplaces.csv`, `funhouseobjects.csv`, `funhousegoals.csv`, `funhouse.json`, `funhouse.md`, `FUNHOUSE_GUIDE.md`, `Utils.kt`, and `GengameKotlin.kt` (including save-game restore compatibility analysis). All 12 audited defects are cataloged in **§8 (`BUG-001` … `BUG-012`)**, and all replacement CSV rows have been validated against engine parser/schema rules.
- **Remaining:** Phases 0–6 (`Step 0.1` through `Step 6.2`).
- **Active blocker / handoff note:** None. Confirm owner preferences on **§2.2 (`D-1` … `D-9`)** if adjusted before or after execution; defaults are complete and ready for immediate execution by any agent.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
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
   - **Log every bug, compile error, test failure, save-file quirk, or unexpected behavior** encountered during execution in **§8 (Bug & Issue Tracker)** using the next sequential ID (`BUG-013`, `BUG-014`, …). Log it **even if you fix it immediately in the same step**, recording the phase/step, symptom, root cause, fix, affected files, and status.
3. **When pausing, blocked, or finishing a session:**
   - Update the **Status** header at line 3 with the exact current step, modified files in the working tree, verification commands that passed, and what the next agent (or owner) must do next.
   - Run the repository hygiene check in **Step 5.3** so no test-dirtied `.sav.json` fixtures or staged files remain.

---

## 1. Context, Audited Problems & Goal

The **Fun House** text adventure (`funhouse` multiplayer / `funhousesingle` single-player, powered by `feature/funhouse-engine-kotlin`) has severe data and engine inconsistencies introduced when its 11-room `.oldversion` stub was expanded to the 22-room Version 2.0 layout without an automated walkthrough test:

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
   - **Engine quirks affecting Fun House:** `about` in `"funhousesingle"` prints Lost Island's info (`BUG-010`), `dig()` in Room 16 has a misattributed `"funhouse"` grave check from Lost Island (`BUG-010`), `turn lamp` fails outside dark rooms (`BUG-011`), and `restoreGame()` overwrites all 12 room exits from `placesM` in `*.sav.json` and zeroes object slots `> 18`, which would prevent an already-in-progress saved game from receiving map and exit fixes (`BUG-012`).

### Goal
Fix all Fun House CSV definitions, help/guide documentation, and the targeted `GengameKotlin.kt` save-restore / Fun House bugs so that:
1. Every doorway, gate, staircase, trap door, slide, dark room, item, and mission in **Fun House** works consistently and can be completed from start to finish without dead ends or soft-locks.
2. **Games already in progress (`*.sav.json`) restore cleanly** and immediately benefit from all fixed exits (`in`, `out`, `down`, Mirror Maze → Zoltar, Room 16 `west`, Room 22 exits), while preserving unlocked doors, player position, carried items, and score.
3. A dedicated automated desktop test suite (`FunHouseGameTest.kt`) verifies data invariants, every mission walkthrough, `in`/`out`/`down`/`turn lamp` regressions, and in-progress save-file restoration.

### Out of Scope
- Modifying any of the other 11 games powered by `funhouse-engine-kotlin` (*Lost Island*, *Space Station Aegis*, *Steam Boat*, *Pinocchio*, *Peter*, *Robin Hood*, *Winnie's Hunny*, *Nutcracker*, *Oz*, *Gulliver*, *Alice*) or breaking any of their existing tests.
- Modifying UI screens, `GepettoLabs` libraries, or `gradle/libs.versions.toml` version numbers (owner bumps versions at release time).

---

## 2. Hard Rules & Design Decisions

### 2.1 Hard Rules (from Workspace & App `AGENTS.md`)
- **R-1 — Strict scope:** Only modify or create the files listed in **§4 (File Map)**. Do not add unrequested features or refactor unrelated modules.
- **R-2 — Never commit, stage, or push:** Never run `git add`, `git commit`, or `git push`. Leave all edits unstaged in the working tree for owner review.
- **R-3 — Logging via `GcLog` only:** Use `club.gepetto.GcLog` (`GcLog.d`, `GcLog.e`) in Kotlin code; never use `println` or `android.util.Log` in production code.
- **R-4 — Preserve existing tests (Rule 0 & Rule 15):** If any pre-existing test in `:feature:funhouse-engine-kotlin:desktopTest` or `:composeApp:desktopTest` fails after an edit, assume the new edit caused the regression first. Do not weaken or alter existing tests (`FunHouseEngineTest`, `AliceGameTest`, `OzGameTest`, etc.).
- **R-5 — Revert test-dirtied save fixtures:** Running `:feature:funhouse-engine-kotlin:desktopTest` (`FunHouseEngineTest`) rewrites tracked files `feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_single.sav.json` and `funhouse_multi.sav.json`. Always revert them with `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/` after running engine tests.
- **R-6 — Build commands:** Always use `./gradlew`. Never run plain `./gradlew assemble` (avoids building release variants) and never run `globalsdkgradlew`.
- **R-7 — No `%` specifiers in game data:** `myPrintf` formats strings C-style; no text in any Fun House CSV file may contain `%`.
- **R-8 — Technical writing (ASD-STE100, no LaTeX):** Write `funhouse.md`, `FUNHOUSE_GUIDE.md`, and any documentation updates in clear ASD-STE100 Simplified Technical English without LaTeX/KaTeX syntax (`\rightarrow`, `$...$`, `\le`, etc.).

### 2.2 Design Decisions

*Note: If the owner requests a different preference on any item below, update the corresponding row here, log the revision in **§7**, and apply the noted adjustment.*

| ID | Decision | Rationale & How to Adjust if Requested |
| :--- | :--- | :--- |
| **D-1** | **Spawn at Room 21 (`at the Abandoned Ticket Booth`)** (`Start Places = "21"` in `funhouse.csv`, `startPlaces = [21]` in `funhouse.json` and `Utils.kt`). Room 21 has `North = -1, In = -1` (unlocked by `ticket`, Object 8, `Place to drop/open = 1`). Room 1 has **unlocked** `South = 21, Out = 21`. | Matches `sign` (#5), `ticket` (#8), and `FUNHOUSE_GUIDE.md`. Keeping Room 1 → Room 21 (`South = 21, Out = 21`) unlocked from the inside ensures an **in-progress restored player** who originally spawned in Room 1 can walk `south` or `out` to Room 21, grab the `ticket`, and continue to Zoltar. *(To add multiplayer variety later, `Start Places` can be set to `"21,1,6,9"`.)* |
| **D-2** | **Wire `In` / `Out` alongside cardinal directions on all doorways and gates:** Room 21 (`North = -1, In = -1`) ↔ Room 1 (`South = 21, Out = 21`); Room 5 (`East = -8, In = -8`) ↔ Room 8 (`West = 5, Out = 5`); Room 16 (`East = -22, In = -22, Out = -22`) ↔ Room 22 (`West = 16, In = 16`). | `openDoor()` loops across all 12 exit slots `0..11` and negates every negative exit matching `-locationToDrop`. Putting the negative destination in both the cardinal column and `In` (and `Out` for the exit gate) unlocks all natural movement commands simultaneously. |
| **D-3** | **Fix all shifted `Down` and cardinal exits:** Room 4 `Down = 18` (`In = 0`), Room 10 `Down = 18` (`In = 0`), Room 15 `Down = 4` (`In = 0`), Room 12 `South = 17`, Room 16 `West = 8` (`South = 0`). | Aligns every room's actual exit array `m[0..11]` with its text description and eliminates the Room 15 slide soft-lock and Room 17 unreachability. |
| **D-4** | **Support escaping both via `start gate` in Room 16 AND via `open gate` → `east`/`in`/`out` → `start turnstile` in Room 22:** Keep Object 18 (`an exit gate`, nickname `gate`, `Verbs = "start"`) and Goal 4 (`Finish Game = y`) in Room 16, and add Object 19 (`an exit turnstile`, nickname `turnstile`, `Verbs = "start"`) and Goal 5 (`Finish Game = y`) in Room 22 (`West = 16, In = 16`). | Prevents soft-locking players who unlock the exit gate with `open gate` and walk into Room 22 expecting to escape there, while also allowing `start gate` directly in Room 16. Keeping Goals `1..4` at their original IDs preserves saved `player.goal` indices in existing saves. |
| **D-5** | **Rename Object 16 to `a ringmaster passkey` with unique nickname `passkey`**, while keeping Object 2 (`a golden key`) at nickname `key`. | Fixes the fatal nickname collision (`BUG-007`) where `get key` in Room 19 always resolved to Object 2. Ending the visible name `"a ringmaster passkey"` with the exact noun `passkey` makes the command `get passkey` immediately obvious. |
| **D-6** | **Enforce puzzle progression via `Dependent`:** Set `Dependent = 8` (`ticket`) on Object 13 (`a copper coin`) and `Dependent = 13` (`coin`) on Object 16 (`a ringmaster passkey`). Set `Verbs = "start"` on Objects 12 (`teller`), 14 (`switch`), 15 (`safe`), 18 (`gate`), and 19 (`turnstile`), and `Verbs = ""` on fixed scenery Object 11 (`a music box`). Give carryable items non-zero `Weight` (`1..3`). | Prevents players from picking up `coin` or `passkey` off the floor without first bringing `ticket` to Zoltar and `coin` to the safe (same mechanism as `fuel` depending on `can` in *Lost Island*). Removes the broken `open` verb from `box` (Room 13 has no locked doorway). |
| **D-7** | **Prefix all 22 place names with lowercase prepositions (`in the …`, `on the …`, `at the …`)** while keeping the core room titles intact (e.g. `in the Hall of Optical Illusions`, `in the Makeshift Klown Kart Racing Chamber`). | Makes `"You are %s\n"` in `describeRoom()` and `arrived()` read grammatically (matching *Alice* and *Oz*) while preserving substring matches in `FunHouseEngineTest.testPlacesCommand`. |
| **D-8** | **Save-compatible `restoreGame()` in `GengameKotlin.kt`:** Store `initialPlacesM` when loading the CSV database. On `restoreGame()` (and `restoreLegacyGame()`), start each room's exits from `initialPlacesM` and unlock any negative exit `-dest` whose positive destination `+dest` appeared in `state.placesM[num]`. For `objPosition`, only overwrite slot `i` when `state.objPosition[i] != 0 || state.objOwner[i] != -1`. Also reset `places` exits from `initialPlacesM` and clear `${saveFile}${modeSuffix}.sav.json` in `startNewGame()`. | Guarantees that restoring an already-in-progress `.sav.json` game immediately picks up all fixed CSV directions (`in`, `out`, `down`, Mirror Maze `South = 17`, Room 16 `West = 8`, Room 22 exits) **and** keeps doors unlocked if the player already unlocked that destination (e.g. `+8` in Room 5 unlocks both `East` and `In`), while preserving new Object 19 (`turnstile`) at Room 22 and still re-locking doors properly when restoring an earlier mid-session save. |
| **D-9** | **Targeted `GengameKotlin.kt` fixes for `about`, `dig()`, and `turnAction()`:** (1) Match `"funhouse", "funhousesingle"` in `sendCommand("about")`; (2) restrict the Room 16 grave branch in `dig()` to `"island"` / `"islandsingle"`; (3) in `turnAction()`, resolve the carried `turnable` object from `iobj` or `argv` before falling back to `places[myPosition]?.obj_dep`, so `turn lamp` works both before and after entering dark Room 3. | Fixes `BUG-010` and `BUG-011` without altering behavior for any of the other 11 games. |

---

## 3. Engine Facts & Gotchas (Verified Against `GengameKotlin.kt` & `DatabaseLoader.kt`)

1. **Exact CSV column counts are mandatory:**
   - `Places` (`DatabaseLoader.loadPlaces`, line 70): requires **`row.size >= 20`** (`0..19`). Rows with `< 20` columns are **silently skipped**; columns `>= 20` are **silently ignored** (which is why 21-column rows had blank `descr`!).
   - `Objects` (`DatabaseLoader.loadObjects`, line 115): requires **`row.size >= 14`** (`0..13`).
   - `Goals` (`DatabaseLoader.loadGoals`, line 187): requires **`row.size >= 15`** (`0..14`).
2. **Exit index mapping (`Place.m[0..11]` from CSV columns `2..13`):**
   - `m[0]` = `South` (col 2), `m[1]` = `North` (col 3), `m[2]` = `West` (col 4), `m[3]` = `East` (col 5), `m[4]` = `SW` (col 6), `m[5]` = `SE` (col 7), `m[6]` = `NW` (col 8), `m[7]` = `NE` (col 9), `m[8]` = `Up` (col 10), `m[9]` = `Down` (col 11), `m[10]` = `In` (col 12), `m[11]` = `Out` (col 13).
3. **`cantGo()` prints `Place.message` for ALL blocked directions in a room with a `Message`:**
   - `if (locked || !p?.message.isNullOrBlank()) myPrintf("%s\n", p?.message)` (`GengameKotlin.kt` line 1414). Always start `Place.message` with `"You cannot go that way. …"` (never `"You cannot enter."`) so hitting any `0` wall in that room still makes sense. Leave `Place.message` empty (`""`) on rooms that have no negative exits.
4. **`open` requires a 2-word command (`open <known_noun>`):**
   - Typing 1-word `open` fails in `checkForErrors()` (line 1293) with `"Please be more specific."`. A fixed scenery object (`door` in Room 5, `gate` in Room 16) or carried object (`ticket` in Room 21; note `door` also exists globally in `objects`, so `open door` parses cleanly in Room 21 too!) must exist in `objects` so `open door` and `open gate` parse with `myErr = 0`.
5. **Object nicknames must be unique single lowercase words and not in parser tables:**
   - `checkForErrors()` scans `for (i in 1..objects.size)` and returns on the first nickname match. Never duplicate a nickname and never use words from `verbTable`, `conjuTable`, `pronTable`, or `nounTable` (for example, `"exit"`, `"old"`, `"iron"`, `"golden"`, `"heavy"`, `"wooden"`, `"small"` are reserved!).
6. **Goal completion prints `14:Description` (`goal.descr`) or `13:Non owner text` (`goal.noOwnerText`), NEVER `8:text` (`goal.text`):**
   - Leave column `8` (`text`) empty `""`, and put complete, satisfying narrative sentences in **both** column `13` (`Non owner text`) and column `14` (`Description`), because single-player sessions randomly assign `goalIndex` in `1..totalGoals` at start.
7. **At most one `start` goal per room:**
   - For `start` goals (`GOAL_LOCATION`), `checkGoal()` matches the first goal where `goal.location == myPosition`. Never place two goals in the same `Location`.
8. **`get` or `drop` inside a `start`-goal room also triggers `checkGoal()`:**
   - In Room 17 (Goal 1, depends on `8` `ticket`) and Room 19 (Goal 3, depends on `13` `coin`), setting `Dependent = 8` on `coin` (#13) and `Dependent = 13` on `passkey` (#16) ensures `get coin` / `get passkey` cannot succeed unless the goal's dependency is already met.

---

## 4. File Map (Verified at Commit `afa8357`)

| Path (relative to `~/valdetaro/FunHouse`) | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `shared/common/src/commonMain/composeResources/files/funhouse.csv` | 10 | Move `Greeting` text into column 1; set `Start Places` to `"21"` (**§5.1**). |
| `shared/common/src/commonMain/composeResources/files/funhouse.json` | 40 | Update `"startPlaces"` from `[1]` to `[21]` (**§5.1**). |
| `shared/common/src/commonMain/composeResources/files/funhouseplaces.csv` | 23 | Fix all 22 room rows to exact 20-column schema, add prepositions, fix `Down`/`In`/`Out`/`West`/`South` exits, unlock Room 1 → 21, add Room 22 return exits, and complete descriptions/messages (**§5.2**). |
| `shared/common/src/commonMain/composeResources/files/funhouseobjects.csv` | 19 | Fix all object rows to exact 14-column schema, rename Object 16 to `a ringmaster passkey` (`passkey`), add `start` verbs to goal objects, set `Dependent` on `coin`/`passkey`, set weights, and add Object 19 `turnstile` in Room 22 (**§5.3**). |
| `shared/common/src/commonMain/composeResources/files/funhousegoals.csv` | 4 | Fix all goals to exact 15-column schema with narrative text in `Non owner text` (col 13) and `Description` (col 14), and add Goal 5 for Object 19 (`turnstile`) in Room 22 (**§5.4**). |
| `feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt` | 824 | Update `startPlaces = listOf(21)` and fix `"Escaped if you can!"` → `"Escape if you can!"` on `defaultFunhouseGame` and `defaultFunhouseGameSingle` (**§5.5**). |
| `feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` | 2269 | (1) Add `"funhousesingle"` to `about`; (2) fix `"funhouse"` → `startsWith("island")` in `dig()`; (3) allow `turnAction()` to toggle a carried `turnable` light in any room; (4) preserve `initialPlacesM` for save-compatible `restoreGame()`, `restoreLegacyGame()`, and `startNewGame()`, and guard `objPosition` for new objects (**§5.5**). |
| `shared/common/src/commonMain/composeResources/files/funhouse.md` | 79 | Rewrite Fun House player help in ASD-STE100 Simplified Technical English with accurate commands and gameplay tips (**§5.6**). |
| `feature/funhouse-engine-kotlin/FUNHOUSE_GUIDE.md` | 117 | Update developer map, item table, and step-by-step walkthrough to match the fixed game (**§5.6**). |
| `feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/FunHouseGameTest.kt` | **New file** | Comprehensive unit & walkthrough test suite covering CSV invariants, all 5 goals, `in`/`out`/`down`/`turn lamp`/`about` regressions, and restoring an in-progress pre-fix `.sav.json` state (**§5.7**). |
| `.agents/FUNHOUSE_GAME_FIX_PLAN.md` | **This file** | Living execution checklist (**§6**), change log (**§7**), and bug tracker (**§8**). |

---

## 5. Detailed Technical Specification

### 5.1 Master Config (`funhouse.csv` and `funhouse.json`)

Replace `shared/common/src/commonMain/composeResources/files/funhouse.csv` with:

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

In `shared/common/src/commonMain/composeResources/files/funhouse.json`, change line 11 from:
```json
  "startPlaces": [1],
```
to:
```json
  "startPlaces": [21],
```

---

### 5.2 Places Table (`funhouseplaces.csv` — 20 Columns per Row)

Replace `shared/common/src/commonMain/composeResources/files/funhouseplaces.csv` with the exact 23 lines below (every row has 20 columns `0..19`):

```csv
Number,Place,South,North,West,East,SW,SE,NW,NE,Up,Down,In,Out,Points,Status,Object dependency,Message,Alternate description,Description
1,in the Hall of Optical Illusions,21,3,12,2,0,0,0,0,0,0,0,21,10,,0,,,"A grand hall lined with warping mirrors and optical illusions. Exits lead North, East, West, and South (or Out) to the ticket booth."
2,in the Makeshift Klown Kart Racing Chamber,0,0,1,0,0,0,0,0,0,0,0,0,10,,0,,,Makeshift Klown Kart Racing Chamber with a couple of rusted karts on tracks. Exits lead West.
3,in the Hall of Ghostly Frivolity and Art,1,5,4,13,0,0,0,0,0,0,0,0,10,dark,6,,"This gallery is pitch dark. Carry the lamp and type turn lamp to see. Faint drafts lead South, North, West, and East.","A dimly lit gallery of haunted clown paintings. Exits lead South, North, West, and East."
4,on the Rickety Stairs to the Basement,0,0,0,3,0,0,0,0,0,18,0,0,10,,0,,,Rickety Stairs to the Basement leading down. Exits lead East and Down.
5,in the Blood-shock Hall of Doom 1,3,6,7,-8,0,0,0,0,0,0,-8,0,10,,0,"You cannot go that way. The heavy iron door to the east is locked. Carry the golden key, type open door, then go east or in.",,"Blood-shock Hall of Doom 1. A heavy iron door stands to the East. Exits lead South, North, West, and East (or In)."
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
16,in the Haunted Carousel Clearing,0,0,8,-22,0,0,0,0,0,0,-22,-22,10,,0,"You cannot go that way. The exit gate to the east is locked. Carry the ringmaster passkey, type open gate (or start gate), then go east or out.",,"An open clearing featuring a silent dark carousel. The heavy exit gate lies to the East, and an archway leads West. Exits lead West and East (or Out)."
17,in the Mystic Fortune Teller's Booth,0,12,0,0,0,0,0,0,0,0,0,0,10,,0,,,A small velvet-draped booth housing the mechanical fortune teller Zoltar. Exits lead North.
18,in the Secret Mechanical Shaft,0,0,14,0,0,0,0,0,10,4,0,0,10,,0,,,"A tight mechanical shaft connecting parts of the funhouse. Exits lead West, Up, and Down."
19,in the Ringmaster's Private Den,0,0,9,0,0,0,0,0,0,0,0,0,10,,0,,,The Ringmaster's private office decorated with faded circus posters. Exits lead West.
20,in the Hall of Vertigo,0,0,0,9,0,0,0,0,0,0,0,0,10,,0,,,A rotating tunnel chamber that causes extreme disorientation. Exits lead East.
21,at the Abandoned Ticket Booth,0,-1,0,0,0,0,0,0,0,0,-1,0,10,,0,"You cannot go that way. The Fun House entrance door is locked. Carry the ticket, type open door, then go north or in.",,"The entrance ticket booth outside the Fun House. A boarded doorway leads North into the building. Exits lead North (or In)."
22,at the Funhouse Exit Gate,0,0,16,0,0,0,0,0,0,0,16,0,20,,0,,,"The heavy iron exit gate stands open to safety! Push through the exit turnstile (type start turnstile) to escape, or go West (or In) back to the clearing."
```

---

### 5.3 Objects Table (`funhouseobjects.csv` — 14 Columns per Row)

Replace `shared/common/src/commonMain/composeResources/files/funhouseobjects.csv` with the exact 20 lines below (every row has 14 columns `0..13`; IDs `1..18` keep their original starting rooms so existing saves remain valid, and Object `19` is added in Room 22):

```csv
Number,Object Name,Nickname,Location,Weight,Points dropping,Place to drop/open,Points Taking,Status,Verbs,Text,Dependent,Incompatible,Description
1,a heavy engine,engine,6,3,0,0,10,,get,,0,0,It is a MERCURY 720 generator engine.
2,a golden key,key,2,1,0,8,10,,"get,open",,0,0,A tarnished golden key that fits an iron door.
3,an iron can,can,18,2,0,0,10,,get,,0,0,It is a medium-size green army fuel can.
4,some food,food,10,1,0,0,10,,get,,0,0,It smells like fried chicken.
5,a sign,sign,21,0,0,0,0,,read,"The ticket booth is boarded up. Enter at your own risk! Take the ticket, type open door, then go north or in.",0,0,A weathered warning sign nailed to the ticket booth wall.
6,a lamp,lamp,1,1,0,0,10,off,"get,turn",,0,0,It is a battery-powered electric lamp. Type turn lamp to switch it on or off.
7,an iron door,door,5,0,0,0,0,,,,0,0,A heavy locked iron door blocking the eastern passage.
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
18,an exit gate,gate,16,0,0,0,0,locked,start,,0,0,A heavy locked iron gate leading East to freedom. Carry the ringmaster passkey and type open gate or start gate.
19,an exit turnstile,turnstile,22,0,0,0,0,,start,,0,0,A heavy one-way brass turnstile leading out of the Fun House grounds. Type start turnstile to escape!
```

---

### 5.4 Goals Table (`funhousegoals.csv` — 15 Columns per Row)

Replace `shared/common/src/commonMain/composeResources/files/funhousegoals.csv` with the exact 6 lines below (every row has 15 columns `0..14`, narrative completion text placed in both `13:Non owner text` and `14:Description`):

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

#### A. `feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt`
In `defaultFunhouseGame` (lines 172–173) and `defaultFunhouseGameSingle` (lines 200–201), update `about` and `startPlaces`:
```kotlin
    about = "Fun House Adventure\nEscape if you can!\nConverted to Kotlin in 2026.\n",
    startPlaces = listOf(21),
```

#### B. `feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`
Apply these 4 targeted updates:

1. **Store initial CSV exits (`initialPlacesM`) on `loadDatabase()`:**
   - Near `private val places = mutableMapOf<Int, Place>()` (line 105), declare:
     ```kotlin
     private val initialPlacesM = mutableMapOf<Int, IntArray>()
     ```
   - In `loadDatabase()` (around lines 906–910), record each room's initial CSV exit array:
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

2. **Fix `about` for `"funhousesingle"` (`sendCommand`, line 482):**
   ```kotlin
   "funhouse", "funhousesingle" -> "Fun House Adventure\nVersion 2.0\nEscape if you can!"
   ```

3. **Fix misattributed `"funhouse"` grave check in `dig()` (lines 1755 and 1768):**
   - Change `if (myPosition == 5 && gameNickName == "island")` to `if (myPosition == 5 && gameNickName.startsWith("island"))`
   - Change `} else if (myPosition == 16 && gameNickName == "funhouse") {` to `} else if (myPosition == 16 && gameNickName.startsWith("island")) {`

4. **Allow `turnAction()` to toggle a carried light source in any room (lines 1843–1874):**
   ```kotlin
   private fun turnAction() {
       val namedTurnable = when {
           iobj != 0 && objects[iobj]?.turnable == true -> iobj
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

       var turnOn = true
       if (argc >= 3) {
           val op = argv[1].lowercase()
           val op2 = argv[2].lowercase()
           if (op == "off" || op2 == "off") turnOn = false
       } else {
           if (objStatus[o] == 0) turnOn = false // If ON, turn OFF
       }

       objStatus[o] = if (turnOn) 0 else 1
       myPrintf("OK.\n")
       describeRoom()
   }
   ```

5. **Save-compatible `restoreGame()`, `restoreLegacyGame()`, and `startNewGame()` (lines 2053–2078, 2138–2154, 2244–2256):**
   - In `startNewGame()`:
     - Clear both legacy and active JSON save files (`val modeSuffix = if (isMultiplayer) "_multi" else "_single"`, clear `"$gameFolder/${saveFile}${modeSuffix}.sav.json"` and `"$gameFolder/${saveFile}.gameengsav"`).
     - Reset room exits and discovery state from `initialPlacesM`:
       ```kotlin
       places.values.forEach { p ->
           initialPlacesM[p.num]?.copyInto(p.m)
           p.disc = 0
       }
       ```
   - In `restoreGame()`:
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
   - Apply the equivalent unlock-preserving check in `restoreLegacyGame()` (`plcmov` branch): reset `initialPlacesM` at the top of `restoreLegacyGame()`, and in `"plcmov"` if `dest > 0`, unlock any `d` in `p.m.indices` where `p.m[d] == -dest`.

---

### 5.6 Player Help (`funhouse.md`) & Developer Walkthrough (`FUNHOUSE_GUIDE.md`)

1. **`shared/common/src/commonMain/composeResources/files/funhouse.md`** (ASD-STE100 Simplified Technical English, no LaTeX):
   - Explain the premise and goal clearly.
   - Include practical **Tips** modeled on `alice.md`:
     - Read the sign at the ticket booth (`read sign`).
     - Carry the lamp and type `turn lamp` to see in dark places.
     - Three doorways are locked until you carry the right item and open them:
       - At the ticket booth, carry the `ticket`, type `open door`, and go `north` or `in`.
       - In Blood-shock Hall of Doom 1, carry the golden `key`, type `open door`, and go `east` or `in`.
       - In the Haunted Carousel Clearing, carry the ringmaster `passkey`, type `open gate`, and go `east` or `out` (or type `start gate`).
     - Use `start <object>` to operate machines, safes, and exit mechanisms (for example: `start teller`, `start switch`, `start safe`, `start gate`, `start turnstile`).
     - You can carry at most 5 items at a time; drop items you no longer need.
   - Remove invalid command aliases (`i` for `inventory`, `?` for `look`, `dig` with a shovel) and keep the accurate **Playing with other players** section intact.
2. **`feature/funhouse-engine-kotlin/FUNHOUSE_GUIDE.md`**:
   - Update the item table (19 items, `passkey` nickname for Object 16, `turnstile` for Object 19, `start` verbs, dependencies), the 22-room exit table (including `In`/`Out` and `Down` columns), and the 9-step walkthrough so every single command in the guide actually succeeds in the engine without errors.

---

### 5.7 Automated Test Suite (`FunHouseGameTest.kt`)

Create `feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/FunHouseGameTest.kt` (following the `Session` + `withTestSettings` pattern of `AliceGameTest.kt`, wrapping `currentSettings` mutations in `try-finally` per workspace rule 5):

1. **`testFunHouseDataFilesAreConsistent`:**
   - Asserts 22 places (`1..22`), 19 objects (`1..19`), 5 goals (`1..5`), `start places == [21]`.
   - Asserts every place has a non-blank name starting with `in ` / `on ` / `at `, non-blank `descr`, valid exit targets, dark room (`3`) has valid `turnable && moveable` light (`6`) and `altdescr`, and every negative exit has a non-blank `message` and a matching `openable && moveable` key object (`locationToDrop == -locked`).
   - Asserts all 19 object nicknames are unique and none collide with `reservedWords`.
   - Asserts one goal per room, every goal uses `start` on a `startable` object located in that room, `descr` / `noOwnerText` / `errorText` are all non-blank, and **zero `%` characters** exist in any place, object, or goal string.
2. **Walkthrough & mission tests (asserting zero `parserErrors` in transcript):**
   - `testMissionConsultZoltar` (Room 21 → unlock entrance with `ticket` → Mirror Maze `south` to Room 17 → `start teller` → `get coin`).
   - `testMissionStartTheGenerator` (gather `engine` in Room 6 and `can` via `down` through Conspicuous Trap Door Room 10 → Room 18 → Room 14 → `start switch`).
   - `testMissionOpenTheSafe` (get `coin` from Zoltar → Room 19 → `start safe` → `get passkey`).
   - `testEscapeViaStartGateInCarouselClearing` (full end-to-end playthrough winning via `start gate` in Room 16, asserting `CONGRATULATIONS!!!`).
   - `testEscapeViaOpenGateAndTurnstileInRoom22` (full end-to-end playthrough unlocking gate with `open gate`, walking `in` or `out` or `east` to Room 22, verifying `west` returns to Room 16 and `out` re-enters Room 22, and winning via `start turnstile`).
3. **Reported-bug regression tests:**
   - `testIronDoorSupportsInAndOutAfterOpen` (in Room 5, `in` while locked prints locked message; after `open door` with `key`, `in` enters Room 8, `out` returns to Room 5, `east` enters Room 8, `west` returns to Room 5).
   - `testAllDownExitsAndSpiralSlideWork` (tests `down` from Room 4 → 18, `down` from Room 10 → 18, and `down` from Room 9 → Room 15 Spiral Giant Slide → `down` → Room 4).
   - `testTurnLampWorksBeforeAndInsideDarkRoom` (picks up `lamp` in Room 1, runs `turn lamp` in Room 1, walks `north` into Room 3 and sees lit description; toggles `turn lamp` off and back on inside Room 3).
   - `testReadSignMissingDependenciesAndAboutSinglePlayer` (verifies `read sign`, `get coin` rejected without `ticket`, `get passkey` rejected without `coin`, and `about` in `"funhousesingle"` prints `"Fun House Adventure\nVersion 2.0"` rather than `"Lost Island"`).
4. **In-progress save restoration test (`testRestoreInProgressBrokenSaveAppliesExitAndObjectFixes`):**
   - Writes a pre-fix `GameSaveState` JSON to `funhousesingle_single.sav.json` inside a temporary `AppData.packageFolder` (restoring `AppData.packageFolder` in `finally`!) containing the **exact broken `placesM` from old saves** (Room 5 with `East = +8` already unlocked and `In = 0`; Rooms 4, 10, 15 with `Down = 0` and `In = 18`/`4`; Room 12 with `South = 12`; Room 16 with `South = 8, West = 0`; Room 22 with all `0`s; 2048-element `objPosition` with `0` at index `19`, player standing in Room 5 carrying `lamp` and `passkey` / `key`), runs `restore`, and asserts:
     - Typing `in` in Room 5 immediately moves into Room 8 (preserving the already-unlocked state of Room 8 across both `east` and `in`!).
     - Walking `east` to Room 16 and `west` back to Room 8 works.
     - Walking `out` to Room 5, `south` → 3 → `west` → 4 → `down` reaches Room 18.
     - Walking to Room 1 → `out` reaches Room 21 (`ticket`), then Mirror Maze `south` reaches Room 17 (Zoltar).
     - Unlocking Room 16 (`open gate`), going `out` to Room 22, and running `start turnstile` finds Object 19 in Room 22 and wins the game!
   - Also adds `testRestoreRelocksDoorWhenRestoringSaveTakenBeforeUnlock` (new game → `save` while Room 5 is locked → unlock Room 5 → `restore` → confirms Room 5 `east` and `in` are locked again).

---

## 6. Step-by-Step Execution Checklist

### Phase 0 — Baseline Verification
- [ ] **Step 0.1:** From `~/valdetaro/FunHouse`, verify `git status --short`, `git rev-parse --short HEAD`, and baseline line counts of all files in **§4**. Confirm `:feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.FunHouseEngineTest"` currently passes, then revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.

### Phase 1 — Fun House CSV & JSON Data Fixes (`:shared:common`)
- [ ] **Step 1.1:** Update `shared/common/src/commonMain/composeResources/files/funhouse.csv` and `shared/common/src/commonMain/composeResources/files/funhouse.json` per **§5.1**.
- [ ] **Step 1.2:** Replace `shared/common/src/commonMain/composeResources/files/funhouseplaces.csv` with the 20-column, 22-place table in **§5.2**.
- [ ] **Step 1.3:** Replace `shared/common/src/commonMain/composeResources/files/funhouseobjects.csv` with the 14-column, 19-object table in **§5.3**.
- [ ] **Step 1.4:** Replace `shared/common/src/commonMain/composeResources/files/funhousegoals.csv` with the 15-column, 5-goal table in **§5.4**.

### Phase 2 — Engine & Game Config Fixes (`:feature:funhouse-engine-kotlin`)
- [ ] **Step 2.1:** Update `defaultFunhouseGame` and `defaultFunhouseGameSingle` (`startPlaces = listOf(21)` and `"Escape if you can!"`) in `feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt` per **§5.5.A**.
- [ ] **Step 2.2:** Apply the 5 targeted updates (`initialPlacesM`, `"funhousesingle"` `about`, `dig()` island check, `turnAction()` carried-light resolution, and save-compatible `restoreGame()` / `restoreLegacyGame()` / `startNewGame()`) in `feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` per **§5.5.B**.

### Phase 3 — Player Help & Developer Guide
- [ ] **Step 3.1:** Update `shared/common/src/commonMain/composeResources/files/funhouse.md` per **§5.6.1** (ASD-STE100, no LaTeX, accurate commands and Fun House tips).
- [ ] **Step 3.2:** Update `feature/funhouse-engine-kotlin/FUNHOUSE_GUIDE.md` per **§5.6.2** so all tables and walkthrough steps match the fixed game.

### Phase 4 — Automated Walkthrough & Save-Restore Tests
- [ ] **Step 4.1:** Create `feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/FunHouseGameTest.kt` implementing all consistency, walkthrough, regression, and save-restore tests specified in **§5.7**.
- [ ] **Step 4.2:** Run the full FunHouse engine test suite (`--rerun` to force execution across all 12 games):
  ```bash
  ./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun
  ```
  Confirm **0 failures** across `FunHouseGameTest`, `FunHouseEngineTest`, `AliceGameTest`, `GulliverGameTest`, `OzGameTest`, `NutcrackerGameTest`, `WinnieGameTest`, `RobinHoodGameTest`, `PeterGameTest`, `PinocchioGameTest`, `SteamboatGameTest`, `MultiplayerHostJoinTest`, and `MultiplayerStringsTest`. Then revert test-dirtied fixtures:
  ```bash
  git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/
  ```

### Phase 5 — Multiplatform Compilation & Repository Hygiene
- [ ] **Step 5.1:** Compile all non-release targets across Android, Desktop, Web (`wasmJs`), and iOS (simulator + device), and assemble the Android debug APK (workspace rule 9 — never run plain `./gradlew assemble`):
  ```bash
  ./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs compileKotlinIosSimulatorArm64 compileKotlinIosArm64
  ```
  ```bash
  ./gradlew :composeApp:assembleDebug
  ```
- [ ] **Step 5.2:** Run `:composeApp:desktopTest` (note pre-existing `DesktopUpdaterTest` schema status if unchanged; confirm zero new failures).
- [ ] **Step 5.3:** Run `git status --short` and `git diff --stat`: confirm `feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_*.sav.json` are clean, no transient files exist, nothing is staged, and only files listed in **§4** are modified/untracked. Update the **Status** header and **§7** of this living document.

### Phase 6 — Manual Smoke Check & Owner Sign-Off
- [ ] **Step 6.1 (Owner / Interactive Smoke Check):** Launch Fun House (Single Player or existing saved game):
  1. If restoring an existing saved game: verify `in` through the unlocked iron door in Room 5 enters Room 8, `down` works on the stairs/trapdoor/slide, and Mirror Maze `south` reaches Zoltar.
  2. On a new game: start at the Abandoned Ticket Booth, `read sign`, `get ticket`, `open door`, `in`, `get lamp`, `turn lamp`, complete the puzzles, and escape!
- [ ] **Step 6.2 (Owner Sign-Off):** Owner reviews unstaged diff, bumps `versionCode` / `versionName` when ready for release, and commits.

---

## 7. Change & Progress Log

Append a row here whenever this plan is revised or a phase is executed, and bump `Rev N` in the header at line 3.

| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living execution plan created in `.agents/FUNHOUSE_GAME_FIX_PLAN.md` following full codebase and CSV audit of **Fun House** (`afa8357`), including full replacement CSV tables, save-compatible `restoreGame()` design, and `FunHouseGameTest` specification. |

---

## 8. Bug & Issue Tracker

Log every bug discovered during the audit (`BUG-001` … `BUG-012`) **and** every bug, compile error, test failure, or unexpected quirk encountered during plan execution (`BUG-013+`), even if fixed immediately in the same step.

| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | Player unlocks the iron door with the golden key (`open door` → `"Done."`), then types `in` and gets `"You cannot go in that direction"`. | Room 5 (`Blood-shock Hall of Doom 1`) only sets `-8` in column 5 (`East`) and leaves column 12 (`In`) blank (`0`), with no exit hint in `Description`. Rooms 21 ↔ 1 and 16 ↔ 22 also omit `In`/`Out`. | Populate `In`/`Out` alongside cardinal exits on all doorways/gates (`D-2`) and document exits clearly in room descriptions and locked messages. | `funhouseplaces.csv` | Planned (Step 1.2) |
| **BUG-002** | Plan Audit | Room descriptions say exits lead `Down`, but typing `down` prints `"You cannot go in that direction"` (and traps players on the Spiral Giant Slide). | Extra commas before column 11 in Rooms 4, 10, and 15 shifted destinations `18`, `18`, and `4` from `11:Down` into `12:In`, leaving `Down = 0`. | Align all 20 columns in Rooms 4, 10, and 15 so `11:Down` holds `18`, `18`, and `4`, and `12:In` is `0` (`D-3`). | `funhouseplaces.csv` | Planned (Step 1.2) |
| **BUG-003** | Plan Audit | 10 rooms print blank descriptions on entry/`look`; walking into a blocked wall in Room 21 prints `"10"`; Rooms 1 and 16 award `0` discovery points; place names print `"You are Hall of Optical Illusions"`. | 14 of 22 rows in `funhouseplaces.csv` have 21–24 columns (pushing `Description` past `row[19]` and `'10'` into `Status` or `Message`), and room names lack `in`/`on`/`at` prepositions. | Reformat all 22 rows to exact 20-column CSV and prefix place names with `in the` / `on the` / `at the` (`D-7`). | `funhouseplaces.csv` | Planned (Step 1.2) |
| **BUG-004** | Plan Audit | Room 17 (*Mystic Fortune Teller's Booth* / Zoltar and `copper coin`) is completely unreachable. | Room 12 (*Mirror Maze*) sets `South = 12` instead of `17` despite its description stating *"Directions loop unless you head South."* | Set Room 12 `South = 17` (`D-3`). | `funhouseplaces.csv` | Planned (Step 1.2) |
| **BUG-005** | Plan Audit | Room 21 (*Abandoned Ticket Booth*, containing `sign` and `ticket`) is completely unreachable; going `south` from Room 1 prints a blank line. | `Start Places` is `"1"` while Room 1 has `South = -21` with empty `Message` and no object has `Place to drop/open = 21` (`ticket` in Room 21 has `Place to drop/open = 1`). | Set `Start Places` to `"21"`, lock Room 21 `North = -1, In = -1` (opened by `ticket`), and unlock Room 1 `South = 21, Out = 21` (`D-1`). | `funhouse.csv`, `funhouse.json`, `Utils.kt`, `funhouseplaces.csv` | Planned (Steps 1.1–1.2, 2.1) |
| **BUG-006** | Plan Audit | Walking `east` from Room 8 to Room 16 and then `west` fails; unlocking the exit gate in Room 16 and walking `east` into Room 22 permanently soft-locks the player. | Room 16 puts `8` in `South` instead of `West`, and Room 22 has `0` in all 12 exit columns and no victory trigger object. | Set Room 16 `West = 8`, set Room 22 `West = 16, In = 16`, and add Object 19 (`turnstile`) + Goal 5 in Room 22 (`D-3`, `D-4`). | `funhouseplaces.csv`, `funhouseobjects.csv`, `funhousegoals.csv` | Planned (Steps 1.2–1.4) |
| **BUG-007** | Plan Audit | Object 16 (`a ringmaster key` in Room 19) can never be picked up or inspected (`get key` does nothing or says `"You can't see that here."`). | Both Object 2 and Object 16 use `Nickname = key`; `checkForErrors()` always returns the first match (`i = 2`). | Rename Object 16 to `a ringmaster passkey` with unique nickname `passkey` (`D-5`). | `funhouseobjects.csv` | Planned (Step 1.3) |
| **BUG-008** | Plan Audit | Goals 2 (`start switch`), 3 (`start safe`), and 4 (`start gate`) reject `start` with `"You cannot do that to a …"`; `open box` prints `"This action has no meaning here."`; 14 objects have shifted columns; `coin` and exit key sit unlocked on the floor. | Objects 14, 15, and 18 lack `start` in `Verbs`; Object 11 (`box`) advertises `open` in a room with no locked exit; extra commas shifted `Points Taking` and `Description`; `Dependent` is `0`. | Reformat all objects to 14 columns, add `start` to goal objects, remove `open` from `box`, and set `Dependent = 8` on `coin` and `13` on `passkey` (`D-6`). | `funhouseobjects.csv` | Planned (Step 1.3) |
| **BUG-009** | Plan Audit | Completing any Fun House goal only prints `"Consult Zoltar."` / `"Player escaped!"` instead of the story text. | Narrative text in `funhousegoals.csv` was placed in column 8 (`text`), which `GengameKotlin` never reads; `checkGoal()` prints column 14 (`Description`) or column 13 (`Non owner text`). | Move rich completion texts into columns 13 and 14 across all goals (`§5.4`). | `funhousegoals.csv` | Planned (Step 1.4) |
| **BUG-010** | Plan Audit | Typing `about` in Fun House Single Player prints `"Lost Island Adventure…"`; `dig()` in Room 16 checks `gameNickName == "funhouse"` for Lost Island's grave. | `sendCommand("about")` matched `"funhouse"` without `"funhousesingle"`; `dig()` misattributed Lost Island's Room 16 grave to `"funhouse"`. | Add `"funhousesingle"` to `about` and change `dig()` Room 16 check to `gameNickName.startsWith("island")` (`D-9`). | `GengameKotlin.kt` | Planned (Step 2.2) |
| **BUG-011** | Plan Audit | Typing `turn lamp` in Room 1 right after picking up the lamp fails with `"I can't quite do this."` | `turnAction()` only checked `places[myPosition]?.obj_dep` (which is `0` outside dark rooms) instead of checking `iobj` / `argv` for a carried `turnable` item. | Resolve carried `turnable` object from `iobj` / `argv` before falling back to `places[myPosition]?.obj_dep` (`D-9`). | `GengameKotlin.kt` | Planned (Step 2.2) |
| **BUG-012** | Plan Audit | Restoring an in-progress `*.sav.json` game overwrites fixed CSV room exits (`in`, `down`, Mirror Maze `South = 17`, Room 22 exits) with old broken `placesM` arrays and zeroes new Object 19 (`objPosition[19] = 0`). | `restoreGame()` blindly copied all 12 exit integers from `state.placesM` and all 2048 slots of `state.objPosition` over freshly loaded CSV data; `startNewGame()` also never reset `places` exits. | Track `initialPlacesM` from CSVs; on restore, start from `initialPlacesM` and unlock negative exits whose positive target was unlocked in `state.placesM`, and skip empty (`pos == 0 && owner == -1`) object slots (`D-8`). | `GengameKotlin.kt` | Planned (Step 2.2) |
