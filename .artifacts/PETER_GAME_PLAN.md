# Peter: a new FunHouse engine game (living plan)

**Status (Rev 9, 2026-12-08):** Phases 0–5 and automated Phase 6 checks (6.1–6.3, 6.5–6.6) are complete:
data files, code wiring, 16 Peter tests (68/68 engine tests), quantized `peter_pan_portrait.png` (280 KB) +
`GameImageMapper`, docs/about pages, and Android/Desktop/WasmJs/iOS Simulator compilation all pass.
Remaining before commit: **6.4** (interactive desktop `./gradlew :composeApp:run` check), **6.7** (owner confirms
deletion of `../.agents/peter_game/drafts`), and **Phase 7** (owner web tests, Q2 decision, version bump, commit).

**Icon:** changed by the owner to `peter_pan_pipes.png` (256-colour PNG). Phase 4 is complete.
**Rights:** Q2 (UK royalty right of Great Ormond Street Hospital) stays at default option (a) for now (confirmed by
the owner on 2026-12-08; does not block Phases 0-6). Q6 ("Neverland" is a trademark of the hospital's charity) is
answered: option (b), already in the drafts.
**Owner steps:** web tests and final check of Q2 before UK release (Phase 7). The executing agent tests on desktop only.

**Owner:** Luiz Valdetaro. **Rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).

All paths in this plan are relative to the FunHouse repository root (`~/valdetaro/FunHouse`), unless they start
with `~`.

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

### Attachments (`../.agents/peter_game`)

All files below are verified. Copy them, do not type them again.

| File | Content | Goes to |
| :--- | :--- | :--- |
| `drafts/peter.csv` | Master file (9 lines) | `../shared/common/src/commonMain/composeResources/files/peter.csv` |
| `drafts/peterplaces.csv` | 39 places + header (20 columns) | same folder, `peterplaces.csv` |
| `drafts/peterobjects.csv` | 64 objects + header (14 columns) | same folder, `peterobjects.csv` |
| `drafts/petergoals.csv` | 9 missions + header (15 columns) | same folder, `petergoals.csv` |
| `drafts/peter.json` | Game descriptor | same folder, `peter.json` |
| `drafts/peter.md` | Player help (English) | same folder, `peter.md` |
| `drafts/PeterGameTest.kt` | 16 desktop tests | `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/PeterGameTest.kt` |
| `drafts/PETER_GUIDE.md` | Map, missions and walkthroughs for developers | `../feature/funhouse-engine-kotlin/PETER_GUIDE.md` |
| `drafts/wiring.patch` | The code changes of §6.2 for 5 files (made from the verified worktree) | apply with `git apply` |
| `tools/peter_design.py` | Design model and simulator of the engine rules | stays here |
| `tools/peter_content.py` | All CSV texts, CSV writer and validator | stays here |

---

## 1. Goal and scope

Add a new text adventure, **Peter**, to the FunHouse engine (`../feature/funhouse-engine-kotlin`, `GengameKotlin`).
It is like *Pinocchio* and *Steam Boat*: CSV data files, a multi-player entry (`peter`) and a single-player
entry (`petersingle`), help file, tests, docs and an about-page credit in 6 languages.

The story comes only from J. M. Barrie's books *Peter and Wendy* (1911) and *Peter Pan in Kensington Gardens*
(1906). See §4 for the rights rules.

Out of scope:
- Changes to the engine logic. The game uses the engine as it is. Only the `about` text gets a new line.
- A localized help file. All engine games have English help only (`GameHelp.kt` has no language lookup).
- The version bump (`versionCode` / `versionName`). The owner does it.
- Web tests. The owner does them (Phase 7).

---

## 2. Decisions

### 2.1 Owner decisions

| # | Date | Decision |
| :- | :--- | :--- |
| D1 | 2026-12-08 | Use the original story by J. M. Barrie, not the Disney film. All characters and places must come from the books. Avoid trademark and copyright problems. |
| D2 | 2026-12-08 | The owner approved the plot (§5). |
| D3 | 2026-12-08 | Title: first "Peter and Wendy", then changed to **"Peter"**. Nicknames `peter` / `petersingle`, files `peter*`. Subtitle: "From the 1911 book by J. M. Barrie". |
| D4 | 2026-12-08 | The fairy is **"Tink"** only. Never use her long name. |
| D5 | 2026-12-08 | Tiger Lily, option (A): she stays in the game as a brave princess of the Neverland. The game does not show her tribe and uses none of the book's racist words or pictures. |
| D6 | 2026-12-08 | Icon: changed by the owner to `../shared/common/src/commonMain/composeResources/drawable/peter_pan_pipes.png` (1024 × 1024, quantized to 256 colours). |
| D7 | 2026-12-08 | The agent tests on desktop. The owner does the web tests later. |
| D8 | 2026-12-08 | All docs must be updated (§6.5). The plan is a living document in `../.agents`. |

### 2.2 Design decisions (agent)

| # | Decision | Why |
| :- | :--- | :--- |
| DD1 | Four start places: 1 (Night Nursery), 10 (Broad Walk), 20 (Home Under the Ground), 28 (Mermaids' Lagoon shore). | Like Pinocchio. Players start in different parts of the story. |
| DD2 | Maximum 5 objects carried. | Walkthrough 2 needs exactly 5. |
| DD3 | Mission 2 starts with `start tigerlily`. The pirates' dinghy is only scenery. | The player helps Tiger Lily herself. |
| DD4 | The Coral Caves (30) need the lantern, not the night-light. | It makes the Tiger Lily route shorter. |
| DD5 | Starkey's hat has the nickname `tarpaulin`. | John's hat already has `hat`. Nicknames must be unique. |
| DD6 | The three shut ways use the nicknames `window`, `caves` and `ladder` in the help. Each is a real object in the room of the shut way. | `open window` reads well. The parser accepts any nickname that exists. |
| DD7 | Dark place names start with "in", "on" or "at". | Engine rule (§3, fact 5). |
| DD8 | The routes from the start places to the Night Nursery have no `get`. | A `get` of an item that is already carried prints nothing, so a test would fail. |
| DD9 | Two bonus drops (+50 each): the acorn button in the Night Nursery, the piece of eight in Mr. Darling's Dressing Room. | Like Pinocchio's two bonus drops. |
| DD10 | Greeting: "Second to the right, and straight on till morning!" | Barrie's words from the book (public domain). Never "second star". |
| DD11 | The about pages get only the public-domain line and the line "not made, approved or sponsored by The Walt Disney Company". | Same as the Pinocchio and Steam Boat credits. See Q2. |
| DD12 | The goal room of mission 3 is the Night Nursery. The finish missions end the game for the player who completes them. | Engine rule (§3). Same as the other games. |

### 2.3 Open questions

| # | Question | Who | Status |
| :- | :--- | :--- | :--- |
| Q1 | Filename of the menu icon. | Owner | Answered 2026-12-08: `peter_pan_portrait.png`, then changed by the owner to `peter_pan_pipes.png` (D6). |
| Q2 | What to do about the UK royalty right of Great Ormond Street Hospital (GOSH)? Facts in §4.1. The right is UK only and gives money, not a veto. The hospital says it covers the novels too, and it lists stage, publications, ebooks, radio, TV and films, but not games. It is not clear if a game app in the UK must pay. Options: (a) do nothing; (b) ask GOSH's agent before the app with Peter is released in the UK; (c) also thank GOSH in the about pages (goodwill only, it does not settle a royalty). | Owner | Open (kept at default **(a)** for now, confirmed by the owner on 2026-12-08; does not block Phases 0-6). No text about GOSH. This plan is not legal advice. 2026-12-08: the owner asked if it helps not to use the name "Peter Pan" (in the title, or even in the story). Answer: no. The royalty right follows the content (the play, a substantial part of it, or an adaptation of it), not the name. The name matters for trademarks only, and the title is already "Peter" (D3). See §4.1. |
| Q3 | Keep `../.agents/peter_game` after the work is done? | Owner | Answered 2026-12-08: when the plan is done with success, **ask the owner to confirm, then delete `../.agents/peter_game/drafts`** with `rm -rf` (never `git rm`, so nothing is staged; step 6.7). Keep `tools/`. |
| Q4 | Make the icon smaller? It is 670 KB; the Pinocchio badge is 260 KB at the same 1024 × 1024. A 256-colour copy (§6.3, step 1) is 279 KB and looks the same (tested on a scratch copy on 2026-12-08). | Owner | Answered 2026-12-08: **yes**, use 256 colours (step 4.1). |
| Q5 | Four more new images are in the drawable folder: `peter_pan_hovering.png` (348 KB), `peter_pan_pipes.png` (483 KB), `peter_pan_ship.png` (677 KB), `peter_pan_soaring.png` (490 KB). Nothing uses them. Compose puts every file of that folder into every app build (about 2 MB more). Keep them for later use, or move them out? | Owner | Answered 2026-12-08: do nothing in this plan. The owner added a separate task in `../.agents/TODO.txt` to audit unused drawables across the app. The agent touches only `peter_pan_portrait.png`. |
| Q6 | The website of the hospital's charity says "Neverland" is its registered trademark (countries and classes not given). The game uses "the Neverland" (the book's name) about 25 times: place 16 "on the Coral Shore of the Neverland", other place, object and mission texts, `peter.md`, the master description in `peter.csv`, and the game-list description in `Utils.kt` and `peter.json`. Options: (a) keep all; (b) keep it in the story texts, but take it out of the game-list description, which is the text people see before they play; (c) replace it everywhere (large text change; tests and guide change too). | Owner | Answered 2026-12-08: **(b)**. The game-list description in `defaultPeterGame`, `defaultPeterGameSingle` (§6.2, `drafts/wiring.patch`) and `drafts/peter.json` is now: "From J. M. Barrie's 1911 book: fly from a London nursery, sew on a lost shadow, save Tiger Lily, find a mother for the Lost Boys and beat Captain Hook on the Jolly Roger." The story texts keep "the Neverland". |

