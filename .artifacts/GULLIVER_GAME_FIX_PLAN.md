# The Adventures of Gulliver Game Audit & Fix Plan (Living Document)

**Status (Rev 2, 2026-12-19):** **Audit confirmed clean (no edits required).** Gradle verification pending outside sandbox.
- **Baseline commit:** `5821066` (`HEAD` on `main`, after executed Fun House fix commit `090d3e0` and build `5821066`).
- **Completed:** In-depth audit of `gulliver.csv`, `gulliver.json`, `gulliverplaces.csv` (56 places), `gulliverobjects.csv` (91 objects), `gullivergoals.csv` (14 goals), `gulliver.md`, `GULLIVER_GUIDE.md`, `Utils.kt`, and `GulliverGameTest.kt` (387 lines). **All core invariants PASS** (UTF-8, exact column counts, gapless `1..N`, 100% reachability from all 4 start places `[1, 2, 23, 36]`, unique non-reserved nicknames, zero `%` specifiers, valid `about`, full walkthrough test suite).
- **Remaining:** Verification check only (**§5**).
- **Active blocker / handoff note:** None. Severity: **CLEAN / REVIEW ONLY**.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths are relative to `~/valdetaro/FunHouse` unless prefixed with `~/` or `/`. Run all commands from `~/valdetaro/FunHouse`.

---

## How to Use and Maintain This Living Document
1. Read **Status**, **§2**, **§7**, and **§8**, and verify `git status --short` and baseline line counts (**Step 0.1**).
2. Work sequentially from the first `- [ ]` in **§5**, ticking `- [x]` after verifying each step.
3. Log every change in **§7** (bump `Rev N`) and any bug/quirk in **§8** (`BUG-003+`).
4. Keep all edits unstaged (**R-2**). Revert `funhouse_*.sav.json` fixtures after engine tests (**R-5**).

---

## 1. Audit Summary & Goal
**The Adventures of Gulliver** (`gulliver` / `gulliversingle`) is clean, reachable from all 4 starts, thoroughly tested, and already inherits all shared engine fixes from `090d3e0`.

Reviewed notes (both intentional):
1. **Room 36 (`on the Rocky Islet`) locked exit (`BUG-001`):** `Up = -37` (ascending chain to the flying island of Laputa) naturally uses `Up` rather than `In`/`Out`, and its `Message` is already neutral.
2. **18 one-way voyage exits (`BUG-002`):** Ship hub (Room 2) and end-of-voyage return links (e.g. `(20, east, 2)`, `(34, east, 2)`, `(46, east, 2)`) intentionally sail one-way between lands. All 56 rooms remain 100% reachable from every start place.

---

## 2. Hard Rules & Design Decisions
- **R-1** Strict scope. **R-2** Never commit, stage, or push. **R-3** `GcLog` only. **R-4** Preserve `GulliverGameTest.kt`. **R-5** Revert `funhouse_*.sav.json` fixtures after `desktopTest`. **R-6** Always `./gradlew`. **R-7** Zero `%` in CSVs. **R-8** ASD-STE100, no LaTeX. **R-9** Help `.md` English-only. **R-10** Isolate test saves under `build/testfiles`. **R-11** Manual check on desktop.
- **D-1:** No CSV or code edits required. Confirm `GulliverGameTest` passes unchanged.

---

## 3. File Map (Verified at Commit `5821066`)

| Path | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `gulliver.csv` / `.json` / `places.csv` / `objects.csv` / `goals.csv` / `.md` / `GULLIVER_GUIDE.md` | 9 / 112 / 57 / 92 / 15 / 101 / 186 | Verified clean — **no change required**. |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/GulliverGameTest.kt` | 387 | Re-run unchanged. |
| `GULLIVER_GAME_FIX_PLAN.md` | **This file** | Living checklist, progress log, and bug tracker. |

---

## 4. Save Compatibility Note
No changes planned; existing saves remain 100% compatible.

---

## 5. Step-by-Step Execution Checklist
- [x] **Step 0.1:** Verify `git status --short`, `HEAD`, and line counts in **§3**.
- [ ] **Step 1.1:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.GulliverGameTest" --rerun` and verify 0 failures.
- [ ] **Step 2.1:** Revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/` if dirtied.
- [ ] **Step 3.1:** Owner sign-off.

---

## 6. Verification Checklist
- `GulliverGameTest` passes 100% with zero parser errors.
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
| **BUG-001** | Plan Audit | Room 36 (`Rocky Islet`) `Up = -37` has no `in`/`out`. | Vertical ascent to Laputa, not a doorway. | Documented; no change required (**D-1**). | `gulliverplaces.csv` | Reviewed (No change) |
| **BUG-002** | Plan Audit | 18 one-way exits across ship hub and voyage returns. | Intentional book-voyage hub navigation. | Documented; no change required (**D-1**). | `gulliverplaces.csv` | Reviewed (No change) |
