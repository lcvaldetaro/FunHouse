"""Builds "The Wonderful Wizard of Oz" CSV files from the design model plus the texts, and validates them.

Run: python3 -B oz_content.py   (writes the master CSV and the three data CSV files to ../drafts)
All texts are new. The events come only from L. Frank Baum's book "The Wonderful Wizard of Oz" (1900).
Nothing comes from the 1939 film, the musicals or any later version (see FORBIDDEN and the plan, section 4).
Only very short phrases come from the book: the charm in the Golden Cap and "Take me home to Aunt Em!".
"""
import csv
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from oz_design import PLACES, OBJECTS, GOALS, DIRS, START_PLACES  # noqa: E402

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts"))
os.makedirs(OUT, exist_ok=True)

TITLE = "The Wonderful Wizard of Oz"

DESCRIPTION = ("You are Dorothy, and you live with Aunt Em, Uncle Henry and your little dog Toto in a small house on "
               "the great grey prairie of Kansas. One day a cyclone lifts the whole house into the air and carries it "
               "far away, to the beautiful Land of Oz. To go home, you must follow the road of yellow brick to the "
               "Emerald City and ask the great Wizard for help. On the way you meet a Scarecrow who wants brains, a "
               "Tin Woodman who wants a heart and a Lion who wants courage.")

