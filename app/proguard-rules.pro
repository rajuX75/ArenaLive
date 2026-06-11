# =====================================================================
# ArenaLive — R8 / ProGuard rules
# =====================================================================
# These rules are loaded only for the `release` build type, where
# isMinifyEnabled / isShrinkResources are turned on.
#
# Goals:
#   1. Strip debug logs and source line numbers in release.
#   2. Keep what AndroidX Media3 / ExoPlayer needs (it does reflection
#      based extension class lookups for HLS/DASH/SmoothStreaming).
#   3. Keep Moshi/Kotlin metadata so JSON parsing of the IPTV catalog
#      survives obfuscation.
#   4. Keep Room / Compose entry points.
# =====================================================================

# ---------- General / housekeeping ----------
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keepattributes Exceptions

# Strip Log.d / Log.v / Log.i out of release builds entirely.
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Keep line numbers but hide source filenames for cleaner stack traces.
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable

# ---------- Kotlin metadata (needed for Moshi codegen) ----------
-keep class kotlin.Metadata { *; }
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}

# ---------- AndroidX Media3 / ExoPlayer ----------
# ExoPlayer resolves HLS/DASH/SmoothStreaming media sources reflectively
# via MEDIA_SOURCE_FACTORY service-loader-like lookup. Keep everything
# in the extension packages so it survives shrinking.
-keep class androidx.media3.exoplayer.hls.** { *; }
-keep class androidx.media3.exoplayer.dash.** { *; }
-keep class androidx.media3.exoplayer.smoothstreaming.** { *; }
-keep class androidx.media3.datasource.** { *; }
-keep class androidx.media3.common.** { *; }
-keep class androidx.media3.session.** { *; }
-dontwarn androidx.media3.**

# ---------- OkHttp / Okio ----------
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**

# ---------- Retrofit / Moshi ----------
-dontwarn retrofit2.**
-keep class com.squareup.moshi.** { *; }
-keep interface com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson   <methods>;
}

# ---------- Room ----------
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao    class *
-dontwarn androidx.room.paging.**

# ---------- App data models — kept by name so Moshi reflection works ----------
-keep class com.example.data.** { *; }

# ---------- Jetpack Compose ----------
-dontwarn androidx.compose.**
-keep class androidx.compose.runtime.** { *; }
