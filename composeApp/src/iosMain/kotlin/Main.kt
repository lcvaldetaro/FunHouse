@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.gepetto.funhouse

import club.gepetto.gcadslib.initAnalytics
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.window.ComposeUIViewController
import club.gepetto.GcLog
import club.gepetto.utils.GcAppInfo
import com.funhouse.shared.common.AppData
import com.gepetto.funhouse.intentprocessors.FunHouseIntentProcessor
import com.gepetto.funhouse.models.installAssetFiles
import com.gepetto.funhouse.ui.main.MainView
import com.gepetto.gamescollection.CommonConfig
import java.io.File
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

// Called from Swift as MainKt.MainViewController() (iosApp/iosApp/iOSApp.swift).
fun MainViewController(): UIViewController {
    // SwiftUI can create the controller more than once: start Koin only once (iOS plan BUG-009).
    // (org.koin.core.context.GlobalContext is JVM-only; KoinPlatformTools.defaultContext() is the common API.)
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            modules(module {
                single { FunHouseIntentProcessor() }
            })
        }
    }

    // App sandbox: Documents/<GAMES_FOLDER> holds the installed game files and saved games.
    val fileManager = NSFileManager.defaultManager
    val docUrl = fileManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask).first() as NSURL
    val basePath = docUrl.path ?: ""
    val gamePath = "$basePath/${Constants.GAMES_FOLDER}"
    fileManager.createDirectoryAtPath(gamePath, withIntermediateDirectories = true, attributes = null, error = null)

    AppData.appPackage = "com.gepetto.gamescollection"
    AppData.appName = "FunHouse"
    AppData.packageFolder = basePath
    AppData.packageFolderFile = File(basePath)
    AppData.gameFolder = Constants.GAMES_FOLDER
    // Must be a java.io.File (the iOS shim): common code casts it with `as File` (iOS plan BUG-008).
    AppData.gameFolderFile = File(gamePath)

    val vCode = CommonConfig.iosVersionCode
    GcAppInfo.versionName = CommonConfig.versionName
    GcAppInfo.versionCode = vCode
    GcAppInfo.appPackageFolder = "$basePath/"
    GcAppInfo.releaseVersion = true

    AppData.version = "${CommonConfig.versionName}/bld $vCode"
    AppData.versionCode = vCode
    AppData.releaseVersion = GcAppInfo.releaseVersion
    AppData.secretGamesEnabled = !AppData.releaseVersion

    GcLog.plant(GcLog.DebugTree())
    // As App.kt on Android. SwiftUI can run this twice: the event is logged once.
    initAnalytics(object : club.gepetto.composeutils.Context() {})

    installAssetFiles()

    return ComposeUIViewController {
        AppData.darkMode = isSystemInDarkTheme()
        MainView()
    }
}
