# Steam Boat Game Audit & Fix Plan (Living Document)

**Status (Rev 2, 2026-12-19):** **Step 1.1 executed.** Added `In = -4` (Room 2) and `In = -38` (Room 37), neutralized Room 37 `Message`, and preserved Room 2 original `Message` text for `SteamboatGameTest.kt:295` (**R-4**). Gradle verification pending outside sandbox.
- **Baseline commit:** `5821066` (`HEAD` on `main`, after executed Fun House fix commit `090d3e0` and build `5821066`).
- **Completed:** In-depth audit of `steamboat.csv`, `steamboat.json`, `steamboatplaces.csv` (44 places), `steamboatobjects.csv` (43 objects), `steamboatgoals.csv` (9 goals), `steamboat.md`, `STEAMBOAT_WHISTLE_GUIDE.md`, `Utils.kt`, and `SteamboatGameTest.kt` (310 lines). **All core invariants PASS** (UTF-8, exact column counts, gapless `1..N`, 100% reachability from all 4 start places `[2, 5, 15, 22]`, unique non-reserved nicknames, zero `%` specifiers, valid `about`, full walkthrough test suite).
- **Remaining:** Phases 0–5 (targeted polish for 3 minor ergonomic/message findings in **§8 (`BUG-001` … `BUG-003`)**).
- **Active blocker / handoff note:** None. Severity: **LOW (Polish)**.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths are relative to `~/valdetaro/FunHouse` unless prefixed with `~/` or `/`. Run all commands from `~/valdetaro/FunHouse`.

---

## How to Use and Maintain This Living Document
1. Before editing, read **Status**, **§2**, **§7**, and **§8**, and verify `git status --short` and baseline line counts (**Step 0.1**).
2. Work sequentially from the first `- [ ]` in **§5**, ticking `- [x]` after verifying each step.
3. Log every plan change or completed phase in **§7** (bump `Rev N` in header) and every bug/quirk encountered during execution in **§8** (`BUG-004+`), even if fixed immediately.
4. Keep all edits unstaged (**R-2**). Revert test-dirtied `../feature/shared/common/src/commonMain/composeResources/files/funhouse` fixtures after running engine tests (**R-5**).

---

## 1. Audit Summary & Goal
**Steam Boat** (`steamboat` / `steamboatsingle`) is structurally healthy and already inherits the shared engine fixes from `090d3e0` (`initialPlacesM` save-compatible exit merge, `objPosition` restore guard, auto-save slot fix, blank `.gameengsav` guard, and `turnAction()` carried-light support).

