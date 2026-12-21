# Regras ProGuard / R8 — Casa do Tempero Arretado (OrderMealsRestaurantVersion1)

# Kotlinx Serialization DTOs
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class br.com.casadotemperoarretado.app.data.remote.dto.**$$serializer { *; }
-keepclassmembers class br.com.casadotemperoarretado.app.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class br.com.casadotemperoarretado.app.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit service interface
-keep,allowobfuscation,allowshrinking interface br.com.casadotemperoarretado.app.data.remote.RestaurantApiService { *; }

# Modelos serializáveis
-keep class br.com.casadotemperoarretado.app.model.TableSession { *; }
