"""Design model for "The Wonderful Wizard of Oz" FunHouse engine game.

Encodes places, objects and goals, checks them against the engine rules, simulates
every walkthrough with the engine's semantics and prints markdown tables for the plan.
The simulator part is a copy of ../../nutcracker_game/tools/nutcracker_design.py
(four finish missions instead of five; three shut ways instead of one).
Run: python3 -B oz_design.py [--md]
"""
import sys

DIRS = ["s", "n", "w", "e", "sw", "se", "nw", "ne", "up", "down", "in", "out"]

KANSAS = "Kansas"
MUNCHKIN = "The Country of the Munchkins"
ROAD = "The road to the Emerald City"
EMERALD = "The Emerald City"
WINKIE = "The Country of the Winkies"
SOUTH = "The road to the South"

LANTERN = 1
CANDLE = 54

# num: (name, exits {dir: dest}, points, dark_light_obj_or_0, region)
PLACES = {
    1: ("in the Farmhouse", {"out": 2, "e": 2, "down": 3, "up": 5}, 5, 0, KANSAS),
    2: ("in the Farmyard", {"in": 1, "w": 1, "n": 4}, 5, 0, KANSAS),
    3: ("in the Cyclone Cellar", {"up": 1}, 10, LANTERN, KANSAS),
    4: ("on the Grey Prairie", {"s": 2}, 5, 0, KANSAS),
    5: ("in the House in the Cyclone", {"down": 6}, 15, 0, KANSAS),
    6: ("in the Munchkin Field", {"w": 8, "e": 7}, 10, 0, MUNCHKIN),
    7: ("in Boq's Blue House", {"w": 6}, 10, 0, MUNCHKIN),
    8: ("at the Crossroads", {"e": 6, "n": 9, "w": 10}, 5, 0, MUNCHKIN),
    9: ("in the Cornfield", {"s": 8}, 10, 0, MUNCHKIN),
    10: ("in the Tin Woodman's Clearing", {"e": 8, "n": 11, "w": 12}, 10, 0, MUNCHKIN),
    11: ("in the Woodman's Cottage", {"s": 10}, 10, 0, MUNCHKIN),
    12: ("in the Great Forest", {"e": 10, "w": 13}, 10, 0, MUNCHKIN),
    13: ("at the Kalidahs' Ditch", {"e": 12, "w": 14}, 15, 0, ROAD),
    14: ("on the Tree Bridge", {"e": 13, "w": 15}, 10, 0, ROAD),
    15: ("on the Bank of the River", {"e": 14, "in": 16}, 5, 0, ROAD),
    16: ("on the Raft in the River", {"out": 15, "w": 17, "n": 16, "s": 16, "nw": 16, "sw": 16}, 10, 0, ROAD),
    17: ("on the Stork's Bank", {"e": 16, "w": 18}, 10, 0, ROAD),
    18: ("in the Deadly Poppy Field", {"e": 17, "s": 19, "w": 20}, 15, 0, ROAD),
    19: ("in the Field Mice Meadow", {"n": 18}, 10, 0, ROAD),
    20: ("at the Gate of the Emerald City", {"e": 18, "n": -21, "s": 36}, 10, 0, EMERALD),
    21: ("in the Green Street", {"s": 20, "n": 22, "e": 26, "w": 27}, 10, 0, EMERALD),
    22: ("in the Palace Hall", {"s": 21, "e": 23, "n": 24}, 10, 0, EMERALD),
    23: ("in Jellia Jamb's Sewing Room", {"w": 22}, 10, 0, EMERALD),
    24: ("in the Throne Room", {"s": 22, "in": 25}, 15, 0, EMERALD),
    25: ("behind the Screen", {"out": 24}, 20, 0, EMERALD),
    26: ("in the Green Market", {"w": 21}, 10, 0, EMERALD),
    27: ("in the Balloon Square", {"e": 21, "w": 28}, 10, 0, EMERALD),
    28: ("on the Plain of the Winkies", {"e": 27, "w": 29, "s": 33}, 5, 0, WINKIE),
    29: ("at the Gate of the Witch's Castle", {"e": 28, "in": 30, "n": 35}, 10, 0, WINKIE),
    30: ("in the Witch's Kitchen", {"out": 29, "down": 31, "up": 32}, 15, 0, WINKIE),
    31: ("in the Witch's Dungeon", {"up": 30}, 15, CANDLE, WINKIE),
    32: ("in the Witch's Tower Room", {"down": 30}, 20, CANDLE, WINKIE),
    33: ("in the Tinsmiths' Workshop", {"n": 28, "w": 34}, 10, 0, WINKIE),
    34: ("under the Tall Tree", {"e": 33}, 10, 0, WINKIE),
    35: ("on the Hill of the Winged Monkeys", {"s": 29}, 15, 0, WINKIE),
    36: ("in the Forest of the Fighting Trees", {"n": 20, "s": 37}, 10, 0, SOUTH),
    37: ("at the China Wall", {"n": 36, "s": 38}, 10, 0, SOUTH),
    38: ("in the Dainty China Country", {"n": 37, "e": 39, "s": 40}, 10, 0, SOUTH),
    39: ("in the China Mender's Shop", {"w": 38}, 10, 0, SOUTH),
    40: ("in the Forest of the Great Spider", {"n": 38, "s": 41}, 15, 0, SOUTH),
    41: ("on the Hill of the Hammer-Heads", {"n": 40, "s": -42}, 15, 0, SOUTH),
    42: ("in the Country of the Quadlings", {"n": 41, "s": 43}, 10, 0, SOUTH),
    43: ("in Glinda's Throne Room", {"n": 42, "up": -2}, 20, 0, SOUTH),
}

