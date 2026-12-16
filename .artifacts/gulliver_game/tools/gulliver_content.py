"""Builds the "The Adventures of Gulliver" CSV files from the design model plus the texts, and validates them.

Run: python3 -B gulliver_content.py   (writes the master CSV and the three data CSV files to ../drafts)
All texts are new. The events come only from Jonathan Swift's book "Gulliver's Travels" (1726).
Nothing comes from the films, the cartoons, the TV series or any later version (see FORBIDDEN and the plan, section 4).
Only very short phrases come from the book: "the thing which is not", "Grildrig", "most puissant Emperor".
The softer changes of the plan (section 2) are in the texts: no killing, the fire is put out with a hat of seawater,
the wasps are driven away, the Yahoos are shown gently, the canoe is made of oak and sealskins.
The word "Yahoo" is used only inside the story text, never in a title, a place name, an object name or a nickname.
"""
import csv
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from gulliver_design import PLACES, OBJECTS, GOALS, DIRS, START_PLACES  # noqa: E402

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts"))
os.makedirs(OUT, exist_ok=True)

TITLE = "The Adventures of Gulliver"
PREFIX = "gulliver"

DESCRIPTION = ("You are Lemuel Gulliver, a ship's surgeon from Redriff, near London. Four times you sail away, and four "
               "times a storm, a shipwreck or a mutiny leaves you in a land that no map shows: Lilliput, where the "
               "people are six inches tall; Brobdingnag, where the people are as tall as church towers; Laputa, the "
               "flying island of clever people who cannot do anything useful; and the country of the Houyhnhnms, where "
               "wise horses rule. Find your way home from each land, and bring back something to prove your story.")

