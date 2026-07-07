package com.example.myapplication001.data.repository

import android.util.Log
import com.example.myapplication001.data.model.Product
import com.example.myapplication001.data.local.ProductDao
import com.example.myapplication001.data.local.ProductEntity
import com.example.myapplication001.data.remote.SupabaseApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseProductRepository @Inject constructor(
    private val supabaseApi: SupabaseApi,
    private val productDao: ProductDao,
    private val visitLogger: ProductVisitLogger
) : ProductRepository {

    override fun getProducts(): Flow<List<Product>> {
        return productDao.getProducts().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getProductById(id: String): Product? = withContext(Dispatchers.IO) {
        val productEntity = productDao.getProductById(id)
        val product = productEntity?.toDomain()
        if (product != null) {
            visitLogger.logVisit(product.id, product.name)
        }
        product
    }

    override suspend fun syncProducts(): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "syncProducts: iniciando sincronización desde Supabase...")
            val remoteDtos = supabaseApi.getProducts()
            Log.d(TAG, "syncProducts: descargados ${remoteDtos.size} productos desde la API")
            val localEntities = remoteDtos.map { dto ->
                ProductEntity(
                    id = dto.id.toString(),
                    name = dto.title,
                    price = dto.price,
                    description = dto.description,
                    category = dto.category,
                    imageUrl = dto.image,
                    rating = dto.rating,
                    reviewsCount = dto.reviewsCount
                )
            }
            productDao.deleteAll()
            productDao.insertProducts(localEntities)
            Log.d(TAG, "syncProducts: sincronización exitosa — ${localEntities.size} productos en Room")
            true
        } catch (e: Exception) {
            Log.e(TAG, "syncProducts: error durante sincronización — ${e.message}", e)
            false
        }
    }

    companion object {
        private const val TAG = "ProductSync"
    }
}