START_PLACES = [1, 6, 7, 8]

# num: (name, nickname, location, weight, pts_drop, place_drop_open, pts_take, status, verbs)
OBJECTS = {
    # Kansas
    1: ("Uncle Henry's lantern", "lantern", 1, 1, 0, 0, 5, "off", "get,turn"),
    2: ("the trap door to the cellar", "trapdoor", 1, 0, 0, 0, 0, "", ""),
    3: ("Aunt Em", "auntem", 2, 0, 0, 0, 0, "", "start"),
    4: ("a creaking windmill", "windmill", 2, 0, 0, 0, 0, "", ""),
    5: ("a note on the cellar wall", "note", 3, 0, 0, 0, 0, "", "read"),
    6: ("Uncle Henry", "henry", 4, 0, 0, 0, 0, "", ""),
    7: ("a window full of clouds", "window", 5, 0, 0, 0, 0, "", ""),
    # The Country of the Munchkins
    8: ("the silver shoes", "shoes", 6, 1, 0, 2, 25, "", "get,open"),
    9: ("Toto, a little black dog", "toto", 6, 1, 0, 0, 10, "", "get"),
    10: ("the Good Witch of the North", "goodwitch", 6, 0, 0, 0, 0, "", ""),
    11: ("three Munchkins in blue", "munchkins", 6, 0, 0, 0, 0, "", ""),
    12: ("the farmhouse, standing in the field", "house", 6, 0, 0, 0, 0, "", ""),
    13: ("Boq, a rich Munchkin", "boq", 7, 0, 0, 0, 0, "", ""),
    14: ("a bag of bran, pins and needles", "bran", 7, 1, 0, 0, 10, "", "get"),
    15: ("a blue signpost", "signpost", 8, 0, 0, 0, 0, "", "read"),
    16: ("an empty pole", "pole", 9, 0, 0, 0, 0, "", ""),
    17: ("a crowd of crows", "crows", 9, 0, 0, 0, 0, "", ""),
    18: ("the Tin Woodman, rusted stiff", "woodman", 10, 0, 0, 0, 0, "", "start"),
    19: ("a half-chopped tree", "stump", 10, 0, 0, 0, 0, "", ""),
    20: ("an oil-can", "oilcan", 11, 1, 0, 0, 10, "", "get"),
    21: ("dusty cobwebs", "cobwebs", 11, 0, 0, 0, 0, "", ""),
    22: ("big paw prints", "pawprints", 12, 0, 0, 0, 0, "", ""),
    # The road to the Emerald City
    23: ("two Kalidahs", "kalidahs", 13, 0, 0, 0, 0, "", ""),
    24: ("a tree trunk across the gulf", "trunk", 14, 0, 0, 0, 0, "", ""),
    25: ("a raft of logs", "raft", 15, 0, 0, 0, 0, "", ""),
    26: ("a long pole stuck in the river", "riverpole", 16, 0, 0, 0, 0, "", ""),
    27: ("the Stork", "stork", 17, 0, 0, 0, 0, "", ""),
    28: ("scarlet poppies", "poppies", 18, 0, 0, 0, 0, "", ""),
    29: ("the Cowardly Lion, fast asleep", "lion", 18, 0, 0, 0, 0, "", "start"),
    30: ("the Queen of the Field Mice", "queen", 19, 0, 0, 0, 0, "", ""),
    31: ("a little truck on wooden wheels", "truck", 19, 2, 0, 0, 10, "", "get"),
    # The Emerald City
    32: ("the Guardian of the Gates", "guardian", 20, 0, 0, 0, 0, "", ""),
    33: ("a pair of green spectacles", "spectacles", 20, 1, 0, 21, 10, "", "get,open"),
    34: ("the great gate of the city", "gate", 20, 0, 0, 0, 0, "", ""),
    35: ("a little green emerald", "emerald", 21, 1, 50, 1, 10, "", "get"),
    36: ("the Soldier with the Green Whiskers", "soldier", 22, 0, 0, 0, 0, "", ""),
    37: ("Jellia Jamb, a pretty green maid", "jellia", 23, 0, 0, 0, 0, "", ""),
    38: ("a silk heart", "heart", 23, 1, 0, 0, 10, "", "get"),
    39: ("a pot of glue", "glue", 23, 1, 0, 0, 5, "", "get"),
    40: ("an enormous Head on the throne", "head", 24, 0, 0, 0, 0, "", "start"),
    41: ("a little old man with a bald head", "wizard", 25, 0, 0, 0, 0, "", "start"),
    42: ("a tall folding screen", "screen", 25, 0, 0, 0, 0, "", ""),
    43: ("a roll of green silk", "silk", 26, 1, 0, 0, 10, "", "get"),
    44: ("a bottle of green lemonade", "lemonade", 26, 1, 0, 0, 10, "", "get"),
    45: ("the Wizard's balloon", "balloon", 27, 0, 0, 0, 0, "", "start"),
    # The Country of the Winkies
    46: ("a bundle of clean straw", "straw", 28, 1, 0, 0, 10, "", "get"),
    47: ("the Winkies", "winkies", 28, 0, 0, 0, 0, "", ""),
    48: ("a bucket of water", "bucket", 29, 2, 0, 0, 10, "", "get"),
    49: ("the Wicked Witch of the West", "witch", 30, 0, 0, 0, 0, "", "start"),
    50: ("a heavy chain", "chain", 31, 0, 0, 0, 0, "", ""),
    51: ("the Golden Cap", "cap", 32, 1, 0, 42, 20, "", "get,read,open"),
    52: ("the Witch's umbrella", "umbrella", 32, 0, 0, 0, 0, "", ""),
    53: ("the tinsmiths", "tinsmiths", 33, 0, 0, 0, 0, "", ""),
    54: ("a Winkie candle", "candle", 33, 1, 0, 0, 5, "off", "get,turn"),
    55: ("a golden bracelet", "bracelet", 33, 1, 50, 1, 10, "", "get"),
    56: ("the Scarecrow, as flat as a sack", "scarecrow", 34, 0, 0, 0, 0, "", "start"),
    57: ("a tall tree", "tree", 34, 0, 0, 0, 0, "", ""),
    58: ("the King of the Winged Monkeys", "king", 35, 0, 0, 0, 0, "", ""),
    # The road to the South
    59: ("trees with long, whipping branches", "branches", 36, 0, 0, 0, 0, "", ""),
    60: ("a high white wall of china", "wall", 37, 0, 0, 0, 0, "", ""),
    61: ("a china princess", "princess", 38, 0, 0, 0, 0, "", ""),
    62: ("a little china leg", "leg", 38, 1, 0, 0, 10, "", "get"),
    63: ("a china milkmaid and her cow", "milkmaid", 39, 0, 0, 0, 0, "", "start"),
    64: ("the beasts of the forest", "beasts", 40, 0, 0, 0, 0, "", ""),
    65: ("the Hammer-Heads", "hammerheads", 41, 0, 0, 0, 0, "", ""),
    66: ("a steep, stony path", "path", 41, 0, 0, 0, 0, "", ""),
    67: ("Glinda the Good", "glinda", 43, 0, 0, 0, 0, "", "start"),
}

