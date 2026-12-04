# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Keep Room entities
-keep class com.maktab.alkhatt.model.** { *; }

# Keep Koin modules
-keep class com.maktab.alkhatt.di.** { *; }

# Keep ViewModels
-keep class com.maktab.alkhatt.ui.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Room
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# Keep Coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Serialization
-keep class kotlinx.serialization.** { *; }

# Keep Accompanist
-keep class com.google.accompanist.** { *; }