-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

# App entry points, playback service, and home-screen widget provider
-keep class com.example.mymusic.MainActivity
-keep class com.example.mymusic.PlaybackService
-keep class com.example.mymusic.MusicWidgetProvider
-keep class * extends android.appwidget.AppWidgetProvider { *; }
-keep class * extends androidx.media3.session.MediaSessionService { *; }

# Media3 consumer rules handle reflective renderers/extractors; keep warnings quiet
-dontwarn androidx.media3.**

# Google Play Services Code Scanner / ML Kit (rely on AAR consumer rules + manifest entry)
-keep @interface com.google.android.gms.internal.mlkit_code_scanner.*
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.errorprone.**
-dontwarn javax.annotation.**

# JAudioTagger: FrameBody* classes are loaded reflectively by frame ID and copied via ID3Tags.copyObject
-keep class org.jaudiotagger.tag.id3.framebody.FrameBody* {
    public <init>(...);
}
-keepclassmembers class org.jaudiotagger.tag.id3.**,org.jaudiotagger.tag.datatype.**,org.jaudiotagger.tag.lyrics3.** {
    public <init>(...);
}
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
