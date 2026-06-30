package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.CartItem
import com.example.myapplication001.data.remote.SupabaseApi
import com.example.myapplication001.data.remote.SupabaseOrderDto
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseOrderRepository @Inject constructor(
    private val supabaseApi: SupabaseApi
) : OrderRepository {

    override suspend fun placeOrder(
        email: String,
        total: Double,
        address: String,
        paymentMethod: String,
        items: List<CartItem>
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val gson = Gson()
            val simplifiedItems = items.map { item ->
                mapOf(
                    "id" to item.product.id,
                    "title" to item.product.name,
                    "price" to item.product.price,
                    "quantity" to item.quantity
                )
            }
            val itemsJson = gson.toJson(simplifiedItems)

            val orderDto = SupabaseOrderDto(
                userEmail = email,
                total = total,
                address = address,
                paymentMethod = paymentMethod,
                items = itemsJson
            )

            supabaseApi.createOrder(orderDto)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
