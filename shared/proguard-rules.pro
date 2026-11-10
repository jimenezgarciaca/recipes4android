# Consumer ProGuard rules for :shared
# Applied automatically to any Android consumer that runs R8/ProGuard.

# Ktor
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**

# Kotlinx serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.jimenezgarciaca.recipes4android.**$$serializer { *; }
-keepclassmembers class com.jimenezgarciaca.recipes4android.** { *** Companion; }
-keepclasseswithmembers class com.jimenezgarciaca.recipes4android.** { kotlinx.serialization.KSerializer serializer(...); }

