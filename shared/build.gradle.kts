import com.android.build.gradle.internal.tasks.CompileArtProfileTask
import java.util.Properties

plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.buildConfig)
    alias(libs.plugins.aboutlibraries)
}

val prop: Properties by rootProject.extra
val appVersionName: String by rootProject.extra
val appVersionCode: Int by rootProject.extra
val appPackageName: String by rootProject.extra

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    jvmToolchain(21)

    android {
        namespace = "com.jimenezgarciaca.recipes4android.shared"
        compileSdk = 37
        minSdk = 26

        androidResources.enable = true

        optimization {
            consumerKeepRules.apply {
                publish = true
                file("proguard-rules.pro")
            }
        }
    }

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.material3.adaptive.navigation.suite)
            implementation(libs.material.icons.extended)

            implementation(libs.runtime)
            implementation(libs.foundation)
            implementation(libs.components.resources)
            implementation(libs.ui.tooling.preview)
            implementation(libs.lifecycle.viewmodel.compose)

            implementation(libs.compose.material.expressive)

            implementation(libs.adaptive)
            implementation(libs.adaptive.layout)
            implementation(libs.adaptive.navigation)

            implementation(libs.kermit)
            implementation(libs.kotlinx.coroutines.core)

            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.serialization)
            implementation(libs.ktor.client.logging)

            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.navigation.composee)

            implementation(libs.kotlinx.serialization.json)

            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.no.arg)
            implementation(libs.multiplatform.settings.coroutines)
            implementation(libs.multiplatform.settings.make.observable)

            implementation(libs.kotlinx.datetime)
            implementation(libs.human.readable)

            implementation(libs.aboutlibraries.core)
            implementation(libs.aboutlibraries.compose.m3)

            implementation(libs.multiplatform.markdown.renderer)
            implementation(libs.multiplatform.markdown.renderer.m3)

            implementation(libs.compose.placeholder.material)
            implementation(libs.compose.placeholder)
            implementation(libs.uri.kmp)

            api(project.dependencies.platform(libs.koin.bom))
            api(libs.koin.core)
            api(libs.koin.compose)
            api(libs.koin.compose.viewmodel)
        }

        androidMain {
            dependencies {
                implementation(libs.androidx.activityCompose)
                implementation(libs.kotlinx.coroutines.android)
                implementation(libs.ktor.client.okhttp)

                implementation(libs.accompanist.systemuicontroller)

                implementation(libs.androidx.browser)

                implementation(libs.androidx.ui.android)

                implementation(libs.material)

                api(project.dependencies.platform(libs.koin.bom))
                api(libs.koin.android)
            }
        }
    }
}

aboutLibraries {
    export.excludeFields.add("generated")
}

dependencies {
    androidRuntimeClasspath(libs.ui.tooling)
}

compose.resources {
    packageOfResClass = "com.jimenezgarciaca.recipes4android.resources"
}

buildConfig {
    packageName("com.jimenezgarciaca.recipes4android.shared")

    // build properties
    buildConfigField("VERSION_NAME", appVersionName)
    buildConfigField("VERSION_CODE", appVersionCode)

    buildConfigField("PACKAGE_VERSION_NAME", appVersionName)
    buildConfigField("PACKAGE_VERSION_CODE", appVersionCode)

    buildConfigField("PACKAGE_ANDROID_NAME", appPackageName)

    // app.properties
    buildConfigField("ABOUT_GITHUB", prop.getProperty("about.github"))
    buildConfigField("ABOUT_UPSTREAM", prop.getProperty("about.upstream"))
}

// fix for F-Droid
tasks.withType<CompileArtProfileTask> {
    enabled = false
}
