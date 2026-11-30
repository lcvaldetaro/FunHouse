plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.funhouse.shared.common.android"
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
    // The iOS shims in src/iosMain declare `package kotlin` declarations. Set here (not per target) so the flag
    // also reaches the shared iosMain metadata compilation (iOS plan BUG-023).
    compilerOptions {
        freeCompilerArgs.add("-Xallow-kotlin-package")
    }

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
        compilerOptions {
            freeCompilerArgs.add("-Xallow-kotlin-package")
        }
    }
    // iosX64 is not supported by Compose 1.12.x / Lifecycle 2.11.x (iOS plan BUG-011).
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.collections.immutable)
            implementation(libs.kotlinx.serialization.json)
            
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.materialIconsExtended)
            api(libs.androidx.lifecycle.viewmodel)
            api(libs.gepetto.utils)
            api(libs.gepetto.gclog)
            api(libs.gepetto.adslib)
            // Direct dependency so iOS resolves circum 2.1.2: gepetto-utils 2.1.3 requests circum 2.1.1, which has no iOS artifacts (iOS plan BUG-020).
            api(libs.circum)
        }
        androidMain.dependencies {
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.core.ktx)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.androidx.activity.compose)
            implementation(libs.billing.ktx)
            implementation(dependencies.platform(libs.firebase.bom))
        }
        val desktopMain by getting {
            dependencies {
            }
        }
        val wasmJsMain by getting {
            dependencies {
            }
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.funhouse.shared.common.generated.resources"
}
