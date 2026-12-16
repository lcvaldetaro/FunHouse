"""Writes ../drafts/OZ_GUIDE.md (the developer guide) from the design model.

Run: python3 -B oz_guide.py
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from oz_design import (PLACES, OBJECTS, GOALS, START_PLACES, ROUTE_TO_HUB, WALKTHROUGHS,  # noqa: E402
                               EXTRA_SCENARIOS)

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts", "OZ_GUIDE.md"))

INTRO = """# The Wonderful Wizard of Oz Game Guide & Map

The Wonderful Wizard of Oz is an adventure for the FunHouse engine. It is based only on the book
*The Wonderful Wizard of Oz* (1900) by L. Frank Baum, which is in the public domain. The game uses the book's
characters and places: **Dorothy**, **Toto**, **Aunt Em** and **Uncle Henry**, the **silver shoes**, the **Good Witch of
the North** (who has no name in the book), **Boq**, the **Scarecrow**, the **Tin Woodman**, the **Cowardly Lion**, the
**Kalidahs**, the **Stork**, the **Queen of the Field Mice**, the **Guardian of the Gates**, the **Soldier with the
Green Whiskers**, **Jellia Jamb**, **Oz, the Great and Terrible**, the **Wicked Witch of the West** (one eye, an
umbrella, afraid of water and of the dark), the **Winkies**, the **Golden Cap** and the **Winged Monkeys**, the
**Dainty China Country**, the **Hammer-Heads**, the **Quadlings** and **Glinda**, the Good Witch of the **South**. The
game uses nothing from the 1939 film or later versions: no ruby slippers, no green-skinned witch, no songs, no
"dream" ending, nothing from *Wicked* or *The Wiz*.

The player is Dorothy. In the multi-player version, every player is a Dorothy in the same Land of Oz.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `oz.csv` | Master file: title, file names, description, start places `{starts}` |
| `ozplaces.csv` | {np} places |
| `ozobjects.csv` | {no} objects |
| `ozgoals.csv` | {ng} missions |
| `oz.json` | Game descriptor |
| `oz.md` | Player help |

Nicknames: `oz` (multi player) and `ozsingle` (single player). The menu label (`menuTitle`) is "OZ". The menu icon is the
`wizard_of_oz_tin_man` drawable (`wizard_of_oz_tin_man.png`, an original Tin Woodman toy figure made for the owner).

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/OzGameTest.kt` checks the data files, checks that no words
from the film or other versions are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames.

- **The cyclone:** from the Farmhouse (1) `up` goes into the House in the Cyclone (5), and `down` from there lands in
  the Munchkin Field (6). It is one way. The only way back to Kansas is the silver shoes (below).
- **Shut ways (3):** the Gate of the Emerald City (20) `n` to the Green Street (21): carry the green spectacles
  (object 33, at the gate) and type `open gate`. The Hill of the Hammer-Heads (41) `s` to the Country of the
  Quadlings (42): carry the Golden Cap (object 51) and type `open path`. Glinda's Throne Room (43) `up` to the
  Farmyard in Kansas (2): carry the silver shoes (object 8) and type `open shoes`. Each way opens for all players.
- **Dark places:** the Cyclone Cellar (3) needs Uncle Henry's lantern (object 1, in the Farmhouse): `turn lantern`.
  The Witch's Dungeon (31) and the Witch's Tower Room (32) need the Winkie candle (object 54, in the Tinsmiths'
  Workshop): `turn candle`, once.
- **The Raft in the River (16)** is a loop: n, s, nw and sw go back to the raft itself; out goes back to the bank and
  w goes on to the Stork's Bank.
- **Two ways home:** mission 1 (the Farmyard, `start auntem`, Toto and the silver shoes) is the book's ending.
  Mission 2 (the Balloon Square, `start balloon`, Toto and the green silk) changes the tale: in the book Dorothy
  misses the balloon.
- **The Witch (mission 3)** is the softer version (owner decision): the water washes away her magic, she shrinks and
  blows away under her umbrella. She does not melt.
- **Four missions end the game** (1-4). The other six give points.
"""


def region_places(region):
    return [n for n, p in PLACES.items() if p[4] == region]


def notes(n):
    parts = []
    if n in START_PLACES:
        parts.append("Start place")
    if PLACES[n][3]:
        parts.append(f"Dark (`{OBJECTS[PLACES[n][3]][1]}`)")
    items = [o[1] for o in OBJECTS.values() if o[2] == n and "get" in o[8]]
    if items:
        parts.append("Items: " + ", ".join(items))
    for g, gd in GOALS.items():
        if gd[4] == n:
            parts.append(f"Mission {g}")
    return ". ".join(parts)


def main():
    lines = [INTRO.format(starts=",".join(map(str, START_PLACES)), np=len(PLACES), no=len(OBJECTS), ng=len(GOALS)),
             "---", "", "## Map", ""]
    regions = []
    for p in PLACES.values():
        if p[4] not in regions:
            regions.append(p[4])
    for r in regions:
        nums = region_places(r)
        lines.append(f"### {r} (places {', '.join(map(str, nums))})")
        lines.append("")
        lines.append("| # | Place | Exits | Notes |")
        lines.append("| :- | :--- | :--- | :--- |")
        for n in nums:
            p = PLACES[n]
            ex = ", ".join(f"{d} {abs(v)}" + (" (locked)" if v < 0 else "") for d, v in p[1].items())
            name = p[0][0].upper() + p[0][1:]
            lines.append(f"| {n} | {name} | {ex} | {notes(n)} |")
        lines.append("")
    lines += ["---", "", "## Missions", "",
              "| # | Mission | Room | Command | Items | Ends game | Points |",
              "| :- | :--- | :- | :--- | :--- | :- | :- |"]
    for g, gd in GOALS.items():
        items = ", ".join(OBJECTS[d][1] for d in gd[6])
        lines.append(f"| {g} | {gd[0]} | {gd[4]} | `start {OBJECTS[gd[5]][1]}` | {items} | "
                     f"{'Yes' if gd[1] else 'No'} | {gd[2]} |")
    bonus = [o for o in OBJECTS.values() if o[4]]
    lines += ["", "**Bonus drops (+50 each):** " + ", ".join(
        f"{o[0]} (`{o[1]}`, from place {o[2]})" for o in bonus) + ", each dropped in the Farmhouse in Kansas (place 1).", ""]
    lines += ["---", "", "## Walkthroughs", "",
              "All walkthroughs start in the Munchkin Field (place 6). The tests walk there first from the random "
              "start place, with no `get` on the way: " + "; ".join(
                  f"from {s} `{', '.join(r)}`" for s, r in ROUTE_TO_HUB.items() if r) + ".", "",
              "| # | Commands |", "| :- | :--- |"]
    for g, w in WALKTHROUGHS.items():
        lines.append(f"| {g} | {', '.join(w)} |")
    for name, w in EXTRA_SCENARIOS.items():
        lines.append(f"| Bonus: {name} | {', '.join(w)} |")
    lines.append("")
    with open(OUT, "w") as fh:
        fh.write("\n".join(lines))
    print(f"OK: wrote {OUT}")


if __name__ == "__main__":
    main()