# num: (name, finish, pts_owner, pts_other, location, object, deps)
GOALS = {
    1: ("go home to Aunt Em", True, 450, 80, 2, 3, [9, 8]),
    2: ("fly home in the Wizard's balloon", True, 400, 70, 27, 45, [9, 43]),
    3: ("break the power of the Wicked Witch of the West", True, 400, 70, 30, 49, [48, 8]),
    4: ("free the Winged Monkeys", True, 400, 70, 43, 67, [51]),
    5: ("oil the Tin Woodman", False, 100, 20, 10, 18, [20]),
    6: ("carry the Lion out of the poppy field", False, 150, 30, 18, 29, [31]),
    7: ("bring the Wizard what he needs for the three wishes", False, 150, 30, 25, 41, [14, 38, 44]),
    8: ("find out who the Great and Terrible really is", False, 100, 20, 24, 40, [9]),
    9: ("stuff the Scarecrow with new straw", False, 100, 20, 34, 56, [46]),
    10: ("mend the china cow's leg", False, 150, 30, 39, 63, [62, 39]),
}

FINISH_GOALS = 4

RESERVED = set("""n s e w look get drop dig open close unlock read load save start turn take leave restore help
inventory where enter quit north south east west in out up down sw se nw ne southwest southeast northwest northeast
score ask list grab initialize kill fight arrest repair fix battle move go inside outside goal goals players places
the an a on of off from to heavy golden iron plastic wooden small old yellow ancient name names game yes no am i exit
vocabulary please""".split())