# ---------------------------------------------------------------- places: (description, alternate (dark), message)
PLACE_TEXT = {
    1: ("Your small house in Redriff, near the docks on the river Thames. Your wife Mary sits by the fire with Johnny and Betty. They are happy that you are home, but they know that you cannot stay away from the sea for long. A ship's lantern hangs by the door. The quay is to the south, and your stable is to the east.", "", ""),
    2: ("The busy quay at Redriff, on the river Thames. Sailors roll barrels, and gulls cry over the masts. Four ships are ready to sail: the Antelope to the southeast, the Adventure to the south, the Hopewell to the southwest and your own ship to the northeast. When a ship sails, there is no turning back: only the end of the voyage brings you home. Steps go down into the hold of an old hulk. Your house is to the north. A boat goes west, up the river to Gresham College in London, and the road to Greenwich goes east.", "", ""),
    3: ("The damp hold of an old hulk that will never sail again. Sailors store ropes and barrels here, and rats run between them. Your old sea chest is here, and in it are your notebook, pen and ink. Steps go up to the quay.",
        "It is too dark to see. Something squeaks and runs over your foot. Steps go up to the quay.", ""),
    4: ("A fine old college in the City of London, where gentlemen of science meet to talk about the stars, the sea and the wonders of the world. The Keeper of the Rarities shows visitors his cabinet of strange things: shells, bones, stones and dried fish. He is always looking for something new. A map shop is to the north. The boat to the quay is to the east.", "", ""),
    5: ("A smooth bowling green at Greenwich, on a hill above the river. The grass is soft and sweet, but it grows much too fast. The keeper of the green walks up and down and wonders how to keep it short. The road to the quay is to the west.", "", ""),
    6: ("A small shop full of maps and globes. The map-seller makes the best charts in London, but there are many empty places on his maps, far away in the great seas, where nobody has ever been. A big map of the world hangs on the wall. Gresham College is to the south.", "", ""),
    7: ("Your own stable, clean and sweet with fresh hay. Two young horses look at you over the door of their stall. Your house is to the west.", "", ""),
    8: ("The deck of the Antelope, a merchant ship, far away in the South Sea. A violent storm drives the ship onto a rock, and it splits in two. You jump into the sea and swim as far as you can, pushed by the wind and the tide. The only way is south, to the land.", "", ""),
    9: ("A low beach with short, soft grass. You woke up here on your back, and you could not move: your arms, your legs and even your long hair were tied to the ground with hundreds of thin strings. Little people, no taller than your hand, climbed over you. Now they have cut the strings, and they bring you food and wine by the barrel, which for you is only a cup. Your hat and your pocket pistols lie on the sand. An old temple is to the north. A road goes east.", "", ""),
    10: ("A large old temple, the biggest building in the kingdom. Nobody uses it any more, so the Emperor made it your home. You can just creep in through the door. Ninety-one tiny chains hold your left leg to the wall, but they let you walk a little way. Two officers with pen and ink wait here: before you are free, they must search your pockets and write down everything that they find. The beach is to the south.", "", ""),
    11: ("A broad road to Mildendo, the capital city. The fields beside it look like beds of flowers, and the tallest trees are only seven feet high. Your scimitar lies in the dust: the people dragged it here with many ropes. The city wall, two and a half feet high, is to the east. The beach is to the west.", "", ""),
    12: ("The streets of Mildendo. You step over the city wall very carefully, and you walk sideways along the main street, so that you do not tread on anybody. People look at you from every window, and some sit on the roofs. Beside a smithy lies a bundle of little bars, good for hooks. The Emperor's palace is to the north. A big hall is to the east. The road goes west, and a path goes northeast, to the coast.", "", ""),
    13: ("The inner court of the palace. You lie down on your side to look in at the windows of the royal rooms. The Emperor of Lilliput, a little taller than the people around him, stands in the court. He wears a gold helmet with a feather and holds a tiny sword. On a table is a purse of two hundred sprugs, the gold coins of Lilliput. The Empress's apartments are to the east. The street is to the south.", "", ""),
    14: ("The apartments of the Empress. Smoke pours out of a window! A maid of honour fell asleep while she read a book, and her candle set the curtains on fire. The people run with buckets the size of thimbles, but the flames grow higher and higher. The inner court is to the west.", "", ""),
    15: ("A long hall where the court comes to watch the rope dancers. In Lilliput, a person who wants a high post at court must dance on a thin white thread, high above the floor. The one who jumps highest without falling gets the job. Flimnap the Treasurer is the best of all. A coil of the dancers' strongest rope lies in a corner. The street is to the west.", "", ""),
    16: ("The northeast coast of Lilliput. Across a channel, about eight hundred yards wide, lies the island of Blefuscu, the enemy of Lilliput. The two empires fight a long war about eggs: in Lilliput the law says that you must break your egg at the small end, but the people of Blefuscu break their eggs at the big end. Your spectacles lie on a rock, where you left them after you looked at the enemy fleet. The channel is to the east. A path goes southwest, to the city.", "", ""),
    17: ("You wade into the channel. In the middle the water is deep, and you swim a little. Ahead, in the harbour of Blefuscu, fifty warships lie at anchor, ready to attack Lilliput. When the sailors see you, they jump into the sea in fright and swim to the shore. The harbour is to the east. The coast of Lilliput is to the west.", "", ""),
    18: ("The harbour of Blefuscu. The war is over, and the people of Blefuscu are friendly to you now. They are just as small as the people of Lilliput. Some of them sew a sail for a boat, from thirteen folds of their strongest linen. A beach is to the north. The channel is to the west.", "", ""),
    19: ("A beach on the far side of Blefuscu. A real boat lies here, as big as a boat at home. A storm brought it from some ship, and with the help of the people you turned it over and mended it. Six tiny cows and a flock of tiny sheep graze nearby. The harbour is to the south. The open sea is out, beyond the waves.", "",
         "You can't go that way. The boat has oars, but it has no sail, and the sea is very wide. Carry a sail, type open boat, then go out."),
    20: ("Your boat rises and falls on the open sea. On the third day you see a sail, and an English merchant ship picks you up. The captain does not believe your story until you show him the little things from Lilliput. The ship takes you home. The only way is east, to England.", "", ""),
    21: ("The deck of the Adventure, far from any land that you know. The ship needs fresh water, so a boat takes you and some sailors to the shore. You walk inland alone, to look around. When you come back, your shipmates are rowing away as fast as they can, and a giant walks after them through the sea. The only way is south, to the shore.", "", ""),
    22: ("A rocky shore. Everything here is huge: the stones are as big as houses, and the waves are as tall as hills. The giant gives up the chase and walks back to the land. You hide behind a rock. A great field of corn is to the north.", "", ""),
    23: ("A field of corn, where the stalks are forty feet high. You walk for an hour and do not reach the end. Giant farm workers cut the corn with blades as big as six scythes. One of them nearly steps on you, and you cry out as loudly as you can. He picks you up between his finger and thumb and carries you to his master, the farmer. The farmer's house is to the north. The shore is to the south.", "", ""),
    24: ("The farmer's kitchen. The table is thirty feet high. The farmer's wife screams when she sees you, as if you are a spider, but soon she is very kind to you. A cat three times bigger than an ox purrs beside the fire, as loud as a dozen weavers at their looms. A sewing needle as long as a lance lies on the floor. The cornfield is to the south. The road to the market town is to the east.", "", ""),
    25: ("The Green Eagle Inn, in the market town. The farmer shows you here for money, as a strange little animal, on a table in a big room. You walk, you bow, you dance and you drink from a thimble, and the noisy crowd laughs and claps. The showman's two round sticks lie on the table: for you, each one is as thick as a club. The farmer's house is to the west. The road to the royal city is to the east.", "", ""),
    26: ("The great hall of the palace in Lorbrulgrud, the royal city. The Queen bought you from the farmer, and now you live at court. The King, a wise and kind ruler, likes to talk with you about England. Glumdalclitch, the farmer's daughter, came with you as your nurse, and her room is up the stairs. The Queen's chamber is to the north, the music room is to the east and the King's dressing room is to the northwest. The garden is to the south, and the road to the market town is to the west.", "", ""),
    27: ("The Queen's chamber. The Queen likes you very much and keeps you near her at every meal. You have your own little table and chair on top of her table. The Queen's dwarf, who is jealous of you, once dropped you into a bowl of cream. The Queen would love a present from you. The great hall is to the south.", "", ""),
    28: ("Glumdalclitch's room. She is nine years old and only forty feet tall, small for her age. She made you a bed in a doll's cradle, she sews your shirts and she teaches you her language. She calls you Grildrig, her little man. In her box of treasures she keeps a few of the Queen's hairs, from the Queen's comb, and three wasp stings, each one as long as your finger and as sharp as a needle. Stairs go down to the great hall.", "", ""),
    29: ("The music room. Here stands the Queen's spinet, a keyboard instrument sixty feet long. Each key is a foot wide. You want to play an English tune for the King and the Queen, but your hands are much too small to press the keys. The great hall is to the west.", "", ""),
    30: ("The King's dressing room. The King's barber shaves the King twice a week, and he saves for you some of the stubble from the King's beard: each hair is as stiff as a wire. On a shelf is a tooth that the King's surgeon pulled from a footman. It is a foot long. The great hall is to the southeast.", "", ""),
    31: ("The palace garden. The dwarf apple trees are taller than an English church. Today the Queen's breakfast is on a table under the trees, with a sweet cake in the middle. Twenty wasps, as big as larks, buzz around it, and the maids run away screaming. The great hall is to the north. A road goes south, to the sea.", "", ""),
    32: ("The seashore, on the south coast of the kingdom. The King and the Queen come here on a summer journey, and Glumdalclitch is with you. Your travelling box stands on the rocks. It is a little wooden room with a bed, a hammock, chairs and windows, and a big ring on the roof for carrying it. The garden is to the north. You can go in, into your box.", "", ""),
    33: ("Inside your travelling box. You lie down in your hammock, and the sea air makes you sleepy. Suddenly the box shakes, and you feel it rise into the air: an eagle has taken the ring in its claws! If you stay in the box, it will carry you up and away. The door goes out to the seashore.", "", ""),
    34: ("The eagle carries your box high over the sea. Other eagles chase it, and it lets go. The box falls into the sea with a great splash, but it floats. Hours later, sailors from an English ship see it. They lift it onto the deck with you inside, and the kind Captain Wilcocks takes you home. For days you shout at everybody, because you think that they cannot hear you, as with the giants. The only way is east, to England.", "", ""),
    35: ("The deck of the Hopewell, in the seas of the East. A great storm blows for days. When it is over, the ship is badly damaged, and the captain sends you away in a little canoe with food for four days, to look for help. The only way is south, to a rocky islet.", "", ""),
    36: ("A small rocky islet in the sea. The sun is hot, and there is nothing to eat. Suddenly a great shadow covers the sun: a whole island floats in the air above you! People look down at you from its edge, and a long chain hangs from it. If you wave something to them, they may pull you up. To the east, across a narrow strait, is the coast of a big country.", "",
         "You can't go that way. The people on the flying island look down at you, but they are lost in thought and do not see you. Wave your handkerchief: carry it, type open chain, then go up."),
    37: ("The court of Laputa, the flying island. The people here think only about mathematics and music. One of their eyes turns in, and the other looks up at the sky. They think so hard that they forget to listen and to speak, so each lord has a flapper: a servant with a bladder full of dried peas on a stick, who taps him on the mouth when he must speak and on the ear when he must listen. A gallery is to the north, and a workroom is to the east. In the middle of the island, a way goes in, to a great cave. When the island floats over the land, a chair on a chain goes down to the city of Lagado.", "", ""),
    38: ("The gallery of the mathematicians. At dinner they cut the mutton into triangles and the bread into cones and cylinders. On the walls are drawings of stars, circles and numbers. A chart of the flying island lies on a table, next to a wax candle. The court is to the south.", "", ""),
    39: ("The tailor's workroom. To make you a suit, the tailor measured you with a quadrant, a rule and compasses, and he wrote down long sums. After six days the suit was ready, and it did not fit at all, because he made one mistake in his numbers. A brass quadrant lies on the bench. The court is to the west.", "", ""),
    40: ("The astronomers' cave, deep in the middle of the island. Here hangs the great lodestone, a magnet six yards long. When the astronomers turn it one way, the island rises. When they turn it the other way, the island goes down or moves along. Today the island wobbles, because nobody can measure the right angle for the stone. You can go out, to the court.",
        "It is too dark to see. Something huge hums quietly in the dark, and the floor tilts a little under your feet. You can go out, to the court.", ""),
    41: ("The streets of Lagado, the capital of Balnibarbi, the country under the flying island. The houses are half ruined, and the people walk fast, with wild eyes and ragged clothes. Their fields are empty, because everybody follows the new methods of the Academy, and none of the methods works yet. The Academy is to the north. A fine farm is to the east. A port is to the south, where boats sail to the other islands. The rocky islet is to the west, across the strait.", "", ""),
    42: ("The Grand Academy of Lagado, with five hundred rooms full of inventors. One of them wants to build houses from the roof down. Another wants to make silk from spiders. A thin man with sooty hands and a long beard has worked for eight years to get sunbeams out of cucumbers. And in the biggest room stands the word frame, a machine that writes books by chance. The street is to the south.", "", ""),
    43: ("The farm of Lord Munodi, the only good farm in the country. His fields are full of corn and his house is beautiful, because he still farms in the old way, and his neighbours laugh at him for it. He shows you a sealed jar that an inventor from the Academy left with him: inside are sunbeams from cucumbers, to warm a garden in a cold summer. The street is to the west.", "", ""),
    44: ("Glubbdubdrib, the island of the sorcerers. The Governor can call up the spirits of famous people from long ago, for one day only. His pale guests are gentle and polite, and they answer your questions: Alexander the Great, Hannibal, old Homer and wise Aristotle. Then they fade away like mist in the morning sun. Boats go north, back to Lagado, and south, to Luggnagg.", "", ""),
    45: ("The harbour of Luggnagg. Here, now and then, a child is born with a red spot above the left eye: a Struldbrug, who will never die. At first you think that they must be the happiest people in the world. But they grow older and older and very tired, and they wish that they could rest. The King of Luggnagg gave you a red diamond as a farewell gift. A ship is ready to sail: you can go in, on board. Glubbdubdrib is to the north.", "", ""),
    46: ("The ship from Luggnagg sails east for many weeks. Then you change to a Dutch ship that sails to Europe. At last you arrive in the Downs, and you take a boat up the river to Redriff. The only way is east, to England.", "", ""),
    47: ("The deck of your own ship. You are the captain now. But on the voyage your crew turn against you. They lock you in your cabin, and after many weeks they row you to an unknown shore and leave you there. The only way is south, to the beach.", "", ""),
    48: ("A lonely beach. The mutineers row back to the ship and sail away. Seals sleep on the rocks, and a pile of sealskins lies on the sand, left by hunters long ago. A wood is to the north. A green meadow is to the east.", "", ""),
    49: ("A wild wood. Strange, hairy creatures sit in the trees. They look a little like people, but they are rough and greedy, and they shout and quarrel all day. In this country they are called Yahoos. You walk away from them quickly. The beach is to the south.", "", ""),
    50: ("A wide green meadow. A grey horse and a bay horse come to look at you. They walk around you, touch your coat gently with a hoof and neigh to each other, as if they talk about you. These are Houyhnhnms: horses who are wise, kind and always truthful. A house is to the north. A big field is to the east. A cove is to the south. The beach is to the west.", "", ""),
    51: ("The house of the dapple-grey Houyhnhnm, long and low, with a roof of straw. Inside it is clean and quiet. The grey Houyhnhnm is your master here. He wants to know where you come from, but first you must learn his language, which sounds like the neighing of a horse. The meadow is to the south. A stall is to the east.", "", ""),
    52: ("The stall of the sorrel nag, a servant of your master. He looks after you kindly and brings you oats and milk. On a shelf are an oat cake, which you learned to bake yourself, and a pot of tallow. The house is to the west.", "", ""),
    53: ("The field of the Grand Assembly. Every four years the Houyhnhnms of the whole country meet here to talk. This year they talk about you: they say that you are a kind of Yahoo, and that you must swim back to the place that you came from. Your master is very sad, but he cannot change their minds. An oak grove is to the north. The meadow is to the west.", "", ""),
    54: ("A quiet grove of oak trees. The sorrel nag helped you to cut oak planks for a canoe. A paddle, which you carved from a branch, leans against a tree. The field is to the south.", "", ""),
    55: ("A quiet cove with a sandy beach. Here lies the canoe that you are building. It is almost ready, but it would be stronger with more planks, skins to cover it and tallow for the seams. The meadow is to the north. The open sea is out, beyond the waves.", "",
         "You can't go that way. The canoe floats, but you cannot move it without something to row with. Carry the paddle, type open canoe, then go out."),
    56: ("Your canoe rides over the waves. Your master and the sorrel nag stand on the shore and watch you go. 'Take care of yourself, gentle Yahoo,' calls the nag. After some days a Portuguese ship picks you up. The captain, Pedro de Mendez, is the kindest man that you ever met, and he gives you his own clothes. The ship takes you to Lisbon, and from there you sail home. The only way is east, to England.", "", ""),
}

