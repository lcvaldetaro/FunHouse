"""Design model for the "Winnie's Hunny" FunHouse engine game.

Encodes places, objects and goals, checks them against the engine rules, simulates
every walkthrough with the engine's semantics and prints markdown tables for the plan.
The simulator part is a copy of ../../peter_game/tools/peter_design.py.
Run: python3 -B winnie_design.py [--md]
"""
import sys

DIRS = ["s", "n", "w", "e", "sw", "se", "nw", "ne", "up", "down", "in", "out"]

# num: (name, exits {dir: dest}, points, dark_light_obj_or_0, region)
PLACES = {
    1: ("in Pooh's House", {"s": 2, "out": 2}, 5, 0, "Pooh's part of the Forest"),
    2: ("at Pooh's Thoughtful Spot", {"n": 1, "in": 1, "e": 3, "w": 8, "s": 16, "se": 5, "sw": 7}, 5, 0, "Pooh's part of the Forest"),
    3: ("at the Floody Place", {"w": 2, "e": -4}, 10, 0, "Pooh's part of the Forest"),
    4: ("in Piglet's House", {"w": 3, "out": 3}, 15, 0, "Pooh's part of the Forest"),
    5: ("at the Foot of the Bee Tree", {"nw": 2, "e": 6}, 10, 0, "Pooh's part of the Forest"),
    6: ("in the Muddy Place", {"w": 5}, 5, 0, "Pooh's part of the Forest"),
    7: ("in the Larch Spinney", {"ne": 2, "n": 7, "s": 7, "e": 7, "w": 7}, 5, 0, "Pooh's part of the Forest"),
    8: ("in the Hundred Acre Wood", {"e": 2, "n": 9, "w": 11, "s": 13}, 5, 0, "The Hundred Acre Wood"),
    9: ("at The Chestnuts", {"s": 8, "in": 10}, 10, 0, "The Hundred Acre Wood"),
    10: ("in Owl's House", {"out": 9}, 15, 0, "The Hundred Acre Wood"),
    11: ("at Christopher Robin's House", {"e": 8, "n": 12, "up": 24}, 10, 0, "The Hundred Acre Wood"),
    12: ("at the Party Table", {"s": 11}, 15, 0, "The Hundred Acre Wood"),
    13: ("at Rabbit's Front Door", {"n": 8, "in": 14, "down": 14, "e": 15}, 5, 0, "Rabbit's and Kanga's"),
    14: ("in Rabbit's House", {"out": 13, "up": 13}, 10, 0, "Rabbit's and Kanga's"),
    15: ("at the Sandy Pit", {"w": 13, "s": 17}, 10, 0, "Rabbit's and Kanga's"),
    16: ("at the Six Pine Trees", {"n": 2, "s": 18, "e": 17}, 10, 0, "Eeyore's part of the Forest"),
    17: ("at Kanga's House", {"n": 15, "w": 16}, 10, 0, "Rabbit's and Kanga's"),
    18: ("at Eeyore's Gloomy Place", {"n": 16, "e": 19, "s": 20}, 10, 0, "Eeyore's part of the Forest"),
    19: ("at the Thistly Corner", {"w": 18, "e": 21}, 10, 0, "Eeyore's part of the Forest"),
    20: ("at Pooh Corner", {"n": 18}, 10, 0, "Eeyore's part of the Forest"),
    21: ("on the Bank of the Stream", {"w": 19, "n": 22, "e": 23}, 5, 0, "The stream"),
    22: ("on Poohsticks Bridge", {"s": 21}, 10, 0, "The stream"),
    23: ("at the North Pole", {"w": 21}, 15, 0, "The stream"),
    24: ("at the Enchanted Place on Galleons Lap", {"down": 11}, 15, 0, "The Hundred Acre Wood"),
}

START_PLACES = [1, 11, 14, 21]

