# Lost Island Game Audit & Fix Plan (Living Document)

**Status (Rev 2, 2026-12-19):** **Phases 0–4 data, code, docs, and `IslandGameTest.kt` executed.** Ready for Gradle verification outside the sandbox (**Phase 4 Step 4.2, Phase 5** — sandbox blocked `/Users/luiz/.gradle` wrapper lock file) and owner smoke check (**Phase 6**).
- **Baseline commit:** `5821066` (`HEAD` on `main`, after executed Fun House fix commit `090d3e0` and build `5821066`).
- **Completed:** In-depth audit of `island.csv`, `island.json`, `islandplaces.csv`, `islandobjects.csv`, `islandgoals.csv`, `island.md`, `LOST_ISLAND_GUIDE.md`, `Utils.kt`, and `GengameKotlin.kt`. All 12 audited defects are logged in **§8 (`BUG-001` … `BUG-012`)**.
- **Remaining:** Phases 0–6 (`Step 0.1` through `Step 6.2`).
- **Active blocker / handoff note:** None. Severity: **CRITICAL** — all 3 goals are currently broken or malformed, `islandgoals.csv` is non-UTF-8 (Windows-1252), `fuel` has a duplicate nickname, `large house` has a multi-word nickname, Room 9 has no locked-door message, `dig()` Room 16 is gated on `"funhouse"`, and there is no `IslandGameTest.kt` suite.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths in this document are relative to `~/valdetaro/FunHouse` unless prefixed with `~/` or `/`. Run all shell and `./gradlew` commands from `~/valdetaro/FunHouse`.

---

## How to Use and Maintain This Living Document

Every agent working on this task **must** treat this file as a live state machine and handoff log so another agent can pick up and continue at any moment without losing context:

1. **Before editing any file:**
   - Read the **Status** header above, **§2 (Hard Rules & Design Decisions)**, **§3 (Engine Facts & Gotchas)**, the end of **§7 (Change & Progress Log)**, and every row in **§8 (Bug & Issue Tracker)**.
   - Run **Step 0.1** to confirm `git status --short`, `HEAD`, and file line counts. Never revert or touch unrelated edits made by the owner.
2. **During execution:**
   - Work sequentially from the first unchecked checkbox (`- [ ]`) in **§6 (Step-by-Step Execution Checklist)**.
   - After finishing a step and passing its verification command, immediately tick its checkbox (`- [x]`).
   - **Log every plan change, design adjustment, or completed phase** by appending a row to **§7 (Change & Progress Log)** and incrementing `Rev N` in the **Status** header.
   - **Log every bug, compile error, test failure, save-file quirk, or unexpected behavior** encountered during execution in **§8 (Bug & Issue Tracker)** using the next sequential ID (`BUG-013`, `BUG-014`, …), **even if fixed immediately in the same step**.
3. **When pausing, blocked, or finishing a session:**
   - Update the **Status** header with the exact current step, modified files, passed verification commands, and what the next agent or owner must do next.
   - Run **Step 5.3** so no test-dirtied `.sav.json` fixtures or staged files remain.

---

## 1. Context, Audited Problems & Goal

**Lost Island** (`island` multiplayer / `islandsingle` single-player, powered by `../feature/funhouse-engine-kotlin`) is one of the original legacy CSV games. While it already benefits from the shared engine fixes landed in commit `090d3e0` (`initialPlacesM` save-compatible exit merge, `objPosition` restore guard, auto-save slot fix, blank `.gameengsav` guard, and `turnAction()` carried-light support), its own data files and `dig()` hook have severe bugs:

1. **Non-UTF-8 & malformed `islandgoals.csv` (`BUG-001`):** Contains Windows-1252 byte `0x85` (ellipsis `…`) at position 419, and all 4 lines have **17 columns** instead of the 15-column schema.
2. **All 3 goals are broken or misaligned (`BUG-002`):**
   - Goal 1 (`Escape the island by plane`): `Verbs = start`, `Location = 19`, `Object = 0` (should reference Object 33 `ignition` in Room 19).
   - Goal 2 (`Escape by boat`): `Verbs = start`, `Location = 6`, `Object = 0` (should reference Object 1 `engine` in Room 6).
   - Goal 3 (`Take a pile of Gold`): `Verbs = Take`, `Location = 0`, `Object = 19` (swapped! `checkGoal()` checks `goals[i].location == obj`, so `0 != 19` and **Goal 3 can never trigger**), and `errorText` / `noOwnerText` are blank.
   - Also: `checkGoal()` in `GengameKotlin.kt` switches on `getGoalType(activeGoal)` — so players assigned Goal 1 or 2 (`start`) cannot trigger Goal 3 (`take`), and vice versa.
