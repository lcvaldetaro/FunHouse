# Winnie's Hunny: a new FunHouse engine game (living plan)

**Status (Rev 7, 2026-12-09):** Phases 0–5 and 6.1–6.3, 6.5–6.6 are complete on top of `27190c8`. Data files,
`wiring.patch`, `WinnieGameTest.kt` (99/99 engine tests in 10 classes; 17/17 Winnie tests), 256-colour
`willies_hunny.png` (280K) + `GameImageMapper.kt`, and all docs (Phase 5) are in place and unstaged. Android,
desktop, wasmJs compile and iOS simulator link pass. Phase 6.4 (interactive desktop play) is moved to owner step 7.6
(no desktop GUI/screenshot tool available); Phase 6.7 waits until 7.6 and owner confirmation (Q4). Next: owner
review & Phase 7 (7.2–7.6).

**Icon:** `willies_hunny.png`, saved and committed by the owner in `3131d43` (Q1, D8). Phase 4 shrinks it to 256 colours and maps it.
**Rights:** the text of the books is free in the UK and the EU only from **1 January 2027** (§4). The owner confirmed:
no release before 2027 (Q2). The title stays; trademark search before release (Q3).
**Owner steps:** web tests, trademark search, version bump, commit (Phase 7). The executing agent tests on desktop only.

**Owner:** Luiz Valdetaro. **Rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).

All paths in this plan are relative to the FunHouse repository root (`~/valdetaro/FunHouse`), unless they start
with `~`. Run all shell commands from `~/valdetaro/FunHouse`.

---

## How to use this document

1. Read the status header, §2 (decisions), §3 (engine facts) and the end of §11 (changelog) and §12 (bug tracker).
2. Find the first box in §7 that is not ticked. Do that step. Then tick the box (`[x]`).
3. When you change this plan, add a line to §11. When you find a bug, add a row to §12, also when you fix it in
   the same step. Update the status header at the end of each session.
4. If you stop in the middle of a step, write in the status header what is done and what is not.
5. Do not commit, stage or push. The owner reads every change before a commit. Do not run plain
   `./gradlew assemble`. Use `GcLog`, not `println`. Write docs in ASD-STE100 Simplified Technical English, with no
   LaTeX.
6. If you must change the design (texts, map, objects, missions), read §10 first.

### Attachments (`../.agents/winnie_game`)

All files below are verified. Copy them, do not type them again.

| File | Content | Goes to |
| :--- | :--- | :--- |
| `drafts/winnie.csv` | Master file (9 lines) | `../shared/common/src/commonMain/composeResources/files/winnie.csv` |
| `drafts/winnieplaces.csv` | 24 places + header (20 columns) | same folder, `winnieplaces.csv` |
| `drafts/winnieobjects.csv` | 49 objects + header (14 columns) | same folder, `winnieobjects.csv` |
| `drafts/winniegoals.csv` | 10 missions + header (15 columns) | same folder, `winniegoals.csv` |
| `drafts/winnie.json` | Game descriptor | same folder, `winnie.json` |
| `drafts/winnie.md` | Player help (English) | same folder, `winnie.md` |
| `drafts/WinnieGameTest.kt` | 17 desktop tests | `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/WinnieGameTest.kt` |
| `drafts/WINNIE_GUIDE.md` | Map, missions and walkthroughs for developers | `../feature/funhouse-engine-kotlin/WINNIE_GUIDE.md` |
| `drafts/wiring.patch` | The code changes of §6.2 for 5 files (made from the verified worktree, base `3131d43`; applies cleanly at `27190c8`) | apply with `git apply` |
| `tools/winnie_design.py` | Design model and simulator of the engine rules | stays here |
| `tools/winnie_content.py` | All CSV texts, CSV writer and validator | stays here |

---

## 1. Goal and scope

Add a new text adventure, **Winnie's Hunny**, to the FunHouse engine (`../feature/funhouse-engine-kotlin`,
`GengameKotlin`). It is like *Pinocchio*, *Peter* and *Robin Hood*: CSV data files, a multi-player entry (`winnie`) and a
single-player entry (`winniesingle`), help file, tests, docs and an about-page credit in 6 languages.

The story comes only from A. A. Milne's two story books, *Winnie-the-Pooh* (1926) and *The House at Pooh Corner*
(1928). The two books of poems are not used. See §4 for the rights rules.

Out of scope:
- Changes to the engine gameplay logic. Only the `about` text gets a new line, and the parser adds the four
  full-word diagonal direction synonyms (`southwest`, `southeast`, `northwest`, `northeast` → `sw`, `se`, `nw`, `ne`;
  D10) so they match `printInstructions()` and the game help files.
- A localized help file. All engine games have English help only (`GameHelp.kt` has no language lookup).
- Drawing the icon. The owner made it (Q1). This plan only shrinks and maps it (Phase 4).
- The version bump (`versionCode` / `versionName`). The owner does it.
- Web tests. The owner does them (Phase 7).

---

## 2. Decisions

### 2.1 Owner decisions

| # | Date | Decision |
| :- | :--- | :--- |
| D1 | 2026-12-09 | Use only the original characters of Milne's two story books, which are out of copyright. Avoid copyright and trademark problems. |
| D2 | 2026-12-09 | Title: **"Winnie's Hunny"**. Nicknames `winnie` / `winniesingle`, files `winnie*` (agent choice for the file names). |
| D3 | 2026-12-09 | The owner asked for the plot first, then said "write the plan". The plot is in §5.1. The changes from the first plot are in DD3. |
| D4 | 2026-12-09 | The owner makes the icon separately (Q1). |
| D5 | 2026-12-09 | "Keeping in the same logic" as *Peter*: the agent tests on desktop, the owner does the web tests later, all docs are updated through this plan, and the plan is a living document. |
| D6 | 2026-12-09 | The plan is in `../.agents` of the app (`WINNIES_HUNNY_GAME_PLAN.md`). It must be detailed enough for another agent to execute it. It is a living document: log every change in §11 and every bug found during execution in §12, so that another agent can continue at any time. |
| D7 | 2026-12-09 | No release of a build with this game before 2027 (Q2). |
| D8 | 2026-12-09 | First: use the default FunHouse icon for now. Then the owner saved and committed the icon: `../shared/common/src/commonMain/composeResources/drawable/willies_hunny.png` (Q1, `3131d43`). |
| D9 | 2026-12-09 | Keep the title "Winnie's Hunny". Do a trademark search before release (Q3). |
| D10 | 2026-12-09 | Add the four full-word diagonal direction synonyms (`southwest`, `southeast`, `northwest`, `northeast`) to `GengameKotlin.kt` so they work alongside `sw`, `se`, `nw`, `ne` across all engine games. |

### 2.2 Design decisions (agent)

