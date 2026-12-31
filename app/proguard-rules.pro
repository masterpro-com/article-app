# R8 / ProGuard rules for Article Edu (release hardening)

# Keep JNI native methods intact (required for offline speech engine)
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}
-keep class online.uzarticle.edu.data.TinyAsrEngine { *; }
-keep class online.uzarticle.edu.data.MediaSubtitleGenerator { *; }

# Keep Android components & FileProvider
-keep class online.uzarticle.edu.data.SubtitleStudioService { *; }
-keep class online.uzarticle.edu.data.MediaActionReceiver { *; }
-keep class online.uzarticle.edu.data.StudyReminderReceiver { *; }
-keep class androidx.core.content.FileProvider { *; }

# Keep data models used across JSON / navigation
-keep class online.uzarticle.edu.data.ModelsKt { *; }
-keep class online.uzarticle.edu.data.** {
    <fields>;
    <init>(...);
}

# Preserve line numbers for readable crash reports without leaking names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Suppress noisy warnings from optional dependencies
-dontwarn org.jetbrains.annotations.**
-dontwarn javax.annotation.**
-dontwarn com.sun.jna.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Strip verbose/debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
