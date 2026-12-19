# Fun House Game Guide & Map

This document provides a complete walkthrough and map layout of the **Fun House** adventure. The details below correspond directly to the database configuration files: [funhouseplaces.csv](../../shared/common/src/commonMain/composeResources/files/funhouseplaces.csv), [funhouseobjects.csv](../../shared/common/src/commonMain/composeResources/files/funhouseobjects.csv), and [funhousegoals.csv](../../shared/common/src/commonMain/composeResources/files/funhousegoals.csv).

---

## Game Overview
* **Starting Location**: Room 21 (`at the Abandoned Ticket Booth`).
* **Goal**: Find items, solve puzzles, navigate the mirror maze, power the generator, open the safe, and escape through the exit gate or exit turnstile.
* **Maximum Items Allowed**: 5 items.

---

## Interactive Item Registry

| ID | Item Name | Nickname | Start Location | Action Verbs | Dependent | Description / Use Case |
| :---: | :--- | :--- | :---: | :--- | :---: | :--- |
| **1** | a heavy engine | `engine` | Room 6 | `get` | 0 | MERCURY 720 generator engine. Required to start the generator. |
| **2** | a golden key | `key` | Room 2 | `"get,open"` | 0 | Opens the locked iron door in Room 5 (`East` / `In` -> Room 8). |
| **3** | an iron can | `can` | Room 18 | `get` | 0 | Medium-size green army fuel can. Required to start the generator. |
| **4** | some food | `food` | Room 10 | `get` | 0 | Utility item (smells like fried chicken). |
| **5** | a sign | `sign` | Room 21 | `read` | 0 | Warning sign nailed to the ticket booth wall. |
| **6** | a lamp | `lamp` | Room 1 | `"get,turn"` | 0 | Battery-powered electric lamp (`turn lamp` works in any room; lights Room 3). |
| **7** | an iron door | `door` | Room 5 | None | 0 | Heavy iron door in the eastern passage of Room 5. |
| **8** | a ticket | `ticket` | Room 21 | `"get,open"` | 0 | Opens the entrance door in Room 21 (`North` / `In` -> Room 1) and starts Zoltar. |
| **9** | a mirror | `mirror` | Room 12 | None | 0 | Giant warping mirror in the Mirror Maze. |
| **10** | a string | `string` | Room 13 | `get` | 0 | Tangled marionette puppet string. |
| **11** | a music box | `box` | Room 13 | None | 0 | Locked puppet music box with its keyhole rusted shut. |
| **12** | a teller | `teller` | Room 17 | `start` | 0 | Zoltar fortune teller machine (Goal 1; requires `ticket`). |
| **13** | a copper coin | `coin` | Room 17 | `get` | 8 (`ticket`) | Shiny copper token in Zoltar's tray. Required to open the safe. |
| **14** | a generator switch | `switch` | Room 14 | `start` | 0 | Generator switchboard handle (Goal 2; requires `engine` and `can`). |
| **15** | a safe | `safe` | Room 19 | `start` | 0 | Ringmaster's safe with a copper coin slot (Goal 3; requires `coin`). |
| **16** | a ringmaster passkey | `passkey` | Room 19 | `"get,open"` | 13 (`coin`) | Silver passkey. Opens the exit gate in Room 16 (`East`/`In`/`Out` -> Room 22) and completes Goals 4 & 5. |
| **17** | a wooden horse | `horse` | Room 16 | None | 0 | Painted wooden carousel horse. |
| **18** | an exit gate | `gate` | Room 16 | `start` | 0 | Heavy iron exit gate (Goal 4 via `start gate`, or `open gate` to enter Room 22). |
| **19** | an exit turnstile | `turnstile` | Room 22 | `start` | 0 | Brass exit turnstile beyond the exit gate (Goal 5 via `start turnstile`). |

---

## Room Map & Exits

The Fun House contains 22 rooms. Exits marked `(Locked)` have negative values in `funhouseplaces.csv` and open when you carry the matching key item and run `open <door|gate>`.

