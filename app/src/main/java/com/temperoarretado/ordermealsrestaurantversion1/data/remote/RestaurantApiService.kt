package com.temperoarretado.ordermealsrestaurantversion1.data.remote

import com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.CreateOrderRequestDto
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.OrderResponseDto
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.ProductDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RestaurantApiService {

    @GET("menu")
    suspend fun fetchMenu(): List<ProductDto>

    @POST("orders")
    suspend fun submitOrder(@Body request: CreateOrderRequestDto): OrderResponseDto
}