ALIASES = {
    "north": "n", "south": "s", "east": "e", "west": "w",
    "southwest": "sw", "southeast": "se", "northwest": "nw", "northeast": "ne",
}

HUB = 6

# Route from each start place to the hub (the Munchkin Field). No gets on the way.
ROUTE_TO_HUB = {
    1: ["up", "down"],
    6: [],
    7: ["w"],
    8: ["e"],
}

# From the Munchkin Field along the road to the Gate of the Emerald City.
TO_GATE = ["w", "w", "w", "w", "w", "w", "in", "w", "w", "w"]
# Through the gate into the Green Street.
INTO_CITY = ["get spectacles", "open gate", "n"]
# From the Green Street to the Witch's Tower Room, the Golden Cap, and back to the Green Street.
CAP = ["w", "w", "s", "get candle", "n", "w", "in", "up", "turn candle", "get cap", "down", "out", "e", "e", "e"]
# From the Green Street, past the Hammer-Heads, to Glinda's Throne Room (the Golden Cap is carried).
TO_GLINDA = ["s", "s", "s", "s", "s", "s", "open path", "s", "s"]

WALKTHROUGHS = {
    1: ["get toto", "get shoes"] + TO_GATE + INTO_CITY + CAP + TO_GLINDA + ["open shoes", "up", "start auntem"],
    2: ["get toto"] + TO_GATE + INTO_CITY + ["e", "get silk", "w", "w", "start balloon"],
    3: ["get shoes"] + TO_GATE + INTO_CITY + ["w", "w", "w", "get bucket", "in", "start witch"],
    4: TO_GATE + INTO_CITY + CAP + TO_GLINDA + ["start glinda"],
    5: ["w", "w", "n", "get oilcan", "s", "start woodman"],
    6: ["w", "w", "w", "w", "w", "w", "in", "w", "w", "s", "get truck", "n", "start lion"],
    7: ["e", "get bran", "w"] + TO_GATE + INTO_CITY + ["n", "e", "get heart", "w", "s", "e", "get lemonade", "w",
                                                        "n", "n", "in", "start wizard"],
    8: ["get toto"] + TO_GATE + INTO_CITY + ["n", "n", "start head"],
    9: TO_GATE + INTO_CITY + ["w", "w", "get straw", "s", "w", "start scarecrow"],
    10: TO_GATE + INTO_CITY + ["n", "e", "get glue", "w", "s", "s", "s", "s", "s", "get leg", "e", "start milkmaid"],
}

