# Alice's Adventures in Wonderland: a new FunHouse engine game (living plan)

**Status (Rev 6, 2026-12-17):** Phases 0–6 executed on `37d4a82` (`HEAD` on `main`). All Alice data files (6), code
wiring (5 files), unit tests (`AliceGameTest.kt`, 22 tests), icon mapping (`alice_white_rabbit` in `GameImageMapper.kt`),
developer guide (`ALICE_GUIDE.md`), project docs, and six localized `about_*.md` credits are in place (unstaged, not
committed). Verified: `14 classes, 183 tests, 0 failures` on `:feature:funhouse-engine-kotlin:desktopTest --rerun`,
`:composeApp:assembleDebug`, `:composeApp:compileKotlinDesktop`, `:composeApp:compileKotlinWasmJs`, and
`:composeApp:linkDebugFrameworkIosSimulatorArm64` (not `SKIPPED`, `composeApp.framework` exists on Apple Silicon).
Step 6.4 (interactive desktop play) was moved to owner step 7.8 (no desktop GUI screenshot/click tool available).
Next: Phase 7 (owner review and steps 7.3–7.8; 7.1 and 7.2 are done, 7.9 is not needed since 6.3 ran on Apple Silicon).

**Decisions:** the owner first did not answer the six questions of the proposal, so the agent used its recommended
answers (D4-D9). The owner then confirmed all of them ("Keep the defaults", Rev 2).
**Icon:** mapped in `GameImageMapper.kt` to `Res.drawable.alice_white_rabbit` (`alice_white_rabbit.png`, D11,
committed in `5949567`).
**Rights:** Lewis Carroll's two Alice books (1865, 1871) are in the public domain everywhere (§4). Later films, video
games and series are not used. Trademark search before release (Q2).
**Owner steps:** web tests, read the texts, trademark search, version bump, commit, iPhone check, and interactive desktop
play check (Phase 7, steps 7.3–7.8).

**Owner:** Luiz Valdetaro. **Rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).

All paths in this plan are relative to the FunHouse repository root (`~/valdetaro/FunHouse`), unless they start
with `~` or `/`. Run all shell commands from `~/valdetaro/FunHouse`. This plan is in `../.agents`; its attachments are in
`.artifacts/alice_game/`.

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

### Attachments (`alice_game`)

All files below are verified (§8). Copy them, do not type them again.

| File | Content | Goes to |
| :--- | :--- | :--- |
| `drafts/alice.csv` | Master file (9 lines) | `../shared/common/src/commonMain/composeResources/files/alice.csv` |
| `drafts/aliceplaces.csv` | 44 places + header (20 columns) | same folder, `aliceplaces.csv` |
| `drafts/aliceobjects.csv` | 80 objects + header (14 columns) | same folder, `aliceobjects.csv` |
| `drafts/alicegoals.csv` | 15 missions + header (15 columns) | same folder, `alicegoals.csv` |
| `drafts/alice.json` | Game descriptor | same folder, `alice.json` |
| `drafts/alice.md` | Player help (English) | same folder, `alice.md` |
| `drafts/AliceGameTest.kt` | 22 desktop tests | `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/AliceGameTest.kt` |
| `drafts/ALICE_GUIDE.md` | Map, missions and walkthroughs for developers | `../feature/funhouse-engine-kotlin/ALICE_GUIDE.md` |
| `drafts/wiring.patch` | The code changes of §6.2 for 5 files (verified cleanly at `5949567`) | apply with `git apply` |
| `tools/alice_design.py` | Design model and simulator of the engine rules | stays here |
| `tools/alice_content.py` | All CSV texts, CSV writer and validator | stays here |
| `tools/alice_guide.py` | Writes `drafts/ALICE_GUIDE.md` from the design model | stays here |

---

## 1. Goal and scope

Add a new text adventure, **Alice's Adventures in Wonderland**, to the FunHouse engine
(`../feature/funhouse-engine-kotlin`, `GengameKotlin`). It is like *Peter*, *Robin Hood*, *Winnie's Hunny*, *Nutcracker
and the Mouse King*, *The Wonderful Wizard of Oz* and *The Adventures of Gulliver*: CSV data files, a multi-player
entry (`alice`) and a single-player entry (`alicesingle`), help file, tests, docs and an about-page credit in 6
languages.

The story comes only from Lewis Carroll's books *Alice's Adventures in Wonderland* (1865) and *Through the
Looking-Glass, and What Alice Found There* (1871). No film, cartoon, video game, series or later edition is used. See
§4 for the rights rules.

Out of scope:
- Changes to the engine gameplay logic. Only the `about` text gets a new line.
- A localized help file. All engine games have English help only (`GameHelp.kt` has no language lookup).
- Drawing the icon. The owner made it (D11). This plan only maps it (Phase 4).
- The version bump (`versionCode` / `versionName`). The owner does it.
- Web tests and the store texts in `../store`. The owner does them (Phase 7).

---

## 2. Decisions

### 2.1 Owner decisions

The owner asked for the game, gave the label and asked for the plan. The owner did not answer the six questions of
the proposal at first (they pasted the plan instruction only), so D4-D9 were written as the agent's recommended
answers. The owner then confirmed all of them ("Keep the defaults", D10). They are marked "default, confirmed".

| # | Date | Decision |
| :- | :--- | :--- |
| D1 | 2026-12-16 | A new game, named by the owner **"Alice in Wonderland"**, safe from IP problems in the same way as Steam Boat, Peter, Winnie's Hunny, Robin Hood, Pinocchio, Nutcracker, Oz and Gulliver. |
| D2 | 2026-12-16 | The label under the icon is **`menuTitle = "Alice"`**. The owner makes the icon (Q1). |
| D3 | 2026-12-16 | The owner asked for the plot and the locations first. The agent proposed them (§5.1); the owner then asked for the plan. |
| D4 | 2026-12-16 | **Default, confirmed (question 1):** the game title is the book's own title, **"Alice's Adventures in Wonderland"**, not "Alice in Wonderland", which is the exact title of the Disney (1951) and Tim Burton (2010) films (§4). To use the owner's name instead, change `TITLE` in `tools/alice_content.py`, the titles in `drafts/alice.json` and `drafts/wiring.patch`, the test and the docs of §6.5 (§10). |
| D5 | 2026-12-16 | **Default, confirmed (question 2):** both books: Wonderland and Looking-Glass. |
| D6 | 2026-12-16 | **Default, confirmed (question 3):** two endings, one for each book: the trial (bring the tarts back) and Queen Alice's feast. |
| D7 | 2026-12-16 | **Default, confirmed (question 4):** the softer changes: the Caterpillar has no hookah; the Duchess's rough lullaby is left out; the Queen shouts "Off with her head!", but nobody is ever executed; the Walrus and the Carpenter are not used. The Duchess's baby still turns into a pig and trots away into the wood, as in the book. |
| D8 | 2026-12-16 | **Default, confirmed (question 5):** both endings keep the books' own waking (on the riverbank; in the armchair with Kitty). Unlike the Oz film's "it was a dream", this waking is in Carroll's books. |
| D9 | 2026-12-16 | **Default, confirmed (question 6):** trademark search before release for "ALICE IN WONDERLAND", "ALICE'S ADVENTURES IN WONDERLAND", "THROUGH THE LOOKING-GLASS" and "ALICE". See Q2. |
| D10 | 2026-12-16 | The owner confirmed D4-D9 ("Keep the defaults"). In particular, the title stays **"Alice's Adventures in Wonderland"**, not "Alice in Wonderland" (D1, D4). Q3 is closed. |
| D11 | 2026-12-17 | The owner chose the menu icon (Q1): **`alice_white_rabbit.png`** in `../shared/common/src/commonMain/composeResources/drawable` (resource `Res.drawable.alice_white_rabbit`, committed in `5949567`). The four other candidates in `unused_drawables/` (`alice_cheshire_cat.png`, `alice_hatter.png`, `alice_queen_of_hearts.png`, `alice_yellow_dress.png`, also committed in `5949567`) are not used; leave them alone. Q1 is closed. |

### 2.2 Design decisions (agent)

