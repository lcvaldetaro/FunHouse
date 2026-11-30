package com.gepetto.funhouse.models

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.funhouse.shared.common.models.Game

// iOS: Tetric is not in the iOS distribution (trademark risk on the App Store, iOS plan 4.3.C).

actual val platformOnlyGames: List<Game> = emptyList()

@Composable
actual fun PlatformOnlyGameRoot(game: Game, modifier: Modifier, onExit: () -> Unit) {}

actual fun installPlatformOnlyFiles() {}
