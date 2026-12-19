@file:Suppress("OPT_IN_USAGE")

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("com.google.devtools.ksp")
    id("dev.zacsweers.metro")
    id("androidx.annotation.keep")
    id("detekt-rules")
    id("io.github.takahirom.roborazzi")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("com.google.firebase.firebase-perf")
}
val libs: VersionCatalog = the<VersionCatalogsExtension>().named("libs")
kotlin {
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(libs.findVersion("jvmToolchain").get().requiredVersion))
    }
}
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
    buildToolsVersion = libs.findVersion("buildToolsVersion").get().requiredVersion
    defaultConfig {
        minSdk {
            val (major) = checkNotNull(
                """^(\d+)$""".toRegex()
                    .matchEntire(libs.findVersion("minSdk").get().requiredVersion),
            ).destructured
            version = release(major.toInt())
        }
        targetSdk {
            val (major) = checkNotNull(
                """^(\d+)$""".toRegex()
                    .matchEntire(libs.findVersion("targetSdk").get().requiredVersion),
            ).destructured
            version = release(major.toInt())
        }
        // targetSdkPreview = libs.findVersion("targetSdkPreview").get().requiredVersion
        // reduces apk sizes by not including unsupported languages
        androidResources {
            @Suppress("UnstableApiUsage")
            localeFilters += listOf("en", "es")
        }
        vectorDrawables {
            useSupportLibrary = true
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility =
            JavaVersion.toVersion(libs.findVersion("jvmTarget").get().requiredVersion.toInt())
        targetCompatibility =
            JavaVersion.toVersion(libs.findVersion("jvmTarget").get().requiredVersion.toInt())
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/versions/9/previous-compilation-data.bin"
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                project.file("proguard-rules.pro"),
            )
        }
    }
    lint {
        warningsAsErrors = true
        baseline = file("lint-baseline.xml")
    }
}
dependencies {
    implementation(project(":core"))
    coreLibraryDesugaring(libs.findLibrary("desugarJdkLibsNio").get())
    ksp(project(":injection-processor"))
    ksp(project(":screenshot-processor"))
    lintChecks(libs.findLibrary("composeLintChecks").get())
    debugImplementation(libs.findLibrary("uiTestManifest").get())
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
    // outputDir.set(file("src/commonTest/screenshotTest"))
    // Directory for comparison images (Experimental option)
    compare {
        outputDir.set(file("build/roborazzi/comparison"))
    }
}
