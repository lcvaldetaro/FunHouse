import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import club.gepetto.composeutils.GcTheme
import club.gepetto.utils.GcAppInfo
import com.funhouse.shared.common.AppData
import com.gepetto.funhouse.Constants
import com.gepetto.funhouse.models.installAssetFiles
import com.gepetto.funhouse.ui.main.MainView
import com.gepetto.funhouse.updater.DesktopUpdater
import com.gepetto.funhouse.updater.UpdateDialog
import com.gepetto.funhouse.updater.UpdateInfo
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import com.funhouse.shared.common.generated.resources.*
import com.funhouse.shared.common.generated.resources.funhouseicon
import org.koin.core.context.startKoin
import org.koin.dsl.module
import com.gepetto.funhouse.intentprocessors.FunHouseIntentProcessor

fun main() {
    club.gepetto.GcLog.plant(club.gepetto.GcLog.DebugTree())
    DesktopUpdater.ensureLegacyTlsCiphersAllowed()

    startKoin {
        modules(module {
            single { FunHouseIntentProcessor() }
        })
    }

    val cacheDir = club.gepetto.utils.getAppDataDir("com.gepetto.gamescollection")
    GcAppInfo.filesDir = cacheDir
    GcAppInfo.appPackageFolder = cacheDir.absolutePath + File.separator

    AppData.appPackage = "com.gepetto.gamescollection"
    AppData.packageFolder = cacheDir.absolutePath
    AppData.packageFolderFile = cacheDir
    AppData.gameFolder = Constants.GAMES_FOLDER
    AppData.gameFolderFile = File(cacheDir, Constants.GAMES_FOLDER)
    (AppData.gameFolderFile as File).mkdirs()
    AppData.appName = "FunHouse"

    val isWindows = DesktopUpdater.isWindows()
    val desktopCode = if (isWindows) {
        com.gepetto.gamescollection.CommonConfig.desktopVersionCodeWindows
    } else {
        com.gepetto.gamescollection.CommonConfig.desktopVersionCodeMac
    }

    GcAppInfo.versionName = com.gepetto.gamescollection.CommonConfig.versionName
    GcAppInfo.versionCode = desktopCode
    GcAppInfo.releaseVersion = true

    AppData.version = "${com.gepetto.gamescollection.CommonConfig.versionName}/bld $desktopCode"
    AppData.versionCode = desktopCode
    AppData.releaseVersion = GcAppInfo.releaseVersion
    AppData.secretGamesEnabled = !AppData.releaseVersion

    installAssetFiles()

    application {
        val windowState = rememberWindowState(
            width = 1200.dp,
            height = 800.dp
        )
        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "FunHouse",
            icon = painterResource(Res.drawable.funhouseicon)
        ) {
            var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
            var showUpdateDialog by remember { mutableStateOf(false) }
            var isDownloadingUpdate by remember { mutableStateOf(false) }
            var downloadProgress by remember { mutableStateOf<Float?>(null) }
            val coroutineScope = rememberCoroutineScope()

            LaunchedEffect(Unit) {
                val info = withContext(Dispatchers.IO) {
                    DesktopUpdater.checkForUpdates()
                }
                val currentVersionCode = GcAppInfo.versionCode ?: desktopCode
                if (info != null && info.isNewerThan(currentVersionCode)) {
                    updateInfo = info
                    showUpdateDialog = true
                }
            }

            val isSystemDark = isSystemInDarkTheme()
            val isDark = when {
                com.funhouse.shared.common.models.currentSettings.forceDarkMode -> true
                com.funhouse.shared.common.models.currentSettings.forceLightMode -> false
                else -> isSystemDark
            }
            AppData.darkMode = isDark
            MainView()

            if (showUpdateDialog && updateInfo != null) {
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
            }
        }
    }
}
