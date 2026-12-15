"""Builds the "Nutcracker and the Mouse King" CSV files from the design model plus the texts, and validates them.

Run: python3 -B nutcracker_content.py   (writes the master CSV and the three data CSV files to ../drafts)
All texts are new. The events come from E. T. A. Hoffmann's book "Nussknacker und Mausekoenig" (1816).
The names follow Hoffmann's German original (Marie, Fritz, Drosselmeier, Mouserinks, Krakatuk), not the ballet.
A few place names follow the 1853 English translation by Mrs. St. Simon (Orgeat Lake, Confectionville).
Only very short phrases ("a year and a day") come from the old texts.
"""
import csv
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from nutcracker_design import PLACES, OBJECTS, GOALS, DIRS, START_PLACES  # noqa: E402

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts"))
os.makedirs(OUT, exist_ok=True)

TITLE = "Nutcracker and the Mouse King"

DESCRIPTION = ("You are Marie Stahlbaum, seven years old, and it is Christmas Eve. Godfather Drosselmeier, the "
               "clockmaker with the glass wig, gave you a funny little nutcracker, and your brother Fritz broke his "
               "teeth. Now it is nearly midnight. The tall clock begins to whirr, the floor cracks open, and out "
               "comes the Mouse King with seven heads and seven crowns. Help the Nutcracker win his battle, find out "
               "who he really is, and follow him to the Doll Kingdom.")