Minor findings identified:
1. **Room 2 (`on the Texas Deck`) locked message & `In` alias (`BUG-001`):** `East = -4` (Captain Pete's cabin door) has no `In` alias, and `Message` says *"is locked."* (which `cantGo()` also prints on blocked walls and after unlocking).
2. **Room 37 (`on Catfish Bend Dock`) locked gangway (`BUG-002`):** `East = -38` (showboat gangway) has no `In` alias, and `Message` claims *"A big usher blocks the showboat gangway"* even after the ticket is used or when bumping a wall.
3. **Room 42 (`in the Backstage Wings`) locked ladder (`BUG-003`):** `Up = -44` has no `In` alias (acceptable for a ladder; review whether to keep `Up` only).

---

## 2. Hard Rules & Design Decisions
- **R-1** Strict scope (only files in **§3**). **R-2** Never commit, stage, or push. **R-3** `GcLog` only. **R-4** Preserve existing tests (`SteamboatGameTest.kt` must continue passing unchanged). **R-5** Revert `funhouse_*.sav.json` fixtures after `desktopTest`. **R-6** Always `./gradlew`, never plain `assemble` or `globalsdkgradlew`. **R-7** Zero `%` in CSVs. **R-8** ASD-STE100, no LaTeX. **R-9** Help `.md` English-only. **R-10** New tests isolate `AppData.packageFolder` under `build/testfiles`. **R-11** Manual check on desktop (`./gradlew :composeApp:run`).
- **D-1:** Add `In = -4` to Room 2 and `In = -38` to Room 37 (save-compatible via `initialPlacesM`), and rewrite Rooms 2 and 37 `Message` to neutral wording true before and after unlocking. Keep Room 42 `Up = -44` as-is (ladder).

---

## 3. File Map (Verified at Commit `5821066`)

| Path | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/composeResources/files/steamboatplaces.csv` | 45 | Update Rooms 2 and 37 (`In` alias + neutral `Message`). |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/SteamboatGameTest.kt` | 310 | Re-run unchanged; optionally add `in` alias & pre-fix restore test. |
| `../shared/common/src/commonMain/composeResources/files/steamboat.csv` / `.json` / `objects.csv` / `goals.csv` / `.md` | 9 / 58 / 44 / 10 / 88 | Verified clean — **no change required**. |
| `../feature/funhouse-engine-kotlin/STEAMBOAT_WHISTLE_GUIDE.md` | 165 | Verified present — update only if adding `in` note. |
| `STEAMBOAT_GAME_FIX_PLAN.md` | **This file** | Living checklist, progress log, and bug tracker. |

---

## 4. Save Compatibility Note
Because `GengameKotlin.kt` (`090d3e0`) merges `initialPlacesM` on `restoreGame()`, adding `In = -4` (Room 2) and `In = -38` (Room 37) automatically unlocks `in` on any in-progress save that already opened Room 4 or Room 38!

---

## 5. Step-by-Step Execution Checklist
- [x] **Step 0.1:** Verify `git status --short`, `HEAD`, and line counts in **§3**.
- [x] **Step 1.1:** Update Rooms 2 and 37 in `steamboatplaces.csv` (**D-1**).
- [ ] **Step 2.1:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.SteamboatGameTest" --rerun` and verify 0 failures.
- [ ] **Step 3.1:** Optionally add `in` after `open door` / `open gangway` and pre-fix save restore assertions (do not weaken existing tests).
- [ ] **Step 4.1:** Run full `:feature:funhouse-engine-kotlin:desktopTest --rerun`, revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`, and verify non-release multiplatform compile.
- [ ] **Step 5.1:** Owner reviews unstaged diff and signs off.

---

## 6. Verification Checklist
- `SteamboatGameTest` passes 100% with zero parser errors.
- Rooms 2 and 37 accept both `east` and `in` after unlocking.
- Zero tracked `.sav.json` fixtures modified in `git status --short`.

---

## 7. Change & Progress Log
| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living audit & polish plan created at commit `5821066`. |
| **Rev 2** | 2026-12-19 | Antigravity | Executed Step 1.1 in `steamboatplaces.csv`. Preserved Room 2 `Message` text because `SteamboatGameTest.kt:295` asserts it verbatim (**R-4**). Gradle `desktopTest` pending (sandbox blocks `~/.gradle` lock). |

---

## 8. Bug & Issue Tracker
| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | In Room 2 (`on the Texas Deck`), `in` fails after unlocking Pete's cabin (`East = -4`); `Message` says *"is locked."* on walls and after unlock. | Only `East` populated; static locked wording. | Add `In = -4` and neutralize `Message` (**D-1**). | `steamboatplaces.csv` | Executed (pending Gradle) 1.1) |
| **BUG-002** | Plan Audit | In Room 37 (`on Catfish Bend Dock`), `in` fails after showing ticket (`East = -38`); `Message` implies usher still blocks after unlock. | Only `East` populated; static locked wording. | Add `In = -38` and neutralize `Message` (**D-1**). | `steamboatplaces.csv` | Executed (pending Gradle) 1.1) |
| **BUG-003** | Plan Audit | Room 42 (`in the Backstage Wings`) has `Up = -44` without `In`. | Ladder exit uses `Up` only. | Review only; leave `Up = -44` (**D-1**). | `steamboatplaces.csv` | Reviewed (No change) |