| # | Decision | Why |
| :- | :--- | :--- |
| DD1 | Names and things only from the two books: Alice, her sister, Dinah, Kitty and Snowdrop; the rabbit hole and the jar of orange marmalade, the White Rabbit, the hall of doors, the glass table, the tiny gold key, the DRINK ME bottle, the little door and the garden; the pool of tears, the Mouse, the Dodo, the Duck, the Lory, the Eaglet, the Caucus-race, the comfits and the thimble; W. RABBIT's house, Mary Ann, the gloves and the fan, Bill the Lizard; the puppy, the Caterpillar and the mushroom, the Pigeon; the Frog-Footman, the Duchess, the Cook, the pepper, the baby that turns into a pig; the Cheshire Cat; the March Hare, the Hatter, the Dormouse, the watch and the best butter, the treacle-well, the tree with a door; the gardeners Two, Five and Seven, the white roses, the Queen and King of Hearts, the croquet game with flamingos and hedgehogs, the Gryphon, the Mock Turtle, the Lobster Quadrille, the Knave of Hearts, the tarts, the jury with slates, "a pack of cards"; the looking-glass, Looking-Glass House, the live chessmen, "Jabberwocky" (first verse), the garden of live flowers, the Tiger-lily, the Red Queen and the running, the chess-board country, the railway carriage, the Guard, the Gnat, the wood where things have no names, the Fawn, Tweedledum and Tweedledee and the rattle, the crow, the White Queen and her shawl, "jam to-morrow", the Sheep's shop, the boat and the rushes, Humpty Dumpty and the un-birthday cravat, the Lion and the Unicorn and the Looking-glass cake, the White Knight, his box and his inventions, the Red Knight, the Eighth Square, the crown, the QUEEN ALICE archway, the feast and the pudding. | D1. |
| DD2 | Nicknames `alice` / `alicesingle`, files `alice*`, save prefix `alice`. No game or file is called `alice` yet (checked at `263381b`). | Like the label. |
| DD3 | Six regions: Home (1-6), Down the Rabbit Hole (7-14), The Duchess and the Tea Party (15-20), The Queen's Garden and Court (21-27), Looking-Glass House (28-31), The Chessboard (32-44). | The order of the books. |
| DD4 | Home is the hub. The Riverbank (1) is the start of all walkthroughs. From the meadow (2), `down` leads through the Rabbit Hole (7) to the Long Hall of Doors (8). From the house, the Drawing Room (5) leads `in` through the looking-glass. Every place has a way back, so every place can be reached from every start place. | The proposal said "about 55 places" in six regions. The design has 44: no filler places were needed for 15 missions. |
| DD5 | Three shut ways: the Long Hall of Doors (8) `e` (`open door`, the tiny key, object 15), the Drawing Room (5) `in` (`open mirror`, Kitty, object 10), the Eighth Square (43) `in` (`open archway`, the crown, object 77). `door`, `mirror` and `archway` are fixed objects in those places, so the help can say `open door`, `open mirror` and `open archway` (§3, fact 6). | Book: the golden key opens the little door (Wonderland, ch. 1 and 7); Alice holds Kitty and the glass melts away like a mist (Looking-Glass, ch. 1); the archway with the words QUEEN ALICE (Looking-Glass, ch. 9). "golden" is a parser word, so the key is "a tiny key of gold", nickname `key`. |
| DD6 | Two dark places: the Rabbit Hole (7) and the Sheep's Little Shop (36). One light for both: the candle (object 1, in the Kitchen, 6). | Book: "it was too dark to see anything" (the well); "a little dark shop" (the Sheep). Alice thinks about the flame of a candle (Wonderland, ch. 1). Players walk through the dark Rabbit Hole on the way to Wonderland; only the marmalade bonus needs the light there. |
| DD7 | Two finish missions (D6): the tarts to the King of Hearts in the Court of Justice (25), and the crown to the two Queens at Queen Alice's Feast (44). | The two books end with these scenes. |
| DD8 | Thirteen other missions (§5.4): one at home, six in Wonderland, six in the Looking-Glass world. | The proposal said "about 15". The Mock Turtle has no mission; his shore is a place to visit. The "egg" of the proposal became Humpty Dumpty's poem mission. |
| DD9 | Start places: 1 (the Riverbank), 5 (the Drawing Room), 13 (the Caterpillar's Mushroom), 30 (the Garden of Live Flowers). No route from them to the hub needs an item. | A start in each half of the game. The Lovely Garden and the feast are behind shut ways, so they are not start places. |
| DD10 | No get-able item is in a mission room except two book-canonical Wonderland items: the tiny key (15) in the Long Hall of Doors (8, mission 4) and the silver thimble (21) on the Shore of the Caucus-Race (10, mission 5). Bonus drops (the empty marmalade jar and the silver thimble, +50 each) go to the Hall of the House (4), which has no mission. | A `get` or `drop` in a mission room runs that mission's check (§3, fact 8). In rooms 8 and 10, `get` prints the White Rabbit's or the Dodo's hint (or completes that non-finishing mission if its items are already carried), which fits the scene; accepted, as Nutcracker DD11. Neither finish-mission room (25, 44) and no Looking-Glass mission room has a get-able item (`check_data()` in `tools/alice_design.py` enforces this). |
| DD11 | Maximum 5 objects carried. No walkthrough needs more than 4. | Same as the other story games. |
| DD12 | Greeting: "Curiouser and curiouser! A strange adventure is waiting!" | "Curiouser and curiouser" is Alice's own cry (Wonderland, ch. 2). |
| DD13 | Soft content (D7): nobody is hurt; the Queen's orders are never carried out ("They never executes nobody", says the Gryphon); the Cook only shakes pepper; the baby trots happily into the wood; the crow only frightens the Tweedles; the Knights' battle is over before Alice arrives. The forbidden-word list also blocks "hookah", "kill" and "beat him". | A children's game, as Oz DD15 and Gulliver DD13. |
| DD14 | Readable objects: the sister's book (`read storybook`), the DRINK ME bottle (`read bottle`), the looking-glass book with the first verse of "Jabberwocky" (`read poem`) and the archway (`read archway`). | Small jokes and hints. The poem is also the item of mission 13. |
| DD15 | Short phrases from the books, which are in the public domain: "Curiouser and curiouser", "Who are you?", "We're all mad here", "It was the best butter", "Off with her head!", "You're nothing but a pack of cards!", "Contrariwise", "jam to-morrow", "When I use a word…", "Hand it round first, and cut it afterwards", the first verse of "Jabberwocky". The old rhymes "The Queen of Hearts, she made some tarts" and "The Lion and the Unicorn" are folk rhymes. All other text is new. | Public domain. |
| DD16 | Five small additions that the books do not have, to make missions: the Hatter's watch lies under the Cheshire Cat's tree; the tarts are hidden under a bush in the garden; the ticket lies on the mat of the Looking-Glass Stairs; the gardeners' paint pot is empty and their brush is lost; the plum-cake sits on a dish by the last brook, left by the King's messenger. | The engine needs items to carry. Each one fits the scene in the book. |

### 2.3 Open questions

| # | Question | Who | Status |
| :- | :--- | :--- | :--- |
| Q1 | **Closed (D11): `alice_white_rabbit.png`.** Original question: the menu icon. Put a square PNG (1024 × 1024 is fine; a palette PNG keeps it small, about 100-150 KB) in `../shared/common/src/commonMain/composeResources/drawable` and tell the agent its name. It must be an original design: do not use the Disney look (a blue dress with a white apron and a black hair band together) or any film character design (§4). Safe subjects from the book: the little DRINK ME bottle with the tiny key, the Hatter's teapot with the Dormouse, a playing-card gardener with a paint brush. Tenniel's original drawings (1865, 1871) are in the public domain, but an original design is safer. | Owner | Closed 2026-12-17 (D11). Phase 4 no longer waits. |
| Q2 | Trademarks. Disney uses "Alice in Wonderland" for films and goods. Search before release (USPTO, EUIPO, UK IPO; classes 9, 28 and 41) for "ALICE IN WONDERLAND", "ALICE'S ADVENTURES IN WONDERLAND", "THROUGH THE LOOKING-GLASS" and "ALICE". | Owner | Accepted (D9, D10). Do the search in Phase 7. It does not block Phases 0-6. This plan is not legal advice. |
| Q3 | Confirm or change the defaults D4-D9 (title, both books, two endings, softer changes, the waking, the trademark search). | Owner | Closed: the owner confirmed all defaults (D10). |
| Q4 | Keep `alice_game/drafts` after the work is done? Recommended: yes, as for `oz_game` and `gulliver_game`. | Owner | Open. Does not block any phase. |

---

## 3. Engine facts and gotchas

These facts are from `GengameKotlin.kt`, `util/DatabaseLoader.kt`, the Oz and Gulliver plans (§3 of each) and the
verification run of §8. The Alice data follows all of them.

1. Every mission uses the verb `start`, and each room has at most one mission. The engine gives each player one
   random mission. The other missions give the non-owner points.
2. Places and objects are numbered 1..N with no gaps. Nicknames are unique, one lower-case word, and not parser words
   (`n`, `get`, `open`, `golden`, `old`, `small`, `iron`, `wooden`, …: see `RESERVED` in `tools/alice_design.py`).
   So the gold key is `key`, and its name is "a tiny key of gold". The parser compares whole words: `queen`,
   `queens`, `redqueen` and `whitequeen` are four different nicknames (Gulliver has `chain` and `chains`).
3. Place names include their preposition ("on the Riverbank"). The engine prints "You are " + name. Most names start
   with "in ", "on " or "at "; three start with "under " or "by " (places 14, 18 and 22), which is allowed for places
   that are not dark.
4. A dark place names its light object in the "Object Dependency" column, and its "Alternate Description" is the dark
   text. The light object has the verbs `get,turn` and the status `off`. `turn <light>` works only in a dark place
   whose light is that object, and only when the player carries it. It toggles: a second `turn` switches it off. Both
   Alice dark places use the same candle, so a player who lit it in the Rabbit Hole finds it still lit in the
   Sheep's shop. No walkthrough visits both.
5. A dark place name must start with "in ", "on " or "at ". Both Alice dark places start with "in ".
6. A shut way is a negative exit number. To open it, carry an object with the verb `open` whose "Place to
   drop/open" is the target room, and type `open <nickname>`. `openDoor()` does not look at the nickname: any object
   nickname works, so `open mirror` works while Kitty is carried. It opens the way for **all players**. With nothing
   carried it prints "You are not ready for this action.".
7. `cantGo` prints the place's message for **any** blocked direction when the message is not empty. So the
   messages of places 5, 8 and 43 start with "You can't go that way."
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
    title "Alice's Adventures in Wonderland" has an apostrophe but no comma, no double quote and no `%`, so it is safe
    in the CSV, in Kotlin strings and in printf (the Winnie and Gulliver titles had apostrophes too).
14. **The engine tests rewrite two tracked files:**
    `../feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_multi.sav.json` and
    `…/funhouse_single.sav.json`. After every test run (even if a test fails; do not chain with `&&`), restore them:
    `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`. Note the `feature/`
    at the start of the path.
15. If there is no icon mapping, `GameImageMapper.kt` returns `Res.drawable.funhouse` (the `else` branch). So the
    game works before Phase 4.
16. Exits are two-way in this game, except the three shut ways (one way until opened) and the Tree with a Door (20),
    whose `in` exit leads back into the Long Hall of Doors (8), as in the book.
17. Moving through a dark place is allowed. An unlit dark place hides the room description and object list until
    `turn <light>` runs. The Gulliver test walks `down` and `up` through its dark hold, and the Alice test walks
    `down` through the dark Rabbit Hole. The design simulator refuses `get`, `drop` and `start` in an unlit dark
    place, so every walkthrough that takes something there turns on the light first.
18. A throwaway `git worktree` has no `../local.properties` (it is not tracked). Copy it from the live checkout before an
    Android build in a worktree, or the build stops with "SDK location not found".
19. **Order of plans.** This plan runs after `GULLIVER_GAME_PLAN.md` (already executed in `3876b1f`).
    `drafts/wiring.patch` puts each Alice line after the matching Gulliver line, and the doc changes of §6.5 and the
    counts (49 game entries, 48 on iOS, twelve multi-player games, 150 files, 14 test classes, 183 tests) match `HEAD`
    (`5949567`) with Gulliver done.
20. **iOS framework build on Intel vs Apple Silicon Macs.** On an Intel Mac, Kotlin/Native disables `iosArm64` and
    `iosSimulatorArm64` and marks `:composeApp:linkDebugFrameworkIosSimulatorArm64` as `SKIPPED`, while Gradle still
    exits 0 (`BUILD SUCCESSFUL`) without creating a framework (the app has no `iosX64` target). Step 6.3 therefore
    checks both that the task was not `SKIPPED` and that
    `../composeApp/build/bin/iosSimulatorArm64/debugFramework/composeApp.framework` exists; if skipped on an Intel Mac,
    move the iOS build check to owner step 7.9.

---

## 4. Rights and content rules

This section records the rules the design follows. It is not legal advice. The owner decides. Checked 2026-12-16.

- **The books:** Lewis Carroll (Charles Lutwidge Dodgson), *Alice's Adventures in Wonderland*, London, 1865, and
  *Through the Looking-Glass, and What Alice Found There*, London, 1871. Carroll died in 1898. Both books are in the
  public domain in every country. The game text is new; only short phrases and the first verse of "Jabberwocky" come
  from the books (DD15).
- **John Tenniel's illustrations** (1865, 1871) are in the public domain, but the game does not use them. The icon must
  be an original design (Q1).
- **Later versions are not used** (some may be protected, some may not; the game avoids all of them):
  - Disney's *Alice in Wonderland* (1951): the songs ("A Very Merry Unbirthday", "I'm Late", "Painting the Roses Red",
    "All in the Golden Afternoon"), the Doorknob, the strange creatures of its forest, the name "Mad Hatter" (the books
    say only "the Hatter"), its Queen who is half Queen of Hearts and half Red Queen, and its look (the blue dress with
    a white apron and the character designs). The title "Alice in Wonderland" is also the title of this film (D4);
  - Tim Burton's *Alice in Wonderland* (2010) and *Alice Through the Looking Glass* (2016): "Underland", the names
    Tarrant Hightopp, Mirana, Iracebeth, Stayne, Mallymkun, Thackery, Chessur, Absolem and Bayard, "muchness",
    "futterwacken", the Oraculum, and Alice in armour who kills the Jabberwock. In the books the Jabberwock is only in
    a poem;
  - American McGee's *Alice* video games (2000, 2011): the asylum, "Madness Returns", the "Vorpal Blade" weapon;
  - other later works: *Alice in Borderland*, *Once Upon a Time in Wonderland*, the Syfy series *Alice*, *Kingdom
    Hearts*, *Pandora Hearts*, the song "White Rabbit" ("go ask Alice").
- **Words that are in the books are allowed**, even when a film used them too: "Jabberwocky", "vorpal" (but not the
  game weapon "Vorpal Blade"), "un-birthday" (with the hyphen, as Humpty Dumpty says it), "Cheshire Cat", "Queen of
  Hearts", "Off with her head!", "We're all mad here".
