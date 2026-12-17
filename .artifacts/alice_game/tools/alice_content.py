"""Builds the "Alice's Adventures in Wonderland" CSV files from the design model plus the texts, and validates them.

Run: python3 -B alice_content.py   (writes the master CSV and the three data CSV files to ../drafts)
All texts are new. The events come only from Lewis Carroll's books "Alice's Adventures in Wonderland" (1865) and
"Through the Looking-Glass, and What Alice Found There" (1871). Nothing comes from the Disney film, the Tim Burton
films, the video games, the TV series or any later version (see FORBIDDEN and the plan, section 4).
Short phrases and the first verse of "Jabberwocky" come from the books, which are in the public domain.
The softer changes of the plan (section 2) are in the texts: the Caterpillar has no hookah, the Duchess's rough
lullaby is left out, nobody is ever executed, and the Walrus and the Carpenter are not used.
"""
import csv
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from alice_design import PLACES, OBJECTS, GOALS, DIRS, START_PLACES  # noqa: E402

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts"))
os.makedirs(OUT, exist_ok=True)

TITLE = "Alice's Adventures in Wonderland"
PREFIX = "alice"

DESCRIPTION = ("You are Alice, a curious girl of seven and a half. On a sleepy afternoon by the river, a White Rabbit "
               "with a pocket watch runs past, and you follow him down the rabbit hole into Wonderland, where nothing "
               "is what it seems. On another day, you step through the looking-glass over the fireplace into a "
               "country that is a great game of chess. Help the strange people that you meet, bring the stolen tarts "
               "back to the court, and reach the Eighth Square to become a Queen.")