3. **Duplicate `fuel` nickname & multi-word nickname (`BUG-003`):**
   - Both Object 14 (`some fuel`, Room 4) and Object 23 (`Fuel`, Room 9) use `Nickname = fuel`, so `get fuel` in Room 9 **always resolves to Object 14** and Object 23 can never be picked up or inspected!
   - Object 29 (`a large house with 2 floors`, Room 9) has `Nickname = large house` (contains a space; unreachable by the parser).
4. **Missing & stale locked-exit messages (`BUG-004`):**
   - Room 9 (`In a village`) has locked exits `East = -10, In = -10` with **empty `Message`**, printing a blank line on blocked movement.
   - Room 10 (`In an old house`) has `Message = "You cannot enter. The door is locked."` even though Room 10 has **no locked exits** (so bumping any wall inside the unlocked house prints a false locked message!).
5. **Typo & description mismatches (`BUG-005`, `BUG-006`):**
   - Room 28 name typo: `"int a small bedroom of a house."` → `"in a small bedroom of a house."`.
   - Room 13 description mentions *"a path going down to the south"* (`South = 12`, `Down = 0` — harmless prose, clarify if desired). Room 15 description mentions *"an exit leading south"* while `South = 0` (`West = 16`, `East = 9`, `Down = 29`). Room 16 description mentions *"a distant huge mountain"* to the north (prose).
   - Room 29 (`in the bottom of a rocky ledge`, death room `-255`) has one-way `Up = 1` (intentional/legacy recovery if restored).
6. **Config & metadata mismatches (`BUG-007`, `BUG-008`):**
   - `startPlaces` mismatch: `island.csv` and `island.json` say `[1, 6, 14, 16, 19, 25]`, while `Utils.kt` (`defaultIslandGame` & `defaultIslandGameSingle`) and `LOST_ISLAND_GUIDE.md` say `20` instead of `25`.
   - `island.csv` omits `Greeting` and has typo `"Your are in a lost island."`; `island.json` and `Utils.kt` have typo `"Welcome do the Island adventure!"`.
7. **Misattributed `"funhouse"` check in `GengameKotlin.dig()` (`BUG-009`):**
   - Line 1760 checks `gameNickName == "island"` (misses `"islandsingle"`).
   - Line 1773 checks `myPosition == 16 && gameNickName == "funhouse"` for the demonic grave / shovel event — which is actually **Lost Island** content (Room 16 `Rocky ledge`, shovel = Object 5, grave = Object 18).
8. **Help & guide inaccuracies (`BUG-010`, `BUG-011`):**
   - `island.md` contains raw `<item>`, `<door>`, `<engine>`, `<object>`, `<character>`, `<nickname>` tags and falsely claims `i` is an alias for `inventory` and `?` is an alias for `look`.
   - `LOST_ISLAND_GUIDE.md` links to legacy `feature/funhouse-engine/src/main/assets/...` paths instead of `shared/common/src/commonMain/composeResources/files/...`, lists `20` instead of `25` in spawn locations, and describes commands that fail (`open` without noun, `take gold`).
9. **No automated test suite (`BUG-012`):** Unlike the 9 story games and Fun House, Lost Island has no `IslandGameTest.kt` in `../feature/funhouse-engine-kotlin/src/desktopTest`.

### Goal
Bring **Lost Island** to exact CSV compliance, UTF-8 encoding, unique single-word nicknames, working goals and `dig()`, accurate help/guide docs, save-compatible restore compatibility (already provided by `GengameKotlin.kt` from `090d3e0`), and full automated walkthrough coverage in `IslandGameTest.kt`.

### Out of Scope
- Modifying any of the other 11 games powered by `funhouse-engine-kotlin`.
- Changing UI screens, `GepettoLabs` libraries, or `../gradle/libs.versions.toml` version numbers.
- Pre-existing `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` failure (`../website/versions.json` vs `version.json`).

---

## 2. Hard Rules & Design Decisions

