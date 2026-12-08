# FunHouse Desktop Auto-Update Plan (Living Document)

**Status (Rev 2, 2026-12-08):** Phases 0–5 are complete and verified (`:composeApp:desktopTest` 10/10, engine desktop tests, local HTTP smoke test via `FUNHOUSE_UPDATE_URL`, and Android/Desktop/WasmJs/iOS Simulator compilation + non-release packaging). Ready for **Phase 6 (Owner Review & Release)**.
- **Baseline commit:** `99b6a5a` (`main` branch, `versionName = "2.1.67"`, `versionCode = "167"`).
- **Completed:** Steps `0.1` through `5.4`; `BUG-001`, `BUG-002`, and `BUG-003` fixed and verified.
- **Remaining:** Phase 6 (owner diff inspection, installer builds, upload to `https://gepetto.club/games/`, ticking `../.agents/TODO.txt`, and commit).
- **Active blocker / handoff note:** None. All changes are unstaged in the working tree per Rule R-2.

**Owner:** Luiz Valdetaro.
**Applicable rules:** `../.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).
**Path convention:** All paths in this document are relative to `~/valdetaro/FunHouse` unless prefixed with `~/` or `../`.

---

## How to Use and Maintain This Living Document

Every agent working on this feature **must** treat this file as a live state machine and handoff log:

1. **Before writing code:**
   - Read the **Status** header above, **§2 (Hard Rules & Decisions)**, the end of **§9 (Change & Progress Log)**, and all rows in **§10 (Bug & Issue Tracker)**.
   - Run the baseline check in **Step 0.1** to confirm line numbers and existing uncommitted files in the worktree before making edits.
2. **During execution:**
   - Work sequentially from the first unchecked checkbox (`- [ ]`) in **§6 (Step-by-Step Execution Checklist)**.
   - Complete the step, run its verification check, and immediately mark the checkbox `- [x]` in this file.
   - **Log every plan modification or completed phase** by appending a row to **§9 (Change & Progress Log)** and incrementing the `Rev N` counter in the **Status** header.
   - **Log every bug, build failure, test failure, or unexpected platform quirk** in **§10 (Bug & Issue Tracker)** using the next sequential ID (`BUG-004`, `BUG-005`, ...). Log the bug **even if you fix it immediately in the same step**, including symptom, root cause, fix, and files affected.
3. **When pausing, blocked, or finishing a session:**
   - Update the **Status** header at line 3 with the exact current step, what is already modified in the worktree, what passed verification, and what the next agent must do first.
   - Run the cross-platform guard check (**§7.4**) so no unintended files or staged changes are left behind.

---

## 1. Context & Goal

Desktop versions of **Lap Counter** (`~/valdetaro/LapCounter/LapCounter`), **Race Director** (`~/valdetaro/LapCounter/RaceDirector`), and **Toy Collection** (`~/valdetaro/ToyCollection`) check `version.json` on `https://gepetto.club/<folder>/version.json` at startup, prompt the user with a localized `UpdateDialog` when a newer platform build exists, download the `.dmg` (macOS Apple Silicon or Intel) or `.msi` (Windows) directly inside the JVM process to avoid macOS browser quarantine flags (`com.apple.quarantine`), strip any quarantine attribute on macOS, and launch the installer (falling back to the system browser only if direct download or launch fails).

**FunHouse Desktop** currently lacks this feature:
- `../composeApp/src/desktopMain/kotlin/Main.kt` (70 lines) performs no update check and has no TLS cipher-suite compatibility setup for `gepetto.club`.
- There is no `DesktopUpdater.kt`, `UpdateDialog.kt`, or `:composeApp:desktopTest` suite.
- `../website/version.json` (7 lines) already exists in the repository, matching the exact JSON schema used by the other three apps (`versionName`, `versionCodeMac`, `versionCodeWindows`, `urlMacIntel`, `urlMacM1`, `urlWindows`), and `.agents/TODO.txt` tracks `[ ] self-update for desktop versions`.

The goal of this plan is to bring **FunHouse Desktop** (macOS Apple Silicon, macOS Intel, and Windows) to full auto-update parity with `ToyCollection`, `LapCounter`, and `RaceDirector`, while fixing three pre-existing issues uncovered during audit (`BUG-001`, `BUG-002`, `BUG-003`).

### Out of Scope
- Android, iOS, and Web (`wasmJs`) runtime behavior (Android updates via Google Play, iOS via App Store, Web via static deployment).
- Bumping `versionCode` or `versionName` in `../gradle/libs.versions.toml` or bumping published version numbers in `website/version.json` (owner responsibility at release time).
- Ticking `../.agents/TODO.txt` (owner responsibility after reviewing all changes).

---

## 2. Hard Rules & Decisions

### 2.1 Hard Rules (from Workspace & Project `../.agents/AGENTS.md`)
- **R-1 — Desktop-only runtime scope:** Zero edits to `*/src/androidMain/`, `*/src/iosMain/`, `*/src/wasmJsMain/`, `../iosApp`, or `feature/*`. Only Desktop source/test sets (`composeApp/src/desktopMain/`, `composeApp/src/desktopTest/`), `composeApp/build.gradle.kts` (`generateCommonConfig` + `desktopTest` dependency), localized strings in `shared/common/src/commonMain/composeResources/values*/strings.xml`, `website/version.json`, and documentation (`.docs/HOW_IT_WORKS.md`, `README.md`, and this plan) may be modified.
- **R-2 — Never commit, stage, or push:** Never run `git add`, `git commit`, or `git push`. Leave all edits unstaged in the working tree for owner inspection.
- **R-3 — Logging via `GcLog` only:** Use `club.gepetto.GcLog` (`GcLog.d(...)`, `GcLog.e(throwable, "...")`) everywhere in new and modified code. Never use `println`, `System.err.println`, `android.util.Log`, or `Timber`. Note the `GcLog.e` parameter order (`Throwable` first; see `BUG-003`).
- **R-4 — Compose theming & previews:** Use `sysBackgroundColor()` and `sysForegroundColor()` from `club.gepetto.composeutils`. Wrap `UpdateDialog` in `GcTheme(darkTheme = ...)` respecting `currentSettings.forceDarkMode` / `forceLightMode` / `isSystemInDarkTheme()`. Include `@PreviewLightDark` and `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` previews wrapped in `GcTheme {}`.
- **R-5 — Localization & strict placeholders:** Add all user-facing strings to all 6 Compose resource files (`values`, `values-de`, `values-es`, `values-fr`, `values-it`, `values-pt`) under `../shared/common/src/commonMain/composeResources`. Use strict positional typed format specifiers (`%1$s`, never `%s` or `%1`). Add an automated unit test verifying formatted strings across all 6 locales contain no raw `%` (`assertFalse(text.contains("%"))`).
- **R-6 — Testing discipline:** Use `kotlin.test` (`@Test`, `assertEquals`, `assertTrue`, `assertFalse`, `assertNotNull`, `assertNull`). Restore any mutated global JVM state (`Locale.setDefault`, system properties) inside `try-finally` blocks. Clean up temporary directories in `finally`. If an existing test fails, assume new code broke it before touching any test.
- **R-7 — Build rules:** Always run `./gradlew` (never `globalsdkgradlew`, which is reserved for building release `.dmg` installers, and never plain `./gradlew assemble`, which builds release Android variants).
- **R-8 — Technical writing:** All documentation and English UI copy must follow **ASD-STE100 Simplified Technical English** and must never contain LaTeX/KaTeX syntax (`\rightarrow`, `$...$`, `\le`, etc.).