- **Do not use** (the test `testNoWordsFromOtherAdaptations` checks these words in all six data files; the last three
  are the softer changes of D7): "underland", "tarrant", "hightopp", "mirana", "iracebeth", "stayne", "mallymkun",
  "thackery", "chessur", "absolem", "bayard", "muchness", "futterwacken", "oraculum", "very merry", "unbirthday",
  "i'm late", "very important date", "painting the roses red", "golden afternoon", "mad hatter", "doorknob",
  "tulgey", "madness returns", "rutledge", "vorpal blade", "borderland", "kingdom hearts", "pandora",
  "jefferson airplane", "go ask alice", "once upon a time", "syfy", "disney", "burton", "mcgee", "warner",
  "blue dress", "hookah", "kill", "beat him". The check is a substring check, so "kill" also blocks "skill": use
  another word.
- **Soft content** (D7, DD13): no character dies or is hurt in the game.
- **The app earns money:** it shows real ads on Android and iOS (`gcadslib`). So the game is commercial use. A public
  domain book can be used commercially; the trademark search (Q2) covers the rest.
- **Disclaimer** (about pages and the last line of `alice.md`): the characters and places come from Carroll's two
  books, which are in the public domain; the game does not use any film, cartoon, television series, video game, song
  or illustrated edition; it is not made, approved or sponsored by any film, television, animation, game or toy
  company.