# ---------------------------------------------------------------- places: (description, alternate (dark), message)
PLACE_TEXT = {
    1: ("A small farmhouse with one room: a cooking stove, a table, some chairs and two beds. Everything on the prairie is grey, even the paint on the walls. A lantern hangs by the door. In the floor is a trap door to the cyclone cellar. The farmyard is outside, to the east. Far away in the north the sky is dark, and the wind begins to howl. If you go up into the loft now, the wind will take the whole house.", "", ""),
    2: ("A dusty farmyard. A windmill creaks in the wind. Aunt Em stands at the door of the house and looks at the road, as she does every day. The farmhouse is to the west, and the prairie is to the north.", "", ""),
    3: ("A small, dark hole dug in the ground under the house. It is the cyclone cellar, where the family can hide when a great whirlwind comes. Shelves of jars line the walls, and a note is pinned up near the ladder. The ladder goes up to the farmhouse.",
        "It is too dark to see. Above you, the wind howls and the house creaks. The ladder goes up to the farmhouse.", ""),
    4: ("The great grey prairie. There is not a tree or a house as far as you can see, only flat, grey land in every direction. The sun has baked the grass grey. Uncle Henry looks at the sky and frowns. The farmyard is to the south.", "", ""),
    5: ("The whole house spins round and round, high up in the middle of the cyclone. It rocks gently, like a baby in a cradle. Hours pass. Outside the window are only clouds. At last you feel a sudden bump, and the house comes down. The only way out is down.", "", ""),
    6: ("A lovely green country. Tall trees carry rich fruit, flowers grow everywhere, and a little brook sparkles in the sun. Your house came down here, right on top of the Wicked Witch of the East. She is gone, and only her silver shoes are left. Three Munchkins in blue and the Good Witch of the North came to thank you. A blue house is to the east. A road of yellow brick begins here and goes west.", "", ""),
    7: ("The big blue house of Boq, one of the richest Munchkins in the land. Tonight there is a feast to celebrate the end of the Wicked Witch of the East, and everybody dances. Boq says that you are a great sorceress, because your dress has white in it, and only witches and sorceresses wear white. The field is to the west.", "", ""),
    8: ("The road of yellow brick divides here. The fences and the houses beside the road are all painted blue, the favourite colour of the Munchkins. A blue signpost stands at the corner. A cornfield is to the north. The road goes on to the west. The Munchkin Field is to the east.", "", ""),
    9: ("A big field of corn. In the middle stands a tall pole. On a pole like this, a farmer hangs a Scarecrow to keep the birds away from the corn. But this pole is empty, and a crowd of crows sits on it and laughs. The crossroads is to the south.", "", ""),
    10: ("A clearing in the woods. A man made all of tin stands next to a half-chopped tree, with his axe in the air. He does not move at all. He got caught in the rain long ago, and now his joints are rusted stiff. A little cottage is to the north. The road goes east, and west into a great forest.", "", ""),
    11: ("The little cottage of the Tin Woodman. Nobody lived here for a long time, and there are cobwebs in every corner. On a shelf is an oil-can. The clearing is to the south.", "", ""),
    12: ("A thick, dark forest. The branches meet over the road, and you can hardly see the sun. Strange growls come from among the trees. Big paw prints cross the road. Somewhere a Lion is hiding, a very big Lion who is afraid of everything. The road goes east and west.", "", ""),
    13: ("A deep ditch cuts across the road, and at the bottom are big, sharp rocks. The Lion jumps across with everybody on his back. Behind you, two Kalidahs come out of the trees. They are monsters with bodies like bears and heads like tigers, and they have long, sharp claws. The forest is to the east. A tree bridge is to the west.", "", ""),
    14: ("A tall tree lies across a second, wider gulf. The Tin Woodman chopped it down to make a bridge. When the Kalidahs try to follow, the trunk falls into the gulf, and the monsters tumble down after it. They climb away, growling, and they never come back. The ditch is to the east. A river is to the west.", "", ""),
    15: ("The bank of a broad, swift river. On the other side you can see a lovely country of green meadows and bright flowers. A raft of logs, tied with wooden pins, lies by the water. You can go in, onto the raft. The road goes back east.", "", ""),
    16: ("The raft floats in the middle of the river. The current is strong, and it pulls you away from the road. North or south, northwest or southwest, the river turns you round and round. Somebody pushed a long pole too deep into the mud, and now the pole is stuck. You can go out to the bank you came from, or try west, to the far bank.", "", ""),
    17: ("A grassy bank on the far side of the river. A big Stork flies over the water. She carried the Scarecrow back from the pole in the middle of the river, and he thanks her again and again. The river is to the east. A field of red flowers is to the west.", "", ""),
    18: ("A great field of scarlet poppies, so bright that they almost dazzle your eyes. Their smell is very strong. If you breathe it for a long time, you fall asleep and never wake up. The Lion lies fast asleep in the middle of the field. He is much too heavy to carry. A meadow is to the south. The gate of a great green city is to the west. The river is to the east.", "", ""),
    19: ("A green meadow at the edge of the poppy field. Thousands of little field mice run in the grass. Their Queen thanks the Tin Woodman, because he chased away a wildcat that wanted to eat her. 'What can we do for you?' she asks. The mice have built a little truck on wooden wheels. The poppy field is to the north.", "", ""),
    20: ("The great gate of the Emerald City, studded with emeralds that shine in the sun, leads north into the city. A little man dressed all in green sits beside it. He is the Guardian of the Gates, and next to him is a box of green spectacles. The road of yellow brick goes back east, and another road goes south.", "",
         "You can't go that way. The great gate of the city is shut. The Guardian of the Gates says that nobody goes in without green spectacles, because the glory of the Emerald City would blind them. Take a pair of spectacles, type open gate, then go north."),
    21: ("A street of beautiful houses built of green marble and set with emeralds. Through your green spectacles everything is green: the people, the sky, even the rays of the sun. The people wear green clothes and pay with green pennies. A little emerald shines between the paving stones. The palace is to the north and the gate is to the south. A market is to the east and a big square is to the west.", "", ""),
    22: ("A great hall in the palace of Oz. A soldier in a green uniform, with a long green beard, guards the door of the Throne Room. 'The Wizard sees only one visitor each day,' he says. The Throne Room is to the north, a sewing room is to the east and the street is to the south.", "", ""),
    23: ("A bright little room with green curtains. Jellia Jamb, a pretty maid in green silk, sits here and sews. On her table are a silk heart, a pot of glue, pins and many reels of green thread. The hall is to the west.", "", ""),
    24: ("A big round room with a high roof, covered with emeralds. In the middle stands a throne of green marble. On the throne is an enormous Head, without a body, without arms and without legs. Its eyes look at you, and its mouth says: 'I am Oz, the Great and Terrible. Who are you, and why do you seek me?' In a corner, behind a tall screen, something moves. You can go in, behind the screen. The hall is to the south.", "", ""),
    25: ("A small room behind the Throne Room. Here are the secrets of Oz: the Head made of paper, the strings that move its eyes, the mask of the Lovely Lady and the skin of the Terrible Beast. A little old man with a bald head and a wrinkled face blinks at you. You can go out to the Throne Room.", "", ""),
    26: ("A busy market. A man sells green lemonade, and children pay for it with green pennies. Another stall sells rolls of fine green silk. The street is to the west.", "", ""),
    27: ("A wide square in front of the palace. Here the Wizard is making a great balloon of green silk, to carry him over the desert. It is nearly ready, but one side still needs a patch. The street is to the east. The yellow plains of the Winkies are to the west.", "", ""),
    28: ("The country of the Winkies, where everything is yellow. There are no farms and no houses here, only rough, yellow land and here and there a haystack. The poor Winkies work hard for the Wicked Witch of the West. A city is to the east. The Witch's castle is to the west. A workshop is to the south.", "", ""),
    29: ("The gate of a gloomy yellow castle. In the yard is a well with a bucket of water beside it. The Witch has only one eye, but it is as powerful as a telescope, and she can see everywhere. She does not like water at all. The castle is in. A hill is to the north. The plain is to the east.", "", ""),
    30: ("The Witch's kitchen. The Witch makes you clean the pots and sweep the floor and keep the fire burning. She is mean and old, and she leans on her umbrella. She wants your silver shoes very much, because they are more powerful than all her magic. But she does not dare to touch you, because of the mark of the Good Witch's kiss on your forehead. Stairs go down and up. You can go out to the gate.", "", ""),
    31: ("A dungeon under the castle. The Witch keeps the Lion here, on a heavy chain, because he will not work for her. Each night you bring him food in secret and tell him about your plans to escape. Stairs go up.",
         "It is pitch dark. The Witch is afraid of the dark and never comes down here. Something big sighs, and a chain rattles. Stairs go up.", ""),
    32: ("A little room at the top of the tower. The Witch keeps her greatest treasure here, in a cupboard: the Golden Cap, set with a circle of diamonds. Whoever wears it can call the Winged Monkeys three times. Her old umbrella leans in the corner. Stairs go down.",
         "It is too dark to see. Something glitters in a cupboard for a moment, and then it is dark again. Stairs go down.", ""),
    33: ("A big workshop of the Winkies. They are the best tinsmiths in the world. They mend the Tin Woodman with hammers, tongs and solder, and soon he is as good as new. On the bench are candles and a golden bracelet. The plain is to the north. A tall tree is to the west.", "", ""),
    34: ("The Winged Monkeys threw the Scarecrow's clothes into the branches of this tall tree, and they threw the straw away. Now only his clothes are left, as flat as an empty sack. 'Never mind,' he says, 'I am easy to mend.' The workshop is to the east.", "", ""),
    35: ("A rocky hill. Here the Winged Monkeys live in the trees. Their King, an old monkey with long, grey hair, tells you their story. A long time ago they played a trick on Quelala, the husband of the Princess Gayelette, and so now they must obey whoever wears the Golden Cap. They would like to be free. The castle is to the south.", "", ""),
    36: ("A forest of tall trees. When you come near, their branches bend down and twist around you, and they throw you back on the road. The Tin Woodman chops at the branches with his axe until they let everybody pass. The Emerald City is to the north. The road goes south.", "", ""),
    37: ("A high white wall, as smooth as a dinner plate, blocks the way. The Tin Woodman makes a ladder, and everybody climbs over. The forest is to the north. The other side of the wall is to the south.", "", ""),
    38: ("A country as smooth and white as the bottom of a big plate. Everything is made of china: the houses, the barns, the fences, the cows and the people. A pretty china princess stops and looks at you. 'Please be careful,' she says. 'If we break, we can be mended, but we are never as pretty again.' A little china leg lies on the ground. A shop is to the east. The wall is to the north and a forest is to the south.", "", ""),
    39: ("The shop of the china mender. He mends broken china people with glue and patience. A china milkmaid stands here with her cow. She is very angry, because the cow has only three legs. The street is to the west.", "", ""),
    40: ("A big, dark forest. Here the beasts of the forest hold a meeting: tigers, elephants, bears, wolves and foxes. A great spider frightens them all. The Lion roars so loudly that the spider runs away and never comes back, and the beasts make the Lion their king. The road goes north and south.", "", ""),
    41: ("A rocky hill. Here live the Hammer-Heads, short, fat men with flat heads and no arms. When anybody comes near, their necks shoot out like springs, and their heads knock the visitor back down the hill. A steep, stony path goes south, over the top. The forest is to the north.", "",
         "You can't go that way. The Hammer-Heads stretch out their necks and knock you back down the hill. Nobody can walk past them. Perhaps the Winged Monkeys can carry you over. Carry the thing that calls them, then type open path."),
    42: ("The rich, happy country of the Quadlings. The fields are full of grain, the roads are good, and the fences, the houses and the bridges are all painted bright red. The Quadlings are short, fat and friendly, and they dress all in red. A castle shines in the south. The hill is to the north.", "", ""),
    43: ("The throne room of Glinda, the Good Witch of the South, ruler of the Quadlings. Girl soldiers in red uniforms stand at the door. Glinda is beautiful and young, with rich red hair and a pure white dress. She looks kindly at you. 'What can I do for you, my child?' she asks. The castle gate is to the north.", "",
         "You can't go that way. Glinda smiles. 'The silver shoes can carry you anywhere in the world in three steps,' she says. 'You could go home on the first day, if you only knew. Carry the shoes, type open shoes, knock your heels together three times, and go up.'"),
}

