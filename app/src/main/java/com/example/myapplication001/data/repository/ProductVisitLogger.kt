package com.example.myapplication001.data.repository

import androidx.compose.runtime.mutableStateListOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductVisitLogger @Inject constructor(
    private val sessionManager: SessionManager
) {
    data class ProductVisit(
        val productId: String,
        val productName: String,
        val user: String,
        val timestamp: Long = System.currentTimeMillis()
    )

    val visits = mutableStateListOf<ProductVisit>()

    fun logVisit(productId: String, productName: String) {
        val user = sessionManager.getCurrentUser()
        val visit = ProductVisit(
            productId = productId,
            productName = productName,
            user = user
        )
        visits.add(visit)
        android.util.Log.d("ProductVisitLogger", "Logger: El usuario '$user' visitó el producto '$productName' (ID: $productId)")
        println("Logger: El usuario '$user' visitó el producto '$productName' (ID: $productId)")
    }

    fun getMostVisitedProducts(): List<Pair<String, Int>> {
        return visits.groupBy { it.productName }
            .map { it.key to it.value.size }
            .sortedByDescending { it.second }
    }
}
