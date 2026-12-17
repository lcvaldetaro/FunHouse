# The Adventures of Gulliver: a new FunHouse engine game (living plan)

**Status (Rev 7, 2026-12-16):** Phases 0-6 executed on top of `ca465f9` (`HEAD` on `main`). All six Gulliver data
files are copied (`grep -c '%'` = 0), `wiring.patch` is applied to all 5 code files, `GulliverGameTest.kt` is added and
all engine tests pass (`13 classes, 161 tests, 0 failures`; `21/21` Gulliver; `.sav.json` files restored),
`gulliver_boot.png` (`P`, 1024 × 1024, 100 KB) is mapped in `GameImageMapper.kt`, and all Phase 5 docs
(`GULLIVER_GUIDE.md`, `../.agents/AGENTS.md`, `.docs/HOW_IT_WORKS.md`, `README.md`, `.agents/TODO.txt`,
`.agents/GAME_IDEAS.md` and all six `about_*.md` files) are updated. Android (`compileDebugKotlinAndroid`), Desktop
(`compileKotlinDesktop`) and WasmJs (`compileKotlinWasmJs`) builds pass. Step 6.3 (`linkDebugFrameworkIosSimulatorArm64`)
was `SKIPPED` on this Intel Core i9 Mac (no framework built, §3 fact 19) and moved to owner step 7.9. Step 6.4
(interactive desktop play) was moved to owner step 7.8 because this agent has no desktop GUI screenshot/click tool.
The `Active plan:` line was removed from `.agents/AGENTS.md`. Nothing is staged or committed. Next: Phase 7 (Owner
steps: 7.2-7.9), and `.agents/ALICE_GAME_PLAN.md` can start next.

**Icon:** `../shared/common/src/commonMain/composeResources/drawable/gulliver_boot.png` (Q1, D11; resource name
`gulliver_boot`; 1024 × 1024, palette PNG, 100 KB, an original drawing of Gulliver's boot tied down with ropes and pegs
by a Lilliputian). The other three images in `unused_drawables/` (`gulliver_giant_and_ship.png`,
`gulliver_toy_sailor.png`, `gulliver_voyage_ship.png`) are not used. This plan does not move, rename or change any of
them. Until Phase 4 maps the icon, the game shows the default FunHouse icon (§3, fact 15).
**Rights:** Jonathan Swift's book (1726) is in the public domain everywhere (§4). Later films, cartoons and series are
not used. Trademark search before release (Q2, accepted by the owner).
**Owner steps:** web tests, read the texts, trademark search, version bump, commit, and the iOS build on an Apple
Silicon Mac if step 6.3 was skipped (Phase 7). The executing agent tests on desktop only.

**Owner:** Luiz Valdetaro. **Rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).

All paths in this plan are relative to the FunHouse repository root (`~/valdetaro/FunHouse`), unless they start
with `~` or `/`. Run all shell commands from `~/valdetaro/FunHouse`. This plan is in `../.agents`; its attachments are in
`.artifacts/gulliver_game/`.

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

### Attachments (`gulliver_game`)

All files below are verified (§8). Copy them, do not type them again.

| File | Content | Goes to |
| :--- | :--- | :--- |
| `drafts/gulliver.csv` | Master file (9 lines) | `../shared/common/src/commonMain/composeResources/files/gulliver.csv` |
| `drafts/gulliverplaces.csv` | 56 places + header (20 columns) | same folder, `gulliverplaces.csv` |
| `drafts/gulliverobjects.csv` | 91 objects + header (14 columns) | same folder, `gulliverobjects.csv` |
| `drafts/gullivergoals.csv` | 14 missions + header (15 columns) | same folder, `gullivergoals.csv` |
| `drafts/gulliver.json` | Game descriptor | same folder, `gulliver.json` |
| `drafts/gulliver.md` | Player help (English) | same folder, `gulliver.md` |
| `drafts/GulliverGameTest.kt` | 21 desktop tests | `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/GulliverGameTest.kt` |
| `drafts/GULLIVER_GUIDE.md` | Map, missions and walkthroughs for developers | `../feature/funhouse-engine-kotlin/GULLIVER_GUIDE.md` |
| `drafts/wiring.patch` | The code changes of §6.2 for 5 files (made at `c6cf425`; applies cleanly at `ca465f9`) | apply with `git apply` |
| `tools/gulliver_design.py` | Design model and simulator of the engine rules | stays here |
| `tools/gulliver_content.py` | All CSV texts, CSV writer and validator | stays here |
| `tools/gulliver_guide.py` | Writes `drafts/GULLIVER_GUIDE.md` from the design model | stays here |

---

## 1. Goal and scope

Add a new text adventure, **The Adventures of Gulliver**, to the FunHouse engine (`../feature/funhouse-engine-kotlin`,
`GengameKotlin`). It is like *Peter*, *Robin Hood*, *Winnie's Hunny*, *Nutcracker and the Mouse King* and *The
Wonderful Wizard of Oz*: CSV data files, a multi-player entry (`gulliver`) and a single-player entry
(`gulliversingle`), help file, tests, docs and an about-page credit in 6 languages.

The story comes only from Jonathan Swift's book *Gulliver's Travels* (1726). No film, cartoon, series or later
edition is used. See §4 for the rights rules.

Out of scope:
- Changes to the engine gameplay logic. Only the `about` text gets a new line.
- A localized help file. All engine games have English help only (`GameHelp.kt` has no language lookup).
- Drawing the icon. The owner gave it (D2, Q1, D11). This plan only maps it (Phase 4).
- The version bump (`versionCode` / `versionName`). The owner does it.
- Web tests and the store texts in `../store`. The owner does them (Phase 7).

---

## 2. Decisions

### 2.1 Owner decisions

| # | Date | Decision |
| :- | :--- | :--- |
| D1 | 2026-12-16 | A new game, first named **"Gulliver's Travels"** (renamed by D10), safe from IP problems in the same way as Steam Boat, Peter, Winnie's Hunny, Robin Hood, Pinocchio, Nutcracker and Oz. |
| D2 | 2026-12-16 | The label under the icon is **`menuTitle = "Gulliver"`**. The owner makes the icon (Q1). |
| D3 | 2026-12-16 | The plot and the locations (§5.1) were proposed first and accepted. |
| D4 | 2026-12-16 | The player is **Gulliver**, and **England is the hub** (owner answer 1). |
| D5 | 2026-12-16 | **All four voyages**, Laputa included, played as funny inventions (owner answer 2). |
| D6 | 2026-12-16 | The ghosts of Glubbdubdrib and the Struldbrugs stay, **short and gentle** (owner answer 3). |
| D7 | 2026-12-16 | The **softer changes** are accepted (owner answer 4): the fire is put out with a hat of seawater, the wasps are driven away, the Yahoos are shown gently, the canoe is made of oak and sealskins, a storm (not pirates) sets Gulliver adrift on voyage 3, and the Japan episode is left out. |
| D8 | 2026-12-16 | **"Yahoo"** is used only inside the story text, never in a title, a menu label, a place name, an object name or a nickname (owner answer 5). |
| D9 | 2026-12-16 | **Trademark search before release** for "Gulliver", "Gulliver's Travels" and "Laputa" (owner answer 6, "ok"), and "The Adventures of Gulliver" after D10. See Q2. |
| D10 | 2026-12-16 | The game title is **"The Adventures of Gulliver"** (owner request after Rev 1). It shows in "Welcome to …!", the multi-player and single-player titles, the in-game `about` text, the help file heading, the about pages and the docs. The menu label stays **"Gulliver"** (D2), and the file names and nicknames stay `gulliver` / `gulliversingle`. The book is still named by its own title, *Gulliver's Travels*, wherever the texts say where the story comes from. Note: Hanna-Barbera's 1968 cartoon series has the same title (§4). |
| D11 | 2026-12-16 | The icon is **`gulliver_boot.png`** in `../shared/common/src/commonMain/composeResources/drawable` (owner: "update the plan with the icon I created, gulliver_boot.png"). Resource name `gulliver_boot`, kept as it is. |

### 2.2 Design decisions (agent)

