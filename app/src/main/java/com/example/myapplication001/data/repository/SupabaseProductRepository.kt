package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.Product
import com.example.myapplication001.data.remote.SupabaseApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SupabaseProductRepository @Inject constructor(
    private val supabaseApi: SupabaseApi,
    private val visitLogger: ProductVisitLogger
) : ProductRepository {

    private var cachedProducts: List<Product> = emptyList()

    override suspend fun getProducts(): List<Product> = withContext(Dispatchers.IO) {
        try {
            val dtos = supabaseApi.getProducts()
            val domainProducts = dtos.map { it.toDomain() }
            cachedProducts = domainProducts
            domainProducts
        } catch (e: Exception) {
            e.printStackTrace()
            cachedProducts
        }
    }

    override suspend fun getProductById(id: String): Product? = withContext(Dispatchers.IO) {
        if (cachedProducts.isEmpty()) {
            getProducts()
        }
        val product = cachedProducts.find { it.id == id }
        if (product != null) {
            visitLogger.logVisit(product.id, product.name)
        }
        product
    }
}
