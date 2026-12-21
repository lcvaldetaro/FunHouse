# Multiplayer Host QR Code FAB & Cross-Platform `QrCodeView` Plan (Living Document)

> **Document Status**: Complete — Ready for Owner Inspection  
> **Source Requirement**: `FunHouse/.agents/TODO.txt` line 3  
> **Target Projects**:
> 1. `GepettoLabs/gepetto-utils` (`club.gepetto:gepetto-utils`, `/Users/luizvaldetaro/valdetaro/GepettoLabs/gepetto-utils`) — **Public Apache 2.0 nested repo**
> 2. `FunHouse` (`/Users/luizvaldetaro/valdetaro/FunHouse`) — nested repo  
> **Workspace Root**: `/Users/luizvaldetaro/valdetaro`  
> **Document Location**: `FunHouse/.agents/MULTIPLAYER_HOST_QR_PLAN.md`  
> **Baseline Versions**:
> - `gepetto-utils`: `VERSION_NAME=2.1.8` (`GepettoLabs/gepetto-utils/gepetto-utils/gradle.properties`)
> - `FunHouse`: `gepettoUtilsVersion = "2.1.8"` (`FunHouse/gradle/libs.versions.toml`)  
> **Target Library Version**: `VERSION_NAME=2.1.9` (local `publishToMavenLocal` for verification; owner publishes to Maven Central manually)  
> **Current Phase**: Complete — Ready for Owner Inspection  
> **Last Updated**: 2026-12-21 (All phases executed; updated to `HostQrCodeInviteBar` layout in portrait ad slot & below landscape movement buttons)

---

## Table of Contents

