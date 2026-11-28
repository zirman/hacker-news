@file:Suppress("OPT_IN_USAGE")
@file:OptIn(DelicateMetroGradleApi::class)

import dev.zacsweers.metro.gradle.DelicateMetroGradleApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("com.google.devtools.ksp")
    id("dev.zacsweers.metro")
    id("io.github.takahirom.roborazzi")
    id("androidx.annotation.keep")
    id("detekt-rules")
}
val libs: VersionCatalog = the<VersionCatalogsExtension>().named("libs")
kotlin {
    android {
        compileSdk {
            val (major, _, minor) = checkNotNull(
                """^(\d+)(\.(\d+))?$""".toRegex()
                    .matchEntire(libs.findVersion("compileSdk").get().requiredVersion),
            ).destructured
            version = release(major.toInt()) {
                minorApiLevel = minor.toInt()
            }
        }
        // compileSdkPreview = libs.findVersion("compileSdkPreview").get().requiredVersion
        minSdk {
            val (major) = checkNotNull(
                """^(\d+)$""".toRegex()
                    .matchEntire(libs.findVersion("minSdk").get().requiredVersion),
            ).destructured
            version = release(major.toInt())
        }
        // minSdkPreview = libs.findVersion("minSdkPreview").get().requiredVersion
        buildToolsVersion = libs.findVersion("buildToolsVersion").get().requiredVersion
        enableCoreLibraryDesugaring = true
        packaging {
            resources {
                excludes += "/META-INF/versions/9/previous-compilation-data.bin"
                excludes += "/META-INF/{AL2.0,LGPL2.1}"
            }
        }
        lint {
            warningsAsErrors = true
            baseline = file("lint-baseline.xml")
        }
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(libs.findVersion("jvmTarget").get().requiredVersion))
        }
    }
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(libs.findVersion("jvmTarget").get().requiredVersion))
        }
    }
    iosArm64()
    iosSimulatorArm64()
    js {
        browser()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    jvmToolchain(libs.findVersion("jvmToolchain").get().requiredVersion.toInt())
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core"))
        }
        commonTest.dependencies {
            implementation(libs.findBundle("commonTest").get())
            implementation(libs.findLibrary("composeUiTest").get())
        }
        jvmMain.dependencies {
            implementation(libs.findBundle("jvmMain").get())
        }
        webMain.dependencies {
//            implementation(libs.findBundle("webMain").get())
        }
        wasmJsMain.dependencies {
//            npm("@sqlite.org/sqlite-wasm", "3.5.1-build1")
//            npm("sqlite-wasm-worker", project.file("sqlite-wasm-worker"))
        }
//        commonTest {
//            kotlin.srcDir("build/generated/ksp/android/androidDebug/screenshotTest")
//            // dependsOn(commonMain.get())
//            dependencies {
//                implementation(libs.findBundle("commonTest").get())
//            }
//        }
    }
}
dependencies {
    coreLibraryDesugaring(libs.findLibrary("desugarJdkLibsNio").get())
    kspAndroid(project(":injection-processor"))
    kspAndroid(project(":screenshot-processor"))
    lintChecks(libs.findLibrary("composeLintChecks").get())
}
compose {
    resources {
        publicResClass = true
        generateResClass = always
    }
}
metro {
    enableTopLevelFunctionInjection = true
    generateContributionHintsInFir = true
    enableKotlinVersionCompatibilityChecks = false
}
roborazzi {
    outputDir.set(file("src/commonTest/screenshotTest"))
    // Directory for comparison images (Experimental option)
    compare {
        outputDir.set(file("build/roborazzi/comparison"))
    }
}