| # | Decision | Why |
| :- | :--- | :--- |
| DD1 | Names and things only from the 1726 book: Lemuel Gulliver, Mary, Johnny and Betty, Redriff, the Antelope, the Adventure, the Hopewell; Lilliput, Blefuscu, Mildendo, the Emperor, the two officers and the search, the 91 chains, Flimnap and the rope dancers, the egg war (small end and big end), the fleet, the sprugs; Brobdingnag, Lorbrulgrud, the farmer, Glumdalclitch, Grildrig, the Green Eagle inn, the King and the Queen, the dwarf, the spinet, the barber's stubble comb, the purse of the Queen's hairs, the wasps, the footman's tooth, the travelling box, the eagle, Captain Wilcocks; Laputa, the flappers, the tailor with the quadrant, the triangle mutton, the lodestone (7837 yards across, a magnet six yards long), Balnibarbi, Lagado, the Grand Academy (sunbeams from cucumbers, houses from the roof down, silk from spiders, the word frame), Lord Munodi, Glubbdubdrib, Luggnagg, the Struldbrugs; the Houyhnhnms, the dapple-grey master, the sorrel nag, the Yahoos, the Grand Assembly, the canoe, Pedro de Mendez; Gresham College (Gulliver gave it three wasp stings) and the bowling green at Greenwich (where he grazed the tiny sheep). | D1. |
| DD2 | Nicknames `gulliver` / `gulliversingle`, files `gulliver*`, save prefix `gulliver`. No game or file is called `gulliver` yet. | Like the label. |
| DD3 | Five regions: England (1-7), Lilliput and Blefuscu (8-20), Brobdingnag (21-34), Laputa, Balnibarbi and Luggnagg (35-46), the Country of the Houyhnhnms (47-56). | The order of the book. |
| DD4 | England is the hub (D4). From the Redriff Quay (2), four ships sail **one way**: `se` the Antelope (8), `s` the Adventure (21), `sw` the Hopewell (35), `ne` your own ship (47). Each deck has only one exit, onto the land. Each land has one way home, a "transit" place whose only exit is `e` to the quay: the boat (20), the box over the sea (34), the ship from Luggnagg (46), the canoe (56). | Book: each voyage starts in England and ends with a rescue at sea. The transit places tell the rescue (as the House in the Cyclone in Oz). |
| DD5 | Three shut ways: the Far Beach of Blefuscu (19) `out` (`open boat`, the sail), the Rocky Islet (36) `up` (`open chain`, the handkerchief), the Quiet Cove (55) `out` (`open canoe`, the paddle). `boat`, `chain` and `canoe` are fixed objects in those places, so the help can say `open boat`, `open chain` and `open canoe` (§3, fact 6). | Book: the sail of thirteen folds of linen (I, ch. 8); Gulliver waves to the flying island and they lower a chain with a seat (III, ch. 1); the paddles of the canoe (IV, ch. 10). |
| DD6 | Two dark places: the Hold of the Old Hulk (3), light the ship's lantern (in your House, 1); the Astronomers' Cave (40), light the wax candle (in the Mathematicians' Gallery, 38). | The proposal said "2 or 3". The notebook for mission 13 is in the hold, so that mission crosses from England to the Houyhnhnms. The cave is in the book (III, ch. 3). |
| DD7 | Four finish missions, one per voyage, all in England: the tiny cows and sheep to the keeper of the Greenwich bowling green (5), the wasp stings and the giant's tooth to the Keeper of the Rarities at Gresham College (4), the chart of the flying island to the map-seller (6), the last oat cake to your own horses (7). | Book: the tiny sheep grazed at Greenwich (I, ch. 8); three stings went to Gresham College (II, ch. 3); the footman's tooth (II, ch. 8); Gulliver talks to his horses four hours a day (IV, ch. 12). The map-seller is new (Swift's book was printed with maps). |
| DD8 | Ten other missions (§5.4): three in Lilliput, three in Brobdingnag, two in Laputa and Lagado, two in the country of the Houyhnhnms. | The proposal said "about 12". Each region gets enough to do. |
| DD9 | Start places: 1 (your House), 2 (the Quay), 23 (the Giant Cornfield), 36 (the Rocky Islet). The hub of the walkthroughs is the Quay (2). | The proposal said "players start on the four lands' shores". Lilliput and the country of the Houyhnhnms are not start places, because their only ways home are shut ways: a player who starts there must find an item before reaching the hub, and the tests and the shut-way check would depend on the random start. |
| DD10 | No get-able item is in a mission room. Bonus drops (the purse of sprugs and the red diamond, +50 each) go to your House in Redriff (1), which has no mission. | A `get` or `drop` in a mission room runs that mission's check (§3, fact 8). |
| DD11 | Maximum 5 objects carried. No walkthrough needs more than 3. | Same as the other story games. |
| DD12 | Greeting: "Hoist the sails! A strange land is waiting!" | New and short. |
| DD13 | No killing (D7): the Lilliputians are frightened but nobody is hurt when Gulliver fires a pistol into the air; the wasps fly away; the giant gives up the chase; the mutineers only leave Gulliver on the shore. | A children's game, as Nutcracker DD17 and Oz DD15. |
| DD14 | The Struldbrugs and the ghosts (D6): one place each, a few sentences, no frightening details. The ghosts are "pale guests" who "fade away like mist". | D6. |
| DD15 | Readable objects: the big map in the map shop (`read map`), the chart of the flying island (`read chart`) and the word frame of the Academy (`read frame`). | Small jokes and hints, as the signpost and the Golden Cap in Oz. |
| DD16 | Very short phrases from the book: "Grildrig", "the most puissant Emperor", "the thing which is not". | Public domain. All other text is new. |

### 2.3 Open questions

| # | Question | Who | Status |
| :- | :--- | :--- | :--- |
| Q1 | The menu icon. Put a square PNG (1024 × 1024 is fine; palette PNG keeps it small, about 100-150 KB) in `../shared/common/src/commonMain/composeResources/drawable` and tell the agent its name. It must be an original design: do not copy the look of any film, cartoon or illustrated edition (§4). A good subject from the book: Gulliver tied down on the beach by the little people, or Gulliver wading with the fleet of Blefuscu on ropes. | Owner | Answered 2026-12-16: **`gulliver_boot.png`** (D11, committed in `ca465f9`; 1024 × 1024, palette PNG, 100 KB, an original drawing of Gulliver's boot tied down with ropes and pegs by a Lilliputian). The file name stays as it is. Phase 4 is unblocked. |
| Q2 | Trademarks. "Gulliver" and "Gulliver's" are used by UK theme parks (Gulliver's Land and others) and by travel companies; "Laputa" is part of the title of a Studio Ghibli film. "The Adventures of Gulliver" (D10) is also the title of Hanna-Barbera's 1968 cartoon series (now Warner Bros.). Search before release (USPTO, EUIPO, UK IPO; classes 9, 28 and 41) for "GULLIVER", "GULLIVER'S TRAVELS", "THE ADVENTURES OF GULLIVER" and "LAPUTA". | Owner | Accepted (D9). Do the search in Phase 7. It does not block Phases 0-6. This plan is not legal advice. |
| Q3 | Keep `gulliver_game/drafts` after the work is done? Recommended: yes, as for `oz_game` (Oz D10). | Owner | Open. Does not block any phase. |

---

## 3. Engine facts and gotchas

These facts are from `GengameKotlin.kt`, `util/DatabaseLoader.kt`, the Oz plan (`OZ_GAME_PLAN.md`, §3) and
the verification run of §8. The Gulliver data follows all of them.

1. Every mission uses the verb `start`, and each room has at most one mission. The engine gives each player one
   random mission. The other missions give the non-owner points.
2. Places and objects are numbered 1..N with no gaps. Nicknames are unique, one lower-case word, and not parser words
   (`n`, `get`, `open`, `golden`, `old`, `small`, `iron`, `wooden`, …: see `RESERVED` in `tools/gulliver_design.py`).
   So the iron bars are `hooks`. The parser compares whole words.
3. Place names include their preposition ("on the Redriff Quay"). The engine prints "You are " + name. All 56 names
   start with "in ", "on " or "at ".
4. A dark place names its light object in the "Object Dependency" column, and its "Alternate Description" is the dark
   text. The light object has the verbs `get,turn` and the status `off`. `turn <light>` works only in a dark place
   whose light is that object, and only when the player carries it. It toggles: a second `turn` switches it off.
5. A dark place name must start with "in ", "on " or "at ". Both Gulliver dark places do.
6. A shut way is a negative exit number. To open it, carry an object with the verb `open` whose "Place to
   drop/open" is the target room, and type `open <nickname>`. `openDoor()` does not look at the nickname: any object
   nickname works, so `open boat` works while the sail is carried. It opens the way for **all players**. With nothing
   carried it prints "You are not ready for this action.".
7. `cantGo` prints the place's message for **any** blocked direction when the message is not empty. So the
   messages of places 19, 36 and 55 start with "You can't go that way."
8. `get` or `drop` in a mission room runs that mission's check. It prints the mission's error text as a hint, or it
   completes the mission when the player carries the items.
9. A finish mission ends the game for the player who completes it, also when it is not that player's mission. Mission
   points repeat. Missions do not use up the items.
10. `get` of an item that is already carried prints nothing.
11. Score = myPoints + savedPoints + placePoints − movements. A `drop` in the object's drop place adds "Points
    dropping" to savedPoints.
12. The engine prints "Welcome to %s!" with the master title, "Your goal is to %s" with the mission name, and
    "You are %s" with the place name.
13. CSV rules: no `%` in any text (the engine uses printf). Quote fields that contain commas. One row per line. The
    game title "The Adventures of Gulliver" has no comma, no quote and no `%`, so it is safe in the CSV, in Kotlin
    strings and in printf.
14. **The engine tests rewrite two tracked files:**
    `../feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_multi.sav.json` and
    `…/funhouse_single.sav.json`. After every test run (even if a test fails; do not chain with `&&`), restore them:
    `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.
15. If there is no icon mapping, `GameImageMapper.kt` returns `Res.drawable.funhouse` (the `else` branch). So the
    game works before Phase 4.
16. One-way exits are allowed: the ship decks and the transit places have one exit only, and nothing leads back.
17. Moving through a dark place is allowed. An unlit dark place hides the room description and object list until
    `turn <light>` runs; the design simulator also refuses `get`, `drop` and `start` in an unlit dark place, so every
    walkthrough turns on the light first.
18. A throwaway `git worktree` has no `../local.properties` (it is not tracked). Copy it from the live checkout before an
    Android build in a worktree, or the build stops with "SDK location not found" (§8).
19. **The iOS build can be skipped but still say it passed.** The app has only `iosArm64` and `iosSimulatorArm64`
    (no `iosX64`, see `../composeApp/build.gradle.kts`). On a Mac that cannot build them (for example the owner's Intel
    i9 Mac), Gradle prints "The following Kotlin/Native targets cannot be built on this machine and are disabled:
    iosArm64, iosSimulatorArm64", marks `:composeApp:linkDebugFrameworkIosSimulatorArm64` as `SKIPPED` and still ends
    with `BUILD SUCCESSFUL`. No framework is made. So `BUILD SUCCESSFUL` alone does not prove that iOS builds: check
    that the task is not `SKIPPED` and that the framework exists (step 6.3). Check the Mac with
    `sysctl -n machdep.cpu.brand_string` (an Intel name means no iOS build on this Mac).
20. **The Alice plan depends on what this plan leaves.** `../.agents/ALICE_GAME_PLAN.md` (§3, fact 19 there) runs after
    this plan. Its `drafts/wiring.patch` was made on top of `drafts/wiring.patch` of this plan, so it needs the
    Gulliver lines exactly as the patch writes them: the `// gulliver` block in `installFiles()`, the Gulliver genre
    line, `defaultGulliverGame` and `defaultGulliverGameSingle` as the last lines of `Utils.kt`, the Gulliver
    `about` line in `GengameKotlin.kt`, the two Gulliver lines in `DefaultGameList.kt`, `gulliversingle` as the last
    test in `FunHouseIntentProcessor.kt` line 686, and the two Gulliver lines in `main.kt`. Its §6.5 expects the doc
    texts of §6.5 here word for word: the `AGENTS.md` bullet, the Gulliver line at the end of `TODO.txt`, the
    `GAME_IDEAS.md` sentences, "47 game entries … 46 on iOS" and "eleven" in `HOW_IT_WORKS.md`, "Oz, Gulliver" at the
    end of line 60, line 139, the `README.md` line, and line 22 of the about pages with the Gulliver block right
    before Lost Island. Its counts expect 13 test classes and 161 tests after this plan. Its step 0.1 checks that all
    Phase 6 boxes here are ticked. So: make the §6.2 and §6.5 changes exactly as written. If you must change one of
    them, stop and tell the owner (§10).

---

## 4. Rights and content rules

This section records the rules the design follows. It is not legal advice. The owner decides. Checked 2026-12-16.

- **The book:** Jonathan Swift, *Travels into Several Remote Nations of the World* (*Gulliver's Travels*), London,
  1726. Swift died in 1745. The book is in the public domain in every country. The game text is new; only a few very
  short phrases come from the book (DD16).
- **Old illustrations** (for example by J. J. Grandville, 1838, or Arthur Rackham, 1909) are in the public domain, but
  the game does not use them. The icon must be an original design (Q1).
- **Later versions are not used** (some may be protected, some may not; the game avoids all of them):
  - the 1939 Fleischer cartoon (Paramount): Gabby the town crier, Prince David and Princess Glory, King Little and King
    Bombo, the songs;
  - *The 3 Worlds of Gulliver* (Columbia, 1960, with Ray Harryhausen): Elizabeth the fiancée, Gwendolyn, the
    witchcraft trial;
  - Hanna-Barbera's *The Adventures of Gulliver* (1968): the boy Gary Gulliver, the dog Tag, Flirtacia. The game
    has the same title (D10). A title alone is not protected by copyright, so the title is allowed, but nothing
    else from the series is used: not its characters, its story (a boy who looks for his lost father), its look or
    its music. The trademark search (Q2) includes this title;
  - the 1977 film, and the 1996 TV miniseries with its madhouse framing story;
  - the 2010 film: modern New York, Darcy, Horatio, the giant robot;
  - Studio Ghibli's *Castle in the Sky* (1986; Japanese title with "Laputa"): Sheeta, Pazu, Muska, Dola, the robots,
    the floating crystal. The game's Laputa is only Swift's: a flying island moved by a lodestone, with absent-minded
    scientists.
- **"Yahoo"** is Swift's word, but Yahoo Inc. holds the trademark. D8: only in the story text (places 49, 53 and 56,
  goal 14), never in a name the player sees as a title, a menu label, a place or an object, and never as a nickname.
  `tools/gulliver_content.py` and `testGulliverDataFilesAreConsistent` check this.
- **Do not use** (the test `testNoWordsFromOtherAdaptations` checks these words in all six data files): "gabby",
  "prince david", "princess glory", "king little", "bombo", "hap-hap", "happy day", "faithful forever", "elizabeth",
  "gwendolyn", "flirtacia", "gary gulliver", "tag the dog", "darcy", "horatio", "jack black", "fleischer",
  "paramount", "columbia pictures", "harryhausen", "hanna-barbera", "ted danson", "asylum", "castle in the sky",
  "sheeta", "pazu", "muska", "ghibli", "levistone", "aetherium", "robot", "disney", "warner", "twentieth century",
  "20th century", "mgm", "yahoo!", "yahoo.com".
- **Soft content** (D7, DD13, DD14): no character dies or is hurt in the game. The satire stays gentle (the egg war,
  the rope dancers, the Academy).
- **The app earns money:** it shows real ads on Android and iOS (`gcadslib`). So the game is commercial use. A public
  domain book can be used commercially; the trademark search (Q2) covers the rest.
- **Disclaimer** (about pages and the last line of `gulliver.md`): the characters and places come from Swift's book,
  which is in the public domain; the game does not use any film, cartoon, television series, animated film or
  illustrated edition; it is not made, approved or sponsored by any film, television, animation or toy company.
- Sources: [Gulliver's Travels (Project Gutenberg)](https://www.gutenberg.org/ebooks/829).

---

## 5. Game design

The source of the design is `tools/gulliver_design.py` (map, objects, missions, walkthroughs) and
`tools/gulliver_content.py` (all texts). The tables below are copies. Make them again with
`python3 -B .artifacts/gulliver_game/tools/gulliver_design.py --md` if you change the model.

### 5.1 Story

The player is Lemuel Gulliver, a ship's surgeon from Redriff, near London. Four times he sails away, and four times a
storm, a shipwreck or a mutiny leaves him in a land that no map shows. In each land his size is different compared
with the people: a giant in Lilliput, smaller than a mouse in Brobdingnag, a stranger among absent-minded scientists in
Laputa, and a "Yahoo" among wise horses in the country of the Houyhnhnms. He solves each land's problems and finds a
way home, and in England he brings proof of each voyage to the right person.

- **Lilliput:** the Emperor's search (give up the scimitar and the pistols); the palace fire (a hat of seawater); the
  fleet of Blefuscu (cables, hooks and spectacles). Home: the boat on the far beach of Blefuscu, with a sail. Proof:
  the tiny cows and sheep, for the Greenwich bowling green (ends the game).
- **Brobdingnag:** the Queen's spinet (two sticks); a comb and a purse for the Queen (the King's stubble and the
  Queen's hairs); the wasps at the Queen's breakfast (a sewing needle). Home: the travelling box and the eagle. Proof:
  the wasp stings and the giant's tooth, for Gresham College (ends the game).
- **Laputa:** steer the flying island (a candle and a quadrant in the dark cave); the sunbeams from cucumbers (the jar
  from Lord Munodi's farm, for the inventor). Home: the ship from Luggnagg. Proof: the chart of the flying island, for
  the map-seller (ends the game).
- **The country of the Houyhnhnms:** learn the language (the notebook from the dark hold in England); build the canoe
  (oak, sealskins and tallow). Home: the canoe, with the paddle. Proof: the last oat cake, for your horses (ends the
  game).
- **Bonus:** the purse of sprugs (Lilliput) and the red diamond (Luggnagg), each +50 when dropped in your House.

Places to visit with no mission: your House, the Quay, the Hold, the four decks, the four transit places, the beach,
road, streets, inner court, rope hall, coast and harbour of Lilliput and Blefuscu, the shore, cornfield, kitchen, inn,
great hall, Glumdalclitch's room, dressing room and seashore of Brobdingnag, the islet, court, gallery, tailor, streets
of Lagado, Lord Munodi's farm, Glubbdubdrib and Luggnagg, the lonely beach, wild wood, meadow, stall, assembly field
and oak grove.

### 5.2 Map (56 places)

Exits are listed as in the design model; the CSV columns are S, N, W, E, SW, SE, NW, NE, Up, Down, In, Out.

| # | Place | Exits | Points | Dark (light) |
| :- | :--- | :--- | :- | :--- |
| 1 | in your House in Redriff | s 2, e 7 | 5 |  |
| 2 | on the Redriff Quay | n 1, down 3, w 4, e 5, se 8, s 21, sw 35, ne 47 | 5 |  |
| 3 | in the Hold of the Old Hulk | up 2 | 10 | dark (`lantern`) |
| 4 | in Gresham College | e 2, n 6 | 10 |  |
| 5 | on the Bowling Green at Greenwich | w 2 | 10 |  |
| 6 | in the Map-Seller's Shop | s 4 | 10 |  |
| 7 | in your Stable | w 1 | 10 |  |
| 8 | on the Deck of the Antelope | s 9 | 10 |  |
| 9 | on the Beach of Lilliput | n 10, e 11 | 15 |  |
| 10 | in the Old Temple | s 9 | 10 |  |
| 11 | on the Road to Mildendo | w 9, e 12 | 5 |  |
| 12 | in the Streets of Mildendo | w 11, n 13, e 15, ne 16 | 10 |  |
| 13 | in the Inner Court of the Palace | s 12, e 14 | 10 |  |
| 14 | at the Empress's Apartments | w 13 | 15 |  |
| 15 | in the Rope-Dancers' Hall | w 12 | 10 |  |
| 16 | on the Northeast Coast | sw 12, e 17 | 10 |  |
| 17 | in the Channel | w 16, e 18 | 15 |  |
| 18 | in the Harbour of Blefuscu | w 17, n 19 | 10 |  |
| 19 | on the Far Beach of Blefuscu | s 18, out 20 (locked) | 10 |  |
| 20 | in your Boat on the Open Sea | e 2 | 15 |  |
| 21 | on the Deck of the Adventure | s 22 | 10 |  |
| 22 | on the Shore of the Giants | n 23 | 10 |  |
| 23 | in the Giant Cornfield | s 22, n 24 | 15 |  |
| 24 | in the Farmer's Kitchen | s 23, e 25 | 10 |  |
| 25 | at the Green Eagle Inn | w 24, e 26 | 10 |  |
| 26 | in the Great Hall of the Palace | w 25, n 27, e 29, up 28, nw 30, s 31 | 10 |  |
| 27 | in the Queen's Chamber | s 26 | 15 |  |
| 28 | in Glumdalclitch's Room | down 26 | 10 |  |
| 29 | in the Music Room | w 26 | 15 |  |
| 30 | in the King's Dressing Room | se 26 | 10 |  |
| 31 | in the Palace Garden | n 26, s 32 | 10 |  |
| 32 | on the Seashore of Brobdingnag | n 31, in 33 | 10 |  |
| 33 | in your Travelling Box | out 32, up 34 | 10 |  |
| 34 | in the Box over the Sea | e 2 | 20 |  |
| 35 | on the Deck of the Hopewell | s 36 | 10 |  |
| 36 | on the Rocky Islet | up 37 (locked), e 41 | 10 |  |
| 37 | in the Court of Laputa | down 41, n 38, e 39, in 40 | 20 |  |
| 38 | in the Mathematicians' Gallery | s 37 | 10 |  |
| 39 | in the Tailor's Workroom | w 37 | 10 |  |
| 40 | in the Astronomers' Cave | out 37 | 20 | dark (`candle`) |
| 41 | in the Streets of Lagado | w 36, n 42, e 43, s 44 | 5 |  |
| 42 | in the Grand Academy of Lagado | s 41 | 15 |  |
| 43 | on Lord Munodi's Farm | w 41 | 10 |  |
| 44 | on the Island of Glubbdubdrib | n 41, s 45 | 15 |  |
| 45 | in the Harbour of Luggnagg | n 44, in 46 | 10 |  |
| 46 | on the Ship from Luggnagg | e 2 | 10 |  |
| 47 | on the Deck of Your Own Ship | s 48 | 10 |  |
| 48 | on the Lonely Beach | n 49, e 50 | 10 |  |
| 49 | in the Wild Wood | s 48 | 10 |  |
| 50 | in the Green Meadow | w 48, n 51, e 53, s 55 | 10 |  |
| 51 | in the Grey Houyhnhnm's House | s 50, e 52 | 15 |  |
| 52 | in the Sorrel Nag's Stall | w 51 | 10 |  |
| 53 | at the Field of the Grand Assembly | w 50, n 54 | 15 |  |
| 54 | in the Oak Grove | s 53 | 10 |  |
| 55 | in the Quiet Cove | n 50, out 56 (locked) | 10 |  |
| 56 | in the Canoe on the Sea | e 2 | 20 |  |

Regions: England (1-7); Lilliput and Blefuscu (8-20); Brobdingnag (21-34); Laputa, Balnibarbi and Luggnagg (35-46);
the Country of the Houyhnhnms (47-56). `drafts/GULLIVER_GUIDE.md` has the map by region.

### 5.3 Objects (91)

Wt = weight (0 = cannot be taken). Pts drop = bonus for a drop in the drop place. Drop/open place = the drop
place, or the room that `open` makes reachable.

| # | Object name | Nickname | Loc | Wt | Pts drop | Drop/open place | Pts take | Status | Verbs |
| :- | :--- | :--- | :- | :- | :- | :- | :- | :--- | :--- |
| 1 | a ship's lantern | `lantern` | 1 | 1 | 0 | 0 | 5 | off | get,turn |
| 2 | Mary, your wife | `mary` | 1 | 0 | 0 | 0 | 0 |  |  |
| 3 | Johnny and Betty, your children | `children` | 1 | 0 | 0 | 0 | 0 |  |  |
| 4 | the busy river Thames | `river` | 2 | 0 | 0 | 0 | 0 |  |  |
| 5 | four ships ready to sail | `ships` | 2 | 0 | 0 | 0 | 0 |  |  |
| 6 | your notebook, pen and ink | `notebook` | 3 | 1 | 0 | 0 | 10 |  | get |
| 7 | ropes, barrels and rats | `barrels` | 3 | 0 | 0 | 0 | 0 |  |  |
| 8 | the Keeper of the Rarities | `curator` | 4 | 0 | 0 | 0 | 0 |  | start |
| 9 | a cabinet of rarities | `cabinet` | 4 | 0 | 0 | 0 | 0 |  |  |
| 10 | the keeper of the bowling green | `keeper` | 5 | 0 | 0 | 0 | 0 |  | start |
| 11 | the map-seller | `mapseller` | 6 | 0 | 0 | 0 | 0 |  | start |
| 12 | a big map of the world | `map` | 6 | 0 | 0 | 0 | 0 |  | read |
| 13 | your two young horses | `horses` | 7 | 0 | 0 | 0 | 0 |  | start |
| 14 | a storm over the South Sea | `storm` | 8 | 0 | 0 | 0 | 0 |  |  |
| 15 | thousands of people, six inches tall | `people` | 9 | 0 | 0 | 0 | 0 |  |  |
| 16 | your hat | `hat` | 9 | 1 | 0 | 0 | 10 |  | get |
| 17 | your pocket pistols | `pistols` | 9 | 1 | 0 | 0 | 10 |  | get |
| 18 | two officers of the Emperor | `officers` | 10 | 0 | 0 | 0 | 0 |  | start |
| 19 | ninety-one tiny chains | `chains` | 10 | 0 | 0 | 0 | 0 |  |  |
| 20 | your scimitar | `scimitar` | 11 | 1 | 0 | 0 | 10 |  | get |
| 21 | the wall of the city | `wall` | 11 | 0 | 0 | 0 | 0 |  |  |
| 22 | houses no higher than your knee | `houses` | 12 | 0 | 0 | 0 | 0 |  |  |
| 23 | a bundle of bars, good for hooks | `hooks` | 12 | 1 | 0 | 0 | 10 |  | get |
| 24 | the Emperor of Lilliput | `emperor` | 13 | 0 | 0 | 0 | 0 |  |  |
| 25 | a purse of two hundred sprugs | `purse` | 13 | 1 | 50 | 1 | 10 |  | get |
| 26 | flames at a palace window | `fire` | 14 | 0 | 0 | 0 | 0 |  | start |
| 27 | Flimnap the Treasurer, on a rope | `flimnap` | 15 | 0 | 0 | 0 | 0 |  |  |
| 28 | a coil of the dancers' strongest rope | `cables` | 15 | 1 | 0 | 0 | 10 |  | get |
| 29 | your spectacles | `spectacles` | 16 | 1 | 0 | 0 | 10 |  | get |
| 30 | the island of Blefuscu | `blefuscu` | 16 | 0 | 0 | 0 | 0 |  |  |
| 31 | the fleet of Blefuscu | `fleet` | 17 | 0 | 0 | 0 | 0 |  | start |
| 32 | the people of Blefuscu | `blefuscans` | 18 | 0 | 0 | 0 | 0 |  |  |
| 33 | a sail of thirteen folds of linen | `sail` | 18 | 1 | 0 | 20 | 10 |  | get,open |
| 34 | six tiny cows and a flock of tiny sheep | `flock` | 19 | 1 | 0 | 0 | 20 |  | get |
| 35 | a real boat, as big as you | `boat` | 19 | 0 | 0 | 0 | 0 |  |  |
| 36 | an English merchant ship | `merchant` | 20 | 0 | 0 | 0 | 0 |  |  |
| 37 | your shipmates, rowing away | `shipmates` | 21 | 0 | 0 | 0 | 0 |  |  |
| 38 | a giant, walking in the sea | `giant` | 22 | 0 | 0 | 0 | 0 |  |  |
| 39 | stalks of corn as tall as trees | `corn` | 23 | 0 | 0 | 0 | 0 |  |  |
| 40 | a cat three times bigger than an ox | `cat` | 24 | 0 | 0 | 0 | 0 |  |  |
| 41 | a sewing needle as long as a lance | `needle` | 24 | 1 | 0 | 0 | 10 |  | get |
| 42 | a noisy crowd | `crowd` | 25 | 0 | 0 | 0 | 0 |  |  |
| 43 | two round sticks | `sticks` | 25 | 1 | 0 | 0 | 10 |  | get |
| 44 | the King of Brobdingnag | `king` | 26 | 0 | 0 | 0 | 0 |  |  |
| 45 | the Queen of Brobdingnag | `queen` | 27 | 0 | 0 | 0 | 0 |  | start |
| 46 | the Queen's dwarf | `dwarf` | 27 | 0 | 0 | 0 | 0 |  |  |
| 47 | Glumdalclitch, your nurse | `glumdalclitch` | 28 | 0 | 0 | 0 | 0 |  |  |
| 48 | a few of the Queen's hairs | `hairs` | 28 | 1 | 0 | 0 | 10 |  | get |
| 49 | three wasp stings | `stings` | 28 | 1 | 0 | 0 | 15 |  | get |
| 50 | the Queen's spinet | `spinet` | 29 | 0 | 0 | 0 | 0 |  | start |
| 51 | the King's barber | `barber` | 30 | 0 | 0 | 0 | 0 |  |  |
| 52 | stubble from the King's beard | `stubble` | 30 | 1 | 0 | 0 | 10 |  | get |
| 53 | a giant footman's tooth | `tooth` | 30 | 1 | 0 | 0 | 15 |  | get |
| 54 | wasps around a sweet cake | `wasps` | 31 | 0 | 0 | 0 | 0 |  | start |
| 55 | dwarf apple trees | `apples` | 31 | 0 | 0 | 0 | 0 |  |  |
| 56 | your travelling box | `box` | 32 | 0 | 0 | 0 | 0 |  |  |
| 57 | a hammock hung from the roof | `hammock` | 33 | 0 | 0 | 0 | 0 |  |  |
| 58 | the claws of an eagle | `eagle` | 34 | 0 | 0 | 0 | 0 |  |  |
| 59 | a little canoe with four days of food | `skiff` | 35 | 0 | 0 | 0 | 0 |  |  |
| 60 | your handkerchief | `handkerchief` | 36 | 1 | 0 | 37 | 10 |  | get,open |
| 61 | a chain from the flying island | `chain` | 36 | 0 | 0 | 0 | 0 |  |  |
| 62 | flappers with their bladders | `flappers` | 37 | 0 | 0 | 0 | 0 |  |  |
| 63 | courtiers lost in deep thought | `courtiers` | 37 | 0 | 0 | 0 | 0 |  |  |
| 64 | a chart of the flying island | `chart` | 38 | 1 | 0 | 0 | 20 |  | get,read |
| 65 | a mutton cut like a triangle | `mutton` | 38 | 0 | 0 | 0 | 0 |  |  |
| 66 | a wax candle | `candle` | 38 | 1 | 0 | 0 | 5 | off | get,turn |
| 67 | the tailor | `tailor` | 39 | 0 | 0 | 0 | 0 |  |  |
| 68 | a brass quadrant | `quadrant` | 39 | 1 | 0 | 0 | 10 |  | get |
| 69 | the great lodestone | `lodestone` | 40 | 0 | 0 | 0 | 0 |  | start |
| 70 | ruined houses | `ruins` | 41 | 0 | 0 | 0 | 0 |  |  |
| 71 | an inventor with sooty hands | `inventor` | 42 | 0 | 0 | 0 | 0 |  | start |
| 72 | the word frame | `frame` | 42 | 0 | 0 | 0 | 0 |  | read |
| 73 | Lord Munodi | `munodi` | 43 | 0 | 0 | 0 | 0 |  |  |
| 74 | a sealed jar of sunbeams | `jar` | 43 | 1 | 0 | 0 | 10 |  | get |
| 75 | the Governor and his pale guests | `governor` | 44 | 0 | 0 | 0 | 0 |  |  |
| 76 | a Struldbrug | `struldbrug` | 45 | 0 | 0 | 0 | 0 |  |  |
| 77 | a red diamond | `diamond` | 45 | 1 | 50 | 1 | 10 |  | get |
| 78 | the ship's captain | `captain` | 46 | 0 | 0 | 0 | 0 |  |  |
| 79 | the mutineers | `mutineers` | 47 | 0 | 0 | 0 | 0 |  |  |
| 80 | a pile of sealskins | `sealskins` | 48 | 1 | 0 | 0 | 10 |  | get |
| 81 | hairy creatures in the trees | `creatures` | 49 | 0 | 0 | 0 | 0 |  |  |
| 82 | a grey horse and a bay horse | `herd` | 50 | 0 | 0 | 0 | 0 |  |  |
| 83 | the dapple-grey Houyhnhnm, your master | `master` | 51 | 0 | 0 | 0 | 0 |  | start |
| 84 | the sorrel nag | `nag` | 52 | 0 | 0 | 0 | 0 |  |  |
| 85 | an oat cake | `oatcake` | 52 | 1 | 0 | 0 | 20 |  | get |
| 86 | a pot of tallow | `tallow` | 52 | 1 | 0 | 0 | 10 |  | get |
| 87 | the Grand Assembly of the Houyhnhnms | `assembly` | 53 | 0 | 0 | 0 | 0 |  |  |
| 88 | oak planks | `oak` | 54 | 1 | 0 | 0 | 10 |  | get |
| 89 | a paddle | `paddle` | 54 | 1 | 0 | 56 | 10 |  | get,open |
| 90 | a half-built canoe | `canoe` | 55 | 0 | 0 | 0 | 0 |  | start |
| 91 | a Portuguese ship | `portuguese` | 56 | 0 | 0 | 0 | 0 |  |  |

### 5.4 Missions (14)

| # | Mission | Ends game | Points (owner / other) | Room | Command | Items |
| :- | :--- | :- | :--- | :- | :--- | :--- |
| 1 | bring the tiny cows and sheep home to England | Yes | 400 / 70 | 5 | `start keeper` | flock (34) |
| 2 | give the wasp stings and the giant's tooth to Gresham College | Yes | 400 / 70 | 4 | `start curator` | stings (49), tooth (53) |
| 3 | bring the chart of the flying island to the map-seller | Yes | 400 / 70 | 6 | `start mapseller` | chart (64) |
| 4 | bring the last oat cake home to your horses | Yes | 400 / 70 | 7 | `start horses` | oatcake (85) |
| 5 | give up your weapons in the Emperor's search | No | 100 / 20 | 10 | `start officers` | scimitar (20), pistols (17) |
| 6 | put out the fire in the Empress's apartments | No | 100 / 20 | 14 | `start fire` | hat (16) |
| 7 | capture the fleet of Blefuscu | No | 150 / 30 | 17 | `start fleet` | cables (28), hooks (23), spectacles (29) |
| 8 | play a tune on the Queen's spinet | No | 100 / 20 | 29 | `start spinet` | sticks (43) |
| 9 | make a comb and a purse for the Queen | No | 150 / 30 | 27 | `start queen` | stubble (52), hairs (48) |
| 10 | drive the wasps away from the cake | No | 100 / 20 | 31 | `start wasps` | needle (41) |
| 11 | help the astronomers steer the flying island | No | 150 / 30 | 40 | `start lodestone` | candle (66), quadrant (68) |
| 12 | bring the jar of sunbeams back to the inventor | No | 100 / 20 | 42 | `start inventor` | jar (74) |
| 13 | learn the language of the Houyhnhnms | No | 100 / 20 | 51 | `start master` | notebook (6) |
| 14 | build the canoe | No | 150 / 30 | 55 | `start canoe` | oak (88), sealskins (80), tallow (86) |

### 5.5 Shut ways

| From | To | Opened by | Command in help | Message when shut (the tests check the second one) |
| :- | :- | :--- | :--- | :--- |
| 19 the Far Beach of Blefuscu (out) | 20 | the sail (33) | `open boat` | "You can't go that way. The boat has oars, but it has no sail, and the sea is very wide. Carry a sail, type open boat, then go out." |
| 36 the Rocky Islet (up) | 37 | the handkerchief (60) | `open chain` | "You can't go that way. The people on the flying island look down at you, but they are lost in thought and do not see you. Wave your handkerchief: carry it, type open chain, then go up." |
| 55 the Quiet Cove (out) | 56 | the paddle (89) | `open canoe` | "You can't go that way. The canoe floats, but you cannot move it without something to row with. Carry the paddle, type open canoe, then go out." |

### 5.6 Dark places

| Place | Light | Where the light is | Command |
| :--- | :--- | :--- | :--- |
| 3 (the Hold of the Old Hulk) | the ship's lantern (1) | your House in Redriff (1) | `turn lantern` |
| 40 (the Astronomers' Cave) | the wax candle (66) | the Mathematicians' Gallery (38) | `turn candle` |

### 5.7 Bonus drops (+50 saved points each)

- The purse of two hundred sprugs (25, from the Inner Court of the Palace in Lilliput) dropped in your House (1).
- The red diamond (77, from the Harbour of Luggnagg) dropped in your House (1).

### 5.8 Walkthroughs

All walkthroughs start on the Redriff Quay (2). The tests first walk there from the random start place:

| Start | Route to the Redriff Quay |
| :- | :--- |
| 1 | s |
| 2 | (none) |
| 23 | n, e, e, s, s, in, up, e |
| 36 | e, s, s, in, e |

| # | Commands |
| :- | :--- |
| 1 | se, s, e, e, ne, e, e, get sail, n, get flock, open boat, out, e, e, start keeper |
| 2 | s, s, n, n, e, e, up, get stings, down, nw, get tooth, se, s, s, in, up, e, w, start curator |
| 3 | sw, s, get handkerchief, open chain, up, n, get chart, s, down, s, s, in, e, w, n, start mapseller |
| 4 | ne, s, e, n, e, get oatcake, w, s, e, n, get paddle, s, w, s, open canoe, out, e, n, e, start horses |
| 5 | se, s, get pistols, e, get scimitar, w, n, start officers |
| 6 | se, s, get hat, e, e, n, e, start fire |
| 7 | se, s, e, e, e, get cables, w, get hooks, ne, get spectacles, e, start fleet |
| 8 | s, s, n, n, e, get sticks, e, e, start spinet |
| 9 | s, s, n, n, e, e, up, get hairs, down, nw, get stubble, se, n, start queen |
| 10 | s, s, n, n, get needle, e, e, s, start wasps |
| 11 | sw, s, get handkerchief, open chain, up, n, get candle, s, e, get quadrant, w, in, turn candle, start lodestone |
| 12 | sw, s, e, e, get jar, w, n, start inventor |
| 13 | n, get lantern, s, down, turn lantern, get notebook, up, ne, s, e, n, start master |
| 14 | ne, s, get sealskins, e, e, n, get oak, s, w, n, e, get tallow, w, s, s, start canoe |
| Bonus: purse bonus | se, s, e, e, n, get purse, s, ne, e, e, get sail, n, open boat, out, e, n, drop purse |
| Bonus: diamond bonus | sw, s, e, s, s, get diamond, in, e, n, drop diamond |

---

## 6. Files to add and change

### 6.1 New data files

Copy the six data drafts (see Attachments) to `../shared/common/src/commonMain/composeResources/files`. Main values:

- `gulliver.csv`: Title `The Adventures of Gulliver`, places file `gulliverplaces`, objects file `gulliverobjects`, goals file
  `gullivergoals`, maximum objects `5`, savefile `gulliver`, helpfile `gulliver.md`, start places `"1,2,23,36"`.
- `gulliver.json`: a copy of `oz.json` with the Gulliver names, `menuTitle` "Gulliver", the description, the greeting
  and `startPlaces` [1, 2, 23, 36].
- `gulliver.md`: the structure of `oz.md`: story, tips (the one-way ships, the four ways home, `turn lantern` /
  `turn candle`, `open boat`, `open chain`, `open canoe`, the four people in England who want proof, an example
  `start officers`), the world, commands, multi-player and the disclaimer as the last line.

### 6.2 Code wiring (5 files)

`drafts/wiring.patch` has all five changes (made at `c6cf425`; applies cleanly at `ca465f9`). Each change goes right after the matching Oz line:

1. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt`
   - In `installFiles()`, after the `// oz` block (lines 91-97, `installFile("oz.md")`), add an empty line and a
     `// gulliver` block that installs `gulliver.json`, `gulliver.csv`, `gullivergoals.csv`, `gulliverobjects.csv`,
     `gulliverplaces.csv` and `gulliver.md`.
   - In `getGenreForNickname()`, after `"oz", "ozsingle" -> GameGenre.ADVENTURE` (line 115 before the `installFiles()`
     edit, line 123 after), add `"gulliver", "gulliversingle" -> GameGenre.ADVENTURE`.
   - At the end of the file, add `defaultGulliverGame` and `defaultGulliverGameSingle`: copies of `defaultOzGame` and
     `defaultOzGameSingle` with `gameName` / `nickName` / `saveFilePrefix` `gulliver` and `gulliversingle`, `title`
     "The Adventures of Gulliver\nMulti Player" / "…\nSingle Player", `menuTitle = "Gulliver"`, `greeting = "Hoist the
     sails! A strange land is waiting!"`, `description = "From Jonathan Swift's book of 1726: Lemuel Gulliver, a
     ship's surgeon, sails to Lilliput, where the people are six inches tall, to Brobdingnag, the land of the giants,
     to Laputa, the flying island, and to the country of the wise horses. Find your way home from each land, and bring
     back proof of your story."`, `about = "The Adventures of Gulliver\nFrom the 1726 book by Jonathan Swift.\nCreated in
     2026.\n"`, `startPlaces = listOf(1, 2, 23, 36)` and the six `gulliver*` file names.
2. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` (the `about` `when`, after the `"oz",
   "ozsingle"` line 489): `"gulliver", "gulliversingle" -> "The Adventures of Gulliver\nVersion 1.0\nFrom the 1726 book by
   Jonathan Swift."`
3. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/models/DefaultGameList.kt` (after `defaultOzGameSingle`,
   line 34): `…utils.defaultGulliverGame,` and `…utils.defaultGulliverGameSingle,`.
4. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt` (line 686): at
   the end of the long condition, after `|| game.nickName == "ozsingle"`, add
   `|| game.nickName == "gulliver" || game.nickName == "gulliversingle"`.
5. `../composeApp/src/wasmJsMain/kotlin/main.kt` (after `"oz.json", "oz.md",`, line 66): add
   `"gulliver.csv", "gulliverplaces.csv", "gulliverobjects.csv", "gullivergoals.csv",` and
   `"gulliver.json", "gulliver.md",`.

### 6.3 Icon

The file is `../shared/common/src/commonMain/composeResources/drawable/gulliver_boot.png` (Q1, D11). Resource name
`gulliver_boot`. Do not move, rename or change it.

1. Check the file:
   `python3 -B -c "from PIL import Image; im = Image.open('shared/common/src/commonMain/composeResources/drawable/gulliver_boot.png'); print(im.mode, im.size)"`
   prints `P (1024, 1024)`, and the file is about 100 KB (`101,951` bytes). It is already a palette PNG under 200 KB, so
   no size reduction is needed. (Only if the owner later replaces it with a much bigger file: make it smaller with 256
   colours as in §6.3 step 2 of `NUTCRACKER_GAME_PLAN.md`, keeping any backup **outside** the repository.)
2. In `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/utils/GameImageMapper.kt`:
   - After `import com.funhouse.shared.common.generated.resources.wizard_of_oz_tin_man` (line 38), add
     `import com.funhouse.shared.common.generated.resources.gulliver_boot`.
   - After `"oz", "ozsingle" -> Res.drawable.wizard_of_oz_tin_man` (line 81 before adding the import, line 82
     after), add `"gulliver", "gulliversingle" -> Res.drawable.gulliver_boot`.
   - Find both lines by their text, not by their numbers. Always put the Gulliver lines right after the Oz lines, also
     when Alice lines already follow them.
3. `tools/gulliver_guide.py` and `drafts/GULLIVER_GUIDE.md` already name `gulliver_boot` (`gulliver_boot.png`, Rev 6).
   Nothing to do.
4. Leave `../unused_drawables` alone (`gulliver_giant_and_ship.png`, `gulliver_toy_sailor.png`,
   `gulliver_voyage_ship.png`).

### 6.4 Tests

Copy `drafts/GulliverGameTest.kt` to
`../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/GulliverGameTest.kt`. §8 lists
what it checks.

### 6.5 Docs

Line numbers and counts are verified at commit `ca465f9`. Check them again before you edit.

| File | Change |
| :--- | :--- |
| `../feature/funhouse-engine-kotlin/GULLIVER_GUIDE.md` | New. Copy `drafts/GULLIVER_GUIDE.md`. |
| `../.agents/AGENTS.md` (`- **FunHouse Engine**:` bullet, line 27 at baseline and after 6.5; line 29 while the 0.4 `Active plan:` block is present) | "…*Nutcracker and the Mouse King*, and *The Wonderful Wizard of Oz*." → "…*Nutcracker and the Mouse King*, *The Wonderful Wizard of Oz*, and *The Adventures of Gulliver*." |
| `../.agents/AGENTS.md` | Phase 0 (step 0.4): after line 3 (`See .docs/HOW_IT_WORKS.md …`), add an empty line and the line `Active plan: .agents/GULLIVER_GAME_PLAN.md (new game The Adventures of Gulliver). It is a living document: read its status header, changelog and bug tracker before you continue the work, and update them as you go.` Phase 6 (step 6.5): remove both lines again. |
| `../.agents/TODO.txt` | Keep every line of the owner (22 lines at `ca465f9`, including line 3 `[ ]-Alice in wonderland game`, and the owner may change it). Line 2 is `[ ]-Gulliver's Travels game`: change it to `[x] The Adventures of Gulliver game (plan: .agents/GULLIVER_GAME_PLAN.md)` and move it to the end of the file, after `[x] The Wonderful Wizard of Oz game`. If the owner changed the line, only tick it. |
| `../.agents/GAME_IDEAS.md` | Lines 3-4: change `*Nutcracker and the Mouse King* (plan: \`.artifacts/NUTCRACKER_GAME_PLAN.md\`) and *The Wonderful Wizard of Oz* (plan: \`../.artifacts/OZ_GAME_PLAN.md\`).` to `*Nutcracker and the Mouse King* (plan: \`.artifacts/NUTCRACKER_GAME_PLAN.md\`), *The Wonderful Wizard of Oz* (plan: \`.artifacts/OZ_GAME_PLAN.md\`) and *The Adventures of Gulliver* (plan: \`.agents/GULLIVER_GAME_PLAN.md\`).`, and normalize `../.artifacts/OZ_GAME_PLAN.md` to `.artifacts/OZ_GAME_PLAN.md` on lines 13 and 23 so all plan paths in the file are relative to the repository root. Lines 8-9: change `as the Winnie,` / `Nutcracker and Oz plans did (§4 of each).` to `as the Winnie,` / `Nutcracker, Oz and Gulliver plans did (§4 of each).`. Line 35: change `**Gulliver's Travels**` to ``**Gulliver's Travels** *(built as *The Adventures of Gulliver*, `.agents/GULLIVER_GAME_PLAN.md`)*``. |
| `../.docs/HOW_IT_WORKS.md` line 4 | Add "; updated <date> (The Adventures of Gulliver game)" to the date note (after "(The Wonderful Wizard of Oz game)"). |
| `../.docs/HOW_IT_WORKS.md` lines 16-17 | Plain unbolded text: "45 game entries (`DefaultGameList.kt`, 44 on iOS)" → "47 game entries (`DefaultGameList.kt`, 46 on iOS)". "ten text adventures that several players can play together" → "eleven text adventures that several players can play together". Count again before you write it. |
| `../.docs/HOW_IT_WORKS.md` line 60 | "…Winnie's Hunny, Nutcracker, Oz" → "…Winnie's Hunny, Nutcracker, Oz, Gulliver" |
| `../.docs/HOW_IT_WORKS.md` line 114 | Plain unbolded text: "(138 files)" → "(144 files)" (+6). Count again: `python3 -B -c "import os; print(sum(not f.startswith('.') for f in os.listdir('shared/common/src/commonMain/composeResources/files')))"`. |
| `../.docs/HOW_IT_WORKS.md` line 139 | "…Nutcracker and the Mouse King and The Wonderful Wizard of Oz in" → "…Nutcracker and the Mouse King, The Wonderful Wizard of Oz and The Adventures of Gulliver in" |
| `../README.md` line 32 | After `  * *The Wonderful Wizard of Oz*` add `  * *The Adventures of Gulliver*`. |
| `about_en.md` … `about_pt.md` (`../shared/common/src/commonMain/composeResources/files`) | Line 22: change "Nutcracker and the Mouse King & The Wonderful Wizard of Oz" to "Nutcracker and the Mouse King, The Wonderful Wizard of Oz & The Adventures of Gulliver" in all 6 files (keep each language's own words around the list). After the Oz block (lines 59-61, before Lost Island), add the Gulliver block below. |

Gulliver blocks for the about pages (keep the empty line before and after; the book title stays in English):

- en:
  ```
  * **The Adventures of Gulliver**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Lemuel Gulliver and the other characters come from the book "Gulliver's Travels" (1726) by Jonathan Swift, which is in the public domain. The game does not use any film, cartoon, television series or illustrated edition. This game is not made, approved or sponsored by any film, television, animation or toy company.*
  ```
- de (heading like `**Das Spiel "The Wonderful Wizard of Oz"**`):
  ```
  * **Das Spiel "The Adventures of Gulliver"**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Lemuel Gulliver und die anderen Figuren stammen aus dem Buch "Gulliver's Travels" (1726) von Jonathan Swift, das gemeinfrei ist. Das Spiel verwendet keinen Film, keinen Zeichentrickfilm, keine Fernsehserie und keine illustrierte Ausgabe. Dieses Spiel wurde von keiner Film-, Fernseh-, Animations- oder Spielzeugfirma hergestellt, genehmigt oder gesponsert.*
  ```
- es:
  ```
  * **The Adventures of Gulliver**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Lemuel Gulliver y los demás personajes provienen del libro "Gulliver's Travels" (1726) de Jonathan Swift, que es de dominio público. El juego no usa ninguna película, dibujo animado, serie de televisión ni edición ilustrada. Este juego no ha sido creado, aprobado ni patrocinado por ninguna compañía de cine, televisión, animación o juguetes.*
  ```
- fr:
  ```
  * **The Adventures of Gulliver**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Lemuel Gulliver et les autres personnages viennent du livre "Gulliver's Travels" (1726) de Jonathan Swift, qui est dans le domaine public. Le jeu n'utilise aucun film, dessin animé, série télévisée ni édition illustrée. Ce jeu n'est ni créé, ni approuvé, ni parrainé par une compagnie de cinéma, de télévision, d'animation ou de jouets.*
  ```
- it:
  ```
  * **The Adventures of Gulliver**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Lemuel Gulliver e gli altri personaggi provengono dal libro "Gulliver's Travels" (1726) di Jonathan Swift, che è di pubblico dominio. Il gioco non usa alcun film, cartone animato, serie televisiva o edizione illustrata. Questo gioco non è stato creato, approvato o sponsorizzato da alcuna compagnia di cinema, televisione, animazione o giocattoli.*
  ```
- pt:
  ```
  * **The Adventures of Gulliver**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Lemuel Gulliver e os outros personagens vêm do livro "Gulliver's Travels" (1726) de Jonathan Swift, que está em domínio público. O jogo não usa nenhum filme, desenho animado, série de televisão ou edição ilustrada. Este jogo não foi criado, aprovado nem patrocinado por nenhuma companhia de cinema, televisão, animação ou brinquedos.*
  ```

Do not change `FUNHOUSEENGINE.md` (old, out of date), `dictionary.txt`, `../.agents/ALICE_GAME_PLAN.md`,
`.artifacts/alice_game/` (queued to run after Gulliver is done) or the files in `store/` (the owner edits the store
texts; `store/description_google.txt` and `store/short_description_google.txt` were committed in `ddaed61`).

---

## 7. Phases

### Phase 0: Baseline
- [x] 0.1 `git status --short`. At `ca465f9` (or a later commit that touches only this plan and `gulliver_game`),
      `shared/common/src/commonMain/composeResources/drawable/gulliver_boot.png` and the three
      `unused_drawables/gulliver_*.png` files are already committed (`ca465f9`). Do not change them. Record any
  uncommitted or untracked owner files and **preserve** them: never revert or delete them. Do not modify
      `.agents/ALICE_GAME_PLAN.md` or `.artifacts/alice_game/` (that plan runs after Gulliver is done). Then check for
  app/doc drift since `c6cf425` (the code base of verification run 1, §8):
      `git diff --stat c6cf425 HEAD -- . ':(exclude).artifacts' ':(exclude).agents' ':(exclude)shared/common/src/commonMain/composeResources/drawable' ':(exclude)unused_drawables' ':(exclude)store'`
      (empty at `ca465f9`). If it lists a file of §6.2, §6.3 or §6.5, run `git apply --check` (§6.2) and check the line
  numbers and counts of §6.3 and §6.5 again before Phase 1.
- [x] 0.2 `python3 -B .artifacts/gulliver_game/tools/gulliver_design.py` prints
      `OK: 56 places, 91 objects, 14 goals; all routes and walkthroughs pass`.
      `python3 -B .artifacts/gulliver_game/tools/gulliver_content.py` prints `OK: … (7866 words)`, and
      `python3 -B .artifacts/gulliver_game/tools/gulliver_guide.py` prints `OK: wrote …/GULLIVER_GUIDE.md`. The tools may
      not change the drafts (compare `md5 -q .artifacts/gulliver_game/drafts/*` before and after). Make sure
      `tools/__pycache__` does not exist.
- [x] 0.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`. Verify
      `12 classes, 140 tests, 0 failures` from the JUnit XML files:
      `python3 -B -c "import glob,xml.etree.ElementTree as ET; xs=sorted(glob.glob('feature/funhouse-engine-kotlin/build/test-results/desktopTest/TEST-*.xml')); rs=[ET.parse(x).getroot().attrib for x in xs]; print(len(xs),'classes,',sum(int(r['tests']) for r in rs),'tests,',sum(int(r['failures'])+int(r['errors']) for r in rs),'failures')"`.
      Restore the `.sav.json` files (§3, fact 14). Do not run `:composeApp:desktopTest` (an unrelated old failure in
      `DesktopUpdaterTest`, see the Nutcracker plan, 0.3).
- [x] 0.4 Add the Active plan line to `../.agents/AGENTS.md` (§6.5).

### Phase 1: Data files
- [x] 1.1 Copy the six data drafts to `../shared/common/src/commonMain/composeResources/files` (§6.1):
      `cp .artifacts/gulliver_game/drafts/gulliver*.csv .artifacts/gulliver_game/drafts/gulliver.json .artifacts/gulliver_game/drafts/gulliver.md shared/common/src/commonMain/composeResources/files/`
- [x] 1.2 `grep -c '%' shared/common/src/commonMain/composeResources/files/gulliver*` prints 0 for every file (exit
      code 1 is normal when all counts are 0; do not chain with `&&`).

### Phase 2: Code wiring
- [x] 2.1 Apply `drafts/wiring.patch`
      (`git apply --check .artifacts/gulliver_game/drafts/wiring.patch && git apply .artifacts/gulliver_game/drafts/wiring.patch`),
      or make the 5 changes of §6.2 by hand.
- [x] 2.2 `git diff --stat` shows the 5 code files, plus the Phase 0.4 `../.agents/AGENTS.md` line, this plan (because of
  the ticked boxes) and any baseline owner edits recorded in 0.1.

### Phase 3: Tests
- [x] 3.1 `cp .artifacts/gulliver_game/drafts/GulliverGameTest.kt feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/GulliverGameTest.kt`
- [x] 3.2 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --tests "com.funhouse.funhouse_engine.GulliverGameTest" --console=plain`:
      `1 classes, 21 tests, 0 failures` (XML check of 0.3).
- [x] 3.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`:
      `13 classes, 161 tests, 0 failures` (XML check of 0.3).
- [x] 3.4 Restore the `.sav.json` files.

### Phase 4: Icon
- [x] 4.0 Owner: the icon is `gulliver_boot.png` in the drawable folder (Q1, D11, 2026-12-16). Leave
      `../unused_drawables` alone.
- [x] 4.1 Check the file (§6.3, step 1). No size reduction is needed.
- [x] 4.2 Map `gulliver_boot` in `GameImageMapper.kt` (§6.3, step 2).
- [x] 4.3 `./gradlew :composeApp:compileKotlinDesktop` passes.

### Phase 5: Docs
- [x] 5.1 `cp .artifacts/gulliver_game/drafts/GULLIVER_GUIDE.md feature/funhouse-engine-kotlin/GULLIVER_GUIDE.md`
- [x] 5.2 `../.agents/AGENTS.md` (`- **FunHouse Engine**:` bullet; line 29 while the 0.4 `Active plan:` block is present).
- [x] 5.3 `../.docs/HOW_IT_WORKS.md` (lines 4, 16-17, 60, 114, 139). Count the games and `composeResources/files` again.
- [x] 5.4 `../README.md`.
- [x] 5.5 The six `about_*.md` files (line 22 and the Gulliver block). Run
      `grep -c "The Adventures of Gulliver" shared/common/src/commonMain/composeResources/files/about_*.md`: each of
      the 6 files prints 2.
- [x] 5.6 `../.agents/TODO.txt` (keep every owner line; tick and move the Gulliver line).
- [x] 5.7 `../.agents/GAME_IDEAS.md` (§6.5: built-games line, §4 plans line, Gulliver marked built).
- [x] 5.8 `git grep -n "Wonderful Wizard of Oz" -- '*.md' '*.txt'`: every doc line that lists the engine games also
  lists Gulliver (short name `Gulliver` on `../.docs/HOW_IT_WORKS.md` line 60; full title elsewhere) — except the Oz
  guide (`feature/funhouse-engine-kotlin/OZ_GUIDE.md`), `oz.md`, the Oz about blocks, `.agents/ALICE_GAME_PLAN.md`
      (which already lists Gulliver), this plan, the files under `.artifacts/` (`.artifacts/OZ_GAME_PLAN.md`,
      `.artifacts/NUTCRACKER_GAME_PLAN.md`, `.artifacts/oz_game/`) and the files in `store/` (owner, §6.5).

### Phase 6: Desktop verification (agent)
- [x] 6.1 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`: `13 classes, 161 tests, 0 failures`.
      Restore the `.sav.json` files.
- [x] 6.2 `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` passes.
- [x] 6.3 → skipped on this Mac, moved to owner step 7.9 (`./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64 --console=plain`
      reported `linkDebugFrameworkIosSimulatorArm64 SKIPPED` on this Intel Core i9 Mac and produced no framework, §3 fact 19).
- [x] 6.4 → moved to owner step 7.8 (no desktop GUI screenshot/click tool available). Play on desktop: start the
      app in the background with `./gradlew :composeApp:run` (window title "FunHouse") and check:
      - "Gulliver" shows once in the **Advent** category (single player) and once in the **Multip** category (multi
        player), each with the `gulliver_boot` icon. The label fits under the icon. (Cards are sorted by `title`,
        `"The Adventures of Gulliver…"`, so `"Gulliver"` appears near the bottom under **T**, right before `"OZ"`,
        rather than under **G**.)
      - Single player: (enter a player handle first if asked) `"Welcome to The Adventures of Gulliver!"`, the `gulliver.csv`
        description, `"Your goal is to …"`, `"Would you like instructions?"`, and (after `no`) `"You are …"` show.
      - `help` shows `Available commands:`. The navigation-bar **Help** button (`?` icon, not the command-grid shortcut)
        renders `gulliver.md` (its back arrow resumes the game). `about` shows
        `"The Adventures of Gulliver / Version 1.0 / From the 1726 book by Jonathan Swift."`.
      - Walk to the Redriff Quay (§5.8) and play walkthrough 5 (the Emperor's search) and walkthrough 12 (the jar of
        sunbeams). `score` goes up.
      - On the Rocky Islet, try `up` without the handkerchief: the shut-way message shows.
      - On a ship's deck, try `n`: `"You cannot go in that direction"` (the ships are one way).
      - The navigation-bar **About** button (game icon, not the command-grid shortcut) shows the `gulliver_boot` icon,
        `"The Adventures of Gulliver / From the 1726 book by Jonathan Swift. / Created in 2026."` and
        `funhouselicense.txt` (its back arrow resumes the game).
      - **Info** shows the Gulliver credit in English (all 6 languages were checked as text in 5.5).
      - Multi player: **Host a new game** starts with `"Welcome to The Adventures of Gulliver!"` and shows the
        `Hosting · <ip>:8082 · 1 player` subtitle.
      - Close the window, then restore the `.sav.json` files.
- [x] 6.5 Remove the `Active plan:` line from `../.agents/AGENTS.md` (§6.5). Restore the `.sav.json` files.
      `git status --short` shows only the modified and added app/doc files of §6, this plan, and any baseline owner
  files recorded in 0.1. Nothing is staged (`git diff --cached --name-only` is empty).
- [x] 6.6 Update the status header and §11. Make sure every Phase 6 box is ticked (6.3 and 6.4 may say "moved to
  owner step 7.x"). Tell the owner what is ready to review, which owner steps of Phase 7 are open, and that the
  Alice plan (`../.agents/ALICE_GAME_PLAN.md`) can start next. Do not start it yourself.

### Phase 7: Owner steps
- [x] 7.1 Owner: answer Q1 (icon). Done 2026-12-16: `gulliver_boot.png` (D11, committed in `ca465f9`).
- [ ] 7.2 Owner: web tests (`./devserver`, then play Gulliver in the browser).
- [ ] 7.3 Owner: read the texts (`gulliver*.csv` and `gulliver.md`; before Phase 1, the same files in `drafts/`).
- [ ] 7.4 Owner: trademark search (Q2, D9).
- [ ] 7.5 Owner: update the store texts in `../store` if wanted (in `store/description_google.txt`, bump the game counts
  on lines 1 and 6 and add `The Adventures of Gulliver` to the `Timeless Story Adventures` list on line 8; in
      `store/short_description_google.txt`, bump the game count on line 1).
- [ ] 7.6 Owner: review the diff, bump the version (`../gradle/libs.versions.toml`, `iosApp/project.yml`, and
      `.docs/published_versions.md` when publishing), commit.
- [ ] 7.7 Owner: on the iPhone, open the game once and check that the label "Gulliver" and the icon look right.
- [ ] 7.8 Owner: only if the agent could not do 6.4. Do the checks of 6.4.
- [ ] 7.9 Owner: only if 6.3 was skipped (§3, fact 19). On an Apple Silicon Mac, run
      `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` and check that the task is not `SKIPPED` and that
      `composeApp/build/bin/iosSimulatorArm64/debugFramework/composeApp.framework` exists (or build the app in Xcode,
  see `../README.md`).

---

## 8. Test plan

`GulliverGameTest.kt` (desktop, `kotlin.test`, uses `defaultGulliverGameSingle` and
`engine.start("gulliversingle", isMultiplayer = false)`):

| Test | Checks |
| :--- | :--- |
| `testGulliverDataFilesAreConsistent` | 56 places, 91 objects, 14 goals; title "The Adventures of Gulliver"; start places [1, 2, 23, 36]; numbers 1..N; every exit goes to a real place; two dark places, each with a get,turn light and a dark text; three shut ways, each with a message and an object that opens it; nicknames are unique and not parser words; `boat`, `sail`, `chain`, `handkerchief`, `canoe`, `paddle`, `lantern`, `candle` and `officers` exist; one mission per room, `start` only, on a startable object in that room, with items that can be carried; four finish missions; no `%` in any text; no "yahoo" in the title, a place name, an object name or a nickname (D8). |
| `testNoWordsFromOtherAdaptations` | None of the §4 words is in the six data files. |
| `testMission…` (14 tests) | Each walkthrough of §5.8. The test starts the game, reads the random start place, walks to the Redriff Quay, then sends the commands. It checks: no parser error, one "Ok. You got it." per `get`, and the mission text (owner or non-owner) shows. |
| `testShutWayDarkPlaceMissingItemsAndAbout` | The Hold with no light shows the dark text; `up` on the Rocky Islet shows the shut-way message; `open chain` with nothing carried shows "You are not ready for this action."; `start inventor` without the jar shows the hint; `about` shows "The Adventures of Gulliver\nVersion 1.0". |
| `testOfficersWithoutWeaponsGiveAHint` | The pistols alone at the Old Temple give the hint about the weapons, and the mission does not complete. |
| `testReadTheMapTheChartAndTheWordFrame` | `read map`, `read chart` and `read frame` print their texts. |
| `testPurseGivesSavedPoints` | Bonus drop 1 adds 50 saved points. |
| `testDiamondGivesSavedPoints` | Bonus drop 2 adds 50 saved points. |

Not covered by a test (random start place): a start in the Giant Cornfield or on the Rocky Islet is covered only when
the random start picks it. The design simulator checks all four routes to the quay.

Verification run 1 on 2026-12-16 (throwaway worktree at `c6cf425` in the session scratchpad, on Rev 1 before the D10
title rename in `263381b`, with the five code changes of §6.2, the six data drafts and `GulliverGameTest.kt`; no icon,
no docs):
- `gulliver_design.py` prints `OK: 56 places, 91 objects, 14 goals; all routes and walkthroughs pass`.
  `gulliver_content.py` prints `OK: … (7866 words)`. No `%` and no §4 word in the six data drafts. Running the three
  tools again does not change any draft (MD5), and no `tools/__pycache__` is made.
- Gulliver tests: 21/21. All engine tests: 161/161 in 13 classes (140 in 12 before). The tests changed the two
  `.sav.json` files (§3, fact 14); they were restored.
- The first Android build in the worktree stopped with "SDK location not found", because `../local.properties` is not
  tracked. After a copy from the live checkout (§3, fact 18), `:composeApp:compileDebugKotlinAndroid
  :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :composeApp:linkDebugFrameworkIosSimulatorArm64`
  pass (2 min 14 s, Apple Silicon).
- `git apply --check .artifacts/gulliver_game/drafts/wiring.patch` passes on the live tree at `c6cf425`.
- Not verified: 6.4 (interactive desktop play), the icon (Q1) and the docs of Phase 5. The worktree was removed.

Re-check 2 on 2026-12-16 (live tree at `1dc391e`, after `263381b` renamed the title to "The Adventures of Gulliver"
and `1dc391e` added the Alice plan and moved `OZ_GAME_PLAN.md`):
- `gulliver_design.py`, `gulliver_content.py` (`7866 words`) and `gulliver_guide.py` pass and leave `git status --short`
  empty (zero diff on `drafts/*`, no `tools/__pycache__`). All 56 place descriptions match their exit directions.
- `git apply --check .artifacts/gulliver_game/drafts/wiring.patch` passes cleanly at `1dc391e`.
- All §6.2, §6.3 and §6.5 line numbers and counts (`45` entries in `DefaultGameList.kt`, `44` on iOS, `138` files in
  `composeResources/files`, `12` test classes in `../feature/funhouse-engine-kotlin`) match `1dc391e`.
- Full Gradle tests and platform builds on the D10 title were not run in Re-check 2 (done in Verification run 3).

Verification run 3 on 2026-12-16 (Rev 4 review; live tree at `e204df1` for the checks, and a throwaway worktree at
`e204df1` in the session scratchpad for Gradle, with the five code changes of §6.2, the six data drafts and
`GulliverGameTest.kt`; no icon, no docs; Intel Core i9 Mac):
- `git diff --stat c6cf425 HEAD` with the exclusions of step 0.1 is empty: no app or doc file changed since
  verification run 1.
- The three tools pass (`OK: 56 places, 91 objects, 14 goals; all routes and walkthroughs pass`; `7866 words`) and do
  not change any draft (MD5); no `tools/__pycache__`. `git apply --check` of `drafts/wiring.patch` passes.
- All §6.2, §6.3 and §6.5 line numbers and counts match `e204df1` (`45` entries, `44` on iOS, `138` files, `12` test
  classes, 22 lines in `../.agents/TODO.txt`). `defaultGulliverGame` / `defaultGulliverGameSingle` in the patch have the same
  fields as the Oz entries. No other file wires Oz (iOS installs files through `installFiles()`; no other test
  counts the games).
- All engine tests on the D10 title: **13 classes, 161 tests, 0 failures** (2 min 41 s). The two `.sav.json` files
  changed (§3, fact 14) and were restored.
- `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` pass
  (1 min 58 s, with `../local.properties` copied, §3, fact 18).
- `:composeApp:linkDebugFrameworkIosSimulatorArm64` printed `BUILD SUCCESSFUL` in 9 s, but the task was `SKIPPED`
  ("targets cannot be built on this machine and are disabled: iosArm64, iosSimulatorArm64") and no framework was
  made (§3, fact 19; §12, B2). iOS is **not** verified on the D10 title.
- Not verified: 6.4 (interactive desktop play), iOS, the icon (Q1) and the docs of Phase 5. The worktree was removed.

Re-check 4 on 2026-12-16 (Rev 5 review; live tree at `268c9f0`, plus a temporary copy for tool MD5 and sequential patch
checks):
- Only `268c9f0` (Rev 4 of this plan) landed after `e204df1`; `git diff --stat c6cf425 HEAD` with the exclusions of
  step 0.1 is empty.
- All three Python tools pass (`56 places, 91 objects, 14 goals`; `7866 words`) with 100% MD5 parity on `drafts/*` and
  no `tools/__pycache__`. All 56 place descriptions (plus dark and shut-way texts) match their exit directions.
- `git apply --check` of `drafts/wiring.patch` passes at `268c9f0`, and `alice_game/drafts/wiring.patch`
  applies cleanly on top of it; all §6.2, §6.3 and §6.5 line numbers, counts and Alice handoff strings match `HEAD`.

---

## 9. Risks

| Risk | What to do |
| :--- | :--- |
| A trademark on "GULLIVER", "GULLIVER'S TRAVELS" or "THE ADVENTURES OF GULLIVER" in class 9, 28 or 41, or on "LAPUTA". | The title is not the book's own title (D10), and it is also the title of the 1968 Hanna-Barbera series (§4). Trademark search before release (Q2, D9). If the search finds a problem, a different title (for example "The Travels of Lemuel Gulliver", or the book's own title) needs only changes in `gulliver_content.py`, `gulliver.json`, the wiring and the docs. "Laputa" is a place name only. |
| The icon copies the look of a film or cartoon by accident. | `gulliver_boot.png` is an original drawing of Gulliver's boot tied down with ropes and pegs by a Lilliputian, from the book (D11). |
| "Yahoo" shows up in a name by a later text change. | `gulliver_content.py` refuses it, and `testGulliverDataFilesAreConsistent` checks it (D8). |
| The shut ways open for all players (engine rule). | Accepted, as in the other engine games. |
| Four finish missions can end multi-player games early. | Accepted engine rule. If the owner wants longer games, change one finish mission to "n" (§10). |
| The ships are one way, so a player who boards the wrong ship must finish that voyage to come home. | Accepted: the quay text and the help say so. Each way home needs at most one item (the sail or the paddle), and two lands need none. |
| The texts (about 7866 words) are new and the owner has not read them yet. | Phase 7.3. Change texts in `tools/gulliver_content.py` (§10). |
| The game count in HOW_IT_WORKS changes when other games are added. | Count again in Phase 5. |
| Tests change the `.sav.json` files. | Restore them after each run (§3, fact 14). |
| On an Intel Mac, step 6.3 ends with `BUILD SUCCESSFUL` but builds no iOS code (§3, fact 19). | Step 6.3 checks for `SKIPPED` and for the framework. If the task was skipped, the iOS build goes to the owner (7.9). |
| A change to the Gulliver wiring or to the §6.5 doc texts (for example a new title after the trademark search) breaks the Alice plan, whose patch and doc steps expect them (§3, fact 20). | Make §6.2 and §6.5 exactly as written. If a change is needed, stop and tell the owner, so the Alice plan is updated too. |

---

## 10. How to change the design

1. Change `tools/gulliver_design.py` (map, objects, missions, walkthroughs) or `tools/gulliver_content.py` (texts).
2. Run `python3 -B .artifacts/gulliver_game/tools/gulliver_design.py`. It must print `OK`. It simulates every
   walkthrough with the engine rules of §3.
3. Run `python3 -B .artifacts/gulliver_game/tools/gulliver_content.py`. It writes the master CSV and the three data CSV
   drafts and checks the column counts with a copy of the engine's CSV parser, `%`, the forbidden words and the
   "Yahoo" rule. Then run `python3 -B .artifacts/gulliver_game/tools/gulliver_guide.py`. Make sure `tools/__pycache__`
   does not exist.
4. If a walkthrough, a message or a count changed, change `drafts/GulliverGameTest.kt`, `drafts/gulliver.md`,
   `drafts/gulliver.json` and the tables in §5 (`gulliver_design.py --md`).
5. If the app files exist already (after Phase 1), copy the new drafts over them and run Phase 3 again.
6. Add a line to §11.
7. If the change touches the wiring (§6.2), the doc texts (§6.5), the title, the menu label, the nicknames or the
   test counts, the Alice plan is out of date too (§3, fact 20). Do not change `../.agents/ALICE_GAME_PLAN.md` or
   `.artifacts/alice_game/` yourself: tell the owner what changed, and write it in §11.

After Phase 6, the files in the app are the source. If someone changes them directly, the tools are out of date:
note it in §11.

---

## 11. Changelog

| Rev | Date | Change |
| :- | :--- | :--- |
| 1 | 2026-12-16 | Plan created after the owner accepted the plot and the locations and answered the six questions (D1-D9). Design, texts and drafts made with the tools of `gulliver_game` (copied from the Oz tools: four finish missions, three shut ways, two dark places). Changes from the proposal: 56 places instead of about 46 (one deck and one transit place per voyage, DD4); 14 missions instead of about 12 (DD8); start places in England, Brobdingnag and Laputa, not on all four shores (DD9). Verified in a throwaway worktree at `c6cf425` (§8). No app file changed. |
| 2 | 2026-12-16 | Owner request: the game title is "The Adventures of Gulliver" (D10). Changed the title in `gulliver_content.py` (`TITLE`), `gulliver_design.py`, `gulliver_guide.py`, `gulliver.json`, `gulliver.md`, `wiring.patch` (Utils.kt titles and about, GengameKotlin.kt about), `GulliverGameTest.kt`, and in §6 (docs, about pages in 6 languages) and §7 (play check). Re-ran the three tools. The book is still named *Gulliver's Travels* where the texts give the source. §4, Q2, D9 and §9: the 1968 Hanna-Barbera series has the same title; its title is added to the trademark search. Menu label, file names and nicknames do not change. |
| 3 | 2026-12-16 | Plan reviewed and synced at `1dc391e` (after `ddaed61` committed Rev 1, `gulliver_game/`, `../.agents/TODO.txt` and `store/*`; `263381b` committed Rev 2; and `1dc391e` added `ALICE_GAME_PLAN.md` and `alice_game/`, moved `.artifacts/OZ_GAME_PLAN.md`, updated `GAME_IDEAS.md`, and made an unlogged path edit to lines 124 and 676-678 of this plan). Fixed `../.artifacts/OZ_GAME_PLAN.md` to repo-root-relative `.artifacts/OZ_GAME_PLAN.md` in §3 and updated `5.8` exclusions for `.agents/ALICE_GAME_PLAN.md` and `.artifacts/`. Updated §6.5 `GAME_IDEAS.md` instruction to match line 4's current `../.artifacts/OZ_GAME_PLAN.md` text and normalize lines 4, 13 and 23 to `.artifacts/OZ_GAME_PLAN.md`. Fixed `6.4` card sort note (`"Gulliver"` sorts by `title`, `"The Adventures of Gulliver…"`, under **T** before `"OZ"`, not **G**). Synced Status, Attachments, §6.2 (`Utils.kt` post-insert line shift 115 → 123), §6.5, `0.1` and `6.5` to `1dc391e`, noted that `ALICE_GAME_PLAN.md` runs after Gulliver and must not be touched, clarified that Verification run 1 ran pre-D10, and added Re-check 2 to §8. No design, text or draft changed. |
| 4 | 2026-12-16 | Plan reviewed at `e204df1` (only Rev 3 of this plan landed after `1dc391e`; no app code changed since `c6cf425`). Added Verification run 3 to §8: tools, patch, line numbers and counts match; 161/161 engine tests in 13 classes and the Android, Desktop and WasmJs builds pass on the D10 title. Found that on the owner's Intel Mac the iOS link task is `SKIPPED` but Gradle still says `BUILD SUCCESSFUL` (B2): added §3 fact 19, a stricter step 6.3 (check for `SKIPPED` and for the framework), owner step 7.9 and a §9 risk. Added §3 fact 20, a §9 risk and §10 step 7: the Alice plan depends on the exact §6.2 wiring, the §6.5 doc texts and the test counts of this plan. Steps 6.3 and 6.4 now say how to tick a box that moves to the owner (the Alice plan's step 0.1 needs all Phase 6 boxes ticked), and 6.6 tells the owner that the Alice plan can start next. §6.3 step 2: find the icon lines by text, not by number. Synced the status header, Attachments, §6.2, §6.5 and step 0.1 to `e204df1`. No design, text or draft changed. |
| 5 | 2026-12-16 | Plan reviewed and synced at `268c9f0` (only Rev 4 of this plan landed after `e204df1`). Fixed the expected ship-deck blocked-direction output in `6.4` (`"You cannot go in that direction"` from `GengameKotlin.cantGo(false)`, not `"You can't go that way"`), and disambiguated the navigation-bar **Help** (`?` icon) and **About** (game icon) buttons from the command-grid shortcuts on `TextGamePlay`. Closed deferred Phase 4 gaps: checked `[a-z][a-z0-9_]*` drawable resource naming in §6.3 step 1 / `4.1`, added explicit `python3 -B` and no-`tools/__pycache__` check in §6.3 step 3 (since `../.gitignore` does not ignore `__pycache__`), and added post-Phase 6 multi-target build and close-out checks to `4.3`. Moved the `about_*.md` CLI `grep -c` check from GUI step `6.4` to `5.5` so it runs even when `6.4` moves to `7.8`. Updated `7.5` to match the prose and counts in `store/description_google.txt` and `store/short_description_google.txt` (`ddaed61`), noted `grep -c '%'` exit code 1 in `1.2`, and added Re-check 4 (including sequential Gulliver + Alice `wiring.patch` check) to §8. No design, text or draft changed. |
| 6 | 2026-12-16 | Q1 answered by the owner: the icon is `gulliver_boot.png` in `../shared/common/src/commonMain/composeResources/drawable` (`P`, 1024 × 1024, 100 KB; committed in `ca465f9` along with Rev 5 and three unused options in `unused_drawables/`; D11). Synced baseline commit references to `ca465f9` and updated the status header, §1, §2 (D11, Q1), §6.3 (exact `gulliver_boot` import and mapping; no size reduction needed), Phase 0.1, Phase 4 (4.0 ticked), 6.4, 7.1 (ticked) and §9. Updated `tools/gulliver_guide.py` and `drafts/GULLIVER_GUIDE.md` to name `gulliver_boot` (`gulliver_boot.png`). |
| 7 | 2026-12-16 | Executed Phases 0-6 on top of `ca465f9`: baseline verified (`12 classes, 140 tests, 0 failures`, tools `OK` with identical `drafts/*` MD5s); 6 data files copied (`grep -c '%'` = 0); `wiring.patch` applied cleanly to all 5 code files; `GulliverGameTest.kt` added (`21/21` Gulliver tests, `161/161` total engine tests in 13 classes); `gulliver_boot.png` (`P`, 1024 × 1024, 100 KB) mapped in `GameImageMapper.kt` and `:composeApp:compileKotlinDesktop` passed; `GULLIVER_GUIDE.md`, `../.agents/AGENTS.md`, `.docs/HOW_IT_WORKS.md` (47 entries / 46 iOS / eleven multiplayer / 144 files), `README.md`, `.agents/TODO.txt`, `.agents/GAME_IDEAS.md` and all six `about_*.md` files (`grep -c` = 2 each) updated; Phase 6.1 tests (`13 classes, 161 tests, 0 failures`) and Phase 6.2 builds (`compileDebugKotlinAndroid`, `compileKotlinDesktop`, `compileKotlinWasmJs`) passed. Step 6.3 (`linkDebugFrameworkIosSimulatorArm64`) was `SKIPPED` on this Intel Core i9 Mac (no framework built) and moved to owner step 7.9; step 6.4 (interactive desktop play) was moved to owner step 7.8 (no desktop GUI screenshot/click tool). `.sav.json` files restored and `Active plan:` line removed from `.agents/AGENTS.md`. Nothing staged or committed. |

---

## 12. Bug tracker

| ID | Date | Phase | Symptom | Cause | Fix | Status |
| :- | :--- | :- | :--- | :--- | :--- | :--- |
| B1 | 2026-12-16 | Plan (§8) | Android build in a throwaway worktree: "SDK location not found". | `../local.properties` is not tracked, so a new worktree does not have it. | Copy `../local.properties` from the live checkout into the worktree (§3, fact 18). Not an app bug. | Fixed |
| B2 | 2026-12-16 | Plan (§8, run 3) | `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` prints `BUILD SUCCESSFUL` on the owner's Intel i9 Mac, but no framework is made. | Kotlin/Native disables `iosArm64` and `iosSimulatorArm64` on this Mac and marks the task `SKIPPED`; the app has no `iosX64` target. Not an app bug. | Step 6.3 now checks for `SKIPPED` and for the framework; a skipped build goes to owner step 7.9 (§3, fact 19). | Fixed in the plan |
