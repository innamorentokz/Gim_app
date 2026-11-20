# [START:TASK-025] Production ProGuard and R8 Optimization Rules for The Iron Apex

# --- Kotlin Coroutines ---
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# --- Koin Dependency Injection ---
-keep class org.koin.** { *; }
-keep interface org.koin.** { *; }
-dontwarn org.koin.**

# --- Room Persistence Library ---
-keep class androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class * implements androidx.room.migration.Migration { *; }
-keep class com.gym.core.database.entity.** { *; }
-keep class com.gym.core.database.dao.** { *; }
-keep class com.gym.core.database.converter.** { *; }
-keep class com.gym.core.database.migration.** { *; }
-keep class com.gym.core.database.backup.** { *; }

# --- Domain & Model Serializables ---
-keep class com.gym.core.model.** { *; }
-keep enum com.gym.core.model.** { *; }

# --- Jetpack Compose Runtime & UI ---
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }

# --- Media3 / ExoPlayer (Coach Video Review) ---
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# --- Coil (Exercise GIF & Animation Loader) ---
-keep class coil.** { *; }
-dontwarn coil.**
# [END:TASK-025]
