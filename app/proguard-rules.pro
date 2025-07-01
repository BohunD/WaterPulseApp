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

# Keep Room entities (if used with Room database)
-keep class com.hydroguru.app.data.db.** { *; }
-keepclassmembers class com.hydroguru.app.data.db.** {
    <fields>;
}