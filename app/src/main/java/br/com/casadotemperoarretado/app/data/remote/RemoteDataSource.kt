package br.com.casadotemperoarretado.app.data.remote

import br.com.casadotemperoarretado.app.model.Order
import br.com.casadotemperoarretado.app.model.Product

interface RemoteMenuDataSource {
    suspend fun fetchMenu(): List<Product>
}

interface RemoteOrderDataSource {
    suspend fun submitOrder(order: Order): Boolean
}

class RetrofitRemoteDataSource(
    private val apiService: RestaurantApiService = NetworkClient.apiService
) : RemoteMenuDataSource, RemoteOrderDataSource {

    override suspend fun fetchMenu(): List<Product> {
        return apiService.fetchMenu().map { it.toDomain() }
    }

    override suspend fun submitOrder(order: Order): Boolean {
        val response = apiService.submitOrder(order.toCreateRequestDto())
        return response.id.isNotBlank()
    }
}
