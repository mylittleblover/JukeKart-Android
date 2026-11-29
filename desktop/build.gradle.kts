import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.io.File

plugins {
    kotlin("jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

sourceSets {
    main {
        resources {
            // Single source of truth: mount Android JSON assets, 4-language XML strings, and VectorDrawables directly.
            srcDir("../app/src/main/assets")
            srcDir("build/generated-res")
        }
    }
}

val syncSharedRes by tasks.registering(Copy::class) {
    from("../app/src/main/res") {
        include("values/*.xml")
        include("values-b+zh+Hans/*.xml")
        include("values-b+zh+Hant/*.xml")
        include("values-ja/*.xml")
        include("drawable/*.xml")
        include("drawable-xxxhdpi/ic_launcher_foreground.png")
        include("drawable-xxxhdpi/ic_launcher_background.png")
        include("mipmap-xxxhdpi/ic_launcher.png")
    }
    into(layout.buildDirectory.dir("generated-res/mkw-res"))
}

val stagedNativesRoot = layout.buildDirectory.dir("app-resources")
val stagedWindowsNativesDir = layout.buildDirectory.dir("app-resources/windows-x64/natives")
val nativeBuildDir = providers.gradleProperty("desktopNativeDir")
    .map { File(it) }
    .orElse(layout.buildDirectory.dir("native-win64").map { it.asFile })
val ffmpegBinDir = providers.gradleProperty("ffmpegBinDir")
    .map { File(it) }
    .orElse(providers.environmentVariable("JUKEKART_FFMPEG_BIN").map { File(it) })

val stageNativeLibs by tasks.registering {
    outputs.dir(stagedNativesRoot)
    doLast {
        val outDir = stagedWindowsNativesDir.get().asFile
        outDir.mkdirs()

        val buildDir = nativeBuildDir.get()
        val mkwDll = File(buildDir, "mkw_native.dll")
        if (mkwDll.isFile) {
            mkwDll.copyTo(File(outDir, mkwDll.name), overwrite = true)
        }
        val gmeDll = File(buildDir, "engine/emulation-renderer/upstream/gme/libgme.dll")
        if (gmeDll.isFile) {
            gmeDll.copyTo(File(outDir, gmeDll.name), overwrite = true)
        }

        val ffBin = ffmpegBinDir.orNull?.takeIf { it.isDirectory }
            ?: listOf(
                File(project.rootDir.parentFile, "_toolchain/ffmpeg-win64-lgpl-shared/bin"),
            ).firstOrNull { it.isDirectory }
        if (ffBin != null) {
            val lgplPrefixes = listOf(
                "avutil-",
                "swresample-",
                "swscale-",
                "avcodec-",
                "avformat-",
            )
            ffBin.listFiles()
                ?.filter { f ->
                    f.isFile &&
                        f.name.endsWith(".dll", ignoreCase = true) &&
                        lgplPrefixes.any { prefix -> f.name.startsWith(prefix, ignoreCase = true) }
                }
                ?.forEach { src ->
                    src.copyTo(File(outDir, src.name), overwrite = true)
                }
        }
    }
}

tasks.named("processResources") {
    dependsOn(syncSharedRes, stageNativeLibs)
}

tasks.matching { it.name.startsWith("prepareAppResources") }.configureEach {
    dependsOn(stageNativeLibs)
}

tasks.withType<Test>().configureEach {
    dependsOn(stageNativeLibs)
    val stagedDir = stagedWindowsNativesDir.get().asFile.absolutePath
    systemProperty("jukekart.native.dir", stagedDir)
    testLogging {
        showStandardStreams = true
        events("passed", "skipped", "failed")
    }
}

tasks.withType<JavaExec>().configureEach {
    dependsOn(stageNativeLibs)
    val stagedDir = stagedWindowsNativesDir.get().asFile.absolutePath
    systemProperty("jukekart.native.dir", stagedDir)
}

dependencies {
    implementation(project(":core"))
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(compose.foundation)
    implementation(compose.ui)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.1")
    implementation("org.json:json:20250107")
    implementation("net.java.dev.jna:jna:5.15.0")
    implementation("net.java.dev.jna:jna-platform:5.15.0")

    testImplementation(kotlin("test-junit"))
    testImplementation("junit:junit:4.13.2")
}

compose.desktop {
    application {
        mainClass = "com.mylittleblover.mkwplayer.desktop.MainKt"
        jvmArgs += listOf(
            "-Dapple.awt.application.appearance=system",
            "-Dskiko.vsync.enabled=true",
        )
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Dmg, TargetFormat.Deb)
            packageName = "JukeKart"
            packageVersion = "1.0.6"
            description = "JukeKart — Mario Kart World Interactive Music Player"
            vendor = "mylittleblover"
            includeAllModules = false
            modules(
                "java.desktop",
                "java.logging",
                "java.naming",
                "java.prefs",
                "java.xml",
                "jdk.crypto.ec",
                "jdk.unsupported",
            )
            appResourcesRootDir.set(stagedNativesRoot)
            windows {
                packageVersion = "0.1.6"
                menuGroup = "JukeKart"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                iconFile.set(project.file("src/main/resources/icon.ico"))
                upgradeUuid = "9f7d6e4c-2a15-4c81-b71d-8e9a45f01601"
            }
            macOS {
                packageVersion = "1.0.6"
                dmgPackageVersion = "1.0.6"
                pkgPackageVersion = "1.0.6"
            }
            linux {
                packageVersion = "0.1.6"
            }
        }
    }
}