# ---------------------------------------------------------------- objects: (read text, description)
OBJECT_TEXT = {
    1: ("", "A ship's lantern of brass and horn. Carry it into a dark place and turn it on to see."),
    2: ("", "Mary, your wife. She is patient and kind, and she worries about you every time that you go to sea."),
    3: ("", "Johnny and Betty, your son and your daughter. They want to hear your stories again and again."),
    4: ("", "The river Thames, full of boats, barges and ships from all over the world."),
    5: ("", "Four ships, ready to sail: the Antelope, the Adventure, the Hopewell and your own ship. Each one goes on a long voyage."),
    6: ("", "Your notebook, with a pen and a bottle of ink. You write down everything that you see on your voyages."),
    7: ("", "Old ropes, empty barrels and a few rats. Nothing useful."),
    8: ("", "The Keeper of the Rarities, an old gentleman with a magnifying glass. He loves strange things, but he does not believe stories without proof."),
    9: ("", "A tall cabinet with glass doors, full of shells, bones, stones and a dried fish with two heads. One shelf is still empty."),
    10: ("", "The keeper of the bowling green, with a big pair of shears. Cutting the grass by hand takes him all day."),
    11: ("", "The map-seller, with ink on his fingers and a pen behind his ear. He loves news of new lands."),
    12: ("TERRA INCOGNITA. Here nobody knows what there is. Ships that go too far do not come back with a map.", "A big map of the world, with many empty spaces in the great seas. There is writing in one of them."),
    13: ("", "Two young horses, a grey and a bay. They are gentle and clever, and they listen when you talk to them."),
    14: ("", "Black clouds, high waves and a howling wind. The storm is much too strong for the ship."),
    15: ("", "Thousands of people, all about six inches tall. They are clever, busy and very proud of their little kingdom."),
    16: ("", "Your hat, a big felt hat. The people of Lilliput found it on the beach and brought it back to you with a team of horses."),
    17: ("", "Your pocket pistols. The people of Lilliput are very afraid of them."),
    18: ("", "Two officers of the Emperor, with pen, ink and paper. They must make a list of everything that you carry."),
    19: ("", "Ninety-one tiny chains, like the chains of a lady's watch. Together they hold you by the left leg."),
    20: ("", "Your scimitar, a curved sword. To the people of Lilliput it is as big as a ship's mast."),
    21: ("", "The wall of the city, two and a half feet high and about a foot thick. Watch towers stand along it."),
    22: ("", "Neat little houses of three and four floors. The roofs are no higher than your knee."),
    23: ("", "A bundle of little iron bars, as thick as knitting needles. You can bend them into hooks."),
    24: ("", "The Emperor of Lilliput, the delight and terror of the universe, as his people say. He is almost a finger's width taller than his courtiers, and that is enough to make them afraid of him."),
    25: ("", "A purse of two hundred sprugs, the gold coins of Lilliput, a gift from the Emperor. Mary would be glad to keep it at home in Redriff."),
    26: ("", "Bright flames at a palace window. The fire is spreading fast."),
    27: ("", "Flimnap the Treasurer, who jumps on the rope at least an inch higher than anybody else in the kingdom."),
    28: ("", "A coil of the rope dancers' strongest rope. For you it is as thin as string, but if you twist it three times, it makes a good cable."),
    29: ("", "Your spectacles, which you keep in a secret pocket. They can protect your eyes."),
    30: ("", "The island of Blefuscu, across the channel. Through your spectacles you can see its harbour, full of warships."),
    31: ("", "Fifty warships of Blefuscu, each one as long as your arm. They lie at anchor, ready to attack Lilliput."),
    32: ("", "The people of Blefuscu, as small as the people of Lilliput and just as busy."),
    33: ("", "A sail made of thirteen folds of the strongest linen of Blefuscu. It is just big enough for a real boat."),
    34: ("", "Six tiny cows and a flock of tiny sheep, a gift from the people of Blefuscu. All of them fit in your coat pockets."),
    35: ("", "A real boat, as big as a boat at home. It has oars, but it has no sail."),
    36: ("", "An English merchant ship, coming home from Japan through the South Sea."),
    37: ("", "Your shipmates. They row as fast as they can and do not look back."),
    38: ("", "A giant, as tall as a church tower. Each of his steps is ten yards long."),
    39: ("", "Stalks of corn, forty feet high. You are like a mouse in a forest."),
    40: ("", "A cat three times bigger than an ox. She watches you with great green eyes, but the farmer's wife holds her back."),
    41: ("", "A sewing needle as long as a lance. You can just carry it."),
    42: ("", "A noisy crowd of giants. They push and shout to get a better look at you."),
    43: ("", "Two round sticks, as thick as clubs for you. You can carry one in each hand."),
    44: ("", "The King of Brobdingnag, a wise and kind ruler. He asks you many questions about England and is surprised by some of your answers."),
    45: ("", "The Queen of Brobdingnag. She is very fond of you and likes to watch you eat at her table."),
    46: ("", "The Queen's dwarf, the smallest man in the kingdom. He is only thirty feet tall, and he is jealous of you."),
    47: ("", "Glumdalclitch, the farmer's daughter, your nurse and your best friend in Brobdingnag. She loves you like a doll and looks after you very carefully."),
    48: ("", "A few long hairs from the Queen's comb. Each one is strong enough to weave."),
    49: ("", "Three wasp stings, each one as long as your finger and as sharp as a needle. Nobody in England has ever seen stings like these."),
    50: ("", "The Queen's spinet, sixty feet long. Each key is a foot wide."),
    51: ("", "The King's barber, with a razor as long as a scythe."),
    52: ("", "Stubble from the King's beard. Each hair is as stiff as a wire."),
    53: ("", "A giant footman's tooth, a foot long and four inches round. The King's surgeon pulled it out by mistake."),
    54: ("", "Twenty wasps, as big as larks, buzzing around the Queen's sweet cake."),
    55: ("", "Dwarf apple trees, taller than an English church. When an apple falls, it is like a barrel falling from the sky."),
    56: ("", "Your travelling box, a little wooden room made for you by the Queen's carpenter. It has a big ring on the roof."),
    57: ("", "A silk hammock, hung from the roof of the box so that you do not feel the bumps of the road."),
    58: ("", "The great claws of an eagle, holding the ring of your box."),
    59: ("", "A little canoe with a sail, a paddle and food for four days."),
    60: ("", "Your white handkerchief. It is big enough to wave."),
    61: ("", "A long chain hanging from the flying island, with a seat at the end."),
    62: ("", "Flappers with bladders full of dried peas on short sticks. They tap their masters on the mouth and on the ears."),
    63: ("", "Courtiers lost in deep thought. One of them nearly walks off the edge of the island."),
    64: ("LAPUTA. A round island, seven thousand eight hundred and thirty-seven yards across. It floats in the air and moves over the land of Balnibarbi, by the power of a great lodestone.", "A chart of the flying island, drawn by the mathematicians, with a lot of numbers. There is writing on it."),
    65: ("", "A shoulder of mutton, cut into a perfect triangle."),
    66: ("", "A wax candle. Carry it into a dark place and light it to see."),
    67: ("", "The tailor, who is still doing his sums."),
    68: ("", "A brass quadrant, for measuring angles."),
    69: ("", "The great lodestone, a magnet six yards long, turning slowly on its axle."),
    70: ("", "Ruined houses with holes in the roofs. Nobody has time to mend them."),
    71: ("", "An inventor with sooty hands, a long beard and burnt clothes. He has worked on his sunbeams for eight years."),
    72: ("THE OF RIVER SLOWLY GREEN WHEN KING SOFTLY BIG. The words make no sense at all.", "The word frame, a big wooden frame full of little blocks with words on them. When the students turn the handles, the words change places. There is writing on it."),
    73: ("", "Lord Munodi, a kind and sensible man. He farms in the old way, and his farm is the only one that works."),
    74: ("", "A sealed glass jar, full of sunbeams from cucumbers. It feels warm in your hands."),
    75: ("", "The Governor of Glubbdubdrib and his pale guests from long ago. They come and go like mist."),
    76: ("", "A Struldbrug, very old and very tired, with a red spot above his left eye. He will never die, and he is not happy."),
    77: ("", "A red diamond, a farewell gift from the King of Luggnagg. Mary would be glad to keep it at home in Redriff."),
    78: ("", "The captain of the ship, a quiet man who has sailed in these seas for twenty years."),
    79: ("", "The mutineers, your old crew. They do not look at you."),
    80: ("", "A pile of sealskins, dry and strong. They can cover a boat."),
    81: ("", "Rough, hairy creatures in the trees. They shout and quarrel, and you stay away from them."),
    82: ("", "A grey horse and a bay horse. They look at you with kind, clever eyes."),
    83: ("", "The dapple-grey Houyhnhnm, your master. He is wise and gentle, and he never says anything that is not true."),
    84: ("", "The sorrel nag, a young servant horse. He is your best friend in this country."),
    85: ("", "An oat cake that you baked yourself on hot stones. It is the last one."),
    86: ("", "A pot of tallow. It fills the seams of a boat so that no water comes in."),
    87: ("", "The Grand Assembly of the Houyhnhnms. They talk calmly and never quarrel."),
    88: ("", "Planks of oak, cut and smoothed. They are good for a canoe."),
    89: ("", "A paddle that you carved from an oak branch."),
    90: ("", "A canoe of oak, four yards long. It is almost ready."),
    91: ("", "A Portuguese ship with white sails, coming closer and closer."),
}

