# Roozkav release rules

# Reflection-free data layer, but keep it readable in crash reports.
-keep class ir.roozkav.app.data.** { *; }

# Receivers and services are instantiated by the framework by name.
-keep class ir.roozkav.app.notifications.** { *; }
-keep class ir.roozkav.app.MainActivity { *; }

# Glance resolves the widget receiver and the tap ActionCallback by name.
-keep class ir.roozkav.app.widget.** { *; }

# Serialization of the signed update manifest and the JSON backup.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class ir.roozkav.app.domain.model.**$$serializer { *; }
-keepclassmembers class ir.roozkav.app.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class ir.roozkav.app.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
