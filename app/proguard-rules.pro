# Keep all model classes and their members
-keep class com.hydroguru.app.domain.models.** { *; }

# Keep enums and their values
-keepclassmembers enum com.hydroguru.app.domain.models.* { *; }

# Gson specific rules
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-dontwarn com.google.gson.**

# Prevent R8 from removing or renaming fields used by Gson
-keepclassmembers class com.hydroguru.app.domain.models.** {
    <fields>;
}

# Keep specific classes used in Gson serialization/deserialization
-keep class com.hydroguru.app.domain.models.User { *; }
-keep class com.hydroguru.app.domain.models.Challenge { *; }
-keep class com.hydroguru.app.domain.models.AppSettings { *; }
-keep class com.hydroguru.app.domain.models.Notification { *; }
-keep class com.hydroguru.app.domain.models.Record { *; }
-keep class com.hydroguru.app.domain.models.Sound { *; }
-keep class com.hydroguru.app.domain.models.TipInfo { *; }
-keep class com.hydroguru.app.domain.models.OnboardingQuestion { *; }
-keep class com.hydroguru.app.domain.models.CustomPair { *; }

# Keep Room entities (if used with Room database)
-keep class com.hydroguru.app.data.db.** { *; }
-keepclassmembers class com.hydroguru.app.data.db.** {
    <fields>;
}

-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

# Firebase Auth core
-keep class com.google.firebase.auth.** { *; }
-dontwarn com.google.firebase.auth.**

# If using phone auth
-keep class com.google.firebase.auth.internal.** { *; }

# If using Google Sign-In
-keep class com.google.android.gms.auth.api.signin.** { *; }
-dontwarn com.google.android.gms.auth.api.signin.**

-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**

-keep class com.google.android.gms.common.api.** { *; }
-keep class com.google.android.gms.tasks.** { *; }
-dontwarn com.google.android.gms.**

-keep class com.google.gson.** { *; }

-keep class com.google.gson.** { *; }
-keep class com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.reflect.TypeToken
-keep public class * implements java.lang.reflect.Type

-keep class androidx.** { *; }
-dontwarn androidx.**

-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

-keep class com.google.auto.value.** { *; }

-keep class androidx.appcompat.graphics.drawable.DrawableWrapper { *; }
-dontwarn androidx.appcompat.graphics.drawable.DrawableWrapper

# AutoValue annotations and generated classes
-keep class com.google.auto.value.AutoValue { *; }
-keep class com.google.auto.value.AutoValue$Builder { *; }
-dontwarn com.google.auto.value.**
-dontwarn com.google.auto.value.AutoValue$Builder

# Fix missing internal AppCompat class
-keep class androidx.appcompat.graphics.drawable.DrawableWrapper { *; }
-dontwarn androidx.appcompat.graphics.drawable.DrawableWrapper

# Fix AutoValue-related issues in test framework
-keep class com.google.auto.value.AutoValue { *; }
-keep class com.google.auto.value.AutoValue$Builder { *; }
-dontwarn com.google.auto.value.**

# Optional but useful
-keepattributes Signature
-keepattributes *Annotation*

-dontwarn androidx.appcompat.graphics.drawable.DrawableWrapper
-dontwarn com.google.auto.value.AutoValue$Builder
-dontwarn com.google.auto.value.AutoValue

