"""Builds the Winnie's Hunny CSV files from the design model plus the texts, and validates them.

Run: python3 -B winnie_content.py   (writes the three CSV files to ../drafts)
All texts are new. The events come from A. A. Milne's books "Winnie-the-Pooh" (1926) and
"The House at Pooh Corner" (1928). Only a few very short notices are Milne's own words.
"""
import csv
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from winnie_design import PLACES, OBJECTS, GOALS, DIRS  # noqa: E402

OUT = os.path.normpath(os.path.join(HERE, "..", "drafts"))
os.makedirs(OUT, exist_ok=True)

# ---------------------------------------------------------------- places: (description, alternate, message)
PLACE_TEXT = {
    1: ("Your own house, in the middle of the Forest. You live here under the name of Sanders, which means that the name is over the door in gold letters and you live under it. Your honey cupboard stands against the wall. It is nearly time for a little something, and the cupboard is nearly empty. A large striped animal sits on your floor and looks hungry. The door is to the south.", "", ""),
    2: ("Your Thoughtful Spot, half-way between your house and the rest of the Forest. When you have a Think to think, you sit here and think it. Your house is to the north. The Floody Place is to the east and the Hundred Acre Wood is to the west. The Six Pine Trees are to the south, the Bee Tree is to the southeast and the Larch Spinney is to the southwest.", "", ""),
    3: ("It rained and it rained and it rained, and now there is water everywhere. In the middle of the water stands a beech tree, and in the middle of the beech tree is Piglet's house. You can see him at his window. Dry land is to the west.", "",
        "You can't go that way. The water is much too deep for a bear of your size, and you cannot swim as far as Piglet's house. You need something that floats and that can hold a bear. Carry Christopher Robin's umbrella, then open it."),
    4: ("Piglet's house, a very grand house in the middle of a beech tree. The water is up to the window sill and it is still rising. Next to the door is a broken board with some writing on it. Dry land is to the west.", "", ""),
    5: ("An open place in the middle of the Forest. In the middle of it stands a very tall oak tree, and from the top of the tree comes a loud buzzing noise. A buzzing noise means bees, and the only reason for bees is to make honey. A gorse-bush grows at the foot of the tree. The Thoughtful Spot is to the northwest and a muddy place is to the east.", "", ""),
    6: ("A wet, muddy place where the ground is soft and black. It is very good mud for rolling in, if you want to look like something that you are not. The Bee Tree is to the west.", "", ""),
    7: ("A small wood of larch trees. There is snow on the ground, and in the snow there are tracks that go round and round the trees. Every path in the spinney comes back to the same place. Only one path goes out, to the northeast, back to your Thoughtful Spot.", "", ""),
    8: ("The Hundred Acre Wood, where tall old oaks stand close together. Christopher Robin lives here, and so does Owl. Your Thoughtful Spot is to the east. Owl's house, The Chestnuts, is to the north. Christopher Robin's house is to the west and Rabbit's front door is to the south.", "", ""),
    9: ("The Chestnuts, an old-world house of great charm, where Owl lives. It has a knocker and a bell-pull on the door, and two notices under them. Last night a great wind blew, and now the house leans to one side. You can go in. The Hundred Acre Wood is to the south.", "", ""),
    10: ("Owl's house, but the wrong way round. The wind blew the whole house over in the night, and now the floor is a wall and the front door is somewhere under it. You squeezed in through a broken window at the back, but Owl will not leave his house by a window, and Piglet is too small to climb up. High above you, where the ceiling used to be, is the letter-box. You can go out the way you came.", "", ""),
    11: ("Christopher Robin lives here, behind a green door in a tree. On the step is a hammer and a tin of nails. The Hundred Acre Wood is to the east and the party table is to the north. A path goes up to the very top of the Forest.", "", ""),
    12: ("A long table under the trees, near Christopher Robin's house. It has a white cloth and lots of things to eat, and there is a chair for every animal in the Forest. The chair at the far end is the biggest, for the guest of honour. Christopher Robin's house is to the south.", "", ""),
    13: ("A sandy bank with a hole in it. The hole is Rabbit's front door, and it is not a very big hole. Rabbit's friends-and-relations run in and out between your feet. The Hundred Acre Wood is to the north and the Sandy Pit is to the east. You can go in, or down, to Rabbit's house.", "", ""),
    14: ("Rabbit's house, under the sandy bank. It is very tidy, and it has a larder full of good things. Do not eat too much here, because the front door is narrow and you must go out the same way that you came in. The way out is up.", "", ""),
    15: ("A sandy pit where Roo likes to play and jump. The sand is soft and warm. Rabbit's front door is to the west and Kanga's house is to the south.", "", ""),
    16: ("Six pine trees stand in a ring. Between them is a very deep pit, which you and Piglet dug to catch a Heffalump. Your Thoughtful Spot is to the north, Kanga's house is to the east and Eeyore's Gloomy Place is to the south.", "", ""),
    17: ("Kanga's house, a clean and busy house where Kanga gives Roo his bath and his medicine. A bottle stands on the shelf. The Sandy Pit is to the north and the Six Pine Trees are to the west.", "", ""),
    18: ("Eeyore's Gloomy Place, which is rather boggy and sad. Here Piglet fell flat on his face on the way to a birthday. The Six Pine Trees are to the north, the Thistly Corner is to the east and Pooh Corner is to the south.", "", ""),
    19: ("A thistly corner of the Forest, by the side of the stream. The old grey donkey Eeyore stands here alone and looks at himself in the water. The Gloomy Place is to the west and the bank of the stream is to the east.", "", ""),
    20: ("The corner of the Forest by the pine wood, where the wind blows in from the open. Here is a heap of sticks that was nearly a house. Eeyore's Gloomy Place is to the north.", "", ""),
    21: ("The bank of the stream, where the water runs fast and wide. Kanga, Rabbit, Owl and all the others came along here on the Expotition. Poohsticks Bridge is to the north and the stream goes on to the east. The Thistly Corner is to the west.", "", ""),
    22: ("An old wooden bridge over the stream. If you drop a stick in on one side of the bridge, it comes out on the other side. The bank of the stream is to the south.", "", ""),
    23: ("The far end of the Expotition, where the stream turns between high banks. Roo fell in, and the water carries him round and round. The bank of the stream is to the west.", "", ""),
    24: ("Galleons Lap, the Enchanted Place at the very top of the Forest. Here sixty-something trees stand in a circle, and you can see the whole world spread out below, all the way to the sky. It is a place to sit, and to do Nothing. A path goes down to Christopher Robin's house.", "", ""),
}

