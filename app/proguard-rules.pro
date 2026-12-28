# Splitr release rules. Most libraries (Room, WorkManager, Play Services Nearby, Compose, ZXing
# embedded) ship their own consumer rules; these cover what's created by name at runtime.

# Room: the generated database and DAO implementations are found by name
-keep class * extends androidx.room.RoomDatabase
-keep class app.splitr.data.SplitrDao_Impl { *; }
-keep class app.splitr.data.SplitrDatabase_Impl { *; }

# WorkManager creates workers by class name from saved work requests
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}


# ZXing scanner activity is started by class name
-keep class com.journeyapps.barcodescanner.** { *; }
-dontwarn com.google.zxing.**

# Keep line numbers in crash reports, hide the original file names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep warnings and errors available in release. Library debug and info logs are for development.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
