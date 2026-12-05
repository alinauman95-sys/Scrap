# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Preserve BuildConfig fields in Release R8 builds
-keep class com.example.BuildConfig { *; }

# Preserve Firestore POJO serialization/deserialization models
-keepnames class com.example.data.repository.**Doc
-keepclassmembers class com.example.data.repository.**Doc {
    <init>(...);
    <fields>;
}
-keepnames class com.example.data.repository.Cloud**Record
-keepclassmembers class com.example.data.repository.Cloud**Record {
    <init>(...);
    <fields>;
}
-keepnames class com.example.data.model.**
-keepclassmembers class com.example.data.model.** {
    <init>(...);
    <fields>;
}

# Preserve WorkManager CoroutineWorker classes instantiated via reflection
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class com.example.worker.** { *; }

# Keep ZXing QR generator internals
-keep class com.google.zxing.** { *; }

# Keep Jetpack Credential Manager & Google Identity Services
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Firebase App Check, Firestore, reCAPTCHA, and Auth SDK internals
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.android.recaptcha.** { *; }
-keep class com.google.android.gms.auth.** { *; }

# Keep ML Kit Text Recognition & Firebase AI Logic SDK internals
-keep class com.google.mlkit.** { *; }
-keep class com.google.firebase.ai.** { *; }
-dontwarn com.google.mlkit.**

# Preserve coroutine debug/exception handling metadata
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
