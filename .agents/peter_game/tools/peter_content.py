"""Builds the Peter CSV files from the design model plus the texts, and validates them.

Run: python3 peter_content.py   (writes the three CSV files to ../drafts)
"""
import csv
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from peter_design import PLACES, OBJECTS, GOALS, DIRS  # noqa: E402

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts"))
os.makedirs(OUT, exist_ok=True)

# ---------------------------------------------------------------- places: (description, alternate, message)
PLACE_TEXT = {
    1: ("The nursery at the top of No. 14, where Wendy, John and Michael sleep. Three little beds stand in a row, and a night-light burns by each one. The window is open, because Mrs. Darling always leaves it open for her children. A big chest of drawers stands by the wall. The door to the landing is to the south.",
        "",
        "You can't go that way. You jump off a bed and flap your arms, but you only fall on the floor. Nobody can fly without a little fairy dust. Carry some, then open the window."),
    2: ("A narrow landing at the top of the stairs. The nursery is to the north, the bathroom is to the east and Mr. Darling's dressing room is to the west. The stairs go down to the hall.", "", ""),
    3: ("The front hall of No. 14, with a coat rack and an umbrella stand. Nana carries the umbrellas in her mouth when she takes the children to school. The drawing room is to the west and the kitchen is to the east. The stairs go up, and the front door is to the south.", "", ""),
    4: ("A small bathroom with a tin bath and a cold tap. There is wet soap everywhere: somebody tried to stick something on with it. The landing is to the west.", "", ""),
    5: ("Mr. Darling's dressing room. Mr. Darling works in the City and knows all about stocks and shares. Tonight his tie will not tie, and he is in a terrible temper. The landing is to the east.", "", ""),
    6: ("A warm room with a fire, a piano and a sewing basket. Mrs. Darling sleeps in her chair by the fire. She dreams that the Neverland came very near, and that a strange boy came through the window. The hall is to the east.", "", ""),
    7: ("The kitchen of No. 14, with a big black stove and a table full of pots. It smells of mutton and of soap. The back yard is to the south and the hall is to the west.", "", ""),
    8: ("A small paved yard behind the house. Nana's kennel stands here. Tonight Mr. Darling chained Nana to it, and that is not fair, because Nana is the best nurse in London. The kitchen is to the north.", "", ""),
    9: ("A quiet London street of tall brick houses. The front door of No. 14 is to the north. A long walk to the west takes you to Kensington Gardens. Above the roofs, the stars look down.", "", ""),
    10: ("The Broad Walk of Kensington Gardens. The gates closed at Lock-out Time, and now the Gardens belong to the fairies. Little lights dance under the trees. The street is to the east and the Serpentine is to the south.", "", ""),
    11: ("The bank of the Serpentine, a long lake in the middle of the Gardens. Out in the water is a little island where only birds and fairies live. A line of stepping stones goes east to it. The Broad Walk is to the north.", "", ""),
    12: ("The island of the birds. Here are hatched all the birds that become babies, and here Peter Pan lived long ago, when he was a Betwixt-and-Between, half bird and half boy. The fairies dance here at night, and they leave fairy dust on the grass. The stepping stones go back west.", "", ""),
    13: ("You fly over the rooftops of London! Chimneys and church towers go by below you. Straight below is the open window of the nursery of No. 14. Above you are the stars.", "", ""),
    14: ("You are high among the stars, and they whisper and wink. Peter says that the way to the Neverland is second to the right, and straight on till morning, so the way is to the east. London is below you.", "", ""),
    15: ("You fly over the sea all night. It is cold, you are hungry, and you are not sure how long you have flown. Then, far below, an island shines in the morning sun: the Neverland! Go down to land. The stars are back to the west.", "", ""),
    16: ("A shore of pink coral and white sand. The Neverland looks just as you dreamed it: coral reefs, a blue lagoon, smoke from somewhere in the wood and a black ship far away. The wood is to the north and the Mermaids' Lagoon is to the east.", "", ""),
    17: ("A thick wood full of strange noises. Somewhere a twig snaps. On this island the Lost Boys look for Peter, the pirates look for the Lost Boys, and the crocodile looks for the pirates. The shore is to the south and seven big trees are to the north. A trail goes west and a valley goes east. A tall tree goes up to the treetops.", "", ""),
    18: ("A ring of seven big trees. Each one has a hole in its trunk, as large as a boy. Each hole is a secret way down to the home of the Lost Boys. A huge mushroom grows in the middle. The wood is to the south, a clearing is to the west and a river is to the east. You can go down into a hollow tree.", "", ""),
    19: ("The inside of a hollow tree, as narrow as a chimney. Peter showed you how: you hold your breath and slide down. Warm light comes up from the home below. The way up goes back to the trees.",
         "It is very dark and very narrow. You feel bark on both sides of you. You can go up, or slide down.", ""),
    20: ("One big room under the ground, with a floor that you can dig in if you want to go fishing. A Never tree grows in the middle. There is a big fireplace, and one big bed, where all the boys sleep in a row like sardines. A tiny curtain hangs in the north wall. A hollow tree goes up.", "", ""),
    21: ("A hole in the wall no larger than a bird-cage, with a tiny curtain across it. This is Tink's private room. You are much too big to go in, but you can look: a little couch, a mirror and a chandelier. It is the most beautiful little room in the world. The home is to the south.", "", ""),
    22: ("A sunny clearing in the wood. Here Tootles shot down the Wendy bird with an arrow, because Tink told him that Peter wanted it. The boys built a little house around her while she slept. The seven hollow trees are to the east.", "", ""),
    23: ("A dark, slow river that runs through caves and under the wood. Nobody knows where it comes from. The trees are to the west and a muddy bank is to the south.", "", ""),
    24: ("High in the treetops, where the fairies build their nests. Something red and torn is caught in the branches. From here you can fly up, back over the sea toward London. A tree trunk goes down to the wood.", "", ""),
    25: ("A narrow trail through the wood, trodden by heavy pirate boots. An empty bottle lies in the ferns. The trail goes south to Kidd's Creek and east to the wood.", "", ""),
    26: ("A rocky valley where the wolves live. Their eyes shine at you from the rocks. Peter says that if you bend over and look at wolves between your legs, they run away. The wood is to the west.", "", ""),
    27: ("A warm mud bank beside the river. The mud is full of the marks of a long tail. From somewhere close you hear: tick, tock, tick, tock. The river is to the north.", "", ""),
    28: ("A blue lagoon among rocks. The mermaids sit in the sun and comb their long hair. Their coral caves are deep under the water. Marooners' Rock is to the east and the coral shore is to the west.",
         "",
         "You can't go that way. You dive into the lagoon, but the mermaids splash you with their tails and push you back to the shore. They open their coral caves only to friends of Peter, and they love the music of his pipes."),
    29: ("A flat black rock in the lagoon. Pirates leave sailors here to drown, because at high tide the water covers it. The tide is coming in! The shore is to the west, and something floats on the water to the north.", "", ""),
    30: ("Caves of pink and white coral under the lagoon. Here the mermaids keep their treasures: shells, pearls and things lost from ships. The way up to the lagoon is above you.",
         "It is dark and cold under the water. Somewhere the mermaids laugh at you. The way up is above you.", ""),
    31: ("A big nest that floats on the lagoon. The Neverbird sits on her eggs and screams at you. Water comes in through the bottom of the nest, and it begins to sink. Marooners' Rock is to the south.", "", ""),
    32: ("A quiet creek near the mouth of the pirate river. The Jolly Roger lies at anchor here, low and black in the water. A lantern hangs on a post, and a hat floats against the bank. The trail goes north.",
         "",
         "You can't go that way. The pirates pulled up the rope ladder of the Jolly Roger. A pirate looks down and laughs at you. The pirates fear only one sound: the tick-tock of the crocodile that swallowed a clock."),
    33: ("The deck of the Jolly Roger, the most frightening ship on the sea. Pirates sit about and play dice. A plank sticks out over the side. Hook's cabin is to the west, the galley is to the east and the quarterdeck is to the north. A hatch goes down to the hold, the rigging goes up to the crow's nest, and the rope ladder goes out to the creek.", "", ""),
    34: ("The high deck at the back of the ship, where the captain stands. Long Tom, the pirates' big gun, points at the sky. The deck is to the south.", "", ""),
    35: ("Captain Hook's cabin, neat and elegant, with a table, a chair and a shelf of books. Hook likes good form more than anything. The deck is to the east.",
         "It is dark. You smell cigar smoke. The door to the deck is to the east.", ""),
    36: ("The ship's kitchen, hot and greasy. A sewing machine whirrs in the corner. The deck is to the west.", "", ""),
    37: ("The hold of the Jolly Roger, full of chains, ropes and sacks. Here the pirates lock up their prisoners. A door goes east to the powder magazine. A ladder goes up to the deck.",
         "It is dark, and it smells of tar and old water. Something rattles: chains? A ladder goes up, and there is a door to the east.", ""),
    38: ("A small room full of barrels of gunpowder. Hook lit a fuse here: if the fire reaches the barrels, the whole ship blows up! The hold is to the west.",
         "It is dark, but you hear something hiss, and you smell smoke! The hold is to the west.", ""),
    39: ("A small basket at the top of the mast. From here you can see the whole Neverland: the lagoon, the wood, the coral shore and the smoke from the home under the ground. The deck is far below.", "", ""),
}

