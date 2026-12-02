@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.funhouse.shared.common.jni

import club.gepetto.GcLog
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionMixWithOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.Foundation.NSBundle
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * Game sounds on iOS. The mp3 files are the Android ones (shared/common/src/androidMain/res/raw):
 * iosApp/project.yml copies them into the app bundle, so there is only one copy in the repository.
 * Same behaviour as AndroidSoundPlayer: one player per sound, play() continues a sound that is
 * already playing and restarts a finished one, haltBicycle() pauses.
 */
private object IosSoundPlayer {
    // Created on first use, on the main thread. A null value means the file is missing (logged once).
    private val players = mutableMapOf<String, AVAudioPlayer?>()
    private var sessionReady = false

    // Playback (as Android's music stream) so sounds are heard with the silent switch on;
    // MixWithOthers so the game does not stop the user's music.
    private fun prepareSession() {
        if (sessionReady) return
        sessionReady = true
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, AVAudioSessionCategoryOptionMixWithOthers, null)
        session.setActive(true, null)
    }

    private fun player(name: String): AVAudioPlayer? = players.getOrPut(name) {
        prepareSession()
        val url = NSBundle.mainBundle.URLForResource(name, "mp3")
        if (url == null) {
            GcLog.e("IosSoundPlayer: $name.mp3 is not in the app bundle")
            null
        } else {
            AVAudioPlayer(contentsOfURL = url, error = null).also { it.prepareToPlay() }
        }
    }

    // Games call the sound functions from their own threads: run on the main queue, which also
    // keeps the players map single-threaded.
    fun play(name: String) = dispatch_async(dispatch_get_main_queue()) { player(name)?.play() }

    fun pause(name: String) = dispatch_async(dispatch_get_main_queue()) {
        if (players.containsKey(name)) players[name]?.pause()
    }
}

actual fun playBicycle() = IosSoundPlayer.play("bicycle")
actual fun haltBicycle() = IosSoundPlayer.pause("bicycle")
actual fun playCoin() = IosSoundPlayer.play("coin")
actual fun playBell() = IosSoundPlayer.play("bell")
actual fun playJackpot() = IosSoundPlayer.play("jackpot")
actual fun playJackpotBigger() = IosSoundPlayer.play("jackpotbigger")
actual fun playJackpotMusic() = IosSoundPlayer.play("jackpotmusic")
actual fun playTennisBall() = IosSoundPlayer.play("tennisball")
actual fun playFlip() = IosSoundPlayer.play("flipcard")
actual fun playChip() = IosSoundPlayer.play("chips")
actual fun playBump() = IosSoundPlayer.play("bumperhit")
actual fun playBoing() = IosSoundPlayer.play("boing")
// Same file as Android (dice.mp3 is not used there either).
actual fun playDice() = IosSoundPlayer.play("bumperhit")
