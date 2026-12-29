# English Urdu Stories for Kids ProGuard / R8 Rules
# Note: isMinifyEnabled is currently false in app/build.gradle.kts for predictable export builds.
# These rules protect critical runtime classes if you enable R8 shrinking in Android Studio later.

# Keep line numbers for readable crash stack traces in Play Console
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep DataStore protobuf / preferences runtime classes
-keep class androidx.datastore.** { *; }

# Keep org.json classes referenced by GeminiByoClient
-keep class org.json.** { *; }

# Preserve Android Keystore & cryptographic provider classes used by SecureApiKeyStore
-keep class android.security.keystore.** { *; }
-keep class javax.crypto.** { *; }

# Keep ViewModel subclasses instantiated via factory/reflection
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Avoid R8 warnings on optional unused annotation references
-dontwarn org.jetbrains.annotations.**
