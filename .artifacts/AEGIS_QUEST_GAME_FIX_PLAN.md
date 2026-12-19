# Space Station Aegis (Aegis Quest) Audit & Fix Plan (Living Document)

**Status (Rev 2, 2026-12-19):** **Phases 0–4 data, code, docs, and `AegisQuestGameTest.kt` executed.** 105/105 rooms verified reachable from all 8 start places via BFS. Ready for Gradle verification outside the sandbox (**Step 4.2, Phase 5**) and owner smoke check (**Phase 6**).
- **Baseline commit:** `5821066` (`HEAD` on `main`, after executed Fun House fix commit `090d3e0` and build `5821066`).
- **Completed:** In-depth audit of `aegisquest.csv`, `aegisquest.json`, `aegisquestplaces.csv` (105 rooms), `aegisquestobjects.csv` (52 objects), `aegisquestgoals.csv` (10 goals), `aegisquest.md`, `AEGIS_QUEST_GUIDE.md`, `Utils.kt`, and `GengameKotlin.kt`. All 10 audited defects are logged in **§8 (`BUG-001` … `BUG-010`)**.
- **Remaining:** Phases 0–6 (`Step 0.1` through `Step 6.2`).
- **Active blocker / handoff note:** None. Severity: **CRITICAL** — the station graph is shattered into **24 disconnected components**, the `decryption disk` that unlocks Room 102 spawns **inside Room 102**, `about` prints **Lost Island** instead of Space Station Aegis, Room 72 has `status='0'`, all 105 place names lack prepositions, 4 goals have blank `errorText`, and there is no `AegisQuestGameTest.kt` suite.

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
   - Tick each checkbox (`- [x]`) immediately after verifying it.
   - **Log every plan change or completed phase** in **§7 (Change & Progress Log)** and increment `Rev N` in the **Status** header.
   - **Log every bug, compile error, test failure, or unexpected quirk** in **§8 (Bug & Issue Tracker)** using the next sequential ID (`BUG-011`, `BUG-012`, …), **even if fixed immediately in the same step**.
3. **When pausing, blocked, or finishing a session:**
   - Update the **Status** header with the exact current step, modified files, passed verification commands, and next action.
   - Run **Step 5.3** to verify no test-dirtied `.sav.json` fixtures or staged changes remain.

---

## 1. Context, Audited Problems & Goal

**Space Station Aegis** (`aegisquest` multiplayer / `aegisquestsingle` single-player, powered by `../feature/funhouse-engine-kotlin`) is the largest map in the engine (105 rooms, 52 objects, 10 goals). It already inherits the shared engine fixes from commit `090d3e0`, but the game itself is **currently unplayable**:

1. **Station map is split into 24 disconnected components (`BUG-001`):**
   - Component 1 has only 37 rooms (`[1..12, 15..22, 31..35, 46..50, 61..65, 72..73]`).
   - **23 isolated islands** cannot be reached from the main station at all:
     - Deck A: `[13, 14]`
     - Deck B: `[23, 24, 25]`, `[26, 27, 28]`, `[29, 30]`
     - Deck C: `[36, 37]`, `[38, 39]`, `[40, 41]`, `[42, 43]`, `[44, 45]`
     - Deck D: `[51, 52]`, `[53, 54]`, `[55, 56]`, `[57, 58]`, `[59, 60]`
     - Deck E: `[66, 67]`, `[68, 69]`, `[70, 71]`, `[74, 75]`
     - Deck F (Vanguard Garrison): `[76..80]`, `[81, 82]`, `[83, 84, 85]`
     - Deck G (Xenophage Nest): `[86..95]`
     - Deck H (Mecha-Legion Sector): `[96..105]`
   - Two one-way exits: `(15, north, 1)` and `(72, out, 5)`.
2. **Circular locked-door soft-lock (`BUG-002`):**
   - Object 12 (`a decryption disk`, `Place to drop/open = 102`) spawns **inside Room 102** (`ML Mainframe Hub`), which is locked from Room 101 (`West = -102`). Players can never open Room 102 without already being inside it!