- Sources: [Alice's Adventures in Wonderland (Project Gutenberg)](https://www.gutenberg.org/ebooks/11),
  [Through the Looking-Glass (Project Gutenberg)](https://www.gutenberg.org/ebooks/12).

---

## 5. Game design

The source of the design is `tools/alice_design.py` (map, objects, missions, walkthroughs) and
`tools/alice_content.py` (all texts). The tables below are copies. Make them again with
`python3 -B .artifacts/alice_game/tools/alice_design.py --md` if you change the model.

### 5.1 Story

The player is Alice. On a warm, sleepy afternoon in May, she sits on the riverbank with her sister, who reads a book
"without pictures or conversations". A White Rabbit with a pocket watch runs past, and Alice follows it down the rabbit
hole into Wonderland. On another day, Alice plays with Kitty, the black kitten, in the drawing room, and she steps
through the looking-glass into a country that is a great game of chess. If she reaches the Eighth Square, she will be
a Queen.

- **Home:** wind up Kitty's ball of wool (at the armchair). The candle (kitchen) lights the two dark places; Kitty
  (kitchen) opens the looking-glass; the comfits (hall) are the Caucus-race prizes.
- **Wonderland:** the White Rabbit's gloves and fan; the comfits for the Caucus-race; the Duchess's baby (into the
  wood, where it turns into a pig); the Hatter's watch (with the best butter); the white roses (red paint and a
  brush for the gardeners); croquet with the Queen (a flamingo and a hedgehog). The tiny key opens the little door to
  the garden. **Ending 1:** the stolen tarts go back to the Court of Justice; Alice grows, the cards fly up, and she
  wakes on the riverbank.
- **Looking-Glass:** a ticket for the Guard; Tweedledum's rattle; the White Queen's shawl and hairbrush; the poem for
  Humpty Dumpty; the plum-cake and the knife for the Lion and the Unicorn; the White Knight's little box. **Ending 2:**
  the crown opens the QUEEN ALICE archway; at the feast Alice shakes the Red Queen, who turns into Kitty, and Alice
  wakes in the armchair.
- **Bonus:** the empty marmalade jar (the dark Rabbit Hole) and the silver thimble (the Caucus-race shore), each +50
  when dropped in the Hall of the House.

Places to visit with no mission: the Riverbank, the Meadow, the Garden Path, the Hall, the Kitchen, the Rabbit Hole,
the Pool of Tears, the White Rabbit's House, the puppy's wood, the Caterpillar's Mushroom, the Pigeon's Tree, the
Duchess's Door and Kitchen, the Cheshire Cat's Tree, the Tree with a Door, the Lovely Garden, the Path to the Sea, the
Gryphon's Rock, the Mock Turtle's Shore, the Looking-Glass Room and Stairs, the Garden of Live Flowers, the Hill, the
wood where things have no names, the Sheep's Shop, the River of Rushes, the Red Knight's Clearing, the Last Brook and
the Eighth Square.

### 5.2 Map (44 places)

Exits are listed as in the design model; the CSV columns are S, N, W, E, SW, SE, NW, NE, Up, Down, In, Out.

| # | Place | Exits | Points | Dark (light) |
| :- | :--- | :--- | :- | :--- |
| 1 | on the Riverbank | n 2, e 3 | 5 |  |
| 2 | in the Meadow by the Hedge | s 1, down 7 | 5 |  |
| 3 | on the Garden Path | w 1, n 4 | 5 |  |
| 4 | in the Hall of the House | s 3, e 5, w 6 | 5 |  |
| 5 | in the Drawing Room | w 4, in 28 (locked) | 10 |  |
| 6 | in the Kitchen | e 4 | 5 |  |
| 7 | in the Rabbit Hole | up 2, down 8 | 15 | dark (`candle`) |
| 8 | in the Long Hall of Doors | up 7, w 9, e 21 (locked) | 15 |  |
| 9 | in the Pool of Tears | e 8, s 10 | 10 |  |
| 10 | on the Shore of the Caucus-Race | n 9, w 11 | 10 |  |
| 11 | in the White Rabbit's House | e 10, n 12 | 10 |  |
| 12 | in the Wood of the Giant Puppy | s 11, n 13 | 10 |  |
| 13 | at the Caterpillar's Mushroom | s 12, n 14 | 15 |  |
| 14 | under the Pigeon's Tree | s 13, e 15 | 10 |  |
| 15 | at the Duchess's Door | w 14, in 16, e 17 | 10 |  |
| 16 | in the Duchess's Kitchen | out 15 | 15 |  |
| 17 | on the Path through the Wood | w 15, n 18, e 19 | 10 |  |
| 18 | under the Cheshire Cat's Tree | s 17 | 15 |  |
| 19 | at the March Hare's Tea Table | w 17, e 20 | 15 |  |
| 20 | at the Tree with a Door | w 19, in 8 | 10 |  |
| 21 | in the Lovely Garden | w 8, e 22, n 23 | 20 |  |
| 22 | by the White Rose Tree | w 21 | 10 |  |
| 23 | on the Croquet Ground | s 21, n 24, e 25 | 15 |  |
| 24 | on the Path to the Sea | s 23, n 26 | 10 |  |
| 25 | in the Court of Justice | w 23 | 15 |  |
| 26 | at the Gryphon's Rock | s 24, e 27 | 10 |  |
| 27 | on the Mock Turtle's Shore | w 26 | 15 |  |
| 28 | in the Looking-Glass Room | out 5, down 29 | 20 |  |
| 29 | on the Looking-Glass Stairs | up 28, out 30 | 10 |  |
| 30 | in the Garden of Live Flowers | in 29, n 31 | 15 |  |
| 31 | on the Hill above the Chessboard | s 30, e 32 | 15 |  |
| 32 | in the Railway Carriage | w 31, e 33 | 15 |  |
| 33 | in the Wood Where Things Have No Names | w 32, e 34 | 15 |  |
| 34 | in the Wood of Tweedledum and Tweedledee | w 33, e 35 | 10 |  |
| 35 | in the White Queen's Wood | w 34, in 36, e 37 | 10 |  |
| 36 | in the Sheep's Little Shop | out 35 | 15 | dark (`candle`) |
| 37 | on the River of Rushes | w 35, e 38 | 10 |  |
| 38 | at Humpty Dumpty's Wall | w 37, e 39 | 15 |  |
| 39 | in the Town of the Lion and the Unicorn | w 38, e 40 | 10 |  |
| 40 | in the White Knight's Wood | w 39, s 41, e 42 | 15 |  |
| 41 | in the Red Knight's Clearing | n 40 | 10 |  |
| 42 | at the Last Brook | w 40, e 43 | 10 |  |
| 43 | on the Eighth Square | w 42, in 44 (locked) | 20 |  |
| 44 | at Queen Alice's Feast | out 43 | 20 |  |

### 5.3 Objects (80)

| # | Object name | Nickname | Loc | Wt | Pts drop | Drop/open place | Pts take | Status | Verbs |
| :- | :--- | :--- | :- | :- | :- | :- | :- | :--- | :--- |
| 1 | a candle in a brass candlestick | `candle` | 6 | 1 | 0 | 0 | 5 | off | get,turn |
| 2 | your sister, reading a book | `sister` | 1 | 0 | 0 | 0 | 0 |  |  |
| 3 | your sister's book | `storybook` | 1 | 0 | 0 | 0 | 0 |  | read |
| 4 | a large rabbit hole under the hedge | `hole` | 2 | 0 | 0 | 0 | 0 |  |  |
| 5 | a ball of wool, all unwound | `wool` | 3 | 1 | 0 | 0 | 10 |  | get |
| 6 | a box of comfits | `comfits` | 4 | 1 | 0 | 0 | 10 |  | get |
| 7 | the big armchair by the fire | `armchair` | 5 | 0 | 0 | 0 | 0 |  | start |
| 8 | Dinah the cat and the white kitten Snowdrop | `dinah` | 5 | 0 | 0 | 0 | 0 |  |  |
| 9 | the looking-glass over the fireplace | `mirror` | 5 | 0 | 0 | 0 | 0 |  |  |
| 10 | Kitty, the black kitten | `kitty` | 6 | 1 | 0 | 28 | 10 |  | get,open |
| 11 | shelves with maps and pictures | `shelves` | 7 | 0 | 0 | 0 | 0 |  |  |
| 12 | an empty jar of orange marmalade | `marmalade` | 7 | 1 | 50 | 4 | 10 |  | get |
| 13 | the White Rabbit | `rabbit` | 8 | 0 | 0 | 0 | 0 |  | start |
| 14 | a little glass table | `table` | 8 | 0 | 0 | 0 | 0 |  |  |
| 15 | a tiny key of gold | `key` | 8 | 1 | 0 | 21 | 10 |  | get,open |
| 16 | a little bottle with a paper label | `bottle` | 8 | 0 | 0 | 0 | 0 |  | read |
| 17 | a little door behind a curtain | `door` | 8 | 0 | 0 | 0 | 0 |  |  |
| 18 | a Mouse, swimming | `mouse` | 9 | 0 | 0 | 0 | 0 |  |  |
| 19 | the Dodo | `dodo` | 10 | 0 | 0 | 0 | 0 |  | start |
| 20 | a Duck, a Lory, an Eaglet and other wet creatures | `creatures` | 10 | 0 | 0 | 0 | 0 |  |  |
| 21 | a silver thimble | `thimble` | 10 | 1 | 50 | 4 | 10 |  | get |
| 22 | a pair of white kid gloves | `gloves` | 11 | 1 | 0 | 0 | 10 |  | get |
| 23 | a fan | `fan` | 11 | 1 | 0 | 0 | 10 |  | get |
| 24 | Bill the Lizard | `bill` | 11 | 0 | 0 | 0 | 0 |  |  |
| 25 | an enormous puppy | `puppy` | 12 | 0 | 0 | 0 | 0 |  |  |
| 26 | the Caterpillar, sitting on top of the mushroom | `caterpillar` | 13 | 0 | 0 | 0 | 0 |  |  |
| 27 | a mushroom as tall as you | `mushroom` | 13 | 0 | 0 | 0 | 0 |  |  |
| 28 | the Pigeon | `pigeon` | 14 | 0 | 0 | 0 | 0 |  |  |
| 29 | the Frog-Footman | `footman` | 15 | 0 | 0 | 0 | 0 |  |  |
| 30 | the Duchess | `duchess` | 16 | 0 | 0 | 0 | 0 |  |  |
| 31 | the Cook, stirring the soup | `cook` | 16 | 0 | 0 | 0 | 0 |  |  |
| 32 | the baby, sneezing | `baby` | 16 | 1 | 0 | 0 | 10 |  | get |
| 33 | a dish of the best butter | `butter` | 16 | 1 | 0 | 0 | 10 |  | get |
| 34 | a quiet place under the trees | `clearing` | 17 | 0 | 0 | 0 | 0 |  | start |
| 35 | the Cheshire Cat, grinning | `cat` | 18 | 0 | 0 | 0 | 0 |  |  |
| 36 | the Hatter's watch | `watch` | 18 | 1 | 0 | 0 | 10 |  | get |
| 37 | the March Hare | `hare` | 19 | 0 | 0 | 0 | 0 |  |  |
| 38 | the Hatter | `hatter` | 19 | 0 | 0 | 0 | 0 |  | start |
| 39 | the Dormouse, asleep | `dormouse` | 19 | 0 | 0 | 0 | 0 |  |  |
| 40 | a big tree with a door in it | `tree` | 20 | 0 | 0 | 0 | 0 |  |  |
| 41 | a dish of tarts, hidden under a bush | `tarts` | 21 | 1 | 0 | 0 | 20 |  | get |
| 42 | a pot of red paint | `paint` | 21 | 1 | 0 | 0 | 10 |  | get |
| 43 | Two, Five and Seven, the gardeners | `gardeners` | 22 | 0 | 0 | 0 | 0 |  | start |
| 44 | a rose tree with white roses | `roses` | 22 | 0 | 0 | 0 | 0 |  |  |
| 45 | the Queen of Hearts | `queen` | 23 | 0 | 0 | 0 | 0 |  | start |
| 46 | a paint brush | `paintbrush` | 24 | 1 | 0 | 0 | 10 |  | get |
| 47 | a hedgehog, rolled up in a ball | `hedgehog` | 24 | 1 | 0 | 0 | 10 |  | get |
| 48 | the King of Hearts, in his crown and wig | `king` | 25 | 0 | 0 | 0 | 0 |  | start |
| 49 | the jury: twelve little creatures with slates | `jury` | 25 | 0 | 0 | 0 | 0 |  |  |
| 50 | the Knave of Hearts | `knave` | 25 | 0 | 0 | 0 | 0 |  |  |
| 51 | the Gryphon, asleep in the sun | `gryphon` | 26 | 0 | 0 | 0 | 0 |  |  |
| 52 | a flamingo | `flamingo` | 26 | 1 | 0 | 0 | 10 |  | get |
| 53 | the Mock Turtle, sighing | `turtle` | 27 | 0 | 0 | 0 | 0 |  |  |
| 54 | the chessmen, walking about in the hearth | `chessmen` | 28 | 0 | 0 | 0 | 0 |  |  |
| 55 | a looking-glass book | `poem` | 28 | 1 | 0 | 0 | 10 |  | get,read |
| 56 | a railway ticket | `ticket` | 29 | 1 | 0 | 0 | 10 |  | get |
| 57 | the Tiger-lily, the Rose and the Daisies | `flowers` | 30 | 0 | 0 | 0 | 0 |  |  |
| 58 | the Red Queen | `redqueen` | 31 | 0 | 0 | 0 | 0 |  |  |
| 59 | the Guard, with an opera-glass | `guard` | 32 | 0 | 0 | 0 | 0 |  | start |
| 60 | a Gnat as big as a chicken | `gnat` | 32 | 0 | 0 | 0 | 0 |  |  |
| 61 | a Fawn | `fawn` | 33 | 0 | 0 | 0 | 0 |  |  |
| 62 | a new rattle | `rattle` | 33 | 1 | 0 | 0 | 10 |  | get |
| 63 | Tweedledum and Tweedledee | `tweedles` | 34 | 0 | 0 | 0 | 0 |  | start |
| 64 | a shawl, blowing in the wind | `shawl` | 37 | 1 | 0 | 0 | 10 |  | get |
| 65 | the White Queen, very untidy | `whitequeen` | 35 | 0 | 0 | 0 | 0 |  | start |
| 66 | the Sheep, knitting | `sheep` | 36 | 0 | 0 | 0 | 0 |  |  |
| 67 | a hairbrush | `hairbrush` | 36 | 1 | 0 | 0 | 10 |  | get |
| 68 | a long knife | `knife` | 36 | 1 | 0 | 0 | 10 |  | get |
| 69 | a little boat among the rushes | `rushes` | 37 | 0 | 0 | 0 | 0 |  |  |
| 70 | Humpty Dumpty, sitting on the wall | `humpty` | 38 | 0 | 0 | 0 | 0 |  | start |
| 71 | a plum-cake on a dish | `cake` | 42 | 1 | 0 | 0 | 10 |  | get |
| 72 | the Lion and the Unicorn | `lion` | 39 | 0 | 0 | 0 | 0 |  | start |
| 73 | the White Knight | `knight` | 40 | 0 | 0 | 0 | 0 |  | start |
| 74 | the Red Knight | `redknight` | 41 | 0 | 0 | 0 | 0 |  |  |
| 75 | a little wooden box, upside down | `box` | 41 | 1 | 0 | 0 | 10 |  | get |
| 76 | the last little brook | `brook` | 42 | 0 | 0 | 0 | 0 |  |  |
| 77 | a crown of gold | `crown` | 43 | 1 | 0 | 44 | 20 |  | get,open |
| 78 | a big archway with words over it | `archway` | 43 | 0 | 0 | 0 | 0 |  | read |
| 79 | the Red Queen and the White Queen, at the table | `queens` | 44 | 0 | 0 | 0 | 0 |  | start |
| 80 | a leg of mutton and a pudding | `mutton` | 44 | 0 | 0 | 0 | 0 |  |  |

### 5.4 Missions (15)

| # | Mission | Ends game | Points (owner / other) | Room | Command | Items |
| :- | :--- | :- | :--- | :- | :--- | :--- |
| 1 | bring the stolen tarts back to the court | Yes | 400 / 70 | 25 | `start king` | tarts (41) |
| 2 | become Queen Alice at the feast | Yes | 400 / 70 | 44 | `start queens` | crown (77) |
| 3 | wind up Kitty's ball of wool | No | 100 / 20 | 5 | `start armchair` | wool (5) |
| 4 | find the White Rabbit's gloves and fan | No | 150 / 30 | 8 | `start rabbit` | gloves (22), fan (23) |
| 5 | give prizes to everybody in the Caucus-race | No | 100 / 20 | 10 | `start dodo` | comfits (6) |
| 6 | carry the Duchess's baby into the wood | No | 100 / 20 | 17 | `start clearing` | baby (32) |
| 7 | mend the Hatter's watch | No | 150 / 30 | 19 | `start hatter` | watch (36), butter (33) |
| 8 | paint the white roses red | No | 150 / 30 | 22 | `start gardeners` | paint (42), paintbrush (46) |
| 9 | play croquet with the Queen of Hearts | No | 150 / 30 | 23 | `start queen` | flamingo (52), hedgehog (47) |
| 10 | show a ticket to the Guard | No | 100 / 20 | 32 | `start guard` | ticket (56) |
| 11 | bring Tweedledum his new rattle | No | 100 / 20 | 34 | `start tweedles` | rattle (62) |
| 12 | help the White Queen with her shawl and her hair | No | 150 / 30 | 35 | `start whitequeen` | shawl (64), hairbrush (67) |
| 13 | ask Humpty Dumpty what the poem means | No | 100 / 20 | 38 | `start humpty` | poem (55) |
| 14 | cut the plum-cake for the Lion and the Unicorn | No | 150 / 30 | 39 | `start lion` | cake (71), knife (68) |
| 15 | find the White Knight's little box | No | 100 / 20 | 40 | `start knight` | box (75) |

### 5.5 Shut ways

| From | To | Opened by | Command in help | Message when shut (the tests check the first two) |
| :- | :- | :--- | :--- | :--- |
| 8 the Long Hall of Doors (e) | 21 | the tiny key (15) | `open door` | "You can't go that way. The little door is locked, and you are much too big for it. Carry the tiny key and type open door: a sip from the little bottle will make you just small enough. Then go east." |
| 5 the Drawing Room (in) | 28 | Kitty (10) | `open mirror` | "You can't go that way. The looking-glass is hard and cold. But perhaps, if you hold Kitty up to it and pretend that the glass is soft like gauze, you can get through. Carry Kitty, type open mirror, then go in." |
| 43 the Eighth Square (in) | 44 | the crown (77) | `open archway` | "You can't go that way. The door under the archway is shut. You knock and ring, but nobody comes: you are not a Queen yet. Carry the crown, type open archway, then go in." |

### 5.6 Dark places

| Place | Light | Where the light is | Command |
| :--- | :--- | :--- | :--- |
| 7 (the Rabbit Hole) | the candle (1) | the Kitchen (6) | `turn candle` |
| 36 (the Sheep's Little Shop) | the candle (1) | the Kitchen (6) | `turn candle` |

### 5.7 Bonus drops (+50 saved points each)

- The empty jar of orange marmalade (12, from the Rabbit Hole, which is dark) dropped in the Hall of the House (4).
- The silver thimble (21, from the Shore of the Caucus-Race) dropped in the Hall of the House (4).

### 5.8 Walkthroughs

All walkthroughs start on the Riverbank (1). The tests first walk there from the random start place:

| Start | Route to the Riverbank |
| :- | :--- |
| 1 | (none) |
| 5 | w, s, w |
| 13 | s, s, e, n, e, up, up, s |
| 30 | in, up, out, w, s, w |

| # | Commands |
| :- | :--- |
| 1 | n, down, down, get key, open door, e, get tarts, n, e, start king |
| 2 | e, n, w, get kitty, e, e, open mirror, in, down, out, n, e, e, e, e, e, e, e, e, e, e, get crown, open archway, in, start queens |
| 3 | e, get wool, n, e, start armchair |
| 4 | n, down, down, w, s, w, get gloves, get fan, e, n, e, start rabbit |
| 5 | e, n, get comfits, s, w, n, down, down, w, s, start dodo |
| 6 | n, down, down, w, s, w, n, n, n, e, in, get baby, out, e, start clearing |
| 7 | n, down, down, w, s, w, n, n, n, e, in, get butter, out, e, n, get watch, s, e, start hatter |
| 8 | n, down, down, get key, open door, e, get paint, n, n, get paintbrush, s, s, e, start gardeners |
| 9 | n, down, down, get key, open door, e, n, n, get hedgehog, n, get flamingo, s, s, start queen |
| 10 | e, n, w, get kitty, e, e, open mirror, in, down, get ticket, out, n, e, start guard |
| 11 | e, n, w, get kitty, e, e, open mirror, in, down, out, n, e, e, get rattle, e, start tweedles |
| 12 | e, n, w, get candle, get kitty, e, e, open mirror, in, down, out, n, e, e, e, e, get shawl, w, in, turn candle, get hairbrush, out, start whitequeen |
| 13 | e, n, w, get kitty, e, e, open mirror, in, get poem, down, out, n, e, e, e, e, e, e, start humpty |
| 14 | e, n, w, get candle, get kitty, e, e, open mirror, in, down, out, n, e, e, e, e, in, turn candle, get knife, out, e, e, e, e, e, get cake, w, w, start lion |
| 15 | e, n, w, get kitty, e, e, open mirror, in, down, out, n, e, e, e, e, e, e, e, e, s, get box, n, start knight |
| Bonus: marmalade bonus | e, n, w, get candle, e, s, w, n, down, turn candle, get marmalade, up, s, e, n, drop marmalade |
| Bonus: thimble bonus | n, down, down, w, s, get thimble, n, e, up, up, s, e, n, drop thimble |

---

## 6. Files to add and change

### 6.1 New data files

Copy the six data drafts (see Attachments) to `../shared/common/src/commonMain/composeResources/files`. Main values:

- `alice.csv`: Title `Alice's Adventures in Wonderland`, places file `aliceplaces`, objects file `aliceobjects`, goals
  file `alicegoals`, maximum objects `5`, savefile `alice`, helpfile `alice.md`, start places `"1,5,13,30"`.
- `alice.json`: a copy of `gulliver.json` with the Alice names, `menuTitle` "Alice", the description, the greeting
  and `startPlaces` [1, 5, 13, 30].
- `alice.md`: the structure of `gulliver.md`: story, tips (the rabbit hole, `turn candle`, `open door`, `open
  mirror`, `open archway`, an example `start rabbit`), the world, commands, multi-player and the disclaimer as the
  last line.

### 6.2 Code wiring (5 files)

`drafts/wiring.patch` has all five changes (made at `263381b` on top of Gulliver; applies cleanly at `5949567`). Each
change goes right after the matching Gulliver line (line numbers below are verified at `5949567`):

1. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt`
   - In `installFiles()`, after the `// gulliver` block (lines 99-105, `installFile("gulliver.md")`), add an empty line
     and an `// alice` block that installs `alice.json`, `alice.csv`, `alicegoals.csv`, `aliceobjects.csv`,
     `aliceplaces.csv` and `alice.md`.
   - In `getGenreForNickname()`, after `"gulliver", "gulliversingle" -> GameGenre.ADVENTURE` (line 124 before the
     `installFiles()` edit, line 132 after), add `"alice", "alicesingle" -> GameGenre.ADVENTURE`.
   - At the end of the file (after line 760), add `defaultAliceGame` and `defaultAliceGameSingle`: copies of
     `defaultGulliverGame` and `defaultGulliverGameSingle` with `gameName` / `nickName` / `saveFilePrefix` `alice` and
     `alicesingle`, `title` "Alice's Adventures in Wonderland\nMulti Player" / "…\nSingle Player",
     `menuTitle = "Alice"`, `greeting = "Curiouser and curiouser! A strange adventure is waiting!"`,
     `description = "From Lewis Carroll's books of 1865 and 1871: Alice follows the White Rabbit down the rabbit hole
     into Wonderland, and on another day she steps through the looking-glass into a country that is a great game of
     chess. Help the strange people that you meet, bring back the stolen tarts, and become a Queen."`,
     `about = "Alice's Adventures in Wonderland\nFrom the books of 1865 and 1871 by Lewis Carroll.\nCreated in 2026.\n"`,
     `startPlaces = listOf(1, 5, 13, 30)` and the six `alice*` file names.
2. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt` (the `about` `when`, after the
   `"gulliver", "gulliversingle"` line 490): `"alice", "alicesingle" -> "Alice's Adventures in Wonderland\nVersion
   1.0\nFrom the books of 1865 and 1871 by Lewis Carroll."`
3. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/models/DefaultGameList.kt` (after
   `defaultGulliverGameSingle`, line 36, two lines): `com.funhouse.feature.funhouseenginekotlin.utils.defaultAliceGame,`
   and `…defaultAliceGameSingle,`.
4. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`
   (`isThreadBasedGame` at line 678, the long `if` on line 686 that lists the engine games): add
   `|| game.nickName == "alice" || game.nickName == "alicesingle"` after the `gulliversingle` test.
5. `../composeApp/src/wasmJsMain/kotlin/main.kt` (the web asset list): after `"gulliver.json", "gulliver.md",` (line 68)
   add `"alice.csv", "aliceplaces.csv", "aliceobjects.csv", "alicegoals.csv",` and `"alice.json", "alice.md",`.

`GameImageMapper.kt` is changed only in Phase 4 (§6.3).

### 6.3 Icon

The owner chose `alice_white_rabbit.png` (D11), already committed in `5949567` at
`../shared/common/src/commonMain/composeResources/drawable/alice_white_rabbit.png` (`P (1024, 1024)`, 73 KB, resource
name `alice_white_rabbit`). Do not rename, move or change it.

1. Check it: the file exists, and
   `python3 -B -c "from PIL import Image; im = Image.open('shared/common/src/commonMain/composeResources/drawable/alice_white_rabbit.png'); print(im.mode, im.size)"`
   prints `P (1024, 1024)`. The file is about 73 KB (checked 2026-12-17), so it needs no size reduction. The name
   `alice_white_rabbit` is a valid Compose resource identifier (`[a-z][a-z0-9_]*`). If the file is missing or changed
   (another mode, size, or much bigger than 200 KB), stop and ask the owner.
2. In `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/utils/GameImageMapper.kt` (find both lines by
   their text, not by their numbers):
   - After `import com.funhouse.shared.common.generated.resources.gulliver_boot` (line 39 at `5949567`), add
     `import com.funhouse.shared.common.generated.resources.alice_white_rabbit`.
   - After `"gulliver", "gulliversingle" -> Res.drawable.gulliver_boot` (line 83 before adding the import, line 84
     after), add `"alice", "alicesingle" -> Res.drawable.alice_white_rabbit`.
3. `tools/alice_guide.py` and `drafts/ALICE_GUIDE.md` already name `alice_white_rabbit` (Rev 5). Nothing to change in
   `alice_game`.
4. Leave `../unused_drawables` alone, including the four committed `alice_*.png` candidates (D11).

### 6.4 Tests

Copy `drafts/AliceGameTest.kt` to
`../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/AliceGameTest.kt`. §8 lists what
it checks.

### 6.5 Docs

Line numbers and counts below are verified at `5949567` (with Gulliver done). Find each line by its text, not by its
number, and check it again before you edit.

| File | Change |
| :--- | :--- |
| `../feature/funhouse-engine-kotlin/ALICE_GUIDE.md` | New. Copy `drafts/ALICE_GUIDE.md`. |
| `../.agents/AGENTS.md` (the `- **FunHouse Engine**:` bullet, line 27 at baseline and after 6.5; line 29 while the 0.5 `Active plan:` block is present) | "…*The Wonderful Wizard of Oz*, and *The Adventures of Gulliver*." → "…*The Wonderful Wizard of Oz*, *The Adventures of Gulliver*, and *Alice's Adventures in Wonderland*." |
| `../.agents/AGENTS.md` | Phase 0 (step 0.5): after line 3 (`See .docs/HOW_IT_WORKS.md …`), add an empty line and the line `Active plan: .agents/ALICE_GAME_PLAN.md (new game Alice's Adventures in Wonderland). It is a living document: read its status header, changelog and bug tracker before you continue the work, and update them as you go.` Phase 6 (step 6.5): remove both lines again. |
| `../.agents/TODO.txt` | Keep every line of the owner (22 lines at `5949567`; do not alter line 22's Gulliver entry). Line 2 is `[ ]-Alice in wonderland game`: change it to `[x] Alice's Adventures in Wonderland game (plan: .agents/ALICE_GAME_PLAN.md)` and move it to the end of the file, after the Gulliver line. If the owner changed the line, only tick it. |
| `../.agents/GAME_IDEAS.md` | Line 3: change `updated 2026-12-16.` to `updated <date>.`. Lines 3-4: change `and *The Adventures of Gulliver* (plan: \`../.artifacts/GULLIVER_GAME_PLAN.md\`).` **together with the space before `and`** (else the result has a space before the comma: ``…OZ_GAME_PLAN.md`) , *The…``) (or `.agents/GULLIVER_GAME_PLAN.md` / `.artifacts/GULLIVER_GAME_PLAN.md`) to `, *The Adventures of Gulliver* (plan: \`.artifacts/GULLIVER_GAME_PLAN.md\`) and *Alice's Adventures in Wonderland* (plan: \`.agents/ALICE_GAME_PLAN.md\`).`, and normalize `../.artifacts/GULLIVER_GAME_PLAN.md` on line 35 to `.artifacts/GULLIVER_GAME_PLAN.md` so all plan paths in the file are relative to the repository root. Lines 8-9: "Nutcracker, Oz and Gulliver plans did" → "Nutcracker, Oz, Gulliver and Alice plans did". Line 22: `**Alice in Wonderland**` → ``**Alice in Wonderland** *(built as *Alice's Adventures in Wonderland*, `ALICE_GAME_PLAN.md`)*``. |
| `../.docs/HOW_IT_WORKS.md` line 4 | Add "; updated <date> (Alice's Adventures in Wonderland game)" to the date note (after the Gulliver note). |
| `../.docs/HOW_IT_WORKS.md` lines 16-17 | Plain unbolded text: "47 game entries (`DefaultGameList.kt`, 46 on iOS)" → "49 game entries (`DefaultGameList.kt`, 48 on iOS)". "eleven text adventures that several players can play together" → "twelve text adventures that several players can play together". Count again before you write it. |
| `../.docs/HOW_IT_WORKS.md` line 60 | "…Winnie's Hunny, Nutcracker, Oz, Gulliver" → "…Winnie's Hunny, Nutcracker, Oz, Gulliver, Alice" |
| `../.docs/HOW_IT_WORKS.md` line 114 | Plain unbolded text: "(144 files)" → "(150 files)" (+6). Count again: `python3 -B -c "import os; print(sum(not f.startswith('.') for f in os.listdir('shared/common/src/commonMain/composeResources/files')))"`. |
| `../.docs/HOW_IT_WORKS.md` line 139 | "…, The Wonderful Wizard of Oz and The Adventures of Gulliver in" → "…, The Wonderful Wizard of Oz, The Adventures of Gulliver and Alice's Adventures in Wonderland in" |
| `../README.md` (engine game list, line 33) | After `  * *The Adventures of Gulliver*` add `  * *Alice's Adventures in Wonderland*`. |
| `about_en.md` … `about_pt.md` (`../shared/common/src/commonMain/composeResources/files`) | Line 22 (the engine copyright heading): change "…, The Wonderful Wizard of Oz & The Adventures of Gulliver" to "…, The Wonderful Wizard of Oz, The Adventures of Gulliver & Alice's Adventures in Wonderland" in all 6 files (keep each language's own words around the list). After the Gulliver block (lines 63-65, before Lost Island on line 67), add the Alice block below. |

Alice blocks for the about pages (keep the empty line before and after; the book titles stay in English):

- en:
  ```
  * **Alice's Adventures in Wonderland**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Alice and the other characters come from the books "Alice's Adventures in Wonderland" (1865) and "Through the Looking-Glass" (1871) by Lewis Carroll, which are in the public domain. The game does not use any film, cartoon, television series, video game, song or illustrated edition. This game is not made, approved or sponsored by any film, television, animation, game or toy company.*
  ```
- de (heading like `**Das Spiel "The Adventures of Gulliver"**`):
  ```
  * **Das Spiel "Alice's Adventures in Wonderland"**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Alice und die anderen Figuren stammen aus den Büchern "Alice's Adventures in Wonderland" (1865) und "Through the Looking-Glass" (1871) von Lewis Carroll, die gemeinfrei sind. Das Spiel verwendet keinen Film, keinen Zeichentrickfilm, keine Fernsehserie, kein Videospiel, kein Lied und keine illustrierte Ausgabe. Dieses Spiel wurde von keiner Film-, Fernseh-, Animations-, Spiele- oder Spielzeugfirma hergestellt, genehmigt oder gesponsert.*
  ```
- es:
  ```
  * **Alice's Adventures in Wonderland**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Alicia y los demás personajes provienen de los libros "Alice's Adventures in Wonderland" (1865) y "Through the Looking-Glass" (1871) de Lewis Carroll, que son de dominio público. El juego no usa ninguna película, dibujo animado, serie de televisión, videojuego, canción ni edición ilustrada. Este juego no ha sido creado, aprobado ni patrocinado por ninguna compañía de cine, televisión, animación, videojuegos o juguetes.*
  ```
- fr:
  ```
  * **Alice's Adventures in Wonderland**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Alice et les autres personnages viennent des livres "Alice's Adventures in Wonderland" (1865) et "Through the Looking-Glass" (1871) de Lewis Carroll, qui sont dans le domaine public. Le jeu n'utilise aucun film, dessin animé, série télévisée, jeu vidéo, chanson ni édition illustrée. Ce jeu n'est ni créé, ni approuvé, ni parrainé par une compagnie de cinéma, de télévision, d'animation, de jeux vidéo ou de jouets.*
  ```
- it:
  ```
  * **Alice's Adventures in Wonderland**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Alice e gli altri personaggi provengono dai libri "Alice's Adventures in Wonderland" (1865) e "Through the Looking-Glass" (1871) di Lewis Carroll, che sono di pubblico dominio. Il gioco non usa alcun film, cartone animato, serie televisiva, videogioco, canzone o edizione illustrata. Questo gioco non è stato creato, approvato o sponsorizzato da alcuna compagnia di cinema, televisione, animazione, videogiochi o giocattoli.*
  ```
- pt:
  ```
  * **Alice's Adventures in Wonderland**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Alice e os outros personagens vêm dos livros "Alice's Adventures in Wonderland" (1865) e "Through the Looking-Glass" (1871) de Lewis Carroll, que estão em domínio público. O jogo não usa nenhum filme, desenho animado, série de televisão, videogame, canção ou edição ilustrada. Este jogo não foi criado, aprovado nem patrocinado por nenhuma companhia de cinema, televisão, animação, videogames ou brinquedos.*
  ```

Do not change `FUNHOUSEENGINE.md` (old, out of date), `dictionary.txt`, `GULLIVER_GAME_PLAN.md`,
`.artifacts/gulliver_game/` or the files in `store/` (owner, Phase 7.5).

---

## 7. Phases

### Phase 0: Baseline
- [x] 0.1 **The Gulliver plan must be done.** Check: the Phase 6 boxes of `GULLIVER_GAME_PLAN.md` are
  ticked, and
      `grep -c defaultGulliverGame composeApp/src/commonMain/kotlin/com/gepetto/funhouse/models/DefaultGameList.kt`
      prints 2 (verified at `5949567`). If Gulliver is not done, stop and tell the owner (§3, fact 19).
- [x] 0.2 `git status --short` and `git diff --cached --name-status`. At `5949567`, the icon
      `../shared/common/src/commonMain/composeResources/drawable/alice_white_rabbit.png` and the four
      `unused_drawables/alice_*.png` candidates are already committed (D11), so the working tree is clean unless this
  plan or `.artifacts/alice_game/` was updated without a commit or the owner added new files. Record any
  uncommitted, untracked or pre-staged owner files and **preserve** them: never unstage, revert or delete them.
  Then check for app/doc drift since `67a4dbe` (the code base of Re-check 2, §8):
      `git diff --stat 67a4dbe HEAD -- . ':(exclude).artifacts' ':(exclude).agents' ':(exclude)shared/common/src/commonMain/composeResources/drawable' ':(exclude)unused_drawables' ':(exclude)store'`.
  Then run `git apply --check .artifacts/alice_game/drafts/wiring.patch`. If it fails, make the 5 changes of §6.2
  by hand and log it in §12.
- [x] 0.3 `python3 -B .artifacts/alice_game/tools/alice_design.py` prints
      `OK: 44 places, 80 objects, 15 goals; all routes and walkthroughs pass`.
      `python3 -B .artifacts/alice_game/tools/alice_content.py` prints `OK: … (7956 words)`, and
      `python3 -B .artifacts/alice_game/tools/alice_guide.py` prints `OK: wrote …/ALICE_GUIDE.md`. The tools may not
      change the drafts (compare `md5 -q .artifacts/alice_game/drafts/*` before and after). Make sure
      `tools/__pycache__` does not exist.
- [x] 0.4 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`. Verify
      `13 classes, 161 tests, 0 failures` (the count after the Gulliver plan) from the JUnit XML files:
      `python3 -B -c "import glob,xml.etree.ElementTree as ET; xs=sorted(glob.glob('feature/funhouse-engine-kotlin/build/test-results/desktopTest/TEST-*.xml')); rs=[ET.parse(x).getroot().attrib for x in xs]; print(len(xs),'classes,',sum(int(r['tests']) for r in rs),'tests,',sum(int(r['failures'])+int(r['errors']) for r in rs),'failures')"`.
      Restore the `.sav.json` files (§3, fact 14). Do not run `:composeApp:desktopTest` (an unrelated old failure in
      `DesktopUpdaterTest`, see the Nutcracker plan, 0.3).
- [x] 0.5 Add the Active plan line to `../.agents/AGENTS.md` (§6.5).

### Phase 1: Data files
- [x] 1.1 Copy the six data drafts to `../shared/common/src/commonMain/composeResources/files` (§6.1):
      `cp .artifacts/alice_game/drafts/alice*.csv .artifacts/alice_game/drafts/alice.json .artifacts/alice_game/drafts/alice.md shared/common/src/commonMain/composeResources/files/`
- [x] 1.2 `grep -c '%' shared/common/src/commonMain/composeResources/files/alice*` prints 0 for every file (exit code 1
      is normal when all counts are 0; do not chain with `&&`).

### Phase 2: Code wiring
- [x] 2.1 Apply `drafts/wiring.patch`
      (`git apply --check .artifacts/alice_game/drafts/wiring.patch && git apply .artifacts/alice_game/drafts/wiring.patch`),
      or make the 5 changes of §6.2 by hand.
- [x] 2.2 `git diff --stat` shows the 5 code files, plus the Phase 0.5 `../.agents/AGENTS.md` line, this plan (because of
  the ticked boxes) and any baseline owner edits recorded in 0.2.

### Phase 3: Tests
- [x] 3.1 `cp .artifacts/alice_game/drafts/AliceGameTest.kt feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/AliceGameTest.kt`
- [x] 3.2 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --tests "com.funhouse.funhouse_engine.AliceGameTest" --console=plain`:
      `1 classes, 22 tests, 0 failures` (XML check of 0.4).
- [x] 3.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`:
      `14 classes, 183 tests, 0 failures` (XML check of 0.4).
- [x] 3.4 Restore the `.sav.json` files.

### Phase 4: Icon
- [x] 4.0 Owner: put the icon in the drawable folder and name it (Q1). Done 2026-12-17: `alice_white_rabbit.png` (D11, committed in `5949567`).
- [x] 4.1 Check `alice_white_rabbit.png` (§6.3, step 1, with `python3 -B`).
- [x] 4.2 Map it in `GameImageMapper.kt` (§6.3, step 2). (`tools/alice_guide.py` and `drafts/ALICE_GUIDE.md` already name `alice_white_rabbit`.)
- [x] 4.3 `./gradlew :composeApp:compileKotlinDesktop` passes.

### Phase 5: Docs
- [x] 5.1 `cp .artifacts/alice_game/drafts/ALICE_GUIDE.md feature/funhouse-engine-kotlin/ALICE_GUIDE.md`
- [x] 5.2 `../.agents/AGENTS.md` (`- **FunHouse Engine**:` bullet; line 29 while the 0.5 `Active plan:` block is present).
- [x] 5.3 `../.docs/HOW_IT_WORKS.md` (lines 4, 16-17, 60, 114, 139). Count the games and `composeResources/files` again.
- [x] 5.4 `../README.md`.
- [x] 5.5 The six `about_*.md` files (line 22 and the Alice block). Run
      `grep -c "Alice's Adventures in Wonderland" shared/common/src/commonMain/composeResources/files/about_*.md`: each
      of the 6 files prints 3 (line 22, the block heading, and the disclaimer, which quotes the book title).
- [x] 5.6 `../.agents/TODO.txt` (keep every owner line; tick and move the Alice line).
- [x] 5.7 `../.agents/GAME_IDEAS.md` (§6.5: update `updated` date on line 3, built-games sentence, normalize Gulliver plan paths to `.artifacts/GULLIVER_GAME_PLAN.md`, rights sentence, Alice row marked built).
- [x] 5.8 `git grep -n "The Adventures of Gulliver" -- '*.md' '*.txt'`: every doc line that lists the engine games also
  lists Alice (short name `Alice` on `../.docs/HOW_IT_WORKS.md` line 60; full title elsewhere) — except the Gulliver
  guide, `gulliver.md`, the Gulliver about blocks, the Gulliver plan, this plan, the plans in `.artifacts/`, the
  files in `store/` (owner, §6.5), and two lines about Gulliver only: the Gulliver line of `.agents/TODO.txt` (owner
  line, do not change it) and the Gulliver row of `.agents/GAME_IDEAS.md` (line 35).

### Phase 6: Desktop verification (agent)
- [x] 6.1 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`: `14 classes, 183 tests, 0 failures`.
      Restore the `.sav.json` files.
- [x] 6.2 `./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs --console=plain`
      passes (`assembleDebug` builds the Android debug APK, as the workspace rule "assemble all targets" asks; about
      5 minutes from a cold build). Never run plain `./gradlew assemble` (it also builds release versions).
- [x] 6.3 `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64 --console=plain`: verify that the task was **not**
      `SKIPPED` and that `../composeApp/build/bin/iosSimulatorArm64/debugFramework/composeApp.framework` exists (§3, fact
  20). On an Intel Mac where Kotlin/Native marks the task `SKIPPED`, tick this box as
      `- [x] 6.3 → skipped on this Mac, moved to owner step 7.9 (...)`, record it in the status header and §11, and
  continue with 6.4.
- [x] 6.4 → moved to owner step 7.8 (no desktop GUI screenshot/click tool available). Play on desktop. This step needs a tool that can take screenshots and click and type in a window. Start the
      app in the background with `./gradlew :composeApp:run` (window title "FunHouse"). **If you have no such tool,
      do not guess the results:** tick this box as `- [x] 6.4 → moved to owner step 7.8 (no desktop GUI screenshot/click
      tool available). ...`, move these checks to the owner as step 7.8, write this in the status header and in §11, and
      continue with 6.5. Check:
      - "Alice" shows once in the **Advent** category (single player) and once in the **Multip** category (multi
        player), with the white-rabbit icon of Phase 4 (`alice_white_rabbit.png`). The label fits under
        the icon. (Cards are sorted by `title`, so "Alice" appears under **A**.)
      - Single player: (enter a player handle first if asked) `"Welcome to Alice's Adventures in Wonderland!"`, the
        `alice.csv` description, `"Your goal is to …"`, `"Would you like instructions?"`, and (after `no`)
        `"You are …"` show.
      - `help` shows `Available commands:`. The navigation-bar **Help** button (`?` icon, not the command-grid shortcut)
        renders `alice.md` (its back arrow resumes the game). `about` shows
        `"Alice's Adventures in Wonderland / Version 1.0 / From the books of 1865 and 1871 by Lewis Carroll."`.
      - Walk to the Riverbank (§5.8) and play walkthrough 3 (Kitty's wool) and walkthrough 4 (the gloves and fan).
        `score` goes up.
      - In the Drawing Room, try `in` without Kitty: the shut-way message shows.
      - Walk `down` into the Rabbit Hole without the candle: the dark text shows, and `down` again still works.
      - The navigation-bar **About** button (game icon, not the command-grid shortcut) shows the `alice_white_rabbit`
        icon, `"Alice's Adventures in Wonderland / From the books of 1865 and 1871 by Lewis Carroll. / Created in 2026."`
        and `funhouselicense.txt` (its back arrow resumes the game).
      - **Info** shows the Alice credit in English (all 6 languages were checked as text in 5.5).
      - Multi player: **Host a new game** starts with `"Welcome to Alice's Adventures in Wonderland!"` and shows the
        `Hosting · <ip>:8082 · 1 player` subtitle.
      - Close the window, then restore the `.sav.json` files.
- [x] 6.5 Remove the `Active plan:` line from `../.agents/AGENTS.md` (§6.5). Restore the `.sav.json` files.
      `git status --short` shows only the modified and added app/doc files of §6, this plan, `.artifacts/alice_game/`
      if changed, and the baseline owner files recorded in 0.2. Nothing new is staged (`git diff --cached --name-status`
      is empty, or matches only the pre-staged owner changes recorded in 0.2).
- [x] 6.6 Update the status header and §11. Make sure every Phase 6 box is ticked (6.3 and 6.4 may say "moved to owner
      step 7.x"). Tell the owner what is ready to review and which owner steps of Phase 7 are open.

### Phase 7: Owner steps
- [x] 7.1 Owner: make the icon and answer Q1. Done: `alice_white_rabbit.png` (D11, committed in `5949567`). The agent does Phase 4 in order.
- [x] 7.2 Owner: confirm or change the defaults D4-D9 (Q3). Done: all confirmed (D10).
- [ ] 7.3 Owner: web tests (`./devserver`, then play Alice in the browser).
- [ ] 7.4 Owner: read the texts (`alice*.csv` and `alice.md`; before Phase 1, the same files in `drafts/`).
- [ ] 7.5 Owner: trademark search (Q2, D9). Update the store texts in `../store` if wanted: in
      `store/description_google.txt`, bump the game counts on lines 1 and 6 — `34` → `36` (`44a9510` bumped line 6 for
  Gulliver without bumping line 1's `34` to `35`; with Alice there are `22` adventures + `4` arcade + `5` skill +
      `3` chance + `2` chatbots = `36` visible games), `21` → `22`, `11` → `12` — and add
      `Alice's Adventures in Wonderland` to the `Timeless Story Adventures` list on line 8; in
      `store/short_description_google.txt`, bump the game count `34` → `36` on line 1.
- [ ] 7.6 Owner: review the diff, bump the version (`../gradle/libs.versions.toml`, `iosApp/project.yml`, and
      `.docs/published_versions.md` + `website/versions.json` when publishing), commit. If you then move this plan
  to `.artifacts/` (as for the earlier plans), update the three links to `ALICE_GAME_PLAN.md` in
      `.agents/TODO.txt` (the Alice line) and `.agents/GAME_IDEAS.md` (line 4 and the Alice row).
- [ ] 7.7 Owner: on the iPhone, open the game once and check that the label "Alice" and the icon look right.
- [ ] 7.8 Owner: only if the agent could not do 6.4. Do the checks of 6.4.
- [ ] 7.9 Owner: only if 6.3 was skipped (§3, fact 20). On an Apple Silicon Mac, run
      `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` and check that the task is not `SKIPPED` and that
      `../composeApp/build/bin/iosSimulatorArm64/debugFramework/composeApp.framework` exists (or build the app in Xcode,
  see `README.md`).

---

## 8. Test plan

`AliceGameTest.kt` (desktop, `kotlin.test`, uses `defaultAliceGameSingle` and
`engine.start("alicesingle", isMultiplayer = false)`):

| Test | Checks |
| :--- | :--- |
| `testAliceDataFilesAreConsistent` | 44 places, 80 objects, 15 goals; title "Alice's Adventures in Wonderland"; start places [1, 5, 13, 30]; numbers 1..N; every exit goes to a real place; two dark places, each with a get,turn light and a dark text; three shut ways, each with a message and an object that opens it; nicknames are unique and not parser words; `key`, `door`, `kitty`, `mirror`, `crown`, `archway`, `candle` and `rabbit` exist; one mission per room, `start` only, on a startable object in that room, with items that can be carried; two finish missions; no `%` in any text. |
| `testNoWordsFromOtherAdaptations` | None of the §4 words is in the six data files. |
| `testMission…` (15 tests) | Each walkthrough of §5.8. The test starts the game, reads the random start place, walks to the Riverbank, then sends the commands. It checks: no parser error, one "Ok. You got it." per `get`, and the mission text (owner or non-owner) shows. |
| `testShutWaysDarkPlaceMissingItemsAndAbout` | `in` in the Drawing Room shows the looking-glass message; the Rabbit Hole with no light shows the dark text; `e` in the Long Hall shows the little-door message; `open door` with nothing carried shows "You are not ready for this action."; `start rabbit` without the gloves and fan shows the hint; `about` shows "Alice's Adventures in Wonderland\nVersion 1.0". |
| `testRabbitWithOnlyTheGlovesGivesAHint` | The gloves alone give the White Rabbit's hint, and the mission does not complete. |
| `testReadTheStorybookTheBottleAndThePoem` | `read storybook`, `read bottle` and `read poem` print their texts. |
| `testMarmaladeJarGivesSavedPoints` | Bonus drop 1 adds 50 saved points. |
| `testThimbleGivesSavedPoints` | Bonus drop 2 adds 50 saved points. |

Not covered by a test (random start place): a start in the Drawing Room, at the Mushroom or in the Garden of Live
Flowers is covered only when the random start picks it. The design simulator checks all four routes to the Riverbank.

Verification run 1 on 2026-12-16 (throwaway worktree at `263381b` in the session scratchpad; first the Gulliver plan's
six data drafts, `GulliverGameTest.kt` and its wiring patch; then the Alice wiring of §6.2, the six Alice data drafts
and `AliceGameTest.kt`; no icon, no docs):
- `alice_design.py` prints `OK: 44 places, 80 objects, 15 goals; all routes and walkthroughs pass`. The most items
  that a walkthrough carries is 4. `alice_content.py` prints `OK: … (7951 words)`. No `%` and no §4 word in the six
  data drafts. Running the three tools again does not change any draft (MD5), and no `tools/__pycache__` is made.
- Alice tests: 22/22 on the first run. All engine tests: 183/183 in 14 classes (161 in 13 with Gulliver only).
- `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs
  :composeApp:linkDebugFrameworkIosSimulatorArm64` pass (87 s, Apple Silicon; `../local.properties` copied in first,
  §3, fact 18).
- `drafts/wiring.patch` applies to the tree with the Gulliver patch (checked with `git apply -R --check` after the
  Alice changes). It does **not** apply to the live tree at `263381b`, because Gulliver is not wired there yet (§3,
  fact 19).
- `composeResources/files` has 150 files with both games.
- Not verified: 6.4 (interactive desktop play), the icon (Q1) and the docs of Phase 5. The worktree was removed.

Re-check 2 on 2026-12-16 (Rev 3 review; live tree at `67a4dbe`, after `3876b1f` executed the Gulliver plan and
`44a9510`–`67a4dbe` updated the store description, build 175, Gradle 9.9.4 and `../website/versions.json`):
- Updated `tools/alice_guide.py` line 31 from `(agent default, open for the owner)` to `(owner decision)` (matching D10)
  and regenerated `drafts/ALICE_GUIDE.md`. All three Python tools pass (`44 places, 80 objects, 15 goals`; `7951 words`)
  with 100% MD5 parity on `drafts/*` and no `tools/__pycache__`. All 44 place descriptions match their exit directions,
  and all six data drafts have 0 `%` characters and 0 §4 forbidden words.
- `git apply --check .artifacts/alice_game/drafts/wiring.patch` passes cleanly on the live tree at `67a4dbe`.
- All §6.2, §6.3 and §6.5 line numbers and baseline counts (`47` entries in `DefaultGameList.kt`, `46` on iOS, `11`
  multiplayer engine games, `144` files in `composeResources/files`, `13` test classes and `161` tests in
  `../feature/funhouse-engine-kotlin`, `22` lines in `.agents/TODO.txt`) match `67a4dbe`.

Re-check 3 on 2026-12-17 (Rev 4 review; live tree at `3639422`, which changed only `../.agents` and `.artifacts/`
files after `67a4dbe`):
- `git apply --check .artifacts/alice_game/drafts/wiring.patch` passes. The three Python tools print OK
  (`44 places, 80 objects, 15 goals`; `7951 words`), the drafts keep the same MD5, and no `tools/__pycache__` is made.
- In a throwaway worktree at `3639422` (`../local.properties` copied in; the wiring patch, the six data drafts and
  `AliceGameTest.kt` added; no icon, no docs): `:feature:funhouse-engine-kotlin:desktopTest --rerun` gives
  `14 classes, 183 tests, 0 failures` and rewrites the two `.sav.json` files (§3, fact 14).
  `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs
  :composeApp:linkDebugFrameworkIosSimulatorArm64` passes in 1 min 52 s on Apple Silicon; the iOS task is not
  `SKIPPED` and `composeApp.framework` exists. The worktree was removed.
- `:composeApp:assembleDebug` (new in step 6.2) passes on the live tree at `3639422` (5 min 11 s).
- Baseline counts match again: 47 game entries (46 on iOS), 11 multi-player engine games, 144 files in
  `composeResources/files`, 13 test classes and 161 tests, 22 lines in `../.agents/TODO.txt`. All §6.2, §6.3 and §6.5
  line numbers match. The only code files that name Gulliver are the five files of §6.2 and `GameImageMapper.kt`, so
  the wiring is complete. No other game uses a nickname that starts with `alice`. A saved game list
  (`gameListSaved.json`) is merged with `defaultGameList`, so Alice also shows on existing installs.
- Icon (after D11): in a second throwaway worktree at `3639422` with the wiring patch, the six data drafts, the
  owner's `alice_white_rabbit.png` and the two `GameImageMapper.kt` lines of §6.3 step 2,
  `:composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs :composeApp:linkDebugFrameworkIosSimulatorArm64`
  passes (1 min 44 s). The worktree was removed. Not verified: how the icon looks in the app (step 6.4).
- Found and fixed in this plan: the about-page count of step 5.5 is 3, not 2 (the disclaimer quotes the book title);
  the `../.agents/GAME_IDEAS.md` line 4 replacement of §6.5 left a space before the comma; step 5.8 did not skip the Gulliver
  line of `TODO.txt` and the Gulliver row of `GAME_IDEAS.md`.

Re-check 4 on 2026-12-17 (Rev 5 review; live tree at `5949567`, which committed Rev 4/4.1, `alice_white_rabbit.png`
and the four `unused_drawables/alice_*.png` candidates):
- Updated `tools/alice_design.py`, `tools/alice_content.py` and `drafts/AliceGameTest.kt` to move `shawl` (64) out of
  mission room 34 to place 37 (`on the River of Rushes`) and `cake` (71) out of mission room 38 to place 42
  (`at the Last Brook`), add a `check_data()` guard keeping all Looking-Glass and finish mission rooms free of get-able
  items (leaving only the two book-canonical Wonderland items `key` in 8 and `thimble` in 10, DD10), and add an
  explicit `leads in` cue to place 43 (`on the Eighth Square`). Updated `tools/alice_guide.py` with the
  `alice_white_rabbit` icon line and regenerated `drafts/alice*.csv` (`7956 words`) and `drafts/ALICE_GUIDE.md`.
- All three Python tools pass (`44 places, 80 objects, 15 goals`; `7956 words`) with 100% MD5 idempotency on
  `drafts/*`, no `tools/__pycache__`, 0 `%`/`$`/`\` characters, and 0 §4 forbidden words.
- Live baseline `:feature:funhouse-engine-kotlin:desktopTest --rerun` passes (`13 classes, 161 tests, 0 failures`;
  `.sav.json` restored). `git apply --check .artifacts/alice_game/drafts/wiring.patch` passes cleanly at `5949567`,
  and all §6.2, §6.3 and §6.5 line numbers and counts match `5949567`.
- In a throwaway worktree at `5949567` (`../local.properties` copied in; `wiring.patch`, the six updated data drafts,
  `AliceGameTest.kt` and the `GameImageMapper.kt` mapping for `alice_white_rabbit` applied):
  `:feature:funhouse-engine-kotlin:desktopTest --rerun` gives `14 classes, 183 tests, 0 failures` (`22 tests, 0
  failures` in `AliceGameTest`), and `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop
  :composeApp:compileKotlinWasmJs :composeApp:linkDebugFrameworkIosSimulatorArm64` passes in 1 min 35 s on Apple
  Silicon (the iOS task is not `SKIPPED` and `composeApp.framework` exists). The worktree was removed.

---

## 9. Risks

| Risk | What to do |
| :--- | :--- |
| A trademark on "ALICE IN WONDERLAND", "ALICE'S ADVENTURES IN WONDERLAND", "THROUGH THE LOOKING-GLASS" or "ALICE" in class 9, 28 or 41. | The title is the book's own title (D4), not the film title. Trademark search before release (Q2, D9). If the search finds a problem, a different title (for example "Alice and the Looking-Glass") needs only changes in `alice_content.py`, `alice.json`, the wiring and the docs. |
| The owner later prefers the title "Alice in Wonderland" (D1; D10 keeps the book's title). | §10. The title is in six places: `TITLE` in `alice_content.py`, `alice.json`, `drafts/wiring.patch` (Utils.kt titles and about, GengameKotlin.kt about), `AliceGameTest.kt`, `alice.md` (heading) and §6.5 (docs and about pages). |
| The icon copies the Disney or Burton look by accident. | Q1 asks for an original design from the book, and names safe subjects. |
| A later text change adds a film word. | `alice_content.py` refuses the §4 words, and `testNoWordsFromOtherAdaptations` checks them. |
| A later change touches one of the Gulliver lines that `wiring.patch` expects. | Gulliver is done (`3876b1f`), and `git apply --check` passes at `5949567`. If a later commit shifts context so `git apply --check` fails in Phase 0.2, make the 5 changes by hand (§6.2) and log it in §12. |
| The shut ways open for all players (engine rule). | Accepted, as in the other engine games. |
| Two finish missions can end multi-player games early. | Accepted engine rule. Fewer finish missions than Oz and Gulliver (four), so games last longer. |
| The texts (about 7956 words) are new and the owner has not read them yet. | Phase 7.4. Change texts in `tools/alice_content.py` (§10). |
| The game count in HOW_IT_WORKS changes when other games are added. | Count again in Phase 5. |
| Tests change the `.sav.json` files. | Restore them after each run (§3, fact 14). |
| On an Intel Mac, step 6.3 ends with `BUILD SUCCESSFUL` but builds no iOS code (§3, fact 20). | Step 6.3 checks for `SKIPPED` and for `composeApp.framework`. If the task was skipped, the iOS build goes to the owner (7.9). |

---

## 10. How to change the design

1. Change `tools/alice_design.py` (map, objects, missions, walkthroughs) or `tools/alice_content.py` (texts, title,
   forbidden words).
2. Run `python3 -B .artifacts/alice_game/tools/alice_design.py`. It must print `OK`. It simulates every walkthrough
   with the engine rules of §3.
3. Run `python3 -B .artifacts/alice_game/tools/alice_content.py`. It writes the master CSV and the three data CSV
   drafts and checks the column counts with a copy of the engine's CSV parser, `%` and the forbidden words. Then run
   `python3 -B .artifacts/alice_game/tools/alice_guide.py`. Make sure `tools/__pycache__` does not exist.
4. If a walkthrough, a message, a title or a count changed, change `drafts/AliceGameTest.kt`, `drafts/alice.md`,
   `drafts/alice.json`, `drafts/wiring.patch` and the tables in §5 (`alice_design.py --md`).
5. If the app files exist already (after Phase 1), copy the new drafts over them and run Phase 3 again.
6. Add a line to §11.
7. **To do Alice before Gulliver:** make the 5 changes of §6.2 by hand after the Oz lines instead of the Gulliver
   lines, and use the Oz-only text of the docs (the Gulliver plan's §6.5 "before" text), with the counts 47 / 46,
   eleven, 144 files, 13 classes and 161 tests. Then the Gulliver plan must put its lines after the Alice lines. Log
   it in §11 of both plans.

After Phase 6, the files in the app are the source. If someone changes them directly, the tools are out of date:
note it in §11.

---

## 11. Changelog

| Rev | Date | Change |
| :- | :--- | :--- |
| 1 | 2026-12-16 | Plan created after the owner asked for the plot and the locations and then pasted the plan instruction without answers to the six questions. The agent's recommended answers are the defaults D4-D9 (Q3). Design, texts and drafts made with the tools of `alice_game` (copied from the Gulliver tools). Changes from the proposal: 44 places instead of about 55 (DD4); 15 missions as proposed, but the Mock Turtle has no mission and Humpty Dumpty's mission is the poem, not the egg (DD8); four small additions for items (DD16). The plan runs after the Gulliver plan (§3, fact 19). Verified in a throwaway worktree at `263381b` with the Gulliver plan applied (§8). No app file changed. |
| 2 | 2026-12-16 | The owner confirmed the defaults D4-D9 ("Keep the defaults"): new D10, Q3 closed, Q2 accepted, step 7.2 ticked, status header updated. No design, text or draft changed. |
| 3 | 2026-12-16 | Plan reviewed and synced at `67a4dbe` (after `GULLIVER_GAME_PLAN.md` was executed in `3876b1f` and `44a9510`–`67a4dbe` updated store/versions/Gradle 9.9.4). Normalized `../.artifacts/GULLIVER_GAME_PLAN.md` to repo-root-relative `.artifacts/GULLIVER_GAME_PLAN.md` across this plan and updated §6.5 / `5.7` so `GAME_IDEAS.md` matches its current working-tree text and normalizes lines 4 and 35 to `.artifacts/GULLIVER_GAME_PLAN.md`. Updated `tools/alice_guide.py` and `drafts/ALICE_GUIDE.md` from `(agent default, open for the owner)` to `(owner decision)` (D10). Fixed `isComposableTextGame` → `isThreadBasedGame` in §6.2 item 4, fixed `step 0.4` → `step 0.5` in §6.5 (`AGENTS.md`), and anchored §6.2, §6.3 and §6.5 line numbers to `67a4dbe`. Preserved pre-staged baseline owner changes in `0.2` and `6.5`, noted `grep -c '%'` exit code 1 in `1.2`, hardened deferred Phase 4 (`[a-z][a-z0-9_]*` resource naming check, `python3 -B` + no `tools/__pycache__`, post-Phase 6 multi-target build and close-out checks in `4.3`), and moved the `about_*.md` CLI `grep -c` check from GUI step `6.4` to `5.5`. Added §3 fact 20, a stricter step `6.3` (check for `SKIPPED` and `composeApp.framework`), owner step `7.9` and a §9 risk for Intel Macs; disambiguated navigation-bar **Help** / **About** buttons from command-grid shortcuts in `6.4` and specified how to tick deferred `6.3` / `6.4` boxes; updated `7.5` (`store/*` counts and prose) and `7.6` (`website/versions.json`); added Re-check 2 to §8. |
| 4 | 2026-12-17 | Owner asked for a review for completeness and accuracy. Reviewed at `3639422` (plan-only commit; no app change since `67a4dbe`) and verified again in a throwaway worktree (§8, Re-check 3). Fixed: step 5.5 expects 3 matches per about page, not 2; the §6.5 `../.agents/GAME_IDEAS.md` line 4 replacement must include the space before `and`; step 5.8 now skips the Gulliver line of `TODO.txt` and the Gulliver row of `GAME_IDEAS.md`. Removed the "if not moved yet" case from step 0.1 (the Gulliver plan is in `.artifacts/`). Step 6.2 now uses `:composeApp:assembleDebug` instead of `compileDebugKotlinAndroid` (workspace rule "assemble all targets"; verified). Step 7.6 now says to update the two plan links if the owner moves this plan to `.artifacts/`. Status header updated. No design, text or draft changed. |
| 4.1 | 2026-12-17 | The owner chose the icon `alice_white_rabbit.png` ("Yes, use it"): new D11, Q1 closed, 4.0 and 7.1 ticked. §6.3 and Phase 4 now name the file instead of `<icon>` (checked: `P (1024, 1024)`, about 73 KB, valid resource name, so no size reduction). Phase 4 no longer waits. Step 0.2 names the five untracked owner PNGs to preserve; step 6.4 expects the white-rabbit icon. Build with the icon mapped verified (§8, Re-check 3). The icon file and the four candidates in `../unused_drawables` were not changed. |
| 5 | 2026-12-17 | Plan reviewed and synced at `5949567` (which committed Rev 4/4.1, `alice_white_rabbit.png` and the four `unused_drawables/alice_*.png` candidates). Synced status header, Attachments, D11, §3 fact 19, §6.2, §6.3, §6.5, `0.1`, `0.2`, `4.0`, `4.2`, `6.4` and `7.1` to `5949567`, and pre-updated `tools/alice_guide.py` and `drafts/ALICE_GUIDE.md` with `alice_white_rabbit` so `alice_game` stays read-only during execution. Moved `shawl` (64, place 34 → 37) and `cake` (71, place 38 → 42) out of Looking-Glass mission rooms so `get` there does not print unrelated hints or auto-complete missions, added a `check_data()` guard in `tools/alice_design.py`, documented the two book-canonical Wonderland exceptions (`key` in 8, `thimble` in 10) in DD10 and the fifth item placement in DD16, updated walkthroughs 12 and 14 in `tools/alice_design.py`, `drafts/AliceGameTest.kt` and §5, added an explicit `leads in` cue to place 43 (`7956 words` in `0.3`, §8 and §9), and regenerated the CSV and guide drafts. Fixed the Play Store visible-game count in `7.5` (`34` → `36`, since `44a9510` did not bump line 1 for Gulliver), fixed the archive link count in `7.6` (`two` → `three`), and added line 3's `updated <date>.` edit for `GAME_IDEAS.md` in §6.5 / `5.7`. Verified 183/183 engine tests (22/22 Alice) and all four platform builds in a throwaway worktree (§8, Re-check 4). |
| 6 | 2026-12-17 | Executed Phases 0–6 on `37d4a82`. Copied the 6 Alice data files (0 `%` chars), applied `drafts/wiring.patch` (5 code files), copied `AliceGameTest.kt` (22/22 pass; 183/183 in 14 classes), mapped `alice_white_rabbit` in `GameImageMapper.kt`, copied `ALICE_GUIDE.md`, and updated `../.agents/AGENTS.md`, `.docs/HOW_IT_WORKS.md` (`49`/`48`, `twelve`, `150` files), `README.md`, all six `about_*.md` files (3 matches each), `.agents/TODO.txt` and `.agents/GAME_IDEAS.md`. Verified `:feature:funhouse-engine-kotlin:desktopTest --rerun` (`14 classes, 183 tests, 0 failures`), `:composeApp:assembleDebug`, `:composeApp:compileKotlinDesktop`, `:composeApp:compileKotlinWasmJs` and `:composeApp:linkDebugFrameworkIosSimulatorArm64` (not `SKIPPED`, `composeApp.framework` exists on Apple Silicon). Moved step 6.4 (desktop GUI play) to owner step 7.8 (no desktop GUI screenshot/click tool available). Restored `.sav.json` files and removed the `Active plan:` line from `.agents/AGENTS.md`. All changes left unstaged for owner review. |

---

## 12. Bug tracker

| ID | Date | Phase | Symptom | Cause | Fix | Status |
| :- | :--- | :- | :--- | :--- | :--- | :--- |
| — | | | No bugs yet. | | | |
