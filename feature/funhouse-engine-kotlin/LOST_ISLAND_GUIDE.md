# Lost Island Game Guide & Map

This document summarizes the **Lost Island** adventure configuration in [islandplaces.csv](../../shared/common/src/commonMain/composeResources/files/islandplaces.csv), [islandobjects.csv](../../shared/common/src/commonMain/composeResources/files/islandobjects.csv), and [islandgoals.csv](../../shared/common/src/commonMain/composeResources/files/islandgoals.csv).

---

## Game Overview
* **Spawn Locations:** Randomly chosen from Rooms `1, 6, 14, 16, 19, 25`.
* **Maximum Items Allowed:** 5 items.
* **Death Rooms:** Room `18` (Dark pit, `-255` points) and Room `29` (bottom of rocky ledge, `-255` points).

---

## Key Items & Notes
| ID | Object Name | Nickname | Location | Verbs | Notes |
| :---: | :--- | :--- | :---: | :--- | :--- |
| **1** | a heavy engine | `engine` | 6 | `start` | Goal 2 target in the boat. |
| **2** | a golden key | `key` | 2 | `get,open` | Opens the old house (Room 10) from the village (Room 9). |
| **3** | an iron can | `can` | 10 | `get` | Required to pick up boat `fuel` (14). |
| **4** | some food | `food` | 22 | `get` | Required for Goal 2 (boat escape). |
| **5** | a shovel | `shovel` | 16 | `get` | Used for `dig sand` (Room 5) and `dig grave` (Room 16). |
| **14** | some fuel | `fuel` | 4 | `get` | Needs `can` (3); incompatible with `lamp` (21). |
| **19** | a treasure chest | `treasure` | 6 | `get` | Goal 3 target. |
| **21** | a lamp | `lamp` | 7 | `get,turn` | Lights the dark old house (Room 10). Drop before taking fuel. |
| **22** | a liquid Container | `Container` | 10 | `get` | Required to pick up `jetfuel` (23). |
| **23** | Jet fuel | `jetfuel` | 9 | `get` | Needs `Container` (22); incompatible with `lamp` (21). |
| **28** | a Toolbox | `toolbox` | 26 | `get` | Required for Goal 1 (plane escape). |
| **29** | a large house with 2 floors | `mansion` | 9 | — | Scenery object in the village. |
| **33** | an ignition button | `ignition` | 19 | `start` | Goal 1 target inside the airplane. |

---

## Verified Goal Paths
1. **Goal 1 — Escape by plane (Room 19):** Get `key` (2), go to Room 9, `open door`, `get lamp` (7), `turn lamp`, go `east` or `in` to Room 10, `get Container` (22), return to Room 9, `drop lamp`, `get jetfuel` (23), go `ne` → `up` → `east` to Room 26, `get toolbox` (28), return to Room 1, go `in` to Room 19, and run `start ignition`.
2. **Goal 2 — Escape by boat (Room 6):** Get `can` (3) from Room 10, drop `lamp` if carried, get `fuel` (14) from Room 4, get `food` (4) from Room 22, go to Room 6, and run `start engine`.
3. **Goal 3 — Take the gold (Room 6):** Go to Room 6 and run `get treasure`.

---

## Key Gameplay Notes
* In Room 9 (`In a village`), both `east` and `in` enter Room 10 after `open door` with `key`.
* `dig sand` in Room 5 three times with the `shovel` reveals the golden key.
* `dig grave` in Room 16 with the `shovel` makes you drop the shovel in fright.