3. **Locked doors missing `In`/`Out` and stale messages (`BUG-003`):**
   - Rooms 13 (`South = -14`), 56 (`West = -55`), 101 (`West = -102`) only exist in one cardinal direction (no `In`/`Out`), and locked messages in Rooms 56, 63, and 101 say *"door ... is locked"* (false on walls and after unlocking).
4. **All 105 place names lack prepositions (`BUG-004`):** Prints `"You are Command Bridge"` instead of `"You are on the Command Bridge"` / `"You are in the Ops Console Room"`.
5. **Room 72 invalid `Status = "0"` (`BUG-005`):** Non-empty status field that is not `"dark"`.
6. **Description direction mismatches (`BUG-006`):** Rooms 13, 23, 95, 105 describe exits (`north`/`west`/`south`/`north`) where the exit column is `0`.
7. **Goal system issues (`BUG-007`):**
   - Goals 3 (`get 41`), 7 (`drop 50`), 8 (`drop 9`), and 9 (`drop 12`) have **blank `errorText`**.
   - Goals mix `start` (Goals 1, 5, 6, 10) and `get`/`drop` (Goals 2, 3, 4, 7, 8, 9), so players assigned a `start` goal cannot trigger `get`/`drop` goals and vice versa in `GengameKotlin.checkGoal()`.
8. **`about` prints Lost Island (`BUG-008`):** `GengameKotlin.sendCommand("about")` (lines 482–494) has no `"aegisquest", "aegisquestsingle"` case and falls through to `"Lost Island Adventure"`.
9. **Help & guide issues (`BUG-009`):** `aegisquest.md` has header typo `"# Space StationAegis"`, raw `<tag>`s (`<item>`, `<door>`, `<console>`), and false `i`/`?` aliases. `AEGIS_QUEST_GUIDE.md` describes links between decks that do not exist in `aegisquestplaces.csv`.
10. **No automated test suite (`BUG-010`):** Missing `AegisQuestGameTest.kt` in `../feature/funhouse-engine-kotlin/src/desktopTest`.

### Goal
Connect all 105 rooms into a **single reachable station graph** matching the 8-deck design in `AEGIS_QUEST_GUIDE.md`, eliminate the circular Room 102 key lock, fix `about`, clean up place prepositions/Room 72/locked messages/help docs, keep all room/object/goal IDs stable for save compatibility (leveraging `initialPlacesM` from `090d3e0`), and add `AegisQuestGameTest.kt` verifying full reachability and every goal.

### Out of Scope
- Modifying any of the other 11 games powered by `funhouse-engine-kotlin`.
- Changing UI screens, `GepettoLabs` libraries, or `../gradle/libs.versions.toml`.

---

## 2. Hard Rules & Design Decisions

### 2.1 Hard Rules
- **R-1 — Strict scope:** Only modify or create files listed in **§4 (File Map)**.
- **R-2 — Never commit, stage, or push:** Leave all edits unstaged for owner review.
- **R-3 — Logging via `GcLog` only.**
- **R-4 — Preserve existing tests (Rule 0 & Rule 15).**
- **R-5 — Revert test-dirtied fixtures:** `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/` after running engine tests.
- **R-6 — Build commands:** Always use `./gradlew`; never plain `assemble` or `globalsdkgradlew`.
- **R-7 — No `%` specifiers in game data.**
- **R-8 — Technical writing (ASD-STE100, no LaTeX, no raw HTML tags).**
- **R-9 — Game help is English-only.**
- **R-10 — Tests isolate save files under `build/testfiles`.**
- **R-11 — Check the running app on desktop (`./gradlew :composeApp:run`).**

### 2.2 Design Decisions

