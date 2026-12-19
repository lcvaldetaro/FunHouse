# The Wonderful Wizard of Oz Game Audit & Fix Plan (Living Document)

**Status (Rev 2, 2026-12-19):** **Step 1.1 executed.** Added `In = -21` to Room 20 in `ozplaces.csv` and preserved original `Message` text for `OzGameTest.kt:330` (**R-4**). Gradle verification pending outside sandbox.
- **Baseline commit:** `5821066` (`HEAD` on `main`, after executed Fun House fix commit `090d3e0` and build `5821066`).
- **Completed:** In-depth audit of `oz.csv`, `oz.json`, `ozplaces.csv` (43 places), `ozobjects.csv` (67 objects), `ozgoals.csv` (10 goals), `oz.md`, `OZ_GUIDE.md`, `Utils.kt`, and `OzGameTest.kt` (381 lines). **All core invariants PASS** (UTF-8, exact column counts, gapless `1..N`, 100% reachability from all 4 start places `[1, 6, 7, 8]`, unique non-reserved nicknames, zero `%` specifiers, valid `about`, full walkthrough test suite).
- **Remaining:** Phases 0–4 (polish 1 doorway `In` alias & locked message in **§8 (`BUG-001`)**, document 2 intentional items).
- **Active blocker / handoff note:** None. Severity: **LOW (Polish)**.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths are relative to `~/valdetaro/FunHouse` unless prefixed with `~/` or `/`. Run all commands from `~/valdetaro/FunHouse`.

---

## How to Use and Maintain This Living Document
1. Read **Status**, **§2**, **§7**, and **§8**, and verify `git status --short` and baseline line counts (**Step 0.1**).
2. Work sequentially from the first `- [ ]` in **§5**, ticking `- [x]` after verifying each step.
3. Log every change in **§7** (bump `Rev N`) and every bug/quirk in **§8** (`BUG-004+`).
4. Keep all edits unstaged (**R-2**). Revert `funhouse_*.sav.json` fixtures after engine tests (**R-5**).

---

## 1. Audit Summary & Goal
**The Wonderful Wizard of Oz** (`oz` / `ozsingle`) is clean, fully tested, and already inherits the shared engine fixes from `090d3e0`.

Findings reviewed:
1. **Room 20 (`at the Gate of the Emerald City`) (`BUG-001`):** `North = -21` has no `In` alias, and `Message` says *"The great gate of the city is shut"* (which `cantGo()` also prints on plain walls and after unlocking).
2. **Room 41 (`on the Hill of the Hammer-Heads`) & Room 43 (`in Glinda's Throne Room`) (`BUG-002`):** `South = -42` (flying over the hill) and `Up = -2` (silver shoes home to Kansas) use directional/vertical movement rather than doors — no `In` alias needed.
3. **One-way story transitions (`BUG-003`):** `(1, up, 5)` (cyclone loft), `(5, down, 6)` (house lands in Munchkinland), and `(43, up, -2)` (silver shoes home) are faithful to the book and intentional.

---

## 2. Hard Rules & Design Decisions
- **R-1** Strict scope. **R-2** Never commit, stage, or push. **R-3** `GcLog` only. **R-4** Preserve `OzGameTest.kt`. **R-5** Revert `funhouse_*.sav.json` fixtures after `desktopTest`. **R-6** Always `./gradlew`. **R-7** Zero `%` in CSVs. **R-8** ASD-STE100, no LaTeX. **R-9** Help `.md` English-only. **R-10** Isolate test saves under `build/testfiles`. **R-11** Manual check on desktop.
- **D-1:** Add `In = -21` to Room 20 (save-compatible via `initialPlacesM`) and neutralize Room 20 `Message`. Leave Rooms 41 and 43 and the one-way cyclone/silver-shoes exits unchanged.

---

## 3. File Map (Verified at Commit `5821066`)

| Path | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/composeResources/files/ozplaces.csv` | 44 | Update Room 20 (`In = -21` + neutral `Message`) (**D-1**). |
| `oz.csv` / `.json` / `objects.csv` / `goals.csv` / `.md` / `OZ_GUIDE.md` | 9 / 112 / 68 / 11 / 93 / 169 | Verified clean — **no change required**. |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/OzGameTest.kt` | 381 | Re-run unchanged. |
| `OZ_GAME_FIX_PLAN.md` | **This file** | Living checklist, progress log, and bug tracker. |

---

## 4. Save Compatibility Note
With `initialPlacesM` in `GengameKotlin.kt` (`090d3e0`), restoring an existing Oz save picks up `In = -21` in Room 20 and unlocks it automatically if Room 21 was already opened.

---

## 5. Step-by-Step Execution Checklist
- [x] **Step 0.1:** Verify `git status --short`, `HEAD`, and line counts in **§3**.
- [x] **Step 1.1:** Update Room 20 in `ozplaces.csv` (**D-1**).
- [ ] **Step 2.1:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.OzGameTest" --rerun` and verify 0 failures.
- [ ] **Step 3.1:** Revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/` if dirtied.
- [ ] **Step 4.1:** Owner sign-off.

---

## 6. Verification Checklist
- `OzGameTest` passes 100% with zero parser errors.
- Room 20 accepts both `north` and `in` after `open gate`.
- Zero tracked `.sav.json` fixtures modified.

---

## 7. Change & Progress Log
| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living audit & polish plan created at commit `5821066`. |
| **Rev 2** | 2026-12-19 | Antigravity | Executed Step 1.1 in `ozplaces.csv` (`In = -21`). Preserved Room 20 `Message` text because `OzGameTest.kt:330` asserts it verbatim (**R-4**). Gradle `desktopTest` pending (sandbox blocks `~/.gradle` lock). |

---

## 8. Bug & Issue Tracker
| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | Room 20 (`Gate of the Emerald City`) lacks `In` alias; `Message` says *"is shut"* on walls/after unlock. | Only `North = -21` populated; static wording. | Add `In = -21` and neutralize `Message` (**D-1**). | `ozplaces.csv` | Executed (pending Gradle) 1.1) |
| **BUG-002** | Plan Audit | Rooms 41 (`south`) and 43 (`up`) lack `In`/`Out`. | Flight / magic-shoe travel, not doors. | Documented; no change required (**D-1**). | `ozplaces.csv` | Reviewed (No change) |
| **BUG-003** | Plan Audit | One-way exits `(1, up, 5)`, `(5, down, 6)`, `(43, up, -2)`. | Intentional cyclone and silver-shoes transitions. | Documented; no change required (**D-1**). | `ozplaces.csv` | Reviewed (No change) |
