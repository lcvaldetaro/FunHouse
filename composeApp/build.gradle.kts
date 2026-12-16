import java.io.File
import java.nio.file.Paths

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
}

base {
    val vName = libs.versions.versionName.get()
    val vCode = libs.versions.versionCode.get()
    archivesName.set("FunHouse-v$vName-($vCode)")
}

val macArch = (project.findProperty("macArch") as String?)?.lowercase() ?: run {
    val isAppleSilicon = try {
        val process = ProcessBuilder("sysctl", "-n", "hw.optional.arm64").start()
        val output = process.inputStream.bufferedReader().readText().trim()
        output == "1"
    } catch (e: Exception) {
        System.getProperty("os.arch").lowercase().contains("aarch64") || System.getProperty("os.arch").lowercase().contains("arm64")
    }
    if (isAppleSilicon) "m1" else "intel"
}
val isArm64 = macArch.contains("aarch64") || macArch.contains("arm64") || macArch == "m1" || macArch == "arm"
val suffix = if (isArm64) "m1" else "intel"


android {
    namespace = "com.gepetto.gamescollection"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file(project.findProperty("gepetto.store_file") as String? ?: "release.keystore")
            storePassword = project.findProperty("gepetto.store_psw") as String?
            keyAlias = project.findProperty("gepetto.key_alias") as String?
            keyPassword = project.findProperty("gepetto.key_psw") as String?
        }
    }

    defaultConfig {
        applicationId = "com.gepetto.gamescollection"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = libs.versions.versionCode.get().toInt() * 10 + 1
        versionName = libs.versions.versionName.get()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        getByName("debug") {
            isMinifyEnabled = false
            isDebuggable = true
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
    }

    bundle {
        language {
            enableSplit = false
        }
    }
}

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
                const val webVersionCode = ${vCode*10+6}L
                const val iosVersionCode = ${vCode*10+7}L
            }
        """.trimIndent())
    }
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
            freeCompilerArgs.addAll(
                "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
                "-opt-in=androidx.compose.animation.ExperimentalSharedTransitionApi",
                "-opt-in=androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi",
                "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api"
            )
        }
    }
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
            freeCompilerArgs.addAll(
                "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
                "-opt-in=androidx.compose.animation.ExperimentalSharedTransitionApi",
                "-opt-in=androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi",
                "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api"
            )
        }
    }

    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "composeApp.js"
            }
        }
        binaries.executable()
    }

    // iosX64 is not supported by Compose 1.12.x / Lifecycle 2.11.x (iOS plan BUG-011).
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            // Must equal the Gradle project name: Kotlin 2.4 embedAndSignAppleFrameworkForXcode copies the framework
            // into the app as "<project name>.framework", and the iOS file system is case-sensitive.
            baseName = "composeApp"
            // Dynamic: with Kotlin 2.4, embedAndSignAppleFrameworkForXcode copies the framework into the app's
            // Frameworks folder; a static framework there (an ar archive) makes the app fail to install.
            isStatic = false
            // No export(...): Swift only calls MainViewController() (iOS plan BUG-015).
        }
    }

    sourceSets {
        val commonMain by getting {
            kotlin.srcDir(generateCommonConfig)
            dependencies {
                implementation(project(":shared:common"))

                // Game features
                implementation(project(":feature:blackjack"))
                implementation(project(":feature:castle-kotlin"))
                implementation(project(":feature:chess"))
                implementation(project(":feature:chimaera-kotlin"))
                implementation(project(":feature:classic-arcades"))
                implementation(project(":feature:colossal-cave-adventure-kotlin"))
                implementation(project(":feature:craps"))
                implementation(project(":feature:dinkum-kotlin"))
                implementation(project(":feature:eliza-kotlin"))
                implementation(project(":feature:funhouse-engine-kotlin"))
                implementation(project(":feature:hangman-kotlin"))
                implementation(project(":feature:mistery-mansion-kotlin"))
                implementation(project(":feature:poker"))
                implementation(project(":feature:roulette"))
                implementation(project(":feature:secret-forest-kotlin"))
                implementation(project(":feature:slot-machine"))
                implementation(project(":feature:space-wars-kotlin"))
                implementation(project(":feature:wander-engine-kotlin"))
                implementation(project(":feature:wizards-castle-kotlin"))

                implementation(libs.kotlinx.collections.immutable)
                implementation(libs.kotlinx.serialization.json)
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(libs.jetbrains.compose.ui.tooling.preview)

                implementation(libs.adaptive)
                implementation(libs.adaptive.layout)
                implementation(libs.adaptive.navigation)
                implementation(libs.material3.adaptive.navigation.suite)
                implementation(libs.androidx.navigation3.runtime)
                implementation(libs.androidx.navigation3.ui)
                implementation(libs.androidx.lifecycle.viewmodel.navigation3)
                implementation(compose.animation)
                implementation(compose.materialIconsExtended)

                implementation(libs.gepetto.utils)
                implementation(libs.gepetto.gclog)
                implementation(libs.gepetto.adslib)
                implementation(libs.circum)
                implementation(libs.koin.core)
            }
        }
        val androidMain by getting {
            dependencies {
                // Tetric is not in the iOS distribution (see models/PlatformOnlyGames.kt).
                implementation(project(":feature:tetric"))
                implementation(libs.androidx.appcompat)
                implementation(libs.androidx.core.ktx)
                implementation(libs.kotlinx.coroutines.android)
                implementation(libs.androidx.lifecycle.runtime.ktx)
                implementation(libs.androidx.lifecycle.runtime.compose)
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.compose.ui.tooling)
            }
        }
        val desktopMain by getting {
            dependencies {
                // Tetric is not in the iOS distribution (see models/PlatformOnlyGames.kt).
                implementation(project(":feature:tetric"))
                val osName = System.getProperty("os.name").lowercase()
                if (osName.contains("mac")) {
                    if (suffix == "m1") {
                        implementation(compose.desktop.macos_arm64)
                    } else {
                        implementation(compose.desktop.macos_x64)
                    }
                } else {
                    implementation(compose.desktop.currentOs)
                }
                implementation(libs.kotlinx.coroutines.swing)
            }
        }
        val wasmJsMain by getting {
            dependencies {
                // Tetric is not in the iOS distribution (see models/PlatformOnlyGames.kt).
                implementation(project(":feature:tetric"))
            }
        }
        val desktopTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}

val desktopMajor = libs.versions.versionName.get().split(".").getOrElse(0) { "2" }
val desktopMinor = libs.versions.versionName.get().split(".").getOrElse(1) { "0" }
val desktopBuildNum = libs.versions.versionCode.get()
val desktopPackageVersion = "$desktopMajor.$desktopMinor.$desktopBuildNum"

fun getJdkMajorVersion(home: String?): Int {
    if (home.isNullOrEmpty()) return -1
    val releaseFiles = listOf(File(home, "release"), File(home, "../release"))
    for (rf in releaseFiles) {
        if (rf.exists()) {
            try {
                rf.useLines { lines ->
                    for (line in lines) {
                        if (line.startsWith("JAVA_VERSION=")) {
                            val verStr = line.substringAfter("=").trim('"', '\'')
                            val major = verStr.split(".", "-").firstOrNull()?.toIntOrNull() ?: -1
                            if (major > 0) return major
                        }
                    }
                }
            } catch (e: Exception) {}
        }
    }
    val isWin = org.gradle.internal.os.OperatingSystem.current().isWindows
    val javaBin = if (isWin) File(home, "bin/java.exe") else File(home, "bin/java")
    if (javaBin.exists()) {
        try {
            val p = ProcessBuilder(javaBin.absolutePath, "-version").redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().readText()
            p.waitFor()
            val match = Regex("""(?:version\s+"(\d+))""").find(out)
            if (match != null) {
                return match.groupValues[1].toIntOrNull() ?: -1
            }
        } catch (e: Exception) {}
    }
    return -1
}

