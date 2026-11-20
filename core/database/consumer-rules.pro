# [START:TASK-025] Core database consumer ProGuard/R8 keep rules
# Room Entities, DAOs, TypeConverters and RoomDatabase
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

# SQLite Support
-keep class androidx.sqlite.db.** { *; }
# [END:TASK-025]
