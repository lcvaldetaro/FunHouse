"""Design model for the "Peter" FunHouse engine game.

Encodes places, objects and goals, checks them against the engine rules, simulates
every walkthrough with the engine's semantics and prints markdown tables for the plan.
Run: python3 -I peter_design.py
"""
import sys

DIRS = ["s", "n", "w", "e", "sw", "se", "nw", "ne", "up", "down", "in", "out"]

# num: (name, exits {dir: dest}, points, dark_light_obj_or_0, region)
PLACES = {
    1: ("in the Night Nursery", {"s": 2, "out": 2, "up": -13}, 5, 0, "No. 14"),
    2: ("on the Landing", {"n": 1, "e": 4, "w": 5, "down": 3}, 5, 0, "No. 14"),
    3: ("in the Hall", {"up": 2, "w": 6, "e": 7, "s": 9, "out": 9}, 5, 0, "No. 14"),
    4: ("in the Bathroom", {"w": 2, "out": 2}, 5, 0, "No. 14"),
    5: ("in Mr. Darling's Dressing Room", {"e": 2, "out": 2}, 5, 0, "No. 14"),
    6: ("in the Drawing Room", {"e": 3, "out": 3}, 5, 0, "No. 14"),
    7: ("in the Kitchen", {"w": 3, "s": 8, "out": 8}, 5, 0, "No. 14"),
    8: ("in the Back Yard", {"n": 7, "in": 7}, 5, 0, "No. 14"),
    9: ("on the Street outside No. 14", {"n": 3, "in": 3, "w": 10}, 5, 0, "No. 14"),
    10: ("on the Broad Walk in Kensington Gardens", {"e": 9, "s": 11}, 5, 0, "Kensington Gardens"),
    11: ("on the Shore of the Serpentine", {"n": 10, "e": 12}, 5, 0, "Kensington Gardens"),
    12: ("on the Island in the Serpentine", {"w": 11}, 10, 0, "Kensington Gardens"),
    13: ("over the Rooftops of London", {"down": 1, "in": 1, "up": 14}, 10, 0, "The flight"),
    14: ("among the Stars", {"down": 13, "e": 15}, 10, 0, "The flight"),
    15: ("over the Sea", {"w": 14, "down": 16}, 10, 0, "The flight"),
    16: ("on the Coral Shore of the Neverland", {"n": 17, "e": 28}, 10, 0, "The Neverland"),
    17: ("in the Wood", {"s": 16, "n": 18, "w": 25, "e": 26, "up": 24}, 5, 0, "The Neverland"),
    18: ("among the Seven Hollow Trees", {"s": 17, "w": 22, "e": 23, "down": 19}, 10, 0, "The Neverland"),
    19: ("in a Hollow Tree", {"up": 18, "down": 20}, 10, 1, "The Neverland"),  # light: night-light (obj 1)
    20: ("in the Home Under the Ground", {"up": 19, "n": 21}, 15, 0, "The Neverland"),
    21: ("at Tink's Little Room", {"s": 20}, 10, 0, "The Neverland"),
    22: ("in the Clearing", {"e": 18}, 10, 0, "The Neverland"),
    23: ("on the Mysterious River", {"w": 18, "s": 27}, 10, 0, "The Neverland"),
    24: ("in the Fairy Treetops", {"down": 17, "up": 15}, 10, 0, "The Neverland"),
    25: ("on the Pirates' Trail", {"e": 17, "s": 32}, 5, 0, "The Neverland"),
    26: ("in the Wolf Valley", {"w": 17}, 10, 0, "The Neverland"),
    27: ("on the Crocodile's Mud Bank", {"n": 23}, 10, 0, "The Neverland"),
    28: ("on the Shore of the Mermaids' Lagoon", {"w": 16, "e": 29, "down": -30}, 10, 0, "Mermaids' Lagoon"),
    29: ("on Marooners' Rock", {"w": 28, "n": 31}, 10, 0, "Mermaids' Lagoon"),
    30: ("in the Coral Caves", {"up": 28}, 15, 49, "Mermaids' Lagoon"),  # light: lantern
    31: ("on the Neverbird's Nest", {"s": 29}, 10, 0, "Mermaids' Lagoon"),
    32: ("at Kidd's Creek", {"n": 25, "up": -33}, 10, 0, "Kidd's Creek and the Jolly Roger"),
    33: ("on the Deck of the Jolly Roger", {"out": 32, "down": 37, "w": 35, "e": 36, "n": 34, "up": 39}, 15, 0, "Kidd's Creek and the Jolly Roger"),
    34: ("on the Quarterdeck", {"s": 33}, 10, 0, "Kidd's Creek and the Jolly Roger"),
    35: ("in Hook's Cabin", {"e": 33, "out": 33}, 15, 49, "Kidd's Creek and the Jolly Roger"),
    36: ("in the Galley", {"w": 33, "out": 33}, 10, 0, "Kidd's Creek and the Jolly Roger"),
    37: ("in the Hold", {"up": 33, "e": 38}, 10, 49, "Kidd's Creek and the Jolly Roger"),
    38: ("in the Powder Magazine", {"w": 37}, 15, 49, "Kidd's Creek and the Jolly Roger"),
    39: ("in the Crow's Nest", {"down": 33}, 10, 0, "Kidd's Creek and the Jolly Roger"),
}