# ---------------------------------------------------------------- objects: (read text, description)
OBJECT_TEXT = {
    1: ("", "Your honey cupboard. Every jar in it is empty but one. You looked at all of them twice to make sure. A cupboard with no honey in it is a very sad thing. Fill it again: honeycomb and good things to eat that you drop here give extra points."),
    2: ("", "A jar with HUNNY on the label. It is the very last full jar in your cupboard. It is very hard not to eat it at once."),
    3: ("", "An empty honey jar. You licked it very clean, so it is a Useful Pot to Keep Things In. Somebody might like it as a present."),
    4: ("HELP! PIGLET (ME). And on the back: IT'S ME PIGLET, HELP HELP.", "A bottle with a paper in it. It floated up to your door on the flood water. There is writing on the paper. You can read a little, and you know that a P means Piglet."),
    5: ("", "A large and bouncy animal with stripes. His name is Tigger. He arrived in the night and he is very hungry. He says that Tiggers like everything, but he tried your honey and he does not like it at all. He tried Piglet's haycorns and Eeyore's thistles too. Perhaps there is something in Kanga's house."),
    6: ("", "Over the door, in gold letters, is the name MR. SANDERS. You live under it."),
    7: ("", "Water, and more water. Somewhere under it is the path to Piglet's house."),
    8: ("", "Piglet, a Very Small Animal, entirely surrounded by water. He looks out of his window and waves to you. He looks very frightened."),
    9: ("", "A broken board by Piglet's door. It says TRESPASSERS W. Piglet says that this was his grandfather's name: Trespassers William, or Trespassers Will for short."),
    10: ("", "A heap of haycorns. Piglet likes them very much. Tiggers do not."),
    11: ("", "A very tall oak tree. The buzzing comes from a hole near the top, much too high for a bear to climb."),
    12: ("", "A cloud of bees around the top of the oak tree. They buzz in a suspicious way. Perhaps they are the wrong sort of bees."),
    13: ("", "A gorse-bush. You fell into it once, from the top of the oak tree, and it was very prickly."),
    14: ("", "A piece of honeycomb that fell out of the Bee Tree. Take it home and drop it in your honey cupboard, where it belongs."),
    15: ("", "Good black mud. If you roll in it, you look just like a small black rain cloud. Bees do not mind clouds."),
    16: ("", "Paw-marks in the snow that go round and round the spinney. First there are two sets, then three, then four. Woozles? Wizzles? Or something else? Put your own paw in one, and think."),
    17: ("", "Old oak trees, tall and close together. Owl lives in one of them, near the top."),
    18: ("", "A grey tail with a tuft at the end. Owl found it in the Forest and hung it by his door as a bell-pull. You know who it belongs to, and so does everybody else."),
    19: ("", "Two notices that Christopher Robin wrote for Owl. The first says PLES RING IF AN RNSER IS REQIRD. The second says PLEZ CNOKE IF AN RNSR IS NOT REQID."),
    20: ("", "Owl, the wisest animal in the Forest. He can spell TUESDAY, nearly. He tells you a long story about his Uncle Robert, and he does not seem to know that his house fell over."),
    21: ("", "The letter-box of Owl's front door. Now that the house is on its side, it is high above you, where the ceiling used to be. Piglet could just get through it, if somebody pulled him up on a string."),
    22: ("PARTY. Christopher Robin is giving a party for a Bear who did a Very Useful Thing. Come to the long table by Christopher Robin's house.", "A letter that Owl wrote out for Christopher Robin. Owl takes the invitations round to everybody in the Forest."),
    23: ("", "Christopher Robin, the boy who knows everything in the Forest. He calls you a silly old bear, in a kind voice."),
    24: ("", "Christopher Robin's hammer and a tin of nails. Very good for nailing things on, if you have something to nail."),
    25: ("", "A big umbrella. If you open it and turn it upside down, it floats, and a bear and a boy can sail in it. Christopher Robin calls this boat The Brain of Pooh."),
    26: ("", "A big blue balloon, the colour of the sky. If you hold the string, it pulls you up into the air. Against the blue sky you would look like a small black cloud, if you were black."),
    27: ("GON OUT. BACKSON. BISY BACKSON. C.R.", "A note that Christopher Robin pins on his door when he goes out. Rabbit worries about what a Backson is."),
    28: ("", "A long table under the trees, laid for a party. Every chair has a name on it, and the big one at the end has yours."),
    29: ("", "A hole in the sandy bank. It is quite a narrow hole. Remember this when Rabbit asks you in for a little something."),
    30: ("", "Rabbit's friends-and-relations, of all sizes. Some are so small that you nearly step on them."),
    31: ("", "Rabbit is clever, and he likes to organise things. Today he organises a search, because Small, one of his friends-and-relations, is lost. 'Have you seen Small?' he asks you."),
    32: ("", "A ball of strong string. It is long enough to go up to a letter-box and down again."),
    33: ("", "A tin of condensed milk. Rabbit asked you, 'Honey or condensed milk with your bread?' You said both. Take the tin home and drop it in your honey cupboard, for later."),
    34: ("", "Small, one of Rabbit's friends-and-relations. He is a very small beetle, and he is very good at being lost. You found him on your own back."),
    35: ("", "A very deep pit between the pine trees. You and Piglet dug it to catch a Heffalump. A trap needs some bait."),
    36: ("", "Six pine trees in a ring. They are a good place to catch a Heffalump, if there are any Heffalumps."),
    37: ("", "Kanga, a kind mother, always busy with Roo's bath and Roo's medicine."),
    38: ("", "A bottle of Extract of Malt. It is Roo's Strengthening Medicine. Roo does not like it at all. Perhaps somebody else does."),
    39: ("", "A boggy patch of ground, rather sad, where Eeyore likes to be gloomy."),
    40: ("", "This was a big red balloon, Piglet's present for Eeyore's birthday. Then Piglet fell on it, and BANG. Now it is a small piece of damp rag. Piglet cried a little."),
    41: ("", "The old grey donkey. He looks at his reflection in the stream. 'Pathetic,' he says. Today is his birthday, and nobody remembered."),
    42: ("", "A patch of thistles. Eeyore likes them very much. Tiggers do not."),
    43: ("", "A heap of sticks. You and Piglet once took sticks from a heap just like this to build Eeyore a house, and then it was Eeyore's house that you took. Eeyore never knew."),
    44: ("", "The stream. It runs quickly here, and it is wider than it looks."),
    45: ("", "A long pole. It is very useful for getting things out of water. If you find it in the right place, some people may call it the North Pole."),
    46: ("", "An old wooden bridge with a rail that is just the right height for a bear to lean on."),
    47: ("", "A fir-cone. You dropped one in the stream here once, by accident, and that is how the game of Poohsticks began."),
    48: ("", "Roo, Kanga's baby. He fell into the stream, and the water carries him away. 'Look at me swimming!' he squeaks. Somebody must get him out."),
    49: ("", "A circle of sixty-something trees. Nobody ever counted them right, so nobody knows if it is sixty-three or sixty-four. That is how you know that the place is enchanted."),
}