---

## 3. Engine facts and gotchas

These facts are from `GengameKotlin.kt`, `util/DatabaseLoader.kt` and the verification run. The Peter data
follows all of them.

1. Every mission uses the verb `start`, and each room has at most one mission.
2. Places and objects are numbered 1..N with no gaps. Nicknames are unique, one word and not parser words
   (`n`, `get`, `open`, `turn`, `the`, `old`, …: see `RESERVED` in `tools/peter_design.py`).
3. Place names include their preposition ("in the Hall"). The engine prints "You are " + name.
4. A dark place names its light object in the "Object Dependency" column. The light object has the verbs
   `get,turn`. **`turn` toggles the light**: a second `turn` switches it off.
5. A dark place name must start with "in ", "on " or "at ". For a dark place, `arrived()` (near line 1418) prints
   "You are %s" only when the name starts with one of these words. Otherwise it prints "You are in the %s", and
   the player sees "You are in the on the …".
6. A shut way is a negative exit number. To open it, carry an object with the verb `open` whose "Place to
   drop/open" is the target room, and type `open <nickname>`. The nickname can be any object that exists.
   `openDoor` works by room and opens the way for **all players**.
7. `cantGo` prints the place's message for **any** blocked direction when the message is not empty. So the
   message of places 1, 28 and 32 starts with "You can't go that way."
8. `get` or `drop` in a goal room runs that goal's check. It prints the goal's error text as a hint, or it completes
   the goal when the player carries the items.
9. A finish mission ends the game for the player who completes it, also when it is not that player's mission. Mission
   points repeat.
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

---

## 4. Rights and content rules

This section records the rules the design follows. It is not legal advice. The owner decides.

- **Sources (public domain):** *Peter and Wendy* (1911) and *Peter Pan in Kensington Gardens* (1906) by J. M.
  Barrie. In the United States, the text of the play *Peter Pan* (published 1928) is also in the public domain
  since 2024. In the UK there is one special right (§4.1, Q2).
- **Do not use** (the test `testNoWordsFromOtherAdaptations` checks these words in all six data files; in
  `peter.md` it skips the disclaimer line):
  - Disney names and terms: the long name of Tink, "pixie dust", "Tick-Tock" as a name of the crocodile, Skull
    Rock, Hangman's Tree, "Never Land" (two words), Cubby.
  - Disney looks: Nana as a St. Bernard (Barrie's Nana is a Newfoundland), Disney costumes and colours.
  - All songs: "Second Star to the Right", "Following the Leader" and others.
  - Other versions: *Hook* (1991) (Rufio, "Bangarang"), the *Starcatchers* books.
  - The book's racist words for Tiger Lily's people (D5).
- **Use the book's words:** Tink, fairy dust, the Neverland (in the story texts only, never in the game-list
  description: Q6), the crocodile (no name), the Home Under the Ground,
  the Never tree, Kidd's Creek, Marooners' Rock, the Neverbird, the Jolly Roger, Long Tom, Gentleman Starkey, Smee,
  Captain James Hook, Solomon Caw, Lock-out Time, the thrush's-nest boat, Nana the Newfoundland.
- **Disclaimer** (about pages and the last line of `peter.md`): characters and places come from the two books,
  which are in the public domain; the game is not made, approved or sponsored by The Walt Disney Company.

### 4.1 Great Ormond Street Hospital and "Neverland" (checked 2026-12-08)

- In 1929 Barrie gave his Peter Pan rights to Great Ormond Street Hospital for Children (GOSH), London. UK
  copyright ended on 31 December 1987.
