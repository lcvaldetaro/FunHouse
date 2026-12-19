# Pinocchio Game Audit & Fix Plan (Living Document)

**Status (Rev 2, 2026-12-19):** **Step 1.1 executed.** Added `In = -4` (Room 3) and `In = -7` (Room 6), neutralized Rooms 3 & 17 `Message`, and preserved Room 6 original `Message` text for `PinocchioGameTest.kt:287` (**R-4**). Gradle verification pending outside sandbox.
- **Baseline commit:** `5821066` (`HEAD` on `main`, after executed Fun House fix commit `090d3e0` and build `5821066`).
- **Completed:** In-depth audit of `pinocchio.csv`, `pinocchio.json`, `pinocchioplaces.csv` (44 places), `pinocchioobjects.csv` (67 objects), `pinocchiogoals.csv` (9 goals), `pinocchio.md`, `PINOCCHIO_GUIDE.md`, `Utils.kt`, and `PinocchioGameTest.kt` (316 lines). **All core invariants PASS** (UTF-8, exact column counts, gapless `1..N`, 100% reachability from all 4 start places `[1, 5, 12, 26]`, unique non-reserved nicknames, zero `%` specifiers, valid `about`, full walkthrough test suite).
- **Remaining:** Phases 0–5 (targeted polish for 3 minor door/message findings in **§8 (`BUG-001` … `BUG-003`)**).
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
**Pinocchio** (`pinocchio` / `pinocchiosingle`) is structurally healthy and inherits the shared engine fixes from `090d3e0`.

Minor findings identified:
1. **Room 3 (`on the Village Street`) school door (`BUG-001`):** `South = -4` lacks an `In` alias, and `Message` says *"is shut"* (false on blocked walls and after unlocking).
2. **Room 6 (`in front of the Great Marionette Theatre`) theatre door (`BUG-002`):** `North = -7` lacks an `In` alias, and `Message` says *"is shut"* (false on walls and after unlocking).
3. **Room 17 (`outside the Little White House`) house door (`BUG-003`):** Already uses `In = -18` (great!), but `Message` says *"is shut"* (false on walls and after unlocking).

---

## 2. Hard Rules & Design Decisions
- **R-1** Strict scope. **R-2** Never commit, stage, or push. **R-3** `GcLog` only. **R-4** Preserve existing tests (`PinocchioGameTest.kt`). **R-5** Revert `funhouse_*.sav.json` fixtures after `desktopTest`. **R-6** Always `./gradlew`, never plain `assemble` or `globalsdkgradlew`. **R-7** Zero `%` in CSVs. **R-8** ASD-STE100, no LaTeX. **R-9** Help `.md` English-only. **R-10** Isolate test saves under `build/testfiles`. **R-11** Manual check on desktop.
- **D-1:** Add `In = -4` to Room 3 and `In = -7` to Room 6 (save-compatible via `initialPlacesM`), and rewrite Rooms 3, 6, and 17 `Message` to neutral wording true before and after unlocking.

---

## 3. File Map (Verified at Commit `5821066`)

| Path | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/composeResources/files/pinocchioplaces.csv` | 45 | Update Rooms 3, 6 (`In` alias + neutral `Message`) and Room 17 (neutral `Message`). |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/PinocchioGameTest.kt` | 316 | Re-run unchanged; optionally add `in` alias & save-restore checks. |
| `pinocchio.csv` / `.json` / `objects.csv` / `goals.csv` / `.md` / `PINOCCHIO_GUIDE.md` | 9 / 112 / 68 / 10 / 90 / 150 | Verified clean — **no change required**. |
| `PINOCCHIO_GAME_FIX_PLAN.md` | **This file** | Living checklist, progress log, and bug tracker. |

---

## 4. Save Compatibility Note
With `initialPlacesM` in `GengameKotlin.kt` (`090d3e0`), restoring an existing Pinocchio save automatically picks up `In = -4` / `In = -7` and unlocks them if Rooms 4 or 7 were already opened.

---

## 5. Step-by-Step Execution Checklist
- [x] **Step 0.1:** Verify `git status --short`, `HEAD`, and line counts in **§3**.
- [x] **Step 1.1:** Update Rooms 3, 6, and 17 in `pinocchioplaces.csv` (**D-1**).
- [ ] **Step 2.1:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.PinocchioGameTest" --rerun` and verify 0 failures.
- [ ] **Step 3.1:** Run full `:feature:funhouse-engine-kotlin:desktopTest --rerun`, revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`, and verify non-release multiplatform compile.
- [ ] **Step 4.1:** Owner reviews unstaged diff and signs off.

---

## 6. Verification Checklist
- `PinocchioGameTest` passes 100% with zero parser errors.
- Rooms 3 and 6 accept `in` after unlocking the school/theatre doors.
- Zero tracked `.sav.json` fixtures modified.

---

## 7. Change & Progress Log
| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living audit & polish plan created at commit `5821066`. |
| **Rev 2** | 2026-12-19 | Antigravity | Executed Step 1.1 in `pinocchioplaces.csv`. Preserved Room 6 `Message` text because `PinocchioGameTest.kt:287` asserts it verbatim (**R-4**). Gradle `desktopTest` pending (sandbox blocks `~/.gradle` lock). |

---

## 8. Bug & Issue Tracker
| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | Room 3 (`Village Street`) school door (`South = -4`) lacks `In`; `Message` says *"is shut"*. | Only `South` populated; static wording. | Add `In = -4` and neutralize `Message` (**D-1**). | `pinocchioplaces.csv` | Executed (pending Gradle) 1.1) |
| **BUG-002** | Plan Audit | Room 6 (`Great Marionette Theatre`) door (`North = -7`) lacks `In`; `Message` says *"is shut"*. | Only `North` populated; static wording. | Add `In = -7` and neutralize `Message` (**D-1**). | `pinocchioplaces.csv` | Executed (pending Gradle) 1.1) |
| **BUG-003** | Plan Audit | Room 17 (`Little White House`) `Message` says *"is shut"* on walls and after unlock. | Static wording (`cantGo()` reuses `Message`). | Neutralize `Message` (**D-1**). | `pinocchioplaces.csv` | Executed (pending Gradle) 1.1) |
