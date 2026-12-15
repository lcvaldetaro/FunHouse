"""Design model for the "Nutcracker and the Mouse King" FunHouse engine game.

Encodes places, objects and goals, checks them against the engine rules, simulates
every walkthrough with the engine's semantics and prints markdown tables for the plan.
The simulator part is a copy of ../../winnie_game/tools/winnie_design.py, with two changes:
five finish missions, and get/drop/start refused in a dark place that is not lit.
Run: python3 -B nutcracker_design.py [--md]
"""
import sys

DIRS = ["s", "n", "w", "e", "sw", "se", "nw", "ne", "up", "down", "in", "out"]

HOUSE = "The Stahlbaum house"
MICE = "Under the floorboards"
TALE = "Long ago: the Tale of the Hard Nut"
DOLLS = "The Doll Kingdom"

CANDLE = 1
LANTERN = 52

# num: (name, exits {dir: dest}, points, dark_light_obj_or_0, region)
PLACES = {
    1: ("in the Christmas Parlour", {"n": 5, "e": 2, "w": 3, "s": 4}, 5, 0, HOUSE),
    2: ("at the Glass Toy Cabinet", {"w": 1, "down": 14}, 10, 0, HOUSE),
    3: ("at the Tall Clock", {"e": 1, "in": 19}, 10, 0, HOUSE),
    4: ("in the Dining Room", {"n": 1, "e": 10}, 5, 0, HOUSE),
    5: ("in the Hall", {"s": 1, "up": 6, "w": 11, "n": 12, "in": -30}, 5, 0, HOUSE),
    6: ("on the Stairs", {"down": 5, "n": 7, "e": 8, "w": 9}, 5, 0, HOUSE),
    7: ("in Marie's Bedroom", {"s": 6}, 5, 0, HOUSE),
    8: ("in Fritz's Room", {"w": 6}, 10, 0, HOUSE),
    9: ("in Louise's Room", {"e": 6}, 10, 0, HOUSE),
    10: ("in the Kitchen", {"w": 4}, 5, 0, HOUSE),
    11: ("in Doctor Stahlbaum's Study", {"e": 5}, 10, 0, HOUSE),
    12: ("at the Front Door", {"s": 5, "in": 5, "e": 13}, 5, 0, HOUSE),
    13: ("in Godfather Drosselmeier's Workshop", {"w": 12, "out": 12}, 15, 0, HOUSE),
    14: ("in the Mouse Hole", {"up": 2, "e": 15}, 15, CANDLE, MICE),
    15: ("in the Mouse Tunnels", {"w": 14, "n": 16, "e": 17}, 10, CANDLE, MICE),
    16: ("in the Mouse Larder", {"s": 15}, 10, CANDLE, MICE),
    17: ("at the Mouse Guards' Post", {"w": 15, "down": 18}, 10, CANDLE, MICE),
    18: ("in the Mouse King's Hall", {"up": 17}, 20, CANDLE, MICE),
    19: ("inside the Tall Clock", {"out": 3, "down": 20}, 15, 0, TALE),
    20: ("at the Palace Gate", {"up": 19, "n": 21, "w": 27}, 10, 0, TALE),
    21: ("in the King's Throne Room", {"s": 20, "e": 22, "w": 24, "n": 25}, 10, 0, TALE),
    22: ("in the Royal Kitchen", {"w": 21, "down": 23}, 10, 0, TALE),
    23: ("in the Hole under the Kitchen Hearth", {"up": 22}, 20, LANTERN, TALE),
    24: ("in Princess Pirlipat's Nursery", {"e": 21}, 15, 0, TALE),
    25: ("in the Court Clockmaker's Workroom", {"s": 21, "up": 26}, 10, 0, TALE),
    26: ("at the top of the Court Astronomer's Tower", {"down": 25}, 15, 0, TALE),
    27: ("on the Long Road of Fifteen Years", {"e": 20, "w": 28, "n": 27, "s": 27, "nw": 27, "ne": 27}, 5, 0, TALE),
    28: ("at the Gate of Nuremberg", {"e": 27, "in": 29}, 10, 0, TALE),
    29: ("in the Workshop of Christoph Zacharias Drosselmeier", {"out": 28}, 15, 0, TALE),
    30: ("inside the Old Wardrobe", {"out": 5, "up": 31}, 15, 0, DOLLS),
    31: ("on Candy Meadow", {"down": 30, "n": 32}, 10, 0, DOLLS),
    32: ("at the Almond-and-Raisin Gate", {"s": 31, "n": 33}, 10, 0, DOLLS),
    33: ("in the Christmas Wood", {"s": 32, "e": 34}, 10, 0, DOLLS),
    34: ("by the Orange Brook", {"w": 33, "e": 35}, 5, 0, DOLLS),
    35: ("on the Bank of the Lemonade River", {"w": 34, "n": 36, "e": 37}, 5, 0, DOLLS),
    36: ("at Orgeat Lake", {"s": 35}, 10, 0, DOLLS),
    37: ("in Gingerbread Town", {"w": 35, "e": 38}, 10, 0, DOLLS),
    38: ("in Bonbon Town", {"w": 37, "e": 39}, 10, 0, DOLLS),
    39: ("on Rose Lake", {"w": 38, "e": 40}, 10, 0, DOLLS),
    40: ("in the Market Square of Confectionville", {"w": 39, "n": 41}, 10, 0, DOLLS),
    41: ("in the Great Hall of the Marzipan Castle", {"s": 40, "e": 42, "up": 43}, 15, 0, DOLLS),
    42: ("in the Castle Kitchen", {"w": 41}, 15, 0, DOLLS),
    43: ("at the top of the Marzipan Tower", {"down": 41}, 15, 0, DOLLS),
}

