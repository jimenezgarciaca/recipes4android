import java.time.LocalDate
import java.util.Properties

plugins {
    alias(libs.plugins.multiplatform).apply(false)
    alias(libs.plugins.compose.compiler).apply(false)
    alias(libs.plugins.compose).apply(false)
    alias(libs.plugins.android.application).apply(false)
    alias(libs.plugins.android.kmp.library).apply(false)
    alias(libs.plugins.kotlinx.serialization).apply(false)
    alias(libs.plugins.buildConfig).apply(false)
    alias(libs.plugins.aboutlibraries) apply false
}

val prop by extra(Properties().apply {
    val propertiesFile = file("kitshn.properties")
    if (propertiesFile.exists()) {
        val fileContent = providers.fileContents(layout.projectDirectory.file("kitshn.properties")).asText.orNull
        if (fileContent != null) {
            load(fileContent.byteInputStream())
        }
    }
})

val date by extra(LocalDate.now().toString())

// Versión propia del fork (base: kitshn 2.1.6)
val kitshnVersionName by extra("1.0.0")
val kitshnVersionCode by extra(1)

val kitshnAndroidPackageName by extra("com.jimenezgarciaca.recipes4android")

tasks.register("printVersionName") {
    val printedVersion = kitshnVersionName
    doLast { println(printedVersion) }
}