# ---------------------------------------------------------------- places: (description, alternate (dark), message)
PLACE_TEXT = {
    1: ("A warm, sleepy afternoon in May, on the bank of the river. Your sister sits under a tree and reads a book. You looked into it once, but it has no pictures and no conversations, so what is the use of it? Just now a White Rabbit with pink eyes ran close by you. It took a watch out of its waistcoat pocket, cried 'Oh dear! Oh dear! I shall be too late!' and ran across the meadow to the north. The garden path to your house is to the east.", "", ""),
    2: ("A meadow of long grass and daisies. Under the hedge is a large rabbit hole. The White Rabbit popped down it a moment ago. The hole goes straight on like a tunnel, and then it dips suddenly down, so deep that you cannot see the bottom. The riverbank is to the south.", "", ""),
    3: ("A gravel path between beds of flowers. A ball of wool lies on the path, all unwound: Kitty, the black kitten, has played with it again, and the wool runs in loops round the flowers. The house is to the north. The riverbank is to the west.", "", ""),
    4: ("The hall of your house, cool and quiet. A clock ticks on the wall. On the hall table is a box of comfits, the little sweets that you keep for special days. The drawing room is to the east, the kitchen is to the west, and the garden path is to the south.", "", ""),
    5: ("A cosy drawing room with a warm fire. Dinah, your cat, is washing the face of Snowdrop, the white kitten. A big armchair stands by the fire. Over the fireplace hangs a large looking-glass. In it you can see the room again, but everything goes the other way, and you can see only a little of the looking-glass room behind the fire. How you would love to go in and see the rest! The hall is to the west.", "",
        "You can't go that way. The looking-glass is hard and cold. But perhaps, if you hold Kitty up to it and pretend that the glass is soft like gauze, you can get through. Carry Kitty, type open mirror, then go in."),
    6: ("A clean kitchen that smells of fresh bread. Kitty, the black kitten, sits on the rug and looks very innocent. A candle in a brass candlestick stands on the shelf, ready for dark evenings. The hall is to the east.", "", ""),
    7: ("You fall down, and down, and down, so slowly that you have time to look about you. In the light of the candle you see the sides of the well: they are full of cupboards and shelves, with maps and pictures hung on pegs. On one shelf is a jar with the label ORANGE MARMALADE, but it is empty. Will the fall never come to an end? Far below is a long hall. Far above is the meadow.",
        "You fall down a very deep well. It is too dark to see anything below you, and you cannot see what is on the walls. You think about Dinah: will she miss you tonight? Far below is a long hall. Far above is the meadow.", ""),
    8: ("A long, low hall, lit by a row of lamps that hang from the roof. There are doors all round the hall, but they are all locked. The White Rabbit hurries up and down and looks at his watch. On a little table of solid glass are a tiny key of gold and a little bottle. Behind a low curtain is a little door, only fifteen inches high. Through it you can see the loveliest garden that you ever saw, to the east, but you are much too big to get through. A passage goes west. The rabbit hole goes up.", "",
        "You can't go that way. The little door is locked, and you are much too big for it. Carry the tiny key and type open door: a sip from the little bottle will make you just small enough. Then go east."),
    9: ("A big pool of salt water. You cried it yourself, when you were nine feet tall, and now that you are small again, you are swimming in it! A Mouse swims near you. You start to tell him about Dinah, your cat, and he swims away as fast as he can. Many birds and animals have fallen into the pool too. The shore is to the south. The hall is to the east.", "", ""),
    10: ("A grassy shore. The wet birds and animals stand in a circle, and they all want to get dry. The Dodo marks out a race-course in a sort of circle. Everybody starts when they like and stops when they like, and after half an hour the Dodo says: 'Everybody has won, and all must have prizes.' A silver thimble lies in the grass. A little house is to the west. The pool is to the north.", "", ""),
    11: ("A neat little house with a bright brass plate on the door: W. RABBIT. On a table by the window are a fan and a pair of white kid gloves. Bill the Lizard sits by the chimney with a ladder, and he looks very nervous. The White Rabbit thinks that you are his housemaid, Mary Ann, and he wants his gloves and fan at once! A wood is to the north. The shore is to the east.", "", ""),
    12: ("A thick wood. An enormous puppy looks down at you with large round eyes and holds out one paw to touch you. You hold out a stick, and it rushes at the stick with a yelp of delight. It is a very nice puppy, but it is much too big to play with. The White Rabbit's house is to the south. Something tall stands to the north.", "", ""),
    13: ("A large mushroom grows here, about as tall as you are. On top of it sits a large blue Caterpillar with its arms folded. It looks at you for a long time in silence. At last it says, in a sleepy voice, 'Who are you?' You are not quite sure, because you have changed so many times today. The wood is to the south. Tall trees are to the north.", "", ""),
    14: ("Tall trees with a nest at the very top. A large Pigeon flies into your face and flaps her wings at you. 'Serpent!' she screams. You tell her that you are a little girl, and not a serpent at all, but she does not believe you, because a piece of the mushroom made your neck grow very long. A path goes east to a little house. The mushroom is to the south.", "", ""),
    15: ("A little house, about four feet high, in an open place in the wood. A Footman with a face like a frog sits on the step and stares at the sky. A great noise comes from inside the house: howling, sneezing and the crash of plates. The Footman says that he will sit here till tomorrow, or perhaps for days and days. The door is open, so you can go in. A path goes east through the wood. The tall trees are to the west.", "", ""),
    16: ("A large kitchen, full of smoke from one end to the other. There is far too much pepper in the air: you sneeze, the Duchess sneezes, and the baby sneezes and howls. Only the Cook does not sneeze, and a large cat that sits on the hearth and grins from ear to ear. The Cook stirs a big pot of soup. On the table is a dish of the best butter. The door goes out.", "", ""),
    17: ("A quiet path through the wood. Under the trees is a soft, quiet place with moss and ferns: a good place for a little animal to run about. The Duchess's house is to the west. A tree is to the north. To the east you can see the chimneys of a house shaped like ears, with a roof thatched with fur.", "", ""),
    18: ("The Cheshire Cat sits on a branch of a tree, a few yards away, and grins at you. It looks good-natured, but it has very long claws and a great many teeth, so you speak to it politely. 'Which way should I go?' you ask. 'That depends a good deal on where you want to get to,' says the Cat. In the roots of the tree lies a little watch. The path is to the south.", "", ""),
    19: ("A large table under a tree in front of the March Hare's house. The March Hare and the Hatter are having tea at one corner of it, and a Dormouse sleeps between them. There are many cups, but they cry 'No room! No room!' when they see you. It is always six o'clock here, so it is always tea-time, and they never have time to wash the things. The path is to the west. A big tree is to the east.", "", ""),
    20: ("A big tree, with a door that leads right into it. 'Everything is curious today,' you think. 'I may as well go in at once.' Through the door you can see the long hall with the glass table. The tea table is to the west.", "", ""),
    21: ("At last you are in the lovely garden, among the bright flower-beds and the cool fountains. Under a bush, somebody has hidden a dish of tarts: they look delicious, but you know that they are not yours. A pot of red paint stands by the path. A rose tree is to the east. The croquet ground is to the north. The little door to the hall is to the west.", "", ""),
    22: ("A large rose tree near the entrance of the garden. Its roses are white, but three gardeners, flat and oblong like playing cards, are busy painting them red. 'We put in a white tree by mistake,' says Two. 'If the Queen finds out, we shall all be in trouble!' Their paint pot is empty, and their brush is lost. The garden is to the west.", "", ""),
    23: ("The strangest croquet ground that you ever saw. It is all ridges and furrows. The balls are live hedgehogs, the mallets are live flamingos, and the soldiers bend over to make the arches. The Queen of Hearts is in a furious temper. 'Off with her head!' she shouts, about once a minute, but the King quietly pardons everybody, so nobody is ever hurt. Above the ground, a grin hangs in the air: it is the Cheshire Cat, and the rest of it appears slowly. The garden is to the south. A path goes north to the sea. The court is to the east.", "", ""),
    24: ("A path that goes down to the sea. The hedgehogs and flamingos from the croquet game have wandered away, and one hedgehog lies rolled up in a ball under a tree. A paint brush lies in the grass where a gardener dropped it. The croquet ground is to the south. A rock is to the north.", "", ""),
    25: ("The court of justice. The King and Queen of Hearts sit on their thrones, with a great crowd of little birds and beasts and the whole pack of cards round them. The King is the judge: he wears his crown over his great wig, and he does not look comfortable. The Knave of Hearts stands before them. 'The Queen of Hearts, she made some tarts,' reads the White Rabbit, 'the Knave of Hearts, he stole those tarts.' But the dish on the table is empty, and without the tarts the trial cannot go on. The croquet ground is to the west.", "", ""),
    26: ("A rock in the sun, by the sea. A Gryphon lies asleep on it: it has the head and the wings of an eagle and the body of a lion. A flamingo stands on one leg beside it; it ran away from the croquet game. The path is to the south. A shore is to the east, and somebody there is sighing as if his heart would break.", "", ""),
    27: ("A little rocky shore. The Mock Turtle sits here, very sad and lonely. He tells you about his school under the sea, where the master was an old turtle (they called him Tortoise, because he taught us), and about the Lobster Quadrille, a lovely dance with lobsters. Then he begins to sing about beautiful soup, with sobs in his voice. The Gryphon's rock is to the west.", "", ""),
    28: ("You are through the glass! The room is just like your drawing room, but all the things that you could not see from the other side are quite different. The pictures on the wall seem to be alive, and the clock on the chimney-piece has the face of a little old man, who grins at you. In the hearth, among the cinders, the chessmen walk about in pairs. A book lies on the table. Stairs go down. The looking-glass leads out to your own drawing room.", "", ""),
    29: ("You do not walk down the stairs: you float down, with just the ends of your fingers on the hand-rail, and your feet do not touch the steps. At the bottom, a railway ticket lies on the mat. The front door goes out to the garden. The stairs go up.", "", ""),
    30: ("A garden full of flowers that can talk. The Tiger-lily waves gracefully in the wind. 'We can talk,' it says, 'when there is anybody worth talking to.' The Rose is rather rude, and the Daisies all shout at once. They tell you that the Red Queen is near. A path goes north to a hill. The house is in.", "", ""),
    31: ("A little hill. From the top you can see the whole country: many tiny brooks run straight across it, and the ground between them is divided into squares by little green hedges. 'It is marked out just like a large chess-board!' you say. 'It is a great huge game of chess that is being played, all over the world.' The Red Queen stands beside you. 'You can be the White Queen's Pawn,' she says. 'When you get to the Eighth Square, you will be a Queen.' A train stands to the east. The garden is to the south.", "", ""),
    32: ("You are in a railway carriage, and you do not quite know how you got there. The other passengers are a Goat, a Beetle, a gentleman dressed in white paper and a Gnat as big as a chicken. The Guard looks in at the window. 'Tickets, please!' The train will jump over the brook to the east. The hill is to the west.", "", ""),
    33: ("A cool, shady wood. As you walk into it, you cannot remember your own name, or the names of things. A Fawn comes and walks beside you, and it is not afraid of you at all. At the edge of the wood, it remembers that it is a fawn and that you are a human child, and it runs away. Under a tree lies a new rattle. The train is to the west. Another wood is to the east.", "", ""),
    34: ("Two fat little men stand under a tree, each with an arm round the other's neck. One has DUM on his collar, and the other has DEE. 'Contrariwise,' says Tweedledee, 'if it was so, it might be; and if it were so, it would be; but as it isn't, it ain't. That's logic.' Tweedledum looks everywhere for his nice new rattle. Woods are to the west and to the east.", "", ""),
    35: ("A wood near a little shop. The White Queen comes running through the trees with both arms stretched out wide, as if she is flying. She is very untidy: her shawl has blown away, and her hair is like a bird's-nest. 'I live backwards,' she says. 'It always makes one a little giddy at first.' A little shop is in. A river is to the east. A wood is to the west.", "", ""),
    36: ("A little dark shop. Behind the counter, an old Sheep sits in an arm-chair and knits with fourteen pairs of needles at once. The shelves are full of curious things, but whenever you look hard at one shelf, it is empty, while the shelves around it are crowded. Among the things you see a hairbrush and a long knife. The door goes out.",
         "A very dark little shop. You hear the click of knitting needles, and a voice says, 'What is it you want to buy?' But you cannot see a thing. The door goes out.", ""),
    37: ("You are in a little boat, gliding down a river between banks of rushes. The Sheep, who is somehow here too, rows with her knitting-needles. The scented rushes are very lovely, and the best ones are always a little too far away to reach. A white shawl has blown across the water and caught on the rushes. The wood is to the west. A high wall is to the east.", "", ""),
    38: ("A narrow, high wall. On top of it sits Humpty Dumpty. He is a large egg with eyes, a nose and a mouth, and he wears a beautiful cravat, which the White King and Queen gave him as an un-birthday present. 'When I use a word,' he says, 'it means just what I choose it to mean, neither more nor less.' The river is to the west. A town is to the east.", "", ""),
    39: ("A little town, full of people who have come to watch the Lion and the Unicorn. They are fighting for the crown all round the town, but they stop now and then for a rest. 'The Lion and the Unicorn were fighting for the crown,' sings the crowd, an old song. The White King says that it is time for some cake. Humpty Dumpty's wall is to the west. A wood is to the east.", "", ""),
    40: ("A wood. The White Knight sits on his horse, in tin armour that does not fit him very well. He falls off every few steps, sometimes in front and sometimes behind, but he always climbs back on. He has invented a great many things. He is very kind, and he wants to see you safely to the end of the wood. A clearing is to the south. The last brook is to the east. The town is to the west.", "", ""),
    41: ("A clearing where the Red Knight and the White Knight fought, by the Rules of Battle: when one of them falls off his horse, he has lost. Now the Red Knight sits on his horse and waves his club, but he is just as clumsy as the White Knight. In the grass lies a little wooden box, upside down. The wood is to the north.", "", ""),
    42: ("The last little brook. On the other side is the Eighth Square. The White Knight waves his handkerchief to you from the hill, and you wave back until he is out of sight. Then you take a run and jump over the brook. On the bank sits a plum-cake on a dish, left here by the King's messenger. The wood is to the west. The Eighth Square is to the east.", "", ""),
    43: ("The Eighth Square, a lawn as soft as moss, with little flower-beds dotted about it. On the grass lies a crown of gold, and it is just your size. In front of you is a big archway, and over it are words in large letters. A door under the archway leads in, and behind it you can hear the sound of a feast. The brook is to the west.", "",
         "You can't go that way. The door under the archway is shut. You knock and ring, but nobody comes: you are not a Queen yet. Carry the crown, type open archway, then go in."),
    44: ("A great hall with a long table, and about fifty guests of all kinds: some are animals, some are birds, and there are even a few flowers among them. There are three chairs at the head of the table. The Red Queen and the White Queen sit in two of them, and the middle one is for you. A leg of mutton and a pudding are on the table. The archway goes out.", "", ""),
}