START_PLACES = [1, 10, 20, 28]

# num: (name, nickname, location, weight, pts_drop, place_drop_open, pts_take, status, verbs)
OBJECTS = {
    1: ("a nursery night-light", "nightlight", 1, 1, 0, 0, 5, "off", "get,turn"),
    2: ("Peter's shadow", "shadow", 1, 1, 0, 0, 10, "", "get"),
    3: ("the nursery window", "window", 1, 0, 0, 0, 0, "", "start"),
    4: ("a row of three little beds", "beds", 1, 0, 0, 0, 0, "", ""),
    5: ("the chest of drawers", "chest", 1, 0, 0, 0, 0, "", ""),
    6: ("Peter Pan", "peter", 4, 0, 0, 0, 0, "", "start"),
    7: ("a cake of soap", "soap", 4, 0, 0, 0, 0, "", ""),
    8: ("Mr. Darling's alarm clock", "clock", 5, 2, 0, 33, 15, "closed", "get,open"),
    9: ("a bottle of Mr. Darling's medicine", "medicine", 5, 1, 0, 0, 5, "", "get,read"),
    10: ("Mr. Darling's tie", "tie", 5, 0, 0, 0, 0, "", ""),
    11: ("Mrs. Darling", "darling", 6, 0, 0, 0, 0, "", ""),
    12: ("Wendy's needle and thread", "needle", 6, 1, 0, 0, 5, "", "get"),
    13: ("Liza the maid", "liza", 7, 0, 0, 0, 0, "", ""),
    14: ("a juicy mutton bone", "bone", 7, 1, 0, 0, 5, "", "get"),
    15: ("Nana", "nana", 8, 0, 0, 0, 0, "", ""),
    16: ("Nana's kennel", "kennel", 8, 0, 0, 0, 0, "", "start"),
    17: ("a ring of fairies", "fairies", 10, 0, 0, 0, 0, "", ""),
    18: ("Solomon Caw", "solomon", 12, 0, 0, 0, 0, "", ""),
    19: ("Peter's thrush's-nest boat", "boat", 12, 0, 0, 0, 0, "", ""),
    20: ("a pinch of fairy dust", "dust", 12, 1, 0, 13, 15, "closed", "get,open"),
    21: ("John's tall hat", "hat", 16, 1, 0, 0, 10, "", "get"),
    22: ("a ring of seven hollow trees", "trees", 18, 0, 0, 0, 0, "", ""),
    23: ("a huge mushroom", "mushroom", 18, 0, 0, 0, 0, "", ""),
    24: ("the Never tree", "tree", 20, 0, 0, 0, 0, "", ""),
    25: ("the band of Lost Boys", "boys", 20, 0, 0, 0, 0, "", ""),
    26: ("Tootles", "tootles", 20, 0, 0, 0, 0, "", ""),
    27: ("John Darling", "john", 20, 0, 0, 0, 0, "", ""),
    28: ("Michael Darling", "michael", 20, 0, 0, 0, 0, "", ""),
    29: ("Wendy's examination paper", "paper", 20, 1, 0, 0, 10, "", "get,read"),
    30: ("Tootles's old shoe", "shoe", 20, 1, 0, 0, 5, "", "get"),
    31: ("Peter's set of pipes", "pipes", 20, 1, 0, 30, 10, "closed", "get,open"),
    32: ("Tink", "tink", 21, 0, 0, 0, 0, "", "start"),
    33: ("the little house", "house", 22, 0, 0, 0, 0, "", "start"),
    34: ("Wendy", "wendy", 22, 0, 0, 0, 0, "", ""),
    35: ("an acorn button on a chain", "button", 22, 1, 50, 1, 5, "", "get"),
    36: ("a cluster of fairy nests", "nests", 24, 0, 0, 0, 0, "", ""),
    37: ("Michael's kite", "kite", 24, 2, 0, 0, 10, "", "get"),
    38: ("a pack of wolves", "wolves", 26, 0, 0, 0, 0, "", ""),
    39: ("the crocodile", "crocodile", 27, 0, 0, 0, 0, "", ""),
    40: ("a family of mermaids", "mermaids", 28, 0, 0, 0, 0, "", ""),
    41: ("the way down to the coral caves", "caves", 28, 0, 0, 0, 0, "", ""),
    42: ("Tiger Lily", "tigerlily", 29, 0, 0, 0, 0, "", "start"),
    43: ("the pirates' dinghy", "dinghy", 29, 0, 0, 0, 0, "", ""),
    44: ("a sailor's knife", "knife", 30, 1, 0, 0, 10, "", "get"),
    45: ("the Neverbird", "neverbird", 31, 0, 0, 0, 0, "", ""),
    46: ("the Neverbird's floating nest", "nest", 31, 0, 0, 0, 0, "", "start"),
    47: ("a clutch of Neverbird eggs", "eggs", 31, 0, 0, 0, 0, "", ""),
    48: ("the rope ladder", "ladder", 32, 0, 0, 0, 0, "", ""),
    49: ("a pirate's lantern", "lantern", 32, 2, 0, 0, 5, "off", "get,turn"),
    50: ("Gentleman Starkey's hat", "tarpaulin", 32, 1, 0, 0, 10, "", "get"),
    51: ("the Jolly Roger", "ship", 32, 0, 0, 0, 0, "", ""),
    52: ("the plank", "plank", 33, 0, 0, 0, 0, "", "start"),
    53: ("a crowd of pirates", "pirates", 33, 0, 0, 0, 0, "", ""),
    54: ("the black flag", "flag", 33, 0, 0, 0, 0, "", ""),
    55: ("Captain James Hook", "hook", 34, 0, 0, 0, 0, "", ""),
    56: ("Long Tom", "longtom", 34, 0, 0, 0, 0, "", ""),
    57: ("Hook's cigar-holder", "cigars", 35, 0, 0, 0, 0, "", ""),
    58: ("a ring of keys", "keys", 35, 1, 0, 0, 15, "", "get"),
    59: ("Smee", "smee", 36, 0, 0, 0, 0, "", ""),
    60: ("Smee's sewing machine", "machine", 36, 0, 0, 0, 0, "", ""),
    61: ("Smee's bucket", "bucket", 36, 2, 0, 0, 5, "", "get"),
    62: ("Hook's burning fuse", "fuse", 38, 0, 0, 0, 0, "", "start"),
    63: ("a row of powder barrels", "barrels", 38, 0, 0, 0, 0, "", ""),
    64: ("a piece of eight", "coin", 39, 1, 50, 5, 10, "", "get"),
}

