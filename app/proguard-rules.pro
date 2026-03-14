# Project-wide ProGuard rules
-keepattributes Signature
-keepattributes *Annotation*

# Keep game model classes
-keep class com.brainplay.games.data.** { *; }

# Keep AdMob
-keep class com.google.android.gms.ads.** { *; }
