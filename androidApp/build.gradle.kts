plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose)
}

val appVersionName: String by rootProject.extra
val appVersionCode: Int by rootProject.extra
val appPackageName: String by rootProject.extra

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activityCompose)
    debugImplementation(libs.ui.tooling)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
}

android {
    namespace = "com.jimenezgarciaca.recipes4android"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
        targetSdk = 36

        applicationId = appPackageName

        versionName = appVersionName
        versionCode = appVersionCode

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    // Firma de la variante release: el workflow de GitHub Actions deja la clave
    // de los secretos en un temporal del runner (SIGNING_KEYSTORE_PATH).
    // En local se puede usar androidApp/release.jks, que git ignora.
    val releaseKeystore = System.getenv("SIGNING_KEYSTORE_PATH")?.let { file(it) } ?: file("release.jks")

    signingConfigs {
        create("release") {
            storeFile = releaseKeystore
            storePassword = System.getenv("SIGNING_STORE_PASSWORD")
            keyAlias = System.getenv("SIGNING_KEY_ALIAS")
            keyPassword = System.getenv("SIGNING_KEY_PASSWORD")?.takeIf { it.isNotEmpty() }
                ?: System.getenv("SIGNING_STORE_PASSWORD")
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            if(releaseKeystore.exists()) signingConfig = signingConfigs["release"]
        }
    }

    androidResources {
        generateLocaleConfig = true
    }
}
