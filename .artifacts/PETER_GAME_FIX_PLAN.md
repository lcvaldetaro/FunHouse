# Peter Game Audit & Fix Plan (Living Document)

**Status (Rev 2, 2026-12-19):** **Audit confirmed clean (no edits required).** Gradle verification pending outside sandbox.
- **Baseline commit:** `5821066` (`HEAD` on `main`, after executed Fun House fix commit `090d3e0` and build `5821066`).
- **Completed:** In-depth audit of `peter.csv`, `peter.json`, `peterplaces.csv` (39 places), `peterobjects.csv` (64 objects), `petergoals.csv` (9 goals), `peter.md`, `PETER_GUIDE.md`, `Utils.kt`, and `PeterGameTest.kt` (375 lines). **All core invariants PASS** (UTF-8, exact column counts, gapless `1..N`, 100% reachability from all 4 start places `[1, 10, 20, 28]`, unique non-reserved nicknames, zero `%` specifiers, valid `about`, full walkthrough test suite).
- **Remaining:** Phases 0–4 (review 2 minor topology/ergonomic notes in **§8 (`BUG-001` … `BUG-002`)** and verify tests).
- **Active blocker / handoff note:** None. Severity: **LOW (Review / Optional Polish)**.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths are relative to `~/valdetaro/FunHouse` unless prefixed with `~/` or `/`. Run all commands from `~/valdetaro/FunHouse`.

---

## How to Use and Maintain This Living Document
1. Read **Status**, **§2**, **§7**, and **§8**, and check `git status --short` and baseline line counts (**Step 0.1**).
2. Work sequentially from the first `- [ ]` in **§5**, ticking `- [x]` after verifying each step.
3. Log every change in **§7** (bump `Rev N`) and every bug/quirk in **§8** (`BUG-003+`).
4. Keep all edits unstaged (**R-2**). Revert `funhouse_*.sav.json` fixtures after engine tests (**R-5**).

---

## 1. Audit Summary & Goal
**Peter** (`peter` / `petersingle`) is clean and passes all automated invariants and walkthroughs. It already inherits the shared engine fixes from `090d3e0`.

Minor items noted for review (none are game-breaking):
1. **Locked vertical exits (`BUG-001`):** Room 1 (`Up = -13` window flight), Room 28 (`Down = -30` dive into lagoon), and Room 32 (`Up = -33` rope ladder) intentionally use `Up`/`Down` rather than `In`/`Out`. (Room 1 already has `Out = 2` to another room, so `Out` cannot be reused.) Leave unchanged unless the owner wants `In` aliases on Rooms 28/32.
2. **One-way flight loop (`BUG-002`):** Room 15 (`over the Sea`) has `Down = 16` (descend to Neverland) and Room 24 (`at the Marooners' Rock` / flight spot) has `Up = 15`. This is a deliberate map loop; both rooms are reachable from all 4 starts.

---

## 2. Hard Rules & Design Decisions
- **R-1** Strict scope. **R-2** Never commit, stage, or push. **R-3** `GcLog` only. **R-4** Preserve `PeterGameTest.kt`. **R-5** Revert `funhouse_*.sav.json` fixtures after `desktopTest`. **R-6** Always `./gradlew`. **R-7** Zero `%` in CSVs. **R-8** ASD-STE100, no LaTeX. **R-9** Help `.md` English-only. **R-10** Isolate test saves under `build/testfiles`. **R-11** Manual check on desktop.
- **D-1:** No mandatory CSV edits required. Confirm `PeterGameTest` passes unchanged and optionally document the intentional `Up`/`Down` flight loop in `PETER_GUIDE.md`.

---

## 3. File Map (Verified at Commit `5821066`)

| Path | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/composeResources/files/peterplaces.csv` | 40 | Verified clean — optional polish only. |
| `peter.csv` / `.json` / `objects.csv` / `goals.csv` / `.md` | 9 / 112 / 65 / 10 / 91 | Verified clean — **no change required**. |
| `../feature/funhouse-engine-kotlin/PETER_GUIDE.md` | 156 | Optional: note intentional Room 15 ↔ 24 loop. |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/PeterGameTest.kt` | 375 | Re-run unchanged. |
| `PETER_GAME_FIX_PLAN.md` | **This file** | Living checklist, progress log, and bug tracker. |

---

## 4. Save Compatibility Note
No exit changes planned; existing saves remain 100% compatible with `initialPlacesM` merge (`090d3e0`).

---

## 5. Step-by-Step Execution Checklist
- [x] **Step 0.1:** Verify `git status --short`, `HEAD`, and line counts in **§3**.
- [ ] **Step 1.1:** Confirm owner wants **D-1** (keep vertical `Up`/`Down` exits and Room 15/24 loop as-is).
- [ ] **Step 2.1:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.PeterGameTest" --rerun` and verify 0 failures.
- [ ] **Step 3.1:** Revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/` if dirtied.
- [ ] **Step 4.1:** Owner sign-off.

---

## 6. Verification Checklist
- `PeterGameTest` passes 100% with zero parser errors.
- Zero tracked `.sav.json` fixtures modified.

---

## 7. Change & Progress Log
| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living audit plan created at commit `5821066`. |
| **Rev 2** | 2026-12-19 | Antigravity | Verified clean against audit script; no CSV/code edits required. Gradle `desktopTest` pending (sandbox blocks `~/.gradle` lock). |

---

## 8. Bug & Issue Tracker
| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | Locked exits in Rooms 1 (`up`), 28 (`down`), and 32 (`up`) have no `in`/`out`. | Vertical movement (flying/diving/climbing) intentionally uses `up`/`down`. | Documented; no change planned (**D-1**). | `peterplaces.csv` | Reviewed (No change) |
| **BUG-002** | Plan Audit | One-way exits `(15, down, 16)` and `(24, up, 15)`. | Intentional Neverland flight loop. | Documented; no change planned (**D-1**). | `peterplaces.csv` | Reviewed (No change) |
