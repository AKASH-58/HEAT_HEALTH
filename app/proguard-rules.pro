# HEAT-HEALTH Production ProGuard / R8 Keep Rules

# Keep Reflection & Serialization attributes
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable

# Gson & Retrofit DTO Serialization
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.heathealth.app.network.dto.** { *; }
-keep class com.heathealth.app.data.model.** { *; }
-keep class com.heathealth.app.data.local.entity.** { *; }

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomOpenHelper
-dontwarn androidx.room.paging.**

# WorkManager Workers
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends android.content.BroadcastReceiver

# OpenStreetMap / osmdroid
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**

# OkHttp & Retrofit
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }

# Coroutines
-dontwarn kotlinx.coroutines.**