START_PLACES = [1, 7, 11, 12]

# num: (name, nickname, location, weight, pts_drop, place_drop_open, pts_take, status, verbs)
OBJECTS = {
    # The Stahlbaum house
    1: ("a wax candle", "candle", 4, 1, 0, 0, 5, "off", "get,turn"),
    2: ("the Christmas tree", "tree", 1, 0, 0, 0, 0, "", ""),
    3: ("Fritz", "fritz", 1, 0, 0, 0, 0, "", "start"),
    4: ("Godfather Drosselmeier's castle", "castle", 1, 0, 0, 0, 0, "", ""),
    5: ("the Nutcracker", "nutcracker", 2, 0, 0, 0, 0, "", "start"),
    6: ("the glass toy cabinet", "cabinet", 2, 0, 0, 0, 0, "", ""),
    7: ("Miss Clara, a new doll", "clara", 2, 0, 0, 0, 0, "", ""),
    8: ("the tall clock", "clock", 3, 0, 0, 0, 0, "", ""),
    9: ("a gilt owl", "owl", 3, 0, 0, 0, 0, "", ""),
    10: ("a dish of sugarplums", "sugarplums", 4, 1, 0, 0, 5, "", "get"),
    11: ("some gingerbread men", "gingerbread", 4, 1, 0, 0, 5, "", "get"),
    12: ("the Christmas table", "table", 4, 0, 0, 0, 0, "", ""),
    13: ("the old wardrobe", "wardrobe", 5, 0, 0, 0, 0, "", ""),
    14: ("a toy drum", "drum", 6, 1, 0, 0, 10, "", "get"),
    15: ("Marie's left shoe", "shoe", 7, 1, 0, 0, 10, "", "get"),
    16: ("Marie's bed", "bed", 7, 0, 0, 0, 0, "", ""),
    17: ("Fritz's hussars", "hussars", 8, 0, 0, 0, 0, "", "start"),
    18: ("a little silver sabre", "sabre", 8, 1, 0, 0, 15, "", "get"),
    19: ("a white ribbon", "ribbon", 9, 1, 0, 0, 10, "", "get"),
    20: ("a sewing basket", "basket", 9, 0, 0, 0, 0, "", ""),
    21: ("a basket of walnuts", "walnuts", 10, 1, 0, 0, 5, "", "get"),
    22: ("the cook", "cook", 10, 0, 0, 0, 0, "", ""),
    23: ("a storybook of fairy tales", "storybook", 11, 1, 0, 0, 5, "", "get,read"),
    24: ("a doctor's bag", "bag", 11, 0, 0, 0, 0, "", ""),
    25: ("Godfather Drosselmeier", "godfather", 12, 0, 0, 0, 0, "", "start"),
    26: ("fresh snow", "snow", 12, 0, 0, 0, 0, "", ""),
    27: ("a little brass key", "key", 13, 1, 0, 30, 15, "", "get,open"),
    28: ("a wall of clocks", "clocks", 13, 0, 0, 0, 0, "", ""),
    29: ("a spare glass wig", "wig", 13, 0, 0, 0, 0, "", ""),
    # Under the floorboards
    30: ("a little mousedoor in the wainscot", "mousedoor", 14, 0, 0, 0, 0, "", "start"),
    31: ("hundreds of little footprints", "footprints", 15, 0, 0, 0, 0, "", ""),
    32: ("Miss Trutchen, the old doll", "trutchen", 16, 1, 50, 7, 10, "", "get"),
    33: ("a heap of stolen crumbs", "crumbs", 16, 0, 0, 0, 0, "", ""),
    34: ("two mouse sentries", "sentries", 17, 0, 0, 0, 0, "", ""),
    35: ("seven little golden crowns", "crowns", 18, 1, 0, 0, 20, "", "get"),
    36: ("a throne of nutshells", "nutshells", 18, 0, 0, 0, 0, "", ""),
    # Long ago: the Tale of the Hard Nut
    37: ("brass wheels and gears", "gears", 19, 0, 0, 0, 0, "", ""),
    38: ("the palace guards", "guards", 20, 0, 0, 0, 0, "", ""),
    39: ("the King", "king", 21, 0, 0, 0, 0, "", ""),
    40: ("the nephew, a young man who never wore boots", "nephew", 21, 0, 0, 0, 0, "", "start"),
    41: ("the Queen", "queen", 22, 0, 0, 0, 0, "", "start"),
    42: ("a long row of sausages", "sausages", 22, 0, 0, 0, 0, "", ""),
    43: ("a big purring tomcat", "tomcat", 23, 1, 0, 0, 15, "", "get"),
    44: ("Dame Mouserinks", "mouserinks", 23, 0, 0, 0, 0, "", ""),
    45: ("Princess Pirlipat", "pirlipat", 24, 0, 0, 0, 0, "", "start"),
    46: ("six nurses with cats on their laps", "nurses", 24, 0, 0, 0, 0, "", ""),
    47: ("a mousetrap", "mousetrap", 25, 1, 0, 0, 10, "", "get"),
    48: ("the court clockmaker", "clockmaker", 25, 0, 0, 0, 0, "", ""),
    49: ("the court astronomer", "astronomer", 26, 0, 0, 0, 0, "", ""),
    50: ("a big brass telescope", "telescope", 26, 0, 0, 0, 0, "", ""),
    51: ("a crooked signpost", "signpost", 27, 0, 0, 0, 0, "", "read"),
    52: ("the astronomer's lantern", "lantern", 26, 2, 0, 0, 5, "off", "get,turn"),
    53: ("a broken wagon", "wagon", 28, 0, 0, 0, 0, "", ""),
    54: ("Christoph Zacharias Drosselmeier, the puppetmaker", "puppetmaker", 29, 0, 0, 0, 0, "", ""),
    55: ("the nut Krakatuk", "krakatuk", 29, 1, 0, 0, 25, "", "get"),
    # The Doll Kingdom
    56: ("Doctor Stahlbaum's fox-fur coat", "coat", 30, 0, 0, 0, 0, "", ""),
    57: ("sparkling sugar grass", "grass", 31, 0, 0, 0, 0, "", ""),
    58: ("six apes in red jackets", "apes", 32, 0, 0, 0, 0, "", ""),
    59: ("a golden fruit", "fruit", 33, 1, 0, 0, 10, "", "get"),
    60: ("sugar shepherds and shepherdesses", "shepherds", 33, 0, 0, 0, 0, "", ""),
    61: ("a flask of orgeat", "orgeat", 36, 1, 0, 0, 10, "", "get"),
    62: ("the townsfolk of Gingerbread Town", "townsfolk", 37, 0, 0, 0, 0, "", "start"),
    63: ("a box of bonbons", "bonbons", 38, 1, 0, 0, 10, "", "get"),
    64: ("a shellboat with two dolphins", "shellboat", 39, 0, 0, 0, 0, "", ""),
    65: ("a tall sugar obelisk", "obelisk", 40, 0, 0, 0, 0, "", ""),
    66: ("a golden mortar", "mortar", 41, 2, 50, 7, 10, "", "get"),
    67: ("the Nutcracker's four sisters", "sisters", 42, 0, 0, 0, 0, "", "start"),
    68: ("the bitten roof of the tower", "roof", 43, 0, 0, 0, 0, "", ""),
}

