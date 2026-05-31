import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

fun detectMapLibreDesktopTarget(): String {
    val hostOs = when (val os = System.getProperty("os.name").lowercase()) {
        "mac os x" -> "macos"
        else -> os.split(" ").first()
    }

    val hostArch = when (val arch = System.getProperty("os.arch").lowercase()) {
        "x86_64", "amd64" -> "amd64"
        "aarch64", "arm64" -> "aarch64"
        else -> arch
    }

    val renderer = when (hostOs) {
        "macos" -> "metal"
        else -> "opengl"
    }

    return "$hostOs-$hostArch-$renderer"
}

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)

    id("org.jetbrains.kotlin.native.cocoapods")
}

@OptIn(ExperimentalWasmDsl::class)
kotlin {
    androidTarget()
    jvm("desktop")

    cocoapods {
        version = "1.0.0"
        summary = "EShop shared Compose application with MapLibre maps"
        homepage = "https://zargroup.example/eshop"
        ios.deploymentTarget = "16.0"
        pod("MapLibre", "6.25.1")
    }

    listOf(
//        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    wasmJs {
        outputModuleName.set("eshop")

        browser {
            commonWebpackConfig {
                outputFileName = "eshop.js"
            }
        }

        binaries.executable()
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.components.resources)

                implementation(libs.androidx.lifecycle.viewmodel)
                implementation(libs.androidx.lifecycle.runtime)

                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)

                implementation(libs.koin.core)
                implementation(libs.koin.compose)
                implementation(libs.koin.compose.viewmodel)

                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.json)
                implementation(libs.ktor.client.logging)
                implementation(libs.ktor.client.auth)

                implementation(libs.napier)
            }
        }

        val mapLibreMain by creating {
            dependsOn(commonMain)

            dependencies {
                implementation(libs.maplibre.compose)
            }
        }

        val roomMain by creating {
            dependsOn(commonMain)

            dependencies {
                implementation(libs.androidx.room.runtime)
                implementation(libs.androidx.sqlite.bundled)
            }
        }

        val androidMain by getting {
            dependsOn(roomMain)
            dependsOn(mapLibreMain)

            dependencies {
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.fragment.ktx)
                implementation(libs.androidx.biometric)
                implementation(libs.ktor.client.okhttp)
                implementation(libs.androidx.room.ktx)
                implementation(libs.androidx.room.sqlite.wrapper)
            }
        }

        val iosMain by creating {
            dependsOn(roomMain)
            dependsOn(mapLibreMain)

            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }

        val iosArm64Main by getting {
            dependsOn(iosMain)
        }

        val iosSimulatorArm64Main by getting {
            dependsOn(iosMain)
        }

        val desktopMain by getting {
            dependsOn(roomMain)
            dependsOn(mapLibreMain)

            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.ktor.client.java)

                runtimeOnly("org.maplibre.compose:maplibre-native-bindings-jni:0.13.0") {
                    capabilities {
                        requireCapability(
                            "org.maplibre.compose:maplibre-native-bindings-jni-${detectMapLibreDesktopTarget()}"
                        )
                    }
                }
            }
        }

        val wasmJsMain by getting {
            dependencies {
                implementation(libs.ktor.client.js)
            }
        }
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspDesktop", libs.androidx.room.compiler)
//    add("kspIosX64", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
}

room {
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "com.msa.eshop"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.msa.eshop"
        minSdk = 26
        targetSdk = 35
        versionCode = 6
        versionName = "6.0-maplibre-location"
    }

    buildTypes {
        release {
            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.msa.eshop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "EShop"
            packageVersion = "6.0.0"
        }
    }
}