import java.io.File
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeViewport
import club.gepetto.composeutils.GcTheme
import club.gepetto.composeutils.sysBackgroundColor
import club.gepetto.utils.GcAppInfo
import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.generated.resources.*
import com.gepetto.funhouse.intentprocessors.FunHouseIntentProcessor
import com.gepetto.funhouse.ui.main.MainView
import com.gepetto.gamescollection.CommonConfig
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.koin.core.context.startKoin
import org.koin.dsl.module

private fun updateWebLoaderProgress(loaded: Int, total: Int): Unit = js("""{
    if (typeof window !== 'undefined' && typeof window.__funhouseSetLoaderProgress === 'function') {
        window.__funhouseSetLoaderProgress(loaded, total);
    }
}""")

private fun notifyWebAppReady(): Unit = js("""{
    if (typeof window !== 'undefined' && typeof window.__funhouseHideLoader === 'function') {
        window.__funhouseHideLoader();
    }
}""")

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    startKoin {
        modules(module {
            single { FunHouseIntentProcessor() }
        })
    }
    GcAppInfo.versionName = CommonConfig.versionName
    GcAppInfo.versionCode = CommonConfig.webVersionCode

    AppData.appPackage = "com.gepetto.gamescollection"
    AppData.appName = "FunHouse"
    AppData.version = "${CommonConfig.versionName} (${CommonConfig.webVersionCode})"
    AppData.versionCode = CommonConfig.webVersionCode
    AppData.releaseVersion = true
    AppData.secretGamesEnabled = false
    AppData.packageFolder = ""
    AppData.gameFolder = ""
    AppData.packageFolderFile = File("")
    AppData.gameFolderFile = File("")

    ComposeViewport(viewportContainerId = "compose-App") {
        var isLoaded by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            val fileNames = listOf(
                "blackjack.md", "castle.md", "chess.md", "chimaera.md", "paddleball.md",
                "alieninvaders.md", "pinball.md", "adventure.help", "adventure.text",
                "adventure.data", "adventure.md", "craps.md", "dinkum.md", "eliza.md",
                "funhouselicense.txt", "aegisquest.md", "island.md", "islandgoals.csv",
                "funhouse.csv", "islandobjects.csv", "funhouseplaces.csv", "funhouse.md",
                "funhousegoals.csv", "funhouseobjects.csv", "islandgame.csv", "island.csv",
                "island.json", "aegisquestplaces.csv", "aegisquest.csv", "aegisquestobjects.csv",
                "aegisquest.json", "islandplaces.csv", "aegisquestgoals.csv", "islandlicense.txt",
                "steamboat.csv", "steamboatplaces.csv", "steamboatobjects.csv", "steamboatgoals.csv",
                "steamboat.json", "steamboat.md",
                "pinocchio.csv", "pinocchioplaces.csv", "pinocchioobjects.csv", "pinocchiogoals.csv",
                "pinocchio.json", "pinocchio.md",
                "peter.csv", "peterplaces.csv", "peterobjects.csv", "petergoals.csv",
                "peter.json", "peter.md",
                "robinhood.csv", "robinhoodplaces.csv", "robinhoodobjects.csv", "robinhoodgoals.csv",
                "robinhood.json", "robinhood.md",
                "winnie.csv", "winnieplaces.csv", "winnieobjects.csv", "winniegoals.csv",
                "winnie.json", "winnie.md",
                "nutcracker.csv", "nutcrackerplaces.csv", "nutcrackerobjects.csv", "nutcrackergoals.csv",
                "nutcracker.json", "nutcracker.md",
                "oz.csv", "ozplaces.csv", "ozobjects.csv", "ozgoals.csv",
                "oz.json", "oz.md",
                "gulliver.csv", "gulliverplaces.csv", "gulliverobjects.csv", "gullivergoals.csv",
                "gulliver.json", "gulliver.md",
                "alice.csv", "aliceplaces.csv", "aliceobjects.csv", "alicegoals.csv",
                "alice.json", "alice.md",
                "funhouse.json", "hangman.md", "mansion.html", "poker.md", "roulette.md",
                "secretforest.md", "slotmachine.md", "bsdlicense.txt", "themedata.thmx",
                "filelist.xml", "spacewars.md", "tetric.md", "wanderlibrary.json",
                "library.misc", "wandertut.md", "gnulicense.txt", "tut.wrld", "castle.wrld",
                "misc.nr", "wanderlibrary.md", "wandertut.json", "a3.wrld",
                "wandercastle.md", "a3.misc", "wandera3.md", "castle.misc",
                "wandercastle.json", "tut.misc", "library.wrld", "wizardscastle.md",
                "about_de.md", "about_en.md", "about_es.md", "about_fr.md", "about_it.md", "about_pt.md",
                "privacy_de.md", "privacy_en.md", "privacy_es.md", "privacy_fr.md", "privacy_it.md", "privacy_pt.md"
            )
            var completed = 0
            val total = fileNames.size
            updateWebLoaderProgress(0, total)
            coroutineScope {
                for (batch in fileNames.chunked(6)) {
                    batch.map { file ->
                        async {
                            try {
                                val bytes = Res.readBytes("files/$file")
                                com.funhouse.shared.common.utils.AssetCache.cache[file] = bytes.decodeToString()
                            } catch (_: Exception) {
                                // Ignore missing files
                            } finally {
                                completed++
                                updateWebLoaderProgress(completed, total)
                            }
                        }
                    }.awaitAll()
                }
            }
            isLoaded = true
        }

        LaunchedEffect(isLoaded) {
            if (isLoaded) {
                notifyWebAppReady()
            }
        }

        if (isLoaded) {
            MainView()
        } else {
            GcTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = sysBackgroundColor()
                ) {
                    Box(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}