# num: (name, finish, pts_owner, pts_other, location, object, deps)
GOALS = {
    1: ("defeat Captain Hook on the Jolly Roger", True, 400, 70, 33, 52, [8, 58]),
    2: ("save Tiger Lily on Marooners' Rock", True, 350, 60, 29, 42, [37, 44]),
    3: ("bring the children home to Mrs. Darling", True, 400, 70, 1, 3, [20, 29]),
    4: ("give the Lost Boys a mother", True, 350, 60, 22, 33, [21, 30]),
    5: ("sew Peter's shadow back on", False, 100, 20, 4, 6, [2, 12]),
    6: ("save the Neverbird's eggs", False, 100, 20, 31, 46, [50]),
    7: ("keep Tink's light from going out", False, 150, 30, 21, 32, [1]),
    8: ("put out Hook's fuse before the Jolly Roger blows up", False, 150, 30, 38, 62, [61, 49]),
    9: ("make it up to Nana", False, 100, 20, 8, 16, [14, 9]),
}

RESERVED = set("""n s e w look get drop dig open close unlock read load save start turn take leave restore help
inventory where enter quit north south east west in out up down sw se nw ne score ask list grab initialize kill
fight arrest repair fix battle move go inside outside goal goals players places the an a on of off from to heavy
golden iron plastic wooden small old yellow ancient name names game yes no am i exit vocabulary please""".split())

ALIASES = {"north": "n", "south": "s", "east": "e", "west": "w"}

# Route from each start place to the hub (Night Nursery). No gets on the way.
ROUTE_TO_HUB = {
    1: [],
    10: ["e", "in", "up", "n"],
    20: ["up", "up", "s", "up", "up", "w", "down", "down"],
    28: ["w", "n", "up", "up", "w", "down", "down"],
}

# Nursery -> Coral Shore, collecting the fairy dust on the way.
FLY = ["s", "down", "out", "w", "s", "e", "get dust", "w", "n", "e", "in", "up", "n", "open window",
       "up", "up", "e", "down"]