# num: (name, finish, pts_owner, pts_other, location, object, deps)
GOALS = {
    1: ("help the Nutcracker win the midnight battle", True, 400, 70, 2, 5, [18, 15]),
    2: ("crack the nut Krakatuk, as the tale tells it", True, 350, 60, 21, 40, [55]),
    3: ("crack the nut Krakatuk, and change the tale", True, 450, 80, 24, 45, [55, 43]),
    4: ("go to the feast at the Marzipan Castle", True, 400, 70, 42, 67, [59, 63]),
    5: ("show the seven crowns on Christmas morning", True, 400, 70, 12, 25, [35]),
    6: ("mend the Nutcracker's jaw", False, 100, 20, 1, 3, [19]),
    7: ("wake Fritz's hussars", False, 100, 20, 8, 17, [14]),
    8: ("buy one quiet night from the Mouse King", False, 150, 30, 14, 30, [10, 11]),
    9: ("save the King's sausages", False, 150, 30, 22, 41, [47]),
    10: ("cure the toothache of Gingerbread Town", False, 150, 30, 37, 62, [61]),
}

FINISH_GOALS = 5

RESERVED = set("""n s e w look get drop dig open close unlock read load save start turn take leave restore help
inventory where enter quit north south east west in out up down sw se nw ne southwest southeast northwest northeast
score ask list grab initialize kill fight arrest repair fix battle move go inside outside goal goals players places
the an a on of off from to heavy golden iron plastic wooden small old yellow ancient name names game yes no am i exit
vocabulary please""".split())