# ---------------------------------------------------------------- goals: (error text, non-owner text, owner text)
GOAL_TEXT = {
    1: ("The keeper looks at the long grass. 'I need some sheep to keep the grass short,' he says, 'but sheep are much too big and heavy for a bowling green. If only there were very small ones!'",
        "Somebody brings tiny cows and sheep to graze at Greenwich!",
        "You take the six tiny cows and the little sheep out of your pockets and set them down on the grass. They begin to eat at once. The keeper laughs with joy. 'They are perfect!' he says. 'They will keep the grass as short as velvet, and they will never hurt the green.' People come from all over London to see them. One day, you think, the fine wool of the tiny sheep will make the softest cloth in England. Your first voyage is over, and your story is proved."),
    2: ("The Keeper of the Rarities shakes his head. 'Giants? Nonsense!' he says. 'Bring me proof: something from the mouth of a giant, and something from one of their wasps.'",
        "Somebody gives the Keeper of the Rarities proof of the land of the giants!",
        "You give the Keeper three wasp stings, each one as long as your finger and as sharp as a needle, and the giant footman's tooth, a foot long. The Keeper looks at them through his magnifying glass for a long time. 'Wonderful!' he says at last. 'These must go in the cabinet, where everybody can see them.' The gentlemen of the college cannot stop talking about them. Your voyage to Brobdingnag is over, and your story is proved."),
    3: ("The map-seller looks at his map. 'There is nothing here but empty sea,' he says. 'If you were really there, bring me a chart.'",
        "Somebody gives the map-seller a chart of the flying island!",
        "You open the chart of the flying island on the counter. The map-seller reads the numbers, and his eyes grow wide. 'Seven thousand eight hundred and thirty-seven yards across,' he whispers, 'and it floats in the air!' He copies it at once and draws Laputa, Balnibarbi and Luggnagg in the empty seas of his map. Soon every new map in London shows the lands of your third voyage. Your story is proved."),
    4: ("Your horses look at you over the door of the stall. They are glad that you are home. You wish that you had something from the country of the Houyhnhnms to share with them.",
        "Somebody comes home and talks for hours with two horses!",
        "You give your two young horses the last oat cake from the country of the Houyhnhnms, and they eat it from your hand. Then you sit down in the clean straw and talk to them, four hours every day, about your master, the sorrel nag and the wise Houyhnhnms. They do not answer, but they listen very kindly. Mary shakes her head and smiles. Slowly you learn to sit at the table with your family again. Your last voyage is over, and you are home for good."),
    5: ("The two officers wait with pen and ink. 'Before you are free,' they say, 'the Emperor wants all your weapons: the great sword and the little iron tubes that make thunder.'",
        "Somebody gives up all his weapons, and the Emperor sets him free!",
        "The officers climb into your pockets and write down everything: a comb like a fence, a snuffbox full of dust that makes them sneeze, and a great engine that makes a noise like a water mill. It is your watch. Then you give the Emperor your scimitar and your pistols. You fire one pistol into the air, and a hundred people fall down in fright, but nobody is hurt. The Emperor is pleased. He takes off the chains, and you promise to help Lilliput in peace and in war. Now you are free to walk through the whole kingdom."),
    6: ("The flames grow higher. The little buckets of Lilliput are much too small. You need something of your own that can carry a lot of water.",
        "Somebody puts out the fire at the palace with a hatful of seawater!",
        "You run to the sea, fill your hat with salt water and run back. With one great splash you pour it over the burning window, and the fire goes out. The palace is saved! The Empress is cross, because her rooms are full of seawater, but the Emperor thanks you, and the people cheer in the streets."),
    7: ("The warships of Blefuscu lie at anchor. To pull them away you need strong cables, hooks to fix to the ships, and something to keep the arrows out of your eyes.",
        "Somebody pulls the whole fleet of Blefuscu across the channel!",
        "You put on your spectacles, so that the arrows cannot hurt your eyes. The sailors of Blefuscu shoot thousands of them, and they prick your hands and your face like pins, but your eyes are safe. You fix a hook to the bow of every ship, tie all the cables together and cut the anchor ropes. Then you walk back across the channel, pulling fifty warships behind you. On the shore of Lilliput the whole court cheers, and you shout: 'Long live the most puissant Emperor of Lilliput!' Later you help the two empires to make peace."),
    8: ("The keys of the spinet are much too big for your hands. You need something to hit them with.",
        "Somebody plays an English jig on the Queen's spinet!",
        "Glumdalclitch puts a bench in front of the keys, and you stand on it with a round stick in each hand. Then you run up and down the bench as fast as you can and hit the keys with the sticks. It is very hard work, but you play a lively English jig. The King and the Queen clap their hands, and you lie down on the bench, out of breath."),
    9: ("The Queen smiles at you. You want to make her a present, a little comb and a purse, but you need the right things to make them from. Perhaps the King's barber and Glumdalclitch can help.",
        "Somebody gives the Queen a tiny comb and a purse made of her own hair!",
        "You fix the stiff stubble from the King's beard into a thin strip of wood, and it makes a fine little comb. Then you weave the Queen's hairs into a tiny purse, with her name in gold letters. The Queen is delighted. She shows the purse to everybody at court, and she keeps the comb in her cabinet of treasures."),
    10: ("The wasps buzz around the cake, as big as birds. You need something long to wave at them.",
         "Somebody drives twenty giant wasps away from the Queen's cake!",
         "You jump onto the table with the sewing needle in your hands, like a knight with a lance, and you wave it at the wasps. They buzz angrily around your head, but they cannot get past the point. One by one, they give up and fly away over the garden wall. The maids come back, and the Queen laughs and calls you her brave little Grildrig."),
    11: ("The astronomers argue about the angle of the lodestone. To set the stone, they need light in the cave and an instrument to measure the angle.",
         "Somebody helps the astronomers to set the great lodestone, and the island flies straight!",
         "In the light of your candle, you hold up the brass quadrant and measure the angle of the great stone. The astronomers write down your numbers, argue for an hour and then turn the lodestone a little. The wobbling stops. Slowly and smoothly, the flying island moves over the land of Balnibarbi again. The astronomers are so happy that one of them forgets his flapper and speaks to you all by himself."),
    12: ("The inventor holds out his sooty hands. 'I need my jar,' he says, 'the jar of sunbeams that I left with Lord Munodi. Eight years of work are in it!'",
         "Somebody brings the inventor his jar of sunbeams!",
         "You give the sealed jar to the inventor. He holds it up to the window, and his face shines. 'Eight years!' he cries. 'In eight more years I will warm the Governor's gardens with sunbeams from cucumbers. But cucumbers are very expensive this year. Could you give me a little money, for my work?' You give him a coin, and you hope very much that it will work one day."),
    13: ("Your master speaks to you, but his words sound like the neighing of a horse, and you cannot remember them. You need to write them down.",
         "Somebody learns to speak with the Houyhnhnms!",
         "Every day you write down the words that your master and the sorrel nag teach you. You spell each word in English letters and learn it by heart. Your master is amazed that marks on a page can hold words. After three months you can understand him, and after five months you can talk with him about your country and its people. He listens kindly, but he cannot understand why anybody would ever say the thing which is not. The Houyhnhnms do not even have a word for a lie."),
    14: ("The canoe is almost ready, but it would sink in the first big wave. It needs more planks, skins to cover it and tallow to seal the seams.",
         "Somebody builds a canoe of oak and sealskins!",
         "With the help of the sorrel nag, you fix the oak planks to the canoe, stretch the sealskins over it and fill every seam with tallow. You push it into the water. It floats, and not a drop comes in. 'It is a fine canoe,' says the nag, 'for a Yahoo.' You laugh, because you know that from a Houyhnhnm this is great praise."),
}