| ID | Decision | Rationale |
| :--- | :--- | :--- |
| **D-1** | **Reconnect all 24 disconnected components into 1 connected graph** using bidirectional corridor/lift links matching `AEGIS_QUEST_GUIDE.md` (linking `[13,14]` to Deck A junction, `[23..30]` to Deck B, `[36..45]` to Deck C, `[51..60]` to Deck D, `[66..75]` to Deck E, and linking F/G/H garrisons to Deck E/D/C docking bays or lifts). Preserve all room IDs `1..105` so existing saves restore cleanly via `initialPlacesM`. | Eliminates 100% of unreachable rooms while keeping save compatibility. Before finalizing links, run a BFS reachability check in Python confirming 105/105 rooms are reachable from every start place `[1,16,31,46,61,76,86,96]`. |
| **D-2** | **Break the circular lock on Room 102:** Move Object 12 (`a decryption disk`, `disk`) initial spawn location from Room `102` to Room `101` (`ML Logic Processing`) or `100` (outside the locked Mainframe Hub door). | Makes Room 102 unlockable without already being inside it! |
| **D-3** | **Add `In`/`Out` aliases on locked doors (Rooms 13, 56, 101)** and rewrite locked messages in Rooms 13, 56, 63, and 101 to neutral wording (`"You cannot go that way. The ... opens with the ...: carry ..., type open ..., then go ..."`). | Matches `D-2`/`D-10` from the Fun House fix plan. |
| **D-4** | **Prefix all 105 place names with `in the ` / `on the ` / `at the `** and clear Room 72's invalid `status = "0"` to `""`. | Fixes `"You are Command Bridge"` grammar and invalid status field. |
| **D-5** | **Fill blank `errorText` on Goals 3, 7, 8, and 9.** Keep existing goal IDs `1..10`. | Ensures players see helpful hints when prerequisites are missing. |
| **D-6** | **Add `"aegisquest", "aegisquestsingle"` to `GengameKotlin.sendCommand("about")`** (line 484): `"Space Station Aegis\nVersion 2.0\nSecure Aegis Prime Station!"`. | Fixes Aegis printing Lost Island's about text. |

---

## 3. Engine Facts & Gotchas (Commit `5821066`)

- `initialPlacesM` save-compatible exit restore merge is already live (`090d3e0`), so restoring an old Aegis save immediately gets all newly connected deck corridors while preserving unlocked blast doors.
- Exact CSV column counts: `Places` = `20`, `Objects` = `14`, `Goals` = `15`.
- Because `aegisquestobjects.csv` already has unique single-word nicknames and all `start` goal targets (Objects 37, 38, 39, 40) already have `Verbs = "start"` in the correct rooms, keep object IDs `1..52` unchanged.

---

## 4. File Map (Verified at Commit `5821066`)