# num: (name, nickname, location, weight, pts_drop, place_drop_open, pts_take, status, verbs)
OBJECTS = {
    1: ("Pooh's honey cupboard", "cupboard", 1, 0, 0, 0, 0, "", ""),
    2: ("Pooh's last jar of HUNNY", "hunny", 1, 1, 0, 0, 10, "", "get"),
    3: ("an empty honey jar", "jar", 1, 1, 0, 0, 5, "", "get"),
    4: ("a bottle with a message", "bottle", 1, 1, 0, 0, 10, "", "get,read"),
    5: ("Tigger", "tigger", 1, 0, 0, 0, 0, "", "start"),
    6: ("the name over the door", "sanders", 1, 0, 0, 0, 0, "", ""),
    7: ("a lot of water", "water", 3, 0, 0, 0, 0, "", ""),
    8: ("Piglet", "piglet", 4, 0, 0, 0, 0, "", "start"),
    9: ("a broken board", "sign", 4, 0, 0, 0, 0, "", ""),
    10: ("a heap of haycorns", "haycorns", 4, 0, 0, 0, 0, "", ""),
    11: ("a very tall oak tree", "oak", 5, 0, 0, 0, 0, "", ""),
    12: ("a cloud of bees", "bees", 5, 0, 0, 0, 0, "", "start"),
    13: ("a prickly gorse-bush", "gorse", 5, 0, 0, 0, 0, "", ""),
    14: ("a piece of honeycomb", "honeycomb", 5, 1, 50, 1, 5, "", "get"),
    15: ("a lump of mud", "mud", 6, 1, 0, 0, 5, "", "get"),
    16: ("some tracks in the snow", "tracks", 7, 0, 0, 0, 0, "", ""),
    17: ("a crowd of old oaks", "oaks", 8, 0, 0, 0, 0, "", ""),
    18: ("Eeyore's tail", "tail", 9, 1, 0, 0, 15, "", "get"),
    19: ("two notices on the door", "notices", 9, 0, 0, 0, 0, "", ""),
    20: ("Owl", "owl", 10, 0, 0, 0, 0, "", ""),
    21: ("the letter-box", "letterbox", 10, 0, 0, 0, 0, "", "start"),
    22: ("an invitation to a party", "invitation", 10, 1, 0, 0, 10, "", "get,read"),
    23: ("Christopher Robin", "christopher", 11, 0, 0, 0, 0, "", ""),
    24: ("a hammer and some nails", "hammer", 11, 0, 0, 0, 0, "", "start"),
    25: ("Christopher Robin's umbrella", "umbrella", 11, 2, 0, 4, 15, "closed", "get,open"),
    26: ("a blue balloon", "balloon", 11, 1, 0, 0, 10, "", "get"),
    27: ("a note on the door", "note", 11, 1, 0, 0, 5, "", "get,read"),
    28: ("a long party table", "table", 12, 0, 0, 0, 0, "", "start"),
    29: ("Rabbit's front door", "door", 13, 0, 0, 0, 0, "", ""),
    30: ("some of Rabbit's friends-and-relations", "relations", 13, 0, 0, 0, 0, "", ""),
    31: ("Rabbit", "rabbit", 14, 0, 0, 0, 0, "", "start"),
    32: ("a ball of string", "string", 14, 1, 0, 0, 5, "", "get"),
    33: ("a tin of condensed milk", "milk", 14, 1, 50, 1, 5, "", "get"),
    34: ("Small, a very small beetle", "beetle", 15, 1, 0, 0, 10, "", "get"),
    35: ("a very deep pit", "pit", 16, 0, 0, 0, 0, "", "start"),
    36: ("six pine trees", "pines", 16, 0, 0, 0, 0, "", ""),
    37: ("Kanga", "kanga", 17, 0, 0, 0, 0, "", ""),
    38: ("a bottle of Extract of Malt", "malt", 17, 1, 0, 0, 10, "", "get"),
    39: ("a boggy patch", "bog", 18, 0, 0, 0, 0, "", ""),
    40: ("a small piece of damp rag", "rag", 18, 1, 0, 0, 10, "", "get"),
    41: ("Eeyore", "eeyore", 19, 0, 0, 0, 0, "", "start"),
    42: ("a patch of thistles", "thistles", 19, 0, 0, 0, 0, "", ""),
    43: ("a heap of sticks", "sticks", 20, 0, 0, 0, 0, "", ""),
    44: ("the stream", "stream", 21, 0, 0, 0, 0, "", ""),
    45: ("a long pole", "pole", 21, 2, 0, 0, 15, "", "get"),
    46: ("the old wooden bridge", "bridge", 22, 0, 0, 0, 0, "", ""),
    47: ("a fir-cone", "fircone", 22, 1, 0, 0, 5, "", "get"),
    48: ("Roo", "roo", 23, 0, 0, 0, 0, "", "start"),
    49: ("a circle of trees", "circle", 24, 0, 0, 0, 0, "", ""),
}

