# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

-keepattributes SourceFile,LineNumberTable

-keep class com.mapbox.common.** { *; }
-keep interface com.mapbox.common.** { *; }

-keep class * extends com.mapbox.common.ResultCallback { *; }
-dontwarn com.mapbox.common.**

-keepclasseswithmembernames class * {
    native <methods>;
}

-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses,EnclosingMethod
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-dontwarn retrofit2.**

-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclassmembers enum * { *; }

-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**

-keep class com.andreafilice.lavorami.supabase.** { *; }
-keep interface com.andreafilice.lavorami.supabase.** { *; }

-keep interface com.andreafilice.lavorami.APIWorks { *; }

-keep class com.andreafilice.lavorami.EventDescriptor { *; }
-keep class com.andreafilice.lavorami.VariablesDescriptor { *; }
-keep class com.andreafilice.lavorami.RequirementsDescriptor { *; }
-keep class com.andreafilice.lavorami.MetroStatusDescriptor { *; }
-keep class com.andreafilice.lavorami.*Descriptor { *; }

-keep class com.andreafilice.lavorami.AccountManagement { *; }
-keep class com.andreafilice.lavorami.ChangeUsername { *; }
-keep class com.andreafilice.lavorami.DatabaseDataPreferences { *; }
-keep class com.andreafilice.lavorami.LinesActivity { *; }
-keep class com.andreafilice.lavorami.LinesDetailActivity { *; }
-keep class com.andreafilice.lavorami.MainActivity { *; }
-keep class com.andreafilice.lavorami.SettingsActivity { *; }
-keep class com.andreafilice.lavorami.RetrofitManager { *; }

-keep class * extends **.GeneratedMessageLite { *; }
-keepclassmembers class * extends **.GeneratedMessageLite {
    <fields>;
}
-dontwarn com.google.protobuf.**
-dontwarn **.protobuf.**

-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**