### 2.2 Architectural Decisions

| ID | Decision | Rationale |
| :--- | :--- | :--- |
| **D-1** | Place updater code in package `com.gepetto.funhouse.updater` under `../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater` (`DesktopUpdater.kt`, `UpdateDialog.kt`). | Matches FunHouse's `com.gepetto.funhouse.*` package hierarchy in `composeApp` and mirrors `com.gepetto.toydb.updater` in `ToyCollection` and `com.gepettoracedirector.updater` in `RaceDirector`. Keeps `java.net.*`, `javax.net.ssl.*`, and `java.awt.Desktop` strictly out of `commonMain`. |
| **D-2** | Default update manifest URL is `Constants.FOLDER_BASE_URL + "version.json"` (`"https://gepetto.club/games/version.json"`), with an optional test/debug override via system property `funhouse.update.url` or environment variable `FUNHOUSE_UPDATE_URL`. | `Constants.BASE_URL` is `"https://gepetto.club/"` and `Constants.NETWORK_FOLDER` is `"games"`. The override lets automated and manual desktop runs (`FUNHOUSE_UPDATE_URL=http://127.0.0.1:PORT/version.json ./gradlew :composeApp:run`) test the full update dialog and download flow locally without mutating production URLs or version numbers. |
| **D-3** | Fix `generateCommonConfig` in `../composeApp/build.gradle.kts` to emit explicit `desktopVersionCodeMac = vCode * 10 + 4` and `desktopVersionCodeWindows = vCode * 10 + 5` (plus `inputs.property("isWindows", isWindows)`), and use those constants directly in `Main.kt`. | Fixes `BUG-001` where Windows builds generated `desktopVersionCode = vCode * 10 + 5` at build time and `Main.kt` added `+ 1` again at runtime (`vCode * 10 + 6`, colliding with `webVersionCode` and mismatching `versionCodeWindows` in `../website/version.json`). Matches `ToyCollection/composeApp/build.gradle.kts`. |
| **D-4** | Fix `urlWindows` in `../website/version.json` from `"https://gepetto.club/database/funhouse.msi"` to `"https://gepetto.club/games/funhouse.msi"`. | Fixes `BUG-002` (copy-paste path from `ToyCollection`, whose network folder is `database/`, whereas FunHouse's network folder is `games/`). |
| **D-5** | Plant `GcLog.DebugTree()` first in `Main.kt` and apply the `jdk.tls.disabledAlgorithms` `TLS_RSA_*` removal before any network call, logging only with `GcLog`. | `gepetto.club` requires `TLS_RSA_*` cipher suites that JDK 21 disables by default (`BUG-003`). Planting `GcLog` first ensures even early startup diagnostics follow `../.agents/AGENTS.md` Rule 3 (no `println`). |
| **D-6** | Place unit tests in `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/updater/DesktopUpdaterTest.kt` (not `commonTest`). | `DesktopUpdaterTest` uses `com.sun.net.httpserver.HttpServer`, `java.nio.file.Files`, and `ProcessBuilder("xattr", ...)`. Keeping it in `desktopTest` avoids breaking `wasmJs` or `iosSimulatorArm64` test compilations (compare `FunHouse` iOS plan `BUG-030`). |

---

## 3. File Map (Verify Before Editing)

All line counts below were verified at commit `99b6a5a` on 2026-12-08. Note that `../.agents/TODO.txt`, `.docs/published_versions.md`, and the rename `.agents/PETER_GAME_PLAN.md -> .artifacts/PETER_GAME_PLAN.md` may already be dirty in `git status`; **do not touch or revert any pre-existing owner changes**.

| Path (relative to `~/valdetaro/FunHouse`) | Current State | Planned Change |
| :--- | :--- | :--- |
| `../website/version.json` | 7 lines (no trailing newline) | Fix `urlWindows` from `https://gepetto.club/database/funhouse.msi` to `https://gepetto.club/games/funhouse.msi` (`BUG-002`). Keep `versionName`, `versionCodeMac`, and `versionCodeWindows` unchanged. |
| `../composeApp/build.gradle.kts` | 538 lines | (1) In `generateCommonConfig` (lines 88–113), add `inputs.property("isWindows", isWindows)` and emit `desktopVersionCodeMac` (`vCode * 10 + 4`) and `desktopVersionCodeWindows` (`vCode * 10 + 5`) alongside `desktopVersionCode` (`BUG-001`). (2) In `kotlin { sourceSets { ... } }` (after `wasmJsMain`, line 253), add `val desktopTest by getting { dependencies { implementation(kotlin("test")) } }`. |
| `../shared/common/src/commonMain/composeResources/values/strings.xml` | 237 lines | Add 5 update dialog strings (`update_available_title`, `update_available_message`, `update_downloading_message`, `update_btn_update`, `update_btn_later`) before `</resources>`. |
| `../shared/common/src/commonMain/composeResources/values-de/strings.xml` | 83 lines | Add German translations of the 5 update dialog strings before `</resources>`. |
| `../shared/common/src/commonMain/composeResources/values-es/strings.xml` | 83 lines | Add Spanish translations of the 5 update dialog strings before `</resources>`. |
| `../shared/common/src/commonMain/composeResources/values-fr/strings.xml` | 83 lines | Add French translations of the 5 update dialog strings before `</resources>`. |
| `../shared/common/src/commonMain/composeResources/values-it/strings.xml` | 83 lines | Add Italian translations of the 5 update dialog strings before `</resources>`. |
| `../shared/common/src/commonMain/composeResources/values-pt/strings.xml` | 83 lines | Add Portuguese translations of the 5 update dialog strings before `</resources>`. |
| `../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater/DesktopUpdater.kt` | **New file** | `UpdateInfo`, `DesktopUpdater` (`DEFAULT_UPDATE_JSON_URL`, `resolveUpdateUrl`, OS/Apple Silicon detection, `parseUpdateInfo`, `checkForUpdates`, `resolveInstallerFileName`, `defaultDownloadsDir`, `downloadUpdateFile`, `clearMacQuarantine`, `openInstaller`, `downloadAndOpenUpdate`, `openBrowser`), and `EnabledCiphersSSLSocketFactory`. |
| `../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater/UpdateDialog.kt` | **New file** | Compose Multiplatform `UpdateDialog` using `sysBackgroundColor()`, `sysForegroundColor()`, `Res.string.update_*`, determinate/indeterminate `LinearProgressIndicator`, plus `@PreviewLightDark` and `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` previews wrapped in `GcTheme {}`. |
| `../composeApp/src/desktopMain/kotlin/Main.kt` | 70 lines | Plant `GcLog.DebugTree()` first; enable `TLS_RSA_*` in `jdk.tls.disabledAlgorithms`; fix `desktopCode` using `CommonConfig.desktopVersionCodeMac` / `desktopVersionCodeWindows` (`BUG-001`); run `DesktopUpdater.checkForUpdates()` on `Dispatchers.IO` inside `Window`'s `LaunchedEffect(Unit)`; render `UpdateDialog` wrapped in `GcTheme(darkTheme = isDark)` when ` info.isNewerThan(currentVersionCode)`. |
| `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/updater/DesktopUpdaterTest.kt` | **New file** | Unit & local-HTTP integration tests covering version comparison, JSON parsing (Mac M1, Mac Intel, Windows, unknown OS, invalid JSON), filename resolution, direct download + progress + HTTP error cleanup + macOS quarantine absence, `../website/version.json` schema/URL validation, and 6-language string placeholder verification (`assertFalse(text.contains("%"))`). |
| `../.docs/HOW_IT_WORKS.md` | 248 lines | Update §2 (Targets -> Desktop notes) and §11 (Testing) to document `DesktopUpdater` and `:composeApp:desktopTest` in ASD-STE100 Simplified Technical English. |
| `../README.md` | 133 lines | Add `:composeApp:desktopTest` to the `### Checks` table (lines 120–125). |
| `DESKTOP_AUTO_UPDATE_PLAN.md` | **This file** | Living execution plan, progress log (§9), and bug tracker (§10). |

---

## 4. Detailed Technical Specification

### 4.1 `../website/version.json` Schema & Fix (`BUG-002`)

`../website/version.json` must follow the standard Gepetto Desktop Updater JSON schema:

```json
{
  "versionName": "2.1.66",
  "versionCodeMac": 1664,
  "versionCodeWindows": 1665,
  "urlMacIntel": "https://gepetto.club/games/funhouse-intel.dmg",
  "urlMacM1": "https://gepetto.club/games/funhouse-m1.dmg",
  "urlWindows": "https://gepetto.club/games/funhouse.msi"
}
```

Invariants enforced by `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema`:
- `versionName` is non-blank.
- `versionCodeMac > 0` and ends with digit `4` (`vCode * 10 + 4`).
- `versionCodeWindows == versionCodeMac + 1` (ends with digit `5`, `vCode * 10 + 5`).
- `urlMacM1` starts with `https://gepetto.club/games/` and ends with `-m1.dmg` (`funhouse-m1.dmg`).
- `urlMacIntel` starts with `https://gepetto.club/games/` and ends with `-intel.dmg` (`funhouse-intel.dmg`).
- `urlWindows` starts with `https://gepetto.club/games/` and ends with `.msi` (`funhouse.msi`).

### 4.2 `CommonConfig` Generation in `../composeApp/build.gradle.kts` (`BUG-001`)

Update `generateCommonConfig` (lines 88–113 of `../composeApp/build.gradle.kts`) to declare `isWindows` as a Gradle task input and emit explicit Mac and Windows version code constants while keeping `desktopVersionCode` for compatibility:

```kotlin
val generateCommonConfig = tasks.register("generateCommonConfig") {
    val vName = libs.versions.versionName.get()
    val vCode = libs.versions.versionCode.get().toLong()
    val isWindows = System.getProperty("os.name").lowercase().contains("win")
    val desktopCode = if (isWindows) vCode * 10 + 5 else vCode * 10 + 4
    val outputDir = layout.buildDirectory.dir("generated/commonConfig/kotlin").get().asFile
    val outputFile = File(outputDir, "com/gepetto/gamescollection/CommonConfig.kt")

    inputs.property("versionName", vName)
    inputs.property("versionCode", vCode)
    inputs.property("isWindows", isWindows)
    outputs.dir(outputDir)

    doLast {
        outputFile.parentFile.mkdirs()
        outputFile.writeText("""
            package com.gepetto.gamescollection

            object CommonConfig {
                const val versionName = "$vName"
                const val desktopVersionCodeMac = ${vCode * 10 + 4}L
                const val desktopVersionCodeWindows = ${vCode * 10 + 5}L
                const val desktopVersionCode = ${desktopCode}L
                const val webVersionCode = ${vCode * 10 + 6}L
                const val iosVersionCode = ${vCode * 10 + 7}L
            }
        """.trimIndent())
    }
}
```

And in `kotlin { sourceSets { ... } }` of `../composeApp/build.gradle.kts` (right after `wasmJsMain`, line 253), register `desktopTest`:

```kotlin
        val desktopTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
```

### 4.3 Localized String Resources (6 Languages)

Add these exact 5 entries to each `shared/common/src/commonMain/composeResources/values*/strings.xml` before `</resources>`. Every parameterized string uses `%1$s` (strict positional typed specifier, `../.agents/AGENTS.md` §6):

1. **English (`values/strings.xml`, ASD-STE100 compliant):**
   ```xml
       <string name="update_available_title">Update Available</string>
       <string name="update_available_message">A new version of Gepetto Club Fun House (v%1$s) is available. Do you want to download it now?</string>
       <string name="update_downloading_message">Downloading update (v%1$s)&#8230;</string>
       <string name="update_btn_update">Update</string>
       <string name="update_btn_later">Later</string>
   ```
2. **German (`values-de/strings.xml`):**
   ```xml
       <string name="update_available_title">Update verfügbar</string>
       <string name="update_available_message">Eine neue Version von Gepetto Club Fun House (v%1$s) ist verfügbar. Möchten Sie sie jetzt herunterladen?</string>
       <string name="update_downloading_message">Update wird heruntergeladen (v%1$s)&#8230;</string>
       <string name="update_btn_update">Aktualisieren</string>
       <string name="update_btn_later">Später</string>
   ```
3. **Spanish (`values-es/strings.xml`):**
   ```xml
       <string name="update_available_title">Actualización disponible</string>
       <string name="update_available_message">Una nueva versión de Gepetto Club Fun House (v%1$s) está disponible. ¿Desea descargarla ahora?</string>
       <string name="update_downloading_message">Descargando actualización (v%1$s)&#8230;</string>
       <string name="update_btn_update">Actualizar</string>
       <string name="update_btn_later">Más tarde</string>
   ```
4. **French (`values-fr/strings.xml`):**
   ```xml
       <string name="update_available_title">Mise à jour disponible</string>
       <string name="update_available_message">Une nouvelle version de Gepetto Club Fun House (v%1$s) est disponible. Voulez-vous la télécharger maintenant ?</string>
       <string name="update_downloading_message">Téléchargement de la mise à jour (v%1$s)&#8230;</string>
       <string name="update_btn_update">Mettre à jour</string>
       <string name="update_btn_later">Plus tard</string>
   ```
5. **Italian (`values-it/strings.xml`):**
   ```xml
       <string name="update_available_title">Aggiornamento disponibile</string>
       <string name="update_available_message">È disponibile una nuova versione di Gepetto Club Fun House (v%1$s). Vuoi scaricarla ora?</string>
       <string name="update_downloading_message">Scaricamento aggiornamento (v%1$s)&#8230;</string>
       <string name="update_btn_update">Aggiorna</string>
       <string name="update_btn_later">Più tardi</string>
   ```
6. **Portuguese (`values-pt/strings.xml`):**
   ```xml
       <string name="update_available_title">Atualização Disponível</string>
       <string name="update_available_message">Uma nova versão do Gepetto Club Fun House (v%1$s) está disponível. Deseja baixar agora?</string>
       <string name="update_downloading_message">Baixando atualização (v%1$s)&#8230;</string>
       <string name="update_btn_update">Atualizar</string>
       <string name="update_btn_later">Mais tarde</string>
   ```

*(Note: Do **not** duplicate these in `shared/common/src/androidMain/res/values*/strings.xml`; those files hold only 7 legacy Android string IDs, and `UpdateDialog` is compiled exclusively in `../composeApp/src/desktopMain` using Compose Multiplatform `Res.string.*` from `com.funhouse.shared.common.generated.resources`.)*

### 4.4 `DesktopUpdater.kt` (`../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater/DesktopUpdater.kt`)

Key requirements and improvements over the older copies in `ToyCollection` / `LapCounter`:
- **URL constants & override (`D-2`):**
  - `const val UPDATE_URL_SYS_PROP = "funhouse.update.url"`
  - `const val UPDATE_URL_ENV_VAR = "FUNHOUSE_UPDATE_URL"`
  - `val DEFAULT_UPDATE_JSON_URL: String = "${Constants.FOLDER_BASE_URL}version.json"` (`"https://gepetto.club/games/version.json"`)
  - `fun resolveUpdateUrl(): String` checks `System.getProperty(UPDATE_URL_SYS_PROP)?.trim()?.takeIf { it.isNotEmpty() }`, then `System.getenv(UPDATE_URL_ENV_VAR)?.trim()?.takeIf { it.isNotEmpty() }`, then `DEFAULT_UPDATE_JSON_URL`.
- **Platform & architecture detection:**
  - `isMac()`: `System.getProperty("os.name").orEmpty().lowercase().contains("mac")`
  - `isWindows()`: `System.getProperty("os.name").orEmpty().lowercase().contains("win")`
  - `isAppleSilicon()`: returns `false` if `!isMac()`; returns `true` if `os.arch` contains `aarch64` or `arm64`; otherwise runs `sysctl -n hw.optional.arm64` and checks `output == "1"` so an Intel JVM running under Rosetta 2 on Apple Silicon still downloads the native `funhouse-m1.dmg` installer!
- **TLS cipher compatibility (`BUG-003`):**
  - Provide `fun ensureLegacyTlsCiphersAllowed()` on `DesktopUpdater` (called from `Main.kt` at startup and idempotently before opening `HttpsURLConnection` in `DesktopUpdater`) that removes `TLS_RSA_*` tokens from `java.security.Security.getProperty("jdk.tls.disabledAlgorithms")` and logs via `GcLog.d` / `GcLog.e(e, ...)`.
  - Wrap `HttpsURLConnection.sslSocketFactory` in `EnabledCiphersSSLSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())` enabling `TLS_RSA_WITH_AES_*`, `TLS_ECDHE_*`, and `TLS_AES_*`.
- **JSON parsing (`parseUpdateInfo`):**
  - Uses `kotlinx.serialization.json.Json` (already in `commonMain` dependencies).
  - Selects `versionCodeMac` + (`urlMacM1` when `isMacM1` else `urlMacIntel`) on macOS, or `versionCodeWindows` + `urlWindows` on Windows.
  - Returns `UpdateInfo(versionName, versionCode, downloadUrl)` only when `versionName.isNotBlank()`, `versionCode > 0`, and `downloadUrl.isNotBlank()`; otherwise `null`.
- **Network check (`checkForUpdates(updateUrl: String = resolveUpdateUrl()): UpdateInfo?`):**
  - `connectTimeout = 5000`, `readTimeout = 5000`, `instanceFollowRedirects = true`, `GET`, `User-Agent: FunHouse-DesktopUpdater`.
  - Disconnects `HttpURLConnection` in `finally`.
  - Never throws: logs failures with `GcLog.d` (non-200 HTTP status) or `GcLog.e(e, "DesktopUpdater: Error checking for updates")` and returns `null` so offline play is unaffected.
- **Installer filename fallback (`resolveInstallerFileName`):**
  - Extracts filename from URI path (stripping query string), falling back to `"funhouse.dmg"` on macOS or `"funhouse.msi"` on Windows.
- **Direct JVM download (`downloadUpdateFile`):**
  - Downloads into `targetDir` (default `~/Downloads` if writable directory, else `java.io.tmpdir`) via `$fileName.part`.
  - `connectTimeout = 15000`, `readTimeout = 60000`, `instanceFollowRedirects = true`.
  - Reports progress (`0f..1f`, or `null` when `contentLengthLong <= 0`), throttling intermediate callbacks to `>= 0.01f` steps so Compose does not recompose thousands of times on large `.dmg`/`.msi` files, and always emitting `1f` on completion.
  - Atomically replaces `targetFile` (`delete` + `renameTo`, falling back to `copyTo(..., overwrite = true)` + `delete`).
  - Deletes any partial `$fileName.part` file in `catch` / `finally` on failure so broken `.part` files never accumulate in `~/Downloads`.
  - Calls `clearMacQuarantine(targetFile)` (`xattr -d com.apple.quarantine <path>`) on macOS.
- **Launching installer & fallback (`openInstaller`, `downloadAndOpenUpdate`, `openBrowser`):**
  - macOS: `clearMacQuarantine(installerFile)` then `ProcessBuilder("open", installerFile.absolutePath).start()`.
  - Windows: `ProcessBuilder("msiexec", "/i", installerFile.absolutePath).start()` for `.msi`, else `Desktop.getDesktop().open(installerFile)` / `cmd /c start "" <path>`.
  - `downloadAndOpenUpdate`: downloads and opens installer; if either step returns `null`/`false`, calls `openBrowser(downloadUrl)` as a safe fallback.
  - All exceptions logged with `GcLog.e(e, "DesktopUpdater: ...")` (`Throwable` first!).

### 4.5 `UpdateDialog.kt` (`../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater/UpdateDialog.kt`)

- Signature:
  ```kotlin
  @Composable
  fun UpdateDialog(
      newVersionName: String,
      isDownloading: Boolean = false,
      downloadProgress: Float? = null,
      onDismiss: () -> Unit,
      onConfirm: () -> Unit,
      modifier: Modifier = Modifier
  )
  ```
- Styling (`../.agents/AGENTS.md` §4):
  - `val textColor = sysForegroundColor()`
  - `AlertDialog` with `modifier = modifier.border(width = 2.dp, color = textColor, shape = MaterialTheme.shapes.medium)`, `containerColor = sysBackgroundColor()`, `onDismissRequest = { if (!isDownloading) onDismiss() }`.
  - Uses `Res.string.update_available_title`, `Res.string.update_available_message`, `Res.string.update_downloading_message`, `Res.string.update_btn_update`, `Res.string.update_btn_later` from `com.funhouse.shared.common.generated.resources.*`.
  - Shows determinate `LinearProgressIndicator(progress = { downloadProgress }, modifier = Modifier.fillMaxWidth())` when `isDownloading && downloadProgress != null`, or indeterminate `LinearProgressIndicator(modifier = Modifier.fillMaxWidth())` when `isDownloading && downloadProgress == null`.
  - Hides confirm/dismiss buttons while `isDownloading == true`.
- Previews (`../.agents/AGENTS.md` §4):
  - `UpdateDialogPromptPreview` and `UpdateDialogDownloadingPreview`, each annotated with `@PreviewLightDark` and `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` and wrapped in `GcTheme { ... }`.

### 4.6 `Main.kt` Startup & Window Wiring (`../composeApp/src/desktopMain/kotlin/Main.kt`)

1. At the top of `main()`:
   - Call `GcLog.plant(GcLog.DebugTree())` **once** (remove the later duplicate call that was on line 51!).
   - Call `DesktopUpdater.ensureLegacyTlsCiphersAllowed()`.
2. Compute `desktopCode` without double-incrementing Windows (`BUG-001`):
   ```kotlin
   val isWindows = DesktopUpdater.isWindows()
   val desktopCode = if (isWindows) {
       com.gepetto.gamescollection.CommonConfig.desktopVersionCodeWindows
   } else {
       com.gepetto.gamescollection.CommonConfig.desktopVersionCodeMac
   }
   ```
3. Inside `Window(...) { ... }`:
   - Hold `updateInfo`, `showUpdateDialog`, `isDownloadingUpdate`, `downloadProgress` in `remember { mutableStateOf(...) }` + `val coroutineScope = rememberCoroutineScope()`.
   - In `LaunchedEffect(Unit)`:
     ```kotlin
     val info = withContext(Dispatchers.IO) {
         DesktopUpdater.checkForUpdates()
     }
     val currentVersionCode = GcAppInfo.versionCode ?: desktopCode
     if (info != null && info.isNewerThan(currentVersionCode)) {
         updateInfo = info
         showUpdateDialog = true
     }
     ```
   - Render `MainView()` as before.
   - Immediately after `MainView()`, if `showUpdateDialog && updateInfo != null`, compute `isDark`:
     ```kotlin
     val isSystemDark = isSystemInDarkTheme()
     val isDark = when {
         com.funhouse.shared.common.models.currentSettings.forceDarkMode -> true
         com.funhouse.shared.common.models.currentSettings.forceLightMode -> false
         else -> isSystemDark
     }
     GcTheme(darkTheme = isDark) {
         UpdateDialog(
             newVersionName = updateInfo!!.versionName,
             isDownloading = isDownloadingUpdate,
             downloadProgress = downloadProgress,
             onDismiss = {
                 if (!isDownloadingUpdate) {
                     showUpdateDialog = false
                 }
             },
             onConfirm = {
                 val targetUrl = updateInfo!!.downloadUrl
                 isDownloadingUpdate = true
                 downloadProgress = null
                 coroutineScope.launch {
                     withContext(Dispatchers.IO) {
                         DesktopUpdater.downloadAndOpenUpdate(targetUrl) { progress ->
                             downloadProgress = progress
                         }
                     }
                     isDownloadingUpdate = false
                     showUpdateDialog = false
                 }
             }
         )
     }
     ```

---

## 5. Test Plan (`DesktopUpdaterTest.kt`)

Create `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/updater/DesktopUpdaterTest.kt` using `kotlin.test` with the following 10 test methods:

1. `testUpdateInfoIsNewerThan` — verifies `isNewerThan` returns `true` for higher `versionCode` and `false` for equal or lower `versionCode`.
2. `testParseUpdateInfoForMacM1` — verifies `isMac = true, isWindows = false, isMacM1 = true` parses `versionCodeMac` and `urlMacM1` (`funhouse-m1.dmg`).
3. `testParseUpdateInfoForMacIntel` — verifies `isMac = true, isWindows = false, isMacM1 = false` parses `versionCodeMac` and `urlMacIntel` (`funhouse-intel.dmg`).
4. `testParseUpdateInfoForWindows` — verifies `isMac = false, isWindows = true, isMacM1 = false` parses `versionCodeWindows` and `urlWindows` (`funhouse.msi`).
5. `testParseUpdateInfoInvalidOrIncompleteJson` — verifies malformed JSON, unknown OS (`isMac = false, isWindows = false`), `versionCode = 0`, blank `versionName`, or blank URL all return `null` without throwing.
6. `testResolveInstallerFileName` — verifies filename extraction from clean `.dmg`/`.msi` URLs, URLs with query parameters (`?v=123`), and fallback when path has no filename (`funhouse.dmg` / `funhouse.msi`).
7. `testResolveUpdateUrlSystemPropertyOverride` — sets `System.setProperty(DesktopUpdater.UPDATE_URL_SYS_PROP, "http://127.0.0.1:18080/version.json")` inside `try-finally` (restoring previous property value in `finally`) and verifies `DesktopUpdater.resolveUpdateUrl()`.
8. `testCheckForUpdatesAndDownloadUpdateFileWithoutQuarantine` — starts an embedded `com.sun.net.httpserver.HttpServer` on `127.0.0.1:0` serving both `/games/version.json` and `/games/funhouse-m1.dmg` (plus a `/games/missing.dmg` 404 endpoint):
   - Verifies `DesktopUpdater.checkForUpdates("http://127.0.0.1:$port/games/version.json")` returns expected `UpdateInfo` for the current host OS.
   - Verifies `DesktopUpdater.downloadUpdateFile(...)` into a `Files.createTempDirectory(...)` folder writes exact bytes, reports progress ending in `1f`, leaves no `.part` file behind, and on macOS (`DesktopUpdater.isMac()`) has no `com.apple.quarantine` extended attribute (`xattr`).
   - Verifies downloading `/games/missing.dmg` (HTTP 404) returns `null` and leaves neither a target file nor a `.part` file in `tempDir`.
   - Stops `HttpServer` and deletes `tempDir` in `finally`.
9. `testParseUpdateInfoWebsiteFileMatchesSchema` — locates `../website/version.json` (checking `website/version.json`, `../website/version.json`, `FunHouse/website/version.json`), asserts the file exists (`assertNotNull(websiteFile)`), and verifies Mac M1, Mac Intel, and Windows `UpdateInfo` all parse with `versionCodeWindows == versionCodeMac + 1` and all three URLs starting with `"https://gepetto.club/games/"` and ending with `"-m1.dmg"`, `"-intel.dmg"`, and `".msi"` respectively.
10. `testLocalizedUpdateStringsHaveNoRawPercentPlaceholders` — iterates over `listOf(Locale.ENGLISH, Locale.GERMAN, Locale("es"), Locale.FRENCH, Locale.ITALIAN, Locale("pt"))` inside `try { ... } finally { Locale.setDefault(originalLocale) }`, formats `getString(Res.string.update_available_title)`, `getString(Res.string.update_available_message, "2.1.68")`, `getString(Res.string.update_downloading_message, "2.1.68")`, `getString(Res.string.update_btn_update)`, and `getString(Res.string.update_btn_later)` inside `kotlinx.coroutines.runBlocking`, and asserts `assertTrue(text.isNotBlank())`, `assertFalse(text.contains("%"))`, and `assertTrue(message.contains("2.1.68"))` for every language (`../.agents/AGENTS.md` §5 & §6).

---

## 6. Step-by-Step Execution Checklist

Tick each box (`[x]`) immediately after completing and verifying that step.

### Phase 0 — Pre-Flight Verification
- [x] **0.1 Verify baseline worktree & line counts:** Run `git status --porcelain` and `wc -l` on the files in §3 from `~/valdetaro/FunHouse`. Record any pre-existing dirty files so you do not revert or disturb them. Confirm `HEAD` or log any drift in §9.

### Phase 1 — Build Config, Website Manifest & Localized Resources
- [x] **1.1 Fix `../website/version.json` (`BUG-002`):** Change `"urlWindows"` from `"https://gepetto.club/database/funhouse.msi"` to `"https://gepetto.club/games/funhouse.msi"`. Do **not** change `versionName`, `versionCodeMac`, or `versionCodeWindows`.
- [x] **1.2 Fix `CommonConfig` & add `desktopTest` in `../composeApp/build.gradle.kts` (`BUG-001`):**
  - Update `generateCommonConfig` per §4.2 (`inputs.property("isWindows", isWindows)`, `desktopVersionCodeMac`, `desktopVersionCodeWindows`).
  - Add `val desktopTest by getting { dependencies { implementation(kotlin("test")) } }` inside `kotlin { sourceSets { ... } }`.
  - Verify task generation with `./gradlew :composeApp:generateCommonConfig` and inspect `../composeApp/build/generated/commonConfig/kotlin/com/gepetto/gamescollection/CommonConfig.kt`.
- [x] **1.3 Add localized update strings to all 6 languages:** Add the 5 `update_*` string resources from §4.3 to `values`, `values-de`, `values-es`, `values-fr`, `values-it`, and `values-pt` under `../shared/common/src/commonMain/composeResources`. Verify resource generation with `./gradlew :shared:common:generateComposeResClass`.

### Phase 2 — Desktop Updater & UI Implementation
- [x] **2.1 Create `DesktopUpdater.kt`:** Write `../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater/DesktopUpdater.kt` per §4.4. Double-check zero `println` calls and `Throwable`-first argument order on every `GcLog.e(e, ...)` call.
- [x] **2.2 Create `UpdateDialog.kt`:** Write `../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater/UpdateDialog.kt` per §4.5, including `sysBackgroundColor()`, `sysForegroundColor()`, determinate/indeterminate progress bar, and `@PreviewLightDark` + `@Preview(name = "Landscape", widthDp = 800, heightDp = 480)` previews wrapped in `GcTheme {}`.
- [x] **2.3 Wire startup check & dialog in `Main.kt`:** Update `../composeApp/src/desktopMain/kotlin/Main.kt` per §4.6 (single `GcLog.plant(GcLog.DebugTree())` at start of `main()`, `DesktopUpdater.ensureLegacyTlsCiphersAllowed()`, `CommonConfig.desktopVersionCodeWindows` / `desktopVersionCodeMac`, `LaunchedEffect(Unit)` update check on `Dispatchers.IO`, and theme-aware `GcTheme(darkTheme = isDark) { UpdateDialog(...) }`).
- [x] **2.4 Verify Desktop Kotlin compilation:** Run `./gradlew :composeApp:compileKotlinDesktop` and fix any compiler warnings or errors (logging any bugs in §10).

### Phase 3 — Automated Unit & Integration Tests
- [x] **3.1 Create `DesktopUpdaterTest.kt`:** Write `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/updater/DesktopUpdaterTest.kt` implementing all 10 tests specified in §5.
- [x] **3.2 Run `:composeApp:desktopTest`:** Execute `./gradlew :composeApp:desktopTest --rerun-tasks` and confirm all 10 tests pass.
- [x] **3.3 Run existing engine desktop tests & clean transient save files:** Execute `./gradlew :feature:funhouse-engine-kotlin:desktopTest :feature:wander-engine-kotlin:desktopTest`. Check `git status --porcelain -- feature/shared/common/src/commonMain/composeResources/files/funhouse/` and restore any mutated `funhouse_*.sav.json` files (`HOW_IT_WORKS.md` §11).

### Phase 4 — Local End-to-End Smoke Verification on Desktop
- [x] **4.1 Smoke-test live startup update dialog via `FUNHOUSE_UPDATE_URL`:**
  - Start a temporary local Python HTTP server (`python3`) on an ephemeral localhost port serving a temporary directory outside the repo (e.g. `/tmp/fh_update_smoke`) containing a mock `version.json` with `"versionName": "9.9.99"`, `"versionCodeMac": 99994`, `"versionCodeWindows": 99995`, and URLs pointing to `http://127.0.0.1:<port>/funhouse-m1.dmg` / `funhouse-intel.dmg` / `funhouse.msi`.
  - Launch `FUNHOUSE_UPDATE_URL="http://127.0.0.1:<port>/version.json" ./gradlew :composeApp:run`, confirm in logs/HTTP access log that `GET /version.json` returns `200` and the app starts cleanly without exceptions, then terminate the app, stop the Python HTTP server, and delete `/tmp/fh_update_smoke`.

### Phase 5 — Documentation, Multi-Target Build Check & Guard Audit
- [x] **5.1 Update `../.docs/HOW_IT_WORKS.md` and `README.md`:**
  - In `../.docs/HOW_IT_WORKS.md` §2 (Desktop row / notes) and §11 (Testing), document `DesktopUpdater` (`https://gepetto.club/games/version.json`, `website/version.json`, direct `.dmg`/`.msi` download with macOS quarantine removal) and `:composeApp:desktopTest` in ASD-STE100 Simplified Technical English (no LaTeX).
  - In `../README.md` `### Checks` table, add `:composeApp:desktopTest`.
- [x] **5.2 Multi-target compilation & debug assembly check (`../.agents/AGENTS.md` §9):**
  - Run `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs compileKotlinIosSimulatorArm64`.
  - Run `./gradlew :composeApp:assembleDebug :composeApp:desktopJar :composeApp:wasmJsBrowserDevelopmentWebpack`.
  - Confirm every target compiles and packages cleanly without running plain `./gradlew assemble`.
- [x] **5.3 Cross-platform guard check (§7.4):** Run `git status --porcelain` and `git diff --cached` to verify only allowed files were touched and nothing is staged.
- [x] **5.4 Finalize living plan status:** Update the **Status** header, **§9 Change & Progress Log**, and **§10 Bug & Issue Tracker** so the owner has a complete record.

### Phase 6 — Owner Review & Release (Owner Only — Agent Must Not Execute)
- [ ] **6.1 [OWNER]** Inspect unstaged diff, bump `versionCode` / `versionName` in `../gradle/libs.versions.toml` when ready to release, build installers (`./globalsdkgradlew :composeApp:packageDmg`, `./globalsdkgradlew_intel :composeApp:packageDmg`, `gradlew.bat :composeApp:packageMsi`), upload installers and updated `website/version.json` to `https://gepetto.club/games/`, tick `.agents/TODO.txt`, move plan to `.artifacts/` if desired, and commit.

---

## 7. Verification Commands Reference

Run all commands from `~/valdetaro/FunHouse`:

### 7.1 Unit & Integration Tests
```bash
./gradlew :composeApp:desktopTest --rerun-tasks
./gradlew :feature:funhouse-engine-kotlin:desktopTest :feature:wander-engine-kotlin:desktopTest
git status --porcelain -- feature/shared/common/src/commonMain/composeResources/files/funhouse/
git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/
```
*(Run `git checkout` on `funhouse/` only if `git status` confirms the engine test rewrote `funhouse_*.sav.json`.)*

### 7.2 Multi-Target Compilation & Non-Release Assembly
```bash
./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs compileKotlinIosSimulatorArm64
./gradlew :composeApp:assembleDebug :composeApp:desktopJar :composeApp:wasmJsBrowserDevelopmentWebpack
```

### 7.3 Logging & Placeholder Hygiene Audit
```bash
grep -rn "println" composeApp/src/desktopMain/
grep -rn "update_" shared/common/src/commonMain/composeResources/values*/strings.xml
```
Expected:
- Zero `println` / `System.err.println` lines in `../composeApp/src/desktopMain`.
- Exactly 5 `update_*` entries in each of the 6 `values*/strings.xml` files (30 lines total), using `%1$s` in `update_available_message` and `update_downloading_message`.

### 7.4 Cross-Platform Guard Check (Mandatory Before Ending Any Session)
```bash
git status --porcelain
git diff --cached --name-only
```
Every modified or untracked file created by this plan must belong to this allow-list (apart from pre-existing owner edits noted in Step 0.1):
- `DESKTOP_AUTO_UPDATE_PLAN.md`
- `../.docs/HOW_IT_WORKS.md`
- `../README.md`
- `../website/version.json`
- `../composeApp/build.gradle.kts`
- `../composeApp/src/desktopMain/kotlin/Main.kt`
- `../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater/DesktopUpdater.kt`
- `../composeApp/src/desktopMain/kotlin/com/gepetto/funhouse/updater/UpdateDialog.kt`
- `../composeApp/src/desktopTest/kotlin/com/gepetto/funhouse/updater/DesktopUpdaterTest.kt`
- `shared/common/src/commonMain/composeResources/values{,-de,-es,-fr,-it,-pt}/strings.xml`

`git diff --cached --name-only` **must be empty** (Rule R-2).

---

## 8. Recovery & Handoff Protocol for Subsequent Agents

If you are picking up this plan mid-execution:
1. Check `git status --porcelain` and `git diff` in `~/valdetaro/FunHouse`.
2. Compare the working tree against the ticked `[x]` items in **§6** and the latest row in **§9**.
3. Re-run `./gradlew :composeApp:compileKotlinDesktop :composeApp:desktopTest` to establish current health before continuing with the first unchecked `- [ ]` step.
4. If you encounter an unexpected failure or need to adjust any design detail in §4, **do not silently deviate**: update §4, log the change in §9, and log any bug in §10.

---

## 9. Change & Progress Log

| Date | Session / Agent | Rev | Steps | Summary | Files Touched |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 2026-12-08 | Planning session | Rev 1 | — | Audited `FunHouse`, `LapCounter`, `RaceDirector`, `ToyCollection`, and `GepettoLabs` at HEAD `99b6a5a`. Confirmed FunHouse Desktop has `../website/version.json` but no updater code. Identified `BUG-001`..`BUG-003` and authored this living execution plan. No app source files changed yet. | `DESKTOP_AUTO_UPDATE_PLAN.md` |
| 2026-12-08 | Execution session | Rev 2 | 0.1–5.4 | Executed Phases 0–5: noted owner's pre-existing `../website/version.json` bump to `2.1.67` (`1674`/`1675`), fixed `urlWindows` (`BUG-002`), added `desktopVersionCodeMac`/`desktopVersionCodeWindows` + `desktopTest` (`BUG-001`), localized 5 update strings across 6 languages, implemented `DesktopUpdater.kt` + `UpdateDialog.kt` + `Main.kt` (`BUG-003`), passed all 10 `DesktopUpdaterTest` cases, passed `:feature:funhouse-engine-kotlin:desktopTest` & `:feature:wander-engine-kotlin:desktopTest` (and restored transient `funhouse_*.sav.json`), passed live `FUNHOUSE_UPDATE_URL` smoke test, updated `.docs/HOW_IT_WORKS.md` and `README.md`, and verified Android/Desktop/WasmJs/iOS Simulator compilation and debug/dev packaging. | `../website/version.json`, `composeApp/build.gradle.kts`, `shared/common/src/commonMain/composeResources/values*/strings.xml`, `composeApp/src/desktopMain/kotlin/Main.kt`, `DesktopUpdater.kt`, `UpdateDialog.kt`, `DesktopUpdaterTest.kt`, `.docs/HOW_IT_WORKS.md`, `README.md`, `DESKTOP_AUTO_UPDATE_PLAN.md` |

---

## 10. Bug & Issue Tracker

Log **every** bug discovered before or during execution here (even if fixed in the same step). Never delete rows; update their `Status` column (`Open` -> `Fixed in Step X.Y` -> `Verified`).

| ID | Found | Severity | Area | Symptom & Root Cause | Resolution / Planned Fix | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `BUG-001` | 2026-12-08 (Plan audit) | High | Versioning (`../build.gradle.kts` + `Main.kt`) | On Windows builds, `generateCommonConfig` (`composeApp/build.gradle.kts:92`) already sets `CommonConfig.desktopVersionCode = vCode * 10 + 5` (and omits `isWindows` from Gradle task `inputs`), and then `Main.kt:40` adds `+ 1` again when `!isMac`, yielding `GcAppInfo.versionCode = vCode * 10 + 6` (the Web version code, e.g. `1676` instead of `1675`). That displays the wrong build number on Windows and breaks exact version comparisons against `versionCodeWindows` (`1675`). | Emit explicit `desktopVersionCodeMac = vCode * 10 + 4` and `desktopVersionCodeWindows = vCode * 10 + 5` (plus `inputs.property("isWindows", isWindows)`) in `generateCommonConfig`, and select between them directly in `Main.kt` (§4.2, §4.6; Steps 1.2 & 2.3). | Verified (Fixed in Steps 1.2 & 2.3) |
| `BUG-002` | 2026-12-08 (Plan audit) | High | Manifest (`../website/version.json`) | `website/version.json:7` sets `"urlWindows": "https://gepetto.club/database/funhouse.msi"`, pointing to Toy Collection's `/database/` folder instead of FunHouse's `/games/` folder (`Constants.NETWORK_FOLDER = "games"`), which would 404 on Windows updates. | Change `urlWindows` in `../website/version.json` to `"https://gepetto.club/games/funhouse.msi"` and enforce `/games/` prefix for all three URLs in `DesktopUpdaterTest.testParseUpdateInfoWebsiteFileMatchesSchema` (§4.1, §5; Steps 1.1 & 3.1). | Verified (Fixed in Steps 1.1 & 3.1) |
| `BUG-003` | 2026-12-08 (Plan audit) | High | TLS & Logging (`Main.kt`, `DesktopUpdater.kt`) | (1) `gepetto.club` negotiates `TLS_RSA_*` cipher suites disabled by default in JDK 21's `jdk.tls.disabledAlgorithms`; unlike `LapCounter`, `RaceDirector`, and `ToyCollection`, `FunHouse` `Main.kt` had no `jdk.tls.disabledAlgorithms` override, which causes `SSLHandshakeException` when fetching `https://gepetto.club/games/version.json`. (2) In `club.gepetto:gclog:0.1.2`, `GcLog.e` takes `(t: Throwable, message: String, vararg args: Any?)`; passing `(message, e)` binds `e` to unused format `vararg args` and drops the stack trace. | Add `DesktopUpdater.ensureLegacyTlsCiphersAllowed()` + `EnabledCiphersSSLSocketFactory`, plant `GcLog.DebugTree()` first in `Main.kt`, and pass `Throwable` first in all `GcLog.e(e, "...")` calls (§4.4, §4.6; Steps 2.1 & 2.3). | Verified (Fixed in Steps 2.1 & 2.3) |