# ---------------------------------------------------------------- objects: (read text, description)
OBJECT_TEXT = {
    1: ("", "A little night-light in a saucer. Mrs. Darling lights one by each bed, because night-lights are the eyes a mother leaves behind her to guard her children. Carry it into a dark place and turn it on."),
    2: ("", "Peter Pan's shadow. Nana slammed the window on it when Peter escaped, and it came off. Mrs. Darling rolled it up and put it in a drawer. It is grey and a little crumpled, and it wriggles."),
    3: ("", "The big nursery window. Mrs. Darling always leaves it open, in case her children fly home. With a little fairy dust, you can fly out of it."),
    4: ("", "Three little beds: Wendy's, John's and Michael's. Tonight they are empty."),
    5: ("", "A big chest of drawers. All the drawers are open, and clothes lie everywhere. Somebody looked for something here in a great hurry."),
    6: ("", "A boy in a suit of skeleton leaves, with all his first teeth. He sits on the floor and cries, because his shadow will not stick. He is Peter Pan, the boy who would not grow up."),
    7: ("", "A wet cake of soap. Peter tried to stick his shadow on with it. Soap is good for many things, but not for shadows."),
    8: ("", "A loud alarm clock with a brass bell. It goes tick, tock, tick, tock, just like the crocodile that swallowed a clock. The pirates are afraid of that sound. Carry it to the Jolly Roger, then open the ladder."),
    9: ("MEDICINE. ONE SPOONFUL AT BEDTIME. VERY NASTY. NOT FOR DOGS.",
        "A brown bottle of nasty medicine. Tonight Mr. Darling played a trick: he said that he would drink his medicine if Michael drank his, and then he poured it into Nana's bowl."),
    10: ("", "Mr. Darling's best tie. 'This tie, it will not tie!' he shouts. 'Round the bed-post, yes. But round my neck, no!'"),
    11: ("", "Mrs. Darling, asleep in her chair. She has a sweet mocking mouth, and in one corner of it is a kiss that nobody can get. She dreams about her children."),
    12: ("", "Wendy's needle and a long white thread, in her little sewing bag. Wendy left it here, next to her mother's sewing basket."),
    13: ("", "Liza, the little maid of No. 14. She is busy with the pots and has no time to talk."),
    14: ("", "A big juicy mutton bone from Sunday's dinner. Liza saved it for somebody who deserves it."),
    15: ("", "Nana, a big Newfoundland dog, and the best nurse in London. She takes the children to school, and she knows when a cough needs a stocking round the throat. Tonight Mr. Darling chained her up, and she is very sad."),
    16: ("", "Nana's kennel, with her name painted over the door. A heavy chain goes from the kennel to Nana's collar."),
    17: ("", "Tiny fairies dance in a ring on the grass in the moonlight. They are on their way to a ball. Their voices sound like tiny bells."),
    18: ("", "Solomon Caw, the wise old crow who rules the island. Long ago he tried to teach Peter to be a bird."),
    19: ("", "A thrush's nest, big enough for a small boy. Long ago Peter sailed it on the Serpentine, with his nightgown for a sail."),
    20: ("", "A pinch of glittering fairy dust that the fairies left on the grass. Blow it on yourself, think lovely wonderful thoughts, and you can fly. Carry it, then open the window of the nursery."),
    21: ("", "John's tall black hat. He wore it all the way to the Neverland. It is a little bent, because Long Tom's ball blew it off his head in the sky."),
    22: ("", "Seven hollow trees. Each tree is made to fit one boy. You go in at the top and slide down, and you come up again by holding your breath."),
    23: ("", "A huge mushroom. It is a trick: it is really the chimney of the home under the ground. On cold days, smoke comes out of it."),
    24: ("", "The Never tree. Every morning the boys saw it down to the floor. By tea time it is two feet high, so they put a door on top of it, and it is a table."),
    25: ("", "The Lost Boys: Nibs, Slightly, Curly and the Twins. They fell out of their prams in Kensington Gardens when their nurses looked the other way, and nobody came for them. They wear the skins of bears."),
    26: ("", "Tootles, the humblest of the Lost Boys. He misses most of the adventures, because the big things always happen just when he goes round the corner. He is very sorry that he shot the Wendy bird."),
    27: ("", "John Darling, in his nightshirt. Every day he remembers London a little less."),
    28: ("", "Michael Darling, the youngest. He sleeps in a basket that hangs from the ceiling, because he is the baby of the house. He has almost forgotten his mother."),
    29: ("(A) What was the colour of Mother's eyes? Which was taller, Father or Mother? Was Mother blonde or dark? Answer all three questions if possible. (B) Describe Mother's laugh.",
         "A paper with questions in Wendy's round handwriting. Wendy gives the boys examinations, so that they do not forget their mothers."),
    30: ("", "One of Tootles's old shoes. 'Take it,' says Tootles. 'The sole makes a fine knocker.'"),
    31: ("", "Peter's pipes, made of reeds. When Peter plays them, the mermaids come up to listen. Carry them to the lagoon, then open the caves."),
    32: ("", "Tink, a fairy no bigger than your hand, who mends the fairies' pots and kettles. She is jealous, rude and very brave. Hook put poison in Peter's medicine, and Tink drank it to save Peter. Now her light is very weak."),
    33: ("", "The smallest house you ever saw, with red walls and a mossy green roof. The boys built it around Wendy while she slept. It has roses on the walls, but it has no chimney and no knocker."),
    34: ("", "Wendy Moira Angela Darling, asleep inside the little house. The acorn button that she wore on a chain stopped Tootles's arrow and saved her life."),
    35: ("", "An acorn button on a broken chain. Peter gave it to Wendy as a 'kiss', and it stopped Tootles's arrow. Wendy would like to have it back next to her bed in the nursery."),
    36: ("", "Little fairy nests, each one the size of a teacup. At night they glow like lamps."),
    37: ("", "Michael's big red kite. It flew away from him and got stuck in the treetops. In a strong wind it can lift a child."),
    38: ("", "Wolves with shining eyes. They look hungry. Bend over and look at them between your legs, and maybe they run away."),
    39: ("", "The crocodile. Long ago Peter cut off Captain Hook's hand and threw it to the crocodile. It liked the taste so much that it follows Hook from sea to sea. It also swallowed a clock, so it goes tick, tock inside."),
    40: ("", "Mermaids with long hair. They sit on the rocks and comb it. They are not friendly to anybody but Peter. When you come near, they dive and splash you with their tails."),
    41: ("", "Far below the blue water you see the coral caves where the mermaids live. The way down is shut to strangers."),
    42: ("", "Tiger Lily, a proud and brave princess of the Neverland. Two pirates tied her hand and foot and left her here for the tide. She does not cry, and she does not ask for help."),
    43: ("", "The pirates' little rowing boat. Two pirates sit in it and wait for the tide to cover the rock."),
    44: ("", "A sharp sailor's knife from an old shipwreck. The mermaids keep it with their treasures."),
    45: ("", "The Neverbird, a big brown bird. She will not leave her eggs, not even when her nest begins to sink. She screams at everybody."),
    46: ("", "The Neverbird's nest. It fell into the lagoon, and now it floats. Water comes in through the bottom, and it sinks lower every minute."),
    47: ("", "Two big white eggs with brown spots. The Neverbird will not leave them."),
    48: ("", "The rope ladder of the Jolly Roger. The pirates pulled it up, and it hangs out of reach."),
    49: ("", "A pirate's lantern, black with tar. Carry it into a dark place and turn it on."),
    50: ("", "Gentleman Starkey's hat, a deep tarpaulin, waterproof, with a broad brim. It fell off his head into the creek. It floats like a little boat."),
    51: ("", "The Jolly Roger, Captain Hook's ship, long and black. Her black flag shows a skull and crossbones."),
    52: ("", "A long board that sticks out over the side of the ship. Hook makes his prisoners walk the plank into the sea."),
    53: ("", "Hook's pirates: Cecco, Bill Jukes, Cookson, Gentleman Starkey, Skylights, Noodler and the rest. They are the worst crew that ever sailed the sea, and they are all afraid of their captain."),
    54: ("", "The black flag of the Jolly Roger, with a white skull and crossbones."),
    55: ("", "Captain James Hook. He has long black curls, blue eyes as sad as forget-me-nots, and an iron hook in place of his right hand. He went to a famous school, and he cares more than anything about good form. He fears only one thing: the crocodile."),
    56: ("", "Long Tom, the pirates' big gun. The pirates fired it at the children when they flew to the Neverland."),
    57: ("", "Hook's cigar-holder. It holds two cigars at once, so that Hook can smoke two at a time."),
    58: ("", "A heavy ring of iron keys. One of them opens the hold, where the pirates keep their prisoners."),
    59: ("", "Smee, the bo'sun, at his sewing machine. He is a strangely friendly pirate. He does not know why, but children like him."),
    60: ("", "Smee's sewing machine. Whirr, whirr. Smee mends the pirates' clothes on it, and he is always busy."),
    61: ("", "Smee's big wooden bucket. It holds a lot of water."),
    62: ("", "A fuse that hisses and burns toward the barrels of gunpowder. Hook lit it!"),
    63: ("", "Barrels of gunpowder, enough to blow the Jolly Roger into the sky."),
    64: ("", "A gold piece of eight that a pirate hid in the crow's nest. Mr. Darling always worries about money. Put it in his dressing room, and maybe he smiles for once."),
}