# ---------------------------------------------------------------- places: (description, alternate (dark), message)
PLACE_TEXT = {
    1: ("The best room of the house, where the Christmas tree stands. Its candles burned out long ago, and now only the moon shines in. Under the tree are the presents, and the most wonderful one is Godfather Drosselmeier's castle. Your brother Fritz is still awake, with a nut in his hand and a guilty face. The Hall is to the north and the Glass Toy Cabinet is to the east. The Tall Clock is to the west and the Dining Room is to the south.", "", ""),
    2: ("A tall glass cabinet where you and Fritz keep your toys. Fritz's soldiers live on the top shelf. On a lower shelf, next to Miss Clara, your new doll, stands the Nutcracker. Behind the cabinet, near the floor, is a dark hole in the wainscot. Tonight everything is magic, and you feel small enough to go down it. The Parlour is to the west.", "", ""),
    3: ("A tall clock in a wooden case. On top of it sits a gilt owl with its wings spread out. When the clock strikes, the owl flaps its wings and the wheels inside go whirr, whirr. The little door at the front of the case is open, and a warm light comes from inside. You can go in. The Parlour is to the east.", "", ""),
    4: ("The Christmas table is still covered with good things: a dish of sugarplums, gingerbread men with gilt faces, and candles in silver candlesticks. One wax candle lies on the cloth, ready to be lit. The Parlour is to the north and the Kitchen is to the east.", "", ""),
    5: ("A long hall with a stone floor. At one end stands the old wardrobe, where your father keeps his fox-fur travelling coat. Its doors are locked. The stairs go up to the bedrooms. The Parlour is to the south, the Study is to the west and the front door is to the north.", "",
        "You can't go that way. The doors of the old wardrobe are locked, and there is no key in the lock. Godfather Drosselmeier mends every lock and every clock in town, so perhaps he has a key. Carry the key, then type open wardrobe."),
    6: ("The wide stairs of the house. They creak a little under your feet. Your bedroom is to the north, Fritz's room is to the east and Louise's room is to the west. The Hall is down.", "", ""),
    7: ("Your own little room, with a white bed and a window full of stars. This is the best place to keep the things that you love. The stairs are to the south.", "", ""),
    8: ("Fritz's room is full of soldiers. His squadron of hussars stands on the table in red and gold, with silver weapons, but tonight they are fast asleep. On the wall hangs a little silver sabre. The stairs are to the west.", "", ""),
    9: ("The room of your big sister Louise. She is fast asleep. On the table is her sewing basket, with a white ribbon on top. The stairs are to the east.", "", ""),
    10: ("A warm kitchen. The cook sleeps in her chair by the stove and snores softly. On the table is a basket of walnuts for tomorrow. The Dining Room is to the west.", "", ""),
    11: ("The study of your father, Doctor Stahlbaum. His doctor's bag stands by the desk. On a shelf is the storybook of fairy tales that your mother reads to you in the evenings. The Hall is to the east.", "", ""),
    12: ("The front door of the house. Snow falls softly on the street. Godfather Drosselmeier stands on the step in his brown coat. He has a black patch over one eye and a wig of shining glass, and he looks at you as if he knows a secret. The Hall is to the south. Across the street, to the east, is his workshop.", "", ""),
    13: ("Godfather Drosselmeier's workshop. Clocks tick on every wall, and the bench is covered with tiny wheels, springs and tools. Here he makes his wonderful toys. A little brass key hangs on a nail by the door. The street is to the west.", "", ""),
    14: ("A narrow hole behind the wainscot, under the Glass Toy Cabinet. In the wall is a little mousedoor, and behind it the Mouse King squeaks from his seven throats. The tunnels go east. The way up goes back to the cabinet.",
         "It is too dark to see. Something squeaks near you, and something runs over your foot. The way up goes back to the Glass Toy Cabinet.", ""),
    15: ("Long, low tunnels under the floorboards. The dust is full of little footprints, hundreds and hundreds of them. The Mouse Hole is to the west. A larder is to the north and a guard post is to the east.",
         "It is as black as night. You hear the patter of hundreds of little feet all around you.", ""),
    16: ("The mice keep everything that they steal here: crumbs, bacon rinds, buttons and candle ends. In a corner sits a doll in a torn dress. It is Miss Trutchen, your old doll! The mice dragged her down here. The tunnels are to the south.",
         "It is too dark to see, but it smells of cheese and bacon. The tunnels are to the south.", ""),
    17: ("A guard post of the Mouse King's army. Two mouse sentries lean on their spears, fast asleep. A narrow way goes down to the Mouse King's hall. The tunnels are to the west.",
         "It is dark. Two pairs of little red eyes look at you, and then they close again. The tunnels are to the west.", ""),
    18: ("The Mouse King's hall, deep under the house. His throne is made of nutshells. On a velvet cushion lie seven little golden crowns, each one no bigger than a pea. The way up goes back to the guard post.",
         "It is too dark to see. Seven voices whisper at the same time, and then they are quiet. The way up goes back to the guard post.", ""),
    19: ("You are small enough to squeeze into the case of the Tall Clock. Brass wheels and gears turn all around you, slowly at first, and then backwards. Each turn takes you further back in time, into the tale that Godfather Drosselmeier tells. You can go out to the Parlour, or down into the tale.", "", ""),
    20: ("The gate of a royal palace, long, long ago. The palace guards yawn and let you pass. The Throne Room is to the north. A long road goes away to the west. Above you, a little door leads back into the clock.", "", ""),
    21: ("A grand throne room. The King sits on his golden throne and looks very worried. Next to him stands the nephew of the clockmaker, a young man in a red coat. He never shaved and he never wore boots, so only he can crack the nut Krakatuk. The Palace Gate is to the south and the Royal Kitchen is to the east. The Princess's Nursery is to the west and the clockmaker's workroom is to the north.", "", ""),
    22: ("The royal kitchen on the great day of sausages. The Queen herself stirs the pots, because the King loves sausages more than anything in the world. But the fat is nearly gone, and little mice run everywhere. A black hole under the hearth goes down. The Throne Room is to the west.", "", ""),
    23: ("The home of Dame Mouserinks, Queen of the Mice, under the kitchen hearth. She watches you with sharp little eyes. In the corner a big tomcat sits and purrs, and watches her. The way up goes back to the kitchen.",
         "It is pitch dark, and it smells of soot. Somewhere a big animal purrs softly. The way up goes back to the kitchen.", ""),
    24: ("The nursery of Princess Pirlipat. Six nurses sit around her cradle, and each nurse holds a purring cat on her lap to keep the mice away. But Dame Mouserinks already did her worst: the poor princess has an enormous head and a tiny body. Only the nut Krakatuk can make her pretty again. The Throne Room is to the east.", "", ""),
    25: ("The workroom of the court clockmaker, who looks just like Godfather Drosselmeier, only younger. On his bench are mousetraps of his own design, very clever ones. The Throne Room is to the south. Stairs go up to the astronomer's tower.", "", ""),
    26: ("The top of the tallest tower of the palace. The court astronomer looks at the stars through a big brass telescope. He says that the stars show the way to the nut Krakatuk: far away to the west, at the end of a very long road. A lantern stands by the door. Stairs go down.", "", ""),
    27: ("A long, long road. The clockmaker and the astronomer walked on this road for fifteen years to find the nut Krakatuk. North, south, northwest or northeast, the road goes on and on, and it always brings you back to the same crooked signpost. The palace is to the east. The signpost points west.", "", ""),
    28: ("The gate of Nuremberg, the old town of toys. A broken wagon stands in the road, and walnuts lie everywhere in the snow. The door of a workshop is open. The long road is to the east.", "", ""),
    29: ("The workshop of Christoph Zacharias Drosselmeier, puppetmaker, varnisher and gilder. Puppets, painted horses and gilded nuts hang from the ceiling. On the bench lies one very hard nut with strange letters on its shell. You can go out to the town gate.", "", ""),
    30: ("Inside the old wardrobe it smells of cedar wood and fur. Your father's fox-fur travelling coat hangs here. The Nutcracker pulled a tassel on its sleeve, and a little staircase of cedar wood came down out of it. The stairs go up, through the sleeve. You can go out to the Hall.", "", ""),
    31: ("A wide meadow that sparkles like snow in the sun. But it is not snow: it is sugar. The air smells of sweet things. The cedar stairs go down. A great gate is to the north.", "", ""),
    32: ("A great gate built of almonds and raisins. On a gallery above it, six apes in red jackets play a march to welcome you. Candy Meadow is to the south. The Christmas Wood is to the north.", "", ""),
    33: ("A wood where every tree is a Christmas tree. Golden and silver fruit hangs from the branches, and ribbons decorate the trunks. Sugar shepherds and shepherdesses dance between the trees. The gate is to the south. A brook is to the east.", "", ""),
    34: ("A little brook that smells of oranges. The water is sweet and bright. The Christmas Wood is to the west. A wide river is to the east.", "", ""),
    35: ("A wide river of lemonade, with little waves that sparkle and fizz. A path goes north to a lake. The brook is to the west. A town of brown houses is to the east.", "", ""),
    36: ("A quiet lake of orgeat, sweet almond milk, as white and smooth as silk. A flask stands on the shore, ready to be filled. The river is to the south.", "", ""),
    37: ("A town where all the houses are made of gingerbread, with gilded roofs. The townsfolk walk slowly and hold their cheeks. Everybody in Gingerbread Town has toothache, so everybody is very bad-tempered. The river is to the west. Bonbon Town is to the east.", "", ""),
    38: ("A bright little town of bonbons. Its gates are always shut tight, because General Fly and General Gnat try to get in. By the gate is a box of bonbons, a present for visitors. Gingerbread Town is to the west. A lake is to the east.", "", ""),
    39: ("A lake of rose-coloured water. Silver-white swans with golden collars swim on it, and you see your own face in the water. A shellboat waits here, pulled by two dolphins with golden scales. Bonbon Town is to the west. The capital is to the east, across the lake.", "", ""),
    40: ("The market square of Confectionville, the capital of the Doll Kingdom. In the middle stands a tall sugar obelisk, with four fountains of good things to drink around it. The crowd is so big and so busy that you can hardly walk. Rose Lake is to the west. The Marzipan Castle is to the north.", "", ""),
    41: ("The great hall of the Marzipan Castle. The walls shine pink and white, and little pages carry torches of cloves. On a table stands a golden mortar. Confectionville is to the south. The castle kitchen is to the east, and stairs go up to the tower.", "", ""),
    42: ("The kitchen of the Marzipan Castle. The Nutcracker's four sisters, the princesses, are here. They want to cook a feast for the brother who came home at last. The great hall is to the west.", "", ""),
    43: ("The top of the Marzipan Tower. Long ago a giant called Sweet-tooth bit off the roof, and you can still see the marks of his teeth. From here you see the whole Doll Kingdom: the Christmas Wood, the rivers, the towns and Rose Lake. Stairs go down.", "", ""),
}

