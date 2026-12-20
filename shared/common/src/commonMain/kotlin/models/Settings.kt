package com.funhouse.shared.common.models

import com.funhouse.shared.common.AppData
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import club.gepetto.GcLog


@Serializable
data class Settings (
    var usingVoice: Boolean = false,
    var secretGames: Boolean = AppData.secretGamesEnabled,
    var autoSave: Boolean = true,
    var autoRestore: Boolean = true,
    var runningAsService: Boolean = false,
    var currentlyHosting: Boolean = false,
    var hostName: String = "",
    var playerNickName: String = "",
    var playerType: String = "",
    var playerDescription: String = "",
    var playerHandle: String = "",
    var handleType: String = "",
    var handleDescription: String = "",
    var currentGame: Game? = null,
    var stringsMap: MutableMap<String, String> = mutableMapOf(),
    var forceLightMode: Boolean = false,
    var forceDarkMode: Boolean = false,
    var lastJoinAddress: String = "",
    var lastJoinPort: Int = DEFAULT_GAME_PORT,
    var playerId: String = "",
) {
    companion object {
        fun fromJson(jsonStr: String): Settings? {
            var result: Settings? = null
            try {
                val newSettings = SettingsJson.decodeFromString<Settings>(jsonStr)
                result = newSettings
            } catch (e: Exception) {
                GcLog.e(e, "Exception ${e}")
            }
            return result
        }

        fun restore(filename: String = DEFAULT_SETTINGS_FILE): Settings {
            var loaded: Settings? = null
            val savedText = com.funhouse.shared.common.utils.readTextFromFile(filename)
            if (savedText != null) {
                GcLog.v("Saved settings exist and loaded: $filename")
                loaded = fromJson(savedText)
            } else {
                GcLog.v("Saved settings do not exist: $filename. Using default settings.")
            }

            val resolved = (loaded ?: Settings()).also { s ->
                if (s.playerNickName == "Unknown") {
                    s.playerNickName = ""
                }
                val unified = s.effectivePlayerName()
                s.playerNickName = unified
                s.playerHandle = unified
            }

            if (filename == DEFAULT_SETTINGS_FILE) {
                currentSettings = resolved
            }
            resolved.ensurePlayerId(filename)
            return resolved
        }
    }

    fun effectivePlayerName(): String {
        val handle = normalizeStoredPlayerName(playerHandle)
        if (handle.isNotEmpty()) return handle
        val nick = normalizeStoredPlayerName(playerNickName)
        if (nick.isNotEmpty() && nick != "Unknown") return nick
        return ""
    }

    fun updatePlayerName(newName: String, filename: String = DEFAULT_SETTINGS_FILE) {
        val cleaned = normalizeStoredPlayerName(newName)
        this.playerNickName = cleaned
        this.playerHandle = cleaned
        this.save(filename)
    }

    fun ensurePlayerId(filename: String = DEFAULT_SETTINGS_FILE): String {
        if (playerId.isBlank()) {
            playerId = newPlayerId()
            save(filename)
        }
        return playerId
    }

    fun toJson() : String {
        return Json.encodeToString(this)
    }

    fun save(filename: String = DEFAULT_SETTINGS_FILE) {
        if (filename == DEFAULT_SETTINGS_FILE) {
            currentSettings = this
        }
        if (com.funhouse.shared.common.utils.isWebTarget || AppData.packageFolder.isNotEmpty()) {
            com.funhouse.shared.common.utils.saveTextToFile(filename, this.toJson())
        }
    }

    fun walletValues (games: List<Game>?) : Map<String, Float> {
        val map: MutableMap<String, Float> = mutableMapOf()
        games?.forEach { game ->
            val value = stringsMap["${WALLET_KEY}${game.nickName}"]
            if (value != null) {
                try {
                    val floatValue = value.toFloat()
                    map[game.nickName] = floatValue
                } catch (e: Exception) {
                }
            }
        }
        return map
    }

    fun getTotalWallets () : Float {
        var inWallet = 0f
        this.stringsMap
            .filter { it.key.startsWith(WALLET_KEY)}
            .forEach {
                try {
                    inWallet += it.value.toFloat()
                } catch (e: Exception) {}
            }
        return inWallet
    }
}

var currentSettings: Settings = Settings()

const val WALLET_KEY = "wallet-"
const val DEFAULT_SETTINGS_FILE = "settingsSaved.json"
const val MAX_PLAYER_NAME_LENGTH = 24

private val SettingsJson = Json { ignoreUnknownKeys = true }

internal fun normalizeStoredPlayerName(raw: String): String =
    raw.filter { it.code >= 32 && it.code != 127 }
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .joinToString(" ")
        .take(MAX_PLAYER_NAME_LENGTH)
        .trim()

fun newPlayerId(): String = buildString(16) {
    repeat(16) { append("0123456789abcdef"[kotlin.random.Random.nextInt(16)]) }
}