### 2.1 Hard Rules (from Workspace & App `../.agents/AGENTS.md`)
- **R-1 — Strict scope:** Only modify or create files listed in **§4 (File Map)**.
- **R-2 — Never commit, stage, or push:** Never run `git add`, `git commit`, or `git push`. Leave all edits unstaged for owner review.
- **R-3 — Logging via `GcLog` only:** Never use `println` or `android.util.Log` in production code.
- **R-4 — Preserve existing tests (Rule 0 & Rule 15):** If any pre-existing test fails, assume your new change caused it first.
- **R-5 — Revert test-dirtied save fixtures:** After running `:feature:funhouse-engine-kotlin:desktopTest`, revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.
- **R-6 — Build commands:** Always use `./gradlew`. Never run plain `./gradlew assemble` or `globalsdkgradlew`.
- **R-7 — No `%` specifiers in game data:** Zero `%` characters in any Lost Island CSV file.
- **R-8 — Technical writing (ASD-STE100, no LaTeX):** No `\rightarrow`, `$...$`, `\le`, `\ge`, or raw HTML tags in `island.md` or `LOST_ISLAND_GUIDE.md`.
- **R-9 — Game help is English-only:** Do not create translated copies of `island.md`.
- **R-10 — Tests isolate save files under `build/testfiles`:** Use a fresh temp dir under `File("build/testfiles")` and restore `AppData.packageFolder` and delete it in `finally`.
- **R-11 — Check the running app on desktop:** Manual checks run `./gradlew :composeApp:run`.

### 2.2 Design Decisions

| ID | Decision | Rationale |
| :--- | :--- | :--- |
| **D-1** | **Convert `islandgoals.csv` to UTF-8 and exact 15 columns.** Convert Goal 3 (`Take a pile of Gold`) to a `start` goal in Room 19 (`Object = 33`? No — pick a non-colliding room or keep `take` only if `checkGoal` handles mixed types; **recommended:** keep Goal 3 as `get` with `Location = 19` (`treasure chest` Object ID), OR document the exact `checkGoal()` decision with the owner before changing Goal 3). | Fixes `0x85` UTF-8 crash and 17-column drift. **Important:** `GengameKotlin.checkGoal()` currently isolates `GOAL_LOCATION` (`start`) and `GOAL_OBJECT` (`get`/`drop`) by the player's own `activeGoal`. Fixing Goal 3's `Location = 19` (`treasure` Object 19) makes Goal 3 trigger when a player assigned Goal 3 runs `get treasure`. |
| **D-2** | **Populate `Object` IDs on Goals 1 and 2:** Goal 1 (`Location = 19`) → `Object = 33` (`ignition`); Goal 2 (`Location = 6`) → `Object = 1` (`engine`). | Makes `islandgoals.csv` match the engine convention and enables strict automated CSV validation. |
| **D-3** | **Rename Object 23's nickname from `fuel` to `jetfuel`** (update display name to `"Jet fuel"`), and Object 29's nickname from `large house` to `mansion` (or `villa`). Keep Object 14 as `fuel`. | Eliminates duplicate nickname collision (`fuel`) and multi-word nickname (`large house`). |
| **D-4** | **Move locked-exit message from Room 10 to Room 9:** Set Room 9 `Message = "You cannot go that way. The old house door opens with the golden key: carry the key, type open door, then go east or in."` and clear Room 10 `Message = ""`. | Fixes blank wall/locked message in Room 9 and false locked message in Room 10 (`cantGo()` prints `Place.message` on all walls and even after unlocking). |
| **D-5** | **Fix Room 28 typo (`"int "` → `"in "`)** and Room 15 description (`"leading south"` → `"leading west to the rocky ledge"`). Keep all 29 room IDs and 33 object IDs unchanged so existing saves remain valid! | Preserves 100% save compatibility via `initialPlacesM` merge already in `GengameKotlin.kt` (`090d3e0`). |
| **D-6** | **Align `startPlaces` to `[1, 6, 14, 16, 19, 25]`** across `island.csv`, `island.json`, `Utils.kt`, and `LOST_ISLAND_GUIDE.md` (and fix `"Your are"` / `"Welcome do"` typos). | Matches existing CSV/JSON truth. |
| **D-7** | **Fix `GengameKotlin.dig()` checks:** change line 1760 to `gameNickName.startsWith("island")` and line 1773 to `myPosition == 16 && gameNickName.startsWith("island")`. | Restores Lost Island's original sandy-shore digging and demonic-grave shovel behavior for both single-player and multiplayer without affecting Fun House. |

