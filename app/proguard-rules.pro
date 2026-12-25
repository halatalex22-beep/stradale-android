# Add project specific ProGuard rules here.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.stradale.game.model.**$$serializer { *; }
-keepclassmembers class com.stradale.game.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.stradale.game.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
