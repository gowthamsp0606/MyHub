# Proguard / R8 Keep Rules for MyHub

# Room Database & Entities
-keep class androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
    <methods>;
}
-keep @androidx.room.Dao interface * {
    <methods>;
}
-keep @androidx.room.Entity class * {
    <fields>;
    <methods>;
}
-keep class com.gowth.myhub.data.model.** { *; }
-keep class com.gowth.myhub.data.database.** { *; }

# Android Architecture Components & DataStore
-keep class androidx.lifecycle.** { *; }
-keep class androidx.datastore.** { *; }

# BroadcastReceivers, Services, and Core Application Entrypoints
-keep class com.gowth.myhub.MyHubApplication { *; }
-keep class com.gowth.myhub.MainActivity { *; }
-keep class com.gowth.myhub.reminder.** { *; }
-keep class com.gowth.myhub.util.CrashHandler** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Jetpack Compose & Navigation
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.navigation.** { *; }
-keep class com.gowth.myhub.ui.navigation.Screen** { *; }
-keep class com.gowth.myhub.ui.theme.** { *; }