# num: (name, finish, pts_owner, pts_other, location, object, deps)
GOALS = {
    1: ("rescue Piglet from the flood", True, 400, 70, 4, 8, [4, 25]),
    2: ("find the North Pole", True, 400, 70, 23, 48, [45, 2]),
    3: ("give Eeyore a happy birthday", True, 350, 60, 19, 41, [3, 40]),
    4: ("go to Christopher Robin's party", True, 350, 60, 12, 28, [22]),
    5: ("fool the bees with a blue balloon", False, 150, 30, 5, 12, [26, 15]),
    6: ("give Eeyore back his tail", False, 100, 20, 11, 24, [18]),
    7: ("catch a Heffalump at the Six Pine Trees", False, 150, 30, 16, 35, [2]),
    8: ("find Small for Rabbit", False, 100, 20, 14, 31, [34]),
    9: ("find a breakfast that Tiggers like", False, 100, 20, 1, 5, [38]),
    10: ("get Owl and Piglet out of Owl's fallen house", False, 150, 30, 10, 21, [32]),
}

RESERVED = set("""n s e w look get drop dig open close unlock read load save start turn take leave restore help
inventory where enter quit north south east west in out up down sw se nw ne southwest southeast northwest northeast
score ask list grab initialize kill fight arrest repair fix battle move go inside outside goal goals players places
the an a on of off from to heavy golden iron plastic wooden small old yellow ancient name names game yes no am i exit
vocabulary please""".split())

ALIASES = {
    "north": "n", "south": "s", "east": "e", "west": "w",
    "southwest": "sw", "southeast": "se", "northwest": "nw", "northeast": "ne",
}

# Route from each start place to the hub (Pooh's House). No gets on the way.
ROUTE_TO_HUB = {
    1: [],
    11: ["e", "e", "n"],
    14: ["out", "n", "e", "n"],
    21: ["w", "w", "n", "n", "n"],
}

WALKTHROUGHS = {
    1: ["get bottle", "s", "w", "w", "get umbrella", "e", "e", "e", "open umbrella", "e", "start piglet"],
    2: ["get hunny", "s", "s", "s", "e", "e", "get pole", "e", "start roo"],
    3: ["get jar", "s", "s", "s", "get rag", "e", "start eeyore"],
    4: ["s", "w", "n", "in", "get invitation", "out", "s", "w", "n", "start table"],
    5: ["s", "w", "w", "get balloon", "e", "e", "se", "e", "get mud", "w", "start bees"],
    6: ["s", "w", "n", "get tail", "s", "w", "start hammer"],
    7: ["get hunny", "s", "s", "start pit"],
    8: ["s", "w", "s", "e", "get beetle", "w", "in", "start rabbit"],
    9: ["s", "w", "s", "e", "s", "get malt", "n", "w", "n", "e", "n", "start tigger"],
    10: ["s", "w", "s", "in", "get string", "out", "n", "n", "in", "start letterbox"],
}

EXTRA_SCENARIOS = {
    "honeycomb bonus": ["s", "se", "get honeycomb", "nw", "n", "drop honeycomb"],
    "condensed milk bonus": ["s", "w", "s", "in", "get milk", "out", "n", "e", "n", "drop milk"],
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