# ---------------------------------------------------------------- goals: (error text, non-owner text, description)
GOAL_TEXT = {
    1: ("Hook laughs at you from the quarterdeck. 'Nobody beats Captain Hook!' You need something that ticks like the crocodile, and the keys of the hold where the pirates keep their prisoners.",
        "Tick, tock! Captain Hook falls from the Jolly Roger, and the crocodile is waiting below!",
        "You wind the alarm clock and hold it over the rail. Tick, tock, tick, tock! Captain Hook goes white. 'The crocodile! It has come for the rest of me!' While the pirates look over the side, you open the hold with the keys, and out come the prisoners, shouting. Peter jumps down from the rigging and crows like a cock. One by one, the pirates jump into the sea. At last Hook stands alone on the rail. 'Bad form,' he says, and he steps off, into the open mouth of the crocodile, which was waiting below. The Jolly Roger is yours!"),
    2: ("The tide comes up the rock, and Tiger Lily is tied hand and foot. You need a knife to cut her ropes, and something to carry you off the rock before the water covers it.",
        "Tiger Lily swims free from Marooners' Rock, and a kite carries her friend up into the sky!",
        "You cut Tiger Lily's ropes with the sailor's knife. She slips into the lagoon and swims away like a fish. The pirates in the dinghy shout and row after her, but she is much too fast. Now the water covers the rock, up to your knees, up to your waist. You hold Michael's kite up into the wind, and it lifts you into the sky. From the shore, Tiger Lily calls to you: 'Tiger Lily never forgets a friend!'"),
    3: ("The window is open, as it always is, but the beds are empty. To bring the children home, you need fairy dust for everybody, and something to make John and Michael remember their mother.",
        "The window of No. 14 is open, and a long line of children flies home!",
        "You put Wendy's examination paper on the window sill and blow the fairy dust out into the night. 'What was the colour of Mother's eyes?' Far away in the Neverland, John and Michael read the question, and they remember. Before morning, a long line of children flies over the rooftops: Wendy, John, Michael and all the Lost Boys. They slip in through the open window and into the little beds. Mrs. Darling wakes up and cannot believe her eyes. She holds out her arms to all of them, and she adopts every Lost Boy, too. Only Peter stays outside, and looks in through the window at the one joy that he can never have."),
    4: ("The boys built a little house around Wendy while she slept, but it is not finished. 'It has no chimney!' says one. 'And no knocker!' says another. You need something for a chimney and something for a knocker.",
        "Knock, knock! The Lost Boys have a mother at last!",
        "You knock the top out of John's tall hat and put it on the roof, and at once smoke comes out. Then you fix the sole of Tootles's shoe to the door, and it makes an excellent knocker. Everybody stands back, and you knock. The door opens, and Wendy looks out. The boys take off their hats. 'Wendy lady, be our mother!' they beg. 'Of course it is frightfully fascinating,' says Wendy, 'but you see, I am only a little girl.' 'That does not matter,' say the boys. So Wendy smiles. 'Very well. I will do my best. Come inside at once, you naughty children. I am sure your feet are damp.'"),
    5: ("Peter sits on the floor and cries. He tried to stick his shadow on with soap, but it does not stick. You need his shadow, and a needle and thread.",
        "A crow of joy comes from the bathroom of No. 14. Peter Pan has his shadow back!",
        "'It will hurt a little,' you tell him. 'Oh, I shan't cry,' says Peter, and he does not. You sew the shadow to his feet with Wendy's needle and thread. It is a little crumpled, but it holds. Peter jumps up and dances, and his shadow dances with him. 'How clever I am!' he crows. 'Oh, the cleverness of me!'"),
    6: ("The Neverbird's nest takes in water and begins to sink. Her eggs need a new home that floats. You need a big waterproof hat.",
        "A pirate's hat floats on the lagoon, and the Neverbird sits on it, happy at last.",
        "You put Starkey's hat on the water and move the eggs into it, one by one. It floats beautifully. At first the Neverbird screams at you, but then she understands. She sits on the hat and spreads her wings over her eggs, and the old nest sinks. To this day, every Neverbird builds her nest in the shape of a hat with a broad brim."),
    7: ("Tink drank the poison that Hook put in Peter's medicine, to save Peter. Now her light grows weaker and weaker. Bring her a little light to hold on to, from a room where children sleep.",
        "Somewhere children clap their hands, and Tink's light shines again!",
        "You put the night-light next to Tink's little couch. Her light flickers. Then you call out to every child who dreams of the Neverland: 'Do you believe in fairies? If you believe, clap your hands! Don't let Tink die!' From far away comes a sound of clapping, then more, and more. Tink's light grows bright again. She jumps up, rings like a little bell and flies round the room, as rude and as happy as ever."),
    8: ("Hook lit a fuse in the powder magazine! It hisses and burns toward the barrels. You need a light to see in the dark, and a bucket of water to throw on it.",
        "Hiss! Somebody puts out Hook's fuse, and the Jolly Roger does not blow up!",
        "In the light of the lantern you see the fuse burn closer and closer to the barrels. You fill Smee's bucket from a barrel of sea water and throw it. Hiss! The fuse goes out in a cloud of steam. Up on the deck, the pirates do not even know how near they came to flying into the sky."),
    9: ("Nana lies by her kennel, on her chain, and looks at you with sad eyes. Mr. Darling played a trick on her with his medicine. You need the nasty medicine, to pour it away, and a treat for a good dog.",
        "Woof! Somebody frees Nana from her chain in the back yard of No. 14.",
        "You pour Mr. Darling's nasty medicine down the drain, where it belongs. Then you give Nana the mutton bone and take off her chain. Nana wags her tail so hard that her whole back end wags with it. Then, like the good nurse she is, she carries her bone up to the nursery to guard the little beds."),
}