ALIASES = {
    "north": "n", "south": "s", "east": "e", "west": "w",
    "southwest": "sw", "southeast": "se", "northwest": "nw", "northeast": "ne",
}

HUB = 1

# Route from each start place to the hub (the Christmas Parlour). No gets on the way.
ROUTE_TO_HUB = {
    1: [],
    7: ["s", "down", "s"],
    11: ["e", "s"],
    12: ["s", "s"],
}

TO_TALE = ["w", "in", "down"]
TO_KINGDOM = ["n", "n", "e", "get key", "w", "s", "open wardrobe", "in", "up"]

WALKTHROUGHS = {
    1: ["n", "up", "e", "get sabre", "w", "n", "get shoe", "s", "down", "s", "e", "start nutcracker"],
    2: TO_TALE + ["w", "w", "in", "get krakatuk", "out", "e", "e", "n", "start nephew"],
    3: TO_TALE + ["n", "n", "up", "get lantern", "down", "s", "e", "down", "turn lantern", "get tomcat", "up", "w",
                  "s", "w", "w", "in", "get krakatuk", "out", "e", "e", "n", "w", "start pirlipat"],
    4: TO_KINGDOM + ["n", "n", "get fruit", "e", "e", "e", "e", "get bonbons", "e", "e", "n", "e", "start sisters"],
    5: ["s", "get candle", "n", "e", "down", "turn candle", "e", "e", "down", "get crowns", "up", "w", "w", "up",
        "w", "n", "n", "start godfather"],
    6: ["n", "up", "w", "get ribbon", "e", "down", "s", "start fritz"],
    7: ["n", "up", "get drum", "e", "start hussars"],
    8: ["s", "get candle", "get sugarplums", "get gingerbread", "n", "e", "down", "turn candle", "start mousedoor"],
    9: TO_TALE + ["n", "n", "get mousetrap", "s", "e", "start queen"],
    10: TO_KINGDOM + ["n", "n", "e", "e", "n", "get orgeat", "s", "e", "start townsfolk"],
}

EXTRA_SCENARIOS = {
    "Miss Trutchen bonus": ["s", "get candle", "n", "e", "down", "turn candle", "e", "n", "get trutchen", "s", "w",
                            "up", "w", "n", "up", "n", "drop trutchen"],
    "golden mortar bonus": TO_KINGDOM + ["n", "n", "e", "e", "e", "e", "e", "e", "n", "get mortar", "s", "w", "w",
                                         "w", "w", "w", "w", "s", "s", "down", "out", "up", "n", "drop mortar"],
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
