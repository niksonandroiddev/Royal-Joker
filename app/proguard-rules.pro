-keep class androidx.work.** { *; }

-obfuscationdictionary proguard-dict.txt
-classobfuscationdictionary proguard-dict.txt
-packageobfuscationdictionary proguard-dict.txt
-repackageclasses ''
-allowaccessmodification
-renamesourcefileattribute ''
-keepattributes !SourceFile,!LineNumberTable,!LocalVariableTable,!LocalVariableTypeTable

-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-keep class com.appsflyer.** { *; }
-dontwarn com.appsflyer.**
-dontwarn com.onesignal.**

-keep public class com.android.installreferrer.** { *; }