---

## 3. Engine Facts & Gotchas (Current State at Commit `5821066`)

1. **Already fixed in `GengameKotlin.kt` by `090d3e0`:**
   - `initialPlacesM` save-compatible exit restore merge is live — restoring an existing `island_single.sav.json` automatically picks up CSV exit fixes and keeps unlocked destinations open.
   - `objPosition` restore guard skips empty (`0` / `-1`) slots.
   - `saveGame()` / `restoreGame()` auto-save slot fix (`!silent && argv.size > 1`), blank `.gameengsav` guard, and `startNewGame()` auto-save refresh are live.
   - `turnAction()` toggles any carried `turnable` light in any room (so `turn lamp` works before entering dark Room 10).
2. **Exact CSV column counts:** `Places` = `20`, `Objects` = `14`, `Goals` = `15`.
3. **Reserved parser words:** Never use words from `verbTable`, `conjuTable`, `pronTable`, or `nounTable` as object nicknames.
4. **Goal completion text:** `checkGoal()` prints `14:Description` (owner) or `13:Non owner text` (non-owner); `8:text` is ignored.
5. **Goal 3 (`get`/`drop`) note:** In `islandobjects.csv`, Object 14 (`fuel`) has `Dependent = 3` (`can`) and `Incompatible = 21` (`lamp`), and Object 23 (`Fuel`) has `Dependent = 22` (`Container`) and `Incompatible = 21` (`lamp`). Players **must drop the lamp** before picking up either fuel! Document this clearly in `island.md` and `LOST_ISLAND_GUIDE.md`.

---

## 4. File Map (Verified at Commit `5821066`)

| Path (relative to `~/valdetaro/FunHouse`) | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/composeResources/files/island.csv` | 9 | Add `Greeting,Welcome to the Island adventure!,...`, fix `"Your are"` typo. |
| `../shared/common/src/commonMain/composeResources/files/island.json` | 49 | Fix `"Welcome do the Island adventure!"` → `"Welcome to the Island adventure!"`. |
| `../shared/common/src/commonMain/composeResources/files/islandplaces.csv` | 30 | Fix Room 9 missing `Message`, clear Room 10 stale `Message`, fix Room 28 `"int"` typo, clarify Room 15 description. |
| `../shared/common/src/commonMain/composeResources/files/islandobjects.csv` | 34 | Rename Object 23 nickname `fuel` → `jetfuel` (`Jet fuel`) and Object 29 `large house` → `mansion`. |
| `../shared/common/src/commonMain/composeResources/files/islandgoals.csv` | 4 | Convert to UTF-8, trim to exact 15 columns, set `Object = 33` (Goal 1), `Object = 1` (Goal 2), `Location = 19, Object = 19` (Goal 3), fill blank `errorText`/`noOwnerText`. |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt` | 824 | Align `startPlaces = listOf(1, 6, 14, 16, 19, 25)` and fix `"Welcome do"` typo on `defaultIslandGame` and `defaultIslandGameSingle`. |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` | 2299 | Update `dig()` lines 1760 and 1773 to `gameNickName.startsWith("island")` (**D-7**). |
| `../shared/common/src/commonMain/composeResources/files/island.md` | 83 | Rewrite in ASD-STE100: remove raw `<tag>`s, remove false `i`/`?` aliases, document `fuel`/`jetfuel` + lamp incompatibility, `dig`, and `open door`. |
| `../feature/funhouse-engine-kotlin/LOST_ISLAND_GUIDE.md` | 112 | Fix CSV links, update `startPlaces`, `jetfuel`, `mansion`, and verified walkthrough commands. |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/IslandGameTest.kt` | **New file** | Data consistency test, walkthrough tests for Goals 1, 2, 3, `dig()` tests (sandy shore + grave), `turn lamp` test, and pre-fix save restore test. |
| `ISLAND_GAME_FIX_PLAN.md` | **This file** | Living checklist, progress log, and bug tracker. |

---

## 5. Verification Spec (`IslandGameTest.kt`)

