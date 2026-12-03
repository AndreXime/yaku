import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
}

val appVersionName: String = providers.gradleProperty("appVersionName").get()
val appVersionCode: Int = providers.gradleProperty("appVersionCode").get().toInt()

val generateAppVersion by tasks.registering {
    val outputDir = layout.buildDirectory.dir("generated/appVersion/commonMain")
    val versionName = appVersionName
    inputs.property("versionName", versionName)
    outputs.dir(outputDir)
    doLast {
        val target = outputDir.get().asFile.resolve("com/yaku/app/AppVersion.kt")
        target.parentFile.mkdirs()
        target.writeText("package com.yaku.app\n\nconst val APP_VERSION_NAME = \"$versionName\"\n")
    }
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
            freeCompilerArgs.add("-Xexpect-actual-classes")
        }
    }

    jvm("desktop") {
        compilerOptions {
            freeCompilerArgs.add("-Xexpect-actual-classes")
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateAppVersion)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.compose.material.icons.core)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.compose.navigationevent)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines)
            implementation(libs.qrcode.kotlin)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.sqldelight.sqlite.driver)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.sqldelight.android.driver)
            implementation(libs.pdfbox.android)
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.ktor.client.cio)
                implementation(libs.sqldelight.sqlite.driver)
                implementation(libs.pdfbox)
            }
        }
    }
}

android {
    namespace = "com.yaku.app"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.yaku.app"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName
    }

    val keystorePropsFile = rootProject.file("keystore.properties")
    if (keystorePropsFile.exists()) {
        val keystoreProps = keystorePropsFile.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && "=" in it }
            .associate { line ->
                val (key, value) = line.split("=", limit = 2)
                key.trim() to value.trim()
            }
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getValue("storeFile"))
                storePassword = keystoreProps.getValue("storePassword")
                keyAlias = keystoreProps.getValue("keyAlias")
                keyPassword = keystoreProps.getValue("keyPassword")
            }
        }
        buildTypes {
            getByName("release") {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

compose.desktop {
    application {
        mainClass = "com.yaku.app.MainKt"
        // ProGuard no release quebra Ktor (referências dinâmicas). App simples: sem minify.
        buildTypes.release.proguard {
            isEnabled.set(false)
        }
        nativeDistributions {
            // Só a pasta da app com binário + JRE (sem instalador Deb/Msi/Exe/Dmg).
            targetFormats(TargetFormat.AppImage)
            // SQLDelight JDBC precisa de java.sql no JRE gerado pelo jlink.
            modules("java.sql")
            packageName = "Yaku"
            packageVersion = appVersionName
            description = "Yaku (役): utilitários do dia a dia"
            copyright = "© 2026 Yaku"
            vendor = "Yaku"
            linux {
                iconFile.set(project.file("icons/icon.png"))
                packageName = "yaku"
                debMaintainer = "yaku@local"
                menuGroup = "Office"
                appCategory = "Utility"
            }
            windows {
                iconFile.set(project.file("icons/icon.ico"))
                menuGroup = "Yaku"
                upgradeUuid = "6F2C1B9A-4E7D-4A51-9C3E-8B1D2F0A7E65"
            }
            macOS {
                iconFile.set(project.file("icons/icon.icns"))
                bundleID = "com.yaku.app"
                dockName = "Yaku"
            }
        }
    }
}

sqldelight {
    databases {
        create("YakuDatabase") {
            packageName.set("com.yaku.app.data")
        }
    }
}

// SLF4J provider só no pacote release (some com o aviso no AppImage/distributable; debug `run` fica intacto).
val desktopReleaseSlf4jNop by configurations.creating

dependencies {
    desktopReleaseSlf4jNop(libs.slf4j.nop)
}

fun injectSlf4jNopIntoReleaseApp(appRoot: File) {
    val appLib = appRoot.resolve("lib/app")
    val cfg = appLib.resolve("Yaku.cfg")
    if (!cfg.isFile) return

    val nopJar = desktopReleaseSlf4jNop.files.single { it.name.startsWith("slf4j-nop-") && it.extension == "jar" }
    nopJar.copyTo(appLib.resolve(nopJar.name), overwrite = true)

    val classpathLine = "app.classpath=\$APPDIR/${nopJar.name}"
    var cfgText = cfg.readText()
    // Remove inserção antiga fora de [Application] (ex.: depois de [JavaOptions]).
    cfgText = cfgText.lineSequence().filterNot { it.trim() == classpathLine }.joinToString("\n")
    if (!cfgText.contains(nopJar.name)) {
        val marker = "\n[JavaOptions]"
        cfgText = if (cfgText.contains(marker)) {
            cfgText.replace(marker, "\n$classpathLine\n$marker")
        } else {
            cfgText.trimEnd() + "\n$classpathLine\n"
        }
    }
    cfg.writeText(cfgText)
}

tasks.configureEach {
    if (name != "createReleaseDistributable" && name != "packageReleaseAppImage") return@configureEach
    doLast {
        val releaseRoot = layout.buildDirectory.get().asFile.resolve("compose/binaries/main-release")
        releaseRoot.walkTopDown()
            .maxDepth(4)
            .firstOrNull { dir ->
                dir.isDirectory && dir.name == "Yaku" && dir.resolve("lib/app/Yaku.cfg").isFile
            }
            ?.let(::injectSlf4jNopIntoReleaseApp)
    }
}