WALKTHROUGHS = {
    1: ["s", "w", "get clock", "e", "n"] + FLY + ["n", "w", "s", "get lantern", "open ladder", "up", "w",
        "turn lantern", "get keys", "e", "start plank"],
    2: FLY + ["n", "w", "s", "get lantern", "n", "e", "n", "down", "down", "get pipes", "up", "up", "s", "up",
              "get kite", "down", "s", "e", "open caves", "down", "turn lantern", "get knife", "up", "e",
              "start tigerlily"],
    3: FLY + ["n", "n", "down", "down", "get paper", "up", "up", "s", "up", "up", "w", "down", "down",
              "start window"],
    4: FLY + ["get hat", "n", "n", "down", "down", "get shoe", "up", "up", "w", "start house"],
    5: ["get shadow", "s", "down", "w", "get needle", "e", "up", "e", "start peter"],
    6: FLY + ["n", "w", "s", "get tarpaulin", "n", "e", "s", "e", "e", "n", "start nest"],
    7: ["get nightlight"] + FLY + ["n", "n", "down", "turn nightlight", "down", "n", "start tink"],
    8: ["s", "w", "get clock", "e", "n"] + FLY + ["n", "w", "s", "get lantern", "open ladder", "up", "e",
        "get bucket", "w", "down", "turn lantern", "e", "start fuse"],
    9: ["s", "w", "get medicine", "e", "down", "e", "get bone", "s", "start kennel"],
}

EXTRA_SCENARIOS = {
    "acorn button bonus": FLY + ["n", "n", "w", "get button", "e", "s", "up", "up", "w", "down", "down",
                                 "drop button"],
    "piece of eight bonus": ["s", "w", "get clock", "e", "n"] + FLY + ["n", "w", "s", "open ladder", "up", "up",
                             "get coin", "down", "out", "n", "e", "up", "up", "w", "down", "down", "s", "w",
                             "drop coin"],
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
    if sorted(OBJECTS) != list(range(1, len(OBJECTS) + 1)):
        errors.append("objects not 1..N")
    if sorted(PLACES) != list(range(1, len(PLACES) + 1)):
        errors.append("places not 1..N")
    for num, p in PLACES.items():
        for d, dest in p[1].items():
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
    if sum(1 for g in GOALS.values() if g[1]) != 4:
        errors.append("need 4 finishing goals")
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
    # every object location exists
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
            assert sim.pos == 1, f"route from {start} ends at {sim.pos}"
            assert not sim.completed
        except AssertionError as e:
            errs.append(f"route from {start}: {e}")
    for g, cmds in WALKTHROUGHS.items():
        sim = Sim(1)
        try:
            for c in cmds:
                sim.run(c)
            assert sim.completed == [g], f"completed {sim.completed}, expected [{g}]"
        except AssertionError as e:
            errs.append(f"walkthrough {g}: {e} (at pos {sim.pos}, carrying {sorted(OBJECTS[c][1] for c in sim.carried)})")
    for name, cmds in EXTRA_SCENARIOS.items():
        sim = Sim(1)
        try:
            for c in cmds:
                sim.run(c)
            assert sim.saved == 50, f"saved {sim.saved}"
        except AssertionError as e:
            errs.append(f"{name}: {e} (at pos {sim.pos})")
    if errs:
        print("ERRORS:")
        for e in errs:
            print(" -", e)
        sys.exit(1)
    print(f"OK: {len(PLACES)} places, {len(OBJECTS)} objects, {len(GOALS)} goals; all routes and walkthroughs pass")
    # max carried per walkthrough
    for g, cmds in WALKTHROUGHS.items():
        sim = Sim(1)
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
        dark = f"dark ({OBJECTS[p[3]][1]}, obj {p[3]})" if p[3] else ""
        print(f"| {n} | {p[0]} | {ex} | {p[2]} | {dark} |")
    print("\nOBJECTS")
    print("| # | Object name | Nickname | Loc | Wt | Pts drop | Drop/open place | Pts take | Status | Verbs |")
    print("| :- | :--- | :--- | :- | :- | :- | :- | :- | :--- | :--- |")
    for n, o in OBJECTS.items():
        print(f"| {n} | {o[0]} | `{o[1]}` | {o[2]} | {o[3]} | {o[4]} | {o[5]} | {o[6]} | {o[7]} | {o[8]} |")
    print("\nSIZE CSV columns")
    for n, p in PLACES.items():
        row = [str(p[1].get(d, 0)) for d in DIRS]
        print(n, ",".join(row))


if __name__ == "__main__":
    main()