Implement following the `Session` + `withTestSettings` pattern in `FunHouseGameTest.kt` (isolating `AppData.packageFolder` under `build/testfiles`):
1. `testIslandDataFilesAreConsistent`: 29 places, 33 objects, 3 goals, UTF-8 clean, exact column counts (`20`/`14`/`15`), gapless `1..N`, unique single-word non-reserved nicknames, zero `%` chars, non-blank locked messages, `startPlaces` match CSV/JSON/`Utils.kt`.
2. `testGoalEscapeByPlane`: reaches clearing → gets `key` → unlocks Room 9 `east`/`in` → lights `lamp` in Room 10 → gets `container` → drops `lamp` → gets `jetfuel` → gets `toolbox` → enters Room 19 → `start ignition` wins if assigned Goal 1 (or completes cleanly).
3. `testGoalEscapeByBoat`: gets `can`, `fuel`, `food`, enters Room 6 → `start engine`.
4. `testDigSandAndGraveInSinglePlayer`: verifies 3 `dig sand` calls in Room 5 reveal golden key (Object 2), and `dig grave` in Room 16 drops shovel (Object 5).
5. `testLockedDoorRoom9SupportsInAndOut`: verifies locked message prints in Room 9, `open door` unlocks both `east` and `in`, and Room 10 walls do not print a locked message.
6. `testRestoreInProgressSave`: verifies an old `island_single.sav.json` restores cleanly and inherits updated messages/objects/exits.

---

## 6. Step-by-Step Execution Checklist

### Phase 0 — Baseline Verification
- [x] **Step 0.1:** Verify `git status --short`, `HEAD`, and line counts in **§4** from `~/valdetaro/FunHouse`.

### Phase 1 — Lost Island CSV & JSON Fixes
- [x] **Step 1.1:** Update `island.csv` and `island.json` (**§4**).
- [x] **Step 1.2:** Update `islandplaces.csv` (**D-4**, **D-5**).
- [x] **Step 1.3:** Update `islandobjects.csv` (**D-3**).
- [x] **Step 1.4:** Convert `islandgoals.csv` to UTF-8 and exact 15 columns (**D-1**, **D-2**).

### Phase 2 — Engine & Config Fixes
- [x] **Step 2.1:** Update `defaultIslandGame` and `defaultIslandGameSingle` in `Utils.kt` (**D-6**).
- [x] **Step 2.2:** Update `dig()` in `GengameKotlin.kt` lines 1760 and 1773 (**D-7**).

### Phase 3 — Player Help & Developer Guide
- [x] **Step 3.1:** Rewrite `island.md` (ASD-STE100, no raw `<tag>`s, no LaTeX, English only).
- [x] **Step 3.2:** Update `LOST_ISLAND_GUIDE.md` links, tables, and walkthroughs.

