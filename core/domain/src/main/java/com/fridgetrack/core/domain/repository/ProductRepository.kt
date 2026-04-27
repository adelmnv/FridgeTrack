package com.fridgetrack.core.domain.repository

import com.fridgetrack.core.domain.model.Product
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ProductRepository {

    // Returns a live stream of all products — UI updates automatically when data changes
    fun getAllProducts(): Flow<List<Product>>

    fun getExpiringProducts(withinDays: Int = 3): Flow<List<Product>>

    fun getExpiredProducts(): Flow<List<Product>>

    suspend fun getProductById(id: Long): Product?

    suspend fun addProduct(product: Product): Long

    suspend fun updateProduct(product: Product)

    suspend fun deleteProduct(id: Long)

    // Used by barcode scanner to look up product info from Open Food Facts
    suspend fun getProductByBarcode(barcode: String): Product?

    suspend fun searchProducts(query: String): List<Product>
}