fun isMatchingJdk(home: String?, targetArm64: Boolean): Boolean {
    if (home.isNullOrEmpty()) return false
    val isWin = org.gradle.internal.os.OperatingSystem.current().isWindows
    val javaBin = if (isWin) File(home, "bin/java.exe") else File(home, "bin/java")
    val jpackageBin = if (isWin) File(home, "bin/jpackage.exe") else File(home, "bin/jpackage")
    if (!javaBin.exists() || !jpackageBin.exists()) return false

    val major = getJdkMajorVersion(home)
    if (major in 1..20) return false

    if (!org.gradle.internal.os.OperatingSystem.current().isMacOsX) return true
    return try {
        val p = ProcessBuilder("file", javaBin.absolutePath).start()
        val out = p.inputStream.bufferedReader().readText().lowercase()
        p.waitFor()
        if (targetArm64) (out.contains("arm64") || out.contains("aarch64")) else out.contains("x86_64")
    } catch (e: Exception) {
        false
    }
}

val resolvedJavaHome: String = run {
    if (!org.gradle.internal.os.OperatingSystem.current().isMacOsX) {
        // composeApp/wix/main.wxs targets JDK 21's jpackage (wixhelper.dll; JDK 22+ renamed it to msica.dll,
        // causing WiX light.exe exit code 103). Prefer Gradle's pinned JDK 21 daemon before JAVA_HOME.
        val sys = System.getProperty("java.home")
        val env = System.getenv("JAVA_HOME")
        if (isMatchingJdk(sys, false) && getJdkMajorVersion(sys) == 21) {
            return@run sys
        }
        if (isMatchingJdk(env, false) && getJdkMajorVersion(env) == 21) {
            return@run env!!
        }
        val jdksDir = File(System.getProperty("user.home"), ".gradle/jdks")
        if (jdksDir.exists() && jdksDir.isDirectory) {
            val jdk21 = jdksDir.walkTopDown().maxDepth(3)
                .filter { it.isDirectory }
                .find { isMatchingJdk(it.absolutePath, false) && getJdkMajorVersion(it.absolutePath) == 21 }
            if (jdk21 != null) return@run jdk21.absolutePath
        }
        if (isMatchingJdk(sys, false)) {
            return@run sys
        }
        if (isMatchingJdk(env, false)) {
            return@run env!!
        }
        return@run sys ?: env ?: ""
    }

    if (!isArm64) {
        val prop = project.findProperty("intelJavaHome") as? String
        if (isMatchingJdk(prop, false)) return@run prop!!
    } else {
        val prop = project.findProperty("armJavaHome") as? String
        if (isMatchingJdk(prop, true)) return@run prop!!
    }

    val jdksDir = File(System.getProperty("user.home"), ".gradle/jdks")
    if (jdksDir.exists() && jdksDir.isDirectory) {
        val jdk21Home = jdksDir.walkTopDown()
            .filter { (it.name == "Home" || it.name == "Contents") && (it.absolutePath.contains("21") || it.absolutePath.contains("-21-")) }
            .map { if (it.name == "Contents") File(it, "Home") else it }
            .find { isMatchingJdk(it.absolutePath, isArm64) }
        if (jdk21Home != null) return@run jdk21Home.absolutePath

        val anyMatching = jdksDir.walkTopDown()
            .filter { it.name == "Home" }
            .find { isMatchingJdk(it.absolutePath, isArm64) }
        if (anyMatching != null) return@run anyMatching.absolutePath
    }

    val envJava = System.getenv("JAVA_HOME")
    if (isMatchingJdk(envJava, isArm64)) return@run envJava!!

    val sysJava = System.getProperty("java.home")
    if (isMatchingJdk(sysJava, isArm64)) return@run sysJava!!

    if (org.gradle.internal.os.OperatingSystem.current().isMacOsX) {
        val archArg = if (isArm64) "arm64" else "x86_64"
        try {
            val p = ProcessBuilder("/usr/libexec/java_home", "-a", archArg, "-v", "21").start()
            val out = p.inputStream.bufferedReader().use { it.readText().trim() }
            p.waitFor()
            if (isMatchingJdk(out, isArm64)) return@run out
        } catch (e: Exception) {}
        try {
            val p = ProcessBuilder("/usr/libexec/java_home", "-a", archArg).start()
            val out = p.inputStream.bufferedReader().use { it.readText().trim() }
            p.waitFor()
            if (isMatchingJdk(out, isArm64)) return@run out
        } catch (e: Exception) {}

        val jvmDir = File("/Library/Java/JavaVirtualMachines")
        if (jvmDir.exists() && jvmDir.isDirectory) {
            val jdk21 = jvmDir.listFiles()
                ?.filter { it.name.contains("21") }
                ?.map { File(it, "Contents/Home") }
                ?.find { isMatchingJdk(it.absolutePath, isArm64) }
            if (jdk21 != null) return@run jdk21.absolutePath

            val anyJvm = jvmDir.listFiles()
                ?.map { File(it, "Contents/Home") }
                ?.find { isMatchingJdk(it.absolutePath, isArm64) }
            if (anyJvm != null) return@run anyJvm.absolutePath
        }

        val brewCandidate = if (isArm64) "/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home" else "/usr/local/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
        if (isMatchingJdk(brewCandidate, isArm64)) return@run brewCandidate
    }

    val fallback = System.getenv("JAVA_HOME") ?: System.getProperty("java.home")
    if (isMatchingJdk(fallback, isArm64)) return@run fallback

    if (org.gradle.internal.os.OperatingSystem.current().isMacOsX) {
        val targetName = if (isArm64) "ARM64" else "Intel x86_64"
        throw GradleException("Could not locate a valid JDK 21+ with jpackage for target architecture: $targetName")
    }
    fallback
}
println("[ArchitectureConfig] Target: macArch=$macArch (isArm64=$isArm64) -> javaHome: $resolvedJavaHome")