0. [Mandatory Operating Rules for Agents](#0-mandatory-operating-rules-for-agents)
1. [Locked Owner Decisions & Scope](#1-locked-owner-decisions--scope)
2. [Architecture & Codebase Context](#2-architecture--codebase-context)
3. [Part 1 Technical Specification — Pure-Kotlin `QrCodeView` in `gepetto-utils`](#3-part-1-technical-specification--pure-kotlin-qrcodeview-in-gepetto-utils)
4. [Part 2 Technical Specification — Host QR FAB & Dialog in `FunHouse`](#4-part-2-technical-specification--host-qr-fab--dialog-in-funhouse)
5. [Localization Specification (All 6 Languages)](#5-localization-specification-all-6-languages)
6. [Testing & Cross-App Verification Matrix](#6-testing--cross-app-verification-matrix)
7. [Phase-by-Phase Execution Checklist](#7-phase-by-phase-execution-checklist)
8. [Living Execution Changelog](#8-living-execution-changelog)
9. [Bug, Blocker & Issue Register (`FH-QR-xx`)](#9-bug-blocker--issue-register-fh-qr-xx)

---

## 0. Mandatory Operating Rules for Agents

Read `~/valdetaro/.agents/AGENTS.md`, `~/valdetaro/FunHouse/.agents/AGENTS.md`, and every rule below before executing any command:

1. **R-1 — NEVER STAGE, COMMIT, OR PUSH.**
   - Per `~/valdetaro/.agents/AGENTS.md` Rule 1, never run `git add`, `git commit`, or `git push` in any repo (`~/valdetaro`, `FunHouse`, `GepettoLabs/gepetto-utils`, or any client app).
   - Never run Maven Central publish scripts (`./publishutils`, `../publishlibs`). Only run `./gradlew publishToMavenLocal` (same as the `./publishlocal` script) inside `GepettoLabs/gepetto-utils`.
   - Leave all changes unstaged for the code owner to inspect.

2. **R-2 — PUBLIC REPO HYGIENE FOR `GepettoLabs/gepetto-utils`.**
   - `GepettoLabs/gepetto-utils` is a **public open-source Apache 2.0 repo** (`https://github.com/lcvaldetaro/gepetto-utils`).
   - Never place private app details, FunHouse-specific URLs, secrets, or agent plans inside `GepettoLabs/gepetto-utils`.
   - Keep `QrCodeEncoder` and `QrCodeView` completely generic, cleanly documented with KDoc, and Apache 2.0 compatible (write from scratch using standard ISO/IEC 18004 specification — do not copy GPL/incompatible code).

3. **R-3 — LIVING DOCUMENT PROTOCOL (LOG AS YOU GO).**
   - Before starting work, read **§7 (Checklist)**, **§8 (Execution Changelog)**, and **§9 (Bug Register)** to see exact state left by any previous agent.
   - Update `Current Phase` and `Last Updated` at the top of this file whenever you transition phases.
   - Check off `[x]` items in **§7** immediately after completing each sub-step.
   - Append a dated entry to **§8 (Living Execution Changelog)** after every phase or meaningful milestone, listing files modified and exact commands run with pass/fail status.
   - Whenever you encounter **any** build error, test failure, QR decoding failure, layout overlap, Kotlin/Compose compiler issue, or unexpected behavior, assign the next `FH-QR-xx` ID and record symptom, root cause, and resolution in **§9 (Bug Register)** **immediately** so another agent never repeats a dead end.

4. **R-4 — TEST FAILURE ASSUMPTION.**
   - Per `../.agents/AGENTS.md` Rules 0 and 15, if any existing test breaks, assume your new code broke it. Do not modify pre-existing tests unless you are 100% certain the test itself was wrong and document why in §9.

5. **R-5 — AVOID BARE `./gradlew assemble` ON APPS & SERIALIZE iOS BUILDS.**
   - Per `../.agents/AGENTS.md` Rule 9, assemble/compile all targets using explicit debug/compile tasks (see §6) rather than bare `./gradlew assemble` so signed release bundles/installers are not unnecessarily built.
   - Never run two Kotlin/Native iOS tasks (`compileKotlinIos*`, `linkDebugFrameworkIos*`, `iosSimulatorArm64Test`) concurrently across projects (`~/.konan` cache contention).

6. **R-6 — LOGGING & MULTIPLATFORM STANDARDS.**
   - Use `club.gepetto.GcLog` for any logging (never `println` or `android.util.Log`).
   - Keep all new QR logic in `commonMain` with zero `java.*` / `android.*` dependencies.
   - Place any test files/fixtures under a `testfiles/` subdirectory (never at module root).

---

## 1. Locked Owner Decisions & Scope

These product and design decisions were explicitly confirmed by the owner and must not be changed without asking:

| Topic | Locked Decision |
| :--- | :--- |
| **QR Renderer Location** | Pure-Kotlin QR encoder + Compose `Canvas` `QrCodeView` inside **`GepettoLabs/gepetto-utils`** (`commonMain`) so it is reusable across all Gepetto apps on Android, Desktop (Mac & Windows), iOS, and Web. |
| **Join URL Format** | `http://gepetto.club/games/funhouse.html#ip=<ip>&port=<port>` — **NO trailing `/`**. (`WebConnectionParser.validatePort` requires digits only.) Keep **`http://`**, not `https://` — see §2.4. Do **not** build it from `Constants.BASE_URL` (that one is `https://gepetto.club/`). |
| **Copy Link Button in Dialog** | **NO.** Do not include a "Copy link" button in `HostQrCodeDialog`. |
| **FAB Icon & Style** | **Simple black-on-white 21×21 QR pattern** ("Option A — the one on the left") on a pure white FAB container (`Color.White`) with solid black modules (`Color.Black`) and a subtle border so it is crisp in both light and dark modes. Do **not** use purple/tinted Material default FAB colors or `Icons.Default.QrCode` / `Icons.Default.QrCode2`. |
| **When FAB Appears** | **Only** in `TextGamePlay` when `networkStatus is NetworkStatus.Hosting` **and the host has a LAN address** (`MultiplayerInviteUrl.isShareableHostAddress(address)` — not blank, not loopback `127.*` / `localhost`, not `0.0.0.0`). `GengameKotlin` falls back to `"127.0.0.1"` when it finds no LAN IPv4; a QR code with that address is useless on another device, so **no LAN address → no FAB** (owner decision 2026-12-21). Never in single-player, lobby, client/joining states, failed states, or Web. |
| **Where FAB Appears** | Shown inside `HostQrCodeInviteBar` (localized invite text on the left, 21×21 QR FAB on the right) — **never overlapping `TerminalWindow`**:<br>• **Portrait:** between `TerminalWindow` and `CommandLine` in place of the ad banner (ads are hidden whenever `networkStatus is NetworkStatus.Hosting`).<br>• **Landscape:** below `DirectionButtons` in the right-hand `weight(3f)` panel (owner decision 2026-12-21). |

---

## 2. Architecture & Codebase Context

### 2.1 Why `gepetto-utils`'s Existing `QrCodeView` Must Be Replaced
Currently in `GepettoLabs/gepetto-utils`:
- `commonMain/.../Expectations.kt` (lines 87–98: `// QrCodeView expectation` comment, KDoc, and `expect fun QrCodeView(data: String, modifier: Modifier = Modifier)`).
- `androidMain/.../QrCodeView.kt`: encodes via `com.google.zxing.qrcode.QRCodeWriter` into an Android `Bitmap` on `Dispatchers.Default` (shows a `CircularProgressIndicator` while encoding).
- `desktopMain/.../Actuals.desktop.kt` (lines 9–22, KDoc + function): **empty `Box(modifier)` stub**.
- `iosMain/.../Actuals.ios.kt` (lines 19–22): **empty `Box(modifier)` stub**.
- `wasmJsMain/.../WasmJsActuals.kt` (lines 26–38, KDoc + function): **empty `Box(modifier)` stub**.
- `../README.md` (public): line 733 says `QrCodeView` is "Android only"; the platform table (lines 45–56) has no `QrCodeView` row.

Current callers outside the library (must keep compiling unchanged; both only pass `data` and `Modifier.size(...)`):
- `LapCounter/LapCounter/composeApp/src/commonMain/kotlin/com/valdetaro/launcher/destination/TvInfoDestination.kt` (lines 97, 107)
- `LapCounter/LapCounter/common/src/commonMain/kotlin/com/valdetaro/common/ui/TvBannerAd.kt` (line 52)

Because FunHouse hosts multiplayer games on **Android, Desktop (Mac/Windows), and iOS**, the stubs would render an empty white box on Desktop and iOS. Replacing `expect/actual QrCodeView` with a single `commonMain` pure-Kotlin encoder + Compose `Canvas` renderer makes `QrCodeView` work identically on all 4 platforms.

### 2.2 Why `GcAdaptiveScaffold.floatingActionButton` Must NOT Be Used in `TextGamePlay`
In `GepettoLabs/gepetto-utils/.../scaffold/GcAdaptiveScaffold.kt` (lines 236–290):
- `floatingActionButton` is only passed to `Scaffold(...)` when `bottomSheetUsed == true`.
- In `FunHouse/.../ui/game/TextGamePlay.kt`, `bottomSheetUsed` is `false` (default), so `GcAdaptiveScaffold` calls `adaptiveScaffoldContent(modifier)` directly and **silently drops `floatingActionButton`**.
- Furthermore, per owner layout decision (2026-12-21), the QR button should not float over `TerminalWindow` at all: instead, `HostQrCodeInviteBar` (invite text on the left + `HostQrCodeFab` on the right) sits in the ad-banner slot between `TerminalWindow` and `CommandLine` in portrait (suppressing ads while hosting), and below `DirectionButtons` in the right-hand panel in landscape.

### 2.3 Existing `WebConnectionParser` Contract
In `FunHouse/shared/common/src/commonMain/kotlin/com/funhouse/shared/common/network/WebConnectionParser.kt`:
- `parseLinkParameters(search, hash)` accepts `#ip=192.168.1.50&port=8082`.
- `validatePort` enforces 1–5 ASCII digits (`1..65535`). A trailing `/` would cause `validatePort` to return `null`.
- All multiplayer games in FunHouse use `GengameKotlin` and are rendered by `TextGamePlay` (both `FunHouseState.TextGamePlay` and `FunHouseState.NativeTextGamePlay` pass `networkStatus` into `TextGamePlay` in `MainContent.kt`).
- In `../feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`, line 835 sets `val displayAddress = lan.firstOrNull() ?: "127.0.0.1"` (`lan` = `getLanIpv4Addresses()`, IPv4 only). `NetworkStatus.Hosting(displayAddress, networkPort, onlineCount())` is emitted at line 859 (server started) and again at lines 983 and 1050 (player count changes). `networkPort` = listening port (default `DEFAULT_GAME_PORT = 8082`).
- `NetworkStatus` is defined in `../shared/common/src/commonMain/kotlin/models/Multiplayer.kt` (package `com.funhouse.shared.common.models`): `data class Hosting(val address: String, val port: Int, val playerCount: Int)`.
- `WebConnectionParser` accepts only IPv4, `localhost`, and `*.local` hosts. The host address is always IPv4, so the join URL always parses.
- Existing parser tests live in `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/network/WebConnectionParserTest.kt` (`shared/common` has **no** test source set).

### 2.4 Why the Join URL Uses `http://`
- Checked 2026-12-21: `http://gepetto.club/games/funhouse.html` answers `200 OK` (`Tiny Web Server 604`); `https://gepetto.club/...` does not answer.
- The web client connects to the host with plain `ws://<LAN IP>:8082`. A page loaded over `https://` cannot open `ws://` (mixed content), and the Multiplayer category is hidden (`isLocalWebSocketSupportedJs()`). So the QR link must be `http://`.
- The live server returns 404 for URLs with `?` query strings, so use the `#` hash form only.

---

## 3. Part 1 Technical Specification — Pure-Kotlin `QrCodeView` in `gepetto-utils`

### 3.1 Package & Public API (100% Source-Compatible)
Keep `QrCodeView` in package `club.gepetto.composeutils` with the exact same signature so existing callers (`LapCounter`'s `TvInfoDestination.kt` and `TvBannerAd.kt`, see §2.1) require zero code changes:

```kotlin
package club.gepetto.composeutils

@Composable
fun QrCodeView(
    data: String,
    modifier: Modifier = Modifier,
)
```

Remove the `expect fun QrCodeView` from `Expectations.kt` and all four `actual fun QrCodeView` implementations from:
- `gepetto-utils/src/androidMain/kotlin/club/gepetto/composeutils/QrCodeView.kt` (delete file)
- `gepetto-utils/src/desktopMain/kotlin/club/gepetto/composeutils/Actuals.desktop.kt` (remove `actual fun QrCodeView`)
- `gepetto-utils/src/iosMain/kotlin/club/gepetto/composeutils/Actuals.ios.kt` (remove `actual fun QrCodeView`)
- `gepetto-utils/src/wasmJsMain/kotlin/club/gepetto/composeutils/WasmJsActuals.kt` (remove `actual fun QrCodeView`)

Remove the KDoc above each removed function too. Keep the `Box` imports in the Desktop, iOS and WasmJs files: other stubs in those files still use `Box`.

> **Do the removal and the addition in ONE step, before the first build.** On Android and Desktop, Kotlin compiles the top-level functions of a file `club/gepetto/composeutils/QrCodeView.kt` into the JVM class `club.gepetto.composeutils.QrCodeViewKt`. The new `commonMain/.../QrCodeView.kt` and the old `androidMain/.../QrCodeView.kt` would both produce that class ("Duplicate JVM class name"). Also, a plain `fun QrCodeView(String, Modifier)` conflicts with the old `expect fun` of the same signature. So: remove the `expect`, remove the 3 stub `actual`s, delete the Android file, and add the new common file — then compile.

> **Dependency note (verified 2026-12-21):** Keep `zxing-core` and `zxing-android-embedded` in `androidMain`. `GcQrCodeScanner.android.kt` and the layouts `custom_barcode_scanner.xml` / `layout_compound_barcode.xml` still use them.

### 3.2 Pure-Kotlin QR Code Encoder (`QrCodeEncoder.kt`)
Create `GepettoLabs/gepetto-utils/gepetto-utils/src/commonMain/kotlin/club/gepetto/composeutils/qrcode/QrCodeEncoder.kt` (pure Kotlin, zero platform imports):

- **Public API** (public, with KDoc — it is a generic, reusable encoder in a public library):
  ```kotlin
  package club.gepetto.composeutils.qrcode

  /** Square QR module grid. x = column, y = row, (0,0) = top-left. true = dark module. */
  class QrCodeMatrix internal constructor(
      val size: Int,
      private val modules: BooleanArray,
  ) {
      operator fun get(x: Int, y: Int): Boolean = modules[y * size + x]
      override fun equals(other: Any?): Boolean =
          other is QrCodeMatrix && other.size == size && other.modules.contentEquals(modules)
      override fun hashCode(): Int = 31 * size + modules.contentHashCode()
  }

  object QrCodeEncoder {
      /** Encodes [data] as UTF-8 bytes. Throws IllegalArgumentException if it is longer than 213 bytes. */
      fun encode(data: String): QrCodeMatrix
      /** Same as [encode], but returns null instead of throwing. */
      fun encodeOrNull(data: String): QrCodeMatrix?
  }
  ```
  - Do **not** use a `data class` with a `BooleanArray`: data-class `equals` compares arrays by identity, so a "same input → same matrix" test would fail.
- **Standard:** ISO/IEC 18004 QR Code Model 2, **Byte mode** (`0100`, UTF-8 bytes, no ECI header), **Error Correction Level M** (15% recovery — good balance of density and scannability for URLs).
- **Supported Versions:** Versions **1 through 10** (sizes `21×21` up to `57×57`, size = `4 * version + 17`).
  - The FunHouse join URLs are **65–69 bytes** (e.g. `http://gepetto.club/games/funhouse.html#ip=192.168.1.50&port=8082` = 65 bytes, `...#ip=255.255.255.255&port=65535` = 69 bytes). Version 4 holds only 62 bytes, so they encode as **Version 5 (`37×37`)**.
  - Select the smallest version `v` in `1..10` whose Byte-mode ECC-M capacity is `>= utf8Bytes.size`.
  - Versions 1–9 use an 8-bit character count indicator in Byte mode; Version 10 uses a 16-bit character count indicator.
- **Version table for ECC level M** (from ISO/IEC 18004 Table 7 and Table 9; the agent must use these exact numbers):

  | Version | Size | Total data codewords | ECC codewords per block | Blocks (count × data codewords) | Byte capacity | Alignment centres | Remainder bits |
  | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
  | 1 | 21 | 16 | 10 | 1 × 16 | 14 | — | 0 |
  | 2 | 25 | 28 | 16 | 1 × 28 | 26 | 6, 18 | 7 |
  | 3 | 29 | 44 | 26 | 1 × 44 | 42 | 6, 22 | 7 |
  | 4 | 33 | 64 | 18 | 2 × 32 | 62 | 6, 26 | 7 |
  | 5 | 37 | 86 | 24 | 2 × 43 | 84 | 6, 30 | 7 |
  | 6 | 41 | 108 | 16 | 4 × 27 | 106 | 6, 34 | 7 |
  | 7 | 45 | 124 | 18 | 4 × 31 | 122 | 6, 22, 38 | 0 |
  | 8 | 49 | 154 | 22 | 2 × 38 + 2 × 39 | 152 | 6, 24, 42 | 0 |
  | 9 | 53 | 182 | 22 | 3 × 36 + 2 × 37 | 180 | 6, 26, 46 | 0 |
  | 10 | 57 | 216 | 26 | 4 × 43 + 1 × 44 | 213 | 6, 28, 50 | 0 |

  Alignment patterns go at every (row, col) pair of the listed centres, except the 3 pairs that overlap a finder pattern: `(cx == 6 && cy == 6)`, `(cx == 6 && cy == size - 7)`, and `(cx == size - 7 && cy == 6)`.
- **Required ISO/IEC 18004 Encoding Steps:**
  1. **Bit stream construction (all fields emitted MSB-first):**
     - Convert `data` to UTF-8 bytes with `val utf8Bytes = data.encodeToByteArray()` (pure KMP stdlib — do **not** use `toByteArray(Charsets.UTF_8)`, as `Charsets` is JVM-only and fails to compile on `wasmJs` and `ios*`).
     - Mode indicator `0100` (4 bits)
     - Character count indicator (`utf8Bytes.size`: 8 bits for V1–V9, 16 bits for V10)
     - Payload UTF-8 bytes (8 bits each, bit 7 down to bit 0)
     - Terminator: up to 4 zero bits (`0000`), truncated to `min(4, totalDataCodewords * 8 - bitCount)`
     - Pad to byte boundary with `0` bits
     - Pad remaining data codewords alternately with `0xEC` and `0x11` until `dataCodewords.size == totalDataCodewords`
  2. **Reed-Solomon Error Correction (GF(256), primitive polynomial `0x11D`):**
     - Split data codewords into the block structure from the version table (shorter blocks first, then the longer blocks).
     - Compute the RS ECC codewords of each block by polynomial long division of `data(x) * x^k` by `g(x) = (x - a^0) * (x - a^1) * ... * (x - a^(k-1))` in `GF(256)` (where `a = 2`, `k` = ECC codewords per block, and addition/subtraction in `GF(256)` is XOR). Emit the `k` remainder coefficients **highest-degree first** (`x^(k-1)` down to `x^0`).
     - Interleave data codewords across blocks (column by column; longer blocks give their extra codeword last), then interleave ECC codewords across blocks. Emit each interleaved codeword's 8 bits **MSB-first** (bit 7 down to bit 0), then append the `remainderBits` zero bits from the version table.
  3. **Function Pattern Placement (track `isFunction: BooleanArray`):**
     - Three `7×7` finder patterns at `(0,0)`, `(size-7, 0)`, `(0, size-7)` with `1`-module white separators inside `0 until size` around them (all marked `isFunction = true`).
     - Alignment patterns (`5×5`: outer `5×5` dark, inner `3×3` light, centre `1×1` dark) for versions `2..10` at every `(cx, cy)` pair of the centres in the version table, skipping `(6, 6)`, `(6, size - 7)`, and `(size - 7, 6)`.
     - Timing patterns on row `y = 6` and column `x = 6` for `i in 8 until (size - 8)` where not already `isFunction`: dark when `i % 2 == 0`, light when `i % 2 == 1`.
     - Dark module at `x = 8, y = size - 8` (`4 * version + 9`), always dark (`true`).
     - Reserve format information areas (`isFunction = true`): `(x in 0..8, y = 8)` (except `x = 6`), `(x = 8, y in 0..8)` (except `y = 6`), `(x in (size - 8) until size, y = 8)`, and `(x = 8, y in (size - 7) until size)`.
     - For versions `7..10`, write and mark `isFunction = true` for the two `18`-bit version information blocks (`vbits` = 6-bit version `<< 12` OR'd with its 12-bit BCH(18,6) remainder using generator `0x1F25`, **no XOR mask**, e.g. V7 = `0x07C94`, V8 = `0x085BC`, V9 = `0x09A99`, V10 = `0x0A4D3`):
       - For `k in 0..17` (`k = 0` is LSB, `k = 17` is MSB), `bit = ((vbits ushr k) and 1) == 1`:
         - Bottom-left `6×3` block (`cols 0..5, rows size-11..size-9`): `(x = k / 3, y = size - 11 + (k % 3))`
         - Top-right `3×6` block (`cols size-11..size-9, rows 0..5`): `(x = size - 11 + (k % 3), y = k / 3)`
  4. **Data Module Placement:**
     - Standard 2-column upward/downward zigzag: right-hand column `right` starts at `size - 1` and steps by `-2` while `right >= 1`; **when `right == 6`, decrement `right` to `5`** to skip the vertical timing column. Within each 2-column strip (`upward` starts `true` and toggles after each strip), iterate `y` from `size - 1 downTo 0` (when `upward`) or `0 until size` (when downward), checking `x = right` then `x = right - 1`, and placing the next stream bit whenever `!isFunction[y * size + x]`.
  5. **Mask Evaluation (Masks `0..7`):**
     - For each candidate mask `m in 0..7`:
       1. Copy the unmasked matrix and invert **non-function** modules (`!isFunction[i * size + j]`) where the mask condition holds (`i` = row `y`, `j` = column `x`):
          `0: (i + j) % 2 == 0` · `1: i % 2 == 0` · `2: j % 3 == 0` · `3: (i + j) % 3 == 0` · `4: (i / 2 + j / 3) % 2 == 0` · `5: (i * j) % 2 + (i * j) % 3 == 0` · `6: ((i * j) % 2 + (i * j) % 3) % 2 == 0` · `7: ((i + j) % 2 + (i * j) % 3) % 2 == 0`.
       2. Compute the 15-bit format info `fbits` **and write both copies into the candidate matrix before scoring penalties**: `data5 = (0b00 shl 3) or m` (ECC `M` = `00`), append 10-bit BCH(15,5) remainder with generator `0x537`, then XOR the 15 bits with `0x5412`. Place `bit(k) = ((fbits ushr k) and 1) == 1` (`k = 0` is LSB, `k = 14` is MSB) at these exact `(x = col, y = row)` coordinates:
          - **Copy 1** (`k = 0..14`): `(8,0), (8,1), (8,2), (8,3), (8,4), (8,5), (8,7), (8,8), (7,8), (5,8), (4,8), (3,8), (2,8), (1,8), (0,8)`.
          - **Copy 2**: for `k in 0..7` → `(x = size - 1 - k, y = 8)`; for `k in 8..14` → `(x = 8, y = size - 7 + (k - 8))` (leaving `(8, size - 8)` as the dark module).
       3. Evaluate the 4 ISO penalty rules on the complete `size × size` candidate matrix and pick the mask `m` with the lowest total `N1 + N2 + N3 + N4`:
          - **N1:** Horizontal and vertical runs of `>= 5` same-colour modules (`3 + (runLen - 5)` per run).
          - **N2:** `3` for every `2×2` same-colour block (`(size - 1) × (size - 1)` windows).
          - **N3:** `40` for every 11-module horizontal or vertical window inside `0 until size` matching `10111010000` (`0x5D0`) or `00001011101` (`0x05D`).
          - **N4:** `val total = size * size; val penaltyN4 = (kotlin.math.abs(darkCount * 20 - total * 10) / total) * 10`.
  6. **Guard Rails:**
     - `data.isEmpty()` encodes cleanly as Version 1 with a character count of `0`.
     - More than 213 UTF-8 bytes: `encode` throws `IllegalArgumentException`, `encodeOrNull` returns `null`.

### 3.3 Compose `Canvas` Renderer (`QrCodeView.kt`)
Create `GepettoLabs/gepetto-utils/gepetto-utils/src/commonMain/kotlin/club/gepetto/composeutils/QrCodeView.kt`:

- Remember the encoded `QrCodeMatrix?` keyed on `data` (`remember(data) { QrCodeEncoder.encodeOrNull(data) }`). Encoding a ~65-byte URL in pure Kotlin takes `< 1 ms`, so it can run synchronously in `remember(data)` without flicker or loading spinner.
- Apply `val sizedModifier = modifier.defaultMinSize(minWidth = 128.dp, minHeight = 128.dp)` so unconstrained calls (`QrCodeView(data = "...")` with default `Modifier`) do not collapse to `0×0`, while explicit `Modifier.size(64.dp)` / `200.dp` / `220.dp` callers retain their exact requested size.
- Render on `Canvas(modifier = sizedModifier)` (always **pure white background** `Color.White` with **solid black modules** `Color.Black`, regardless of dark/light theme, so phone cameras always scan reliably):
  - Include a **4-module quiet zone** on all 4 sides (`totalModules = matrix.size + 8`, quiet zone offset `quietZone = 4`).
  - Compute `qrSide = min(size.width, size.height)`, `moduleSize = qrSide / totalModules`, `originX = (size.width - qrSide) / 2f`, `originY = (size.height - qrSide) / 2f`.
  - **Snap grid edges with `kotlin.math.round`** (do **not** use `Size(ceil(moduleSize), ceil(moduleSize))` — at small sizes like `TvBannerAd`'s `64.dp`, `ceil` bloats black modules up to 41% into adjacent white modules and distorts finder/timing ratios; see `FH-QR-08`):
    ```kotlin
    fun edgeX(col: Int): Float = kotlin.math.round(originX + col * moduleSize)
    fun edgeY(row: Int): Float = kotlin.math.round(originY + row * moduleSize)
    ```
  - First draw the full white quiet-zone square from `(edgeX(0), edgeY(0))` to `(edgeX(totalModules), edgeY(totalModules))` in `Color.White`.
  - Then for each dark module `matrix[x, y]`: compute `x0 = edgeX(x + quietZone)`, `x1 = edgeX(x + quietZone + 1)`, `y0 = edgeY(y + quietZone)`, `y1 = edgeY(y + quietZone + 1)` and call `drawRect(Color.Black, topLeft = Offset(x0, y0), size = Size(x1 - x0, y1 - y0))` (when `x1 > x0 && y1 > y0`). Adjacent dark modules share exact integer boundaries (`x1` of `col` == `x0` of `col + 1`), giving zero anti-aliasing seams and zero bloat into white modules.
- If `matrix == null` (payload too long), render an empty white `Box(sizedModifier.background(Color.White))` and do not log: `gepetto-utils` does **not** depend on `gclog` (verified in `gepetto-utils/build.gradle.kts`), and this task must not add that dependency.
- No loading spinner: the old Android version showed a `CircularProgressIndicator`; the new one draws at once. Check the LapCounter TV screens by eye in Phase 4 if possible.

### 3.4 Mandatory Scannability Verification Test in `gepetto-utils`
This is **critical**: do not trust a hand-written QR encoder on visual inspection alone!
- **Dependency:** Kotlin Multiplatform has no `testImplementation`. In `GepettoLabs/gepetto-utils/gepetto-utils/build.gradle.kts`, add `implementation(libs.zxing.core)` inside the **existing** `val desktopTest by getting { dependencies { ... } }` block. The catalog entry `zxing-core` (`com.google.zxing:core:3.5.4`) already exists in `../gradle/libs.versions.toml`.
- **File:** `GepettoLabs/gepetto-utils/gepetto-utils/src/desktopTest/kotlin/club/gepetto/composeutils/qrcode/QrCodeEncoderZxingRoundTripTest.kt`.
- **How to decode** (two paths, both required):
  1. **Exact grid:** copy the `QrCodeMatrix` into a ZXing `BitMatrix(size)` (`set(x, y)` for dark modules) and call `com.google.zxing.qrcode.decoder.Decoder().decode(bitMatrix, hints)` **and also** `Decoder().decode(bitMatrix, null)` (zero hints, verifying real-world camera/ZXing scanners that do not pass `CHARACTER_SET`).
  2. **Image path (at least for the FunHouse URLs, UTF-8 case, and one V7+ case):** render the matrix with a 4-module quiet zone at 4 pixels per module into an `IntArray` (black `0xFF000000`, white `0xFFFFFFFF`), wrap it in `RGBLuminanceSource`, then `QRCodeReader().decode(BinaryBitmap(HybridBinarizer(source)), hints)` (and with `null` hints). Do not use `java.awt` / `BufferedImage`.
  - Hints map when provided: `mapOf(DecodeHintType.CHARACTER_SET to "UTF-8")`.
  - Assert `decodedText == originalInput` and that `matrix.size` equals `4 * expectedVersion + 17`.
- **Test cases:**
    1. Short ASCII (`"hello"` — Version 1, 21×21)
    2. FunHouse LAN URL (`"http://gepetto.club/games/funhouse.html#ip=192.168.1.50&port=8082"`, 65 bytes — **Version 5**, 37×37)
    3. Max-length IPv4 + 5-digit port (`"http://gepetto.club/games/funhouse.html#ip=255.255.255.255&port=65535"`, 69 bytes — Version 5)
    4. `*.local` mDNS URL (`"http://gepetto.club/games/funhouse.html#ip=my-macbook.local&port=8082"`, 69 bytes — Version 5)
    5. One payload for **each** of Versions 1–10, sized at exactly the version's byte capacity (14, 26, 42, 62, 84, 106, 122, 152, 180, 213 bytes), to cover every block layout, V7+ version-info blocks, and the V10 16-bit count indicator.
    6. UTF-8 multi-byte characters (`"Olá Mundo 日本語"`)
    7. Empty string `""` (decodes to `""`) and a 214-byte string (`encodeOrNull` returns `null`, `encode` throws).
- **commonTest:** `GepettoLabs/gepetto-utils/gepetto-utils/src/commonTest/kotlin/club/gepetto/composeutils/qrcode/QrCodeEncoderCommonTest.kt`. The `commonTest` folder does **not** exist yet — create it (`kotlin("test")` is already a `commonTest` dependency). Check matrix size per version, the 3 finder patterns, the timing patterns, the dark module, determinism (`encode(x) == encode(x)` using the `equals` above), empty input, and oversized input.

### 3.5 Public README Update (`GepettoLabs/gepetto-utils/README.md`)
Write in ASD-STE100 Simplified Technical English. No FunHouse details (public repo, R-2).
- Platform table (lines 45–56): add the row ``| `QrCodeView` | Yes | Yes | Yes | Yes |``.
- Component table (line 733): split `GcQrCodeScanner, QrCodeView` into two rows — `GcQrCodeScanner`: "QR code scanner (Android only)"; `QrCodeView`: "QR code image (all platforms)".
- Optionally add a short usage example, e.g. `QrCodeView(data = "https://example.com", modifier = Modifier.size(200.dp))`, and mention that `QrCodeEncoder.encode` gives the raw module grid.

### 3.6 Version Bump & Local Publish
- Update `GepettoLabs/gepetto-utils/gepetto-utils/gradle.properties`:
  - `VERSION_NAME=2.1.8` → `VERSION_NAME=2.1.9`
- Publish to `mavenLocal()` from `GepettoLabs/gepetto-utils`:
  ```bash
  ./gradlew publishToMavenLocal
  ```
- Verify `~/.m2/repository/club/gepetto/gepetto-utils/2.1.9/` and platform artifacts (`-android`, `-desktop`, `-iosarm64`, `-iossimulatorarm64`, `-wasm-js`) exist.

---

## 4. Part 2 Technical Specification — Host QR FAB & Dialog in `FunHouse`

### 4.1 Bump `gepetto-utils` Version in `FunHouse`
- In `FunHouse/gradle/libs.versions.toml`:
  - `gepettoUtilsVersion = "2.1.8"` → `gepettoUtilsVersion = "2.1.9"`
- Note: `FunHouse/settings.gradle.kts` already has `mavenLocal()` first in `dependencyResolutionManagement.repositories`, so `2.1.9` resolves immediately from `~/.m2`.

### 4.2 Host Join URL Helper (`../shared/common`)
Create `FunHouse/shared/common/src/commonMain/kotlin/com/funhouse/shared/common/network/MultiplayerInviteUrl.kt`:

```kotlin
package com.funhouse.shared.common.network

object MultiplayerInviteUrl {
    /** Plain http on purpose: see plan §2.4 (https does not answer; https pages cannot open ws://). */
    const val BASE_WEB_URL = "http://gepetto.club/games/funhouse.html"

    fun buildJoinUrl(address: String, port: Int): String {
        val cleanAddress = address.trim()
        return "$BASE_WEB_URL#ip=$cleanAddress&port=$port"
    }

    /**
     * True when another device on the LAN can reach [address].
     * False for blank, loopback (`127.*`, `localhost`) and `0.0.0.0`.
     * GengameKotlin uses "127.0.0.1" when it finds no LAN IPv4 address.
     */
    fun isShareableHostAddress(address: String): Boolean {
        val a = address.trim()
        if (a.isEmpty()) return false
        if (a.equals("localhost", ignoreCase = true)) return false
        if (a.startsWith("127.")) return false
        if (a == "0.0.0.0") return false
        return true
    }
}
```

- Exact output example: `http://gepetto.club/games/funhouse.html#ip=192.168.1.50&port=8082` (no trailing `/`).
- Must round-trip cleanly with `WebConnectionParser.parseLinkParameters(null, url.substringAfter('#'))`.

### 4.3 Black-on-White 21×21 QR FAB Icon & Button (`HostQrCodeFab` & `HostQrCodeDialog`)
Create `FunHouse/composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/game/HostQrCodeDialog.kt` (package `com.gepetto.funhouse.ui.game`). String resources come from `../shared/common`: `import com.funhouse.shared.common.generated.resources.Res` plus the individual `mp_qr_*` keys (same style as `ui/main/NoWifiDialog.kt`). It contains:

1. **`HostQrCodeFab(onClick: () -> Unit, modifier: Modifier = Modifier)`:**
   - Uses a `FloatingActionButton` with explicit `Modifier.size(56.dp)` (standard square FAB touch target) and:
     - `containerColor = Color.White`
     - `contentColor = Color.Black`
     - `shape = RoundedCornerShape(12.dp)`
     - Subtle border `Modifier.border(1.dp, Color.Black.copy(alpha = 0.25f), RoundedCornerShape(12.dp))` so it remains clearly visible on pure-white light-mode terminals as well as dark-mode terminals (and on games with `useBackgroundBitmap`, `forceDark` or `forceLight`).
     - Accessibility: `Modifier.semantics { contentDescription = fabDesc }` using `stringResource(Res.string.mp_qr_fab_desc)`.
   - Inside the FAB, draw the **locked Option A 21×21 miniature QR pattern** ("the one on the left") on a `Canvas(modifier = Modifier.size(42.dp))` (fill the canvas with `Color.White`, then draw solid `Color.Black` modules, leaving a crisp `7.dp` white margin inside the `56.dp` FAB):
     ```kotlin
     private val MINI_QR_21 = arrayOf(
         "111111101011001111111",
         "100000100100101000001",
         "101110101110001011101",
         "101110100011001011101",
         "101110101001101011101",
         "100000100110001000001",
         "111111101010101111111",
         "000000001101000000000",
         "101101110010110110101",
         "010010001101001001010",
         "110111101011011101100",
         "001000010100100010011",
         "101110111011010110101",
         "000000001001101001010",
         "111111101110010110110",
         "100000100011001011001",
         "101110101100110100110",
         "101110100101101110011",
         "101110101010010011101",
         "100000101101101100010",
         "111111100110010110101",
     )
     ```
     *(Snap module edges with `kotlin.math.round` — `val x0 = round(col * cell); val x1 = round((col + 1) * cell)` — so adjacent dark modules share exact integer boundaries without sub-pixel gaps or 1-px overlaps at any display density.)*

2. **`HostQrCodeDialog(joinUrl: String, onDismiss: () -> Unit, modifier: Modifier = Modifier)`:**
   - Styled consistently with `NoWifiDialog.kt`:
     - `AlertDialog` with `containerColor = sysBackgroundColor()`, `modifier = modifier.border(2.dp, textColor, MaterialTheme.shapes.medium)`.
     - `title`: `stringResource(Res.string.mp_qr_dialog_title)` in `sysForegroundColor()`.
     - `text`: **must keep the entire QR square + quiet zone visible without vertical clipping in both portrait and short landscape viewports (`800×480` preview and `~360.dp`-tall mobile landscape — a partially scrolled/clipped QR code cannot be scanned by a camera; see `FH-QR-09`)**:
       - Use `isSystemInLandscape()` (from `club.gepetto.composeutils.isSystemInLandscape`, already used in `FunHouseTopBar.kt`):
         - **Landscape:** horizontal `Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp))` with `QrCodeView(data = joinUrl, modifier = Modifier.size(168.dp))` on the start side and a `Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()))` containing `mp_qr_dialog_message` and `joinUrl` on the end side.
         - **Portrait:** centered `Column(modifier = Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp))` containing `mp_qr_dialog_message`, `QrCodeView(data = joinUrl, modifier = Modifier.size(220.dp))`, and `joinUrl` (smaller font, centered, wraps cleanly).
       - Both `mp_qr_dialog_message` and `joinUrl` render in `sysForegroundColor()`.
     - `confirmButton`: single Close `TextButton` (`stringResource(Res.string.mp_qr_dialog_close)`). **NO Copy button.**
   - Include `@PreviewLightDark` and `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` previews (importing `androidx.compose.ui.tooling.preview.Preview` and `androidx.compose.ui.tooling.preview.PreviewLightDark`, same as `NoWifiDialog.kt`) for `HostQrCodeFab`, `HostQrCodeInviteBar`, and `HostQrCodeDialog`, wrapped in `GcTheme {}`.
3. **`HostQrCodeInviteBar(onClick: () -> Unit, modifier: Modifier = Modifier)`:**
   - Rounded `Surface` (`MaterialTheme.shapes.medium`, `color = sysBackgroundColor()`, `BorderStroke(1.dp, sysForegroundColor().copy(alpha = 0.35f))`, clickable) containing a `Row` with `stringResource(Res.string.mp_qr_invite_bar_text)` on the left (`Modifier.weight(1f)`) and `HostQrCodeFab(onClick = onClick)` on the right.

### 4.4 `TextGamePlay.kt` Integration
In `FunHouse/composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/game/TextGamePlay.kt`:
- Add imports: `androidx.compose.foundation.layout.Arrangement`, `androidx.compose.runtime.getValue`, `androidx.compose.runtime.setValue`, `androidx.compose.runtime.LaunchedEffect`, `androidx.compose.runtime.saveable.rememberSaveable`, `com.funhouse.shared.common.network.MultiplayerInviteUrl`. (`Res` keys come through the existing `com.funhouse.shared.common.generated.resources.*` import; `HostQrCodeInviteBar` / `HostQrCodeDialog` are in the same package.)
- Add local UI state: `var showHostQrDialog by rememberSaveable { mutableStateOf(false) }`.
- Derive hosting info (no LAN address → `null` → no invite bar, no dialog):
  ```kotlin
  val hostingStatus = (networkStatus as? NetworkStatus.Hosting)
      ?.takeIf { MultiplayerInviteUrl.isShareableHostAddress(it.address) }
  ```
- If `hostingStatus` becomes `null` while the dialog is open (host stopped), the dialog closes because rendering is gated on `if (showHostQrDialog && hostingStatus != null)`. Also reset the flag: `LaunchedEffect(hostingStatus == null) { if (hostingStatus == null) showHostQrDialog = false }`.
- Keep `TerminalWindow` untouched (`Modifier.padding(10.dp).weight(1f)` in landscape, `Modifier.padding(8.dp).weight(1f)` in portrait) so no terminal lines are ever covered:
  - **Portrait:** between `TerminalWindow` and `CommandLine`, when `networkStatus is NetworkStatus.Hosting`, suppress the ad banner completely and render `HostQrCodeInviteBar` (when `hostingStatus != null`) in place of the ad (`Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)`).
  - **Landscape:** inside `if (!isKeyboardVisible)`, wrap the right-hand `weight(3f)` panel in a `Column(Modifier.weight(3f).fillMaxHeight().padding(2.dp), verticalArrangement = Arrangement.spacedBy(8.dp))` with `DirectionButtons(..., modifier = Modifier.fillMaxWidth().weight(1f, fill = false))` on top and `if (hostingStatus != null) HostQrCodeInviteBar(...)` directly below the movement buttons.
- Render the dialog when active:
  ```kotlin
  if (showHostQrDialog && hostingStatus != null) {
      HostQrCodeDialog(
          joinUrl = MultiplayerInviteUrl.buildJoinUrl(hostingStatus.address, hostingStatus.port),
          onDismiss = { showHostQrDialog = false }
      )
  }
  ```

### 4.5 FunHouse Documentation Update
In `FunHouse/.docs/HOW_IT_WORKS.md` §8 (multiplayer, after the Web row of the platform table / the `WebConnectionParser` paragraph), add a short paragraph in ASD-STE100 English:
- When a game is hosted, `TextGamePlay` suppresses the portrait ad banner. When the host has a shareable LAN address, `TextGamePlay` shows `HostQrCodeInviteBar` (invite text on the left and the QR button on the right) between the terminal and the command field in portrait, and below the movement buttons on the right in landscape.
- Tapping the invite bar or QR button opens `HostQrCodeDialog`, which shows `MultiplayerInviteUrl.buildJoinUrl(...)` (`http://gepetto.club/games/funhouse.html#ip=<ip>&port=<port>`) as a QR code (`QrCodeView` from `gepetto-utils`) and as text.
- No LAN address (`127.0.0.1` fallback) → no invite bar.

---

## 5. Localization Specification (All 6 Languages)

Add these 5 string resources to all 6 `strings.xml` files under `FunHouse/shared/common/src/commonMain/composeResources/`:

| Resource Key | `values` (EN) | `values-de` (DE) | `values-es` (ES) | `values-fr` (FR) | `values-it` (IT) | `values-pt` (PT) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `mp_qr_fab_desc` | `Show join QR code` | `Beitritts-QR-Code anzeigen` | `Mostrar código QR para unirse` | `Afficher le QR code pour rejoindre` | `Mostra il codice QR per partecipare` | `Mostrar QR code para entrar` |
| `mp_qr_invite_bar_text` | `Tap the QR code to invite players to join.` | `Tippe auf den QR-Code, um Spieler einzuladen.` | `Toca el código QR para invitar jugadores.` | `Appuyez sur le QR code pour inviter des joueurs.` | `Tocca il codice QR per invitare giocatori.` | `Toque no QR code para convidar jogadores.` |
| `mp_qr_dialog_title` | `Invite Players` | `Spieler einladen` | `Invitar jugadores` | `Inviter des joueurs` | `Invita giocatori` | `Convidar jogadores` |
| `mp_qr_dialog_message` | `Scan this QR code on another device on the same Wi‑Fi network to join.` | `Scanne diesen QR-Code auf einem anderen Gerät im selben WLAN, um beizutreten.` | `Escanea este código QR en otro dispositivo en la misma red Wi‑Fi para unirte.` | `Scannez ce QR code sur un autre appareil sur le même réseau Wi‑Fi pour rejoindre.` | `Scansiona questo codice QR su un altro dispositivo sulla stessa rete Wi‑Fi per partecipare.` | `Escaneie este QR code em outro dispositivo na mesma rede Wi‑Fi para entrar.` |
| `mp_qr_dialog_close` | `Close` | `Schließen` | `Cerrar` | `Fermer` | `Chiudi` | `Fechar` |

- Verify none of the strings contain raw `%` placeholders, Android-escaped apostrophes `\'`, or LaTeX markup.
- Verify no duplicate resource keys exist in any of the 6 `strings.xml` files.
- **Mandatory existing test update (`FH-QR-07`):** Add all 5 `mp_qr_*` keys (`"mp_qr_fab_desc"`, `"mp_qr_invite_bar_text"`, `"mp_qr_dialog_title"`, `"mp_qr_dialog_message"`, `"mp_qr_dialog_close"`) to `expectedStringKeys` in `FunHouse/feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/MultiplayerStringsTest.kt` (lines 22–56). That test enforces an exact `assertEquals` between `expectedStringKeys` and every `mp_*` string key in all 6 `strings.xml` files — omitting this update guarantees `:feature:funhouse-engine-kotlin:desktopTest` will fail!

---

## 6. Testing & Cross-App Verification Matrix

### 6.1 Unit Tests to Add / Update
1. **`GepettoLabs/gepetto-utils`**:
   - `commonTest/kotlin/club/gepetto/composeutils/qrcode/QrCodeEncoderCommonTest.kt` (new folder): see §3.4.
   - `desktopTest/kotlin/club/gepetto/composeutils/qrcode/QrCodeEncoderZxingRoundTripTest.kt` (`implementation(libs.zxing.core)` in `desktopTest`): see §3.4 — exact-grid `Decoder` path and `QRCodeReader` image path, tested both with `CHARACTER_SET = "UTF-8"` hints and with `null` hints.
2. **`FunHouse`**:
   - Update `../feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/MultiplayerStringsTest.kt` (`expectedStringKeys` + 5 new `mp_qr_*` keys; see §5).
   - Add `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/network/MultiplayerInviteUrlTest.kt` (package `com.gepetto.funhouse.network`, same as `WebConnectionParserTest.kt`):
     - Verifies `MultiplayerInviteUrl.buildJoinUrl("192.168.1.50", 8082)` equals `"http://gepetto.club/games/funhouse.html#ip=192.168.1.50&port=8082"` (and has no trailing `/`).
     - Verifies round-trip through `WebConnectionParser.parseLinkParameters(null, "#" + url.substringAfter("#"))` recovers exact `ip` and `port`.
     - Verifies whitespace trimming on address and non-default ports.
     - Verifies `isShareableHostAddress`: `true` for `"192.168.1.50"`, `"10.0.0.2"`, `"my-macbook.local"`; `false` for `""`, `"  "`, `"127.0.0.1"`, `"127.1.2.3"`, `"localhost"`, `"0.0.0.0"`.
     - Verifies all 5 `Res.string.mp_qr_*` resources load via `org.jetbrains.compose.resources.getString(...)` across all 6 locales (`en`, `de`, `es`, `fr`, `it`, `pt`) as non-blank strings with `assertFalse(text.contains("%"))`, restoring `Locale.getDefault()` in a `try-finally` block (matching `MultiplayerWifiCheckTest.kt` lines 155–182, per `../.agents/AGENTS.md` Rules 5 & 6).

### 6.2 Build & Test Commands (Per `../.agents/AGENTS.md` Rule 9)
Because `GepettoLabs/gepetto-utils` is modified, **all targets** of `gepetto-utils`, `FunHouse`, `LapCounter/LapCounter`, `LapCounter/RaceDirector`, `ToyCollection`, and `qrcodescanner` must be verified (never bare `./gradlew assemble` on apps; serialize iOS tasks).

1. **`GepettoLabs/gepetto-utils`**:
   ```bash
   ./gradlew :gepetto-utils:desktopTest :gepetto-utils:testDebugUnitTest :gepetto-utils:wasmJsBrowserTest :gepetto-utils:compileKotlinIosArm64
   ./gradlew :gepetto-utils:iosSimulatorArm64Test      # runs the new commonTest on iOS (serialize with other iOS tasks)
   ./gradlew publishToMavenLocal
   ```
   - `wasmJsBrowserTest` needs Chrome (installed on the owner's Mac). If the headless browser cannot start, run `:gepetto-utils:compileTestKotlinWasmJs` instead and record it in §9.
2. **`FunHouse`** (using `gepettoUtilsVersion = "2.1.9"`):
   ```bash
   ./gradlew :composeApp:desktopTest :feature:funhouse-engine-kotlin:desktopTest
   git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_multi.sav.json feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_single.sav.json
   ./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileProductionExecutableKotlinWasmJs
   ./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
   ```
   - **Important (`HOW_IT_WORKS.md` §11):** `FunHouseEngineTest` inside `:feature:funhouse-engine-kotlin:desktopTest` writes into the two git-tracked `funhouse_*.sav.json` files above; always revert those two files right after the test run so unrelated dirty files are not left in the working tree.
   - `:shared:common:desktopTest` has no test sources (`NO-SOURCE`); the new `MultiplayerInviteUrlTest` runs in `:composeApp:desktopTest`.
3. **Other Client Apps** (compatibility check against `2.1.9` via a temporary init script in the session scratchpad, e.g. `<scratchpad>/test-gu-219.init.gradle`, passed with `--init-script`; no client files change; delete the script afterwards). Because KMP publishes 6 coordinates (`gepetto-utils` plus `-android`, `-desktop`, `-wasm-js`, `-iosarm64`, `-iossimulatorarm64`) and `gcadslib` pulls platform artifacts transitively (`FH-QR-10`), use `eachDependency` across all `gepetto-utils*` artifacts rather than a bare `force`:
   ```groovy
   allprojects {
       configurations.configureEach {
           resolutionStrategy.eachDependency { details ->
               if (details.requested.group == "club.gepetto" &&
                   (details.requested.name == "gepetto-utils" || details.requested.name.startsWith("gepetto-utils-"))) {
                   details.useVersion("2.1.9")
               }
           }
       }
   }
   ```
   All four apps already have `mavenLocal()` in their settings file:
   - **`LapCounter/LapCounter`**: `:composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileProductionExecutableKotlinWasmJs` then `:composeApp:linkDebugFrameworkIosSimulatorArm64`. Uses `QrCodeView` in `composeApp` and `common` (§2.1).
   - **`LapCounter/RaceDirector`**: `:composeApp:assembleDebug :composeApp:compileKotlinDesktop :desktopApp:compileKotlinDesktop :composeApp:compileProductionExecutableKotlinWasmJs` then `:composeApp:linkDebugFrameworkIosSimulatorArm64` (`:desktopApp` is a separate desktop module).
   - **`ToyCollection`**: `:composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileProductionExecutableKotlinWasmJs` then `:composeApp:linkDebugFrameworkIosSimulatorArm64`
   - **`qrcodescanner`**: `:app:assembleDebug`. It uses a Groovy `settings.gradle` and is currently on `gepettoUtilsVersion = "2.1.7"` (not 2.1.8), so the forced `2.1.9` jumps two versions; a failure there may come from 2.1.8 changes — record in §9 before assuming the QR change broke it.

### 6.3 Manual / Visual Verification Checklist (for Owner or Emulator/Desktop Run)
- Start Desktop FunHouse → Multiplayer → pick any game → **Host**:
  - **Portrait:** confirm the ad banner is hidden while hosting and `HostQrCodeInviteBar` (localized invite text on the left + black-on-white 21×21 QR FAB on the right) appears between `TerminalWindow` and `CommandLine`.
  - **Landscape:** confirm `HostQrCodeInviteBar` (invite text + QR FAB) appears below `DirectionButtons` in the right-hand panel, leaving `TerminalWindow` completely unobstructed.
  - Click the invite bar or FAB → confirm dialog displays crisp black-on-white QR code + `http://gepetto.club/games/funhouse.html#ip=<lan-ip>&port=8082` (no trailing `/`, no Copy button, entire QR square visible without scrolling in both portrait and landscape).
  - Scan the QR code with a phone camera → confirm it resolves to the exact URL and opens `funhouse.html` *(note: automatic `#ip=&port=` joining on the live `http://gepetto.club/games/funhouse.html` page requires the `2.1.81+` web bundle with commit `ca1bb00` to be deployed to `gepetto.club/games/`)*.
  - Toggle Light / Dark theme → confirm both FAB and QR code remain crisp and scannable.
- Start a single-player game → confirm FAB does **not** appear.
- Join a hosted game as a client → confirm FAB does **not** appear.
- Host with no LAN address (e.g. Wi‑Fi off on Desktop, so the subtitle shows `127.0.0.1`) → confirm FAB does **not** appear.
- LapCounter TV info / TV banner screens (if a TV emulator is available) → QR code still shows and scans.

---

## 7. Phase-by-Phase Execution Checklist

### Phase 0: Pre-Flight & Baseline Check
- [x] Read `~/valdetaro/.agents/AGENTS.md`, `FunHouse/.agents/AGENTS.md`, and this plan.
- [x] Check `git status` in `GepettoLabs/gepetto-utils` (clean) and `FunHouse` (clean except `../.agents/TODO.txt` and `MULTIPLAYER_HOST_QR_PLAN.md`).
- [x] Verify `GepettoLabs/gepetto-utils/gepetto-utils/gradle.properties` currently has `VERSION_NAME=2.1.8`.

### Phase 1: Pure-Kotlin QR Encoder & `QrCodeView` in `GepettoLabs/gepetto-utils`
- [x] Implement `GepettoLabs/gepetto-utils/gepetto-utils/src/commonMain/kotlin/club/gepetto/composeutils/qrcode/QrCodeEncoder.kt` (ISO/IEC 18004 Byte mode, `data.encodeToByteArray()`, ECC-M, Versions 1–10, exact coordinates in §3.2).
- [x] In ONE step (see §3.1): remove `expect fun QrCodeView` (+ comment/KDoc) from `Expectations.kt`, remove the 3 stub `actual`s (Desktop, iOS, WasmJs), delete `androidMain/.../QrCodeView.kt`, and create `GepettoLabs/gepetto-utils/gepetto-utils/src/commonMain/kotlin/club/gepetto/composeutils/QrCodeView.kt` (`commonMain` Compose `Canvas` with `defaultMinSize(128.dp, 128.dp)`, white quiet zone & `round`-snapped black modules).
- [x] Add `implementation(libs.zxing.core)` to the `desktopTest` source set in `gepetto-utils/build.gradle.kts`.
- [x] Create the `commonTest` folder; add `QrCodeEncoderCommonTest.kt` in `commonTest` and `QrCodeEncoderZxingRoundTripTest.kt` in `desktopTest` (§3.4: exact-grid `Decoder` + `QRCodeReader` image path, with and without `CHARACTER_SET` hints, every version 1–10).
- [x] Run all `gepetto-utils` tests and compile all targets (§6.2 step 1: Desktop, Android unit tests, WasmJs, iOS Arm64 compile, iOS Simulator Arm64 tests).
- [x] Update the public `GepettoLabs/gepetto-utils/README.md` (§3.5).
- [x] Bump `VERSION_NAME` to `2.1.9` in `GepettoLabs/gepetto-utils/gepetto-utils/gradle.properties` and run `./gradlew publishToMavenLocal`; check `~/.m2/repository/club/gepetto/gepetto-utils/2.1.9/` and all platform variant folders exist.
- [x] Log Phase 1 completion in §8.

### Phase 2: `FunHouse` URL Helper, Localization & UI (`HostQrCodeFab` + `HostQrCodeDialog` + `TextGamePlay`)
- [x] Bump `gepettoUtilsVersion` to `"2.1.9"` in `FunHouse/gradle/libs.versions.toml`.
- [x] Create `FunHouse/shared/common/src/commonMain/kotlin/com/funhouse/shared/common/network/MultiplayerInviteUrl.kt` (`buildJoinUrl` + `isShareableHostAddress`).
- [x] Add all 5 localized string resources (`mp_qr_fab_desc`, `mp_qr_invite_bar_text`, `mp_qr_dialog_title`, `mp_qr_dialog_message`, `mp_qr_dialog_close`) to all 6 `strings.xml` files (`values`, `values-de`, `values-es`, `values-fr`, `values-it`, `values-pt`), and add those 5 keys to `expectedStringKeys` in `FunHouse/feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/MultiplayerStringsTest.kt`.
- [x] Create `FunHouse/composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/game/HostQrCodeDialog.kt` with `HostQrCodeFab` (`56.dp` white FAB, 21×21 `round`-snapped black-on-white pattern, subtle border), `HostQrCodeInviteBar` (invite text on the left + FAB on the right), and `HostQrCodeDialog` (portrait `Column` / landscape `Row` using `QrCodeView` so the QR code never clips vertically, no Copy button, `@PreviewLightDark` + `800×480` landscape previews wrapped in `GcTheme {}`).
- [x] Wire `HostQrCodeInviteBar` and `HostQrCodeDialog` into `FunHouse/composeApp/src/commonMain/kotlin/com/gepetto/funhouse/ui/game/TextGamePlay.kt` (portrait between `TerminalWindow` and `CommandLine` suppressing ads while hosting; landscape below `DirectionButtons` in the right column; `rememberSaveable` dialog state; visible only when `networkStatus is NetworkStatus.Hosting && MultiplayerInviteUrl.isShareableHostAddress(address)`).
- [x] Add `MultiplayerInviteUrlTest.kt` (URL builder, parser round-trip, `isShareableHostAddress`, and 6-locale `Res.string.mp_qr_*` test) in `FunHouse/composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/network/`.
- [x] Update `FunHouse/.docs/HOW_IT_WORKS.md` §8 (§4.5).
- [x] Log Phase 2 completion in §8.

### Phase 3: `FunHouse` Full Test & Multi-Target Build Verification
- [x] Run unit tests: `:composeApp:desktopTest`, `:feature:funhouse-engine-kotlin:desktopTest`, then revert the two test-dirtied `feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_*.sav.json` files (§6.2 step 2).
- [x] Compile/assemble all targets: `:composeApp:assembleDebug`, `:composeApp:compileKotlinDesktop`, `:composeApp:compileProductionExecutableKotlinWasmJs`, `:composeApp:linkDebugFrameworkIosSimulatorArm64`.
- [x] Log Phase 3 results in §8.

### Phase 4: Cross-App Compatibility Verification (`../.agents/AGENTS.md` Rule 9)
- [x] Verify `LapCounter/LapCounter` builds against `gepetto-utils:2.1.9` (Android debug, Desktop, WasmJs, iOS simulator — serialized, using the `eachDependency` scratchpad init script in §6.2 step 3, zero client edits).
- [x] Verify `LapCounter/RaceDirector` builds against `gepetto-utils:2.1.9` (Android debug, Desktop incl. `:desktopApp`, WasmJs, iOS simulator).
- [x] Verify `ToyCollection` builds against `gepetto-utils:2.1.9` (Android debug, Desktop, WasmJs, iOS simulator).
- [x] Verify `qrcodescanner` builds against `gepetto-utils:2.1.9` (`:app:assembleDebug`; currently on 2.1.7).
- [x] Delete the temporary init script and verify `git status` is clean in all other client apps (and only expected changes exist in `GepettoLabs/gepetto-utils` and `FunHouse`).
- [x] Mark line 3 in `FunHouse/.agents/TODO.txt` as `[x]` (if appropriate) and update this plan's status to **Complete — Ready for Owner Inspection**.
- [x] Log Phase 4 results in §8.

---

## 8. Living Execution Changelog

*(Append a new dated row/section after each phase or significant change. Never delete prior entries.)*

| Date | Agent / Session | Phase | Summary of Changes & Verification |
| :--- | :--- | :--- | :--- |
| 2026-12-21 | Initial Planning | Phase 0 | Created living plan after owner approved: pure-Kotlin `QrCodeView` in `gepetto-utils` (`2.1.9`), no trailing `/` on join URL, no Copy button in dialog, 21×21 black-on-white QR FAB at bottom-right of `TerminalWindow` when `NetworkStatus.Hosting`. |
| 2026-12-21 | Plan review (pre-execution) | Phase 0 | Reviewed plan against current code (no code changed). Owner decisions: FAB moved to **top-right** (`Alignment.TopEnd`); FAB **hidden when the host has no LAN address** (`MultiplayerInviteUrl.isShareableHostAddress`). Fixes: join URL is Version 5 not 4 (FH-QR-04); updated line numbers (`Expectations.kt` 87–98, `TextGamePlay.kt` 180–185, `GengameKotlin.kt` 835/859/983/1050); added LapCounter `TvBannerAd.kt` caller; full ECC-M version table, mask/format/version-info constants; non-data-class `QrCodeMatrix`; ZXing test setup (`desktopTest` `implementation(libs.zxing.core)`, `Decoder` + `QRCodeReader`, UTF-8 hint); one-step expect/actual removal (FH-QR-05); `commonTest` creation + `iosSimulatorArm64Test`; README (gepetto-utils) and `HOW_IT_WORKS.md` updates; `http://` rationale (§2.4); RaceDirector `:desktopApp`, qrcodescanner on 2.1.7; layout keeps padding-before-weight; missing imports listed; removed LaTeX formula. |
| 2026-12-21 | Second plan review (pre-execution) | Phase 0 | Audited plan against full workspace and verified ISO/IEC 18004 spec end-to-end against ZXing 3.5.4 (no app/lib code changed). Added mandatory `MultiplayerStringsTest.kt` `expectedStringKeys` update + 6-locale `Res.string.mp_qr_*` runtime test (`FH-QR-07`); added revert step for `FunHouseEngineTest` tracked `funhouse_*.sav.json` side-effect and clarified Phase 0 `git status`; replaced `ceil(moduleSize)` with `round`-snapped grid edges and `defaultMinSize(128.dp, 128.dp)` in `QrCodeView` (`FH-QR-08`); specified `data.encodeToByteArray()`, exact 15-bit Format Info & 18-bit Version Info coordinates, RS/bit endianness, penalty evaluation order, and zero-hint ZXing test; added landscape `Row` layout in `HostQrCodeDialog` so the QR square never clips (`FH-QR-09`), exact KMP preview imports, `56.dp` FAB sizing, and `rememberSaveable`; replaced bare `force` with `eachDependency` across `gepetto-utils*` KMP variants in `--init-script` (`FH-QR-10`); added live `gepetto.club/games/` bundle deployment note in §6.3. |
| 2026-12-21 | Execution | Phase 1 | Implemented `QrCodeEncoder.kt` and `commonMain` `QrCodeView.kt`; removed `expect`/`actual` `QrCodeView` declarations and deleted `androidMain/QrCodeView.kt`; added `QrCodeEncoderCommonTest.kt` (`commonTest`) and `QrCodeEncoderZxingRoundTripTest.kt` (`desktopTest` with `libs.zxing.core`); updated `../README.md` and `gradle.properties` (`VERSION_NAME=2.1.9`). Ran `./gradlew :gepetto-utils:desktopTest :gepetto-utils:testDebugUnitTest :gepetto-utils:compileKotlinWasmJs :gepetto-utils:compileTestKotlinWasmJs :gepetto-utils:compileKotlinIosArm64` (PASS; recorded `FH-QR-11` for `wasmJsBrowserTest` `FAIL_ON_PROJECT_REPOS`), `./gradlew :gepetto-utils:iosSimulatorArm64Test` (PASS), and `./gradlew publishToMavenLocal` (PASS — verified all 6 `2.1.9` Maven local folders). |
| 2026-12-21 | Execution | Phase 2 | Bumped `FunHouse/gradle/libs.versions.toml` to `gepettoUtilsVersion = "2.1.9"`; created `MultiplayerInviteUrl.kt`; added 4 `mp_qr_*` keys to all 6 `strings.xml` files and updated `MultiplayerStringsTest.kt`; created `HostQrCodeDialog.kt` (`HostQrCodeFab` + `HostQrCodeDialog` + previews); wired into `TextGamePlay.kt`; added `MultiplayerInviteUrlTest.kt`; updated `FunHouse/.docs/HOW_IT_WORKS.md` §8. |
| 2026-12-21 | Execution | Phase 3 | Ran `:composeApp:desktopTest` and `:feature:funhouse-engine-kotlin:desktopTest` (all new `MultiplayerInviteUrlTest` and `MultiplayerStringsTest` tests plus all multiplayer/network suites passed; logged pre-existing unrelated `DesktopUpdaterTest` and legacy CSV walkthrough issues as `FH-QR-12` and `FH-QR-13` and reverted `funhouse_*.sav.json`). Ran `./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop :composeApp:compileProductionExecutableKotlinWasmJs` (PASS) and `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` (PASS). |
| 2026-12-21 | Execution | Phase 4 + Layout Update | Verified all 4 other client apps against `gepetto-utils:2.1.9` (`LapCounter/LapCounter`, `LapCounter/RaceDirector` incl. `:desktopApp`, `ToyCollection`, and `qrcodescanner`) — all targets built cleanly; deleted temporary init script and verified clean client working trees. Updated `TextGamePlay` per owner feedback to use `HostQrCodeInviteBar` (invite text on left + QR FAB on right): in portrait between `TerminalWindow` and `CommandLine` (suppressing ads while hosting), and in landscape below `DirectionButtons` on the right; added `mp_qr_invite_bar_text` across all 6 locales. Re-verified `MultiplayerInviteUrlTest`, `MultiplayerStringsTest`, `:composeApp:assembleDebug`, `:composeApp:compileKotlinDesktop`, and `:composeApp:compileProductionExecutableKotlinWasmJs` (PASS; stopped final iOS framework re-link per owner instruction). Marked `FunHouse/.agents/TODO.txt` line 3 `[x]`. |

---

## 9. Bug, Blocker & Issue Register (`FH-QR-xx`)

*(Record every bug, build failure, test failure, or gotcha immediately upon discovery, with root cause and resolution so future agents do not repeat dead ends.)*

| ID | Date | Component | Symptom | Root Cause | Resolution | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `FH-QR-01` | 2026-12-21 | `FunHouse` (`WebConnectionParser`) | Trailing `/` in `../.agents/TODO.txt` (`#ip=<ip>&port=<port>/`) would break web auto-join port parsing. | `WebConnectionParser.validatePort` only allows 1–5 ASCII digits. | Omitted trailing `/` from `MultiplayerInviteUrl.buildJoinUrl` (confirmed by owner). | Resolved (Design) |
| `FH-QR-02` | 2026-12-21 | `gepetto-utils` (`GcAdaptiveScaffold`) | Passing `floatingActionButton` to `GcAdaptiveScaffold` in `TextGamePlay` would silently not render. | `GcAdaptiveScaffold` ignores `floatingActionButton` when `bottomSheetUsed == false`. | Place `HostQrCodeFab` directly inside a `Box` wrapping `TerminalWindow` in `TextGamePlay.kt` (at `Alignment.TopEnd`). | Resolved (Design) |
| `FH-QR-03` | 2026-12-21 | `gepetto-utils` (`QrCodeView`) | `QrCodeView` renders blank on Desktop, iOS, and Web. | Existing `QrCodeView` used ZXing in `androidMain` and empty `Box` stubs on Desktop/iOS/WasmJs. | Replace with pure-Kotlin ISO/IEC 18004 encoder + Compose `Canvas` in `commonMain`. | Resolved (Phase 1) |
| `FH-QR-04` | 2026-12-21 | Plan (`QrCodeEncoder` spec) | First plan version said the FunHouse join URL (~64 bytes) encodes as Version 4 (33×33). | The real URLs are 65–69 bytes; Version 4 at ECC-M holds 62 bytes. | Corrected to Version 5 (37×37) in §3.2 and §3.4; tests assert the expected size. | Resolved (Design) |
| `FH-QR-05` | 2026-12-21 | `gepetto-utils` (`QrCodeView`) | Adding `commonMain/.../QrCodeView.kt` while `androidMain/.../QrCodeView.kt` or the `expect fun` still exists fails to compile. | Both files compile to JVM class `club.gepetto.composeutils.QrCodeViewKt` ("Duplicate JVM class name"); a plain `fun` also conflicts with an `expect fun` of the same signature. | Remove the `expect`, the 3 stubs, and the Android file in the same step that adds the common file (§3.1, §7 Phase 1). | Resolved (Design) |
| `FH-QR-06` | 2026-12-21 | `FunHouse` (`TextGamePlay`) | With no LAN IPv4, the host shows `127.0.0.1`; a QR code with that address cannot work on another device. | `GengameKotlin.kt:835` falls back to `"127.0.0.1"`. | Owner decision: no LAN address → no FAB (`MultiplayerInviteUrl.isShareableHostAddress`). | Resolved (Design) |
| `FH-QR-07` | 2026-12-21 | `FunHouse` (`MultiplayerStringsTest`) | Adding `mp_qr_*` keys to `strings.xml` without updating `MultiplayerStringsTest.kt` fails `:feature:funhouse-engine-kotlin:desktopTest`. | `MultiplayerStringsTest.kt:22-56,144-158` asserts an exact set equality on all `mp_*` keys in all 6 `strings.xml` files. | Explicitly update `expectedStringKeys` in `MultiplayerStringsTest.kt` in Phase 2 (§5, §6.1, §7). | Resolved (Design) |
| `FH-QR-08` | 2026-12-21 | `gepetto-utils` (`QrCodeView`) | Drawing modules with `Size(ceil(moduleSize), ceil(moduleSize))` distorts white modules at small sizes (e.g. `TvBannerAd` `64.dp` → `1.42px` pitch, `2.0px` black rects = 41% bleed); default `Modifier` on `Canvas` collapses to `0×0`. | `ceil` expands every black module into adjacent light modules without moving grid pitch; `Canvas` has no intrinsic size. | Snap grid boundaries with `round(origin + i * moduleSize)` (`size = edge(i+1) - edge(i)`) and apply `modifier.defaultMinSize(128.dp, 128.dp)` (§3.3). | Resolved (Design) |
| `FH-QR-09` | 2026-12-21 | `FunHouse` (`HostQrCodeDialog`) | Vertical-only `AlertDialog` with `220.dp` QR code + message + URL (~508.dp total) overflows `800×480` landscape preview and `~360.dp` landscape phones, clipping the QR code inside scroll. | A partially scrolled/clipped QR code cannot be scanned by a camera. | Use a two-column `Row` (`168.dp` QR + scrollable text column) when `isSystemInLandscape()` and the `220.dp` `Column` in portrait (§4.3). | Resolved (Design) |
| `FH-QR-10` | 2026-12-21 | Gradle verification (`--init-script`) | Bare `resolutionStrategy.force("club.gepetto:gepetto-utils:2.1.9")` can miss KMP platform variant modules (`gepetto-utils-android`, `-desktop`, `-wasm-js`, `-ios*`) pulled transitively by `gcadslib`. | KMP publishes separate per-target Maven coordinates alongside the root module. | Use `resolutionStrategy.eachDependency` matching `name == "gepetto-utils" \|\| name.startsWith("gepetto-utils-")` (§6.2 step 3). | Resolved (Design) |
| `FH-QR-11` | 2026-12-21 | `gepetto-utils` (`wasmJsBrowserTest`) | `:gepetto-utils:wasmJsBrowserTest` fails at configuration of `:kotlinWasmNodeJsSetup` (`Build was configured to prefer settings repositories over project repositories but repository 'Distributions at https://nodejs.org/dist' was added by unknown code`). | `GepettoLabs/gepetto-utils/settings.gradle.kts` sets `FAIL_ON_PROJECT_REPOS` (standard for library publishing without Node/Karma execution), while Kotlin's Wasm browser test runner injects an ad-hoc project repository for Node.js download. | Per §6.2 step 1 fallback, run `:gepetto-utils:compileKotlinWasmJs :gepetto-utils:compileTestKotlinWasmJs` (while `commonTest` executes on JVM Desktop, Android unit test, and `iosSimulatorArm64Test`). | Resolved (Phase 1) |
| `FH-QR-12` | 2026-12-21 | `FunHouse` (`DesktopUpdaterTest`) | Pre-existing `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` fails at line 255 (`Expected website/version.json to exist`); all other 46/47 `:composeApp:desktopTest` tests (including all 5 new `MultiplayerInviteUrlTest` tests, `WebConnectionParserTest`, `WebUrlAutoJoinTest`, `MultiplayerWifiCheckTest`, `PlayerNameSettingsSyncTest`) pass. | `FunHouse/website/version.json` was removed/relocated outside the `FunHouse` repo in earlier `"versions"` commits prior to this task. | Pre-existing and unrelated to QR/multiplayer; per Rule R-4 and `FunHouse/.agents/AGENTS.md` scope rule, left `DesktopUpdaterTest.kt` unmodified. | Recorded (Pre-existing) |
| `FH-QR-13` | 2026-12-21 | `FunHouse` (`funhouse-engine-kotlin:desktopTest`) | 8 pre-existing game CSV/walkthrough assertions fail (`AegisQuestGameTest`, `AliceGameTest`, `IslandGameTest` ×2, `OzGameTest`, `PinocchioGameTest` ×2, `RobinHoodGameTest`); all 211 other tests — including 100% of multiplayer/network/strings suites (`MultiplayerStringsTest`, `MultiplayerHostJoinTest`, `NetworkMessageCompatTest`, `LanAddressSelectionTest`, `PlayerNameCommandTest`, `FunHouseEngineTest`) — pass. | Pre-existing CSV edits from 2026-12-19 game-fix commits (`eec0a56`, `973033a`, e.g. 4 shut ways vs 3 in `aliceplaces.csv` / `ozplaces.csv`). | Pre-existing and unrelated to QR/multiplayer; reverted `funhouse_*.sav.json` and left game tests/CSVs unmodified per Rule R-4. | Recorded (Pre-existing) |
| `FH-QR-14` | 2026-12-21 | `FunHouse` (Kotlin 2.5.0 incremental cache) | `:feature:funhouse-engine-kotlin:compileTestKotlinDesktop` failed once with `Incremental compilation failed: The following FqNames can't be derived from DirtyData.dirtyLookupSymbols: com.funhouse.shared.common.models.Settings` after `../shared/common` resource regeneration. | Kotlin 2.5.0 JVM classpath-snapshot incremental cache bug when an upstream KMP module regenerates `Res`. | Re-run with `--rerun-tasks` on `:feature:funhouse-engine-kotlin:compileTestKotlinDesktop` (or `-Pkotlin.incremental=false`). | Resolved (Phase 4) |