# ---------------------------------------------------------------- objects: (read text, description)
OBJECT_TEXT = {
    1: ("", "Uncle Henry's tin lantern. Carry it into a dark place and turn it on to see."),
    2: ("", "A trap door in the floor. Under it a ladder goes down into the cyclone cellar."),
    3: ("", "Aunt Em. When she came to the prairie she was a young, pretty wife. Now the sun and the wind have made her grey and thin, and she never smiles. But she loves you very much, and she misses you."),
    4: ("", "An old windmill. It creaks in the wind and pumps water for the farm."),
    5: ("IN CASE OF CYCLONE, COME DOWN HERE AND SHUT THE TRAP DOOR. HENRY.", "A note in Uncle Henry's big handwriting. There is something written on it."),
    6: ("", "Uncle Henry, a farmer with a long beard and rough boots. He works hard from morning till night, and he does not know what joy is."),
    7: ("", "A window. Outside are only clouds and wind. The house is very high in the sky."),
    8: ("", "The silver shoes of the Wicked Witch of the East. They shine in the sun. The Good Witch of the North says that there is a charm in them, but nobody knows what it is."),
    9: ("", "Toto, your little black dog, with long, silky hair and small black eyes that twinkle merrily. He likes to run after birds, and he is not always easy to catch."),
    10: ("", "The Good Witch of the North, a little old woman in a white gown covered with little stars. She is not as powerful as the Wicked Witch was, but she is kind. She kisses you on the forehead, and her kiss leaves a round, shining mark. Nobody dares to hurt a child with that mark."),
    11: ("", "Three Munchkins, little men as tall as you, in blue clothes and round hats with little bells. They bow to you and thank you for setting them free."),
    12: ("", "Your farmhouse from Kansas. It came down safe and sound, only a little crooked."),
    13: ("", "Boq, a rich Munchkin in blue. He is a very kind host."),
    14: ("", "A bag of new bran, mixed with a lot of pins and needles. Brains of this kind are very sharp."),
    15: ("EMERALD CITY: WEST, ON THE ROAD OF YELLOW BRICK. THE GREAT FOREST IS ON THE WAY. KEEP YOUR CHIN UP.", "A signpost painted blue. Something is written on it."),
    16: ("", "An empty pole in the middle of the corn. A Scarecrow hung here until you lifted him down. Now he walks with you on the road and wants to ask the Wizard for brains."),
    17: ("", "A crowd of crows. They are not afraid of anything that has no brains."),
    18: ("", "The Tin Woodman, all made of tin. He cannot move his arms, his legs or his jaws. With his eyes he begs you for help. Once he was a real man and loved a Munchkin girl, and now he wants the Wizard to give him a heart."),
    19: ("", "A tree that the Tin Woodman was chopping when the rain came."),
    20: ("", "An oil-can full of oil. It is just the thing for rusted joints."),
    21: ("", "Dusty cobwebs. Nobody has cleaned this cottage for a very long time."),
    22: ("", "Big paw prints. They belong to a very big animal."),
    23: ("", "Two Kalidahs, monsters with bodies like bears and heads like tigers. They growl, but they cannot jump across the ditch."),
    24: ("", "A tree trunk that lies across the gulf. It is the only way across."),
    25: ("", "A raft made of logs. The Tin Woodman made it with his axe."),
    26: ("", "A long pole, stuck deep in the mud of the river. It shakes in the current."),
    27: ("", "A big Stork with long legs. She is kind and helpful, but she is in a hurry to go home to her nest."),
    28: ("", "Scarlet poppies with a strong, sweet smell. People who breathe it fall asleep. The Scarecrow and the Tin Woodman are not made of flesh, so the smell does not hurt them."),
    29: ("", "The Cowardly Lion, a big, tawny lion. He is afraid of everything, but he is always ready to fight to protect his friends. Now he is fast asleep among the poppies, and he is much too heavy to carry in your arms."),
    30: ("", "The Queen of the Field Mice, a little grey mouse with a tiny crown. 'If you need us, come to the field and call,' she says."),
    31: ("", "A little truck on wooden wheels. The Tin Woodman made it from the trunks of trees. Thousands of mice can pull it with long strings."),
    32: ("", "The Guardian of the Gates, a little man dressed all in green, with a green box at his side. 'Everybody who goes into the city must wear green spectacles,' he says."),
    33: ("", "A pair of green spectacles, with golden bands to lock them on. Without them, the glory of the Emerald City would blind you."),
    34: ("", "The great gate of the city, studded with emeralds."),
    35: ("", "A little green emerald. Aunt Em has never seen such a beautiful stone. Take it home to the farmhouse as a souvenir."),
    36: ("", "The Soldier with the Green Whiskers. His beard is so long that it reaches his feet. He is the only soldier in the whole army of Oz."),
    37: ("", "Jellia Jamb, a pretty maid dressed in green silk. She is very kind and shows you the way to your room."),
    38: ("", "A pretty heart made of silk and stuffed with sawdust. It is just the right size for a man made of tin."),
    39: ("", "A pot of strong glue. It can mend almost anything."),
    40: ("", "An enormous Head, much bigger than the head of the biggest giant. It has no body, no arms and no legs. Its mouth moves, but its eyes look a little strange."),
    41: ("", "A little old man with a bald head and a wrinkled face. 'I am Oz, the Great and Terrible,' he says in a trembling voice, 'but do not hurt me, please.' Once he flew a balloon at the circus in Omaha, and the wind carried him here. He is not really a wizard at all, but he is a very good man."),
    42: ("", "A tall screen of green cloth. It hides the secrets of the Wizard."),
    43: ("", "A roll of fine green silk. There is enough to patch a balloon."),
    44: ("", "A square green bottle of green lemonade. It fizzes and sparkles, and it looks a little like magic."),
    45: ("", "A great balloon of green silk, with a big basket under it. The Wizard wants to fly over the desert and go home. One side still needs a patch of silk."),
    46: ("", "A bundle of clean, yellow straw from a haystack of the Winkies. It is just right for stuffing a Scarecrow."),
    47: ("", "The Winkies, a gentle people dressed in yellow. They are tired and sad, because the Wicked Witch makes them work day and night."),
    48: ("", "A bucket of cold water from the well. The Witch never comes near it."),
    49: ("", "The Wicked Witch of the West. She has only one eye, but it sees as far as a telescope. She leans on her umbrella and looks at your silver shoes all the time. Water frightens her more than anything else."),
    50: ("", "A heavy iron chain. The Lion pulls at it, but it holds."),
    51: ("Inside the Cap are some strange words: Ep-pe, pep-pe, kak-ke! Hil-lo, hol-lo, hel-lo! Ziz-zy, zuz-zy, zik! Stand on one foot, then on the other, and say them, and the Winged Monkeys come.", "The Golden Cap, set with a circle of diamonds. Whoever wears it can call the Winged Monkeys three times. There is writing inside the band."),
    52: ("", "The Witch's old umbrella. She leans on it when she walks, and she never lets it get wet."),
    53: ("", "The tinsmiths of the Winkies. They work for three days and four nights to mend the Tin Woodman, and they do it very well."),
    54: ("", "A yellow candle made by the Winkies. Carry it into a dark place and turn it on to see."),
    55: ("", "A golden bracelet set with diamonds, a present from the grateful Winkies. Take it home to the farmhouse as a souvenir."),
    56: ("", "The Scarecrow, or what is left of him: his clothes, his boots, his hat and his painted face, but no straw at all. He still talks, and he still makes plans."),
    57: ("", "A tall tree. The Scarecrow's clothes hang in its branches."),
    58: ("", "The King of the Winged Monkeys, an old monkey with long grey hair. He bows politely. He hopes that one day somebody will set his people free."),
    59: ("", "Trees with long, whipping branches. They do not want anybody to pass."),
    60: ("", "A high wall of white china, as smooth as a dinner plate."),
    61: ("", "A china princess in a dress of pink and gold. She is very pretty, and very easy to break."),
    62: ("", "A little china leg. It belongs to a china cow. Somebody stepped on her, and the leg broke off."),
    63: ("", "A china milkmaid in a pretty dress and her little china cow. The poor cow stands on three legs. 'Look what happened to my cow!' says the milkmaid. 'Now I must take her to the mender.'"),
    64: ("", "The beasts of the forest: tigers, elephants, bears, wolves and foxes. They are happy to have a brave king at last."),
    65: ("", "The Hammer-Heads, short, fat men with flat heads and no arms. They laugh when their heads knock you over."),
    66: ("", "A steep, stony path that goes over the top of the hill. The Hammer-Heads guard it."),
    67: ("", "Glinda the Good, the Good Witch of the South. She is the most powerful witch of all, and she is as kind as she is beautiful."),
}

