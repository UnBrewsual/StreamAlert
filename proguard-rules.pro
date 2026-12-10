# Keep kotlinx.serialization & Retrofit DTOs if minified
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class com.streamalert.app.data.remote.**$$serializer { *; }
-keepclassmembers class com.streamalert.app.data.remote.** {
    *** Companion;
}
