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
    val propertiesFile = file("app.properties")
    if (propertiesFile.exists()) {
        val fileContent = providers.fileContents(layout.projectDirectory.file("app.properties")).asText.orNull
        if (fileContent != null) {
            load(fileContent.byteInputStream())
        }
    }
})

val date by extra(LocalDate.now().toString())

// Versión de la app
val appVersionName by extra("1.1.1")
val appVersionCode by extra(3)

val appPackageName by extra("com.jimenezgarciaca.recipes4android")

tasks.register("printVersionName") {
    val printedVersion = appVersionName
    doLast { println(printedVersion) }
}