# ---------------------------------------------------------------- objects: (read text, description)
OBJECT_TEXT = {
    1: ("", "A white candle in a brass candlestick. Carry it into a dark place and turn it on to see. You wonder what the flame of a candle looks like after the candle is blown out."),
    2: ("", "Your big sister. She is reading her book and does not look up. She has no idea that a White Rabbit just ran past."),
    3: ("You read a few lines over your sister's shoulder. There are no pictures and no conversations, only long, long sentences about history. 'And what is the use of a book,' you think, 'without pictures or conversations?'",
        "A thick book with small print, and not a single picture."),
    4: ("", "A large rabbit hole under the hedge. It goes straight on like a tunnel, and then it dips suddenly down."),
    5: ("", "A ball of soft wool. Kitty has unwound most of it, and it is full of knots and tangles."),
    6: ("", "A little box of comfits: small, round sweets. There are just enough for a crowd of hungry animals."),
    7: ("", "A big, comfortable armchair by the fire. It is the best place in the house to wind wool and to think."),
    8: ("", "Dinah, your cat, washes the face of the white kitten Snowdrop with great care. Dinah is very good at catching mice, but you must never talk about her to a mouse."),
    9: ("", "A large looking-glass over the fireplace. The room in the glass looks just like this room, only the things go the other way."),
    10: ("", "Kitty, the black kitten. She is full of mischief, but she is soft and warm, and she purrs when you pick her up."),
    11: ("", "Shelves and cupboards in the walls of the well, with maps and pictures hung on pegs."),
    12: ("", "An empty jar with the label ORANGE MARMALADE. You did not drop it, in case it fell on somebody underneath. It would look very nice on the hall table at home."),
    13: ("", "The White Rabbit, in a fine waistcoat, with a watch on a chain. He hurries up and down and mutters, 'Oh! The Duchess, the Duchess! Won't she be savage if I've kept her waiting!'"),
    14: ("", "A little three-legged table, made all of solid glass."),
    15: ("", "A tiny key of gold. It is much too small for the doors of the hall, but it fits the lock of the little door behind the curtain."),
    16: ("The paper label says DRINK ME, in large letters. You look carefully, and it is not marked poison. A sip of it will make you very small: just small enough for the little door.",
         "A little bottle with a paper label tied round its neck."),
    17: ("", "A little door about fifteen inches high, behind a low curtain. Through it you can see a lovely garden."),
    18: ("", "A Mouse, swimming in the pool of tears. He is very proud and very cross, and he does not like cats at all."),
    19: ("", "The Dodo, a large, solemn bird who likes long words. He sits with one finger pressed against his forehead while he thinks."),
    20: ("", "A Duck, a Lory, an Eaglet and other birds and animals, all as wet and cross as can be."),
    21: ("", "A small silver thimble from your pocket. The Dodo gave it back to you as your own prize in the Caucus-race. It would look nice on the hall table at home."),
    22: ("", "A pair of white kid gloves, small and clean, with neat little buttons."),
    23: ("", "A small fan of paper and ivory. It is a very hot day."),
    24: ("", "Bill the Lizard, small and nervous. Earlier today the White Rabbit sent him down the chimney, and he came out again much faster than he went in."),
    25: ("", "An enormous puppy with large round eyes. It wags its tail so hard that it nearly falls over."),
    26: ("", "A large blue Caterpillar. It sits on top of the mushroom with its arms folded and looks at you in silence. It is short-tempered, but it gives good advice: one side of the mushroom makes you grow taller, and the other side makes you grow shorter."),
    27: ("", "A large mushroom with a flat top. You keep a piece of each side of it in your pockets, so that you can change your size when you need to."),
    28: ("", "A large Pigeon who guards her eggs. She is quite sure that you are a serpent."),
    29: ("", "A footman in livery, with a round face and large eyes like a frog. His powdered hair curls all over his head."),
    30: ("", "The Duchess, sitting on a three-legged stool in the middle of the kitchen, with the baby on her lap. She is in a very bad temper today. Later she will be very friendly, and she will find a moral in everything."),
    31: ("", "The Cook leans over the fire and stirs a large pot of soup. She shakes far too much pepper into it."),
    32: ("", "A baby in long clothes, with a turned-up nose. It sneezes, howls and grunts. It is a very strange baby."),
    33: ("", "A dish of butter. The March Hare would tell you that it is the best butter."),
    34: ("", "A soft, quiet place under the trees, with moss and ferns. It would be a good home for a small animal."),
    35: ("", "The Cheshire Cat. It grins from ear to ear. 'We're all mad here,' it says. 'I'm mad. You're mad.' Then it vanishes quite slowly, beginning with the end of the tail and ending with the grin, which stays for some time after the rest of it has gone."),
    36: ("", "A small pocket watch. It tells the day of the month, but not the time. There are crumbs in the works."),
    37: ("", "The March Hare, with bits of straw in his ears. 'Have some wine,' he says politely, but there is only tea."),
    38: ("", "The Hatter, in a tall hat with a price ticket still in the band. He likes riddles: 'Why is a raven like a writing-desk?' Nobody knows the answer, and neither does he."),
    39: ("", "The Dormouse, fast asleep between the Hatter and the March Hare, who use it as a cushion. Now and then it wakes up and tells a story about three little sisters who lived at the bottom of a treacle-well."),
    40: ("", "A big tree with a little door in its trunk. Through it you can see the long hall again."),
    41: ("", "A dish of jam tarts, still warm. The Queen of Hearts made them, and the Knave of Hearts stole them. They must go back to the court."),
    42: ("", "A big pot of red paint, full to the top."),
    43: ("", "Three gardeners, Two, Five and Seven. They are flat and oblong, like playing cards, with their hands and feet at the corners."),
    44: ("", "A large rose tree. Its roses are white, and that is a terrible mistake: the Queen wanted a red rose tree."),
    45: ("", "The Queen of Hearts, in a furious temper. She has only one way of settling all difficulties, great or small: 'Off with his head!' But nobody is ever really hurt. The King pardons them all when she is not looking."),
    46: ("", "A paint brush with red paint still on it."),
    47: ("", "A hedgehog, rolled up in a tight ball. In this croquet game, the hedgehogs are the balls."),
    48: ("", "The King of Hearts. He is the judge today, so he wears his crown on top of his great wig. He is kind, and much less fierce than the Queen."),
    49: ("", "Twelve jurors, animals and birds, each with a slate and a pencil. They write down their names, in case they forget them before the end of the trial."),
    50: ("", "The Knave of Hearts, who stole the tarts. He stands before the King and looks rather sorry."),
    51: ("", "A Gryphon, with the head and wings of an eagle and the body of a lion. It wakes up, rubs its eyes and laughs at the Queen. 'They never executes nobody, you know,' it says."),
    52: ("", "A pink flamingo with a very long neck. In this croquet game, the flamingos are the mallets."),
    53: ("", "The Mock Turtle, with the head and the hind feet of a calf and the shell of a turtle. He sighs deeply and sobs. 'It's all his fancy,' says the Gryphon. 'He hasn't got no sorrow, you know.'"),
    54: ("", "The Red King and Red Queen, the White King and White Queen, and two Castles, all walking about among the cinders in the hearth. They are very small, and they cannot see you or hear you."),
    55: ("The words are all backwards! You hold the book up to the looking-glass, and the words go the right way again. JABBERWOCKY. 'Twas brillig, and the slithy toves / Did gyre and gimble in the wabe; / All mimsy were the borogoves, / And the mome raths outgrabe. It seems very pretty, but it is rather hard to understand.",
         "A book of poems. The words in it run backwards, so you can read them only in a looking-glass."),
    56: ("", "A railway ticket, as long as your hand. Nobody seems to have lost it."),
    57: ("", "The Tiger-lily, the Rose and the Daisies. They can all talk, because the beds in this garden are hard, so they never fall asleep."),
    58: ("", "The Red Queen, a chess Queen who is now taller than you. 'Faster! Faster!' she says, and you run with her until you cannot breathe, but you stay in the same place. 'Here, you see, it takes all the running you can do to keep in the same place.'"),
    59: ("", "The Guard. He looks at you through a telescope, then through a microscope, and then through an opera-glass."),
    60: ("", "A Gnat about the size of a chicken. It sits on your thumb, sighs a great deal and makes sad little jokes."),
    61: ("", "A Fawn with large, gentle eyes. In this wood it does not know that it is a fawn, so it is not afraid of you."),
    62: ("", "A new rattle, shiny and white. It is only a little bit broken."),
    63: ("", "Tweedledum and Tweedledee, two fat little men, exactly alike. They stand with their arms round each other's necks and answer every question with a poem or a word of logic."),
    64: ("", "A white shawl, blown about by the wind."),
    65: ("", "The White Queen. Her shawl has blown away, and her hair is a terrible tangle. She lives backwards, so she remembers things before they happen."),
    66: ("", "An old Sheep in spectacles, knitting with fourteen pairs of needles at once."),
    67: ("", "A hairbrush with soft bristles, very good for a tangle."),
    68: ("", "A long knife for cutting cake."),
    69: ("", "A little boat among the scented rushes. The best rushes are always a little too far away to reach."),
    70: ("", "Humpty Dumpty, a large egg with a face, sitting on the narrow top of a high wall. He is very proud of his cravat, or is it his belt? You cannot tell where his neck ends and his waist begins."),
    71: ("", "A large plum-cake on a big dish. It is a Looking-glass cake."),
    72: ("", "The Lion and the Unicorn, tired after their fight for the crown. The Unicorn thinks that you are a fabulous monster. 'Well, now that we have seen each other,' he says, 'if you'll believe in me, I'll believe in you.'"),
    73: ("", "The White Knight, in tin armour, with a gentle face and large, mild eyes. His horse carries many strange things that he invented: a beehive, a mouse-trap and a bunch of carrots."),
    74: ("", "The Red Knight, in red armour, with a great club. He wanted to take you prisoner, but the White Knight said that you were his prisoner, so they had a battle about it."),
    75: ("", "A little box, made by the White Knight. He carries it upside down, so that the rain cannot get in."),
    76: ("", "The last little brook, narrow enough to jump over."),
    77: ("", "A crown of gold, very heavy and very tight. It fits your head exactly."),
    78: ("QUEEN ALICE. Under the words are two bell-handles: one is marked Visitors' Bell, and the other is marked Servants' Bell.",
         "A big archway with words carved over it, and a door underneath."),
    79: ("", "The Red Queen and the White Queen, one on each side of the empty chair in the middle. They look at you as if you are late."),
    80: ("", "A leg of mutton and a large plum-pudding. In the Looking-glass world, it is not polite to cut anybody that you have been introduced to."),
}