| Room ID | Room Name | South | North | West | East | Up | Down | In | Out | Notes / Status |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| **1** | in the Hall of Optical Illusions | **21** | **3** | **12** | **2** | - | - | - | **21** | Central entry hall; contains `lamp`. |
| **2** | in the Makeshift Klown Kart Racing Chamber | - | - | **1** | - | - | - | - | - | Contains golden `key`. |
| **3** | in the Hall of Ghostly Frivolity and Art | **1** | **5** | **4** | **13** | - | - | - | - | **Dark Room** (requires lit `lamp`). |
| **4** | on the Rickety Stairs to the Basement | - | - | - | **3** | - | **18** | - | - | Leads down to the mechanical shaft. |
| **5** | in the Blood-shock Hall of Doom 1 | **3** | **6** | **7** | **8** (Locked) | - | - | **8** (Locked) | - | Iron `door` opens with golden `key`. |
| **6** | in the Blood-shock Hall of Doom 2 | **5** | **9** | **10** | **11** | - | - | - | - | Central junction; contains `engine`. |
| **7** | in the Bemusing Musical Room of Merry Amusement | - | - | - | **5** | - | - | - | - | Calliope room. |
| **8** | in the Hellhound's Enclosure | - | - | **5** | **16** | - | - | - | **5** | Leads east to the Haunted Carousel Clearing. |
| **9** | on the Upstairs Landing to the Second Floor | **6** | - | **20** | **19** | - | **15** | - | - | Leads to Den, Hall of Vertigo, and Slide. |
| **10** | at the Conspicuous Trap Door | - | - | - | **6** | - | **18** | - | - | Contains `food`; trap door leads down to shaft. |
| **11** | in the Scorching Cell | - | - | **6** | - | - | - | - | - | Side room off Doom 2. |
| **12** | in the Mirror Maze of Infinite Reflections | **17** | **12** | **12** | **1** | - | - | - | - | North/West loop; South leads to Zoltar. |
| **13** | in the Chamber of Creepy Puppets | - | - | **3** | - | - | - | - | - | Contains `string` and `box`. |
| **14** | in the Old Control Room | - | - | - | **18** | - | - | - | - | Contains generator `switch` (Goal 2). |
| **15** | on the Spiral Giant Slide | - | - | - | - | - | **4** | - | - | One-way slide down to Rickety Stairs. |
| **16** | in the Haunted Carousel Clearing | - | - | **8** | **22** (Locked) | - | - | **22** (Locked) | **22** (Locked) | Exit `gate` opens with `passkey` (or `start gate` for Goal 4). |
| **17** | in the Mystic Fortune Teller's Booth | - | **12** | - | - | - | - | - | - | Contains Zoltar `teller` (Goal 1) and `coin`. |
| **18** | in the Secret Mechanical Shaft | - | - | **14** | - | **10** | **4** | - | - | Contains fuel `can`. |
| **19** | in the Ringmaster's Private Den | - | - | **9** | - | - | - | - | - | Contains `safe` (Goal 3) and `passkey`. |
| **20** | in the Hall of Vertigo | - | - | - | **9** | - | - | - | - | Rotating tunnel side room. |
| **21** | at the Abandoned Ticket Booth | - | **1** (Locked) | - | - | - | - | **1** (Locked) | - | **Start room.** Entrance opens with `ticket`; contains `sign` and `ticket`. |
| **22** | at the Funhouse Exit Gate | - | - | **16** | - | - | - | **16** | - | Contains `turnstile` (Goal 5 via `start turnstile`). |

---

## Step-by-Step Walkthrough

This walkthrough completes Goals 1, 2, and 3, never carries more than 5 items at once, never drops an item in a goal room, and ends with either Ending A (Goal 4) or Ending B (Goal 5).

### 1. Enter the Fun House (Room 21 -> 1)
```text
read sign
get ticket
open door
in
```

### 2. Lamp and golden key (Room 1 -> 2 -> 1)
```text
get lamp
turn lamp
east
get key
west
```

### 3. Consult Zoltar, Goal 1 (Room 1 -> 12 -> 17 -> 12)
```text
west
south
start teller
get coin
north
drop ticket
```

### 4. Start the generator, Goal 2 (Room 12 -> 1 -> 3 -> 5 -> 6 -> 10 -> 18 -> 14 -> 18)
```text
east
north
north
north
get engine
west
down
get can
west
start switch
east
drop engine
drop can
```

### 5. Open the safe, Goal 3 (Room 18 -> 10 -> 6 -> 9 -> 19)
```text
up
east
north
east
start safe
get passkey
```

### 6. Iron door to the clearing (Room 19 -> 9 -> 6 -> 5 -> 8 -> 16)
```text
west
south
south
open door
east
east
```

### 7a. Ending A, Goal 4 (Room 16)
```text
start gate
```

### 7b. Ending B, Goal 5 (instead of 7a: Room 16 -> 22)
```text
open gate
east
start turnstile
```
