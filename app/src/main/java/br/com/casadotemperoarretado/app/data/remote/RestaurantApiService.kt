package br.com.casadotemperoarretado.app.data.remote

import br.com.casadotemperoarretado.app.data.remote.dto.CreateOrderRequestDto
import br.com.casadotemperoarretado.app.data.remote.dto.OrderResponseDto
import br.com.casadotemperoarretado.app.data.remote.dto.ProductDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RestaurantApiService {

    @GET("menu")
    suspend fun fetchMenu(): List<ProductDto>

    @POST("orders")
    suspend fun submitOrder(@Body request: CreateOrderRequestDto): OrderResponseDto
}
