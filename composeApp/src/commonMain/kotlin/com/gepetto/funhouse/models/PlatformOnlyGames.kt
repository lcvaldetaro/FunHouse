package com.gepetto.funhouse.models

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.funhouse.shared.common.models.Game

// Games that are not in every distribution. Tetric is on Android, desktop and web, but not on iOS:
// the :feature:tetric module is a dependency of those platform source sets only (composeApp/build.gradle.kts),
// so its code is not in the iOS app.

/** Games added to defaultGameList on this platform. */
expect val platformOnlyGames: List<Game>

/** Draws a composable game from platformOnlyGames. */
@Composable
expect fun PlatformOnlyGameRoot(game: Game, modifier: Modifier, onExit: () -> Unit)

/** Installs the data files of platformOnlyGames. */
expect fun installPlatformOnlyFiles()
