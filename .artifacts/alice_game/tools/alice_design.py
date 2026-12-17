"""Design model for the "Alice's Adventures in Wonderland" FunHouse engine game.

Encodes places, objects and goals, checks them against the engine rules, simulates
every walkthrough with the engine's semantics and prints markdown tables for the plan.
The simulator part is a copy of ../../gulliver_game/tools/gulliver_design.py
(three shut ways and two dark places as in Gulliver; two finish missions, one for each book).
Run: python3 -B alice_design.py [--md]
"""
import sys

DIRS = ["s", "n", "w", "e", "sw", "se", "nw", "ne", "up", "down", "in", "out"]

HOME = "Home"
RABBIT = "Down the Rabbit Hole"
DUCHESS = "The Duchess and the Tea Party"
GARDEN = "The Queen's Garden and Court"
LGHOUSE = "Looking-Glass House"
CHESS = "The Chessboard"

CANDLE = 1

RIVERBANK = 1

# num: (name, exits {dir: dest}, points, dark_light_obj_or_0, region)
PLACES = {
    # Home (the hub)
    1: ("on the Riverbank", {"n": 2, "e": 3}, 5, 0, HOME),
    2: ("in the Meadow by the Hedge", {"s": RIVERBANK, "down": 7}, 5, 0, HOME),
    3: ("on the Garden Path", {"w": RIVERBANK, "n": 4}, 5, 0, HOME),
    4: ("in the Hall of the House", {"s": 3, "e": 5, "w": 6}, 5, 0, HOME),
    5: ("in the Drawing Room", {"w": 4, "in": -28}, 10, 0, HOME),
    6: ("in the Kitchen", {"e": 4}, 5, 0, HOME),
    # Down the Rabbit Hole
    7: ("in the Rabbit Hole", {"up": 2, "down": 8}, 15, CANDLE, RABBIT),
    8: ("in the Long Hall of Doors", {"up": 7, "w": 9, "e": -21}, 15, 0, RABBIT),
    9: ("in the Pool of Tears", {"e": 8, "s": 10}, 10, 0, RABBIT),
    10: ("on the Shore of the Caucus-Race", {"n": 9, "w": 11}, 10, 0, RABBIT),
    11: ("in the White Rabbit's House", {"e": 10, "n": 12}, 10, 0, RABBIT),
    12: ("in the Wood of the Giant Puppy", {"s": 11, "n": 13}, 10, 0, RABBIT),
    13: ("at the Caterpillar's Mushroom", {"s": 12, "n": 14}, 15, 0, RABBIT),
    14: ("under the Pigeon's Tree", {"s": 13, "e": 15}, 10, 0, RABBIT),
    # The Duchess and the Tea Party
    15: ("at the Duchess's Door", {"w": 14, "in": 16, "e": 17}, 10, 0, DUCHESS),
    16: ("in the Duchess's Kitchen", {"out": 15}, 15, 0, DUCHESS),
    17: ("on the Path through the Wood", {"w": 15, "n": 18, "e": 19}, 10, 0, DUCHESS),
    18: ("under the Cheshire Cat's Tree", {"s": 17}, 15, 0, DUCHESS),
    19: ("at the March Hare's Tea Table", {"w": 17, "e": 20}, 15, 0, DUCHESS),
    20: ("at the Tree with a Door", {"w": 19, "in": 8}, 10, 0, DUCHESS),
    # The Queen's Garden and Court
    21: ("in the Lovely Garden", {"w": 8, "e": 22, "n": 23}, 20, 0, GARDEN),
    22: ("by the White Rose Tree", {"w": 21}, 10, 0, GARDEN),
    23: ("on the Croquet Ground", {"s": 21, "n": 24, "e": 25}, 15, 0, GARDEN),
    24: ("on the Path to the Sea", {"s": 23, "n": 26}, 10, 0, GARDEN),
    25: ("in the Court of Justice", {"w": 23}, 15, 0, GARDEN),
    26: ("at the Gryphon's Rock", {"s": 24, "e": 27}, 10, 0, GARDEN),
    27: ("on the Mock Turtle's Shore", {"w": 26}, 15, 0, GARDEN),
    # Looking-Glass House
    28: ("in the Looking-Glass Room", {"out": 5, "down": 29}, 20, 0, LGHOUSE),
    29: ("on the Looking-Glass Stairs", {"up": 28, "out": 30}, 10, 0, LGHOUSE),
    30: ("in the Garden of Live Flowers", {"in": 29, "n": 31}, 15, 0, LGHOUSE),
    31: ("on the Hill above the Chessboard", {"s": 30, "e": 32}, 15, 0, LGHOUSE),
    # The Chessboard
    32: ("in the Railway Carriage", {"w": 31, "e": 33}, 15, 0, CHESS),
    33: ("in the Wood Where Things Have No Names", {"w": 32, "e": 34}, 15, 0, CHESS),
    34: ("in the Wood of Tweedledum and Tweedledee", {"w": 33, "e": 35}, 10, 0, CHESS),
    35: ("in the White Queen's Wood", {"w": 34, "in": 36, "e": 37}, 10, 0, CHESS),
    36: ("in the Sheep's Little Shop", {"out": 35}, 15, CANDLE, CHESS),
    37: ("on the River of Rushes", {"w": 35, "e": 38}, 10, 0, CHESS),
    38: ("at Humpty Dumpty's Wall", {"w": 37, "e": 39}, 15, 0, CHESS),
    39: ("in the Town of the Lion and the Unicorn", {"w": 38, "e": 40}, 10, 0, CHESS),
    40: ("in the White Knight's Wood", {"w": 39, "s": 41, "e": 42}, 15, 0, CHESS),
    41: ("in the Red Knight's Clearing", {"n": 40}, 10, 0, CHESS),
    42: ("at the Last Brook", {"w": 40, "e": 43}, 10, 0, CHESS),
    43: ("on the Eighth Square", {"w": 42, "in": -44}, 20, 0, CHESS),
    44: ("at Queen Alice's Feast", {"out": 43}, 20, 0, CHESS),
}