# ---------------------------------------------------------------- goals: (error text, non-owner text, owner text)
GOAL_TEXT = {
    1: ("The King looks at the empty dish. 'Where are the tarts?' he asks. 'We cannot have a trial without the tarts. Bring them back, and then the jury can consider their verdict.'",
        "Somebody brings the stolen tarts back to the court, and the trial comes to an end!",
        "You put the dish of tarts on the table in front of the King. 'Why, there they are!' says the King, and the jury write it down on their slates. Then you feel a very curious feeling: you are beginning to grow larger again. 'Sentence first, verdict afterwards!' cries the Queen. 'Stuff and nonsense!' you say. 'Who cares for you? You're nothing but a pack of cards!' At this the whole pack rises up into the air and comes flying down upon you. You give a little scream, and you find yourself lying on the bank, with your head in the lap of your sister, who gently brushes away some dead leaves that have fluttered down from the trees. 'Wake up, Alice dear!' she says. 'What a long sleep you've had!'"),
    2: ("The Red Queen looks at you severely. 'A Queen must wear her crown,' she says. 'Where is yours?'",
        "Somebody becomes Queen Alice, and the feast ends in a great muddle!",
        "You put on the crown of gold and take the middle chair. 'Pudding, Alice; Alice, pudding,' says the Red Queen, and the pudding bows. Then everything begins to happen at once. The candles grow up to the ceiling, the bottles fly about with plates for wings, and the White Queen disappears into the soup. 'I can't stand this any longer!' you cry. You take the Red Queen and shake her backwards and forwards with all your might. She gets shorter, and fatter, and softer, and rounder, and... it really is a kitten, after all. You are in the big armchair in the drawing room, with Kitty in your hands. 'Now, Kitty,' you say, 'let's consider who it was that dreamed it all.'"),
    3: ("You sit down in the big armchair, but Kitty has made a terrible tangle of your ball of wool. Find it, and wind it up again.",
        "Somebody winds up Kitty's ball of wool!",
        "You curl up in the big armchair and wind up the wool, while Kitty plays with the end of it. 'Do you know, Kitty,' you say, 'you are a very naughty kitten.' Kitty only purrs. Soon the ball is round and neat again, and you look up at the looking-glass over the fireplace and wonder what is on the other side."),
    4: ("'The Duchess! The Duchess! Oh my dear paws! Oh my fur and whiskers!' cries the White Rabbit. 'Mary Ann, what are you doing out here? Run home this moment and fetch me a pair of gloves and a fan! Quick, now!'",
        "Somebody brings the White Rabbit his gloves and his fan!",
        "You give the White Rabbit his white kid gloves and his fan. He puts on the gloves with trembling paws and fans himself very fast. 'Thank you, Mary Ann,' he says, and then he looks at you again. 'Oh dear, you are not Mary Ann at all. Never mind! The Duchess will not be cross with me now.' He bows and hurries off down the passage, still fanning himself."),
    5: ("'Everybody has won, and all must have prizes,' says the Dodo. 'But who is to give the prizes?' Everybody looks at you. You put your hand in your pocket, but your pocket is empty.",
        "Somebody gives prizes to everybody in the Caucus-race!",
        "You hand round the comfits, and there is exactly one for each animal. Then the Dodo turns to you. 'She must have a prize herself, you know,' he says solemnly. The big birds complain that they cannot taste their comfits, and the small ones choke and have to be patted on the back. But at last everybody is quite dry, and quite happy."),
    6: ("This quiet place under the trees would be just right for a small creature to run about in. Somebody has a baby that is very unhappy in that smoky kitchen.",
        "Somebody carries the Duchess's baby into the wood!",
        "You carry the baby carefully out into the fresh air. But it grunts, and its nose turns up more and more, and its eyes get very small. It is a pig! You set it down in the soft moss, and it trots away quietly into the wood, very happy. 'If it had grown up,' you say, 'it would have made a dreadfully ugly child. But it makes rather a handsome pig, I think.'"),
    7: ("'What day of the month is it?' asks the Hatter. He looks for his watch, but it is gone. 'And the works need butter,' says the March Hare. 'The best butter.' Find the watch, and some butter.",
        "Somebody mends the Hatter's watch!",
        "You give the Hatter his watch and the dish of the best butter. The Hatter opens the watch and butters the works with great care. The March Hare dips it into his cup of tea and looks at it gloomily. 'It was the best butter, you know,' he says. The watch tells the day of the month, but it does not tell the time. 'Why should it?' says the Hatter. 'Does your watch tell you what year it is?' The Dormouse wakes up, sings 'Twinkle, twinkle', and goes to sleep again. It is the strangest tea-party that you have ever been to."),
    8: ("'Would you tell me why you are painting those roses?' you ask. 'We must paint them red before the Queen comes,' says Two. 'But our pot is empty, and Seven has lost the brush!' Bring them red paint and a paint brush.",
        "Somebody helps the gardeners to paint the white roses red!",
        "You give the gardeners the pot of red paint and the brush. Two, Five and Seven paint as fast as they can, and they argue the whole time. 'Don't go splashing paint over me!' says Five. 'I couldn't help it,' says Seven. 'Two jogged my elbow.' Just as the last rose turns red, the Queen's procession comes into the garden. The Queen does not notice anything at all, and the three gardeners lie flat on their faces with relief."),
    9: ("'Can you play croquet?' shouts the Queen. 'Then get your mallet and your ball!' But the flamingos and the hedgehogs have all wandered away. Find a flamingo and a hedgehog.",
        "Somebody plays croquet with the Queen of Hearts!",
        "You tuck the flamingo under your arm, with its legs hanging down, and set the hedgehog on the ground. Each time that you get the flamingo's neck straight, it twists round and looks up into your face. Each time that you are ready to hit, the hedgehog unrolls and starts to crawl away. But at last you make a fine shot, right through a soldier who bends down for an arch. 'Well done!' cries the Queen, and for once she does not shout for anybody's head."),
    10: ("'Tickets, please!' says the Guard, and he puts his head in at the window. Everybody holds out a ticket, except you. 'You're travelling the wrong way,' he says, and shuts the window. Find a ticket.",
         "Somebody shows a ticket to the Guard!",
         "You hold out your ticket. The Guard looks at it, and then at you, through his telescope, his microscope and his opera-glass. 'Quite right,' he says at last. 'This ticket takes you to the Fourth Square.' Then the whole carriage jumps high into the air, right over the brook. 'Make a joke about it,' whispers the Gnat in your ear. But you cannot think of one."),
    11: ("'Have you seen my rattle?' cries Tweedledum. 'My nice New Rattle! It was under a tree, and now it is gone!' He looks ready to argue with anybody about it.",
         "Somebody brings Tweedledum his new rattle!",
         "You hold out the rattle. Tweedledum looks at it carefully. 'It is my rattle,' he says. 'Quite new!' He is so happy that he forgets all about the battle. The two brothers put their arms round each other's necks and dance round in a ring with you, while the trees play music with their branches. Then a great black crow flies over, and the brothers run away into the wood as fast as they can, to look at it from a safe place."),
    12: ("'Help!' says the White Queen. 'My shawl has blown away, and my hair is all in a bird's-nest. I lost my hairbrush yesterday, or perhaps it was tomorrow.' Bring her the shawl and a hairbrush.",
         "Somebody helps the White Queen with her shawl and her hair!",
         "You pin the shawl round the White Queen's shoulders and brush her hair carefully until it is smooth. 'Now you look much better!' you say. The Queen claps her hands. 'Oh, oh, oh!' she cries, but nothing has happened yet: she lives backwards, so she cries first and pricks her finger on the pin afterwards. 'The rule is,' she says happily, 'jam to-morrow and jam yesterday, but never jam to-day.'"),
    13: ("'You seem very clever at explaining words,' you say to Humpty Dumpty. 'Will you tell me what a poem means?' 'Let's hear it,' says Humpty Dumpty. But you need the book with the poem in it.",
         "Somebody asks Humpty Dumpty what the poem means!",
         "You hold up the looking-glass book so that Humpty Dumpty can see the poem. 'Brillig means four o'clock in the afternoon,' he says, 'the time when you begin broiling things for dinner. Slithy means lithe and slimy. You see, it's like a portmanteau: there are two meanings packed up into one word.' He explains the toves, the wabe and the borogoves too. 'That's enough to begin with,' he says, and he shakes one of your fingers. 'Good-bye!'"),
    14: ("'Hand round the plum-cake,' says the Lion lazily. But there is no cake here, and nothing to cut it with.",
         "Somebody cuts the plum-cake for the Lion and the Unicorn!",
         "You sit down by the brook with the great dish on your knees and cut with the long knife. 'It's very provoking!' you say. 'I've cut several slices already, but they always join on again!' 'You don't know how to manage Looking-glass cakes,' says the Unicorn. 'Hand it round first, and cut it afterwards.' It sounds like nonsense, but you carry the dish round, and the cake divides itself into three pieces as you go. The Lion and the Unicorn are so busy eating that they forget all about fighting for the crown."),
    15: ("'I've lost my little box,' says the White Knight sadly. 'It is my own invention, to keep clothes and sandwiches in. But it fell off my horse in the battle.'",
         "Somebody finds the White Knight's little box!",
         "You give the White Knight his little box. 'Thank you!' he says. 'You see, I carry it upside down, so that the rain can't get in.' 'But the things can get out,' you say. 'Did you know that the lid was open?' The Knight looks at the box for a long time. Then he hangs it on a tree, in case some bees make a nest in it. He sings you a long song about an aged, aged man, sitting on a gate, and then he shows you the way to the last brook."),
}

