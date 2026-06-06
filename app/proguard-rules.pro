# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <methods>;
}
-keep @kotlinx.serialization.Serializable class * { *; }

# Retrofit API interface
-keep interface dev.alsatianconsulting.gitvanity.data.api.GitHubApi { *; }

# Room entities (field names must survive obfuscation for KSP-generated code)
-keep class dev.alsatianconsulting.gitvanity.data.local.entity.** { *; }

# Tink (pulled in by security-crypto) references errorprone annotations at compile time only
-dontwarn com.google.errorprone.annotations.CanIgnoreReturnValue
-dontwarn com.google.errorprone.annotations.CheckReturnValue
-dontwarn com.google.errorprone.annotations.Immutable
-dontwarn com.google.errorprone.annotations.RestrictedApi
