# kotlinx-datetime 0.9.0 JvmTimeZone.toString() references java.time.zone.ZoneRulesProvider
-dontwarn java.time.zone.ZoneRulesProvider

# ML Kit (firebase-components:16.1.0) tidak simpan <init>() di bawah R8 full mode
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    <init>();
}