compose.desktop {
    application {
        mainClass = "MainKt"
        javaHome = resolvedJavaHome

        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Pkg,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe
            )
            packageName = "FunHouse"
            packageVersion = desktopPackageVersion
            modules("jdk.crypto.ec")
            
            macOS {
                packageName = "FunHouse"
                iconFile.set(project.file("src/desktopMain/resources/icons/icon.icns"))
                bundleID = "com.gepetto.gamescollection"
            }
            windows {
                packageName = "FunHouse"
                iconFile.set(project.file("src/desktopMain/resources/icons/icon.ico"))
                shortcut = true
                menu = true
                upgradeUuid = "ef53cf5d-16be-4ef0-9e0a-36fb88dc2287"
            }
        }
    }
}

tasks.matching { it.name == "packageDmg" }.configureEach {
    doFirst {
        val resourcesDir = project.file("build/compose/tmp/resources")
        println("[VolumeIconHook] packageDmg doFirst started. Deleting resources directory.")
        if (resourcesDir.exists()) {
            resourcesDir.deleteRecursively()
        }
        val sourceIcon = project.file("packaging/macos/FunHouse-volume.icns")
        if (sourceIcon.exists()) {
            Thread {
                val startTime = System.currentTimeMillis()
                val timeout = 300000L
                var copied = false
                val targetIcon = File(resourcesDir, "FunHouse-volume.icns")
                val triggerFile = File(resourcesDir, "Info.plist")
                while (System.currentTimeMillis() - startTime < timeout) {
                    if (triggerFile.exists()) {
                        Thread.sleep(50)
                        try {
                            sourceIcon.copyTo(targetIcon, overwrite = true)
                            println("[VolumeIconHook] Successfully copied icon to ${targetIcon.absolutePath}")
                            copied = true
                            break
                        } catch (e: Exception) {
                            Thread.sleep(50)
                        }
                    }
                    Thread.sleep(20)
                }
                if (!copied) {
                    println("[VolumeIconHook] Failed to copy icon: timeout or trigger not found")
                }
            }.start()
        } else {
            println("[VolumeIconHook] Source icon not found at ${sourceIcon.absolutePath}")
        }
    }
    doLast {
        val resourcesDir = project.file("build/compose/tmp/resources")
        val targetIcon = File(resourcesDir, "FunHouse-volume.icns")
        println("[VolumeIconHook] Target icon exists at the end: ${targetIcon.exists()}")
        if (resourcesDir.exists()) {
            println("[VolumeIconHook] Files at the end: ${resourcesDir.list()?.joinToString()}")
        }
        val dmgDir = File(layout.buildDirectory.get().asFile, "compose/binaries/main/dmg")
        val generatedFile = File(dmgDir, "FunHouse-$desktopPackageVersion.dmg")
        if (generatedFile.exists()) {
            val outputsDmgDir = File(layout.buildDirectory.get().asFile, "outputs/dmg")
            outputsDmgDir.mkdirs()
            val targetFile = File(outputsDmgDir, "funhouse-$suffix.dmg")
            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (generatedFile.renameTo(targetFile)) {
                println("Moved and renamed DMG to ${targetFile.absolutePath}")
            } else {
                println("Failed to move/rename DMG")
            }
        } else {
            println("Generated DMG file not found at ${generatedFile.absolutePath}")
        }
    }
}

tasks.matching { it.name == "packageMsi" }.configureEach {
    doLast {
        val msiDir = File(layout.buildDirectory.get().asFile, "compose/binaries/main/msi")
        val generatedFile = File(msiDir, "FunHouse-$desktopPackageVersion.msi")
        if (generatedFile.exists()) {
            val outputsMsiDir = File(layout.buildDirectory.get().asFile, "outputs/msi")
            outputsMsiDir.mkdirs()
            val targetFile = File(outputsMsiDir, "funhouse.msi")
            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (generatedFile.renameTo(targetFile)) {
                println("Moved and renamed MSI to ${targetFile.absolutePath}")
            } else {
                println("Failed to move/rename MSI")
            }
        } else {
            println("Generated MSI file not found at ${generatedFile.absolutePath}")
        }
    }
}

tasks.withType<org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask>().configureEach {
    if (name.contains("Msi", ignoreCase = true)) {
        freeArgs.add("--resource-dir")
        freeArgs.add(project.file("wix").absolutePath)
    }
}

tasks.configureEach {
    if (name.contains("package") || name.contains("createDistributable") || name.contains("createRuntimeImage")) {
        inputs.property("macArch", macArch)
    }
}