# Words from the films, cartoons, TV series and other later versions, which the game must not use.
FORBIDDEN = ["gabby", "prince david", "princess glory", "king little", "bombo", "hap-hap", "happy day",
             "faithful forever", "elizabeth", "gwendolyn", "flirtacia", "gary gulliver", "tag the dog", "darcy",
             "horatio", "jack black", "fleischer", "paramount", "columbia pictures", "harryhausen", "hanna-barbera",
             "ted danson", "asylum", "castle in the sky", "sheeta", "pazu", "muska", "ghibli", "levistone",
             "aetherium", "robot", "disney", "warner", "twentieth century", "20th century", "mgm", "yahoo!",
             "yahoo.com"]

# Names that the player sees as a title, a menu label, a place or an object: no "Yahoo" (owner answer 5).
NO_YAHOO_IN_NAMES = "yahoo"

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


def master_csv():
    rows = [
        ["Title", TITLE, "This is the title of the adventure"],
        ["Places file", "gulliverplaces", "This defines the comma-delimited file that contains the places of the game"],
        ["Objects file", "gulliverobjects", "This defines the comma-delimited file that contains the objects of the game"],
        ["Goals file", "gullivergoals", "This defines the comma-delimited file that contains the goals of the game"],
        ["Maximum Objects Carried", "5", "This is the maximum number of objects that the player can carry"],
        ["savefile", "gulliver", "This is the prefix of the filename of files for saved games"],
        ["helpfile", "gulliver.md", "This is the filename of the help file"],
        ["Description", DESCRIPTION, "A description for the game"],
        ["Start Places", ",".join(str(s) for s in START_PLACES), "These are possible starting locations, randomly selected"],
    ]
    buf = io.StringIO()
    w = csv.writer(buf, lineterminator="\n", quoting=csv.QUOTE_MINIMAL)
    for r in rows:
        w.writerow(r)
    return buf.getvalue()


