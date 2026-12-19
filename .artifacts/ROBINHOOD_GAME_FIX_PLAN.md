# Robin Hood Game Audit & Fix Plan (Living Document)

**Status (Rev 2, 2026-12-19):** **Step 1.1 executed.** Neutralized Room 24 `Message` in `robinhoodplaces.csv`. Gradle verification pending outside sandbox.
- **Baseline commit:** `5821066` (`HEAD` on `main`, after executed Fun House fix commit `090d3e0` and build `5821066`).
- **Completed:** In-depth audit of `robinhood.csv`, `robinhood.json`, `robinhoodplaces.csv` (40 places), `robinhoodobjects.csv` (73 objects), `robinhoodgoals.csv` (9 goals), `robinhood.md`, `ROBIN_HOOD_GUIDE.md`, `Utils.kt`, and `RobinHoodGameTest.kt` (328 lines). **All core invariants PASS** (UTF-8, exact column counts, gapless `1..N`, 100% reachability from all 4 start places `[1, 14, 21, 28]`, zero one-way exits, unique non-reserved nicknames, zero `%` specifiers, valid `about`, full walkthrough test suite).
- **Remaining:** Phases 0–4 (polish 1 message finding in **§8 (`BUG-001`)** and verify tests).
- **Active blocker / handoff note:** None. Severity: **LOW (Polish)**.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths are relative to `~/valdetaro/FunHouse` unless prefixed with `~/` or `/`. Run all commands from `~/valdetaro/FunHouse`.

---

## How to Use and Maintain This Living Document
1. Read **Status**, **§2**, **§7**, and **§8**, and verify `git status --short` and baseline line counts (**Step 0.1**).
2. Work sequentially from the first `- [ ]` in **§5**, ticking `- [x]` after verifying each step.
3. Log every change in **§7** (bump `Rev N`) and every bug/quirk in **§8** (`BUG-002+`).
4. Keep all edits unstaged (**R-2**). Revert `funhouse_*.sav.json` fixtures after engine tests (**R-5**).

---

## 1. Audit Summary & Goal
**Robin Hood: Outlaws of Sherwood** (`robinhood` / `robinhoodsingle`) is structurally clean and inherits all shared engine fixes from `090d3e0`.

Single minor finding identified:
1. **Room 24 (`in the Castle Yard`) locked message (`BUG-001`):** `Message` reads `"The guards cross their spears. 'Only invited guests go into the Sheriff's hall,' they say. 'And the gaol is locked. The jailer has the keys.'"` — it lacks a `"You can't go that way."` prefix and says *"is locked"* even on plain blocked walls or after the gaol/hall are unlocked. (`In = -25` is already present; `Down = -26` is the gaol cellar, which correctly uses `Down`.)

---

## 2. Hard Rules & Design Decisions
- **R-1** Strict scope. **R-2** Never commit, stage, or push. **R-3** `GcLog` only. **R-4** Preserve `RobinHoodGameTest.kt`. **R-5** Revert `funhouse_*.sav.json` fixtures after `desktopTest`. **R-6** Always `./gradlew`. **R-7** Zero `%` in CSVs. **R-8** ASD-STE100, no LaTeX. **R-9** Help `.md` English-only. **R-10** Isolate test saves under `build/testfiles`. **R-11** Manual check on desktop.
- **D-1:** Neutralize Room 24 `Message` to start with `"You can't go that way."` and state how each doorway opens rather than claiming *"is locked"*.

---

## 3. File Map (Verified at Commit `5821066`)

| Path | Baseline Lines | Planned Change |
| :--- | :---: | :--- |
| `../shared/common/src/commonMain/composeResources/files/robinhoodplaces.csv` | 41 | Neutralize Room 24 `Message` (**D-1**). |
| `robinhood.csv` / `.json` / `objects.csv` / `goals.csv` / `.md` / `ROBIN_HOOD_GUIDE.md` | 9 / 112 / 74 / 10 / 88 / 142 | Verified clean — **no change required**. |
| `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/RobinHoodGameTest.kt` | 328 | Re-run unchanged. |
| `ROBINHOOD_GAME_FIX_PLAN.md` | **This file** | Living checklist, progress log, and bug tracker. |

---

## 4. Save Compatibility Note
No exit changes planned; existing saves remain 100% compatible.

---

## 5. Step-by-Step Execution Checklist
- [x] **Step 0.1:** Verify `git status --short`, `HEAD`, and line counts in **§3**.
- [x] **Step 1.1:** Update Room 24 `Message` in `robinhoodplaces.csv` (**D-1**).
- [ ] **Step 2.1:** Run `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.RobinHoodGameTest" --rerun` and verify 0 failures.
- [ ] **Step 3.1:** Revert `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/` if dirtied.
- [ ] **Step 4.1:** Owner sign-off.

---

## 6. Verification Checklist
- `RobinHoodGameTest` passes 100% with zero parser errors.
- Zero tracked `.sav.json` fixtures modified.

---

## 7. Change & Progress Log
| Rev | Date | Author / Agent | Summary of Changes |
| :---: | :--- | :--- | :--- |
| **Rev 1** | 2026-12-19 | Antigravity | Initial living audit & polish plan created at commit `5821066`. |
| **Rev 2** | 2026-12-19 | Antigravity | Executed Step 1.1 in `robinhoodplaces.csv` (Room 24 `Message`). Gradle `desktopTest` pending (sandbox blocks `~/.gradle` lock). |

---

## 8. Bug & Issue Tracker
| ID | Phase / Step | Symptom | Root Cause | Fix / Mitigation | Files Affected | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Plan Audit | Room 24 (`Castle Yard`) `Message` says *"the gaol is locked"* even on walls or after unlocking, and omits *"You can't go that way."* | Static wording (`cantGo()` reuses `Message`). | Neutralize Room 24 `Message` (**D-1**). | `robinhoodplaces.csv` | Executed (pending Gradle) 1.1) |
