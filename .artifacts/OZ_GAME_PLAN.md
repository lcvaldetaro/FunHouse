# The Wonderful Wizard of Oz: a new FunHouse engine game (living plan)

**Status (Rev 7, 2026-12-16):** Phases 0-5 and 6.1-6.3, 6.5-6.6 executed on top of `67978ae` (`HEAD` on `main`).
All six Oz data files are copied (`grep -c '%'` = 0), `wiring.patch` is applied, `OzGameTest.kt` is added and all
engine tests pass (140/140 in 12 classes, 18/18 Oz tests; `.sav.json` files restored), `wizard_of_oz_tin_man.png`
(`P`, 1024 × 1024, 114 KB) is mapped in `GameImageMapper.kt`, and all Phase 5 docs (`OZ_GUIDE.md`, `../.agents/AGENTS.md`,
`.docs/HOW_IT_WORKS.md`, `README.md`, `.agents/TODO.txt`, `.agents/GAME_IDEAS.md` and all six `about_*.md` files) are
updated. Android (`compileDebugKotlinAndroid`), Desktop (`compileKotlinDesktop`), WasmJs (`compileKotlinWasmJs`) and
iOS Simulator (`linkDebugFrameworkIosSimulatorArm64`) builds all pass. Step 6.4 (interactive desktop play) was moved to
Owner step 7.7 because this agent has no desktop GUI screenshot/click tool. Nothing is staged or committed. Next:
Phase 7 (Owner steps: web tests, read texts, trademark search, version bump, commit, iPhone check, and 7.7 desktop
play checks).

**Icon:** `../shared/common/src/commonMain/composeResources/drawable/wizard_of_oz_tin_man.png` (Q1, D9; resource name
`wizard_of_oz_tin_man`; 1024 × 1024, palette PNG, 114 KB, an original Tin Woodman toy figure). The other three images
in `unused_drawables/` (`wizard_of_oz_cowardly_lion.png`, `wizard_of_oz_dorothy_toto.png`,
`wizard_of_oz_scarecrow.png`) are not used. This plan does not move, rename or change any of them. Until Phase 4 maps
the icon, the game shows the default FunHouse icon (§3, fact 15).
**Rights:** L. Frank Baum's book (1900) is in the public domain (§4). The 1939 film is not, and Warner Bros. holds
trademarks on it. Trademark search before release (Q2, accepted by the owner).
**Owner steps:** web tests, read the texts, trademark search, version bump, commit (Phase 7). The executing agent
tests on desktop only.

**Owner:** Luiz Valdetaro. **Rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).

All paths in this plan are relative to the FunHouse repository root (`~/valdetaro/FunHouse`), unless they start
with `~` or `/`. Run all shell commands from `~/valdetaro/FunHouse`. This plan is in `../.agents`; its attachments are in `.artifacts/oz_game/`.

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

### Attachments (`oz_game`)

All files below are verified (§8). Copy them, do not type them again.

| File | Content | Goes to |
| :--- | :--- | :--- |
| `drafts/oz.csv` | Master file (9 lines) | `../shared/common/src/commonMain/composeResources/files/oz.csv` |
| `drafts/ozplaces.csv` | 43 places + header (20 columns) | same folder, `ozplaces.csv` |
| `drafts/ozobjects.csv` | 67 objects + header (14 columns) | same folder, `ozobjects.csv` |
| `drafts/ozgoals.csv` | 10 missions + header (15 columns) | same folder, `ozgoals.csv` |
| `drafts/oz.json` | Game descriptor | same folder, `oz.json` |
| `drafts/oz.md` | Player help (English) | same folder, `oz.md` |
| `drafts/OzGameTest.kt` | 18 desktop tests | `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/OzGameTest.kt` |
| `drafts/OZ_GUIDE.md` | Map, missions and walkthroughs for developers | `../feature/funhouse-engine-kotlin/OZ_GUIDE.md` |
| `drafts/wiring.patch` | The code changes of §6.2 for 5 files (made at `9a9bb31`; applies cleanly at `a49fc5d`) | apply with `git apply` |
| `tools/oz_design.py` | Design model and simulator of the engine rules | stays here |
| `tools/oz_content.py` | All CSV texts, CSV writer and validator | stays here |
| `tools/oz_guide.py` | Writes `drafts/OZ_GUIDE.md` from the design model | stays here |

---

## 1. Goal and scope

Add a new text adventure, **The Wonderful Wizard of Oz**, to the FunHouse engine
(`../feature/funhouse-engine-kotlin`, `GengameKotlin`). It is like *Peter*, *Robin Hood*, *Winnie's Hunny* and
*Nutcracker and the Mouse King*: CSV data files, a multi-player entry (`oz`) and a single-player entry (`ozsingle`),
help file, tests, docs and an about-page credit in 6 languages.

The story comes only from L. Frank Baum's book *The Wonderful Wizard of Oz* (1900). The 1939 MGM film and all later
versions are not used. See §4 for the rights rules.

Out of scope:
- Changes to the engine gameplay logic. Only the `about` text gets a new line.
- A localized help file. All engine games have English help only (`GameHelp.kt` has no language lookup).
- Drawing the icon. The owner gave it (Q1, D9). This plan only maps it (Phase 4).
- The version bump (`versionCode` / `versionName`). The owner does it.
- Web tests. The owner does them (Phase 7).

---

## 2. Decisions

### 2.1 Owner decisions

| # | Date | Decision |
| :- | :--- | :--- |
| D1 | 2026-12-16 | A new game, **"The Wonderful Wizard of Oz"**, safe from IP problems in the same way as Steam Boat, Peter, Winnie's Hunny, Robin Hood, Pinocchio and Nutcracker. |
| D2 | 2026-12-16 | The label under the icon is **`menuTitle = "OZ"`**. The owner gives the icon later (Q1). |
| D3 | 2026-12-16 | The plot (§5.1) was proposed first and accepted. |
| D4 | 2026-12-16 | The player is **Dorothy**, and **Toto** is an item that she carries (owner answer 1). |
| D5 | 2026-12-16 | **Four endings**, including the balloon ending that changes the tale (owner answer 2). |
| D6 | 2026-12-16 | The Wicked Witch of the West gets a **softer** end (owner answer 3): the water washes away her magic, she shrinks and blows away under her umbrella. She does not melt. |
| D7 | 2026-12-16 | **Kansas is a playable region** (owner answer 4). |
| D8 | 2026-12-16 | **Trademark search before release** (owner answer 5, "ok"). See Q2. |
| D9 | 2026-12-16 | The icon is **`wizard_of_oz_tin_man.png`** (owner: "Yes, the Tin Woodman"). Resource name `wizard_of_oz_tin_man`, kept as it is. |
| D10 | 2026-12-16 | Keep `oz_game/drafts` after the work is done (committed in `c726ef2`, as for Nutcracker D10; Q3), update `.agents/GAME_IDEAS.md` in Phase 5, and use platform-neutral local-network wording in `drafts/oz.md` (Apple App Store Guideline 2.3.10; done in `643e334`, `drafts/oz.md` line 88). |

### 2.2 Design decisions (agent)