def main():
    errs = []
    if sorted(PLACE_TEXT) != sorted(PLACES):
        errs.append("PLACE_TEXT does not match PLACES")
    if sorted(OBJECT_TEXT) != sorted(OBJECTS):
        errs.append("OBJECT_TEXT does not match OBJECTS")
    if sorted(GOAL_TEXT) != sorted(GOALS):
        errs.append("GOAL_TEXT does not match GOALS")
    if errs:
        print("ERRORS", errs)
        sys.exit(1)
    place_header = ["Number", "Place", "South", "North", "West", "East", "SW", "SE", "NW", "NE", "Up", "Down", "In",
                    "Out", "Points", "Status", "Object Dependency", "Message", "Alternate Description", "Description"]
    prow = []
    for n, p in PLACES.items():
        descr, alt, msg = PLACE_TEXT[n]
        exits = [p[1].get(d, 0) for d in DIRS]
        if NO_YAHOO_IN_NAMES in p[0].lower():
            errs.append(f"place {n} name contains {NO_YAHOO_IN_NAMES}")
        prow.append([n, p[0]] + exits + [p[2], "dark" if p[3] else "", p[3], msg, alt, descr])
        if p[3] and not alt:
            errs.append(f"dark place {n} needs alt text")
        if not p[3] and alt:
            errs.append(f"place {n} is not dark but has alt text")
        if any(v < 0 for v in p[1].values()):
            if not msg.startswith("You can't go that way."):
                errs.append(f"locked place {n} message must start with \"You can't go that way.\"")
        elif msg:
            errs.append(f"place {n} has a message but no locked exit")
    obj_header = ["Number", "Object Name", "Nickname", "Location", "Weight", "Points dropping", "Place to drop/open",
                  "Points taking", "Status", "Verbs", "Text", "Dependent", "Incompatible", "Description"]
    orow = []
    for n, o in OBJECTS.items():
        text, descr = OBJECT_TEXT[n]
        if "read" in o[8] and not text:
            errs.append(f"readable object {n} has no text")
        if text and "read" not in o[8]:
            errs.append(f"object {n} has text but is not readable")
        orow.append([n, o[0], o[1], o[2], o[3], o[4], o[5], o[6], o[7], o[8], text, 0, 0, descr])
        if NO_YAHOO_IN_NAMES in (o[0] + " " + o[1]).lower():
            errs.append(f"object {n} name or nickname contains {NO_YAHOO_IN_NAMES}")
    goal_header = ["Number", "Obectivename", "Finish Game", "Points Awarded to owner", "Ponts awared to non-owner",
                   "Verbs", "Location", "Object", "text", "Loc Dep", "Obj Dependency", "Obj Incompatible",
                   "Error text", "Non owner text", "Description"]
    grow = []
    for n, g in GOALS.items():
        err, non, descr = GOAL_TEXT[n]
        grow.append([n, g[0], "y" if g[1] else "n", g[2], g[3], "start", g[4], g[5], "", 0,
                     ",".join(str(d) for d in g[6]), "", err, non, descr])
    files = {
        "gulliver.csv": (master_csv(), 3),
        "gulliverplaces.csv": (rows_to_csv(place_header, prow), 20),
        "gulliverobjects.csv": (rows_to_csv(obj_header, orow), 14),
        "gullivergoals.csv": (rows_to_csv(goal_header, grow), 15),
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
    if errs:
        print("ERRORS")
        for e in errs:
            print(" -", e)
        sys.exit(1)
    for name, (text, _) in files.items():
        with open(os.path.join(OUT, name), "w") as fh:
            fh.write(text)
    print(f"OK: CSV files written to {OUT} ({words} words)")


if __name__ == "__main__":
    main()
