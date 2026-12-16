"""Writes ../drafts/GULLIVER_GUIDE.md (the developer guide) from the design model.

Run: python3 -B gulliver_guide.py
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from gulliver_design import (PLACES, OBJECTS, GOALS, START_PLACES, ROUTE_TO_HUB, WALKTHROUGHS,  # noqa: E402
                               EXTRA_SCENARIOS)

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts", "GULLIVER_GUIDE.md"))

INTRO = """# The Adventures of Gulliver Game Guide & Map

The Adventures of Gulliver is an adventure for the FunHouse engine. It is based only on the book *Gulliver's Travels* (1726)
by Jonathan Swift, which is in the public domain. The game uses the book's characters and places: **Lemuel Gulliver**,
his wife **Mary** and the children **Johnny** and **Betty**; **Lilliput** and **Blefuscu**, the **Emperor**, the officers
who search Gulliver's pockets, **Flimnap** and the rope dancers, the egg war and the fleet; **Brobdingnag**, the farmer,
**Glumdalclitch**, the **King** and the **Queen**, the Queen's dwarf, the spinet, the wasps and the travelling box;
**Laputa**, the flappers, the tailor, the great lodestone, **Lagado** and its Academy, **Lord Munodi**,
**Glubbdubdrib**, the **Struldbrugs** of **Luggnagg**; the **Houyhnhnms**, the dapple-grey master, the sorrel nag and the
Yahoos; Captain **Wilcocks** and Captain **Pedro de Mendez**. The game uses nothing from later versions: no Gabby, no
Prince David or Princess Glory, no robots or crystals from the Japanese animated film, no modern New York.

The softer changes (owner decision): the palace fire is put out with a hat of seawater; the wasps are driven away; the
Yahoos are shown gently; the canoe is made of oak and sealskins; a storm, not pirates, sets Gulliver adrift on the
third voyage; the Japan episode is left out; the ghosts of Glubbdubdrib and the Struldbrugs are short and gentle. The
word "Yahoo" is used only in the story text, never in a title, a place name, an object name or a nickname.

The player is Gulliver. In the multi-player version, every player is a Gulliver in the same world.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `gulliver.csv` | Master file: title, file names, description, start places `{starts}` |
| `gulliverplaces.csv` | {np} places |
| `gulliverobjects.csv` | {no} objects |
| `gullivergoals.csv` | {ng} missions |
| `gulliver.json` | Game descriptor |
| `gulliver.md` | Player help |

Nicknames: `gulliver` (multi player) and `gulliversingle` (single player). The menu label (`menuTitle`) is "Gulliver".
The owner makes the menu icon. Until it is mapped in `GameImageMapper.kt`, the game shows the default FunHouse icon.

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/GulliverGameTest.kt` checks the data files, checks that no
words from later versions are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames.

- **England is the hub.** From the Redriff Quay (2), four ships sail, one way only: `se` the Antelope (8, Lilliput),
  `s` the Adventure (21, Brobdingnag), `sw` the Hopewell (35, Laputa) and `ne` your own ship (47, the Houyhnhnms).
  Each land has one way home, which ends with `e` at the quay: the boat (20), the box over the sea (34), the ship from
  Luggnagg (46) and the canoe (56).
- **Shut ways (3):** the Far Beach of Blefuscu (19) `out` to the boat (20): carry the sail (object 33, in the Harbour of
  Blefuscu) and type `open boat`. The Rocky Islet (36) `up` to the Court of Laputa (37): carry the handkerchief (object
  60, on the islet) and type `open chain`. The Quiet Cove (55) `out` to the canoe (56): carry the paddle (object 89, in
  the Oak Grove) and type `open canoe`. Each way opens for all players.
- **Dark places:** the Hold of the Old Hulk (3) needs the ship's lantern (object 1, in your House): `turn lantern`. The
  Astronomers' Cave (40) needs the wax candle (object 66, in the Mathematicians' Gallery): `turn candle`.
- **Four missions end the game** (1-4), one for each voyage. Each one is in England: the proof of the voyage goes to the
  keeper of the bowling green, the Keeper of the Rarities, the map-seller or your own horses. The other ten give points.
- **Start places** are your House (1), the Quay (2), the Giant Cornfield (23) and the Rocky Islet (36). Lilliput and the
  country of the Houyhnhnms are not start places, because their ways home are shut.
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
        f"{o[0]} (`{o[1]}`, from place {o[2]})" for o in bonus) + ", each dropped in your House in Redriff (place 1).", ""]
    lines += ["---", "", "## Walkthroughs", "",
              "All walkthroughs start on the Redriff Quay (place 2). The tests walk there first from the random "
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
