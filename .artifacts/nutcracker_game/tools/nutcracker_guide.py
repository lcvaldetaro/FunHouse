"""Writes ../drafts/NUTCRACKER_GUIDE.md (the developer guide) from the design model.

Run: python3 -B nutcracker_guide.py
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from nutcracker_design import (PLACES, OBJECTS, GOALS, START_PLACES, ROUTE_TO_HUB, WALKTHROUGHS,  # noqa: E402
                               EXTRA_SCENARIOS)

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts", "NUTCRACKER_GUIDE.md"))

INTRO = """# Nutcracker and the Mouse King Game Guide & Map

Nutcracker and the Mouse King is an adventure for the FunHouse engine. It is based only on the book
*Nussknacker und Mausekönig* (1816) by E. T. A. Hoffmann, which is in the public domain. The game uses the names of
Hoffmann's German original: **Marie** and **Fritz** Stahlbaum, their sister **Louise**, **Godfather Drosselmeier**
(with the glass wig and the black eye patch), the **Nutcracker**, the **Mouse King** with seven heads and seven crowns,
**Dame Mouserinks**, **Princess Pirlipat**, the nut **Krakatuk**, **Christoph Zacharias Drosselmeier** of Nuremberg
and the **Doll Kingdom**. A few place names follow the 1853 English translation (Orgeat Lake, Confectionville). The game
uses nothing from the 1892 ballet or later versions: no Clara as the heroine, no Sugar Plum Fairy, no Land of Sweets,
no music, no film or illustrated edition.

The player is Marie. In the multi-player version, every player is a Marie in the same house.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `nutcracker.csv` | Master file: title, file names, description, start places `{starts}` |
| `nutcrackerplaces.csv` | {np} places |
| `nutcrackerobjects.csv` | {no} objects |
| `nutcrackergoals.csv` | {ng} missions |
| `nutcracker.json` | Game descriptor |
| `nutcracker.md` | Player help |

Nicknames: `nutcracker` (multi player) and `nutcrackersingle` (single player). The menu label (`menuTitle`) is
"Nutcracker". The menu icon is the `nutcracker_soldier` drawable (`nutcracker_soldier.png`, an original design made
for the owner).

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/NutcrackerGameTest.kt` checks the data files, checks that
no words from the ballet or other versions are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames.

- **Shut way:** from the Hall (5) `in` to the Old Wardrobe (30), the way to the Doll Kingdom. To open it, carry
  Godfather Drosselmeier's little brass key (object 27, from his workshop) and type `open wardrobe`. It opens for all
  players.
- **Dark places:** the five places under the floorboards (14-18) need the wax candle (object 1, from the Dining Room):
  `turn candle` once, in the first dark place. The hole under the Kitchen Hearth (23) needs the astronomer's lantern
  (object 52): `turn lantern`.
- **The Long Road of Fifteen Years (27)** is a loop: n, s, nw and ne go back to the road itself; e goes back to the
  palace and w goes on to Nuremberg.
- **Two endings of the Hard Nut:** mission 2 (the Throne Room, `start nephew`, the nut only) ends as the tale tells it.
  Mission 3 (the Nursery, `start pirlipat`, the nut and the tomcat from under the hearth) changes the tale.
- **Five missions end the game** (1-5). The other five give points.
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
        f"{o[0]} (`{o[1]}`, from place {o[2]})" for o in bonus) + ", each dropped in Marie's Bedroom (place 7).", ""]
    lines += ["---", "", "## Walkthroughs", "",
              "All walkthroughs start in the Christmas Parlour (place 1). The tests walk there first from the random "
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