EXTRA_SCENARIOS = {
    "emerald bonus": ["get shoes"] + TO_GATE + INTO_CITY + ["get emerald"] + CAP + TO_GLINDA
                     + ["open shoes", "up", "in", "drop emerald"],
    "bracelet bonus": ["get shoes"] + TO_GATE + INTO_CITY + ["w", "w", "s", "get candle", "get bracelet", "n", "w",
                                                             "in", "up", "turn candle", "get cap", "down", "out",
                                                             "e", "e", "e"] + TO_GLINDA
                      + ["open shoes", "up", "in", "drop bracelet"],
}

MAX_CARRY = 5


class Sim:
    def __init__(self, start):
        self.pos = start
        self.carried = set()
        self.objpos = {n: o[2] for n, o in OBJECTS.items()}
        self.status = {n: o[7] for n, o in OBJECTS.items()}
        self.exits = {n: dict(p[1]) for n, p in PLACES.items()}
        self.completed = []
        self.saved = 0
        self.nick = {o[1]: n for n, o in OBJECTS.items()}

    def goal_in_room(self):
        for g, gd in GOALS.items():
            if gd[4] == self.pos:
                return g
        return None

    def check_goal(self):
        g = self.goal_in_room()
        if g is None:
            return
        if all(d in self.carried for d in GOALS[g][6]):
            self.completed.append(g)

    def lit(self):
        light = PLACES[self.pos][3]
        if light == 0:
            return True
        return light in self.carried and self.status[light] == "on"

    def run(self, cmd):
        words = cmd.split()
        verb = ALIASES.get(words[0], words[0])
        if verb in DIRS:
            dest = self.exits[self.pos].get(verb, 0)
            if dest <= 0:
                raise AssertionError(f"cannot go {verb} from {self.pos} (exit {dest})")
            self.pos = dest
            return
        obj = self.nick.get(words[1]) if len(words) > 1 else None
        if len(words) > 1 and obj is None:
            raise AssertionError(f"unknown word {words[1]}")
        od = OBJECTS[obj] if obj else None
        if verb in ("get", "drop", "start"):
            assert self.lit(), f"{cmd} in the dark at {self.pos}"
        if verb == "get":
            assert self.objpos[obj] == self.pos, f"{words[1]} not in {self.pos}"
            assert "get" in od[8], f"{words[1]} not moveable"
            assert len(self.carried) < MAX_CARRY, f"carrying too much at {cmd}"
            self.carried.add(obj)
            self.objpos[obj] = 0
            self.check_goal()
        elif verb == "drop":
            assert obj in self.carried
            self.carried.remove(obj)
            self.objpos[obj] = self.pos
            if od[5] == self.pos:
                self.saved += od[4]
            self.check_goal()
        elif verb == "open":
            done = False
            for d, dest in self.exits[self.pos].items():
                if dest < 0:
                    for c in self.carried:
                        if "open" in OBJECTS[c][8] and OBJECTS[c][5] == -dest:
                            self.exits[self.pos][d] = -dest
                            done = True
            assert done, f"open failed at {self.pos}"
        elif verb == "turn":
            light = PLACES[self.pos][3]
            assert light == obj and obj in self.carried, f"turn {words[1]} not possible at {self.pos}"
            self.status[obj] = "off" if self.status[obj] == "on" else "on"
            assert self.status[obj] == "on", f"turn {words[1]} switched the light OFF at {self.pos}"
        elif verb == "start":
            assert self.objpos[obj] == self.pos or obj in self.carried, f"{words[1]} not here"
            assert "start" in od[8]
            g = self.goal_in_room()
            assert g is not None, f"no goal in room {self.pos}"
            deps = GOALS[g][6]
            missing = [OBJECTS[d][1] for d in deps if d not in self.carried]
            assert not missing, f"goal {g} missing {missing}"
            self.completed.append(g)
        else:
            raise AssertionError(f"verb {verb} not modelled")