| # | Decision | Why |
| :- | :--- | :--- |
| DD1 | Names and things only from the 1900 book: Dorothy (no surname), Aunt Em, Uncle Henry, Toto, the **silver** shoes, the Good Witch of the North (no name), Boq, the Scarecrow, the Tin **Woodman**, the Cowardly Lion, the Kalidahs, the Stork, the Queen of the Field Mice, the Guardian of the Gates, the Soldier with the Green Whiskers, Jellia Jamb, Oz, the Great and **Terrible**, the Wicked Witch of the West (one eye, umbrella, afraid of water and of the dark), the Winkies, the Golden Cap, the King of the Winged Monkeys (Quelala, Gayelette), the Dainty China Country, the Hammer-Heads, the Quadlings, Glinda the Good Witch of the **South**. | D1. The bold words are where the film differs (§4). |
| DD2 | Nicknames `oz` / `ozsingle`, files `oz*`, save prefix `oz`. No game or file is called `oz` yet. | Short, like the label. |
| DD3 | Six regions: Kansas (1-5), the Country of the Munchkins (6-12), the road to the Emerald City (13-19), the Emerald City (20-27), the Country of the Winkies (28-35), the road to the South (36-43). | The order of the book. |
| DD4 | The cyclone is one way: the Farmhouse (1) `up` to the House in the Cyclone (5), `down` to the Munchkin Field (6). The only way back to Kansas is the shut way from Glinda's Throne Room (43) `up` to the Farmyard (2), opened by the silver shoes: `open shoes`. | D7. In the book, Glinda tells Dorothy the secret of the shoes at the very end. |
| DD5 | Three shut ways: the Emerald City gate (`open gate`, green spectacles), the Hammer-Heads' path (`open path`, the Golden Cap), the way home (`open shoes`, the silver shoes). `gate` and `path` are fixed objects, so the help can say `open gate` and `open path` (§3, fact 6). | Book: the spectacles locked on at the gate (ch. 10); the Winged Monkeys carry everybody over the Hammer-Heads' hill (ch. 23); the shoes (ch. 24). |
| DD6 | Dark places: the Cyclone Cellar (3), light Uncle Henry's lantern (Farmhouse); the Witch's Dungeon (31) and Tower Room (32), light a Winkie candle (Tinsmiths' Workshop). `turn candle` once is enough for both Witch rooms. | Book: the Witch is afraid of the dark. The Golden Cap is in the dark Tower Room, so mission 4 and the way home need the candle. |
| DD7 | The Raft in the River (16) is a loop (n, s, nw, sw go back to it). | Book, ch. 9: the current carries the raft away from the road. Same joke as Nutcracker's Long Road. |
| DD8 | Four finish missions (D5): home to Aunt Em (the book's ending), the balloon (the tale changed), the Witch's power broken (D6), the Winged Monkeys set free. | One mission per room; the shoes are needed both for the Witch and for the way home. |
| DD9 | Start places: 1 (the Farmhouse, Kansas), 6 (the Munchkin Field), 7 (Boq's Blue House), 8 (the Crossroads). The hub of the walkthroughs is the Munchkin Field (6). | D7: some players start in Kansas and ride the cyclone. Toto and the shoes are in the Munchkin Field, so every start can reach them. |
| DD10 | Toto is a gettable item in the Munchkin Field, needed by missions 1, 2 and 8. | D4. In multi player, players can fight for Toto, as for other shared items. |
| DD11 | No get-able item is in a mission room. Bonus drops (the emerald and the golden bracelet, +50 each) go to the Farmhouse (1), which has no mission. | A `get` or `drop` in a mission room runs that mission's check (§3, fact 8). |
| DD12 | The courage drink is "a bottle of green lemonade" from the Green Market. | Book, ch. 11: green lemonade is sold in the Emerald City; ch. 15: the Wizard's courage is a green drink. |
| DD13 | Maximum 5 objects carried. Walkthrough 1 and the two bonus routes need exactly 5. | Same as the other story games. |
| DD14 | Greeting: "Hold on to Toto! The cyclone is coming!" | New and short. |
| DD15 | No killing: the Wicked Witch of the East "is gone" (only her shoes are left), the Kalidahs climb away, the wildcat is chased away, the Great Spider runs away. | A children's game, in the spirit of D6 (as Nutcracker DD17). |
| DD16 | The Golden Cap has the book's charm inside (`read cap`). | Very short text from the book, which is in the public domain. |

### 2.3 Open questions

| # | Question | Who | Status |
| :- | :--- | :--- | :--- |
| Q1 | The menu icon. Recommended: **`wizard_of_oz_tin_man.png`**, already in `../shared/common/src/commonMain/composeResources/drawable` (committed in `c726ef2`, 1024 × 1024, palette PNG, 114 KB). It is an original toy figure with a funnel hat and a heart, close to the book, not to the film. Do **not** use `wizard_of_oz_dorothy_toto.png`: its blue gingham pinafore, pigtails with bows and Toto in a basket are close to the 1939 film's look of Dorothy (§4). The lion and the scarecrow images are also original and are acceptable. The resource name contains "tin_man", the film's name for the Tin Woodman. Users never see a resource name, but the owner may want `oz_tin_woodman.png` instead. | Owner | Answered 2026-12-16: **`wizard_of_oz_tin_man.png`** (D9, committed in `c726ef2`). The file name stays as it is. Phase 4 is unblocked. |
| Q2 | Trademarks. Warner Bros. (through Turner Entertainment) holds registrations for "THE WIZARD OF OZ" and for the film's characters. The title uses the book's own title, "The Wonderful Wizard of Oz", and the label is "OZ". Search before release (USPTO, EUIPO, UK IPO; classes 9, 28 and 41) for "WIZARD OF OZ", "WONDERFUL WIZARD OF OZ" and "OZ". | Owner | Accepted (D8). Do the search in Phase 7. It does not block Phases 0-6. This plan is not legal advice. |
| Q3 | Keep `oz_game/drafts` after the work is done? | Owner | Answered 2026-12-16: **Yes, keep `drafts/` and `tools/`** (D10; committed in `c726ef2`, like `peter_game`, `winnie_game` and `nutcracker_game`). |

---

## 3. Engine facts and gotchas

These facts are from `GengameKotlin.kt`, `util/DatabaseLoader.kt`, the Nutcracker plan
(`NUTCRACKER_GAME_PLAN.md`, §3) and the verification run of §8. The Oz data follows all of them.

1. Every mission uses the verb `start`, and each room has at most one mission. The engine gives each player one
   random mission. The other missions give the non-owner points.
2. Places and objects are numbered 1..N with no gaps. Nicknames are unique, one lower-case word, and not parser words
   (`n`, `get`, `open`, `golden`, `old`, `small`, `yellow`, `wooden`, …: see `RESERVED` in `tools/oz_design.py`). So
   the Golden Cap is `cap`, and the tin man is `woodman`. The parser compares whole words.
3. Place names include their preposition ("in the Throne Room"). The engine prints "You are " + name.
4. A dark place names its light object in the "Object Dependency" column, and its "Alternate Description" is the dark
   text. The light object has the verbs `get,turn` and the status `off`. `turn <light>` works only in a dark place
   whose light is that object, and only when the player carries it. It toggles: a second `turn` switches it off.
5. A dark place name must start with "in ", "on " or "at ". All Oz dark places do.
6. A shut way is a negative exit number. To open it, carry an object with the verb `open` whose "Place to
   drop/open" is the target room, and type `open <nickname>`. `openDoor()` (line 1774) does not look at the
   nickname: any object nickname works, so `open gate` works while the spectacles are carried. It opens the way for
   **all players**. With nothing carried it prints "You are not ready for this action.".
7. `cantGo` prints the place's message for **any** blocked direction when the message is not empty. So the
   messages of places 20, 41 and 43 start with "You can't go that way."
8. `get` or `drop` in a mission room runs that mission's check. It prints the mission's error text as a hint, or it
   completes the mission when the player carries the items.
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
    `…/funhouse_single.sav.json`. After every test run (even if a test fails; do not chain with `&&`), restore them:
    `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.
15. If there is no icon mapping, `GameImageMapper.kt` returns `Res.drawable.funhouse` (the `else` branch). So the
    game works before Phase 4.
16. An exit to the same place is accepted. The engine prints the place again (`testRaftGoesRound`).
17. Moving through a dark place is allowed. In `GengameKotlin.kt`, an unlit dark place hides the room description and
    object list until `turn <light>` runs; the design simulator (`tools/oz_design.py`) also refuses `get`, `drop` and
    `start` in an unlit dark place so every walkthrough turns on the light first.

---

## 4. Rights and content rules

This section records the rules the design follows. It is not legal advice. The owner decides. Checked 2026-12-16.

- **The book:** L. Frank Baum, *The Wonderful Wizard of Oz*, Chicago, 1900. Published before 1931, so it is in the
  public domain in the US. Baum died in 1919, so it is also free in every country with a term of life + 100 years or
  less. The game text is new; only a few very short pieces come from the book (below).
- **W. W. Denslow's 1900 drawings** are in the public domain (Denslow died in 1915). The game does not use them. The
  icon must be an original design.
- **The 1939 MGM film** (*The Wizard of Oz*) is protected in the US until the end of 2034. Warner Bros. owns it and
  holds trademarks on the film and its characters. In *Warner Bros. Entertainment v. X One X Productions* (also called
  the AVELA case; 8th Circuit, 2011 and 2016), the court held that the book is free, but the look of the characters
  that the film created is protected, by copyright and by trademark. So the game uses nothing that the film added.
- **Later versions** are protected and are not used: *Wicked* (novel 1995, musical 2003, films 2024 and 2025),
  *The Wiz* (1974, film 1978), Disney's *Return to Oz* (1985) and *Oz the Great and Powerful* (2013), and modern
  illustrated editions.
- **Book, not film** (the game follows the left column):

  | Book (use) | Film or later (do not use) |
  | :--- | :--- |
  | Silver shoes | Ruby slippers |
  | The Witch of the West has one eye, an umbrella, and fears water and the dark | Green skin, broomstick, "I'll get you, my pretty" |
  | Oz, the Great and Terrible | "the Great and Powerful" |
  | Glinda is the Good Witch of the **South**; the Witch of the North has no name | Glinda as the Good Witch of the North |
  | The Tin Woodman | "the Tin Man" |
  | The Queen of the Field Mice saves the Lion from the poppies | Snow wakes them |
  | Winged Monkeys | "flying monkeys" |
  | The road of yellow brick | the song "Follow the Yellow Brick Road" |
  | Oz is real | "It was all a dream", Miss Gulch, Professor Marvel, the farmhands |
  | No songs | "Over the Rainbow", "If I Only Had a Brain", the Lollipop Guild, the Horse of a Different Color |

- **Do not use** (the test `testNoWordsFromOtherAdaptations` checks these words in all six data files): "ruby
  slipper", "ruby shoe", "ruby red", "rainbow", "great and powerful", "yellow brick road", "no place like home" (the
  book has a similar line, but the film made it famous), "munchkinland", "munchkin land", "flying monkey", "tin man",
  "elphaba", "galinda", "fiyero", "nessarose", "miss gulch", "professor marvel", "lollipop", "my pretty", "lions and
  tigers", "toto too", "kansas anymore", "if i only had", "different color", "dorothy gale", "green skin",
  "green-skinned", "green face", "has spoken", "garland", "metro-goldwyn", "mgm", "warner", "disney", "glinda, the
  good witch of the north", "glinda the good witch of the north", "defying gravity", "it was a dream", "it was only a
  dream", "just a dream". The game also does not mention rubies at all.
- **Short pieces of the book's text** in the game (all other text is new): the charm in the Golden Cap ("Ep-pe,
  pep-pe, kak-ke! Hil-lo, hol-lo, hel-lo! Ziz-zy, zuz-zy, zik!"), "Take me home to Aunt Em!", "Where in the world did
  you come from?", "bran-new brains", "Oz, the Great and Terrible" and "humbug".
- **Soft content** (D6, DD15): no character dies in the game.
- **The app earns money:** it shows real ads on Android and iOS (`gcadslib`). So the game is commercial use. A public
  domain book can be used commercially; the trademark search (Q2) covers the rest.
- **Disclaimer** (about pages and the last line of `oz.md`): the characters and places come from Baum's book, which is
  in the public domain; the game does not use the 1939 film, its songs or its pictures, or any later film, musical,
  show or illustrated edition; it is not made, approved or sponsored by any film, theatre or toy company.
- Sources: [The Wonderful Wizard of Oz (Project Gutenberg)](https://www.gutenberg.org/ebooks/55),
  [Warner Bros. Entertainment v. X One X Productions, 8th Cir. 2016](https://law.justia.com/cases/federal/appellate-courts/ca8/15-3728/15-3728-2016-11-01.html),
  [8th Cir. 2011 opinion](https://ecf.ca8.uscourts.gov/opndir/11/07/101743P.pdf).

---

## 5. Game design

The source of the design is `tools/oz_design.py` (map, objects, missions, walkthroughs) and `tools/oz_content.py`
(all texts). The tables below are copies. Make them again with
`python3 -B .artifacts/oz_game/tools/oz_design.py --md` if you change the model.

### 5.1 Story

The player is Dorothy. A cyclone carries her farmhouse from the grey Kansas prairie to the Country of the Munchkins.
The house comes down on the Wicked Witch of the East, and the Good Witch of the North gives Dorothy the silver shoes
and a protective kiss. Dorothy follows the road of yellow brick to the Emerald City to ask Oz, the Great and Terrible,
for a way home. On the way she meets the Scarecrow, the Tin Woodman and the Cowardly Lion.

- **Home to Aunt Em (ends the game; the book's ending).** Glinda, the Good Witch of the South, tells Dorothy the
  secret of the shoes. With Toto in her arms, she knocks her heels together three times and lands in Kansas.
- **Home in the Wizard's balloon (ends the game; the tale changed).** In the book Toto runs after a kitten and Dorothy
  misses the balloon. Here she holds Toto tight, patches the balloon with green silk, and floats home with the Wizard.
- **The Witch's power broken (ends the game; softer, D6).** The Witch tricks Dorothy out of one shoe; Dorothy throws
  the bucket of water, the Witch shrinks and blows away, and the Winkies are free.
- **The Winged Monkeys set free (ends the game).** Dorothy gives the Golden Cap to Glinda, who gives it to the King of
  the Monkeys.
- **Oil the Tin Woodman** with the oil-can from his cottage.
- **Carry the Lion out of the poppy field** on the field mice's truck.
- **The three wishes:** bran, pins and needles for brains; a silk heart; green lemonade for courage.
- **Unmask the Great and Terrible:** Toto knocks over the screen.
- **Stuff the Scarecrow** with new straw after the Winged Monkeys throw it away.
- **Mend the china cow's leg** with the leg and a pot of glue.

Places to visit with no mission: the Farmhouse, the Cyclone Cellar, the Grey Prairie, the cyclone, Boq's house, the
cornfield, the Great Forest, the Kalidahs' Ditch, the river, the Palace Hall, the Green Market, the Witch's Dungeon
and Tower Room, the Winged Monkeys' hill, the Fighting Trees, the China Wall, the Great Spider's forest and the
Quadling Country.

### 5.2 Map (43 places)

Exits are listed as in the design model; the CSV columns are S, N, W, E, SW, SE, NW, NE, Up, Down, In, Out.

| # | Place | Exits | Points | Dark (light) |
| :- | :--- | :--- | :- | :--- |
| 1 | in the Farmhouse | out 2, e 2, down 3, up 5 | 5 |  |
| 2 | in the Farmyard | in 1, w 1, n 4 | 5 |  |
| 3 | in the Cyclone Cellar | up 1 | 10 | dark (`lantern`) |
| 4 | on the Grey Prairie | s 2 | 5 |  |
| 5 | in the House in the Cyclone | down 6 | 15 |  |
| 6 | in the Munchkin Field | w 8, e 7 | 10 |  |
| 7 | in Boq's Blue House | w 6 | 10 |  |
| 8 | at the Crossroads | e 6, n 9, w 10 | 5 |  |
| 9 | in the Cornfield | s 8 | 10 |  |
| 10 | in the Tin Woodman's Clearing | e 8, n 11, w 12 | 10 |  |
| 11 | in the Woodman's Cottage | s 10 | 10 |  |
| 12 | in the Great Forest | e 10, w 13 | 10 |  |
| 13 | at the Kalidahs' Ditch | e 12, w 14 | 15 |  |
| 14 | on the Tree Bridge | e 13, w 15 | 10 |  |
| 15 | on the Bank of the River | e 14, in 16 | 5 |  |
| 16 | on the Raft in the River | out 15, w 17, n 16, s 16, nw 16, sw 16 | 10 |  |
| 17 | on the Stork's Bank | e 16, w 18 | 10 |  |
| 18 | in the Deadly Poppy Field | e 17, s 19, w 20 | 15 |  |
| 19 | in the Field Mice Meadow | n 18 | 10 |  |
| 20 | at the Gate of the Emerald City | e 18, n 21 (locked), s 36 | 10 |  |
| 21 | in the Green Street | s 20, n 22, e 26, w 27 | 10 |  |
| 22 | in the Palace Hall | s 21, e 23, n 24 | 10 |  |
| 23 | in Jellia Jamb's Sewing Room | w 22 | 10 |  |
| 24 | in the Throne Room | s 22, in 25 | 15 |  |
| 25 | behind the Screen | out 24 | 20 |  |
| 26 | in the Green Market | w 21 | 10 |  |
| 27 | in the Balloon Square | e 21, w 28 | 10 |  |
| 28 | on the Plain of the Winkies | e 27, w 29, s 33 | 5 |  |
| 29 | at the Gate of the Witch's Castle | e 28, in 30, n 35 | 10 |  |
| 30 | in the Witch's Kitchen | out 29, down 31, up 32 | 15 |  |
| 31 | in the Witch's Dungeon | up 30 | 15 | dark (`candle`) |
| 32 | in the Witch's Tower Room | down 30 | 20 | dark (`candle`) |
| 33 | in the Tinsmiths' Workshop | n 28, w 34 | 10 |  |
| 34 | under the Tall Tree | e 33 | 10 |  |
| 35 | on the Hill of the Winged Monkeys | s 29 | 15 |  |
| 36 | in the Forest of the Fighting Trees | n 20, s 37 | 10 |  |
| 37 | at the China Wall | n 36, s 38 | 10 |  |
| 38 | in the Dainty China Country | n 37, e 39, s 40 | 10 |  |
| 39 | in the China Mender's Shop | w 38 | 10 |  |
| 40 | in the Forest of the Great Spider | n 38, s 41 | 15 |  |
| 41 | on the Hill of the Hammer-Heads | n 40, s 42 (locked) | 15 |  |
| 42 | in the Country of the Quadlings | n 41, s 43 | 10 |  |
| 43 | in Glinda's Throne Room | n 42, up 2 (locked) | 20 |  |

Regions: Kansas (1-5); the Country of the Munchkins (6-12); the road to the Emerald City (13-19); the Emerald City
(20-27); the Country of the Winkies (28-35); the road to the South (36-43). `drafts/OZ_GUIDE.md` has the map by
region.

### 5.3 Objects (67)

Wt = weight (0 = cannot be taken). Pts drop = bonus for a drop in the drop place. Drop/open place = the drop
place, or the room that `open` makes reachable.

| # | Object name | Nickname | Loc | Wt | Pts drop | Drop/open place | Pts take | Status | Verbs |
| :- | :--- | :--- | :- | :- | :- | :- | :- | :--- | :--- |
| 1 | Uncle Henry's lantern | `lantern` | 1 | 1 | 0 | 0 | 5 | off | get,turn |
| 2 | the trap door to the cellar | `trapdoor` | 1 | 0 | 0 | 0 | 0 |  |  |
| 3 | Aunt Em | `auntem` | 2 | 0 | 0 | 0 | 0 |  | start |
| 4 | a creaking windmill | `windmill` | 2 | 0 | 0 | 0 | 0 |  |  |
| 5 | a note on the cellar wall | `note` | 3 | 0 | 0 | 0 | 0 |  | read |
| 6 | Uncle Henry | `henry` | 4 | 0 | 0 | 0 | 0 |  |  |
| 7 | a window full of clouds | `window` | 5 | 0 | 0 | 0 | 0 |  |  |
| 8 | the silver shoes | `shoes` | 6 | 1 | 0 | 2 | 25 |  | get,open |
| 9 | Toto, a little black dog | `toto` | 6 | 1 | 0 | 0 | 10 |  | get |
| 10 | the Good Witch of the North | `goodwitch` | 6 | 0 | 0 | 0 | 0 |  |  |
| 11 | three Munchkins in blue | `munchkins` | 6 | 0 | 0 | 0 | 0 |  |  |
| 12 | the farmhouse, standing in the field | `house` | 6 | 0 | 0 | 0 | 0 |  |  |
| 13 | Boq, a rich Munchkin | `boq` | 7 | 0 | 0 | 0 | 0 |  |  |
| 14 | a bag of bran, pins and needles | `bran` | 7 | 1 | 0 | 0 | 10 |  | get |
| 15 | a blue signpost | `signpost` | 8 | 0 | 0 | 0 | 0 |  | read |
| 16 | an empty pole | `pole` | 9 | 0 | 0 | 0 | 0 |  |  |
| 17 | a crowd of crows | `crows` | 9 | 0 | 0 | 0 | 0 |  |  |
| 18 | the Tin Woodman, rusted stiff | `woodman` | 10 | 0 | 0 | 0 | 0 |  | start |
| 19 | a half-chopped tree | `stump` | 10 | 0 | 0 | 0 | 0 |  |  |
| 20 | an oil-can | `oilcan` | 11 | 1 | 0 | 0 | 10 |  | get |
| 21 | dusty cobwebs | `cobwebs` | 11 | 0 | 0 | 0 | 0 |  |  |
| 22 | big paw prints | `pawprints` | 12 | 0 | 0 | 0 | 0 |  |  |
| 23 | two Kalidahs | `kalidahs` | 13 | 0 | 0 | 0 | 0 |  |  |
| 24 | a tree trunk across the gulf | `trunk` | 14 | 0 | 0 | 0 | 0 |  |  |
| 25 | a raft of logs | `raft` | 15 | 0 | 0 | 0 | 0 |  |  |
| 26 | a long pole stuck in the river | `riverpole` | 16 | 0 | 0 | 0 | 0 |  |  |
| 27 | the Stork | `stork` | 17 | 0 | 0 | 0 | 0 |  |  |
| 28 | scarlet poppies | `poppies` | 18 | 0 | 0 | 0 | 0 |  |  |
| 29 | the Cowardly Lion, fast asleep | `lion` | 18 | 0 | 0 | 0 | 0 |  | start |
| 30 | the Queen of the Field Mice | `queen` | 19 | 0 | 0 | 0 | 0 |  |  |
| 31 | a little truck on wooden wheels | `truck` | 19 | 2 | 0 | 0 | 10 |  | get |
| 32 | the Guardian of the Gates | `guardian` | 20 | 0 | 0 | 0 | 0 |  |  |
| 33 | a pair of green spectacles | `spectacles` | 20 | 1 | 0 | 21 | 10 |  | get,open |
| 34 | the great gate of the city | `gate` | 20 | 0 | 0 | 0 | 0 |  |  |
| 35 | a little green emerald | `emerald` | 21 | 1 | 50 | 1 | 10 |  | get |
| 36 | the Soldier with the Green Whiskers | `soldier` | 22 | 0 | 0 | 0 | 0 |  |  |
| 37 | Jellia Jamb, a pretty green maid | `jellia` | 23 | 0 | 0 | 0 | 0 |  |  |
| 38 | a silk heart | `heart` | 23 | 1 | 0 | 0 | 10 |  | get |
| 39 | a pot of glue | `glue` | 23 | 1 | 0 | 0 | 5 |  | get |
| 40 | an enormous Head on the throne | `head` | 24 | 0 | 0 | 0 | 0 |  | start |
| 41 | a little old man with a bald head | `wizard` | 25 | 0 | 0 | 0 | 0 |  | start |
| 42 | a tall folding screen | `screen` | 25 | 0 | 0 | 0 | 0 |  |  |
| 43 | a roll of green silk | `silk` | 26 | 1 | 0 | 0 | 10 |  | get |
| 44 | a bottle of green lemonade | `lemonade` | 26 | 1 | 0 | 0 | 10 |  | get |
| 45 | the Wizard's balloon | `balloon` | 27 | 0 | 0 | 0 | 0 |  | start |
| 46 | a bundle of clean straw | `straw` | 28 | 1 | 0 | 0 | 10 |  | get |
| 47 | the Winkies | `winkies` | 28 | 0 | 0 | 0 | 0 |  |  |
| 48 | a bucket of water | `bucket` | 29 | 2 | 0 | 0 | 10 |  | get |
| 49 | the Wicked Witch of the West | `witch` | 30 | 0 | 0 | 0 | 0 |  | start |
| 50 | a heavy chain | `chain` | 31 | 0 | 0 | 0 | 0 |  |  |
| 51 | the Golden Cap | `cap` | 32 | 1 | 0 | 42 | 20 |  | get,read,open |
| 52 | the Witch's umbrella | `umbrella` | 32 | 0 | 0 | 0 | 0 |  |  |
| 53 | the tinsmiths | `tinsmiths` | 33 | 0 | 0 | 0 | 0 |  |  |
| 54 | a Winkie candle | `candle` | 33 | 1 | 0 | 0 | 5 | off | get,turn |
| 55 | a golden bracelet | `bracelet` | 33 | 1 | 50 | 1 | 10 |  | get |
| 56 | the Scarecrow, as flat as a sack | `scarecrow` | 34 | 0 | 0 | 0 | 0 |  | start |
| 57 | a tall tree | `tree` | 34 | 0 | 0 | 0 | 0 |  |  |
| 58 | the King of the Winged Monkeys | `king` | 35 | 0 | 0 | 0 | 0 |  |  |
| 59 | trees with long, whipping branches | `branches` | 36 | 0 | 0 | 0 | 0 |  |  |
| 60 | a high white wall of china | `wall` | 37 | 0 | 0 | 0 | 0 |  |  |
| 61 | a china princess | `princess` | 38 | 0 | 0 | 0 | 0 |  |  |
| 62 | a little china leg | `leg` | 38 | 1 | 0 | 0 | 10 |  | get |
| 63 | a china milkmaid and her cow | `milkmaid` | 39 | 0 | 0 | 0 | 0 |  | start |
| 64 | the beasts of the forest | `beasts` | 40 | 0 | 0 | 0 | 0 |  |  |
| 65 | the Hammer-Heads | `hammerheads` | 41 | 0 | 0 | 0 | 0 |  |  |
| 66 | a steep, stony path | `path` | 41 | 0 | 0 | 0 | 0 |  |  |
| 67 | Glinda the Good | `glinda` | 43 | 0 | 0 | 0 | 0 |  | start |

Readable objects: the note (5), the signpost (15) and the Golden Cap (51).

### 5.4 Missions (10)

| # | Mission | Ends game | Points (owner / other) | Room | Command | Items |
| :- | :--- | :- | :--- | :- | :--- | :--- |
| 1 | go home to Aunt Em | Yes | 450 / 80 | 2 | `start auntem` | toto (9), shoes (8) |
| 2 | fly home in the Wizard's balloon | Yes | 400 / 70 | 27 | `start balloon` | toto (9), silk (43) |
| 3 | break the power of the Wicked Witch of the West | Yes | 400 / 70 | 30 | `start witch` | bucket (48), shoes (8) |
| 4 | free the Winged Monkeys | Yes | 400 / 70 | 43 | `start glinda` | cap (51) |
| 5 | oil the Tin Woodman | No | 100 / 20 | 10 | `start woodman` | oilcan (20) |
| 6 | carry the Lion out of the poppy field | No | 150 / 30 | 18 | `start lion` | truck (31) |
| 7 | bring the Wizard what he needs for the three wishes | No | 150 / 30 | 25 | `start wizard` | bran (14), heart (38), lemonade (44) |
| 8 | find out who the Great and Terrible really is | No | 100 / 20 | 24 | `start head` | toto (9) |
| 9 | stuff the Scarecrow with new straw | No | 100 / 20 | 34 | `start scarecrow` | straw (46) |
| 10 | mend the china cow's leg | No | 150 / 30 | 39 | `start milkmaid` | leg (62), glue (39) |

### 5.5 Shut ways

| From | To | Opened by | Command in help | Message when shut (the tests check the first one) |
| :- | :- | :--- | :--- | :--- |
| 20 the Gate of the Emerald City (n) | 21 | spectacles (33) | `open gate` | "You can't go that way. The great gate of the city is shut. The Guardian of the Gates says that nobody goes in without green spectacles, because the glory of the Emerald City would blind them. Take a pair of spectacles, type open gate, then go north." |
| 41 the Hill of the Hammer-Heads (s) | 42 | the Golden Cap (51) | `open path` | "You can't go that way. The Hammer-Heads stretch out their necks and knock you back down the hill. … Carry the thing that calls them, then type open path." |
| 43 Glinda's Throne Room (up) | 2 (Kansas) | the silver shoes (8) | `open shoes` | "You can't go that way. Glinda smiles. 'The silver shoes can carry you anywhere in the world in three steps,' … 'Carry the shoes, type open shoes, knock your heels together three times, and go up.'" |

### 5.6 Dark places

| Places | Light | Where the light is | Command |
| :--- | :--- | :--- | :--- |
| 3 (the Cyclone Cellar) | Uncle Henry's lantern (1) | the Farmhouse (1) | `turn lantern` |
| 31, 32 (the Witch's Dungeon and Tower Room) | a Winkie candle (54) | the Tinsmiths' Workshop (33) | `turn candle`, once |

### 5.7 Bonus drops (+50 saved points each)

- The little green emerald (35, from the Green Street) dropped in the Farmhouse (1).
- The golden bracelet (55, from the Tinsmiths' Workshop) dropped in the Farmhouse (1).

Both need the way home (`open shoes`), so they are long routes.

### 5.8 Walkthroughs

All walkthroughs start in the Munchkin Field (6). The tests first walk there from the random start place:

| Start | Route to the Munchkin Field |
| :- | :--- |
| 1 | up, down |
| 6 | (none) |
| 7 | w |
| 8 | e |

| # | Commands |
| :- | :--- |
| 1 | get toto, get shoes, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, s, get candle, n, w, in, up, turn candle, get cap, down, out, e, e, e, s, s, s, s, s, s, open path, s, s, open shoes, up, start auntem |
| 2 | get toto, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, e, get silk, w, w, start balloon |
| 3 | get shoes, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, w, get bucket, in, start witch |
| 4 | w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, s, get candle, n, w, in, up, turn candle, get cap, down, out, e, e, e, s, s, s, s, s, s, open path, s, s, start glinda |
| 5 | w, w, n, get oilcan, s, start woodman |
| 6 | w, w, w, w, w, w, in, w, w, s, get truck, n, start lion |
| 7 | e, get bran, w, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, n, e, get heart, w, s, e, get lemonade, w, n, n, in, start wizard |
| 8 | get toto, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, n, n, start head |
| 9 | w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, get straw, s, w, start scarecrow |
| 10 | w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, n, e, get glue, w, s, s, s, s, s, get leg, e, start milkmaid |
| Bonus: emerald bonus | get shoes, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, get emerald, w, w, s, get candle, n, w, in, up, turn candle, get cap, down, out, e, e, e, s, s, s, s, s, s, open path, s, s, open shoes, up, in, drop emerald |
| Bonus: bracelet bonus | get shoes, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, s, get candle, get bracelet, n, w, in, up, turn candle, get cap, down, out, e, e, e, s, s, s, s, s, s, open path, s, s, open shoes, up, in, drop bracelet |

---

## 6. Files to add and change

### 6.1 New data files

Copy the six data drafts (see Attachments) to `../shared/common/src/commonMain/composeResources/files`. Main values:

- `oz.csv`: Title `The Wonderful Wizard of Oz`, places file `ozplaces`, objects file `ozobjects`, goals file
  `ozgoals`, maximum objects `5`, savefile `oz`, helpfile `oz.md`, start places `"1,6,7,8"`.
- `oz.json`: a copy of `nutcracker.json` with the Oz names, `menuTitle` "OZ", the description, the greeting and
  `startPlaces` [1, 6, 7, 8].
- `oz.md`: the structure of `nutcracker.md`: story, tips (the cyclone, `turn lantern` / `turn candle`, `open gate`,
  `open path`, the raft, the two ways home, an example `start woodman`), the world, commands, multi-player and the
  disclaimer as the last line.

### 6.2 Code wiring (5 files)

`drafts/wiring.patch` has all these changes. From the repository root run
`git apply --check .artifacts/oz_game/drafts/wiring.patch`, then `git apply .artifacts/oz_game/drafts/wiring.patch`
(without `--index`, so nothing is staged). If the check fails, make the changes by hand. Every new line goes after the
matching Nutcracker line:

1. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt`
   - In `installFiles()`, after the `// nutcracker` block (lines 83-89; line 90 is the empty line before
     `} catch` on line 91), add a `// oz` block that calls `installFile` for
     `oz.json`, `oz.csv`, `ozgoals.csv`, `ozobjects.csv`, `ozplaces.csv` and `oz.md`.
   - In `getGenreForNickname`, after the Nutcracker line (line 106 before the `installFiles()` edit, line 114 after),
     add `"oz", "ozsingle" -> GameGenre.ADVENTURE`.
   - At the end of the file (after `defaultNutcrackerGameSingle`), add `defaultOzGame` and `defaultOzGameSingle`:

```kotlin
val defaultOzGame = Game(
    gameName = "oz",
    nickName = "oz",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "oz",
    title = "The Wonderful Wizard of Oz\nMulti Player",
    menuTitle = "OZ",
    greeting = "Hold on to Toto! The cyclone is coming!",
    description = "From L. Frank Baum's book of 1900: a cyclone carries Dorothy and Toto to the Land of Oz. Follow the road of yellow brick with the Scarecrow, the Tin Woodman and the Cowardly Lion, meet the great Wizard, and find a way home to Kansas.",
    version = "1.0",
    about = "The Wonderful Wizard of Oz\nFrom the 1900 book by L. Frank Baum.\nCreated in 2026.\n",
    startPlaces = listOf(1, 6, 7, 8),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("oz.csv"),
    placesFile = DownloadableFile("ozplaces.csv"),
    objectsFile = DownloadableFile("ozobjects.csv"),
    goalsFile = DownloadableFile("ozgoals.csv"),
    helpFile = DownloadableFile("oz.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)
```

   `defaultOzGameSingle` is the same, but: `gameName`, `nickName` and `saveFilePrefix` = `"ozsingle"`,
   `multiPlayer = false`, no `gameType` line, `title = "The Wonderful Wizard of Oz\nSingle Player"`.

2. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`, in `sendCommand`'s `about` `when`
   (line 488), after the Nutcracker line:
   `"oz", "ozsingle" -> "The Wonderful Wizard of Oz\nVersion 1.0\nFrom the 1900 book by L. Frank Baum."`
3. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/models/DefaultGameList.kt`, after
   `defaultNutcrackerGameSingle,`: `com.funhouse.feature.funhouseenginekotlin.utils.defaultOzGame,` and
   `com.funhouse.feature.funhouseenginekotlin.utils.defaultOzGameSingle,`
4. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`,
   `isThreadBasedGame` (line 686): at the end of the engine-games condition (after `"nutcrackersingle"`), add
   `|| game.nickName == "oz" || game.nickName == "ozsingle"`.
5. `../composeApp/src/wasmJsMain/kotlin/main.kt`, in `fileNames`, after the Nutcracker files (line 64):
   `"oz.csv", "ozplaces.csv", "ozobjects.csv", "ozgoals.csv",` and `"oz.json", "oz.md",`

### 6.3 Icon

The file is `../shared/common/src/commonMain/composeResources/drawable/wizard_of_oz_tin_man.png` (Q1, D9). Resource
name `wizard_of_oz_tin_man`. Do not move, rename or change it.

1. Check the file: `python3 -c "from PIL import Image; im = Image.open('shared/common/src/commonMain/composeResources/drawable/wizard_of_oz_tin_man.png'); print(im.mode, im.size)"`
   prints `P (1024, 1024)`, and the file is about 114 KB. So skip step 2.
2. Only for a bigger file: make it smaller with 256 colours, as in §6.3 step 2 of the Nutcracker plan. Keep any
   backup **outside** the repository.
3. In `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/utils/GameImageMapper.kt`:
   - After `import com.funhouse.shared.common.generated.resources.nutcracker_soldier` (line 37), add
     `import com.funhouse.shared.common.generated.resources.wizard_of_oz_tin_man`.
   - After `"nutcracker", "nutcrackersingle" -> Res.drawable.nutcracker_soldier` (line 79 before adding the import,
     line 80 after), add `"oz", "ozsingle" -> Res.drawable.wizard_of_oz_tin_man`.
4. `tools/oz_guide.py` and `drafts/OZ_GUIDE.md` already name the icon (Rev 2). Nothing to do.
5. Leave `../unused_drawables` alone.

### 6.4 Tests

Copy `drafts/OzGameTest.kt` to
`../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/OzGameTest.kt`. §8 lists what it
checks.

### 6.5 Docs

Line numbers are verified at commit `a49fc5d` (the same target files as at `9a9bb31`). Check them again before you edit.

| File | Change |
| :--- | :--- |
| `../feature/funhouse-engine-kotlin/OZ_GUIDE.md` | New. Copy `drafts/OZ_GUIDE.md`. |
| `../.agents/AGENTS.md` (`- **FunHouse Engine**:` bullet, line 27 at baseline / after 6.5; line 29 while the 0.4 `Active plan:` block is present) | "…*Winnie's Hunny*, and *Nutcracker and the Mouse King*." → "…*Winnie's Hunny*, *Nutcracker and the Mouse King*, and *The Wonderful Wizard of Oz*." |
| `../.agents/AGENTS.md` | Phase 0 (step 0.4): after line 3 (`See .docs/HOW_IT_WORKS.md …`), add an empty line and the line `Active plan: .agents/OZ_GAME_PLAN.md (new game The Wonderful Wizard of Oz). It is a living document: read its status header, changelog and bug tracker before you continue the work, and update them as you go.` Phase 6 (step 6.5): remove both lines again. |
| `../.agents/TODO.txt` | Keep every line of the owner (14 lines at `a49fc5d`). At the end, add `[x] The Wonderful Wizard of Oz game (plan: .agents/OZ_GAME_PLAN.md)`. |
| `../.agents/GAME_IDEAS.md` | Lines 3-4: change `Written 2026-12-15.` to `Written 2026-12-15; updated 2026-12-16.`, and change ``*Winnie's Hunny* and *Nutcracker and the Mouse King* (plan: `.artifacts/NUTCRACKER_GAME_PLAN.md`).`` to ``*Winnie's Hunny*, *Nutcracker and the Mouse King* (plan: `.artifacts/NUTCRACKER_GAME_PLAN.md`) and *The Wonderful Wizard of Oz* (plan: `.agents/OZ_GAME_PLAN.md`).``. Lines 8-9 (wrapped after `Winnie and`): change `as the Winnie and` / `Nutcracker plans did (§4 of each).` to `as the Winnie, Nutcracker and Oz plans did (§4 of each).`. Lines 11-13 (wrapped across 3 lines after `write a living` and `tools in`): change ``write a living plan in `.artifacts/` (copy the structure of `.artifacts/NUTCRACKER_GAME_PLAN.md` and the tools in `.artifacts/nutcracker_game/tools/`).`` to ``write a living plan in `.agents/` and put its attachments in `.artifacts/<game>_game/` (copy the structure of `.agents/OZ_GAME_PLAN.md` and the tools in `.artifacts/oz_game/tools/`).``. Line 23: change `**The Wonderful Wizard of Oz**` to ``**The Wonderful Wizard of Oz** *(built, `.agents/OZ_GAME_PLAN.md`)*``. Lines 48-52: change `## Top three picks` to `## Top next picks`, remove line 51 (`2. **The Wonderful Wizard of Oz**: …`), and renumber `3. **A Christmas Carol**: …` to `2. **A Christmas Carol**: …`. |
| `../.docs/HOW_IT_WORKS.md` line 4 | Add "; updated <date> (The Wonderful Wizard of Oz game)" to the date note (after "(Nutcracker and the Mouse King game)"). |
| `../.docs/HOW_IT_WORKS.md` lines 16-17 | Plain unbolded text: "43 game entries (`DefaultGameList.kt`, 42 on iOS)" → "45 game entries (`DefaultGameList.kt`, 44 on iOS)". "nine text adventures that several players can play together" → "ten text adventures that several players can play together". Count again before you write it. |
| `../.docs/HOW_IT_WORKS.md` line 60 | "…Winnie's Hunny, Nutcracker" → "…Winnie's Hunny, Nutcracker, Oz" |
| `../.docs/HOW_IT_WORKS.md` line 114 | Plain unbolded text: "(132 files)" → "(138 files)" (+6). Count again: `python3 -B -c "import os; print(sum(not f.startswith('.') for f in os.listdir('shared/common/src/commonMain/composeResources/files')))"`. |
| `../.docs/HOW_IT_WORKS.md` line 139 | "…Robin Hood, Winnie's Hunny and Nutcracker and the Mouse King in" → "…Robin Hood, Winnie's Hunny, Nutcracker and the Mouse King and The Wonderful Wizard of Oz in" |
| `../README.md` line 31 | After `  * *Nutcracker and the Mouse King*` add `  * *The Wonderful Wizard of Oz*`. |
| `about_en.md` … `about_pt.md` (`../shared/common/src/commonMain/composeResources/files`) | Line 22: change "Winnie's Hunny & Nutcracker and the Mouse King" to "Winnie's Hunny, Nutcracker and the Mouse King & The Wonderful Wizard of Oz" in all 6 files (keep each language's own words around the list). After the Nutcracker block (lines 55-57, before Lost Island), add the Oz block below. |

Oz blocks for the about pages (keep the empty line before and after; the book title stays in English):

- en:
  ```
  * **The Wonderful Wizard of Oz**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Dorothy, Toto and the other characters come from the book "The Wonderful Wizard of Oz" (1900) by L. Frank Baum, which is in the public domain. The game does not use the 1939 film, its songs or its pictures, or any later film, musical or show. This game is not made, approved or sponsored by any film, theatre or toy company.*
  ```
- de (heading like `**Das Spiel "Nutcracker and the Mouse King"**`):
  ```
  * **Das Spiel "The Wonderful Wizard of Oz"**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Dorothy, Toto und die anderen Figuren stammen aus dem Buch "The Wonderful Wizard of Oz" (1900) von L. Frank Baum, das gemeinfrei ist. Das Spiel verwendet weder den Film von 1939 noch dessen Lieder oder Bilder noch einen späteren Film, ein Musical oder eine Show. Dieses Spiel wurde von keiner Film-, Theater- oder Spielzeugfirma hergestellt, genehmigt oder gesponsert.*
  ```
- es:
  ```
  * **The Wonderful Wizard of Oz**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Dorothy, Toto y los demás personajes provienen del libro "The Wonderful Wizard of Oz" (1900) de L. Frank Baum, que es de dominio público. El juego no usa la película de 1939, sus canciones ni sus imágenes, ni ninguna película, musical o espectáculo posterior. Este juego no ha sido creado, aprobado ni patrocinado por ninguna compañía de cine, teatro o juguetes.*
  ```
- fr:
  ```
  * **The Wonderful Wizard of Oz**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Dorothy, Toto et les autres personnages viennent du livre "The Wonderful Wizard of Oz" (1900) de L. Frank Baum, qui est dans le domaine public. Le jeu n'utilise ni le film de 1939, ni ses chansons, ni ses images, ni aucun film, comédie musicale ou spectacle plus récent. Ce jeu n'est ni créé, ni approuvé, ni parrainé par une compagnie de cinéma, de théâtre ou de jouets.*
  ```
- it:
  ```
  * **The Wonderful Wizard of Oz**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Dorothy, Toto e gli altri personaggi provengono dal libro "The Wonderful Wizard of Oz" (1900) di L. Frank Baum, che è di pubblico dominio. Il gioco non usa il film del 1939, le sue canzoni o le sue immagini, né alcun film, musical o spettacolo successivo. Questo gioco non è stato creato, approvato o sponsorizzato da alcuna compagnia di cinema, teatro o giocattoli.*
  ```
- pt:
  ```
  * **The Wonderful Wizard of Oz**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Dorothy, Toto e os outros personagens vêm do livro "The Wonderful Wizard of Oz" (1900) de L. Frank Baum, que está em domínio público. O jogo não usa o filme de 1939, as suas canções ou as suas imagens, nem nenhum filme, musical ou espetáculo posterior. Este jogo não foi criado, aprovado nem patrocinado por nenhuma companhia de cinema, teatro ou brinquedos.*
  ```

Do not change `FUNHOUSEENGINE.md` (old, out of date) or `dictionary.txt`.

---

## 7. Phases

### Phase 0: Baseline
- [x] 0.1 `git status --short`. At `a49fc5d` (or a later commit that touches only this plan and
      `oz_game`), `OZ_GAME_PLAN.md`, `.artifacts/oz_game/`, `wizard_of_oz_tin_man.png` and
      `multiplayer.png` (drawable), the three `unused_drawables/wizard_of_oz_*.png`, the three
      `unused_drawables/multiplayer_icon_option_*.png` and `../store/description_google.txt` are already committed. Do not change
  them. Record any uncommitted or untracked owner files and **preserve** them: never revert or delete them. Then
  check for code changes since `9a9bb31` (the code base of verification run 1, §8):
      `git diff --stat 9a9bb31 HEAD -- . ':(exclude).artifacts' ':(exclude).agents' ':(exclude)shared/common/src/commonMain/composeResources/drawable' ':(exclude)unused_drawables' ':(exclude)store/description.txt'`.
  At `a49fc5d` (and after any plan/artifact-only commit) it prints one file only:
      `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/common/NavigationButtons.kt` (the owner's new
  **Multip** icon, `b34adf3`). That file is not in §6, and Re-checks 3 and 4 (§8) passed with it. If the command
  lists any other file, and that file is in §6.2, §6.3 or §6.5, run `git apply --check` (§6.2) and check the line
  numbers and counts of §6.3 and §6.5 again before Phase 1.
- [x] 0.2 `python3 -B .artifacts/oz_game/tools/oz_design.py` prints
      `OK: 43 places, 67 objects, 10 goals; all routes and walkthroughs pass`.
      `python3 -B .artifacts/oz_game/tools/oz_content.py` prints `OK: … (6272 words)`, and
      `python3 -B .artifacts/oz_game/tools/oz_guide.py` prints `OK: wrote …/OZ_GUIDE.md`. The tools may not change
      the drafts (compare `md5 -q .artifacts/oz_game/drafts/*` before and after). Make sure `tools/__pycache__` does
      not exist.
- [x] 0.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`. Verify
      `11 classes, 122 tests, 0 failures` from the JUnit XML files:
      `python3 -B -c "import glob,xml.etree.ElementTree as ET; xs=sorted(glob.glob('feature/funhouse-engine-kotlin/build/test-results/desktopTest/TEST-*.xml')); rs=[ET.parse(x).getroot().attrib for x in xs]; print(len(xs),'classes,',sum(int(r['tests']) for r in rs),'tests,',sum(int(r['failures'])+int(r['errors']) for r in rs),'failures')"`.
      Restore the `.sav.json` files (§3, fact 14). Do not run `:composeApp:desktopTest` (an unrelated old failure in
      `DesktopUpdaterTest`, see the Nutcracker plan, 0.3).
- [x] 0.4 Add the Active plan line to `../.agents/AGENTS.md` (§6.5).

### Phase 1: Data files
- [x] 1.1 Copy the six data drafts to `../shared/common/src/commonMain/composeResources/files` (§6.1):
      `cp .artifacts/oz_game/drafts/oz*.csv .artifacts/oz_game/drafts/oz.json .artifacts/oz_game/drafts/oz.md shared/common/src/commonMain/composeResources/files/`
- [x] 1.2 `grep -c '%' shared/common/src/commonMain/composeResources/files/oz*` prints 0 for every file.

### Phase 2: Code wiring
- [x] 2.1 Apply `drafts/wiring.patch`
      (`git apply --check .artifacts/oz_game/drafts/wiring.patch && git apply .artifacts/oz_game/drafts/wiring.patch`),
      or make the 5 changes of §6.2 by hand.
- [x] 2.2 `git diff --stat` shows the 5 code files, plus the Phase 0.4 `../.agents/AGENTS.md` line, this plan
  (`OZ_GAME_PLAN.md`, because of the ticked boxes) and any baseline edits recorded in 0.1.

### Phase 3: Tests
- [x] 3.1 `cp .artifacts/oz_game/drafts/OzGameTest.kt feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/OzGameTest.kt`
- [x] 3.2 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --tests "com.funhouse.funhouse_engine.OzGameTest" --console=plain`:
      `1 classes, 18 tests, 0 failures` (XML check of 0.3).
- [x] 3.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`:
      `12 classes, 140 tests, 0 failures` (XML check of 0.3).
- [x] 3.4 Restore the `.sav.json` files.

### Phase 4: Icon
- [x] 4.0 Owner: the icon is `wizard_of_oz_tin_man.png` in the drawable folder (Q1, D9, 2026-12-16). Leave
      `../unused_drawables` alone.
- [x] 4.1 Check the file (§6.3, step 1). No size reduction is needed.
- [x] 4.2 Map it in `GameImageMapper.kt` (§6.3, step 3).
- [x] 4.3 `./gradlew :composeApp:compileKotlinDesktop` passes.

### Phase 5: Docs
- [x] 5.1 `cp .artifacts/oz_game/drafts/OZ_GUIDE.md feature/funhouse-engine-kotlin/OZ_GUIDE.md`
- [x] 5.2 `../.agents/AGENTS.md` (`- **FunHouse Engine**:` bullet — line 29 while the 0.4 `Active plan:` block is present; line 27 after 6.5).
- [x] 5.3 `../.docs/HOW_IT_WORKS.md` (lines 4, 16-17, 60, 114, 139). Count the games and `composeResources/files` again.
- [x] 5.4 `../README.md`.
- [x] 5.5 The six `about_*.md` files (line 22 and the Oz block).
- [x] 5.6 `../.agents/TODO.txt` (keep every owner line; add the Oz line).
- [x] 5.7 `../.agents/GAME_IDEAS.md` (§6.5: built-games line, §4 plans line, `.agents/` plan location, and Oz marked built).
- [x] 5.8 `git grep -n "Nutcracker" -- '*.md' '*.txt'`: every doc line that lists the engine games also lists the Oz
  game (short name `Oz` on `../.docs/HOW_IT_WORKS.md` line 60, and `- OZ (Can be multiplayer)` already on line 23 of
      `../store/description_google.txt`; full title elsewhere — except the Nutcracker guide, `nutcracker.md`, `dictionary.txt`,
  the Nutcracker about blocks, the seasonal-partner notes in `.agents/GAME_IDEAS.md`, `.agents/TODO.txt` line 14,
  this plan and the plans in `.artifacts/`).

### Phase 6: Desktop verification (agent)
- [x] 6.1 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`: `12 classes, 140 tests, 0 failures`.
      Restore the `.sav.json` files.
- [x] 6.2 `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` passes.
- [x] 6.3 `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` passes (Apple Silicon Mac).
- [ ] 6.4 Play on desktop. This step needs a tool that can take screenshots and click and type in a window. Start the
      app in the background with `./gradlew :composeApp:run` (window title "FunHouse"). **If you have no such tool,
      do not guess the results:** move these checks to the owner as step 7.7, write this in the status header and in
      §11, and continue with 6.5. Check:
      - "OZ" shows once in the **Advent** category (single player) and once in the **Multip** category (multi player),
        each with the `wizard_of_oz_tin_man` icon. The label "OZ" fits under the icon. (Cards are sorted alphabetically
        by `title`, `"The Wonderful Wizard of Oz…"`, so `"OZ"` appears near the bottom under **T** rather than **O**.)
        Note: since `b34adf3` the **Multip** navigation button shows a picture (`Res.drawable.multiplayer`), not the
        Material people icon. Make sure that the picture shows on the button.
      - Single player: (enter a player handle first if asked) `"Welcome to The Wonderful Wizard of Oz!"`, the `oz.csv`
        description, `"Your goal is to …"`, `"Would you like instructions?"`, and (after `no`) `"You are …"` show.
      - `help` shows `Available commands:`. The in-game **Help** button renders `oz.md` (its back arrow resumes the
        game). `about` shows `"The Wonderful Wizard of Oz / Version 1.0 / From the 1900 book by L. Frank Baum."`.
      - Walk to the Munchkin Field (§5.8) and play walkthrough 5 and walkthrough 6. `score` goes up.
      - At the Gate of the Emerald City, try `n` without the spectacles: the shut-way message shows.
      - On the raft: `n`, `s`, `northwest` stay on the raft, `w` goes to the Stork's Bank.
      - The in-game **About** button shows the icon, `"The Wonderful Wizard of Oz / From the 1900 book by L. Frank Baum. / Created in 2026."`
        and `funhouselicense.txt` (its back arrow resumes the game).
      - **Info** shows the Oz credit in English. Check the other languages as text:
        `grep -c "The Wonderful Wizard of Oz" shared/common/src/commonMain/composeResources/files/about_*.md` prints 2
        or more for each of the 6 files.
      - Multi player: **Host a new game** starts with `"Welcome to The Wonderful Wizard of Oz!"` and shows the
        `Hosting · <ip>:8082 · 1 player` subtitle.
      - Close the window, then restore the `.sav.json` files.
- [x] 6.5 Remove the `Active plan:` line from `../.agents/AGENTS.md` (§6.5). Restore the `.sav.json` files.
      `git status --short` shows only the modified and added app/doc files of §6, this plan
  (`M .agents/OZ_GAME_PLAN.md`), and any baseline owner files recorded in 0.1. (`wizard_of_oz_tin_man.png`,
      `unused_drawables/wizard_of_oz_*.png`, `../store/description_google.txt` and `.artifacts/oz_game/` are already committed in
      `c726ef2`, and `multiplayer.png` and `unused_drawables/multiplayer_icon_option_*.png` in `643e334`, so they do not
  appear unless changed; keep `drafts/` per D10.) Nothing is staged
  (`git diff --cached --name-only` is empty).
- [x] 6.6 Update the status header and §11. Tell the owner what is ready to review.

### Phase 7: Owner steps
- [x] 7.1 Owner: answer Q1 (icon). Done 2026-12-16: `wizard_of_oz_tin_man.png` (D9, committed in `c726ef2`).
- [ ] 7.2 Owner: web tests (`./devserver`, then play OZ in the browser).
- [ ] 7.3 Owner: read the texts (`oz*.csv` and `oz.md`; before Phase 1, the same files in `drafts/`).
- [ ] 7.4 Owner: trademark search (Q2, D8).
- [ ] 7.5 Owner: review the diff, bump the version (`../gradle/libs.versions.toml`, `iosApp/project.yml`, and
      `.docs/published_versions.md` when publishing), commit.
- [ ] 7.6 Owner: on the iPhone, open the game once and check that the label "OZ" and the icon look right.
- [ ] 7.7 Owner: only if the agent could not do 6.4. Do the checks of 6.4.

---

## 8. Test plan

`OzGameTest.kt` (desktop, `kotlin.test`, uses `defaultOzGameSingle` and `engine.start("ozsingle", isMultiplayer = false)`):

| Test | Checks |
| :--- | :--- |
| `testOzDataFilesAreConsistent` | 43 places, 67 objects, 10 goals; title "The Wonderful Wizard of Oz"; start places [1, 6, 7, 8]; numbers 1..N; every exit goes to a real place; three dark places, each with a get,turn light and a dark text; three shut ways, each with a message and an object that opens it; nicknames are unique and not parser words; `gate`, `spectacles`, `path`, `cap`, `shoes`, `lantern` and `candle` exist; one mission per room, `start` only, on a startable object in that room, with items that can be carried; four finish missions; no `%` in any text. |
| `testNoWordsFromOtherAdaptations` | None of the §4 words is in the six data files. |
| `testMission…` (10 tests) | Each walkthrough of §5.8. The test starts the game, reads the random start place, walks to the Munchkin Field, then sends the commands. It checks: no parser error, one "Ok. You got it." per `get`, and the mission text (owner or non-owner) shows. |
| `testShutWayDarkPlaceMissingItemsAndAbout` | `start woodman` without the oil-can shows the hint; `n` at the city gate shows the shut-way message; `open gate` with nothing carried shows "You are not ready for this action."; the Witch's Dungeon with no light shows the dark text; `about` shows "The Wonderful Wizard of Oz\nVersion 1.0". |
| `testBalloonWithoutTotoGivesAHint` | The silk alone at the balloon gives the hint about the little dog, and the game does not end. |
| `testRaftGoesRound` | Five arrivals print "You are on the Raft in the River" (also `northwest` and `go southwest`); `w` arrives at the Stork's Bank; no "on the on ". |
| `testReadTheSignpostAndTheGoldenCap` | `read signpost` and `read cap` print their texts. |
| `testEmeraldGivesSavedPoints` | Bonus drop 1 adds 50 saved points. |
| `testBraceletGivesSavedPoints` | Bonus drop 2 adds 50 saved points. |

Not covered by a test (random start place): the Cyclone Cellar and its note, and the cyclone from a Kansas start.
The design simulator checks the route `up, down` from start 1, and step 6.4 can check the cellar by hand.

Verification run 1 on 2026-12-16 (throwaway worktree at `9a9bb31` in the session scratchpad, with the five code
changes of §6.2, the six data drafts and `OzGameTest.kt`; no icon, no docs):
- `oz_design.py` prints `OK: 43 places, 67 objects, 10 goals; all routes and walkthroughs pass`. `oz_content.py`
  prints `OK: … (6264 words)`. No `%` and no §4 word in the six data drafts. Running the three tools again does not
  change any draft (MD5).
- Oz tests: 18/18. All engine tests: 140/140 in 12 classes (122 in 11 before). The tests changed the two `.sav.json`
  files (§3, fact 14); they were restored.
- `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` and
  `:composeApp:linkDebugFrameworkIosSimulatorArm64` pass (1 min 51 s, Apple Silicon; only old `expect`/`actual`
  warnings).
- `git apply --check .artifacts/oz_game/drafts/wiring.patch` passes on the live tree at `9a9bb31`.
- Not verified: 6.4 (interactive desktop play), the icon (Q1) and the docs of Phase 5. The worktree was removed.

Re-check 2 on 2026-12-16 (live tree at `f0d1d49`):
- After `9a9bb31`, only `c726ef2` (this plan, `oz_game`, `wizard_of_oz_tin_man.png`,
  `unused_drawables/wizard_of_oz_*.png`, `../store/description_google.txt`) and `f0d1d49` (moved this plan to `.agents/`) landed.
  The Phase 0.1 code-drift `git diff --stat` command prints nothing.
- `git apply --check .artifacts/oz_game/drafts/wiring.patch` passes on `f0d1d49`.
- `oz_design.py`, `oz_content.py` (`6264 words`) and `oz_guide.py` print `OK`, leave no `tools/__pycache__`, and match
  all `drafts/*` MD5 hashes.
- `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain` passes (`11 classes, 122 tests, 0 failures`
  in `build/test-results/desktopTest/TEST-*.xml`); the two `.sav.json` files were restored.
- All §6.2, §6.3 and §6.5 line numbers and counts match `f0d1d49` (`wizard_of_oz_tin_man.png` is `P (1024, 1024)`,
  114,379 bytes; 43 game entries / 42 on iOS; 9 multiplayer adventures; 132 files in `composeResources/files`).

Re-check 3 on 2026-12-16 (live tree and a throwaway worktree at `b34adf3`):
- After Re-check 2, `643e334` (Rev 4 of this plan, `drafts/oz.md` line 88, `drawable/multiplayer.png`,
  `unused_drawables/multiplayer_icon_option_*.png`) and `b34adf3` (`NavigationButtons.kt`: the **Multip** button uses
  `Res.drawable.multiplayer`) landed. The Phase 0.1 code-drift command prints only `NavigationButtons.kt`, which is not
  a §6 file.
- `oz_design.py` (`OK: 43 places, 67 objects, 10 goals; all routes and walkthroughs pass`), `oz_content.py`
  (`6264 words`) and `oz_guide.py` print `OK`, leave no `tools/__pycache__`, and do not change any `drafts/*` MD5 hash.
- `git apply --check .artifacts/oz_game/drafts/wiring.patch` passes on all 5 files.
- All §6.2, §6.3 and §6.5 line numbers and counts match (43 game entries / 42 on iOS; 9 multiplayer adventures; 132
  files; `../.agents/TODO.txt` 14 lines). The file list of §6 matches the files of the Nutcracker commit `6227935`, and
  every tracked file that names Nutcracker is in §6 or in the exceptions of 5.8.
- Throwaway worktree at `b34adf3` with the five code changes of §6.2 (`git apply`), the six data drafts, `OzGameTest.kt`
  and the §6.3 step 3 icon mapping: `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun` gives
  `12 classes, 140 tests, 0 failures`. `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop
  :composeApp:compileKotlinWasmJs :composeApp:linkDebugFrameworkIosSimulatorArm64` pass (only old warnings). This is the
  first build check of the icon mapping. The worktree was removed; the live tree stayed clean.
- Not verified: 6.4 (interactive desktop play) and the docs of Phase 5.

Re-check 4 on 2026-12-16 (live tree and a throwaway worktree at `a49fc5d`):
- After `b34adf3`, only `a49fc5d` (Rev 5 of this plan) landed. The Phase 0.1 code-drift command still prints only
  `NavigationButtons.kt`.
- Added explicit direction hints for the two shut ways whose direction was not named in room/help text (`north` at Place
  20, the Gate of the Emerald City; `up` at Place 43, Glinda's Throne Room) in `tools/oz_content.py`, `drafts/ozplaces.csv`
  and `drafts/oz.md`. `oz_design.py`, `oz_content.py` (`6272 words`) and `oz_guide.py` print `OK`, leave no
  `tools/__pycache__`, and are MD5-idempotent across runs.
- `git apply --check .artifacts/oz_game/drafts/wiring.patch` passes on all 5 files at `a49fc5d`.
- Live baseline `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain` passes
  (`11 classes, 122 tests, 0 failures`), and in a throwaway worktree at `a49fc5d` with the updated drafts, `wiring.patch`,
  `OzGameTest.kt` and the `GameImageMapper.kt` icon mapping, `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun`
  passes (`12 classes, 140 tests, 0 failures`, 18/18 Oz tests) and `:composeApp:compileKotlinDesktop` passes.

---

## 9. Risks

| Risk | What to do |
| :--- | :--- |
| A Warner Bros. trademark on "WIZARD OF OZ" in class 9, 28 or 41. | The title is the book's own title; label "OZ". Trademark search before release (Q2, D8). If the search finds a problem, a different title (for example "Dorothy in Oz" or "The Land of Oz") needs only changes in `oz_content.py`, `oz.json`, the wiring and the docs. |
| The icon or a later text copies the film's look by accident. | The icon is the Tin Woodman image (D9); the Dorothy image is not used. `testNoWordsFromOtherAdaptations` guards the texts (§4). |
| The shut ways open for all players (engine rule). | Accepted, as in the other engine games. |
| Four finish missions can end multi-player games early. | Accepted engine rule. If the owner wants longer games, change one finish mission to "n" (§10). |
| Walkthrough 1 and the bonus routes need all 5 carry slots. | Accepted. A player can drop the spectacles after the gate is open. |
| The texts (about 6272 words) are new and the owner has not read them yet. | Phase 7.3. Change texts in `tools/oz_content.py` (§10). |
| The game count in HOW_IT_WORKS changes when other games are added. | Count again in Phase 5. |
| Tests change the `.sav.json` files. | Restore them after each run (§3, fact 14). |

---

## 10. How to change the design

1. Change `tools/oz_design.py` (map, objects, missions, walkthroughs) or `tools/oz_content.py` (texts).
2. Run `python3 -B .artifacts/oz_game/tools/oz_design.py`. It must print `OK`. It simulates every walkthrough with the
   engine rules of §3.
3. Run `python3 -B .artifacts/oz_game/tools/oz_content.py`. It writes the master CSV and the three data CSV drafts
   and checks the column counts with a copy of the engine's CSV parser, `%` and the forbidden words. Then run
   `python3 -B .artifacts/oz_game/tools/oz_guide.py`. Make sure `tools/__pycache__` does not exist.
4. If a walkthrough, a message or a count changed, change `drafts/OzGameTest.kt`, `drafts/oz.md`, `drafts/oz.json`
   and the tables in §5 (`oz_design.py --md`).
5. If the app files exist already (after Phase 1), copy the new drafts over them and run Phase 3 again.
6. Add a line to §11.

After Phase 6, the files in the app are the source. If someone changes them directly, the tools are out of date:
note it in §11.

---

## 11. Changelog

| Rev | Date | Change |
| :- | :--- | :--- |
| 1 | 2026-12-16 | Plan created after the owner accepted the plot and answered the five questions (D1-D8). Design, texts and drafts made with the tools of `oz_game` (copied from the Nutcracker tools; four finish missions, three shut ways). Verified in a throwaway worktree (§8). No app file changed. While the plan was written, four untracked Oz images appeared (status header, Q1); this plan does not touch them. Rights checked against the 8th Circuit Warner Bros. v. X One X (AVELA) rulings (§4). |
| 2 | 2026-12-16 | Q1 answered by the owner ("Yes, the Tin Woodman"): the icon is `wizard_of_oz_tin_man.png` (D9). Status header, §1, §2 (D9, Q1), §6.3 (exact import and mapping; no size reduction), Phase 4 (4.0 ticked), 6.4, 7.1 (ticked) and §9 updated. `tools/oz_guide.py` and `drafts/OZ_GUIDE.md` now name the icon. |
| 3 | 2026-12-16 | The plan moved from `.artifacts/OZ_GAME_PLAN.md` to `OZ_GAME_PLAN.md` (owner: the plan must be stored in `.agents/` of the app). The attachments stay in `.artifacts/oz_game/`. Paths updated in the intro, §6.5 (Active plan line, TODO line), 0.1 and 5.7. No design, text or draft changed. |
| 4 | 2026-12-16 | Plan reviewed and synced at `f0d1d49` (after `c726ef2` committed the plan, `oz_game/`, the icon, `unused_drawables/wizard_of_oz_*.png` and `../store/description_google.txt`, and `f0d1d49` moved the plan to `.agents/`). Updated baseline and git-tracking notes (`0.1` excluding `../store/description_google.txt`, `2.2`, `6.5`, `7.1`, status header, Attachments, Q1); recorded D10 / Q3 (keep `oz_game/drafts`, update `.agents/GAME_IDEAS.md` in Phase 5, and replace the Android-only line in `drafts/oz.md` line 88 with platform-neutral wording for Apple App Store Guideline 2.3.10); clarified the `.agents/AGENTS.md` line-number shift between `0.4` and `5.2`; accounted for `.agents/GAME_IDEAS.md` and `../store/description_google.txt` in `5.7`/`5.8`; added `--rerun` to `3.2` and `3.3`; clarified §3 fact 17, `6.4` back-arrow resume behavior and `7.5` version files; added Re-check 2 to §8. |
| 5 | 2026-12-16 | Plan reviewed and synced at `b34adf3` (after `643e334`: Rev 4, `drafts/oz.md`, `multiplayer.png` and the multiplayer icon options; and `b34adf3`: the owner's new **Multip** icon in `NavigationButtons.kt`). Status header rewritten (app code did change after `9a9bb31`, but no §6 file). 0.1: the drift command now expects `NavigationButtons.kt`, and the committed multiplayer images are listed. §6.2 item 1: the `// nutcracker` block is lines 83-88 (was "line 89"). 6.4: note on the new **Multip** picture icon. 6.5: the multiplayer images are committed. D10: the `oz.md` wording is done. Commit references in Attachments and §6.5 updated to `b34adf3`. Added Re-check 3 to §8 (140/140 tests and all four builds, with the icon mapping). No design, text or draft changed. |
| 6 | 2026-12-16 | Plan reviewed and synced at `a49fc5d` (with plan/artifact-only commit note in status header and `0.1`). Fixed off-by-one line numbers in §6.2 item 1 (`Utils.kt` `// nutcracker` block is lines 83-89, empty line 90, `} catch` line 91) and noted post-insert line shifts in `Utils.kt` and `GameImageMapper.kt` (§6.3). Removed Markdown `**` bold markers inside quoted `HOW_IT_WORKS.md` replacements and replaced `ls … \| wc -l` with a pipe-free `python3` count in §6.5. Clarified `../.agents/GAME_IDEAS.md` line wraps and added lines 8-9 update (`Winnie, Nutcracker and Oz plans`, §6.5 / `5.7`). Noted `title`-based card sort order in `6.4` and `.docs/published_versions.md` in `7.5`. Added shut-way direction hints (`north` at Place 20, `up` at Place 43) to `tools/oz_content.py`, `drafts/ozplaces.csv`, `drafts/oz.md` and §5.5 (`6272 words` in `0.2` and §9). Added Re-check 4 to §8. |
| 7 | 2026-12-16 | Executed Phases 0-5 and 6.1-6.3, 6.5-6.6 on top of `67978ae`: baseline verified (`11 classes, 122 tests, 0 failures`, tools `OK` with identical `drafts/*` MD5s); 6 data files copied (`grep -c '%'` = 0); `wiring.patch` applied cleanly to all 5 code files; `OzGameTest.kt` added (`18/18` Oz tests, `140/140` total engine tests in 12 classes); `wizard_of_oz_tin_man.png` (`P`, 1024 × 1024, 114 KB) mapped in `GameImageMapper.kt`; `OZ_GUIDE.md`, `../.agents/AGENTS.md`, `.docs/HOW_IT_WORKS.md` (45 entries / 44 iOS / ten multiplayer / 138 files), `README.md`, `.agents/TODO.txt`, `.agents/GAME_IDEAS.md` and all six `about_*.md` files updated; Android, Desktop, WasmJs and iOS Simulator (`linkDebugFrameworkIosSimulatorArm64`) builds all passed. `.sav.json` files restored and `Active plan:` line removed from `.agents/AGENTS.md`. Step 6.4 (interactive desktop play) moved to Owner step 7.7 (no desktop GUI screenshot/click tool available). Nothing staged or committed. |

---

## 12. Bug tracker

| ID | Date | Phase | Symptom | Cause | Fix | Status |
| :- | :--- | :- | :--- | :--- | :--- | :--- |
| (none yet) | | | | | | |
