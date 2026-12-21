package com.temperoarretado.ordermealsrestaurantversion1

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import okhttp3.OkHttpClient

class TemperoArretadoApp : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", IMAGE_USER_AGENT)
                    .build()
                chain.proceed(request)
            }
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .respectCacheHeaders(false)
            .build()
    }

    companion object {
        private const val IMAGE_USER_AGENT =
            "CasaDoTemperoArretado/2.0 (Android App; https://github.com/alexdaysonufca/app-cardapio-pedido-acessivel-android)"
    }
}