FORBIDDEN = ["tinker", "pixie", "tick-tock the", "tick tock croc", "skull rock", "hangman", "never land",
              "cubby", "redskin", "piccaninny", "squaw", "indian", "braves", "second star", "bangarang", "rufio",
              "starcatcher", "following the leader", "disney"]


def rows_to_csv(header, rows):
    buf = io.StringIO()
    w = csv.writer(buf, lineterminator="\n", quoting=csv.QUOTE_MINIMAL)
    w.writerow(header)
    for r in rows:
        w.writerow(r)
    return buf.getvalue()


def engine_parse(line):
    """Same as DatabaseLoader.parseCsvLine + cleanDblQuotes."""
    result, cur, inq, i = [], [], False, 0
    while i < len(line):
        c = line[i]
        if c == '"':
            if inq and i + 1 < len(line) and line[i + 1] == '"':
                cur.append('"')
                i += 1
            else:
                inq = not inq
        elif c == "," and not inq:
            result.append("".join(cur).strip())
            cur = []
        else:
            cur.append(c)
        i += 1
    result.append("".join(cur).strip())
    return [f.replace('""', '"') for f in result]


def main():
    errs = []
    place_header = ["Number", "Place", "South", "North", "West", "East", "SW", "SE", "NW", "NE", "Up", "Down", "In",
                    "Out", "Points", "Status", "Object Dependency", "Message", "Alternate Description", "Description"]
    prow = []
    for n, p in PLACES.items():
        descr, alt, msg = PLACE_TEXT[n]
        exits = [p[1].get(d, 0) for d in DIRS]
        prow.append([n, p[0]] + exits + [p[2], "dark" if p[3] else "", p[3], msg, alt, descr])
        if p[3] and not alt:
            errs.append(f"dark place {n} needs alt text")
        if any(v < 0 for v in p[1].values()) and not msg:
            errs.append(f"locked place {n} needs a message")
    obj_header = ["Number", "Object Name", "Nickname", "Location", "Weight", "Points dropping", "Place to drop/open",
                  "Points taking", "Status", "Verbs", "Text", "Dependent", "Incompatible", "Description"]
    orow = []
    for n, o in OBJECTS.items():
        text, descr = OBJECT_TEXT[n]
        if "read" in o[8] and not text:
            errs.append(f"readable object {n} has no text")
        orow.append([n, o[0], o[1], o[2], o[3], o[4], o[5], o[6], o[7], o[8], text, 0, 0, descr])
    goal_header = ["Number", "Obectivename", "Finish Game", "Points Awarded to owner", "Ponts awared to non-owner",
                   "Verbs", "Location", "Object", "text", "Loc Dep", "Obj Dependency", "Obj Incompatible",
                   "Error text", "Non owner text", "Description"]
    grow = []
    for n, g in GOALS.items():
        err, non, descr = GOAL_TEXT[n]
        grow.append([n, g[0], "y" if g[1] else "n", g[2], g[3], "start", g[4], g[5], "", 0,
                     ",".join(str(d) for d in g[6]), "", err, non, descr])
    files = {
        "peterplaces.csv": (rows_to_csv(place_header, prow), 20),
        "peterobjects.csv": (rows_to_csv(obj_header, orow), 14),
        "petergoals.csv": (rows_to_csv(goal_header, grow), 15),
    }
    words = 0
    for name, (text, cols) in files.items():
        for ln, line in enumerate(text.strip("\n").split("\n"), 1):
            f = engine_parse(line)
            if len(f) != cols:
                errs.append(f"{name} line {ln}: {len(f)} columns")
        if "%" in text:
            errs.append(f"{name} contains %")
        low = text.lower()
        for bad in FORBIDDEN:
            if bad in low:
                errs.append(f"{name} contains forbidden '{bad}'")
        words += len(text.split())
        with open(os.path.join(OUT, name), "w") as fh:
            fh.write(text)
    if errs:
        print("ERRORS")
        for e in errs:
            print(" -", e)
        sys.exit(1)
    print(f"OK: CSV files written to {OUT} ({words} words)")


if __name__ == "__main__":
    main()