START_PLACES = [1, 5, 13, 30]

# num: (name, nickname, location, weight, pts_drop, place_drop_open, pts_take, status, verbs)
OBJECTS = {
    # Home
    1: ("a candle in a brass candlestick", "candle", 6, 1, 0, 0, 5, "off", "get,turn"),
    2: ("your sister, reading a book", "sister", 1, 0, 0, 0, 0, "", ""),
    3: ("your sister's book", "storybook", 1, 0, 0, 0, 0, "", "read"),
    4: ("a large rabbit hole under the hedge", "hole", 2, 0, 0, 0, 0, "", ""),
    5: ("a ball of wool, all unwound", "wool", 3, 1, 0, 0, 10, "", "get"),
    6: ("a box of comfits", "comfits", 4, 1, 0, 0, 10, "", "get"),
    7: ("the big armchair by the fire", "armchair", 5, 0, 0, 0, 0, "", "start"),
    8: ("Dinah the cat and the white kitten Snowdrop", "dinah", 5, 0, 0, 0, 0, "", ""),
    9: ("the looking-glass over the fireplace", "mirror", 5, 0, 0, 0, 0, "", ""),
    10: ("Kitty, the black kitten", "kitty", 6, 1, 0, 28, 10, "", "get,open"),
    # Down the Rabbit Hole
    11: ("shelves with maps and pictures", "shelves", 7, 0, 0, 0, 0, "", ""),
    12: ("an empty jar of orange marmalade", "marmalade", 7, 1, 50, 4, 10, "", "get"),
    13: ("the White Rabbit", "rabbit", 8, 0, 0, 0, 0, "", "start"),
    14: ("a little glass table", "table", 8, 0, 0, 0, 0, "", ""),
    15: ("a tiny key of gold", "key", 8, 1, 0, 21, 10, "", "get,open"),
    16: ("a little bottle with a paper label", "bottle", 8, 0, 0, 0, 0, "", "read"),
    17: ("a little door behind a curtain", "door", 8, 0, 0, 0, 0, "", ""),
    18: ("a Mouse, swimming", "mouse", 9, 0, 0, 0, 0, "", ""),
    19: ("the Dodo", "dodo", 10, 0, 0, 0, 0, "", "start"),
    20: ("a Duck, a Lory, an Eaglet and other wet creatures", "creatures", 10, 0, 0, 0, 0, "", ""),
    21: ("a silver thimble", "thimble", 10, 1, 50, 4, 10, "", "get"),
    22: ("a pair of white kid gloves", "gloves", 11, 1, 0, 0, 10, "", "get"),
    23: ("a fan", "fan", 11, 1, 0, 0, 10, "", "get"),
    24: ("Bill the Lizard", "bill", 11, 0, 0, 0, 0, "", ""),
    25: ("an enormous puppy", "puppy", 12, 0, 0, 0, 0, "", ""),
    26: ("the Caterpillar, sitting on top of the mushroom", "caterpillar", 13, 0, 0, 0, 0, "", ""),
    27: ("a mushroom as tall as you", "mushroom", 13, 0, 0, 0, 0, "", ""),
    28: ("the Pigeon", "pigeon", 14, 0, 0, 0, 0, "", ""),
    29: ("the Frog-Footman", "footman", 15, 0, 0, 0, 0, "", ""),
    30: ("the Duchess", "duchess", 16, 0, 0, 0, 0, "", ""),
    31: ("the Cook, stirring the soup", "cook", 16, 0, 0, 0, 0, "", ""),
    32: ("the baby, sneezing", "baby", 16, 1, 0, 0, 10, "", "get"),
    33: ("a dish of the best butter", "butter", 16, 1, 0, 0, 10, "", "get"),
    34: ("a quiet place under the trees", "clearing", 17, 0, 0, 0, 0, "", "start"),
    35: ("the Cheshire Cat, grinning", "cat", 18, 0, 0, 0, 0, "", ""),
    36: ("the Hatter's watch", "watch", 18, 1, 0, 0, 10, "", "get"),
    37: ("the March Hare", "hare", 19, 0, 0, 0, 0, "", ""),
    38: ("the Hatter", "hatter", 19, 0, 0, 0, 0, "", "start"),
    39: ("the Dormouse, asleep", "dormouse", 19, 0, 0, 0, 0, "", ""),
    40: ("a big tree with a door in it", "tree", 20, 0, 0, 0, 0, "", ""),
    # The Queen's Garden and Court
    41: ("a dish of tarts, hidden under a bush", "tarts", 21, 1, 0, 0, 20, "", "get"),
    42: ("a pot of red paint", "paint", 21, 1, 0, 0, 10, "", "get"),
    43: ("Two, Five and Seven, the gardeners", "gardeners", 22, 0, 0, 0, 0, "", "start"),
    44: ("a rose tree with white roses", "roses", 22, 0, 0, 0, 0, "", ""),
    45: ("the Queen of Hearts", "queen", 23, 0, 0, 0, 0, "", "start"),
    46: ("a paint brush", "paintbrush", 24, 1, 0, 0, 10, "", "get"),
    47: ("a hedgehog, rolled up in a ball", "hedgehog", 24, 1, 0, 0, 10, "", "get"),
    48: ("the King of Hearts, in his crown and wig", "king", 25, 0, 0, 0, 0, "", "start"),
    49: ("the jury: twelve little creatures with slates", "jury", 25, 0, 0, 0, 0, "", ""),
    50: ("the Knave of Hearts", "knave", 25, 0, 0, 0, 0, "", ""),
    51: ("the Gryphon, asleep in the sun", "gryphon", 26, 0, 0, 0, 0, "", ""),
    52: ("a flamingo", "flamingo", 26, 1, 0, 0, 10, "", "get"),
    53: ("the Mock Turtle, sighing", "turtle", 27, 0, 0, 0, 0, "", ""),
    # Looking-Glass House
    54: ("the chessmen, walking about in the hearth", "chessmen", 28, 0, 0, 0, 0, "", ""),
    55: ("a looking-glass book", "poem", 28, 1, 0, 0, 10, "", "get,read"),
    56: ("a railway ticket", "ticket", 29, 1, 0, 0, 10, "", "get"),
    57: ("the Tiger-lily, the Rose and the Daisies", "flowers", 30, 0, 0, 0, 0, "", ""),
    58: ("the Red Queen", "redqueen", 31, 0, 0, 0, 0, "", ""),
    # The Chessboard
    59: ("the Guard, with an opera-glass", "guard", 32, 0, 0, 0, 0, "", "start"),
    60: ("a Gnat as big as a chicken", "gnat", 32, 0, 0, 0, 0, "", ""),
    61: ("a Fawn", "fawn", 33, 0, 0, 0, 0, "", ""),
    62: ("a new rattle", "rattle", 33, 1, 0, 0, 10, "", "get"),
    63: ("Tweedledum and Tweedledee", "tweedles", 34, 0, 0, 0, 0, "", "start"),
    64: ("a shawl, blowing in the wind", "shawl", 37, 1, 0, 0, 10, "", "get"),
    65: ("the White Queen, very untidy", "whitequeen", 35, 0, 0, 0, 0, "", "start"),
    66: ("the Sheep, knitting", "sheep", 36, 0, 0, 0, 0, "", ""),
    67: ("a hairbrush", "hairbrush", 36, 1, 0, 0, 10, "", "get"),
    68: ("a long knife", "knife", 36, 1, 0, 0, 10, "", "get"),
    69: ("a little boat among the rushes", "rushes", 37, 0, 0, 0, 0, "", ""),
    70: ("Humpty Dumpty, sitting on the wall", "humpty", 38, 0, 0, 0, 0, "", "start"),
    71: ("a plum-cake on a dish", "cake", 42, 1, 0, 0, 10, "", "get"),
    72: ("the Lion and the Unicorn", "lion", 39, 0, 0, 0, 0, "", "start"),
    73: ("the White Knight", "knight", 40, 0, 0, 0, 0, "", "start"),
    74: ("the Red Knight", "redknight", 41, 0, 0, 0, 0, "", ""),
    75: ("a little wooden box, upside down", "box", 41, 1, 0, 0, 10, "", "get"),
    76: ("the last little brook", "brook", 42, 0, 0, 0, 0, "", ""),
    77: ("a crown of gold", "crown", 43, 1, 0, 44, 20, "", "get,open"),
    78: ("a big archway with words over it", "archway", 43, 0, 0, 0, 0, "", "read"),
    79: ("the Red Queen and the White Queen, at the table", "queens", 44, 0, 0, 0, 0, "", "start"),
    80: ("a leg of mutton and a pudding", "mutton", 44, 0, 0, 0, 0, "", ""),
}

