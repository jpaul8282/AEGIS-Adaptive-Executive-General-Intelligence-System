# ==============================================================================
# AEGIS DEFENSE SYSTEM // SECURE SOFTWARE FRAMEWORK (SSF) LEVEL-V
# PROGUARD / R8 COMPILER SECURITY & OBFUSCATION SPECIFICATION
# ==============================================================================
# Target Engine: Android R8 / ProGuard Optimizer
# Compliance: NIST SSDF SP 800-218 | OWASP MASVS v2.1.0 Level-2 | PCI-SSF
# Classification: HIGH ASSURANCE // MISSION-CRITICAL
# ==============================================================================

# ------------------------------------------------------------------------------
# 1. GLOBAL OPTIMIZATION, OBFUSCATION & SHRINKING DIRECTIVES
# ------------------------------------------------------------------------------
# Run up to 5 aggressive optimization passes to collapse unused code branches
-optimizationpasses 5

# Allow access modifications for aggressive inlining and class merging
-allowaccessmodification

# Merge interfaces aggressively to flatten call hierarchies
-mergeinterfacesaggressively

# Repackage all obfuscated classes into a unified cybernetic namespace to
# thwart reverse-engineering attempts based on directory inspection.
-repackageclasses 'com.example.shield'

# Do not generate mixed case class names for cross-filesystem compatibility
-dontusemixedcaseclassnames

# Keep library classes from being silently skipped during class hierarchy resolution
-dontskipnonpubliclibraryclasses
-dontskipnonpubliclibraryclassmembers

# Print detailed processing metrics and mapping transformations
-verbose

# ------------------------------------------------------------------------------
# 2. SOURCE FILE & STACK TRACE SANITIZATION
# ------------------------------------------------------------------------------
# Obfuscate the source file name across bytecode to prevent leaking original
# local paths, developer identities, or confidential architecture filenames.
-renamesourcefileattribute SourceFile

# Preserve line numbers and source file attributes so that Google Play Console
# and crash monitoring can retrace stack traces using the generated mapping.txt.
-keepattributes SourceFile,LineNumberTable

# Preserve critical runtime annotations, generic signatures, and inner classes
# necessary for Kotlin Coroutines, Moshi, Room, and Jetpack Compose.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ------------------------------------------------------------------------------
# 3. DEBUG LOG ERASURE & TELEMETRY SANITIZATION
# ------------------------------------------------------------------------------
# Strip all verbose and debug logs from release binaries to prevent accidental
# leakage of PII, encrypted tokens, or internal execution states via logcat.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# ------------------------------------------------------------------------------
# 4. ANDROIDX SECURITY & HARDWARE KEYSTORE (TINK / AES-256 GCM)
# ------------------------------------------------------------------------------
# Keep AndroidX Crypto and Google Tink cryptographic primitives intact.
# Obfuscating Tink reflection or KeyStore providers will destroy decryption keys.
-keep class androidx.security.crypto.** { *; }
-keep interface androidx.security.crypto.** { *; }

-keep class com.google.crypto.tink.** { *; }
-keep interface com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# Protect Java Security and KeyStore SPI classes used by EncryptedSharedPreferences
-keepclassmembers class * extends java.security.KeyStore$Entry { *; }
-keepclassmembers class * extends java.security.Key { *; }
-keep class java.security.KeyStore { *; }

# ------------------------------------------------------------------------------
# 5. ROOM PERSISTENCE ENGINE & SQLITE DAOS
# ------------------------------------------------------------------------------
# Keep Room database schemas, entities, and DAO implementations generated via KSP.
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# Keep all AEGIS entity data classes and their getters/setters/fields
-keep class com.example.data.*Entity* { *; }
-keep class com.example.data.** extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

-keepclassmembers class * {
    @androidx.room.Query <methods>;
    @androidx.room.Insert <methods>;
    @androidx.room.Update <methods>;
    @androidx.room.Delete <methods>;
    @androidx.room.RawQuery <methods>;
}

# ------------------------------------------------------------------------------
# 6. MOSHI & KOTLIN JSON SERIALIZATION
# ------------------------------------------------------------------------------
# Keep Moshi annotations and generated JSON adapters for API payloads
-keep class com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**

-keepattributes RuntimeVisibleAnnotations
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}

# Keep Kotlin metadata for reflection and sealed classes
-keep class kotlin.Metadata { *; }
-keepclassmembers class * extends java.lang.Enum { *; }

# ------------------------------------------------------------------------------
# 7. KOTLIN COROUTINES & ASYNC FLOW
# ------------------------------------------------------------------------------
# Ensure Coroutine state machines, continuations, and dispatchers are not broken
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory { *; }
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler { *; }
-keepclassmembernames class kotlinx.coroutines.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# ------------------------------------------------------------------------------
# 8. JETPACK COMPOSE RUNTIME & COMPILER INTRINSICS
# ------------------------------------------------------------------------------
# Keep Compose compiler metadata, slot tables, and recomposition groups
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}

# ------------------------------------------------------------------------------
# 9. ANDROIDX CREDENTIAL MANAGER & GOOGLE ID AUTHENTICATION
# ------------------------------------------------------------------------------
# Keep Credential Manager entry points and Google ID options for secure SSO
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**

# ------------------------------------------------------------------------------
# 10. FIREBASE AUTH & APP CHECK INTEGRATION
# ------------------------------------------------------------------------------
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-dontwarn com.google.firebase.**

# ------------------------------------------------------------------------------
# 11. ANDROIDX BIOMETRIC API PROTECTION
# ------------------------------------------------------------------------------
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**
-keepclassmembers class androidx.biometric.BiometricPrompt** {
    public *;
}

# ------------------------------------------------------------------------------
# 12. DALVIK EXECUTABLE (DEX) & R8 BYTECODE OPTIMIZATIONS
# ------------------------------------------------------------------------------
# Aggressive inlining, class flattening, and method dispatch devirtualization
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-overloadaggressively
-flattenpackagehierarchy 'com.example.shield'

# Devirtualize and prune dead synthetic accessors for compact classes.dex
-assumenosideeffects class java.lang.String {
    public java.lang.String trim();
}

# Suppress harmless warnings for optimized multi-dex packaging
-dontwarn kotlin.**
-dontwarn kotlinx.**
-dontwarn okio.**

# ==============================================================================
# END OF AEGIS SSF PROGUARD & DEX OPTIMIZATION SPECIFICATION
# ==============================================================================