| Path (relative to `~/valdetaro/FunHouse`) | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/composeResources/files/aegisquest.csv` | 9 | Add `Greeting,Welcome to Aegis Quest on Aegis Prime Station!,...`. |
| `../shared/common/src/commonMain/composeResources/files/aegisquestplaces.csv` | 106 | Reconnect all 24 components into 1 graph (**D-1**), add `In`/`Out` on locked doors (**D-3**), neutralize locked messages (**D-3**), clear Room 72 `status='0'`, add prepositions (**D-4**), fix direction mismatches in Rooms 13/23/95/105. |
| `../shared/common/src/commonMain/composeResources/files/aegisquestobjects.csv` | 53 | Move Object 12 (`disk`) from Room `102` to Room `101` or `100` (**D-2**). |
| `../shared/common/src/commonMain/composeResources/files/aegisquestgoals.csv` | 11 | Fill blank `errorText` on Goals 3, 7, 8, and 9 (**D-5**). |
| `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` | 2299 | Add `"aegisquest", "aegisquestsingle"` case to `sendCommand("about")` (**D-6**). |
| `../shared/common/src/commonMain/composeResources/files/aegisquest.md` | 89 | Fix `# Space Station Aegis` typo, remove raw `<tag>`s and false `i`/`?` aliases, write in ASD-STE100. |
| `../feature/funhouse-engine-kotlin/AEGIS_QUEST_GUIDE.md` | 115 | Update deck connection links, `disk` spawn location, and walkthroughs to match repaired CSVs. |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/AegisQuestGameTest.kt` | **New file** | Data consistency test (105/105 reachability from all 8 start places!), `about` test, locked door `in`/`out` test, and goal walkthrough tests. |
| `AEGIS_QUEST_GAME_FIX_PLAN.md` | **This file** | Living checklist, progress log, and bug tracker. |

---

## 5. Verification Spec (`AegisQuestGameTest.kt`)

1. `testAegisDataFilesAreConsistent`: 105 places, 52 objects, 10 goals, exact column counts (`20`/`14`/`15`), gapless `1..N`, **105/105 BFS reachability from every start place in `[1,16,31,46,61,76,86,96]`**, zero `%` chars, all dark places have `turnable && moveable` Object 33 (`flashlight`), every locked exit has a key outside the locked room!
2. `testAboutPrintsSpaceStationAegis`: verifies both `"aegisquest"` and `"aegisquestsingle"` print `"Space Station Aegis"` (not `"Lost Island"`).
3. `testRoom102IsUnlockableAndAccessible`: verifies `disk` is reachable without opening Room 102, `open door` unlocks Room 102, and `west`/`in` both work.
4. `testGoalStartWalkthroughs`: tests Goals 1, 5, 6, 10 end-to-end with zero parser errors.
5. `testRestoreInProgressSave`: restores a pre-fix `aegisquest_single.sav.json` and verifies newly reconnected exits work immediately.

---

## 6. Step-by-Step Execution Checklist

### Phase 0 — Baseline Verification
- [x] **Step 0.1:** Verify `git status --short`, `HEAD`, and line counts in **§4**.

### Phase 1 — Aegis Quest Data Fixes
- [x] **Step 1.1:** Update `aegisquest.csv` (`Greeting`).
- [x] **Step 1.2:** Update `aegisquestplaces.csv` to connect all 24 components (**D-1**), add `In`/`Out` + neutral locked messages (**D-3**), fix Room 72 status + prepositions (**D-4**), and verify 105/105 BFS reachability.
- [x] **Step 1.3:** Move Object 12 (`disk`) out of Room 102 in `aegisquestobjects.csv` (**D-2**).
- [x] **Step 1.4:** Fill blank `errorText` on Goals 3, 7, 8, and 9 in `aegisquestgoals.csv` (**D-5**).

### Phase 2 — Engine Fix
- [x] **Step 2.1:** Add `"aegisquest", "aegisquestsingle"` to `sendCommand("about")` in `GengameKotlin.kt` (**D-6**).

### Phase 3 — Help & Developer Guide
- [x] **Step 3.1:** Update `aegisquest.md` (ASD-STE100, no raw `<tag>`s, no LaTeX, English only).
- [x] **Step 3.2:** Update `AEGIS_QUEST_GUIDE.md` to match the connected map and walkthroughs.

### Phase 4 — Automated Tests
- [x] **Step 4.1:** Create `AegisQuestGameTest.kt` (**§5**).
- [ ] **Step 4.2:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun`, confirm 0 failures, and revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.

### Phase 5 — Multiplatform Compile & Hygiene
- [ ] **Step 5.1:** Compile all non-release targets and `:composeApp:assembleDebug`.
- [ ] **Step 5.2:** Run `:composeApp:desktopTest`.
- [ ] **Step 5.3:** Verify `git status --short` is clean of fixtures/transient files and nothing is staged. Update **Status** header and **§7**.

### Phase 6 — Manual Smoke Check & Owner Sign-Off
- [ ] **Step 6.1:** Owner smoke-checks Space Station Aegis on desktop (`./gradlew :composeApp:run`).
- [ ] **Step 6.2:** Owner reviews unstaged diff and commits when ready.

---

## 7. Change & Progress Log

| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living plan created in `AEGIS_QUEST_GAME_FIX_PLAN.md` from full audit at commit `5821066`. |
| **Rev 2** | 2026-12-19 | Antigravity | Executed Phases 1–4: updated `aegisquest.csv`, `aegisquestplaces.csv` (reconnected all 24 components + `71 E <-> W 72`, `In`/`Out` on locked doors, neutral messages, Room 72 status cleared, prepositions added), `aegisquestobjects.csv` (Object 12 `disk` moved 102->101), `aegisquestgoals.csv`, `GengameKotlin.kt` (`about`), `aegisquest.md`, `AEGIS_QUEST_GUIDE.md`, and created `AegisQuestGameTest.kt`. Gradle `desktopTest` pending (sandbox blocks `~/.gradle` lock). |

---

## 8. Bug & Issue Tracker

| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | 68–100 rooms are unreachable depending on spawn location; station is split into 24 isolated islands. | Missing corridor/lift connections between sub-sectors and Decks F/G/H. | Reconnect all 24 components into 1 graph (**D-1**). | `aegisquestplaces.csv` | Executed (pending Gradle) 1.2) |
| **BUG-002** | Plan Audit | Room 102 (`ML Mainframe Hub`) can never be unlocked. | Object 12 (`decryption disk`, `Place to drop/open = 102`) spawns **inside Room 102**. | Move Object 12 spawn to Room 101 or 100 (**D-2**). | `aegisquestobjects.csv` | Executed (pending Gradle) 1.3) |
| **BUG-003** | Plan Audit | Locked doors in Rooms 13, 56, 101 lack `In`/`Out`; messages in Rooms 56, 63, 101 say *"door ... is locked"* even on walls/after unlock. | Only cardinal direction populated; static locked wording. | Add `In`/`Out` and neutral messages (**D-3**). | `aegisquestplaces.csv` | Executed (pending Gradle) 1.2) |
| **BUG-004** | Plan Audit | All 105 rooms print `"You are Command Bridge"` without prepositions. | Place names omit `in the`/`on the`/`at the`. | Add prepositions (**D-4**). | `aegisquestplaces.csv` | Executed (pending Gradle) 1.2) |
| **BUG-005** | Plan Audit | Room 72 has invalid `status = "0"`. | Stray numeric `0` in `Status` column. | Clear to `""` (**D-4**). | `aegisquestplaces.csv` | Executed (pending Gradle) 1.2) |
| **BUG-006** | Plan Audit | Descriptions in Rooms 13, 23, 95, 105 mention exits (`north`/`west`/`south`/`north`) whose exit column is `0`. | Disconnected/missing exits matching **BUG-001**. | Reconcile exits with descriptions when reconnecting (**D-1**). | `aegisquestplaces.csv` | Executed (pending Gradle) 1.2) |
| **BUG-007** | Plan Audit | Goals 3, 7, 8, 9 have blank `errorText`; mixed `start` vs `get`/`drop` goal types isolate goals per player. | Missing CSV values and `checkGoal()` type isolation. | Fill blank `errorText` (**D-5**); document mixed-type behavior. | `aegisquestgoals.csv` | Executed (pending Gradle) 1.4) |
| **BUG-008** | Plan Audit | `about` in Aegis Quest prints `"Lost Island Adventure…"`. | `GengameKotlin.sendCommand("about")` lacks `"aegisquest", "aegisquestsingle"`. | Add case to `when (gameNickName)` (**D-6**). | `GengameKotlin.kt` | Executed (pending Gradle) 2.1) |
| **BUG-009** | Plan Audit | `aegisquest.md` has `"# Space StationAegis"`, raw `<tag>`s, and false `i`/`?` aliases. | Legacy template text. | Clean up in ASD-STE100. | `aegisquest.md` | Executed (pending Gradle) 3.1) |
| **BUG-010** | Plan Audit | No automated test coverage for Space Station Aegis. | Missing `AegisQuestGameTest.kt`. | Create `AegisQuestGameTest.kt` (**§5**). | `AegisQuestGameTest.kt` | Executed (pending Gradle) 4.1) |