# num: (name, finish, pts_owner, pts_other, location, object, deps)
GOALS = {
    1: ("bring the stolen tarts back to the court", True, 400, 70, 25, 48, [41]),
    2: ("become Queen Alice at the feast", True, 400, 70, 44, 79, [77]),
    3: ("wind up Kitty's ball of wool", False, 100, 20, 5, 7, [5]),
    4: ("find the White Rabbit's gloves and fan", False, 150, 30, 8, 13, [22, 23]),
    5: ("give prizes to everybody in the Caucus-race", False, 100, 20, 10, 19, [6]),
    6: ("carry the Duchess's baby into the wood", False, 100, 20, 17, 34, [32]),
    7: ("mend the Hatter's watch", False, 150, 30, 19, 38, [36, 33]),
    8: ("paint the white roses red", False, 150, 30, 22, 43, [42, 46]),
    9: ("play croquet with the Queen of Hearts", False, 150, 30, 23, 45, [52, 47]),
    10: ("show a ticket to the Guard", False, 100, 20, 32, 59, [56]),
    11: ("bring Tweedledum his new rattle", False, 100, 20, 34, 63, [62]),
    12: ("help the White Queen with her shawl and her hair", False, 150, 30, 35, 65, [64, 67]),
    13: ("ask Humpty Dumpty what the poem means", False, 100, 20, 38, 70, [55]),
    14: ("cut the plum-cake for the Lion and the Unicorn", False, 150, 30, 39, 72, [71, 68]),
    15: ("find the White Knight's little box", False, 100, 20, 40, 73, [75]),
}