### Phase 4 — Automated Tests
- [x] **Step 4.1:** Create `IslandGameTest.kt` (**§5**).
- [ ] **Step 4.2:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun`, confirm 0 failures, then revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.

### Phase 5 — Multiplatform Compile & Hygiene
- [ ] **Step 5.1:** Compile non-release targets (`compileDebugKotlinAndroid`, `compileKotlinDesktop`, `compileKotlinWasmJs`, `compileKotlinIosSimulatorArm64`, `compileKotlinIosArm64`, `:composeApp:assembleDebug`).
- [ ] **Step 5.2:** Run `:composeApp:desktopTest` (note pre-existing `DesktopUpdaterTest` schema issue if unchanged).
- [ ] **Step 5.3:** Verify `git status --short` is clean of fixtures/transient files and nothing is staged. Update **Status** header and **§7**.

### Phase 6 — Manual Smoke Check & Owner Sign-Off
- [ ] **Step 6.1:** Owner smoke-checks Lost Island on desktop (`./gradlew :composeApp:run`).
- [ ] **Step 6.2:** Owner reviews unstaged diff and commits when ready.

---

## 7. Change & Progress Log

| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living plan created in `ISLAND_GAME_FIX_PLAN.md` from full audit at commit `5821066`. |
| **Rev 2** | 2026-12-19 | Antigravity | Executed Phases 1–4: updated `island.csv`, `island.json`, `islandplaces.csv`, `islandobjects.csv`, `islandgoals.csv` (UTF-8, 15 cols), `Utils.kt`, `GengameKotlin.kt` (`dig()`), `island.md`, `LOST_ISLAND_GUIDE.md`, and created `IslandGameTest.kt`. Python audit verified 0 structural defects. Gradle `desktopTest` pending (sandbox blocks `~/.gradle` lock). |

---

## 8. Bug & Issue Tracker

| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | `islandgoals.csv` fails strict UTF-8 decoding (`0x85` at pos 419) and has 17 columns per row. | Legacy Windows-1252 ellipsis and 2 trailing empty columns. | Convert to UTF-8 and exact 15 columns (`D-1`). | `islandgoals.csv` | Executed (pending Gradle) 1.4) |
| **BUG-002** | Plan Audit | Goals 1 and 2 have `Object = 0`; Goal 3 (`Take a pile of Gold`) has `Location = 0, Object = 19` and blank `errorText`/`noOwnerText`, so Goal 3 can never trigger. | Swapped `Location`/`Object` columns on Goal 3 and missing object IDs on Goals 1–2. | Populate `Object = 33` (Goal 1), `Object = 1` (Goal 2), `Location = 19, Object = 19` (Goal 3), and add `errorText`/`noOwnerText` (`D-1`, `D-2`). | `islandgoals.csv` | Executed (pending Gradle) 1.4) |
| **BUG-003** | Plan Audit | `get fuel` in Room 9 never picks up Object 23; Object 29 (`large house`) cannot be referenced. | Duplicate nickname `fuel` on Objects 14 and 23; space inside nickname `'large house'` on Object 29. | Rename Object 23 to `jetfuel` and Object 29 to `mansion` (`D-3`). | `islandobjects.csv` | Executed (pending Gradle) 1.3) |
| **BUG-004** | Plan Audit | Bumping locked door in Room 9 prints blank line; bumping walls in unlocked Room 10 prints `"You cannot enter. The door is locked."` | Locked-exit message was placed on Room 10 instead of Room 9. | Move neutral message to Room 9 and clear Room 10 `Message` (`D-4`). | `islandplaces.csv` | Executed (pending Gradle) 1.2) |
| **BUG-005** | Plan Audit | Room 28 prints `"You are int a small bedroom of a house."` | Typo `"int"` instead of `"in"`. | Fix to `"in a small bedroom of a house."` (`D-5`). | `islandplaces.csv` | Executed (pending Gradle) 1.2) |
| **BUG-006** | Plan Audit | Room 15 description says `"an exit leading south"` when `South = 0`. | Prose mismatch with `West = 16, East = 9, Down = 29`. | Clarify Room 15 description (`D-5`). | `islandplaces.csv` | Executed (pending Gradle) 1.2) |
| **BUG-007** | Plan Audit | `Utils.kt` `startPlaces` contains `20` instead of `25`. | Drift from `island.csv` and `island.json` (`[1, 6, 14, 16, 19, 25]`). | Align `Utils.kt` and guide to `25` (`D-6`). | `Utils.kt`, `LOST_ISLAND_GUIDE.md` | Executed (pending Gradle)s 2.1, 3.2) |
| **BUG-008** | Plan Audit | Typos `"Your are in a lost island."` (`island.csv`) and `"Welcome do the Island adventure!"` (`island.json`, `Utils.kt`); missing `Greeting` in `island.csv`. | Legacy authoring typos. | Fix typos and add `Greeting` row (`D-6`). | `island.csv`, `island.json`, `Utils.kt` | Executed (pending Gradle)s 1.1, 2.1) |
| **BUG-009** | Plan Audit | `dig()` grave event never runs in Lost Island (single or multi) and sandy-shore dig skips `"islandsingle"`. | Line 1760 checks `== "island"`; line 1773 checks `== "funhouse"` (misattributed from Lost Island). | Change both checks to `gameNickName.startsWith("island")` (`D-7`). | `GengameKotlin.kt` | Executed (pending Gradle) 2.2) |
| **BUG-010** | Plan Audit | `island.md` has raw `<item>`/`<door>`/`<engine>` tags and false `i`/`?` aliases. | Legacy template text. | Rewrite `island.md` in ASD-STE100 with accurate commands. | `island.md` | Executed (pending Gradle) 3.1) |
| **BUG-011** | Plan Audit | `LOST_ISLAND_GUIDE.md` links point to deleted legacy path `feature/funhouse-engine/src/main/assets/...` and list wrong commands/starts. | Outdated pre-KMP guide. | Update links, tables, and walkthroughs. | `LOST_ISLAND_GUIDE.md` | Executed (pending Gradle) 3.2) |
| **BUG-012** | Plan Audit | No automated test coverage for Lost Island. | Missing `IslandGameTest.kt`. | Create `IslandGameTest.kt` (**§5**). | `IslandGameTest.kt` | Executed (pending Gradle) 4.1) |