| # | Decision | Why |
| :- | :--- | :--- |
| DD1 | The player is Pooh. In the multi-player version, every player is a Pooh in the same Forest. | Like *Pinocchio*, where the player is the puppet. |
| DD2 | The engine cannot count jars. So each mission text ends with a friend who gives Pooh a jar of hunny, and the party mission ends with a full cupboard. Two bonus drops (honeycomb, condensed milk) give +50 each when dropped in Pooh's House. | The plot's "10 jars" becomes story and score, not a counter. |
| DD3 | Changes from the first plot: (1) the bees give no honey, but Christopher Robin gives a jar "for trying"; (2) Rabbit's narrow door is a warning in the text, not a mission; (3) the Woozle tracks are a map loop (the Larch Spinney), not a mission; (4) the North Pole mission also needs provisions (the `hunny`); (5) Poohsticks Bridge and the Enchanted Place are places to visit, with no mission. | Every mission needs items to carry and an object to `start`. These beats have no natural item. |
| DD4 | Four missions end the game: rescue Piglet, find the North Pole, Eeyore's birthday, Christopher Robin's party. | Like Pinocchio and Peter. |
| DD5 | Four start places: 1 (Pooh's House), 11 (Christopher Robin's House), 14 (Rabbit's House), 21 (the Bank of the Stream). | Players start in different parts of the Forest. |
| DD6 | Maximum 5 objects carried. | Same as Pinocchio and Peter. No walkthrough needs more than 2. |
| DD7 | One shut way: the Floody Place (3) to Piglet's House (4), opened by the umbrella with `open umbrella`. | "The Brain of Pooh" (the umbrella boat) is the book's rescue. `open umbrella` reads well. |
| DD8 | No dark places. | The books have no darkness puzzle and no lamp. |
| DD9 | Small has the nickname `beetle`. | `small` is a parser word (§3, fact 2). |
| DD10 | The tail mission is at Christopher Robin's House (`start hammer`), not at Eeyore. | The `eeyore` object is in the Thistly Corner (birthday mission). One mission per room, unique nicknames. In the book, Christopher Robin nails the tail on. |
| DD11 | The Larch Spinney (7) has exits n, s, e and w back to itself. Only ne goes out. | The Woozle joke: you walk in a circle. The test `testLarchSpinneyGoesRound` checks that the engine accepts an exit to the same place. |
| DD12 | Greeting: "Time for a little something!" | A short phrase in Milne's spirit. |
| DD13 | Both bonus drops are in Pooh's House, which also has the Tigger mission. A `get` or `drop` there prints the Tigger hint (§3, fact 8). | Accepted. Same as Peter's Night Nursery. The cupboard is the story's goal. |
| DD14 | Heffalumps and Woozles never appear. They exist only in the characters' minds, as in the books. | Book accuracy. |
| DD15 | The game-list description names "Pooh", never "Winnie the Pooh". | Trademark care (Q3). |

### 2.3 Open questions

| # | Question | Who | Status |
| :- | :--- | :--- | :--- |
| Q1 | Filename of the menu icon. Put it in `../shared/common/src/commonMain/composeResources/drawable`. Recommended: a 1024 × 1024 PNG, quantized to 256 colours (§6.3). The icon must be the owner's own design: no copy of E. H. Shepard's drawings and no Disney look (§4). | Owner | Answered 2026-12-09: first "use the default icon for now", then the owner gave the file: **`willies_hunny.png`** (1024 × 1024, RGBA with no transparent pixel, 646 KB, committed in `3131d43`). Resource name `willies_hunny`. Phase 4 is unblocked. |
| Q2 | When to release? The text is free in the UK and the EU only from 1 January 2027 (§4). Options: (a) no release of a build that contains this game before 1 January 2027; (b) release earlier. | Owner | Answered 2026-12-09: **(a)**, "It won't be released till 2027" (D7). It does not block Phases 0-6. |
| Q3 | Trademarks. Disney holds trademarks for the name "Winnie the Pooh" in many classes and countries (not checked one by one). The title "Winnie's Hunny" uses "Winnie" and Milne's spelling "HUNNY". Options: (a) keep the title; (b) do a trademark search before release (UK IPO, EUIPO, USPTO) for "WINNIE", "POOH" and "HUNNY" in class 9 (software) and class 41 (games online); (c) change the title. | Owner | Answered 2026-12-09: "ok" to the recommendation: **(a) keep the title and (b) do the trademark search before release** (D9, step 7.4). This plan is not legal advice. |
| Q4 | Keep `../.agents/winnie_game` after the work is done? | Owner | Default as for Peter: when the plan is done with success, **ask the owner to confirm, then delete `../.agents/winnie_game/drafts`** with `rm -rf .agents/winnie_game/drafts` (never `git rm`). Keep `tools/`. |

---

## 3. Engine facts and gotchas

These facts are from `GengameKotlin.kt`, `util/DatabaseLoader.kt`, the Peter plan (`PETER_GAME_PLAN.md`;
`.agents/TODO.txt` gives a wrong path for it) and the verification runs. The Winnie data follows all of them.

1. Every mission uses the verb `start`, and each room has at most one mission. The engine gives each player one
   random mission. The other missions give the non-owner points.
2. Places and objects are numbered 1..N with no gaps. Nicknames are unique, one word and not parser words
   (`n`, `get`, `open`, `small`, `old`, …: see `RESERVED` in `tools/winnie_design.py`).
3. Place names include their preposition ("in Pooh's House"). The engine prints "You are " + name.
4. A dark place names its light object in the "Object Dependency" column. This game has none (DD8).
5. A dark place name must start with "in ", "on " or "at ". All Winnie place names do.
6. A shut way is a negative exit number. To open it, carry an object with the verb `open` whose "Place to
   drop/open" is the target room, and type `open <nickname>`. The nickname can be any object that exists.
   `openDoor` works by room and opens the way for **all players**. With nothing carried it prints "You are not ready
   for this action.".
7. `cantGo` prints the place's message for **any** blocked direction when the message is not empty. So the
   message of place 3 starts with "You can't go that way."
8. `get` or `drop` in a goal room runs that goal's check. It prints the goal's error text as a hint, or it completes
   the goal when the player carries the items.
9. A finish mission ends the game for the player who completes it, also when it is not that player's mission. Mission
   points repeat. Missions do not use up the items.
10. `get` of an item that is already carried prints nothing.
11. Score = myPoints + savedPoints + placePoints − movements. A `drop` in the object's drop place adds "Points
    dropping" to savedPoints.
12. The engine prints "Welcome to %s!" with the master title, "Your goal is to %s" with the mission name, and
    "You are %s" with the place name.
13. CSV rules: no `%` in any text (the engine uses printf). Quote fields that contain commas. One row per line.
14. **The engine tests rewrite two tracked files:**
    `../feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_multi.sav.json` and
    `…/funhouse_single.sav.json`. After each test run, restore them:
    `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.
15. If there is no icon mapping, `GameImageMapper.kt` returns `Res.drawable.funhouse` (the `else` branch). So the
    game works before Phase 4.
16. An exit to the same place is accepted (verified: `testLarchSpinneyGoesRound`). The engine prints the place again.
17. Full-word diagonal commands (`southwest`, `southeast`, `northwest`, `northeast`, also after `go`) are **not** in
    the code before Phase 2. Phase 2 (`wiring.patch`, D10) adds them to `GengameKotlin.kt`: `verbTable` indices
    `57..60`, mapped in `checkVerbSynonym` to `34..37` (`sw`, `se`, `nw`, `ne`). They are already in `RESERVED` in
    `tools/winnie_design.py` and in `drafts/WinnieGameTest.kt`. Before Phase 2 the engine answers
    "I don't understand the word 'northeast'" (§12, BUG-001).

---

## 4. Rights and content rules

This section records the rules the design follows. It is not legal advice. The owner decides. Checked 2026-12-09.

- **United States:** *Winnie-the-Pooh* (1926) is in the public domain since 1 January 2022. *The House at Pooh
  Corner* (1928), where Tigger first appears, since 1 January 2024. E. H. Shepard's drawings in these two books are
  free in the US too, but the game does not use them.
- **UK and EU (life + 70 years):** A. A. Milne died in 1956. His text is protected until 31 December 2026 and is
  free from **1 January 2027**. Today (2026-12-09) it is still protected. No release before that date (Q2, D7).
- **E. H. Shepard's drawings:** Shepard died in 1976. In the UK and the EU his drawings are protected until the end of
  2046. The icon and the texts must not copy or describe his drawings. The help file and the about pages say that
  the game does not use them.
- **Other countries:** some countries have longer terms. They are not checked.
- **Disney:** the end of copyright does not end trademarks. Disney holds trademarks for "Winnie the Pooh" (Q3), and
  its own additions stay protected: the red shirt, Gopher and the other characters that Disney invented, the songs,
  and the Disney art style and colours.
- **Do not use** (the test `testNoWordsFromOtherAdaptations` checks these words in all six data files; in
  `winnie.md` it skips the disclaimer line):
  - Disney characters: Gopher, Lumpy, Kessie, Darby, Buster.
  - Disney songs and their lines: "rumbly in my tumbly", "think, think, think", "Heffalumps and Woozles" (the song
    title), "the wonderful thing about Tiggers", "T-I-double-…", "hoo-hoo".
  - Disney looks: "red shirt", "red jumper".
  - Other films: *Blood and Honey*.
  - "Winnie the Pooh" without hyphens (the Disney trademark form). The book title "Winnie-the-Pooh" appears only in
    the disclaimer.
- **Use the books' words:** Pooh, a Bear of Very Little Brain, Sanders, HUNNY, a little something, the Hundred Acre
  Wood, The Chestnuts, the Thoughtful Spot, the Six Pine Trees, Heffalump, Woozle, the Expotition, the North Pole,
  the Floody Place, The Brain of Pooh, TRESPASSERS W, Small, friends-and-relations, Extract of Malt, Pooh Corner,
  Poohsticks, Galleons Lap, the Enchanted Place, the Special Pencil Case (B, HB, BB).
- **Short pieces of Milne's own words** in the game (all other text is new): the notices on Owl's door, Christopher
  Robin's note ("GON OUT. BACKSON. BISY BACKSON. C.R."), Piglet's message ("HELP! PIGLET (ME)"), the North Pole
  notice, "TRESPASSERS W", "Tut-tut, it looks like rain", "Many happy returns of the day", "Pathetic", "a Herrible
  Hoffalump" and the pencils "B for Bear, HB for Helping Bear and BB for Brave Bear". They are free in the US now,
  and in the UK and the EU from 1 January 2027 (the release is in 2027, Q2).
- **The app earns money:** it shows real ads on Android and iOS (`gcadslib`; no ads on desktop and web). So the game
  is commercial use.
- **Disclaimer** (about pages and the last line of `winnie.md`): characters and places come from the two books,
  which are in the public domain; the game does not use Shepard's drawings; the game is not made, approved or
  sponsored by The Walt Disney Company.
- Sources: [UK IPO blog: Winnie-the-Pooh's journey into the public domain](https://ipo.blog.gov.uk/2025/03/06/a-bear-of-very-little-copyright-winnie-the-poohs-journey-into-the-public-domain),
  [Winnie-the-Pooh (book)](https://en.wikipedia.org/wiki/Winnie-the-Pooh_(book)),
  [The House at Pooh Corner](https://en.wikipedia.org/wiki/The_House_at_Pooh_Corner),
  [Duke: Brand culture vs the public domain](https://web.law.duke.edu/cspd/publicdomainday/2022/bcvpd/),
  [Nova: the Pooh trademark](https://copyright.nova.edu/pooh-trademark/).

---

## 5. Game design

The source of the design is `tools/winnie_design.py` (map, objects, missions, walkthroughs) and
`tools/winnie_content.py` (all texts). The tables below are copies. Make them again with
`python3 -B .agents/winnie_game/tools/winnie_design.py --md` (places and objects) if you change the model.

### 5.1 Story

The player is Pooh. It is time for a little something, but the honey cupboard is empty, all but one jar. At the end
of the week Christopher Robin gives a party. Before then, Pooh helps his friends, and each friend says thank you with
a jar of hunny (DD2).

- **Rescue Piglet from the flood (ends the game).** A bottle floats to Pooh's door: "HELP! PIGLET (ME)". With
  Christopher Robin's umbrella, upside down ("The Brain of Pooh"), Pooh sails to Piglet's house.
- **Find the North Pole (ends the game).** On the Expotition, Roo falls into the stream. Pooh pulls him out with a
  long pole, and Christopher Robin says that it is the North Pole.
- **Give Eeyore a happy birthday (ends the game).** Pooh gives the empty honey jar (a Useful Pot) and Piglet's burst
  balloon. The balloon goes in and out of the pot.
- **Go to Christopher Robin's party (ends the game).** With Owl's invitation, Pooh is the guest of honour and gets
  the Special Pencil Case and a row of jars: the cupboard is full.
- **Fool the bees with a blue balloon.** Pooh rolls in mud to look like a small black cloud and floats up on the
  balloon. They are the wrong sort of bees.
- **Give Eeyore back his tail.** Owl uses it as a bell-pull. Christopher Robin nails it on again.
- **Catch a Heffalump.** Pooh baits the trap at the Six Pine Trees with his last jar and gets his head stuck in it.
- **Find Small for Rabbit.** Small, a very small beetle, was on Pooh's back all the time.
- **Find a breakfast that Tiggers like.** Not honey, haycorns or thistles: Roo's Extract of Malt.
- **Get Owl and Piglet out of Owl's fallen house.** Piglet goes up through the letter-box on a string.

Places to visit with no mission: the Larch Spinney (the Woozle tracks go round and round), Rabbit's front door (do
not eat too much), Pooh Corner, Poohsticks Bridge and the Enchanted Place on Galleons Lap.

### 5.2 Map (24 places)

Exits are in the order of the CSV columns: S, N, W, E, SW, SE, NW, NE, Up, Down, In, Out.

| # | Place | Exits | Points |
| :- | :--- | :--- | :- |
| 1 | in Pooh's House | s 2, out 2 | 5 |
| 2 | at Pooh's Thoughtful Spot | n 1, in 1, e 3, w 8, s 16, se 5, sw 7 | 5 |
| 3 | at the Floody Place | w 2, e 4 (locked) | 10 |
| 4 | in Piglet's House | w 3, out 3 | 15 |
| 5 | at the Foot of the Bee Tree | nw 2, e 6 | 10 |
| 6 | in the Muddy Place | w 5 | 5 |
| 7 | in the Larch Spinney | ne 2, n 7, s 7, e 7, w 7 | 5 |
| 8 | in the Hundred Acre Wood | e 2, n 9, w 11, s 13 | 5 |
| 9 | at The Chestnuts | s 8, in 10 | 10 |
| 10 | in Owl's House | out 9 | 15 |
| 11 | at Christopher Robin's House | e 8, n 12, up 24 | 10 |
| 12 | at the Party Table | s 11 | 15 |
| 13 | at Rabbit's Front Door | n 8, in 14, down 14, e 15 | 5 |
| 14 | in Rabbit's House | out 13, up 13 | 10 |
| 15 | at the Sandy Pit | w 13, s 17 | 10 |
| 16 | at the Six Pine Trees | n 2, s 18, e 17 | 10 |
| 17 | at Kanga's House | n 15, w 16 | 10 |
| 18 | at Eeyore's Gloomy Place | n 16, e 19, s 20 | 10 |
| 19 | at the Thistly Corner | w 18, e 21 | 10 |
| 20 | at Pooh Corner | n 18 | 10 |
| 21 | on the Bank of the Stream | w 19, n 22, e 23 | 5 |
| 22 | on Poohsticks Bridge | s 21 | 10 |
| 23 | at the North Pole | w 21 | 15 |
| 24 | at the Enchanted Place on Galleons Lap | down 11 | 15 |

Regions: Pooh's part of the Forest (1, 2, 3, 4, 5, 6, 7); The Hundred Acre Wood (8, 9, 10, 11, 12, 24); Rabbit's and Kanga's (13, 14, 15, 17); Eeyore's part of the Forest (16, 18, 19, 20); The stream (21, 22, 23). The draft `WINNIE_GUIDE.md` has the map by region.

### 5.3 Objects (49)

Wt = weight (0 = cannot be taken). Pts drop = bonus for a drop in the drop place. Drop/open place = the drop
place, or the room that `open` makes reachable.

| # | Object name | Nickname | Loc | Wt | Pts drop | Drop/open place | Pts take | Status | Verbs |
| :- | :--- | :--- | :- | :- | :- | :- | :- | :--- | :--- |
| 1 | Pooh's honey cupboard | `cupboard` | 1 | 0 | 0 | 0 | 0 |  |  |
| 2 | Pooh's last jar of HUNNY | `hunny` | 1 | 1 | 0 | 0 | 10 |  | get |
| 3 | an empty honey jar | `jar` | 1 | 1 | 0 | 0 | 5 |  | get |
| 4 | a bottle with a message | `bottle` | 1 | 1 | 0 | 0 | 10 |  | get,read |
| 5 | Tigger | `tigger` | 1 | 0 | 0 | 0 | 0 |  | start |
| 6 | the name over the door | `sanders` | 1 | 0 | 0 | 0 | 0 |  |  |
| 7 | a lot of water | `water` | 3 | 0 | 0 | 0 | 0 |  |  |
| 8 | Piglet | `piglet` | 4 | 0 | 0 | 0 | 0 |  | start |
| 9 | a broken board | `sign` | 4 | 0 | 0 | 0 | 0 |  |  |
| 10 | a heap of haycorns | `haycorns` | 4 | 0 | 0 | 0 | 0 |  |  |
| 11 | a very tall oak tree | `oak` | 5 | 0 | 0 | 0 | 0 |  |  |
| 12 | a cloud of bees | `bees` | 5 | 0 | 0 | 0 | 0 |  | start |
| 13 | a prickly gorse-bush | `gorse` | 5 | 0 | 0 | 0 | 0 |  |  |
| 14 | a piece of honeycomb | `honeycomb` | 5 | 1 | 50 | 1 | 5 |  | get |
| 15 | a lump of mud | `mud` | 6 | 1 | 0 | 0 | 5 |  | get |
| 16 | some tracks in the snow | `tracks` | 7 | 0 | 0 | 0 | 0 |  |  |
| 17 | a crowd of old oaks | `oaks` | 8 | 0 | 0 | 0 | 0 |  |  |
| 18 | Eeyore's tail | `tail` | 9 | 1 | 0 | 0 | 15 |  | get |
| 19 | two notices on the door | `notices` | 9 | 0 | 0 | 0 | 0 |  |  |
| 20 | Owl | `owl` | 10 | 0 | 0 | 0 | 0 |  |  |
| 21 | the letter-box | `letterbox` | 10 | 0 | 0 | 0 | 0 |  | start |
| 22 | an invitation to a party | `invitation` | 10 | 1 | 0 | 0 | 10 |  | get,read |
| 23 | Christopher Robin | `christopher` | 11 | 0 | 0 | 0 | 0 |  |  |
| 24 | a hammer and some nails | `hammer` | 11 | 0 | 0 | 0 | 0 |  | start |
| 25 | Christopher Robin's umbrella | `umbrella` | 11 | 2 | 0 | 4 | 15 | closed | get,open |
| 26 | a blue balloon | `balloon` | 11 | 1 | 0 | 0 | 10 |  | get |
| 27 | a note on the door | `note` | 11 | 1 | 0 | 0 | 5 |  | get,read |
| 28 | a long party table | `table` | 12 | 0 | 0 | 0 | 0 |  | start |
| 29 | Rabbit's front door | `door` | 13 | 0 | 0 | 0 | 0 |  |  |
| 30 | some of Rabbit's friends-and-relations | `relations` | 13 | 0 | 0 | 0 | 0 |  |  |
| 31 | Rabbit | `rabbit` | 14 | 0 | 0 | 0 | 0 |  | start |
| 32 | a ball of string | `string` | 14 | 1 | 0 | 0 | 5 |  | get |
| 33 | a tin of condensed milk | `milk` | 14 | 1 | 50 | 1 | 5 |  | get |
| 34 | Small, a very small beetle | `beetle` | 15 | 1 | 0 | 0 | 10 |  | get |
| 35 | a very deep pit | `pit` | 16 | 0 | 0 | 0 | 0 |  | start |
| 36 | six pine trees | `pines` | 16 | 0 | 0 | 0 | 0 |  |  |
| 37 | Kanga | `kanga` | 17 | 0 | 0 | 0 | 0 |  |  |
| 38 | a bottle of Extract of Malt | `malt` | 17 | 1 | 0 | 0 | 10 |  | get |
| 39 | a boggy patch | `bog` | 18 | 0 | 0 | 0 | 0 |  |  |
| 40 | a small piece of damp rag | `rag` | 18 | 1 | 0 | 0 | 10 |  | get |
| 41 | Eeyore | `eeyore` | 19 | 0 | 0 | 0 | 0 |  | start |
| 42 | a patch of thistles | `thistles` | 19 | 0 | 0 | 0 | 0 |  |  |
| 43 | a heap of sticks | `sticks` | 20 | 0 | 0 | 0 | 0 |  |  |
| 44 | the stream | `stream` | 21 | 0 | 0 | 0 | 0 |  |  |
| 45 | a long pole | `pole` | 21 | 2 | 0 | 0 | 15 |  | get |
| 46 | the old wooden bridge | `bridge` | 22 | 0 | 0 | 0 | 0 |  |  |
| 47 | a fir-cone | `fircone` | 22 | 1 | 0 | 0 | 5 |  | get |
| 48 | Roo | `roo` | 23 | 0 | 0 | 0 | 0 |  | start |
| 49 | a circle of trees | `circle` | 24 | 0 | 0 | 0 | 0 |  |  |

Readable objects: the bottle (4), the invitation (22) and Christopher Robin's note (27).

### 5.4 Missions (10)

| # | Mission | Ends game | Points (owner / other) | Room | Command | Items |
| :- | :--- | :- | :--- | :- | :--- | :--- |
| 1 | rescue Piglet from the flood | Yes | 400 / 70 | 4 | `start piglet` | bottle (4), umbrella (25) |
| 2 | find the North Pole | Yes | 400 / 70 | 23 | `start roo` | pole (45), hunny (2) |
| 3 | give Eeyore a happy birthday | Yes | 350 / 60 | 19 | `start eeyore` | jar (3), rag (40) |
| 4 | go to Christopher Robin's party | Yes | 350 / 60 | 12 | `start table` | invitation (22) |
| 5 | fool the bees with a blue balloon | No | 150 / 30 | 5 | `start bees` | balloon (26), mud (15) |
| 6 | give Eeyore back his tail | No | 100 / 20 | 11 | `start hammer` | tail (18) |
| 7 | catch a Heffalump at the Six Pine Trees | No | 150 / 30 | 16 | `start pit` | hunny (2) |
| 8 | find Small for Rabbit | No | 100 / 20 | 14 | `start rabbit` | beetle (34) |
| 9 | find a breakfast that Tiggers like | No | 100 / 20 | 1 | `start tigger` | malt (38) |
| 10 | get Owl and Piglet out of Owl's fallen house | No | 150 / 30 | 10 | `start letterbox` | string (32) |

### 5.5 Shut way

| From | To | Opened by | Command in help | Message when shut (the tests check it) |
| :- | :- | :--- | :--- | :--- |
| 3 the Floody Place (east) | 4 | umbrella (25) | `open umbrella` | "You can't go that way. The water is much too deep for a bear of your size, and you cannot swim as far as Piglet's house. You need something that floats and that can hold a bear. Carry Christopher Robin's umbrella, then open it." |

### 5.6 Dark places

None (DD8).

### 5.7 Bonus drops (+50 saved points each)

- The piece of honeycomb (14, from the Foot of the Bee Tree) dropped in Pooh's House (1).
- The tin of condensed milk (33, from Rabbit's House) dropped in Pooh's House (1).

### 5.8 Walkthroughs

All walkthroughs start in Pooh's House (1). The tests first walk there from the random start place:

| Start | Route to Pooh's House |
| :- | :--- |
| 1 | (none) |
| 11 | e, e, n |
| 14 | out, n, e, n |
| 21 | w, w, n, n, n |

| # | Commands |
| :- | :--- |
| 1 | get bottle, s, w, w, get umbrella, e, e, e, open umbrella, e, start piglet |
| 2 | get hunny, s, s, s, e, e, get pole, e, start roo |
| 3 | get jar, s, s, s, get rag, e, start eeyore |
| 4 | s, w, n, in, get invitation, out, s, w, n, start table |
| 5 | s, w, w, get balloon, e, e, se, e, get mud, w, start bees |
| 6 | s, w, n, get tail, s, w, start hammer |
| 7 | get hunny, s, s, start pit |
| 8 | s, w, s, e, get beetle, w, in, start rabbit |
| 9 | s, w, s, e, s, get malt, n, w, n, e, n, start tigger |
| 10 | s, w, s, in, get string, out, n, n, in, start letterbox |
| Bonus: honeycomb | s, se, get honeycomb, nw, n, drop honeycomb |
| Bonus: condensed milk | s, w, s, in, get milk, out, n, e, n, drop milk |

---

## 6. Files to add and change

### 6.1 New data files

Copy the six data drafts (see Attachments) to `../shared/common/src/commonMain/composeResources/files`. Main values:

- `winnie.csv`: Title `Winnie's Hunny`, places file `winnieplaces`, objects file `winnieobjects`, goals file
  `winniegoals`, maximum objects `5`, savefile `winnie`, helpfile `winnie.md`, start places `"1,11,14,21"`.
- `winnie.json`: a copy of `peter.json` with the Winnie names, the description, the greeting and `startPlaces`
  [1, 11, 14, 21]. The about value is "(c) Copyright 2026 Valdetaro Consulting, LLC.".
- `winnie.md`: the structure of `peter.md`: story, tips (`open umbrella`, the spinney, Rabbit's door, an example
  `start tigger`), the world, commands, multi-player and the disclaimer as the last line.

### 6.2 Code wiring (5 files)

`drafts/wiring.patch` has all these changes. From the repository root run
`git apply --check .agents/winnie_game/drafts/wiring.patch`, then `git apply .agents/winnie_game/drafts/wiring.patch`
(without `--index`, so nothing is staged). If the check fails, make the changes by hand:

1. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt`
   - In `installFiles()`, after the `// robinhood` block, add a `// winnie` block that calls `installFile` for
     `winnie.json`, `winnie.csv`, `winniegoals.csv`, `winnieobjects.csv`, `winnieplaces.csv` and `winnie.md`.
   - In `getGenreForNickname`, after the Robin Hood line, add
     `"winnie", "winniesingle" -> GameGenre.ADVENTURE`.
   - At the end of the file (after `defaultRobinHoodGameSingle`), add `defaultWinnieGame` and `defaultWinnieGameSingle`:

```kotlin
val defaultWinnieGame = Game(
    gameName = "winnie",
    nickName = "winnie",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "winnie",
    title = "Winnie's Hunny\nMulti Player",
    menuTitle = "Winnie's Hunny",
    greeting = "Time for a little something!",
    description = "From A. A. Milne's books of 1926 and 1928: help Pooh fill his empty honey cupboard. Rescue Piglet from the flood, find the North Pole, give Eeyore a happy birthday and find out what Tiggers like.",
    version = "1.0",
    about = "Winnie's Hunny\nFrom the 1926 and 1928 books by A. A. Milne.\nCreated in 2026.\n",
    startPlaces = listOf(1, 11, 14, 21),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("winnie.csv"),
    placesFile = DownloadableFile("winnieplaces.csv"),
    objectsFile = DownloadableFile("winnieobjects.csv"),
    goalsFile = DownloadableFile("winniegoals.csv"),
    helpFile = DownloadableFile("winnie.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)
```

   `defaultWinnieGameSingle` is the same, but: `gameName`, `nickName` and `saveFilePrefix` = `"winniesingle"`,
   `multiPlayer = false`, no `gameType` line, `title = "Winnie's Hunny\nSingle Player"`. (Copy the pattern of
   `defaultPeterGameSingle`.)

2. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`:
   - At the end of `verbTable` (after `"PLACES"`), append `"SOUTHWEST", "SOUTHEAST", "NORTHWEST", "NORTHEAST"`
     (indices `57..60`, so no existing verb index changes; D10).
   - In `sendCommand`'s `about` `when` (near line 485), after the Robin Hood line:
     `"winnie", "winniesingle" -> "Winnie's Hunny\nVersion 1.0\nFrom the books by A. A. Milne."`
   - In `printInstructions()`'s `Available commands:` line (near line 1112), after `NW, NE,`, add
     `SOUTHWEST, SOUTHEAST, NORTHWEST, NORTHEAST,`.
   - In `checkVerbSynonym` (near line 1205), after `54 -> 53 // goals -> goal`, add:
     `57 -> 34 // southwest -> sw`, `58 -> 35 // southeast -> se`, `59 -> 36 // northwest -> nw`, and
     `60 -> 37 // northeast -> ne`.

3. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/models/DefaultGameList.kt`, after
   `defaultRobinHoodGameSingle,`:
   `com.funhouse.feature.funhouseenginekotlin.utils.defaultWinnieGame,` and
   `com.funhouse.feature.funhouseenginekotlin.utils.defaultWinnieGameSingle,`

4. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`,
   `isThreadBasedGame` (near line 665): at the end of the engine-games condition (after `"robinhoodsingle"`), add
   `|| game.nickName == "winnie" || game.nickName == "winniesingle"`.

5. `../composeApp/src/wasmJsMain/kotlin/main.kt`, in `fileNames`, after the Robin Hood files:
   `"winnie.csv", "winnieplaces.csv", "winnieobjects.csv", "winniegoals.csv",` and `"winnie.json", "winnie.md",`

### 6.3 Icon

The file is in place and tracked (`3131d43`): `../shared/common/src/commonMain/composeResources/drawable/willies_hunny.png`
(Q1, D8). The resource name is `willies_hunny`. `drafts/WINNIE_GUIDE.md` already names it.

1. Make the file smaller with 256 colours, as for Peter. It is 646 KB and RGBA, but no pixel is transparent, so the
   conversion to RGB loses nothing. A test on a scratch copy on 2026-12-09 gave 286 KB, still 1024 × 1024. Keep any
   backup **outside** the repository (for example `/tmp/willies_hunny_orig.png`):

   ```bash
   python3 - <<'EOF'
   from PIL import Image
   p = "shared/common/src/commonMain/composeResources/drawable/willies_hunny.png"
   im = Image.open(p).convert("RGB")
   im.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.FLOYDSTEINBERG).save(p, optimize=True)
   EOF
   ```

   Expect about 286 KB. Look at the result and compare it with the original.
2. In `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/utils/GameImageMapper.kt`:
   - After `import com.funhouse.shared.common.generated.resources.peter_pan_pipes`, add
     `import com.funhouse.shared.common.generated.resources.willies_hunny`.
   - After `"robinhood", "robinhoodsingle" -> Res.drawable.robin_hood_classic_toon`, add
     `"winnie", "winniesingle" -> Res.drawable.willies_hunny`.

### 6.4 Tests

Copy `drafts/WinnieGameTest.kt` to
`../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/WinnieGameTest.kt`. §8 lists
what it checks.

### 6.5 Docs

Line numbers are from commit `3131d43`, and they are verified again at `62b9276`. Check them again before you edit.

| File | Change |
| :--- | :--- |
| `../feature/funhouse-engine-kotlin/WINNIE_GUIDE.md` | New. Copy `drafts/WINNIE_GUIDE.md`. |
| `../.agents/AGENTS.md` line 27 | "…*Pinocchio*, *Peter*, and *Robin Hood*." → "…*Pinocchio*, *Peter*, *Robin Hood*, and *Winnie's Hunny*." |
| `../.agents/AGENTS.md` | Phase 0 (step 0.4): after line 3 (`See .docs/HOW_IT_WORKS.md …`), add an empty line and the line `Active plan: .agents/WINNIES_HUNNY_GAME_PLAN.md (new game Winnie's Hunny). It is a living document: read its status header, changelog and bug tracker before you continue the work, and update them as you go.` Phase 6 (step 6.5): remove both lines again. |
| `../.agents/TODO.txt` | Keep every line of the owner. At the end of the `[x]` list, add `[x] Winnie's Hunny game (plan: .agents/WINNIES_HUNNY_GAME_PLAN.md)`. |
| `../.docs/HOW_IT_WORKS.md` line 4 | Add "; updated <date> (Winnie's Hunny game)" to the date note (after "(Peter and Robin Hood games)"). |
| `../.docs/HOW_IT_WORKS.md` lines 16-17 | The line still says "37 game entries (`DefaultGameList.kt`, 36 on iOS)" and "six text adventures": the Robin Hood work did not update it. On 2026-12-09: 38 entries in `defaultGameList` + Tetric = 39 now, **41 after Winnie** (**40** on iOS, where Tetric is not included). "six text adventures that several players can play together" → "**eight** …" (Island, FunHouse, Aegis, Steam Boat, Pinocchio, Peter, Robin Hood, Winnie's Hunny). Count again before you write it. |
| `../.docs/HOW_IT_WORKS.md` line 60 | "…Pinocchio, Peter, Robin Hood" → "…Pinocchio, Peter, Robin Hood, Winnie's Hunny" |
| `../.docs/HOW_IT_WORKS.md` line 114 | The line still says "(114 files)" (not updated for Robin Hood). On 2026-12-09 the folder has 120 files, so write **(126 files)** after Winnie (+6). Count again before you write it. |
| `../.docs/HOW_IT_WORKS.md` line 139 | "runs Island, FunHouse, Aegis, Steam Boat, Pinocchio, Peter and Robin Hood in" → "runs Island, FunHouse, Aegis, Steam Boat, Pinocchio, Peter, Robin Hood and Winnie's Hunny in" |
| `../README.md` line 29 | After `  * *Robin Hood*` add `  * *Winnie's Hunny*`. |
| `about_en.md` … `about_pt.md` (`../shared/common/src/commonMain/composeResources/files`) | Line 22: change "Peter & Robin Hood" to "Peter, Robin Hood & Winnie's Hunny" in all 6 files (keep each language's own words around the list). After the Robin Hood block (lines 47-49, before Lost Island), add the Winnie block below. |

Winnie blocks for the about pages (keep the empty line before and after; the book titles stay in English):

- en:
  ```
  * **Winnie's Hunny**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Pooh, Piglet and the other characters come from the books "Winnie-the-Pooh" (1926) and "The House at Pooh Corner" (1928) by A. A. Milne, which are in the public domain. The game does not use the drawings of E. H. Shepard. This game is not made, approved or sponsored by The Walt Disney Company.*
  ```
- de (heading like `**Das Spiel "Robin Hood"**`):
  ```
  * **Das Spiel "Winnie's Hunny"**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Pooh, Piglet und die anderen Figuren stammen aus den Büchern "Winnie-the-Pooh" (1926) und "The House at Pooh Corner" (1928) von A. A. Milne, die gemeinfrei sind. Das Spiel verwendet nicht die Zeichnungen von E. H. Shepard. Dieses Spiel wurde nicht von The Walt Disney Company hergestellt, genehmigt oder gesponsert.*
  ```
- es:
  ```
  * **Winnie's Hunny**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Pooh, Piglet y los demás personajes provienen de los libros "Winnie-the-Pooh" (1926) y "The House at Pooh Corner" (1928) de A. A. Milne, que son de dominio público. El juego no usa los dibujos de E. H. Shepard. Este juego no ha sido creado, aprobado ni patrocinado por The Walt Disney Company.*
  ```
- fr:
  ```
  * **Winnie's Hunny**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Pooh, Piglet et les autres personnages viennent des livres "Winnie-the-Pooh" (1926) et "The House at Pooh Corner" (1928) de A. A. Milne, qui sont dans le domaine public. Le jeu n'utilise pas les dessins d'E. H. Shepard. Ce jeu n'est ni créé, ni approuvé, ni parrainé par The Walt Disney Company.*
  ```
- it:
  ```
  * **Winnie's Hunny**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Pooh, Piglet e gli altri personaggi provengono dai libri "Winnie-the-Pooh" (1926) e "The House at Pooh Corner" (1928) di A. A. Milne, che sono di pubblico dominio. Il gioco non usa i disegni di E. H. Shepard. Questo gioco non è stato creato, approvato o sponsorizzato da The Walt Disney Company.*
  ```
- pt:
  ```
  * **Winnie's Hunny**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Pooh, Piglet e os outros personagens vêm dos livros "Winnie-the-Pooh" (1926) e "The House at Pooh Corner" (1928) de A. A. Milne, que estão em domínio público. O jogo não usa os desenhos de E. H. Shepard. Este jogo não foi criado, aprovado nem patrocinado pela The Walt Disney Company.*
  ```

Do not change `FUNHOUSEENGINE.md` (old, out of date) or `dictionary.txt`.

---

## 7. Phases

### Phase 0: Baseline
- [x] 0.1 `git status --short` in `~/valdetaro/FunHouse`. On 2026-12-09 the base is commit `27190c8` on `main` (Rev 5
  of this plan, `../.agents/winnie_game`, `willies_hunny.png` and `unused_drawables/willies_hunny_icon_option{2,3,4}.png`
      are committed; no app code changed after `3131d43`). Leave the `unused_drawables/` files alone. If `git status`
      shows any uncommitted owner edits, record and **preserve** them: never revert them. If HEAD is newer than
      `27190c8`, run `git diff --stat 27190c8 HEAD`. If a file of §6.2 or §6.5 changed, run `git apply --check` (§6.2)
      and check the line numbers of §6.5 again before Phase 1.
- [x] 0.2 `python3 -B .agents/winnie_game/tools/winnie_design.py` prints
      `OK: 24 places, 49 objects, 10 goals; all routes and walkthroughs pass`.
      `python3 -B .agents/winnie_game/tools/winnie_content.py` prints `OK: … (3992 words)` and must not change the
      drafts (compare hashes before and after). Make sure `.agents/winnie_game/tools/__pycache__` does not exist.
- [x] 0.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --console=plain`. Expect 82 tests in 9 classes,
      all pass. Restore the `.sav.json` files (§3, fact 14).
- [x] 0.4 Add the Active plan line to `../.agents/AGENTS.md` (§6.5).

### Phase 1: Data files
- [x] 1.1 Copy the six data drafts to `../shared/common/src/commonMain/composeResources/files` (§6.1):
      `cp .agents/winnie_game/drafts/winnie*.csv .agents/winnie_game/drafts/winnie.json .agents/winnie_game/drafts/winnie.md shared/common/src/commonMain/composeResources/files/`
- [x] 1.2 `grep -c '%' shared/common/src/commonMain/composeResources/files/winnie*` prints 0 for every file.

### Phase 2: Code wiring
- [x] 2.1 Apply `drafts/wiring.patch` (`git apply --check .agents/winnie_game/drafts/wiring.patch && git apply .agents/winnie_game/drafts/wiring.patch`), or make the 5 changes of §6.2 by hand.
- [x] 2.2 `git diff --stat` shows the 5 code files (plus the Phase 0.4 `../.agents/AGENTS.md` line and any baseline
  edits recorded in 0.1).

### Phase 3: Tests
- [x] 3.1 Copy `drafts/WinnieGameTest.kt` (§6.4):
      `cp .agents/winnie_game/drafts/WinnieGameTest.kt feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/WinnieGameTest.kt`
- [x] 3.2 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.WinnieGameTest" --console=plain`:
      17 tests, all pass (with no `TerminalDataCallback` parameter-name warning on `WinnieGameTest.kt`).
- [x] 3.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --console=plain`: 99 tests in 10 classes, all pass.
- [x] 3.4 Restore the `.sav.json` files.

### Phase 4: Icon
- [x] 4.0 The owner saved and committed `willies_hunny.png` in the drawable folder (Q1, `3131d43`, 2026-12-09).
- [x] 4.1 Make the tracked `willies_hunny.png` smaller with 256 colours (§6.3, step 1; shows as `M` in `git status`).
- [x] 4.2 Map it in `GameImageMapper.kt` (§6.3, step 2).
- [x] 4.3 `./gradlew :composeApp:compileKotlinDesktop` passes.

### Phase 5: Docs
- [x] 5.1 Add `../feature/funhouse-engine-kotlin/WINNIE_GUIDE.md` (`cp .agents/winnie_game/drafts/WINNIE_GUIDE.md feature/funhouse-engine-kotlin/WINNIE_GUIDE.md`).
- [x] 5.2 `../.agents/AGENTS.md` line 27.
- [x] 5.3 `../.docs/HOW_IT_WORKS.md` (lines 4, 16-17, 60, 114, 139). Count the games and `composeResources/files` again.
- [x] 5.4 `../README.md`.
- [x] 5.5 The six `about_*.md` files (heading and Winnie block).
- [x] 5.6 `../.agents/TODO.txt` (keep every owner line; add the Winnie line).
- [x] 5.7 `git grep -n "Robin Hood" -- '*.md' '*.txt'`: every doc line that lists the engine games also lists
      Winnie's Hunny (except the Robin Hood guide, `robinhood.md`, `dictionary.txt` and the Robin Hood about block).

### Phase 6: Desktop verification (agent)
- [x] 6.1 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --console=plain`: 99 tests pass.
- [x] 6.2 `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` passes.
- [x] 6.3 `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` passes (Apple Silicon Mac).
- [ ] 6.4 Play on desktop. This step needs a tool that can take screenshots of the desktop and click and type in a
      window (for example a computer-use tool). Start the app in the background with `./gradlew :composeApp:run`. It
      opens a window with the title "FunHouse" (the first build can take some minutes). **If you have no such tool, do
      not guess the results:** move the checks below to the owner as step 7.6, write this in the status header and in
      §11, and continue with 6.5 and 6.6. Step 6.7 then waits until 7.6 is done. (The *Peter* plan stopped at this
      step: its 6.4 and 6.7 are still open.) Check:
      - "Winnie's Hunny" shows once in the **Advent** category (single player; screen title "Adventure Games") and once
        in the **Multip** category (multi player; screen title "Multiplayer Games"), each with the `willies_hunny`
        icon. The category buttons are in the main navigation, next to **Profile** and **Info**.
      - Single player: `"Welcome to Winnie's Hunny!"`, the `winnie.csv` intro description, `"Your goal is to …"`,
        `"Would you like instructions?"`, and (after `no`) `"You are …"` show. (`Game.greeting` is descriptor
        metadata and is not printed by the engine.)
      - Typing `help` in the terminal shows `Available commands:` (including `SOUTHWEST, SOUTHEAST, NORTHWEST, NORTHEAST`).
        Clicking the in-game **Help** button (question-mark icon) renders `winnie.md`. Typing `about` shows
        `"Winnie's Hunny / Version 1.0 / From the books by A. A. Milne."`, and clicking the in-game **About** button
        (it shows the `willies_hunny` icon) opens the game's About screen.
      - Walk to Pooh's House (§5.8) and play walkthrough 9 and walkthrough 6. `score` goes up.
      - Try `e` at the Floody Place without the umbrella: the shut-way message shows.
      - Walk round the Larch Spinney: `n`, `e`, `s`, `w` stay in the spinney, `northeast` (or `ne`) goes out.
      - In the main navigation, click **Info** to open the app About page and verify the Winnie credit shows in English.
        The app selects the about page from the system language (`About.kt`), so check the other five languages as
        text: `grep -c "Winnie's Hunny" shared/common/src/commonMain/composeResources/files/about_*.md` prints 2 for
        each of the 6 files (line 22 and the Winnie heading).
      - Multi player: choose **Host a new game**; it starts with `"Welcome to Winnie's Hunny!"` and shows the
        `Hosting · <ip>:8082 · 1 player` subtitle under the title.
      - When you are done, close the window (or stop the Gradle task), then restore the `.sav.json` files.
- [x] 6.5 Remove the `Active plan:` line from `../.agents/AGENTS.md` (§6.5). Restore the `.sav.json` files.
      `git status --short` shows only the files in §6 (including `M shared/common/src/commonMain/composeResources/drawable/willies_hunny.png`),
  this plan, `.agents/winnie_game/` and any baseline edits recorded in 0.1. Nothing is staged
  (`git diff --cached --name-only` is empty).
- [x] 6.6 Update the status header and §11. Tell the owner what is ready to review.
- [ ] 6.7 Only when every step above is done with success (Phase 4 included, and 6.4 also when the owner does it as
  step 7.6): ask the owner to confirm (Q4), then
  delete `../.agents/winnie_game/drafts` with `rm -rf .agents/winnie_game/drafts` (**never `git rm`**, which stages
  deletions in the git index). Keep `.agents/winnie_game/tools/`. Because `926c1d3`, `3131d43`, `62b9276` and
      `27190c8` committed `drafts/`, `git status --short` will show 9 unstaged `D .agents/winnie_game/drafts/...` lines; leave them
  unstaged for the owner. Note the deletion in §11. After this, the §6 "Attachments" paths under `drafts/` are
  history: the files in the app are the source, and `tools/winnie_content.py` writes a new `drafts/` folder only if
  you run it.

### Phase 7: Owner steps
- [x] 7.1 Owner: give the icon file (Q1). Done 2026-12-09: `willies_hunny.png`.
- [ ] 7.2 Owner: web tests (`./devserver`, then play Winnie's Hunny in the browser).
- [ ] 7.3 Owner: read the texts (`winnie*.csv` and `winnie.md` in `../shared/common/src/commonMain/composeResources/files`
      after Phase 1; before Phase 1, the same files in `drafts/`).
- [ ] 7.4 Owner: trademark search for "WINNIE", "POOH" and "HUNNY" before release (Q3, D9). Q2 is answered (D7).
- [ ] 7.5 Owner: review the diff, bump the version, commit. Release not before 1 January 2027 (D7).
- [ ] 7.6 Owner: only if the agent could not do 6.4 (no screen tool). Do the checks of 6.4, then tell the agent, so
      that it can do 6.7.

---

## 8. Test plan

`WinnieGameTest.kt` (desktop, `kotlin.test`, uses `defaultWinnieGameSingle` and
`engine.start("winniesingle", isMultiplayer = false)`):

| Test | Checks |
| :--- | :--- |
| `testWinnieDataFilesAreConsistent` | 24 places, 49 objects, 10 goals; title "Winnie's Hunny"; start places [1, 11, 14, 21]; numbers 1..N; every exit goes to a real place; every shut way has a message and an object that opens it; nicknames are unique and not parser words; `umbrella` exists; one mission per room, `start` only, on a startable object in that room, with items that can be carried; four finish missions; no `%` in any text. |
| `testNoWordsFromOtherAdaptations` | None of the §4 words is in the six data files (the disclaimer line of `winnie.md` is skipped). |
| `testMission…` (10 tests) | Each walkthrough of §5.8. The test starts the game, reads the random start place, walks to Pooh's House, then sends the commands. It checks: no parser error, one "Ok. You got it." per `get`, and the mission text (owner or non-owner) shows. |
| `testShutWayMissingItemsAndAbout` | `start tigger` without the malt and `start pit` without honey show the hints; `e` at the Floody Place without the umbrella shows the shut-way message; `open umbrella` with nothing carried shows "You are not ready for this action."; `about` shows "Winnie's Hunny\nVersion 1.0". |
| `testLarchSpinneyGoesRound` | Five moves in the spinney print "You are in the Larch Spinney" five times; full-word diagonal commands (`southwest`, `northeast`, `southeast`, `go northwest`) move with no parser errors, and the text of each of the last three commands shows the correct new place (Thoughtful Spot, Foot of the Bee Tree, Thoughtful Spot); no "in the in ". |
| `testReadTheBottleAndTheNote` | `read bottle` prints "HELP! PIGLET (ME)"; `read note` prints "BISY BACKSON". |
| `testHoneycombGivesSavedPoints` | Bonus drop 1 adds 50 saved points. |
| `testCondensedMilkGivesSavedPoints` | Bonus drop 2 adds 50 saved points. |

Verification run 1 on 2026-12-09 (throwaway worktree at `668d8a7`, all wiring of §6.2, no icon, no docs): 17/17 Winnie
tests, 85/85 engine tests in 9 classes, `:composeApp:compileKotlinDesktop` passed.

Verification run 2 on 2026-12-09 (throwaway worktree at `926c1d3`, after Robin Hood; new `wiring.patch`, the
256-colour `willies_hunny.png` (286 KB) and its `GameImageMapper.kt` mapping, no docs): 17/17 Winnie tests, 99/99
engine tests in 10 classes (Robin Hood 14/14), `:composeApp:compileKotlinDesktop` passed. Both worktrees were removed.

Verification run 3 on 2026-12-09 (throwaway worktree at `3131d43`; updated `wiring.patch` with the 4 diagonal parser
synonyms in `GengameKotlin.kt` and updated `WinnieGameTest.kt` testing `southwest`/`northeast`/`southeast`/`go northwest`
with no `TerminalDataCallback` parameter-name warning): 17/17 Winnie tests, 99/99 engine tests in 10 classes. Worktree
removed.

Verification run 4 on 2026-12-09 (Rev 5 review; throwaway worktree at `62b9276`; `wiring.patch`, the six data drafts,
`WinnieGameTest.kt`, the 256-colour icon and its `GameImageMapper.kt` mapping; no docs):
- `git apply --check` passes. `winnie_design.py` prints `OK: 24 places, 49 objects, 10 goals; all routes and
  walkthroughs pass`. `winnie_content.py` prints `OK: … (3992 words)` and does not change the drafts.
- Before the change: 82 engine tests in 9 classes. After: 99/99 in 10 classes (Winnie 17/17), with no
  `TerminalDataCallback` warning on `WinnieGameTest.kt`. The tests changed the two `.sav.json` files (§3, fact 14).
- Icon: RGBA with no transparent pixel, 646,278 → 286,379 bytes, still 1024 × 1024.
- `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` and
  `:composeApp:linkDebugFrameworkIosSimulatorArm64` pass. (The "may lead to compilation errors" lines in the log are
  old dependency warnings about the `skiko` version, not errors.)
- The tests ran again with the stricter `testLarchSpinneyGoesRound` (Rev 5): 99/99, Winnie 17/17.
- Not verified: 6.4 (interactive desktop play) and the docs of Phase 5. Both worktrees were removed.

---

## 9. Risks

| Risk | What to do |
| :--- | :--- |
| The UK and EU text is protected until 31 December 2026. | No release before 1 January 2027 (D7). |
| Disney trademarks on "Winnie the Pooh". | Trademark search before release (D9, step 7.4). No Disney words or looks (§4, test). |
| The icon copies Shepard or Disney by accident. | The owner's own design (Q1). The owner checks it against Shepard's drawings and the Disney look before release. |
| The shut way opens for all players (engine rule). | Accepted. Same as the other engine games. |
| A finish mission ends the game also for a player who did not have it. | Accepted engine rule. |
| The missions are short (4-12 commands). | Accepted for a children's game. To make it harder, add shut ways or move items (§10). |
| The texts (about 4,000 words) are new and the owner has not read them yet. | Phase 7.3. Change texts in `tools/winnie_content.py` (§10). |
| The game count in HOW_IT_WORKS changes when other games are added. | Count again in Phase 5. |
| Tests change the `.sav.json` files. | Restore them after each run (§3, fact 14). |

---

## 10. How to change the design

1. Change `tools/winnie_design.py` (map, objects, missions, walkthroughs) or `tools/winnie_content.py` (texts).
2. Run `python3 -B .agents/winnie_game/tools/winnie_design.py`. It must print `OK`. It simulates every walkthrough
   with the engine rules of §3.
3. Run `python3 -B .agents/winnie_game/tools/winnie_content.py`. It writes the three CSV drafts and checks the
   column counts with a copy of the engine's CSV parser, `%` and the forbidden words. Make sure `tools/__pycache__`
   does not exist.
4. If a walkthrough, a message or a count changed, change `drafts/WinnieGameTest.kt`, `drafts/winnie.md`,
   `drafts/WINNIE_GUIDE.md` and the tables in §5 (`winnie_design.py --md`).
5. If the app files exist already (after Phase 1), copy the new drafts over them and run Phase 3 again.
6. Add a line to §11.

After Phase 6, the files in the app are the source. If someone changes them directly, the tools are out of date:
note it in §11.

---

## 11. Changelog

| Rev | Date | Change |
| :- | :--- | :--- |
| 1 | 2026-12-09 | Plan created after the owner asked for the plot and then said "write the plan" (D3). Design, texts and drafts made with the tools of `../.agents/winnie_game/tools` (copied from the Peter tools). Design verified on desktop in a throwaway git worktree (§8): 17/17 Winnie tests, 85/85 engine tests, desktop compile. The worktree was removed. No app file changed. Rights checked (§4). |
| 2 | 2026-12-09 | Plan moved from `` to `.agents/` (owner instruction, D6); the Active plan line and the TODO line now name `WINNIES_HUNNY_GAME_PLAN.md`. Owner answers recorded: Q1 default icon for now (D8), Q2 no release before 2027 (D7), Q3 keep the title and do a trademark search before release (D9). Status header, Phase 4, steps 6.4, 6.7, 7.4, 7.5 and §9 updated. |
| 3 | 2026-12-09 | Q1 answered: the icon is `willies_hunny.png` (D8). §6.3 and Phase 4 made concrete (256 colours: 646 KB → about 286 KB; no transparent pixel); 4.0 and 7.1 ticked; `drafts/WINNIE_GUIDE.md` names the icon. Rebased on `926c1d3`: commit `0b785f7` added the *Robin Hood* engine game, so the old `wiring.patch` no longer applied. New `wiring.patch` inserts every Winnie line after the Robin Hood lines; `git apply --check` passes. §6.2, §6.5 (line numbers and counts; HOW_IT_WORKS lines 16-17 and 114 are still stale from Robin Hood), Phase 0.1, 0.3, 3.3, 5.7, 6.1, 6.4 and 6.7 updated. Verification run 2 (§8): 99/99 engine tests, desktop compile with the icon. |
| 4 | 2026-12-09 | Plan review and baseline sync to commit `3131d43` (`update icon`, where `willies_hunny.png` and `unused_drawables/willies_hunny_icon_option{2,3,4}.png` are already committed): updated Status header, Q1, Phase 0.1, 4.1, 6.5 and 6.7 (noting `rm -rf .agents/winnie_game/drafts` leaves 9 unstaged `D` lines); added the 4 full-word diagonal parser synonyms (`southwest`, `southeast`, `northwest`, `northeast` → `sw`, `se`, `nw`, `ne`; D10) to `GengameKotlin.kt` in §6.2 and `drafts/wiring.patch`, added them to `RESERVED` / `ALIASES` in `tools/winnie_design.py` and `drafts/WinnieGameTest.kt`, and tested them in `testLarchSpinneyGoesRound`; fixed `TerminalDataCallback` parameter name `newData` in `drafts/WinnieGameTest.kt`; normalized all `..` paths in the plan to repo-root paths with explicit `cp` commands in Phases 1.1, 3.1 and 5.1; clarified exact Desktop UI locations in Phase 6.4 (**Adventure** + **Multiplayer** categories, navigation rail/bar **Help (`?`)** and **About** buttons, Home **Info** screen). Verification run 3 (§8): 17/17 Winnie tests, 99/99 engine tests. |
| 5 | 2026-12-09 | Plan review against commit `62b9276` (`Carbon High plan updates`, which committed Rev 4; no app code changed after `3131d43`). Every line number, count and code location of §6 is correct; the patch covers every code location that *Robin Hood* uses (iOS needs no file list); the new diagonal verbs clash with no object nickname in the other 7 engine games. Changes: base commit in the status header, Attachments, 0.1 (with a check for a newer HEAD), §6.5 and 6.7; 6.4 now names the real buttons (**Advent** / "Adventure Games", **Multip** / "Multiplayer Games", in-game **Help** and **About**, **Info** in the main navigation), checks the other 5 about languages as text (the app uses the system language), says which tool the step needs and gives a fallback (new owner step 7.6; 6.7 waits for it); 7.3 points to the app copies of the texts; §3 gives the Peter plan path and says fact 17 is not in the code before Phase 2; §12 has BUG-001 (the full-word diagonals are advertised but not parsed, fixed by D10). `drafts/WinnieGameTest.kt`: `testLarchSpinneyGoesRound` now checks the text of `northeast`, `southeast` and `go northwest` (the old last check always passed). Verification run 4 (§8): 99/99 engine tests, Android, desktop, web and iOS simulator builds. The owner approved all 7 proposed changes. |
| 6 | 2026-12-09 | Plan review and sync with commit `27190c8` (`Opus 5.5 extra plan updates`, which committed Rev 5 and `drafts/WinnieGameTest.kt`; no app code changed). Updated the Status header, Attachments table, Phase 0.1 and Phase 6.7 to use `27190c8` as the base commit and removed the stale note about uncommitted Rev 5 edits. Re-verified `wiring.patch` (`git apply --check`), `winnie_design.py`, `winnie_content.py`, doc line numbers/counts (§6.5) and `:feature:funhouse-engine-kotlin:desktopTest`. |
| 7 | 2026-12-09 | Executed Phases 0–5 and 6.1–6.3, 6.5–6.6 on top of `27190c8`. Data files copied (`grep -c '%'` = 0); `wiring.patch` applied; `WinnieGameTest.kt` copied and all 99/99 engine tests in 10 classes passed (17/17 Winnie tests); `willies_hunny.png` quantized to 256 colours (280K) and mapped in `GameImageMapper.kt`; `WINNIE_GUIDE.md` and all Phase 5 docs updated; Android, desktop, wasmJs compiles and iOS simulator link passed. `.sav.json` restored; `Active plan:` line removed from `../.agents/AGENTS.md`. Phase 6.4 (interactive desktop play) moved to owner step 7.6 (no desktop GUI/screenshot tool available); Phase 6.7 waits for 7.6 and owner confirmation. |

---

## 12. Bug tracker

| ID | Date | Phase | Symptom | Cause | Fix | Status |
| :- | :--- | :- | :--- | :--- | :--- | :--- |
| BUG-001 | 2026-12-09 | Review (Rev 5) | The full-word diagonal commands `northeast`, `northwest`, `southeast` and `southwest` (also after `go`) give "I don't understand the word 'northeast'" in all engine games. But `printInstructions()` says "You can also move using southwest, northeast and so on.", and `peter.md` line 44 and `robinhood.md` line 41 list them as commands. | Pre-existing: the four words are not in `verbTable` in `GengameKotlin.kt`, so the parser does not know them. | D10: Phase 2 (`wiring.patch`) adds them to `verbTable` (indices `57..60`) and maps them in `checkVerbSynonym` to `sw`, `se`, `nw`, `ne`. `testLarchSpinneyGoesRound` checks the fix. | Fix planned (Phase 2). Verified in throwaway worktrees (§8, runs 3 and 4). |
