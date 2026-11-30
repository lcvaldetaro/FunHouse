package com.gepetto.funhouse.models

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.funhouse.shared.common.models.Game

// Same on Android, desktop and web: Tetric is included (see PlatformOnlyGames.kt in commonMain).

actual val platformOnlyGames: List<Game> = listOf(tetric.utils.defaultGame)

@Composable
actual fun PlatformOnlyGameRoot(game: Game, modifier: Modifier, onExit: () -> Unit) {
    if (game == tetric.utils.defaultGame) tetric.utils.GameRoot(modifier) { onExit() }
}

actual fun installPlatformOnlyFiles() {
    tetric.utils.installFiles()
}