# ---------------------------------------------------------------- goals: (error text, non-owner text, owner text)
GOAL_TEXT = {
    1: ("Aunt Em looks at the empty road. She does not see you yet. You must come home properly, with Toto in your arms and the shoes that carried you over the desert.",
        "Somebody comes home to Kansas, and Aunt Em cries with joy!",
        "You hold Toto tight, knock your heels together three times and say: 'Take me home to Aunt Em!' At once you are whirling through the air, so fast that you hear only the wind in your ears. Then you stop, and you roll over on the grass. You are on the broad Kansas prairie, in front of the new farmhouse that Uncle Henry built after the cyclone. Aunt Em comes running out of the house. She takes you in her arms and covers your face with kisses. 'My darling child!' she cries. 'Where in the world did you come from?' 'From the Land of Oz,' you say. 'And oh, Aunt Em, I am so glad to be at home again!'"),
    2: ("The Wizard checks the ropes of his balloon. 'We can fly as soon as I can patch this side,' he says. 'Bring me some green silk. And do not forget your little dog this time!'",
        "Somebody patches the balloon, and the Wizard floats away over the desert!",
        "In the tale, Toto runs after a kitten just before the balloon goes up, and the ropes snap, and the Wizard flies away alone. But this time you hold Toto tight. You help the Wizard sew the green silk over the hole, and then you climb into the basket with him. 'Let go!' he calls to the people of the city. Up and up you go, over the green city and over the great desert. For three days the wind carries you east. At last the balloon comes down gently in a field of Kansas corn, only a short walk from your farm. The Wizard shakes your hand and goes on to Omaha, and you run home to Aunt Em with Toto at your heels."),
    3: ("The Witch watches your silver shoes with her one eye. She does not like water at all, and she always keeps far away from the well. If she ever plays a trick on you, a bucket of water would be a good answer.",
        "Somebody throws water at the Wicked Witch of the West, and her power is gone!",
        "The Witch puts an invisible iron bar across the kitchen floor. You trip over it, and one of your silver shoes falls off. The Witch grabs it at once. 'Give me back my shoe!' you cry. 'It is mine now,' she says, 'and one day I will have the other one too.' You are so angry that you pick up the bucket and throw the water all over her. The Witch screams. The water washes away all her wicked magic. She shrinks and shrinks, until she is a little old woman no bigger than a teapot. She drops your shoe, opens her umbrella and blows away over the yellow plain, and she is never wicked again. The Winkies are free! They dance and sing, and they ask the Tin Woodman to be their ruler."),
    4: ("Glinda smiles. 'I can send the Winged Monkeys home and set them free,' she says, 'but only if I have the Golden Cap.'",
        "Somebody gives the Golden Cap to Glinda, and the Winged Monkeys are free!",
        "You give the Golden Cap to Glinda. She calls the Winged Monkeys three times. First they carry the Scarecrow to the Emerald City, where he is the new ruler. Then they carry the Tin Woodman to the country of the Winkies, and the Lion to his forest, where he is king of the beasts. Then Glinda gives the Golden Cap to the King of the Winged Monkeys. 'Now nobody can command you ever again,' she says. The Monkeys shout with joy and fly away over the forests, free for ever. And Glinda tells you the secret of the silver shoes."),
    5: ("The Tin Woodman cannot move. With his eyes he looks at his little cottage. Perhaps there is something in it for rusted joints.",
        "Somebody oils the Tin Woodman, and he can move again!",
        "You oil the Tin Woodman's neck, then his arms, then every joint of his legs, and you move them gently up and down. At last he lowers his axe with a great sigh. 'I stood like this for a year,' he says. 'You saved my life.' When he hears that you are going to the Wizard, he asks: 'Do you think that Oz could give me a heart?' And he joins you on the road of yellow brick."),
    6: ("The Lion is fast asleep among the poppies, and he is much too heavy to carry. The field mice nearby are very small, but there are thousands of them. Perhaps they have something on wheels.",
        "Thousands of mice pull the Lion out of the poppy field!",
        "You and your friends roll the little truck into the field, and the Tin Woodman lifts the Lion onto it. Then thousands of field mice, each one with a long string, pull and pull with all their might. Slowly the truck rolls out of the red flowers, onto the green grass, where the air is fresh. After a while the Lion wakes up and yawns. 'I ran as fast as I could,' he says, 'but the flowers were too strong for me. How did you get me out?' When you tell him, he laughs. 'Saved by the little mice! I must thank them.'"),
    7: ("The little old man rubs his hands. 'Of course I can give your friends what they want,' he says. 'But I need a few things. Brains need bran, pins and needles. A heart needs silk. And courage? Bring me something green to drink.'",
        "Somebody brings the Wizard his things, and he gives brains, a heart and courage!",
        "You give the Wizard the bran, the silk heart and the bottle of green lemonade. First he takes off the Scarecrow's head and fills it with the bran, the pins and the needles. 'Now you have bran-new brains,' he says. Then he cuts a little door in the Tin Woodman's chest and puts in the pretty silk heart. 'Is it a kind heart?' asks the Woodman. 'Very kind,' says the Wizard. Last of all he pours the green lemonade into a dish. 'Drink,' he tells the Lion. 'Courage is always inside you. This makes you feel it.' The three friends are very happy. The Wizard sighs. 'How can I help being a humbug,' he whispers to you, 'when everybody makes me do things that nobody can do?'"),
    8: ("The great Head looks at you, and its voice fills the room. Everybody is afraid of it. Perhaps a little dog who is not afraid of anything could help you find out what is behind that screen.",
        "A little dog knocks over a screen, and the Wizard is found out!",
        "Toto jumps out of your arms and runs to the corner of the room. He knocks over the tall screen. And behind it stands a little old man with a bald head and a wrinkled face, as surprised as you are. 'Who are you?' you ask. 'I am Oz, the Great and Terrible,' he says in a trembling voice. 'But do not hurt me, please! I am just a common man from Omaha. The wind brought me here in a balloon long ago, and the people thought that I was a great wizard.' 'You are a humbug,' says the Scarecrow. 'Exactly so,' says the little man, and he looks very ashamed."),
    9: ("Only the Scarecrow's clothes are left. 'If somebody fills me with good straw,' he says, 'I will be as good as new.'",
        "Somebody stuffs the Scarecrow with new straw!",
        "The Winkies bring down the Scarecrow's clothes from the tree. You stuff them with the clean straw, until the Scarecrow is as plump as ever. He jumps up, shakes himself and feels his head. 'Thank you, Dorothy,' he says. 'My brains are still here, I think. Now I can think about how to get you home.'"),
    10: ("The china milkmaid cries over her little cow. 'Her leg broke off,' she sobs. 'The mender can mend her, but he needs the leg, and some glue.'",
        "Somebody brings the leg and the glue, and the china cow can walk again!",
        "You give the little china leg and the pot of glue to the mender. He glues the leg back on very carefully and holds it until it is dry. The cow takes a step, then another one. The milkmaid claps her hands. 'She is as good as new,' she says, 'or almost.' She thanks you very politely. Then she walks away with her cow, very carefully, because in this country everybody is afraid of breaking."),
}

