-keep class com.rahat.expressivealarm.data.** { *; }
-keep class com.rahat.expressivealarm.engine.** { *; }
-keep enum com.rahat.expressivealarm.** { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <methods>;
}
-keep class org.json.** { *; }
-dontwarn kotlin.**
