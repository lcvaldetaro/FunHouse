plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.funhouse.funhouse_engine"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    // iosX64 is not supported by Compose 1.12.x / Lifecycle 2.11.x (iOS plan BUG-011).
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":shared:common"))
                implementation(libs.kotlinx.collections.immutable)
                implementation(libs.kotlinx.serialization.json)
                
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
            }
        }
        val androidMain by getting {
            dependencies {
                implementation(libs.java.websocket)
            }
        }
        val desktopMain by getting {
            dependencies {
                implementation(libs.java.websocket)
                implementation(libs.jmdns)
            }
        }
        iosMain.dependencies {
            // Reentrant lock for gcSynchronized on iOS (iOS plan BUG-017).
            implementation(libs.kotlinx.atomicfu)
            // Multiplayer on iOS: WebSocket client and server (Java-WebSocket is JVM-only).
            implementation(libs.ktor.client.cio)
            implementation(libs.ktor.server.cio)
            implementation(libs.ktor.server.websockets)
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }


}

// commonTest uses JVM-only APIs (java.lang) and reads game files from a Mac path relative to the module;
// it can neither compile nor run for iOS (iOS plan BUG-030). The tests run on desktop (desktopTest).
// Turns off the iOS test compile, link and run tasks.
tasks.matching { it.name.contains("Test") && it.name.contains("Ios") }.configureEach { enabled = false }