- The UK *Copyright, Designs and Patents Act 1988*, section 301 and Schedule 6, then gave the charity (GOSH
  Children's Charity) a **right to a royalty** for ever. The exact text (checked 2026-12-08):
  - Para 1: "the work" means **the play** "Peter Pan" only. Words have their Part I (copyright) meaning.
  - Para 2(1): a royalty is due for "any public performance, commercial publication or communication to the
    public of the whole or any substantial part of the work or an adaptation of it". "Communication to the
    public" includes making it available online, so a free app or web game is not clearly outside it.
  - Section 21(3) defines "adaptation" of a play narrowly: a translation; a version that turns the play into a
    non-dramatic work (for example a novel), or the opposite; a version told mainly in pictures (a comic). So the
    novel *Peter and Wendy* can be an adaptation of the play. Whether a new game with its own text is "a
    substantial part" of the play or of the novel is not clear: UK courts can count copied story events and
    characters, not only copied words.
  - Para 3: no royalty for acts that copyright law allows anyway (for example fair dealing for quotation).
  - Para 2(2) and 5: the two sides agree a sum (or another form of payment). If they do not agree, the
    Copyright Tribunal sets a reasonable sum.
  - The Schedule gives no right to stop a use and names no remedy. It is a right to money.
- **The name does not change this.** If the game calls the boy "Peter" and never "Peter Pan", it is still the
  same story (Wendy, Hook, Tink, the Lost Boys, the crocodile with the clock). The name matters for trademarks
  only. The drafts use "Peter Pan" 7 times inside the story texts (the intro in `peter.csv` and `peter.md`,
  place 12, objects 2 and 6, mission 5) and once in a book title in the disclaimer.
- The game copies two short pieces of Barrie's text: Wendy's exam questions (the `paper`, object 29) and "second
  to the right, and straight on till morning" (greeting, intro, help). The rest of the text is new.
- **The app earns money:** it shows real ads on Android and iOS (`gcadslib`; no ads on desktop and web). So
  Peter is not a game without income, even if the game itself is free. No money lowers a fair royalty, but the
  right also covers "communication to the public", so it does not end the right.
- **Worst case in the UK:** the charity asks for a royalty for the UK use of the game. The sum is agreed, or set
  by the Copyright Tribunal. Outside the UK, nothing: the books and the play are in the public domain.
- The charity's site says the right covers "both the novelisations and the play", and lists stage performances,
  adaptations, publications, audiobooks, ebooks, radio, TV and films. It does not name games or apps. It says
  that in all other countries Peter Pan is now in the public domain.
- Contact for licensing, publishing, TV and film: the charity's agent, The Blair Partnership
  (Neverland@theblairpartnership.com).
- The same site says "Neverland" is a registered trademark of the charity (Q6).
- Sources: [CDPA 1988 s. 301](https://www.legislation.gov.uk/ukpga/1988/48/section/301),
  [Schedule 6](https://www.legislation.gov.uk/ukpga/1988/48/schedule/6),
  [GOSH: Peter Pan](https://www.gosh.org/about-us/peter-pan/copyright/),
  [Neverland: Peter Pan copyright](https://neverlandofficial.com/discover/peter-pan-copyright/).

---

## 5. Game design

The source of the design is `tools/peter_design.py` (map, objects, missions, walkthroughs) and
`tools/peter_content.py` (all texts). The tables below are copies. Make them again with
`python3 .agents/peter_game/tools/peter_design.py --md` if you change the model.

### 5.1 Story

The player is a London child at No. 14 who stayed awake on the night Peter Pan comes back for his lost shadow.
In the house, the player can sew Peter's shadow back on (Peter tries to stick it on with soap in the bathroom)
and make it up to Nana, whom Mr. Darling chained in the back yard after the medicine trick. To fly, the player
needs fairy dust from the Island in the Serpentine in Kensington Gardens, where the fairies dance after Lock-out
Time and Solomon Caw keeps the island. With the dust, the player opens the nursery window and flies over the
rooftops, among the stars and over the sea to the Neverland.

In the Neverland the player finds the Home Under the Ground (through a dark hollow tree), Tink's little room,
the Clearing where the Lost Boys build the little house for Wendy, the Mysterious River, the crocodile's mud bank,
the Mermaids' Lagoon, Marooners' Rock, the Neverbird's floating nest and Kidd's Creek, where the Jolly Roger lies.
The pirates pulled up the rope ladder. They fear only the tick of the crocodile that swallowed a clock, so
Mr. Darling's alarm clock opens the way on board.

Four missions end the game: defeat Captain Hook, save Tiger Lily, bring the children home, and give the Lost Boys
a mother. Five smaller missions give points.

### 5.2 Map (39 places)

Exits are in the order of the CSV columns: S, N, W, E, SW, SE, NW, NE, Up, Down, In, Out.

| # | Place | Exits | Points | Dark (light) |
| :- | :--- | :--- | :- | :--- |
| 1 | in the Night Nursery | s 2, out 2, up 13 (locked) | 5 |  |
| 2 | on the Landing | n 1, e 4, w 5, down 3 | 5 |  |
| 3 | in the Hall | up 2, w 6, e 7, s 9, out 9 | 5 |  |
| 4 | in the Bathroom | w 2, out 2 | 5 |  |
| 5 | in Mr. Darling's Dressing Room | e 2, out 2 | 5 |  |
| 6 | in the Drawing Room | e 3, out 3 | 5 |  |
| 7 | in the Kitchen | w 3, s 8, out 8 | 5 |  |
| 8 | in the Back Yard | n 7, in 7 | 5 |  |
| 9 | on the Street outside No. 14 | n 3, in 3, w 10 | 5 |  |
| 10 | on the Broad Walk in Kensington Gardens | e 9, s 11 | 5 |  |
| 11 | on the Shore of the Serpentine | n 10, e 12 | 5 |  |
| 12 | on the Island in the Serpentine | w 11 | 10 |  |
| 13 | over the Rooftops of London | down 1, in 1, up 14 | 10 |  |
| 14 | among the Stars | down 13, e 15 | 10 |  |
| 15 | over the Sea | w 14, down 16 | 10 |  |
| 16 | on the Coral Shore of the Neverland | n 17, e 28 | 10 |  |
| 17 | in the Wood | s 16, n 18, w 25, e 26, up 24 | 5 |  |
| 18 | among the Seven Hollow Trees | s 17, w 22, e 23, down 19 | 10 |  |
| 19 | in a Hollow Tree | up 18, down 20 | 10 | dark (nightlight, obj 1) |
| 20 | in the Home Under the Ground | up 19, n 21 | 15 |  |
| 21 | at Tink's Little Room | s 20 | 10 |  |
| 22 | in the Clearing | e 18 | 10 |  |
| 23 | on the Mysterious River | w 18, s 27 | 10 |  |
| 24 | in the Fairy Treetops | down 17, up 15 | 10 |  |
| 25 | on the Pirates' Trail | e 17, s 32 | 5 |  |
| 26 | in the Wolf Valley | w 17 | 10 |  |
| 27 | on the Crocodile's Mud Bank | n 23 | 10 |  |
| 28 | on the Shore of the Mermaids' Lagoon | w 16, e 29, down 30 (locked) | 10 |  |
| 29 | on Marooners' Rock | w 28, n 31 | 10 |  |
| 30 | in the Coral Caves | up 28 | 15 | dark (lantern, obj 49) |
| 31 | on the Neverbird's Nest | s 29 | 10 |  |
| 32 | at Kidd's Creek | n 25, up 33 (locked) | 10 |  |
| 33 | on the Deck of the Jolly Roger | out 32, down 37, w 35, e 36, n 34, up 39 | 15 |  |
| 34 | on the Quarterdeck | s 33 | 10 |  |
| 35 | in Hook's Cabin | e 33, out 33 | 15 | dark (lantern, obj 49) |
| 36 | in the Galley | w 33, out 33 | 10 |  |
| 37 | in the Hold | up 33, e 38 | 10 | dark (lantern, obj 49) |
| 38 | in the Powder Magazine | w 37 | 15 | dark (lantern, obj 49) |
| 39 | in the Crow's Nest | down 33 | 10 |  |

Regions: No. 14 (1-9), Kensington Gardens (10-12), the flight (13-15), the Neverland (16-27), the Mermaids' Lagoon
(28-31), Kidd's Creek and the Jolly Roger (32-39). The draft `PETER_GUIDE.md` has the map by region.

### 5.3 Objects (64)

Wt = weight (0 = cannot be taken). Pts drop = bonus for a drop in the drop place. Drop/open place = the drop
place, or the room that `open` makes reachable.

| # | Object name | Nickname | Loc | Wt | Pts drop | Drop/open place | Pts take | Status | Verbs |
| :- | :--- | :--- | :- | :- | :- | :- | :- | :--- | :--- |
| 1 | a nursery night-light | `nightlight` | 1 | 1 | 0 | 0 | 5 | off | get,turn |
| 2 | Peter's shadow | `shadow` | 1 | 1 | 0 | 0 | 10 |  | get |
| 3 | the nursery window | `window` | 1 | 0 | 0 | 0 | 0 |  | start |
| 4 | a row of three little beds | `beds` | 1 | 0 | 0 | 0 | 0 |  |  |
| 5 | the chest of drawers | `chest` | 1 | 0 | 0 | 0 | 0 |  |  |
| 6 | Peter Pan | `peter` | 4 | 0 | 0 | 0 | 0 |  | start |
| 7 | a cake of soap | `soap` | 4 | 0 | 0 | 0 | 0 |  |  |
| 8 | Mr. Darling's alarm clock | `clock` | 5 | 2 | 0 | 33 | 15 | closed | get,open |
| 9 | a bottle of Mr. Darling's medicine | `medicine` | 5 | 1 | 0 | 0 | 5 |  | get,read |
| 10 | Mr. Darling's tie | `tie` | 5 | 0 | 0 | 0 | 0 |  |  |
| 11 | Mrs. Darling | `darling` | 6 | 0 | 0 | 0 | 0 |  |  |
| 12 | Wendy's needle and thread | `needle` | 6 | 1 | 0 | 0 | 5 |  | get |
| 13 | Liza the maid | `liza` | 7 | 0 | 0 | 0 | 0 |  |  |
| 14 | a juicy mutton bone | `bone` | 7 | 1 | 0 | 0 | 5 |  | get |
| 15 | Nana | `nana` | 8 | 0 | 0 | 0 | 0 |  |  |
| 16 | Nana's kennel | `kennel` | 8 | 0 | 0 | 0 | 0 |  | start |
| 17 | a ring of fairies | `fairies` | 10 | 0 | 0 | 0 | 0 |  |  |
| 18 | Solomon Caw | `solomon` | 12 | 0 | 0 | 0 | 0 |  |  |
| 19 | Peter's thrush's-nest boat | `boat` | 12 | 0 | 0 | 0 | 0 |  |  |
| 20 | a pinch of fairy dust | `dust` | 12 | 1 | 0 | 13 | 15 | closed | get,open |
| 21 | John's tall hat | `hat` | 16 | 1 | 0 | 0 | 10 |  | get |
| 22 | a ring of seven hollow trees | `trees` | 18 | 0 | 0 | 0 | 0 |  |  |
| 23 | a huge mushroom | `mushroom` | 18 | 0 | 0 | 0 | 0 |  |  |
| 24 | the Never tree | `tree` | 20 | 0 | 0 | 0 | 0 |  |  |
| 25 | the band of Lost Boys | `boys` | 20 | 0 | 0 | 0 | 0 |  |  |
| 26 | Tootles | `tootles` | 20 | 0 | 0 | 0 | 0 |  |  |
| 27 | John Darling | `john` | 20 | 0 | 0 | 0 | 0 |  |  |
| 28 | Michael Darling | `michael` | 20 | 0 | 0 | 0 | 0 |  |  |
| 29 | Wendy's examination paper | `paper` | 20 | 1 | 0 | 0 | 10 |  | get,read |
| 30 | Tootles's old shoe | `shoe` | 20 | 1 | 0 | 0 | 5 |  | get |
| 31 | Peter's set of pipes | `pipes` | 20 | 1 | 0 | 30 | 10 | closed | get,open |
| 32 | Tink | `tink` | 21 | 0 | 0 | 0 | 0 |  | start |
| 33 | the little house | `house` | 22 | 0 | 0 | 0 | 0 |  | start |
| 34 | Wendy | `wendy` | 22 | 0 | 0 | 0 | 0 |  |  |
| 35 | an acorn button on a chain | `button` | 22 | 1 | 50 | 1 | 5 |  | get |
| 36 | a cluster of fairy nests | `nests` | 24 | 0 | 0 | 0 | 0 |  |  |
| 37 | Michael's kite | `kite` | 24 | 2 | 0 | 0 | 10 |  | get |
| 38 | a pack of wolves | `wolves` | 26 | 0 | 0 | 0 | 0 |  |  |
| 39 | the crocodile | `crocodile` | 27 | 0 | 0 | 0 | 0 |  |  |
| 40 | a family of mermaids | `mermaids` | 28 | 0 | 0 | 0 | 0 |  |  |
| 41 | the way down to the coral caves | `caves` | 28 | 0 | 0 | 0 | 0 |  |  |
| 42 | Tiger Lily | `tigerlily` | 29 | 0 | 0 | 0 | 0 |  | start |
| 43 | the pirates' dinghy | `dinghy` | 29 | 0 | 0 | 0 | 0 |  |  |
| 44 | a sailor's knife | `knife` | 30 | 1 | 0 | 0 | 10 |  | get |
| 45 | the Neverbird | `neverbird` | 31 | 0 | 0 | 0 | 0 |  |  |
| 46 | the Neverbird's floating nest | `nest` | 31 | 0 | 0 | 0 | 0 |  | start |
| 47 | a clutch of Neverbird eggs | `eggs` | 31 | 0 | 0 | 0 | 0 |  |  |
| 48 | the rope ladder | `ladder` | 32 | 0 | 0 | 0 | 0 |  |  |
| 49 | a pirate's lantern | `lantern` | 32 | 2 | 0 | 0 | 5 | off | get,turn |
| 50 | Gentleman Starkey's hat | `tarpaulin` | 32 | 1 | 0 | 0 | 10 |  | get |
| 51 | the Jolly Roger | `ship` | 32 | 0 | 0 | 0 | 0 |  |  |
| 52 | the plank | `plank` | 33 | 0 | 0 | 0 | 0 |  | start |
| 53 | a crowd of pirates | `pirates` | 33 | 0 | 0 | 0 | 0 |  |  |
| 54 | the black flag | `flag` | 33 | 0 | 0 | 0 | 0 |  |  |
| 55 | Captain James Hook | `hook` | 34 | 0 | 0 | 0 | 0 |  |  |
| 56 | Long Tom | `longtom` | 34 | 0 | 0 | 0 | 0 |  |  |
| 57 | Hook's cigar-holder | `cigars` | 35 | 0 | 0 | 0 | 0 |  |  |
| 58 | a ring of keys | `keys` | 35 | 1 | 0 | 0 | 15 |  | get |
| 59 | Smee | `smee` | 36 | 0 | 0 | 0 | 0 |  |  |
| 60 | Smee's sewing machine | `machine` | 36 | 0 | 0 | 0 | 0 |  |  |
| 61 | Smee's bucket | `bucket` | 36 | 2 | 0 | 0 | 5 |  | get |
| 62 | Hook's burning fuse | `fuse` | 38 | 0 | 0 | 0 | 0 |  | start |
| 63 | a row of powder barrels | `barrels` | 38 | 0 | 0 | 0 | 0 |  |  |
| 64 | a piece of eight | `coin` | 39 | 1 | 50 | 5 | 10 |  | get |

Readable objects: the medicine (9) and the examination paper (29). The paper text is Wendy's exam from the
book: "(A) What was the colour of Mother's eyes? …".

### 5.4 Missions (9)

| # | Mission | Ends game | Points (owner / other) | Room | Command | Items |
| :- | :--- | :- | :--- | :- | :--- | :--- |
| 1 | defeat Captain Hook on the Jolly Roger | Yes | 400 / 70 | 33 | `start plank` | clock (8), keys (58) |
| 2 | save Tiger Lily on Marooners' Rock | Yes | 350 / 60 | 29 | `start tigerlily` | kite (37), knife (44) |
| 3 | bring the children home to Mrs. Darling | Yes | 400 / 70 | 1 | `start window` | dust (20), paper (29) |
| 4 | give the Lost Boys a mother | Yes | 350 / 60 | 22 | `start house` | hat (21), shoe (30) |
| 5 | sew Peter's shadow back on | No | 100 / 20 | 4 | `start peter` | shadow (2), needle (12) |
| 6 | save the Neverbird's eggs | No | 100 / 20 | 31 | `start nest` | tarpaulin (50) |
| 7 | keep Tink's light from going out | No | 150 / 30 | 21 | `start tink` | nightlight (1) |
| 8 | put out Hook's fuse before the Jolly Roger blows up | No | 150 / 30 | 38 | `start fuse` | bucket (61), lantern (49) |
| 9 | make it up to Nana | No | 100 / 20 | 8 | `start kennel` | bone (14), medicine (9) |

### 5.5 Shut ways

| From | To | Opened by | Command in help | Message when shut (the tests check it) |
| :- | :- | :--- | :--- | :--- |
| 1 Night Nursery (up) | 13 | dust (20) | `open window` | "You can't go that way. You jump off a bed and flap your arms, but you only fall on the floor. Nobody can fly without a little fairy dust. Carry some, then open the window." |
| 28 Lagoon shore (down) | 30 | pipes (31) | `open caves` | "You can't go that way. You dive into the lagoon, but the mermaids splash you with their tails and push you back to the shore. They open their coral caves only to friends of Peter, and they love the music of his pipes." |
| 32 Kidd's Creek (up) | 33 | clock (8) | `open ladder` | "You can't go that way. The pirates pulled up the rope ladder of the Jolly Roger. A pirate looks down and laughs at you. The pirates fear only one sound: the tick-tock of the crocodile that swallowed a clock." |

### 5.6 Dark places

| Place | Light |
| :- | :--- |
| 19 in a Hollow Tree | nightlight (1), `turn nightlight` |
| 30 in the Coral Caves | lantern (49), `turn lantern` |
| 35 in Hook's Cabin | lantern (49) |
| 37 in the Hold | lantern (49) |
| 38 in the Powder Magazine | lantern (49) |

### 5.7 Bonus drops (+50 saved points each)

- The acorn button (35, from the Clearing) dropped in the Night Nursery (1).
- The piece of eight (64, from the Crow's Nest) dropped in Mr. Darling's Dressing Room (5).

### 5.8 Walkthroughs

All walkthroughs start in the Night Nursery (1). The tests first walk there from the random start place:

| Start | Route to the Night Nursery |
| :- | :--- |
| 1 | (none) |
| 10 | e, in, up, n |
| 20 | up, up, s, up, up, w, down, down |
| 28 | w, n, up, up, w, down, down |

FLY (Night Nursery to Coral Shore, 16): `s, down, out, w, s, e, get dust, w, n, e, in, up, n, open window, up, up, e, down`

| # | Commands |
| :- | :--- |
| 1 | s, w, get clock, e, n, FLY, n, w, s, get lantern, open ladder, up, w, turn lantern, get keys, e, start plank |
| 2 | FLY, n, w, s, get lantern, n, e, n, down, down, get pipes, up, up, s, up, get kite, down, s, e, open caves, down, turn lantern, get knife, up, e, start tigerlily (5 items carried) |
| 3 | FLY, n, n, down, down, get paper, up, up, s, up, up, w, down, down, start window |
| 4 | FLY, get hat, n, n, down, down, get shoe, up, up, w, start house |
| 5 | get shadow, s, down, w, get needle, e, up, e, start peter |
| 6 | FLY, n, w, s, get tarpaulin, n, e, s, e, e, n, start nest |
| 7 | get nightlight, FLY, n, n, down, turn nightlight, down, n, start tink |
| 8 | s, w, get clock, e, n, FLY, n, w, s, get lantern, open ladder, up, e, get bucket, w, down, turn lantern, e, start fuse |
| 9 | s, w, get medicine, e, down, e, get bone, s, start kennel |
| Bonus 1 | FLY, n, n, w, get button, e, s, up, up, w, down, down, drop button |
| Bonus 2 | s, w, get clock, e, n, FLY, n, w, s, open ladder, up, up, get coin, down, out, n, e, up, up, w, down, down, s, w, drop coin |

---

## 6. Files to add and change

### 6.1 New data files

Copy the six data drafts (see Attachments) to `../shared/common/src/commonMain/composeResources/files`. Main values:

- `peter.csv`: Title `Peter`, places file `peterplaces`, objects file `peterobjects`, goals file `petergoals`,
  maximum objects `5`, savefile `peter`, helpfile `peter.md`, start places `"1,10,20,28"`.
- `peter.json`: a copy of `pinocchio.json` with the Peter names, the description, the greeting and
  `startPlaces` [1, 10, 20, 28]. The about value is "(c) Copyright 2026 Valdetaro Consulting, LLC.".
- `peter.md`: the structure of `pinocchio.md`: story, how to play, tips for `open window`, `open ladder`,
  `open caves`, `turn nightlight`, `turn lantern`, an example (`start kennel`), the world, commands, multi-player
  and the disclaimer as the last line.

### 6.2 Code wiring (5 files)

`drafts/wiring.patch` has all these changes. From the repository root run
`git apply --check .agents/peter_game/drafts/wiring.patch`, then `git apply .agents/peter_game/drafts/wiring.patch`
(without `--index`, so nothing is staged). If the check fails, make the changes by hand:

1. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt`
   - In `installFiles()`, after the `// pinocchio` block, add a `// peter` block that calls `installFile` for
     `peter.json`, `peter.csv`, `petergoals.csv`, `peterobjects.csv`, `peterplaces.csv` and `peter.md`.
   - In `getGenreForNickname`, after the Pinocchio line, add
     `"peter", "petersingle" -> GameGenre.ADVENTURE`.
   - At the end of the file, add `defaultPeterGame` and `defaultPeterGameSingle`:

```kotlin
val defaultPeterGame = Game(
    gameName = "peter",
    nickName = "peter",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "peter",
    title = "Peter\nMulti Player",
    menuTitle = "Peter",
    greeting = "Second to the right, and straight on till morning!",
    description = "From J. M. Barrie's 1911 book: fly from a London nursery, sew on a lost shadow, save Tiger Lily, find a mother for the Lost Boys and beat Captain Hook on the Jolly Roger.",
    version = "1.0",
    about = "Peter\nFrom the 1911 book by J. M. Barrie.\nCreated in 2026.\n",
    startPlaces = listOf(1, 10, 20, 28),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("peter.csv"),
    placesFile = DownloadableFile("peterplaces.csv"),
    objectsFile = DownloadableFile("peterobjects.csv"),
    goalsFile = DownloadableFile("petergoals.csv"),
    helpFile = DownloadableFile("peter.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)
```

   `defaultPeterGameSingle` is the same, but: `gameName`, `nickName` and `saveFilePrefix` = `"petersingle"`,
   `multiPlayer = false`, no `gameType` line, `title = "Peter\nSingle Player"`. (Copy the pattern of
   `defaultPinocchioGameSingle`.)

2. `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`, in the `about` `when` (near line
   483), after the Pinocchio line:
   `"peter", "petersingle" -> "Peter\nVersion 1.0\nFrom the 1911 book by J. M. Barrie."`

3. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/models/DefaultGameList.kt`, after
   `defaultPinocchioGameSingle,`:
   `com.funhouse.feature.funhouseenginekotlin.utils.defaultPeterGame,` and
   `com.funhouse.feature.funhouseenginekotlin.utils.defaultPeterGameSingle,`

4. `../composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`,
   `isThreadBasedGame` (near line 665): at the end of the engine-games condition, add
   `|| game.nickName == "peter" || game.nickName == "petersingle"`.

5. `../composeApp/src/wasmJsMain/kotlin/main.kt`, in `fileNames`, after the Pinocchio files:
   `"peter.csv", "peterplaces.csv", "peterobjects.csv", "petergoals.csv",` and `"peter.json", "peter.md",`

### 6.3 Icon

The file is in place: `../shared/common/src/commonMain/composeResources/drawable/peter_pan_portrait.png` (D6). The
resource name is `peter_pan_portrait`. The `drafts/PETER_GUIDE.md` already uses this name.

1. The owner said yes to Q4 (2026-12-08): make the file smaller with 256 colours. The original 670 KB file is
   already in git (`16e2975`); if you keep a temporary copy to compare, save it **outside** `~/valdetaro/FunHouse`
   (for example `/tmp/peter_pan_portrait_orig.png`, never inside the repository, because `../.gitignore` has no
   `scratch/` rule). Pillow is installed on the owner's Mac (11.3.0 on 2026-12-08).

   ```bash
   python3 - <<'EOF'
   from PIL import Image
   p = "shared/common/src/commonMain/composeResources/drawable/peter_pan_portrait.png"
   im = Image.open(p).convert("RGB")
   im.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.FLOYDSTEINBERG).save(p, optimize=True)
   EOF
   ```

   Expect about 279 KB, still 1024 × 1024. Look at the result and compare it with the original.
2. In `../shared/common/src/commonMain/kotlin/com/funhouse/shared/common/utils/GameImageMapper.kt`:
   - After `import com.funhouse.shared.common.generated.resources.pinocchio_marionette_badge` (line 33), add
     `import com.funhouse.shared.common.generated.resources.peter_pan_portrait`.
   - After `"pinocchio", "pinocchiosingle" -> Res.drawable.pinocchio_marionette_badge` (line 71), add
     `"peter", "petersingle" -> Res.drawable.peter_pan_portrait`.

### 6.4 Tests

Copy `drafts/PeterGameTest.kt` to
`../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/PeterGameTest.kt`. §8 lists
what it checks.

### 6.5 Docs

| File | Change |
| :--- | :--- |
| `../feature/funhouse-engine-kotlin/PETER_GUIDE.md` | New. Copy `drafts/PETER_GUIDE.md` (it names the icon `peter_pan_portrait`). |
| `../.agents/AGENTS.md` line 29 | "…*Steam Boat*, and *Pinocchio*." → "…*Steam Boat*, *Pinocchio*, and *Peter*." |
| `../.agents/AGENTS.md` line 5 | Phase 0 (step 0.4): replace the finished `MULTIPLAYER_HOST_JOIN_PLAN.md` Active plan line with `Active plan: .agents/PETER_GAME_PLAN.md (new game Peter). It is a living document: read its status header, changelog and bug tracker before you continue the work, and update them as you go.` Phase 6 (step 6.5): remove the `Active plan:` line again when the plan is done. |
| `../.agents/TODO.txt` | Keep the owner's `Build:` block at the top of the file and change `[ ] Peter Pan game` → `[x] Peter game (plan: .agents/PETER_GAME_PLAN.md)`. |
| `../.docs/HOW_IT_WORKS.md` line 4 | Add "; updated <date> (Peter game)" to the date note. |
| `../.docs/HOW_IT_WORKS.md` lines 16-17 | "31 game entries" → the real count. On 2026-12-08: 34 entries in `defaultGameList` + Tetric = 35 now, **37 after Peter** (36 on iOS, where Tetric is not included). Count again before you write it. "three text adventures that several players can play together" → "six text adventures …" (Island, FunHouse, Space Station Aegis, Steam Boat, Pinocchio, Peter). |
| `../.docs/HOW_IT_WORKS.md` line 60 | "…Steam Boat, Pinocchio" → "…Steam Boat, Pinocchio, Peter" |
| `../.docs/HOW_IT_WORKS.md` line 114 | "(96 files)" → the real count in `../shared/common/src/commonMain/composeResources/files` (**114 files** after Peter: 108 before Peter + 6 Peter files). Count again before you write it. |
| `../.docs/HOW_IT_WORKS.md` line 139 | "runs Island, FunHouse, Aegis, Steam Boat and Pinocchio in" → "runs Island, FunHouse, Aegis, Steam Boat, Pinocchio and Peter in" |
| `../README.md` line 27 | After `  * *Pinocchio*` add `  * *Peter*`. |
| `about_en.md` … `about_pt.md` (`../shared/common/src/commonMain/composeResources/files`) | Line 22: change "Steam Boat & Pinocchio" to "Steam Boat, Pinocchio & Peter" in all 6 files (de, es, fr, it, pt keep their own words around the list). After the Pinocchio block (lines 39-41, before Lost Island), add the Peter block below. |

Peter blocks for the about pages (keep the empty line before and after; the second book title stays in English):

- en:
  ```
  * **Peter**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Peter, Wendy and the other characters come from the books "Peter and Wendy" (1911) and "Peter Pan in Kensington Gardens" (1906) by J. M. Barrie, which are in the public domain. This game is not made, approved or sponsored by The Walt Disney Company.*
  ```
- de (heading like `**Das Spiel "Pinocchio"**`):
  ```
  * **Das Spiel "Peter"**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Peter, Wendy und die anderen Figuren stammen aus den Büchern "Peter und Wendy" (1911) und "Peter Pan in Kensington Gardens" (1906) von J. M. Barrie, die gemeinfrei sind. Dieses Spiel wurde nicht von The Walt Disney Company hergestellt, genehmigt oder gesponsert.*
  ```
- es:
  ```
  * **Peter**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Peter, Wendy y los demás personajes provienen de los libros "Peter y Wendy" (1911) y "Peter Pan in Kensington Gardens" (1906) de J. M. Barrie, que son de dominio público. Este juego no ha sido creado, aprobado ni patrocinado por The Walt Disney Company.*
  ```
- fr:
  ```
  * **Peter**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Peter, Wendy et les autres personnages viennent des livres "Peter et Wendy" (1911) et "Peter Pan in Kensington Gardens" (1906) de J. M. Barrie, qui sont dans le domaine public. Ce jeu n'est ni créé, ni approuvé, ni parrainé par The Walt Disney Company.*
  ```
- it:
  ```
  * **Peter**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Peter, Wendy e gli altri personaggi provengono dai libri "Peter e Wendy" (1911) e "Peter Pan in Kensington Gardens" (1906) di J. M. Barrie, che sono di pubblico dominio. Questo gioco non è stato creato, approvato o sponsorizzato da The Walt Disney Company.*
  ```
- pt:
  ```
  * **Peter**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Peter, Wendy e os outros personagens vêm dos livros "Peter e Wendy" (1911) e "Peter Pan in Kensington Gardens" (1906) de J. M. Barrie, que estão em domínio público. Este jogo não foi criado, aprovado nem patrocinado pela The Walt Disney Company.*
  ```

Do not change `FUNHOUSEENGINE.md` (old, out of date) or `dictionary.txt`.

---

## 7. Phases

### Phase 0: Baseline
- [x] 0.1 `git status --short` in `~/valdetaro/FunHouse`. Commit `16e2975` on `main` tracks `PETER_GAME_PLAN.md`,
      `.agents/peter_game/` and the five `peter_pan_*.png` images in `shared/common/src/commonMain/composeResources/drawable/`,
  and `1a82512` tracks the *Steam Boat* rename and `.agents/TODO.txt` `Build:` block. Record any pre-existing
  uncommitted owner edits and **preserve** them: never revert them, and keep `.agents/TODO.txt`'s top `Build:` lines intact in step 5.6.
- [x] 0.2 `python3 -B .agents/peter_game/tools/peter_design.py` prints
      `OK: 39 places, 64 objects, 9 goals; all routes and walkthroughs pass`.
      `python3 -B .agents/peter_game/tools/peter_content.py` prints `OK: … (4930 words)` and must not change the drafts
      (compare hashes before and after). Make sure `.agents/peter_game/tools/__pycache__` does not exist.
- [x] 0.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --console=plain`. Expect 52 tests in 7 classes,
      all pass. Restore the `.sav.json` files (§3, fact 14).
- [x] 0.4 Replace line 5 (`Active plan: …`) in `../.agents/AGENTS.md` with the `PETER_GAME_PLAN.md` Active plan line (§6.5).

### Phase 1: Data files
- [x] 1.1 Copy the six data drafts to `../shared/common/src/commonMain/composeResources/files` (§6.1).
- [x] 1.2 `grep -c '%' shared/common/src/commonMain/composeResources/files/peter*` prints 0 for every file.

### Phase 2: Code wiring
- [x] 2.1 Apply `drafts/wiring.patch`, or make the 5 changes of §6.2 by hand.
- [x] 2.2 `git diff --stat` shows the 5 code files (plus the Phase 0.4 `../.agents/AGENTS.md` line and any baseline edits recorded in 0.1).

### Phase 3: Tests
- [x] 3.1 Copy `drafts/PeterGameTest.kt` (§6.4).
- [x] 3.2 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.PeterGameTest" --console=plain`:
      16 tests, all pass.
- [x] 3.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --console=plain`: 68 tests in 8 classes, all pass.
- [x] 3.4 Restore the `.sav.json` files.

### Phase 4: Icon
- [x] 4.0 The owner saved `peter_pan_portrait.png` in the drawable folder (Q1, 2026-12-08).
- [x] 4.1 Make the file smaller with 256 colours (§6.3, step 1; keep any temporary backup outside the repo, e.g. `/tmp/`).
- [x] 4.2 Map it in `GameImageMapper.kt` (§6.3, step 2).
- [x] 4.3 `./gradlew :composeApp:compileKotlinDesktop` passes.

### Phase 5: Docs
- [x] 5.1 Add `../feature/funhouse-engine-kotlin/PETER_GUIDE.md`.
- [x] 5.2 `../.agents/AGENTS.md` line 29.
- [x] 5.3 `../.docs/HOW_IT_WORKS.md` (lines 4, 16-17, 60, 114, 139). Count the games and `composeResources/files` again.
- [x] 5.4 `../README.md`.
- [x] 5.5 The six `about_*.md` files (heading and Peter block).
- [x] 5.6 `../.agents/TODO.txt` (preserve the `Build:` block at lines 1-4; update `[ ] Peter Pan game`).
- [x] 5.7 `git grep -n -i "pinocchio" -- '*.md' '*.txt'`: every doc line that lists the engine games also lists
      Peter (except `PINOCCHIO_GUIDE.md`, `pinocchio.md` and `dictionary.txt`).

### Phase 6: Desktop verification (agent)
- [x] 6.1 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --console=plain`: 68 tests pass.
- [x] 6.2 `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` passes.
- [x] 6.3 `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` passes (Apple Silicon Mac).
- [ ] 6.4 Play on desktop: `./gradlew :composeApp:run`. Check:
      - "Peter" shows twice in the game list (multi and single player), with the Peter portrait.
      - Single player: `"Welcome to Peter!"`, the `peter.csv` intro description, `"Your goal is to …"`, `"Would you like instructions?"`, and (after `no`) `"You are …"` show. (`Game.greeting` is descriptor metadata and is not printed by the engine.)
      - Typing `help` in the terminal shows `Available commands:`. Clicking the top-bar **Help (`?`)** button renders `peter.md`. Typing `about` shows `"Peter / Version 1.0 / From the 1911 book by J. M. Barrie."`, and clicking the top-bar **About** button opens the game's About screen.
      - Walk to the Night Nursery (§5.8) and play walkthrough 5 and walkthrough 9. `score` goes up.
      - Try `up` in the Night Nursery without dust: the shut-way message shows.
      - The app About page shows the Peter credit (check English and one other language).
      - Multi player: choose **Host a new game**; it starts with `"Welcome to Peter!"` and shows the `Hosting · <ip>:8082 · 1 player` subtitle under the title.
- [x] 6.5 Remove the `Active plan:` line from `../.agents/AGENTS.md` (§6.5). Restore the `.sav.json` files.
      `git status --short` shows only the files in §6, this plan and any baseline edits recorded in 0.1. Nothing is
  staged (`git diff --cached --name-only` is empty).
- [x] 6.6 Update the status header and §11. Tell the owner what is ready to review.
- [ ] 6.7 Only when every step above is done with success (Phase 4 included): ask the owner to confirm, then
  delete `../.agents/peter_game/drafts` with `rm -rf .agents/peter_game/drafts` (**never `git rm`**, which stages
  deletions in the git index; Q3). Keep `.agents/peter_game/tools/`. Because `16e2975` committed `drafts/`,
      `git status --short` will show 9 unstaged `D .agents/peter_game/drafts/...` lines; leave them unstaged for the
  owner. Note the deletion in §11. After this, the §6 "Attachments" paths under `drafts/` are history: the files
  in the app are the source, and `tools/peter_content.py` writes a new `drafts/` folder only if you run it.

### Phase 7: Owner steps
- [ ] 7.1 Owner: web tests (`./devserver`, then play Peter in the browser).
- [x] 7.2 Owner: give the icon file (Q1). Done 2026-12-08: `peter_pan_portrait.png`.
- [ ] 7.3 Owner: answer Q2 (Q3, Q4, Q5 and Q6 are answered).
- [ ] 7.4 Owner: review the diff, bump the version, commit.

---

## 8. Test plan

`PeterGameTest.kt` (desktop, `kotlin.test`, uses `defaultPeterGameSingle` and
`engine.start("petersingle", isMultiplayer = false)`):

| Test | Checks |
| :--- | :--- |
| `testPeterDataFilesAreConsistent` | 39 places, 64 objects, 9 goals; title "Peter"; start places [1, 10, 20, 28]; numbers 1..N; every exit goes to a real place; dark places have a `get,turn` light, an alternate description and a name that starts with in/on/at; every shut way has a message and an object that opens it; nicknames are unique and not parser words; `window`, `ladder` and `caves` exist; one mission per room, `start` only, on a startable object in that room, with items that can be carried; four finish missions; no `%` in any text. |
| `testNoWordsFromOtherAdaptations` | None of the §4 words is in the six data files (the disclaimer line of `peter.md` is skipped). |
| `testMission…` (9 tests) | Each walkthrough of §5.8. The test starts the game, reads the random start place, walks to the Night Nursery, then sends the commands. It checks: no parser error, one "Ok. You got it." per `get`, and the mission text (owner or non-owner) shows. |
| `testShutWaysMissingItemsAndAbout` | `up` in the Night Nursery without dust shows the shut-way message; `open window` with nothing carried shows "You are not ready for this action."; `start window` and `start kennel` without the items show the hints; `about` shows "Peter\nVersion 1.0". |
| `testDarkTreeAndShutCavesAndLadder` | The hollow tree is dark without the lit night-light; the caves and the ladder stay shut without the pipes and the clock (their messages show); no "in the in " in the output. |
| `testReadTheExaminationPaper` | `read paper` prints Wendy's exam. |
| `testAcornButtonGivesSavedPoints` | Bonus drop 1 adds 50 saved points. |
| `testPieceOfEightGivesSavedPoints` | Bonus drop 2 adds 50 saved points. |

Verification run on 2026-12-08 (throwaway worktree, all wiring of §6.2, no icon, no docs): 16/16 Peter tests,
68/68 engine tests in 8 classes, `:composeApp:compileKotlinDesktop` passed.

---

## 9. Risks

| Risk | What to do |
| :--- | :--- |
| A shut way opens for all players (engine rule). | Accepted. Same as Pinocchio and Steam Boat. |
| A finish mission ends the game also for a player who did not have it. | Accepted engine rule. |
| The texts (about 4,900 words) are new and the owner has not read them yet. | The owner reads `drafts/*.csv` and `peter.md`. Change texts in `tools/peter_content.py` (§10). |
| Rights questions. | §4 rules, the forbidden-word test, the disclaimer. UK royalty right (Q2) and the "Neverland" trademark (Q6): the owner decides. Not legal advice. |
| The game count in HOW_IT_WORKS changes when other games are added. | Count again in Phase 5. |
| Tests change the `.sav.json` files. | Restore them after each run (§3, fact 14). |
| The four unused images (about 2 MB) make every app build larger. | The owner keeps them for now (Q5). The icon goes down to about 279 KB in step 4.1. |

---

## 10. How to change the design

1. Change `tools/peter_design.py` (map, objects, missions, walkthroughs) or `tools/peter_content.py` (texts).
2. Run `python3 -B .agents/peter_game/tools/peter_design.py`. It must print `OK`. It simulates every walkthrough with
   the engine rules of §3.
3. Run `python3 -B .agents/peter_game/tools/peter_content.py`. It writes the three CSV drafts and checks the column
   counts with a copy of the engine's CSV parser, `%` and the forbidden words. Make sure `tools/__pycache__` does not exist.
4. If a walkthrough, a message or a count changed, change `drafts/PeterGameTest.kt`, `drafts/peter.md`,
   `drafts/PETER_GUIDE.md` and the tables in §5 (`peter_design.py --md`).
5. If the app files exist already (after Phase 1), copy the new drafts over them and run Phase 3 again.
6. Add a line to §11.

After Phase 6, the files in the app are the source. If someone changes them directly, the tools are out of date:
note it in §11.

---

## 11. Changelog

| Rev | Date | Change |
| :- | :--- | :--- |
| 1 | 2026-12-08 | Plan created. Plot approved (D2). Title changed from "Peter and Wendy" to "Peter" during the design (D3). Design decisions DD3-DD5 came from the simulator runs. Design verified on desktop in a throwaway git worktree (§8): 16/16 Peter tests, 68/68 engine tests, desktop compile. The worktree was removed. No app file changed. |
| 2 | 2026-12-08 | Q1 answered: the owner saved the icon `peter_pan_portrait.png` (D6). Phase 4 unblocked and rewritten (§6.3, §7). `drafts/PETER_GUIDE.md` now names the icon. New questions Q4 (icon size: 670 KB, a 256-colour copy is 279 KB) and Q5 (four unused `peter_pan_*` images). Phase 0.1 now expects the five images. Image check: the portrait shows oak leaves and an acorn (the book's leaf clothes and acorn button), not the Disney look (no feathered cap, no red hair). |
| 3 | 2026-12-08 | Q4 answered: yes, 256 colours (step 4.1 is now a firm step). Q2 rewritten with checked facts in the new §4.1: the GOSH royalty right also covers adaptations, and the charity says it covers the novels; the old text "the game uses the books, not the play" was wrong and is gone. New Q6: "Neverland" is a registered trademark of the GOSH charity; options and a description text for option (b). |
| 4 | 2026-12-08 | Q6 answered: option (b). New game-list description (no "Neverland") in §6.2, `drafts/wiring.patch` (both Game entries) and `drafts/peter.json`. `git apply --check` still passes. This string changed after the verification run; it is not tested by the engine, and Phase 3 runs all tests again. |
| 5 | 2026-12-08 | Q3 answered: delete `drafts/` after success, with the owner's OK (new step 6.7). Q5 answered: leave the four images. Q2 still open; §4.1 now has the exact law text (Schedule 6 paras 1-5, section 21(3)) and the answer to the owner's question: not using the name "Peter Pan" does not change the royalty right. |
| 6 | 2026-12-08 | §4.1: added that the app shows real ads on Android and iOS, after the owner asked what the problem is if the game makes no money. Q2 still open. |
| 7 | 2026-12-08 | Plan review and baseline sync: updated baseline to commit `16e2975` and noted preservation of uncommitted working-tree edits (`../.agents/TODO.txt` `Build:` block and *Steam Boat* title rename across 19 files, `wiring.patch` verified clean); Q2 confirmed kept at default (a) for now; Phase 0.4 replaces the finished `MULTIPLAYER_HOST_JOIN_PLAN.md` Active plan line in `.agents/AGENTS.md` and Phase 6.5 removes it on completion; added `.docs/HOW_IT_WORKS.md` line 114 file count update (`96` → `114`) and iOS game count note; specified external `/tmp` backup for step 4.1 and `python3 -B` for tools; corrected Phase 6.4 startup checks (`Welcome to Peter!` + `peter.csv` intro rather than unused `Game.greeting`, and terminal `help` vs top-bar Help `?` button for `peter.md`); specified `rm -rf` (never `git rm`) for tracked `drafts/` in step 6.7. |
| 8 | 2026-12-08 | Post-`1a82512` baseline sync: updated status header and Phase 0.1 to reflect that commit `1a82512` landed the *Steam Boat* rename and `../.agents/TODO.txt` `Build:` block on `main`; re-verified `wiring.patch`, `peter_design.py`, `peter_content.py`, doc line numbers, and game/file counts against `1a82512`. |
| 9 | 2026-12-08 | Executed Phases 0–5 and automated Phase 6 checks (6.1–6.3, 6.5–6.6): copied the 6 data files, applied `wiring.patch`, added `PeterGameTest.kt` (68/68 engine tests pass), quantized `peter_pan_portrait.png` (280 KB) and mapped it in `GameImageMapper.kt`, updated all docs and 6 `about_*.md` files, and verified Android/Desktop/WasmJs/iOS Simulator builds. Left 6.4 (interactive desktop playtest), 6.7 (`rm -rf .agents/peter_game/drafts` pending owner confirmation), and Phase 7 (owner steps). |
| 10 | 2026-12-08 | Owner switched icon to `peter_pan_pipes.png` (quantized to 256 colours). Restored `peter_pan_portrait.png`, updated `GameImageMapper.kt`, `PETER_GUIDE.md`, and this plan; re-verified desktop compilation. |

---

## 12. Bug tracker

| ID | Date | Phase | Symptom | Cause | Fix | Status |
| :- | :--- | :- | :--- | :--- | :--- | :--- |
| — | — | — | No bugs found yet. The verification run found no engine bug. | — | — | — |
