-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

# App entry points, playback service, and home-screen widget provider
-keep class com.example.mymusic.MainActivity { *; }
-keep class com.example.mymusic.PlaybackService { *; }
-keep class com.example.mymusic.MusicWidgetProvider { *; }
-keep class com.example.mymusic.MusicWidgetProvider$** { *; }
-keep class * extends android.appwidget.AppWidgetProvider { *; }
-keep class * extends androidx.media3.session.MediaSessionService { *; }

# Media3 (ExoPlayer + MediaSession + DefaultMediaNotificationProvider)
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Google Play Services Code Scanner / ML Kit
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.errorprone.**
-dontwarn javax.annotation.**

# ZXing QR generator
-keep class com.google.zxing.** { *; }

# JAudioTagger (ID3/MP4/FLAC/Vorbis tag & cover art reading/writing)
-keep class org.jaudiotagger.** { *; }
-dontwarn org.jaudiotagger.**
-dontwarn java.awt.**
-dontwarn javax.swing.**

# Reflection / enums / Parcelable / Kotlin Keep annotations
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
