"""Writes ../drafts/ALICE_GUIDE.md (the developer guide) from the design model.

Run: python3 -B alice_guide.py
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from alice_design import (PLACES, OBJECTS, GOALS, START_PLACES, ROUTE_TO_HUB, WALKTHROUGHS,  # noqa: E402
                               EXTRA_SCENARIOS)

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts", "ALICE_GUIDE.md"))

INTRO = """# Alice's Adventures in Wonderland Game Guide & Map

Alice's Adventures in Wonderland is an adventure for the FunHouse engine. It is based only on Lewis Carroll's books
*Alice's Adventures in Wonderland* (1865) and *Through the Looking-Glass, and What Alice Found There* (1871), which are
in the public domain. The game uses the books' characters and places: **Alice**, her sister, **Dinah** the cat and the
kittens **Kitty** and **Snowdrop**; the rabbit hole, the **White Rabbit**, the hall of doors, the pool of tears, the
**Dodo** and the Caucus-race, **Bill the Lizard**, the puppy, the **Caterpillar**, the **Pigeon**, the **Duchess**, the
Cook and the baby, the **Cheshire Cat**, the **March Hare**, the **Hatter** and the **Dormouse**, the gardeners **Two**,
**Five** and **Seven**, the **Queen** and **King of Hearts**, the croquet game, the **Gryphon**, the **Mock Turtle**,
the **Knave of Hearts** and the trial; Looking-Glass House, the live flowers, the **Red Queen**, the railway carriage,
the **Gnat**, the **Fawn**, **Tweedledum** and **Tweedledee**, the **White Queen**, the **Sheep**, **Humpty Dumpty**,
the **Lion** and the **Unicorn**, the **White Knight** and the **Red Knight**, and Queen Alice's feast. The game uses
nothing from later versions: nothing from the Disney film (no songs, no Doorknob, no "Mad Hatter" name, no blue dress),
nothing from the Tim Burton films ("Underland" and its names) and nothing from the video games.

The softer changes (agent default, open for the owner): the Caterpillar has no hookah; the Duchess's rough lullaby is
left out; the Queen shouts "Off with her head!", but nobody is ever executed; the Walrus and the Carpenter are not used.
Both endings keep the books' own waking: on the riverbank, and in the armchair with Kitty.

The player is Alice. In the multi-player version, every player is an Alice in the same world.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `alice.csv` | Master file: title, file names, description, start places `{starts}` |
| `aliceplaces.csv` | {np} places |
| `aliceobjects.csv` | {no} objects |
| `alicegoals.csv` | {ng} missions |
| `alice.json` | Game descriptor |
| `alice.md` | Player help |

Nicknames: `alice` (multi player) and `alicesingle` (single player). The menu label (`menuTitle`) is "Alice".
The owner makes the menu icon. Until it is mapped in `GameImageMapper.kt`, the game shows the default FunHouse icon.

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/AliceGameTest.kt` checks the data files, checks that no
words from later versions are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames.

- **Home is the hub.** From the Riverbank (1), the meadow (2) leads `down` the rabbit hole into Wonderland, and the
  house (3-6) leads to the drawing room and its looking-glass. Every place has a way back to the Riverbank.
- **Shut ways (3):** the Long Hall of Doors (8) `e` to the Lovely Garden (21): carry the tiny key (object 15, in the
  hall) and type `open door`. The Drawing Room (5) `in` to the Looking-Glass Room (28): carry Kitty (object 10, in the
  Kitchen) and type `open mirror`. The Eighth Square (43) `in` to Queen Alice's Feast (44): carry the crown (object 77,
  on the Eighth Square) and type `open archway`. Each way opens for all players.
- **Dark places:** the Rabbit Hole (7) and the Sheep's Little Shop (36). Both need the candle (object 1, in the
  Kitchen): `turn candle`. You can walk through the dark Rabbit Hole, but you cannot see or take anything in it.
- **Two missions end the game** (1-2), one for each book: the stolen tarts go back to the Court of Justice, and Alice
  becomes Queen at the feast. The other thirteen give points.
- **Start places** are the Riverbank (1), the Drawing Room (5), the Caterpillar's Mushroom (13) and the Garden of Live
  Flowers (30). None of the routes from them to the Riverbank needs an item.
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
        f"{o[0]} (`{o[1]}`, from place {o[2]})" for o in bonus) + ", each dropped in the Hall of the House (place 4).", ""]
    lines += ["---", "", "## Walkthroughs", "",
              "All walkthroughs start on the Riverbank (place 1). The tests walk there first from the random "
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
