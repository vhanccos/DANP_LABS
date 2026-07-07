package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class MockProductRepository @Inject constructor(
    private val visitLogger: ProductVisitLogger
) : ProductRepository {
    private val products = listOf(
        Product(
            id = "1",
            name = "Auriculares Pro",
            price = 299.99,
            description = "Auriculares inalámbricos con cancelación activa de ruido, sonido de alta fidelidad y hasta 40 horas de batería. Diseñados para una comodidad excepcional.",
            category = "Audio",
            imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?q=80&w=400",
            rating = 4.8,
            reviewsCount = 128
        ),
        Product(
            id = "2",
            name = "Reloj Inteligente",
            price = 199.99,
            description = "Smartwatch moderno con monitoreo de ritmo cardíaco, GPS integrado y pantalla AMOLED con batería de hasta 7 días de duración.",
            category = "Tecno",
            imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?q=80&w=400",
            rating = 4.5,
            reviewsCount = 94
        ),
        Product(
            id = "3",
            name = "Mochila Cuero",
            price = 129.50,
            description = "Mochila de cuero genuino hecha a mano, compartimento espacioso y funda acolchada para laptop de hasta 15 pulgadas.",
            category = "Moda",
            imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?q=80&w=400",
            rating = 4.7,
            reviewsCount = 67
        ),
        Product(
            id = "4",
            name = "Teclado Gamer",
            price = 89.99,
            description = "Teclado mecánico con interruptores táctiles, retroiluminación RGB personalizable y marco de aluminio resistente.",
            category = "Tecno",
            imageUrl = "https://images.unsplash.com/photo-1587829741301-dc798b83add3?q=80&w=400",
            rating = 4.6,
            reviewsCount = 210
        ),
        Product(
            id = "5",
            name = "Lámpara Led",
            price = 49.99,
            description = "Lámpara de escritorio LED de bajo consumo con temperatura de color ajustable y puerto de carga USB integrado.",
            category = "Hogar",
            imageUrl = "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?q=80&w=400",
            rating = 4.3,
            reviewsCount = 43
        ),
        Product(
            id = "6",
            name = "Laptop Pro",
            price = 999.00,
            description = "Laptop ultra delgada con procesador de última generación, 16GB de RAM y 512GB SSD de alta velocidad.",
            category = "Tecno",
            imageUrl = "https://images.unsplash.com/photo-1593642632823-8f785ba67e45?q=80&w=400",
            rating = 4.9,
            reviewsCount = 85
        )
    )

    override fun getProducts(): Flow<List<Product>> = flow {
        emit(products)
    }
    
    override suspend fun getProductById(id: String): Product? {
        val product = products.find { it.id == id }
        if (product != null) {
            visitLogger.logVisit(product.id, product.name)
        }
        return product
    }

    override suspend fun syncProducts(): Boolean {
        return true
    }
}