FINISH_GOALS = 2

RESERVED = set("""n s e w look get drop dig open close unlock read load save start turn take leave restore help
inventory where enter quit north south east west in out up down sw se nw ne southwest southeast northwest northeast
score ask list grab initialize kill fight arrest repair fix battle move go inside outside goal goals players places
the an a on of off from to heavy golden iron plastic wooden small old yellow ancient name names game yes no am i exit
vocabulary please""".split())

ALIASES = {
    "north": "n", "south": "s", "east": "e", "west": "w",
    "southwest": "sw", "southeast": "se", "northwest": "nw", "northeast": "ne",
}

HUB = RIVERBANK

# Route from each start place to the hub (the Riverbank). No gets on the way.
ROUTE_TO_HUB = {
    1: [],
    5: ["w", "s", "w"],
    13: ["s", "s", "e", "n", "e", "up", "up", "s"],
    30: ["in", "up", "out", "w", "s", "w"],
}

# From the riverbank down the rabbit hole to the Long Hall of Doors (in the dark: only walking).
TO_HALL = ["n", "down", "down"]
# From the hall, through the little door, into the Lovely Garden.
TO_GARDEN = TO_HALL + ["get key", "open door", "e"]
# From the riverbank to the Duchess's Door.
TO_DUCHESS = TO_HALL + ["w", "s", "w", "n", "n", "n", "e"]
# From the riverbank, with Kitty, through the looking-glass.
TO_GLASS = ["e", "n", "w", "get kitty", "e", "e", "open mirror", "in"]
# The same, with the candle too.
TO_GLASS_CANDLE = ["e", "n", "w", "get candle", "get kitty", "e", "e", "open mirror", "in"]
# From the Looking-Glass Room to the Railway Carriage.
TO_TRAIN = ["down", "out", "n", "e"]