# ---------------------------------------------------------------- goals: (error text, non-owner text, owner text)
GOAL_TEXT = {
    1: ("Piglet is entirely surrounded by water. To rescue him, you need his message from the bottle, so that Christopher Robin knows, and a boat that floats.",
        "Somebody sails up to Piglet's house in an upside-down umbrella, and Piglet is saved!",
        "You show Christopher Robin the message from the bottle, and he reads it out: Piglet needs help! You open the umbrella, turn it upside down and sail across the flood in it, Christopher Robin and you together. Piglet climbs down from his window and into the umbrella. 'I knew you would come,' he says, in a small voice. 'This boat is The Brain of Pooh,' says Christopher Robin, and you feel very proud. Piglet gives you a jar of hunny that he kept for a rainy day. It is certainly a rainy day."),
    2: ("Roo fell into the stream, and the water carries him away! You need something long to pull him out. And nobody goes on an Expotition without provisions.",
        "Somebody pulls Roo out of the stream with a long pole, and Christopher Robin says that it is the North Pole!",
        "You hold the long pole across the stream. Roo floats against it, holds on, and climbs out, very wet and very pleased. 'Did you see me swimming?' he squeaks. Christopher Robin looks at the pole, and then at you. 'Pooh,' he says, 'where did you find that pole? We have been looking for it all morning. It is the North Pole!' He pushes it into the ground and puts a notice on it: NORTH POLE DICSOVERED BY POOH. POOH FOUND IT. Then everybody sits down and eats the provisions, and Kanga gives you a jar of hunny to say thank you."),
    3: ("Eeyore sighs. 'Many happy returns of the day,' he says, to nobody. You need a present for him. Two presents that go together would be even better.",
        "Somebody gives Eeyore a Useful Pot and a burst balloon, and he is very happy!",
        "'Many happy returns of the day, Eeyore!' You give him the Useful Pot, and Piglet's balloon, which is now a small piece of damp rag. Eeyore looks at them. Then he puts the balloon into the pot, and takes it out, and puts it in again. 'It goes in!' he says. 'And it comes out again!' He has never been so happy. Christopher Robin hears about it, and he sends a jar of hunny to your house, for thinking of Eeyore."),
    4: ("The table is ready for a party, but nobody sits down without an invitation. Owl takes the invitations round, so perhaps he has yours.",
        "Three cheers! The party at Christopher Robin's house begins!",
        "You show your invitation and sit down in the big chair at the end. Christopher Robin stands up. 'This party is for Pooh,' he says, 'because he did a Very Useful Thing.' Everybody cheers. Then he gives you a present: a Special Pencil Case. Inside are pencils marked B for Bear, HB for Helping Bear and BB for Brave Bear, and a knife to sharpen them. And under the table, with a ribbon round them, stands a whole row of jars of hunny, one from each of your friends. Your honey cupboard is full at last."),
    5: ("The bees buzz high up in the oak tree. To get near them, you must fly, and you must look like something that bees do not mind.",
        "A small black cloud floats up to the Bee Tree on a blue balloon, but the bees are not fooled!",
        "You roll in the mud until you are black all over, hold on to the blue balloon and float up, up, up to the top of the oak. 'Tut-tut, it looks like rain,' you say, as clouds do. But the bees buzz in a very suspicious way, and one of them sits on your nose. They are the wrong sort of bees. Christopher Robin shoots the balloon with his pop-gun, and you float gently down. You get no honey from the bees, but Christopher Robin laughs and gives you a jar from his own cupboard, for trying."),
    6: ("Christopher Robin has his hammer and nails ready. 'If somebody finds Eeyore's tail,' he says, 'I can nail it on again.'",
        "Somebody brings back Eeyore's tail, and Christopher Robin nails it on again!",
        "You give the tail to Christopher Robin. He calls Eeyore and nails the tail on, in exactly the right place. Eeyore walks round the Forest and waves his tail so happily that you have to go home for a little something. When you get there, you find a jar of hunny on your step, from Christopher Robin."),
    7: ("The pit is ready, but a trap needs bait. What do Heffalumps like best? Honey, of course. You need a full jar.",
        "Somebody puts honey in the Heffalump Trap, and Piglet runs away from a Herrible Hoffalump!",
        "You put your last jar of hunny at the bottom of the pit. In the night you dream about it, and in the morning you climb down to see that it is safe. It is a very deep jar, and you put your head in to reach the last of it, and then your head will not come out. Piglet looks into the pit, sees a Heffalump with a jar for a head, and runs away shouting. Christopher Robin comes and laughs until he must sit down, and then he pulls the jar off. There is no Heffalump, but there is a new jar of hunny from Christopher Robin, for being so brave."),
    8: ("Rabbit holds a long list. 'Small is lost,' he says. 'A Search is being Organdized. Bring him here if you find him.'",
        "Somebody finds Small, and Rabbit crosses him off his list!",
        "'Rabbit,' you say, 'I found Small.' Rabbit looks everywhere and cannot see him. Then Small climbs down from your back, where he was all the time. Rabbit is so pleased that he gives you a jar of hunny from his larder, and he does not even ask you to stay for lunch. That is just as well, because of the front door."),
    9: ("Tigger is very hungry. He tried honey, haycorns and thistles, and Tiggers do not like any of them. Perhaps Kanga has something that Tiggers like.",
        "Somebody finds out what Tiggers like best: Extract of Malt!",
        "You give Tigger the bottle of Extract of Malt. He takes a big spoonful, and then another, and then he licks the spoon. 'So THAT is what Tiggers like!' he says. Tigger goes to live at Kanga's house, where there is Extract of Malt for breakfast, dinner and tea. And because Tiggers do not like honey, the honey in your cupboard is safe for ever. Kanga sends you a jar of hunny to say thank you."),
    10: ("Owl and Piglet are stuck. The only way out is the letter-box, high above. Piglet could get through it, if he had a string to pull himself up.",
        "Piglet climbs out of Owl's letter-box on a string, and runs for help!",
        "Owl ties the string to Piglet and flies up with the other end to the letter-box. Piglet goes up, up, through the letter-box and out, and runs to tell Christopher Robin. Soon Owl and you are out too. Owl's house is broken, but Eeyore finds him a new one. It is Piglet's house! Piglet thinks for a long time, and then he says that Owl can have it. That is a Very Grand Thing to do. Piglet comes to live with you instead, and Owl gives you a jar of hunny for your trouble."),
}

FORBIDDEN = ["gopher", "lumpy", "kessie", "darby", "buster", "rumbly", "tumbly", "think, think", "think think",
             "heffalumps and woozles", "wonderful thing about tiggers", "t-i-double", "hoo-hoo", "red shirt",
             "red jumper", "blood and honey", "winnie the pooh", "disney"]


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
        "winnieplaces.csv": (rows_to_csv(place_header, prow), 20),
        "winnieobjects.csv": (rows_to_csv(obj_header, orow), 14),
        "winniegoals.csv": (rows_to_csv(goal_header, grow), 15),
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