# Words from the 1939 film, the musicals and later versions, which the game must not use.
FORBIDDEN = ["ruby slipper", "ruby shoe", "ruby red", "rainbow", "great and powerful", "yellow brick road",
             "no place like home", "munchkinland", "munchkin land", "flying monkey", "tin man", "elphaba", "galinda",
             "fiyero", "nessarose", "miss gulch", "professor marvel", "lollipop", "my pretty", "lions and tigers",
             "toto too", "kansas anymore", "if i only had", "different color", "dorothy gale", "green skin",
             "green-skinned", "green face", "has spoken", "garland", "metro-goldwyn", "mgm", "warner", "disney",
             "glinda, the good witch of the north", "glinda the good witch of the north", "defying gravity",
             "it was a dream", "it was only a dream", "just a dream"]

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
        ["Places file", "ozplaces", "This defines the comma-delimited file that contains the places of the game"],
        ["Objects file", "ozobjects", "This defines the comma-delimited file that contains the objects of the game"],
        ["Goals file", "ozgoals", "This defines the comma-delimited file that contains the goals of the game"],
        ["Maximum Objects Carried", "5", "This is the maximum number of objects that the player can carry"],
        ["savefile", "oz", "This is the prefix of the filename of files for saved games"],
        ["helpfile", "oz.md", "This is the filename of the help file"],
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
        "oz.csv": (master_csv(), 3),
        "ozplaces.csv": (rows_to_csv(place_header, prow), 20),
        "ozobjects.csv": (rows_to_csv(obj_header, orow), 14),
        "ozgoals.csv": (rows_to_csv(goal_header, grow), 15),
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