# ---------------------------------------------------------------- objects: (read text, description)
OBJECT_TEXT = {
    1: ("", "A wax candle from the Christmas table. Carry it into a dark place and turn it on to see."),
    2: ("", "The Christmas tree, with golden apples, sugar almonds and paper flowers on its branches. Its candles burned out long ago."),
    3: ("", "Your brother Fritz. He cracked the hardest nut with the Nutcracker, and three of the little man's teeth fell out. Now Fritz holds the teeth in his hand and does not know what to do."),
    4: ("", "Godfather Drosselmeier's castle, with golden towers and little moving people inside. They dance and walk, always the same way. Fritz says that it is boring. You think that it is wonderful."),
    5: ("", "A funny little man with a big head, a wide mouth and a hussar's coat. If you put a nut in his mouth and press his wooden cloak, crack! He looks at you with kind eyes. Is he alive?"),
    6: ("", "The glass toy cabinet. Be careful: you can cut yourself on the glass."),
    7: ("", "Miss Clara, your new doll, in a beautiful dress. She has her own little bed."),
    8: ("", "The tall clock. Its hands point at nearly twelve."),
    9: ("", "A gilt owl on top of the clock. When you look closely, it looks a lot like Godfather Drosselmeier."),
    10: ("", "A dish of sugarplums, your favourite Christmas sweets. Somebody with seven mouths likes them too."),
    11: ("", "Some gingerbread men with gilt faces. Godfather Drosselmeier brought them. They smell of honey and spice."),
    12: ("", "The Christmas table, with a white cloth, silver candlesticks and many good things to eat."),
    13: ("", "An old wardrobe of dark wood, taller than your father. The Nutcracker says that the way to his kingdom is inside it."),
    14: ("", "Fritz's toy drum, with red and gold stripes. When it beats, every soldier wakes up."),
    15: ("", "Your left shoe. It is a good, hard shoe. It is a good shoe to throw, too."),
    16: ("", "Your bed, with a white cover. It is very tempting, but tonight there is no time to sleep."),
    17: ("", "Fritz's squadron of hussars, in red and gold, with silver weapons. They are asleep on the table. A good drum would wake them up."),
    18: ("", "A little silver sabre. Fritz got it from a retired colonel of cuirassiers. It is just the right size for a nutcracker."),
    19: ("", "A white ribbon from your best dress. It is soft and strong."),
    20: ("", "Louise's sewing basket, full of threads and needles."),
    21: ("", "A basket of walnuts. The nutcracker has enough work for a whole week."),
    22: ("", "The cook. She snores, and she does not wake up."),
    23: ("Prince Fakardin and his great adventures. On the last page somebody wrote: Every true tale has a door in it.", "Your storybook of fairy tales. Your mother reads it to you in the evenings. Something is written on the last page."),
    24: ("", "Doctor Stahlbaum's doctor's bag. It smells of medicine."),
    25: ("", "Godfather Drosselmeier, a small, thin man with many wrinkles, a black patch over his right eye and a wig of shining glass. He makes clocks and wonderful toys. 'Did anything happen in the night, little Marie?' he asks."),
    26: ("", "Fresh white snow. It falls softly and covers the whole street."),
    27: ("", "A little brass key with a crown on the handle. It opens old locks."),
    28: ("", "A wall full of clocks. Each one shows a different time. One of them goes backwards."),
    29: ("", "A spare glass wig on a stand. It shines in the light. Godfather Drosselmeier has more than one."),
    30: ("", "A little mousedoor, gnawed in the wainscot. Behind it you hear seven voices squeak at the same time: 'Sugarplums! Gingerbread! Or I bite your Nutcracker!'"),
    31: ("", "Little footprints in the dust, hundreds and hundreds of them. The Mouse King has a very big army."),
    32: ("", "Miss Trutchen, your old doll. Her dress is torn, but she smiles bravely. Take her home to your bedroom, where she belongs."),
    33: ("", "A heap of crumbs that the mice stole from your kitchen."),
    34: ("", "Two mouse sentries with spears. They are fast asleep."),
    35: ("", "Seven little golden crowns, each one no bigger than a pea. They belong to the seven heads of the Mouse King. With these, people must believe your story."),
    36: ("", "A throne made of nutshells. It is a very uncomfortable throne."),
    37: ("", "Brass wheels and gears. They turn backwards, and they take you back in time."),
    38: ("", "The palace guards, in old-fashioned uniforms. They are very sleepy."),
    39: ("", "The King. He is a good king, but he likes sausages much too much. He is very worried about his daughter."),
    40: ("", "The nephew of the clockmaker, a young man in a red coat. He never shaved and he never wore boots, so only he can crack the nut Krakatuk. He looks at you, and you feel that you know him."),
    41: ("", "The Queen, with her sleeves rolled up. She makes the King's sausages herself, and she is very proud of them."),
    42: ("", "A long row of sausages, ready for the pan. Some of them are bitten."),
    43: ("", "A big tomcat with green eyes. He purrs very loudly. Mice do not like him at all."),
    44: ("", "Dame Mouserinks, Queen of the Mice. She is small and grey, and she is very, very angry."),
    45: ("", "Princess Pirlipat. Dame Mouserinks put a spell on her, and now she has an enormous head, a tiny body and a beard of white cotton. Only the nut Krakatuk can help her."),
    46: ("", "Six nurses, each with a purring cat on her lap. They must stay awake all night, and they are very tired."),
    47: ("", "A clever mousetrap with bacon inside. The court clockmaker made it himself."),
    48: ("", "The court clockmaker, Christian Elias Drosselmeier. He looks just like your godfather, only younger."),
    49: ("", "The court astronomer, with a long robe covered with stars. He reads the future in the sky."),
    50: ("", "A big brass telescope that points at the stars."),
    51: ("NUREMBERG: THIS WAY. And under it, in small letters: Fifteen years, more or less.", "A crooked signpost. It points west. There is writing on it."),
    52: ("", "The astronomer's lantern. Carry it into a dark place and turn it on to see."),
    53: ("", "A broken wagon. Its sack of nuts burst, and nuts lie everywhere in the snow."),
    54: ("", "Christoph Zacharias Drosselmeier, the puppetmaker, the brother of the court clockmaker. He found the nut Krakatuk when a wagon broke a whole sack of nuts in front of his door, and only one nut stayed whole."),
    55: ("", "The nut Krakatuk, the hardest nut in the world. Strange letters on its shell spell its name. The young man who cracks it must never have shaved and never have worn boots, and he must walk seven steps backwards without stumbling."),
    56: ("", "Your father's fox-fur travelling coat. A tassel hangs from its sleeve, and a little staircase of cedar wood goes up through it."),
    57: ("", "Sparkling grass of sugar. It crunches under your feet."),
    58: ("", "Six apes in red jackets. They play a march for you on little trumpets and drums."),
    59: ("", "A golden fruit from the Christmas Wood. It shines and smells of oranges. It is a present fit for a princess."),
    60: ("", "Sugar shepherds and shepherdesses. They dance, and the hunters blow their horns."),
    61: ("", "A flask of orgeat, cool, sweet almond milk from the lake."),
    62: ("", "The townsfolk of Gingerbread Town. They hold their cheeks and groan. Their teeth hurt, and they are very bad-tempered."),
    63: ("", "A box of bonbons from Bonbon Town, tied with a silver ribbon."),
    64: ("", "A boat made of a big shell, pulled by two dolphins with golden scales. Twelve little rowers sit in it."),
    65: ("", "A tall obelisk made of sugar. Somebody stands on top of it and makes speeches."),
    66: ("", "A golden mortar, with a golden pestle. The Nutcracker's sisters grind sugar and spice in it. Take it home to your bedroom as a souvenir."),
    67: ("", "The Nutcracker's four sisters. They are princesses, and they are very beautiful. They wear dresses of silver and gold."),
    68: ("", "The roof of the tower, with the marks of a giant's teeth in it. The town gave the giant a whole cake to go away."),
}

