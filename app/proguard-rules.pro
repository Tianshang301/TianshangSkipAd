-keep class com.example.skipads.SkipAdAccessibilityService { *; }
-keepclassmembers class * extends android.accessibilityservice.AccessibilityService {
    <methods>;
}
-dontwarn android.accessibilityservice.**