# Words from the films, video games, TV series and other later versions, which the game must not use,
# and words of the softer changes (owner answer 4).
FORBIDDEN = ["underland", "tarrant", "hightopp", "mirana", "iracebeth", "stayne", "mallymkun", "thackery",
             "chessur", "absolem", "bayard", "muchness", "futterwacken", "oraculum", "very merry", "unbirthday",
             "i'm late", "very important date", "painting the roses red", "golden afternoon", "mad hatter",
             "doorknob", "tulgey", "madness returns", "rutledge", "vorpal blade", "borderland", "kingdom hearts",
             "pandora", "jefferson airplane", "go ask alice", "once upon a time", "syfy", "disney", "burton",
             "mcgee", "warner", "blue dress", "hookah", "kill", "beat him"]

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
        ["Places file", "aliceplaces", "This defines the comma-delimited file that contains the places of the game"],
        ["Objects file", "aliceobjects", "This defines the comma-delimited file that contains the objects of the game"],
        ["Goals file", "alicegoals", "This defines the comma-delimited file that contains the goals of the game"],
        ["Maximum Objects Carried", "5", "This is the maximum number of objects that the player can carry"],
        ["savefile", "alice", "This is the prefix of the filename of files for saved games"],
        ["helpfile", "alice.md", "This is the filename of the help file"],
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
    goal_header = ["Number", "Obectivename", "Finish Game", "Points Awarded to owner", "Ponts awared to non-owner",
                   "Verbs", "Location", "Object", "text", "Loc Dep", "Obj Dependency", "Obj Incompatible",
                   "Error text", "Non owner text", "Description"]
    grow = []
    for n, g in GOALS.items():
        err, non, descr = GOAL_TEXT[n]
        grow.append([n, g[0], "y" if g[1] else "n", g[2], g[3], "start", g[4], g[5], "", 0,
                     ",".join(str(d) for d in g[6]), "", err, non, descr])
    files = {
        "alice.csv": (master_csv(), 3),
        "aliceplaces.csv": (rows_to_csv(place_header, prow), 20),
        "aliceobjects.csv": (rows_to_csv(obj_header, orow), 14),
        "alicegoals.csv": (rows_to_csv(goal_header, grow), 15),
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
