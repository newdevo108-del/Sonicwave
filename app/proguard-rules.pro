# SonicWave ProGuard / R8 Rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Room entities & generated classes
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }

# Keep audio effects & media services
-keep class android.media.audiofx.** { *; }
-keep class com.example.audio.** { *; }
-keep class com.example.data.** { *; }

# Keep Coil & optional OkHttp warnings
-dontwarn coil.**
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class com.example.ui.theme.AppIcons** { *; }