WALKTHROUGHS = {
    1: TO_GARDEN + ["get tarts", "n", "e", "start king"],
    2: TO_GLASS + TO_TRAIN + ["e", "e", "e", "e", "e", "e", "e", "e", "e", "get crown", "open archway", "in",
                              "start queens"],
    3: ["e", "get wool", "n", "e", "start armchair"],
    4: TO_HALL + ["w", "s", "w", "get gloves", "get fan", "e", "n", "e", "start rabbit"],
    5: ["e", "n", "get comfits", "s", "w"] + TO_HALL + ["w", "s", "start dodo"],
    6: TO_DUCHESS + ["in", "get baby", "out", "e", "start clearing"],
    7: TO_DUCHESS + ["in", "get butter", "out", "e", "n", "get watch", "s", "e", "start hatter"],
    8: TO_GARDEN + ["get paint", "n", "n", "get paintbrush", "s", "s", "e", "start gardeners"],
    9: TO_GARDEN + ["n", "n", "get hedgehog", "n", "get flamingo", "s", "s", "start queen"],
    10: TO_GLASS + ["down", "get ticket", "out", "n", "e", "start guard"],
    11: TO_GLASS + TO_TRAIN + ["e", "get rattle", "e", "start tweedles"],
    12: TO_GLASS_CANDLE + TO_TRAIN + ["e", "e", "e", "e", "get shawl", "w", "in", "turn candle", "get hairbrush",
                                      "out", "start whitequeen"],
    13: TO_GLASS + ["get poem"] + TO_TRAIN + ["e", "e", "e", "e", "e", "start humpty"],
    14: TO_GLASS_CANDLE + TO_TRAIN + ["e", "e", "e", "in", "turn candle", "get knife", "out", "e", "e", "e", "e", "e",
                                      "get cake", "w", "w", "start lion"],
    15: TO_GLASS + TO_TRAIN + ["e", "e", "e", "e", "e", "e", "e", "s", "get box", "n", "start knight"],
}

EXTRA_SCENARIOS = {
    "marmalade bonus": ["e", "n", "w", "get candle", "e", "s", "w", "n", "down", "turn candle", "get marmalade", "up",
                        "s", "e", "n", "drop marmalade"],
    "thimble bonus": TO_HALL + ["w", "s", "get thimble", "n", "e", "up", "up", "s", "e", "n", "drop thimble"],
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
    # No moveable object in a goal room except key (15, room 8) and thimble (21, room 10) (DD10).
    for n, o in OBJECTS.items():
        if "get" in o[8] and o[2] in rooms and n not in (15, 21):
            errors.append(f"moveable object {n} ({o[1]}) is in goal room {o[2]}")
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
