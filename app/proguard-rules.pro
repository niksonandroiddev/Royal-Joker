# --- Launch-routing subsystem keep rules ---

# WebView JS bridge surface (none exposed today, but keep annotated members safe).
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Raw-binder provider reflection safety: keep Parcel/Bundle marshalling intact.
-keepclassmembers class com.lilyxgame.c.data.id.** { *; }

# Third-party SDKs used by the launch flow.
-keep class com.appsflyer.** { *; }
-dontwarn com.appsflyer.**
-keep class com.onesignal.** { *; }
-dontwarn com.onesignal.**
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# The encoded-literal decoder must not be inlined/renamed in a way that breaks
# the int-array constant folding.
-keep class com.lilyxgame.c.core.util.Cx { *; }
-keep class com.lilyxgame.c.core.util.Vx { *; }