def check_data():
    errors = []
    nicks = [o[1] for o in OBJECTS.values()]
    if len(nicks) != len(set(nicks)):
        errors.append("duplicate nicknames")
    for n in nicks:
        if n in RESERVED:
            errors.append(f"reserved nickname {n}")
        if n != n.lower() or not n.isalpha():
            errors.append(f"nickname {n} must be one lower-case word")
    if sorted(OBJECTS) != list(range(1, len(OBJECTS) + 1)):
        errors.append("objects not 1..N")
    if sorted(PLACES) != list(range(1, len(PLACES) + 1)):
        errors.append("places not 1..N")
    for num, p in PLACES.items():
        for d, dest in p[1].items():
            if d not in DIRS:
                errors.append(f"place {num} unknown direction {d}")
            if abs(dest) not in PLACES:
                errors.append(f"place {num} exit {d} -> {dest}")
            if dest < 0 and not any("open" in o[8] and "get" in o[8] and o[5] == -dest for o in OBJECTS.values()):
                errors.append(f"no opener for {num}->{-dest}")
        if p[3]:
            lo = OBJECTS[p[3]]
            if "turn" not in lo[8] or "get" not in lo[8] or lo[7] != "off":
                errors.append(f"light for {num} is not get,turn,off")
            if not p[0].startswith(("in ", "on ", "at ")):
                errors.append(f"dark place {num} name must start with in/on/at")
    rooms = [g[4] for g in GOALS.values()]
    if len(rooms) != len(set(rooms)):
        errors.append("two goals in one room")
    for g, gd in GOALS.items():
        o = OBJECTS[gd[5]]
        if "start" not in o[8] or o[2] != gd[4] or "get" in o[8]:
            errors.append(f"goal {g} object must be a fixed startable in its room")
        for d in gd[6]:
            if "get" not in OBJECTS[d][8]:
                errors.append(f"goal {g} dep {d} not moveable")
    startables = [n for n, o in OBJECTS.items() if "start" in o[8]]
    if sorted(startables) != sorted(g[5] for g in GOALS.values()):
        errors.append("every startable object must be a goal object")
    if sum(1 for g in GOALS.values() if g[1]) != FINISH_GOALS:
        errors.append(f"need {FINISH_GOALS} finishing goals")
    # A bonus drop place must not be a goal room (a drop there runs the goal check).
    for n, o in OBJECTS.items():
        if o[4] and o[5] in rooms:
            errors.append(f"bonus drop of object {n} is in goal room {o[5]}")
    # reachability with all locks open
    for s in START_PLACES:
        seen, todo = {s}, [s]
        while todo:
            c = todo.pop()
            for dest in PLACES[c][1].values():
                if abs(dest) not in seen:
                    seen.add(abs(dest))
                    todo.append(abs(dest))
        if len(seen) != len(PLACES):
            errors.append(f"from start {s} unreachable: {sorted(set(PLACES) - seen)}")
    for n, o in OBJECTS.items():
        if o[2] not in PLACES:
            errors.append(f"object {n} in unknown place")
    return errors


