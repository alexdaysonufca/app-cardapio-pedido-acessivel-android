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
-keep,includedescriptorclasses class com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.**$$serializer { *; }
-keepclassmembers class com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit service interface
-keep,allowobfuscation,allowshrinking interface com.temperoarretado.ordermealsrestaurantversion1.data.remote.RestaurantApiService { *; }

# Modelos serializáveis
-keep class com.temperoarretado.ordermealsrestaurantversion1.model.TableSession { *; }
