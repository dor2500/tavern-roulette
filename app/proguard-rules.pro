# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class com.tavernroulette.app.**$$serializer { *; }
-keepclassmembers class com.tavernroulette.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.tavernroulette.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Ktor CIO & WebSockets
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-dontwarn kotlinx.atomicfu.**
-dontwarn org.slf4j.**

# ML Kit Barcode Scanning
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
