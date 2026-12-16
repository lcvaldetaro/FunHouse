"""Design model for the "The Adventures of Gulliver" FunHouse engine game.

Encodes places, objects and goals, checks them against the engine rules, simulates
every walkthrough with the engine's semantics and prints markdown tables for the plan.
The simulator part is a copy of ../../oz_game/tools/oz_design.py
(four finish missions, three shut ways, two dark places, as in Oz).
Run: python3 -B gulliver_design.py [--md]
"""
import sys

DIRS = ["s", "n", "w", "e", "sw", "se", "nw", "ne", "up", "down", "in", "out"]

ENGLAND = "England"
LILLIPUT = "Lilliput and Blefuscu"
BROBDINGNAG = "Brobdingnag"
LAPUTA = "Laputa, Balnibarbi and Luggnagg"
HOUYHNHNM = "The Country of the Houyhnhnms"

LANTERN = 1
CANDLE = 66

QUAY = 2

# num: (name, exits {dir: dest}, points, dark_light_obj_or_0, region)
PLACES = {
    # England (the hub)
    1: ("in your House in Redriff", {"s": QUAY, "e": 7}, 5, 0, ENGLAND),
    2: ("on the Redriff Quay", {"n": 1, "down": 3, "w": 4, "e": 5, "se": 8, "s": 21, "sw": 35, "ne": 47}, 5, 0, ENGLAND),
    3: ("in the Hold of the Old Hulk", {"up": QUAY}, 10, LANTERN, ENGLAND),
    4: ("in Gresham College", {"e": QUAY, "n": 6}, 10, 0, ENGLAND),
    5: ("on the Bowling Green at Greenwich", {"w": QUAY}, 10, 0, ENGLAND),
    6: ("in the Map-Seller's Shop", {"s": 4}, 10, 0, ENGLAND),
    7: ("in your Stable", {"w": 1}, 10, 0, ENGLAND),
    # Lilliput and Blefuscu (first voyage)
    8: ("on the Deck of the Antelope", {"s": 9}, 10, 0, LILLIPUT),
    9: ("on the Beach of Lilliput", {"n": 10, "e": 11}, 15, 0, LILLIPUT),
    10: ("in the Old Temple", {"s": 9}, 10, 0, LILLIPUT),
    11: ("on the Road to Mildendo", {"w": 9, "e": 12}, 5, 0, LILLIPUT),
    12: ("in the Streets of Mildendo", {"w": 11, "n": 13, "e": 15, "ne": 16}, 10, 0, LILLIPUT),
    13: ("in the Inner Court of the Palace", {"s": 12, "e": 14}, 10, 0, LILLIPUT),
    14: ("at the Empress's Apartments", {"w": 13}, 15, 0, LILLIPUT),
    15: ("in the Rope-Dancers' Hall", {"w": 12}, 10, 0, LILLIPUT),
    16: ("on the Northeast Coast", {"sw": 12, "e": 17}, 10, 0, LILLIPUT),
    17: ("in the Channel", {"w": 16, "e": 18}, 15, 0, LILLIPUT),
    18: ("in the Harbour of Blefuscu", {"w": 17, "n": 19}, 10, 0, LILLIPUT),
    19: ("on the Far Beach of Blefuscu", {"s": 18, "out": -20}, 10, 0, LILLIPUT),
    20: ("in your Boat on the Open Sea", {"e": QUAY}, 15, 0, LILLIPUT),
    # Brobdingnag (second voyage)
    21: ("on the Deck of the Adventure", {"s": 22}, 10, 0, BROBDINGNAG),
    22: ("on the Shore of the Giants", {"n": 23}, 10, 0, BROBDINGNAG),
    23: ("in the Giant Cornfield", {"s": 22, "n": 24}, 15, 0, BROBDINGNAG),
    24: ("in the Farmer's Kitchen", {"s": 23, "e": 25}, 10, 0, BROBDINGNAG),
    25: ("at the Green Eagle Inn", {"w": 24, "e": 26}, 10, 0, BROBDINGNAG),
    26: ("in the Great Hall of the Palace", {"w": 25, "n": 27, "e": 29, "up": 28, "nw": 30, "s": 31}, 10, 0, BROBDINGNAG),
    27: ("in the Queen's Chamber", {"s": 26}, 15, 0, BROBDINGNAG),
    28: ("in Glumdalclitch's Room", {"down": 26}, 10, 0, BROBDINGNAG),
    29: ("in the Music Room", {"w": 26}, 15, 0, BROBDINGNAG),
    30: ("in the King's Dressing Room", {"se": 26}, 10, 0, BROBDINGNAG),
    31: ("in the Palace Garden", {"n": 26, "s": 32}, 10, 0, BROBDINGNAG),
    32: ("on the Seashore of Brobdingnag", {"n": 31, "in": 33}, 10, 0, BROBDINGNAG),
    33: ("in your Travelling Box", {"out": 32, "up": 34}, 10, 0, BROBDINGNAG),
    34: ("in the Box over the Sea", {"e": QUAY}, 20, 0, BROBDINGNAG),
    # Laputa, Balnibarbi and Luggnagg (third voyage)
    35: ("on the Deck of the Hopewell", {"s": 36}, 10, 0, LAPUTA),
    36: ("on the Rocky Islet", {"up": -37, "e": 41}, 10, 0, LAPUTA),
    37: ("in the Court of Laputa", {"down": 41, "n": 38, "e": 39, "in": 40}, 20, 0, LAPUTA),
    38: ("in the Mathematicians' Gallery", {"s": 37}, 10, 0, LAPUTA),
    39: ("in the Tailor's Workroom", {"w": 37}, 10, 0, LAPUTA),
    40: ("in the Astronomers' Cave", {"out": 37}, 20, CANDLE, LAPUTA),
    41: ("in the Streets of Lagado", {"w": 36, "n": 42, "e": 43, "s": 44}, 5, 0, LAPUTA),
    42: ("in the Grand Academy of Lagado", {"s": 41}, 15, 0, LAPUTA),
    43: ("on Lord Munodi's Farm", {"w": 41}, 10, 0, LAPUTA),
    44: ("on the Island of Glubbdubdrib", {"n": 41, "s": 45}, 15, 0, LAPUTA),
    45: ("in the Harbour of Luggnagg", {"n": 44, "in": 46}, 10, 0, LAPUTA),
    46: ("on the Ship from Luggnagg", {"e": QUAY}, 10, 0, LAPUTA),
    # The Country of the Houyhnhnms (fourth voyage)
    47: ("on the Deck of Your Own Ship", {"s": 48}, 10, 0, HOUYHNHNM),
    48: ("on the Lonely Beach", {"n": 49, "e": 50}, 10, 0, HOUYHNHNM),
    49: ("in the Wild Wood", {"s": 48}, 10, 0, HOUYHNHNM),
    50: ("in the Green Meadow", {"w": 48, "n": 51, "e": 53, "s": 55}, 10, 0, HOUYHNHNM),
    51: ("in the Grey Houyhnhnm's House", {"s": 50, "e": 52}, 15, 0, HOUYHNHNM),
    52: ("in the Sorrel Nag's Stall", {"w": 51}, 10, 0, HOUYHNHNM),
    53: ("at the Field of the Grand Assembly", {"w": 50, "n": 54}, 15, 0, HOUYHNHNM),
    54: ("in the Oak Grove", {"s": 53}, 10, 0, HOUYHNHNM),
    55: ("in the Quiet Cove", {"n": 50, "out": -56}, 10, 0, HOUYHNHNM),
    56: ("in the Canoe on the Sea", {"e": QUAY}, 20, 0, HOUYHNHNM),
}