# ---------------------------------------------------------------- goals: (error text, non-owner text, owner text)
GOAL_TEXT = {
    1: ("The Nutcracker stands in front of his little army. 'A sword!' he whispers. 'Bring me a sword, and I will fight the Mouse King.' Something good to throw at the Mouse King would help too.",
        "Somebody gives the Nutcracker a sword, and the Mouse King falls!",
        "At midnight the clock goes whirr, whirr, and the floor cracks open. Out comes the Mouse King with his seven heads and his seven crowns, and his whole army behind him. You give the Nutcracker the little silver sabre. 'Now I am ready,' he says. The battle is long and hard. When the Mouse King jumps at the Nutcracker, you throw your left shoe at him with all your strength. The shoe hits him, and the Nutcracker strikes with the sabre. The Mouse King falls, and his army runs back into the walls. The Nutcracker kneels in front of you. 'Lady Marie,' he says, 'you saved me. Come, and I will show you my kingdom.'"),
    2: ("The King and the young man wait. Nobody can help the princess without the nut Krakatuk.",
        "Somebody brings the nut Krakatuk, and the young man cracks it with his teeth!",
        "You give the nut Krakatuk to the young man. He bows to the King, puts the nut between his teeth, and crack! With his eyes closed, he gives the kernel to the princess, and she eats it. At once Pirlipat is beautiful again. Now he must walk seven steps backwards without stumbling. One, two, three, four, five, six... On the seventh step Dame Mouserinks comes up through the floor, and his heel comes down on her. He stumbles. And in front of the whole court, the young man turns into a little wooden nutcracker with a big head and a wide mouth. The princess says that he is ugly and turns away. Now you know the secret of your Nutcracker. When you go home through the clock, you look at him in the cabinet, and he looks back at you. You know that you will never turn away from him."),
    3: ("Princess Pirlipat waits for the nut Krakatuk. But you know the tale: on the seventh step, Dame Mouserinks comes up through the floor. If you bring the nut, bring a good mouse-catcher too.",
        "Somebody brings the nut Krakatuk and a tomcat, and the tale ends happily this time!",
        "The young man cracks the nut Krakatuk with his teeth and gives the kernel to the princess with his eyes closed. Pirlipat is beautiful again. Then he begins to walk backwards: one, two, three, four, five, six... Up through the floor comes Dame Mouserinks, right behind his heel! But your tomcat is faster. He jumps, she squeaks, and she runs back into her hole. The young man takes his seventh step safely and opens his eyes. Everybody cheers. The tale ends happily this time, and you go home through the clock. But in the morning, when you look into the glass cabinet, the Nutcracker still smiles at you from his shelf. Perhaps some tales cannot change. Perhaps he waits for you."),
    4: ("The four princesses want to cook a feast for their brother, but the castle larder is empty. A golden fruit from the Christmas Wood and some bonbons from Bonbon Town would be a good start.",
        "Somebody brings presents to the Marzipan Castle, and the great feast begins!",
        "You give the princesses the golden fruit and the box of bonbons. 'Our brother told us about you,' says the most beautiful sister. 'You saved his life!' The sisters grind sugar and spice in the golden mortar, and soon the table is full of the most wonderful sweets. You eat with them in the great hall, and the Nutcracker tells everybody how you threw your shoe at the Mouse King. Then the music plays softly, the lights grow dim, and you feel very sleepy. You wake up in your own bed, and your mother says that breakfast is ready. Was it a dream? You know that it was not."),
    5: ("Godfather Drosselmeier listens to your story and laughs. 'A Mouse King with seven heads? Can you show me something, little Marie?' You need proof.",
        "Somebody shows the seven crowns, and the nephew of Godfather Drosselmeier comes home!",
        "You show Godfather Drosselmeier the seven little golden crowns. He stops laughing. He looks at you with his one good eye, and he smiles. 'So you know,' he says quietly. He opens the door, and in comes a young man in a red and gold coat. It is his nephew from Nuremberg, and you know him at once. He kneels in front of you. 'Lady Marie,' he says, 'you saved me, and you were kind to me when I was ugly. Will you be the queen of my kingdom?' You say yes. After a year and a day, a golden carriage comes for you, and you go to the Doll Kingdom. You are its queen still, and you can visit it, if you know how to find the way."),
    6: ("Fritz broke the Nutcracker's teeth, and now the poor little man's jaw hangs loose. You need something soft to tie it up.",
        "Somebody ties up the Nutcracker's jaw with a ribbon!",
        "'He is mine,' you tell Fritz, 'and you hurt him.' Fritz looks at his feet. You take the white ribbon and tie up the Nutcracker's poor chin very softly, so that it does not hurt. Then you put him to bed in Miss Clara's little bed in the cabinet. Miss Clara can sleep on the sofa tonight. Fritz says that he is sorry, and he gives you his very best nut."),
    7: ("Fritz's hussars are fast asleep on the table. A soldier wakes up when the drum beats.",
        "A drum beats, and Fritz's hussars wake up for the battle!",
        "You beat the toy drum: rum-tum-tum! The hussars open their eyes, jump on their horses and draw their silver swords. 'To the Nutcracker!' shouts their captain, and the whole squadron rides down the stairs to the Glass Toy Cabinet. The Nutcracker has an army now."),
    8: ("Behind the mousedoor the Mouse King squeaks from his seven throats: 'Give me your sugarplums and your gingerbread, or I bite your Nutcracker to pieces!'",
        "Somebody pays the Mouse King with sweets, and the Nutcracker is safe for one more night!",
        "You put the sugarplums and the gingerbread men in front of the little mousedoor. It is hard, because they were your best Christmas sweets. The door opens, and seven greedy mouths eat everything. 'Enough for tonight,' squeaks the Mouse King. The Nutcracker is safe for one more night, and you have time to find him a sword."),
    9: ("The Queen cries over her pots. 'The mice ate the fat! Without fat there are no sausages, and the King will be very angry. The court clockmaker can make anything. Ask him for help!'",
        "Somebody sets a mousetrap, and the King's sausages are saved!",
        "You set the clockmaker's mousetrap by the hearth. Snap! The greedy sons of Dame Mouserinks are caught one after the other, and the cooks carry them far away into the fields. The Queen makes the best sausages in the history of the kingdom, and the King eats until he cannot eat any more. But from the hole under the hearth, Dame Mouserinks watches with angry eyes."),
    10: ("The townsfolk of Gingerbread Town hold their cheeks and groan. 'Our teeth hurt! Bring us something cool and soft to drink, not another thing to chew!'",
         "Somebody brings orgeat, and Gingerbread Town stops groaning!",
         "You give the flask of orgeat to the townsfolk, and each one takes a cool sip. Ahh! The cool almond milk makes their teeth feel better at once. For the first time in a hundred years, the people of Gingerbread Town smile. They give you a gilded gingerbread heart and ask you to come back soon."),
}