def main():
    errs = check_data()
    for start, route in ROUTE_TO_HUB.items():
        sim = Sim(start)
        try:
            for c in route:
                sim.run(c)
            assert sim.pos == HUB, f"route from {start} ends at {sim.pos}"
            assert not sim.completed
        except AssertionError as e:
            errs.append(f"route from {start}: {e}")
    for g, cmds in WALKTHROUGHS.items():
        sim = Sim(HUB)
        try:
            for c in cmds:
                sim.run(c)
            assert sim.completed == [g], f"completed {sim.completed}, expected [{g}]"
        except AssertionError as e:
            errs.append(f"walkthrough {g}: {e} (at pos {sim.pos}, carrying {sorted(OBJECTS[c][1] for c in sim.carried)})")
    for name, cmds in EXTRA_SCENARIOS.items():
        sim = Sim(HUB)
        try:
            for c in cmds:
                sim.run(c)
            assert sim.saved == 50, f"saved {sim.saved}"
            assert not sim.completed, f"completed {sim.completed}"
        except AssertionError as e:
            errs.append(f"{name}: {e} (at pos {sim.pos})")
    if errs:
        print("ERRORS:")
        for e in errs:
            print(" -", e)
        sys.exit(1)
    print(f"OK: {len(PLACES)} places, {len(OBJECTS)} objects, {len(GOALS)} goals; all routes and walkthroughs pass")
    for g, cmds in WALKTHROUGHS.items():
        sim = Sim(HUB)
        mx = 0
        for c in cmds:
            sim.run(c)
            mx = max(mx, len(sim.carried))
        print(f"  walkthrough {g}: {len(cmds)} commands, max carried {mx}")
    if "--md" in sys.argv:
        print_md()


def print_md():
    print("\nPLACES")
    print("| # | Place | Exits | Points | Dark (light) |")
    print("| :- | :--- | :--- | :- | :--- |")
    for n, p in PLACES.items():
        ex = ", ".join(f"{d} {abs(v)}" + (" (locked)" if v < 0 else "") for d, v in p[1].items())
        dark = f"dark (`{OBJECTS[p[3]][1]}`)" if p[3] else ""
        print(f"| {n} | {p[0]} | {ex} | {p[2]} | {dark} |")
    print("\nOBJECTS")
    print("| # | Object name | Nickname | Loc | Wt | Pts drop | Drop/open place | Pts take | Status | Verbs |")
    print("| :- | :--- | :--- | :- | :- | :- | :- | :- | :--- | :--- |")
    for n, o in OBJECTS.items():
        print(f"| {n} | {o[0]} | `{o[1]}` | {o[2]} | {o[3]} | {o[4]} | {o[5]} | {o[6]} | {o[7]} | {o[8]} |")
    print("\nGOALS")
    print("| # | Mission | Ends game | Points (owner / other) | Room | Command | Items |")
    print("| :- | :--- | :- | :--- | :- | :--- | :--- |")
    for n, g in GOALS.items():
        items = ", ".join(f"{OBJECTS[d][1]} ({d})" for d in g[6])
        print(f"| {n} | {g[0]} | {'Yes' if g[1] else 'No'} | {g[2]} / {g[3]} | {g[4]} | `start {OBJECTS[g[5]][1]}` | {items} |")
    print("\nWALKTHROUGHS")
    for n, w in WALKTHROUGHS.items():
        print(f"| {n} | {', '.join(w)} |")
    for n, w in EXTRA_SCENARIOS.items():
        print(f"| Bonus: {n} | {', '.join(w)} |")


if __name__ == "__main__":
    main()