START_PLACES = [1, 2, 23, 36]

# num: (name, nickname, location, weight, pts_drop, place_drop_open, pts_take, status, verbs)
OBJECTS = {
    # England
    1: ("a ship's lantern", "lantern", 1, 1, 0, 0, 5, "off", "get,turn"),
    2: ("Mary, your wife", "mary", 1, 0, 0, 0, 0, "", ""),
    3: ("Johnny and Betty, your children", "children", 1, 0, 0, 0, 0, "", ""),
    4: ("the busy river Thames", "river", 2, 0, 0, 0, 0, "", ""),
    5: ("four ships ready to sail", "ships", 2, 0, 0, 0, 0, "", ""),
    6: ("your notebook, pen and ink", "notebook", 3, 1, 0, 0, 10, "", "get"),
    7: ("ropes, barrels and rats", "barrels", 3, 0, 0, 0, 0, "", ""),
    8: ("the Keeper of the Rarities", "curator", 4, 0, 0, 0, 0, "", "start"),
    9: ("a cabinet of rarities", "cabinet", 4, 0, 0, 0, 0, "", ""),
    10: ("the keeper of the bowling green", "keeper", 5, 0, 0, 0, 0, "", "start"),
    11: ("the map-seller", "mapseller", 6, 0, 0, 0, 0, "", "start"),
    12: ("a big map of the world", "map", 6, 0, 0, 0, 0, "", "read"),
    13: ("your two young horses", "horses", 7, 0, 0, 0, 0, "", "start"),
    # Lilliput and Blefuscu
    14: ("a storm over the South Sea", "storm", 8, 0, 0, 0, 0, "", ""),
    15: ("thousands of people, six inches tall", "people", 9, 0, 0, 0, 0, "", ""),
    16: ("your hat", "hat", 9, 1, 0, 0, 10, "", "get"),
    17: ("your pocket pistols", "pistols", 9, 1, 0, 0, 10, "", "get"),
    18: ("two officers of the Emperor", "officers", 10, 0, 0, 0, 0, "", "start"),
    19: ("ninety-one tiny chains", "chains", 10, 0, 0, 0, 0, "", ""),
    20: ("your scimitar", "scimitar", 11, 1, 0, 0, 10, "", "get"),
    21: ("the wall of the city", "wall", 11, 0, 0, 0, 0, "", ""),
    22: ("houses no higher than your knee", "houses", 12, 0, 0, 0, 0, "", ""),
    23: ("a bundle of bars, good for hooks", "hooks", 12, 1, 0, 0, 10, "", "get"),
    24: ("the Emperor of Lilliput", "emperor", 13, 0, 0, 0, 0, "", ""),
    25: ("a purse of two hundred sprugs", "purse", 13, 1, 50, 1, 10, "", "get"),
    26: ("flames at a palace window", "fire", 14, 0, 0, 0, 0, "", "start"),
    27: ("Flimnap the Treasurer, on a rope", "flimnap", 15, 0, 0, 0, 0, "", ""),
    28: ("a coil of the dancers' strongest rope", "cables", 15, 1, 0, 0, 10, "", "get"),
    29: ("your spectacles", "spectacles", 16, 1, 0, 0, 10, "", "get"),
    30: ("the island of Blefuscu", "blefuscu", 16, 0, 0, 0, 0, "", ""),
    31: ("the fleet of Blefuscu", "fleet", 17, 0, 0, 0, 0, "", "start"),
    32: ("the people of Blefuscu", "blefuscans", 18, 0, 0, 0, 0, "", ""),
    33: ("a sail of thirteen folds of linen", "sail", 18, 1, 0, 20, 10, "", "get,open"),
    34: ("six tiny cows and a flock of tiny sheep", "flock", 19, 1, 0, 0, 20, "", "get"),
    35: ("a real boat, as big as you", "boat", 19, 0, 0, 0, 0, "", ""),
    36: ("an English merchant ship", "merchant", 20, 0, 0, 0, 0, "", ""),
    # Brobdingnag
    37: ("your shipmates, rowing away", "shipmates", 21, 0, 0, 0, 0, "", ""),
    38: ("a giant, walking in the sea", "giant", 22, 0, 0, 0, 0, "", ""),
    39: ("stalks of corn as tall as trees", "corn", 23, 0, 0, 0, 0, "", ""),
    40: ("a cat three times bigger than an ox", "cat", 24, 0, 0, 0, 0, "", ""),
    41: ("a sewing needle as long as a lance", "needle", 24, 1, 0, 0, 10, "", "get"),
    42: ("a noisy crowd", "crowd", 25, 0, 0, 0, 0, "", ""),
    43: ("two round sticks", "sticks", 25, 1, 0, 0, 10, "", "get"),
    44: ("the King of Brobdingnag", "king", 26, 0, 0, 0, 0, "", ""),
    45: ("the Queen of Brobdingnag", "queen", 27, 0, 0, 0, 0, "", "start"),
    46: ("the Queen's dwarf", "dwarf", 27, 0, 0, 0, 0, "", ""),
    47: ("Glumdalclitch, your nurse", "glumdalclitch", 28, 0, 0, 0, 0, "", ""),
    48: ("a few of the Queen's hairs", "hairs", 28, 1, 0, 0, 10, "", "get"),
    49: ("three wasp stings", "stings", 28, 1, 0, 0, 15, "", "get"),
    50: ("the Queen's spinet", "spinet", 29, 0, 0, 0, 0, "", "start"),
    51: ("the King's barber", "barber", 30, 0, 0, 0, 0, "", ""),
    52: ("stubble from the King's beard", "stubble", 30, 1, 0, 0, 10, "", "get"),
    53: ("a giant footman's tooth", "tooth", 30, 1, 0, 0, 15, "", "get"),
    54: ("wasps around a sweet cake", "wasps", 31, 0, 0, 0, 0, "", "start"),
    55: ("dwarf apple trees", "apples", 31, 0, 0, 0, 0, "", ""),
    56: ("your travelling box", "box", 32, 0, 0, 0, 0, "", ""),
    57: ("a hammock hung from the roof", "hammock", 33, 0, 0, 0, 0, "", ""),
    58: ("the claws of an eagle", "eagle", 34, 0, 0, 0, 0, "", ""),
    # Laputa, Balnibarbi and Luggnagg
    59: ("a little canoe with four days of food", "skiff", 35, 0, 0, 0, 0, "", ""),
    60: ("your handkerchief", "handkerchief", 36, 1, 0, 37, 10, "", "get,open"),
    61: ("a chain from the flying island", "chain", 36, 0, 0, 0, 0, "", ""),
    62: ("flappers with their bladders", "flappers", 37, 0, 0, 0, 0, "", ""),
    63: ("courtiers lost in deep thought", "courtiers", 37, 0, 0, 0, 0, "", ""),
    64: ("a chart of the flying island", "chart", 38, 1, 0, 0, 20, "", "get,read"),
    65: ("a mutton cut like a triangle", "mutton", 38, 0, 0, 0, 0, "", ""),
    66: ("a wax candle", "candle", 38, 1, 0, 0, 5, "off", "get,turn"),
    67: ("the tailor", "tailor", 39, 0, 0, 0, 0, "", ""),
    68: ("a brass quadrant", "quadrant", 39, 1, 0, 0, 10, "", "get"),
    69: ("the great lodestone", "lodestone", 40, 0, 0, 0, 0, "", "start"),
    70: ("ruined houses", "ruins", 41, 0, 0, 0, 0, "", ""),
    71: ("an inventor with sooty hands", "inventor", 42, 0, 0, 0, 0, "", "start"),
    72: ("the word frame", "frame", 42, 0, 0, 0, 0, "", "read"),
    73: ("Lord Munodi", "munodi", 43, 0, 0, 0, 0, "", ""),
    74: ("a sealed jar of sunbeams", "jar", 43, 1, 0, 0, 10, "", "get"),
    75: ("the Governor and his pale guests", "governor", 44, 0, 0, 0, 0, "", ""),
    76: ("a Struldbrug", "struldbrug", 45, 0, 0, 0, 0, "", ""),
    77: ("a red diamond", "diamond", 45, 1, 50, 1, 10, "", "get"),
    78: ("the ship's captain", "captain", 46, 0, 0, 0, 0, "", ""),
    # The Country of the Houyhnhnms
    79: ("the mutineers", "mutineers", 47, 0, 0, 0, 0, "", ""),
    80: ("a pile of sealskins", "sealskins", 48, 1, 0, 0, 10, "", "get"),
    81: ("hairy creatures in the trees", "creatures", 49, 0, 0, 0, 0, "", ""),
    82: ("a grey horse and a bay horse", "herd", 50, 0, 0, 0, 0, "", ""),
    83: ("the dapple-grey Houyhnhnm, your master", "master", 51, 0, 0, 0, 0, "", "start"),
    84: ("the sorrel nag", "nag", 52, 0, 0, 0, 0, "", ""),
    85: ("an oat cake", "oatcake", 52, 1, 0, 0, 20, "", "get"),
    86: ("a pot of tallow", "tallow", 52, 1, 0, 0, 10, "", "get"),
    87: ("the Grand Assembly of the Houyhnhnms", "assembly", 53, 0, 0, 0, 0, "", ""),
    88: ("oak planks", "oak", 54, 1, 0, 0, 10, "", "get"),
    89: ("a paddle", "paddle", 54, 1, 0, 56, 10, "", "get,open"),
    90: ("a half-built canoe", "canoe", 55, 0, 0, 0, 0, "", "start"),
    91: ("a Portuguese ship", "portuguese", 56, 0, 0, 0, 0, "", ""),
}