# Words from the ballet, the films and other modern versions, which the game must not use.
FORBIDDEN = ["sugar plum fairy", "sugar-plum fairy", "sugarplum fairy", "plum fairy", "land of sweets",
             "mother ginger", "waltz of the flowers", "snowflake", "coqueluche", "four realms", "drosselmeyer",
             "tchaikovsky", "balanchine", "disney", "barbie", "mattel", "masha", "nutcracker prince", "clara stahlbaum"]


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
        ["Places file", "nutcrackerplaces", "This defines the comma-delimited file that contains the places of the game"],
        ["Objects file", "nutcrackerobjects", "This defines the comma-delimited file that contains the objects of the game"],
        ["Goals file", "nutcrackergoals", "This defines the comma-delimited file that contains the goals of the game"],
        ["Maximum Objects Carried", "5", "This is the maximum number of objects that the player can carry"],
        ["savefile", "nutcracker", "This is the prefix of the filename of files for saved games"],
        ["helpfile", "nutcracker.md", "This is the filename of the help file"],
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
        "nutcracker.csv": (master_csv(), 3),
        "nutcrackerplaces.csv": (rows_to_csv(place_header, prow), 20),
        "nutcrackerobjects.csv": (rows_to_csv(obj_header, orow), 14),
        "nutcrackergoals.csv": (rows_to_csv(goal_header, grow), 15),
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
