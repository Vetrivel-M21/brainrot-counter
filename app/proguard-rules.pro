# ==============================================================================
# ProGuard / R8 Rules for BrainRot Counter
# ==============================================================================

# 1. Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-dontwarn androidx.room.paging.**

# 2. DataStore Preferences
-keepclassmembers class * extends androidx.datastore.preferences.core.Preferences {
    *;
}

# 3. Lottie Animations
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# 4. Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# 5. WorkManager Workers (for MidnightRolloverWorker)
-keep class * extends androidx.work.Worker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# 6. Domain, Entity & State Models
-keep class com.brainrotcounter.app.data.local.DailyCountEntity { *; }
-keep class com.brainrotcounter.app.domain.BrainState { *; }
-keep class com.brainrotcounter.app.domain.DetectionMode { *; }
-keep class com.brainrotcounter.app.domain.detection.ReelsScreenDetector$DetectionResult { *; }

# 7. Strip verbose/debug logging in release build
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