# num: (name, finish, pts_owner, pts_other, location, object, deps)
GOALS = {
    1: ("bring the tiny cows and sheep home to England", True, 400, 70, 5, 10, [34]),
    2: ("give the wasp stings and the giant's tooth to Gresham College", True, 400, 70, 4, 8, [49, 53]),
    3: ("bring the chart of the flying island to the map-seller", True, 400, 70, 6, 11, [64]),
    4: ("bring the last oat cake home to your horses", True, 400, 70, 7, 13, [85]),
    5: ("give up your weapons in the Emperor's search", False, 100, 20, 10, 18, [20, 17]),
    6: ("put out the fire in the Empress's apartments", False, 100, 20, 14, 26, [16]),
    7: ("capture the fleet of Blefuscu", False, 150, 30, 17, 31, [28, 23, 29]),
    8: ("play a tune on the Queen's spinet", False, 100, 20, 29, 50, [43]),
    9: ("make a comb and a purse for the Queen", False, 150, 30, 27, 45, [52, 48]),
    10: ("drive the wasps away from the cake", False, 100, 20, 31, 54, [41]),
    11: ("help the astronomers steer the flying island", False, 150, 30, 40, 69, [66, 68]),
    12: ("bring the jar of sunbeams back to the inventor", False, 100, 20, 42, 71, [74]),
    13: ("learn the language of the Houyhnhnms", False, 100, 20, 51, 83, [6]),
    14: ("build the canoe", False, 150, 30, 55, 90, [88, 80, 86]),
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

HUB = QUAY

# Route from each start place to the hub (the Redriff Quay). No gets on the way.
ROUTE_TO_HUB = {
    1: ["s"],
    2: [],
    23: ["n", "e", "e", "s", "s", "in", "up", "e"],
    36: ["e", "s", "s", "in", "e"],
}

# From the quay to the Streets of Mildendo (first voyage).
TO_MILDENDO = ["se", "s", "e", "e"]
# From the quay to the Great Hall of the Palace in Brobdingnag (second voyage).
TO_PALACE = ["s", "s", "n", "n", "e", "e"]
# From the Great Hall, through the garden and the travelling box, home to the quay.
PALACE_HOME = ["s", "s", "in", "up", "e"]
# From the quay up the chain to the Court of Laputa (third voyage).
TO_LAPUTA = ["sw", "s", "get handkerchief", "open chain", "up"]
# From the Court of Laputa down to Lagado, south to Luggnagg and home to the quay.
LAPUTA_HOME = ["down", "s", "s", "in", "e"]
# From the quay to the Green Meadow (fourth voyage).
TO_MEADOW = ["ne", "s", "e"]

WALKTHROUGHS = {
    1: TO_MILDENDO + ["ne", "e", "e", "get sail", "n", "get flock", "open boat", "out", "e", "e", "start keeper"],
    2: TO_PALACE + ["up", "get stings", "down", "nw", "get tooth", "se"] + PALACE_HOME + ["w", "start curator"],
    3: TO_LAPUTA + ["n", "get chart", "s"] + LAPUTA_HOME + ["w", "n", "start mapseller"],
    4: TO_MEADOW + ["n", "e", "get oatcake", "w", "s", "e", "n", "get paddle", "s", "w", "s", "open canoe", "out",
                    "e", "n", "e", "start horses"],
    5: ["se", "s", "get pistols", "e", "get scimitar", "w", "n", "start officers"],
    6: ["se", "s", "get hat", "e", "e", "n", "e", "start fire"],
    7: TO_MILDENDO + ["e", "get cables", "w", "get hooks", "ne", "get spectacles", "e", "start fleet"],
    8: ["s", "s", "n", "n", "e", "get sticks", "e", "e", "start spinet"],
    9: TO_PALACE + ["up", "get hairs", "down", "nw", "get stubble", "se", "n", "start queen"],
    10: ["s", "s", "n", "n", "get needle", "e", "e", "s", "start wasps"],
    11: TO_LAPUTA + ["n", "get candle", "s", "e", "get quadrant", "w", "in", "turn candle", "start lodestone"],
    12: ["sw", "s", "e", "e", "get jar", "w", "n", "start inventor"],
    13: ["n", "get lantern", "s", "down", "turn lantern", "get notebook", "up"] + TO_MEADOW + ["n", "start master"],
    14: ["ne", "s", "get sealskins", "e", "e", "n", "get oak", "s", "w", "n", "e", "get tallow", "w", "s", "s",
         "start canoe"],
}

EXTRA_SCENARIOS = {
    "purse bonus": TO_MILDENDO + ["n", "get purse", "s", "ne", "e", "e", "get sail", "n", "open boat", "out", "e",
                                  "n", "drop purse"],
    "diamond bonus": ["sw", "s", "e", "s", "s", "get diamond", "in", "e", "n", "drop diamond"],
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
