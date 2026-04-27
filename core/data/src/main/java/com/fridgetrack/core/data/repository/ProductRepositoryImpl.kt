package com.fridgetrack.core.data.repository

import com.fridgetrack.core.data.local.dao.ProductDao
import com.fridgetrack.core.data.mapper.toDomain
import com.fridgetrack.core.data.mapper.toEntity
import com.fridgetrack.core.data.remote.api.OpenFoodFactsApi
import com.fridgetrack.core.domain.model.Product
import com.fridgetrack.core.domain.model.ProductCategory
import com.fridgetrack.core.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    private val openFoodFactsApi: OpenFoodFactsApi
) : ProductRepository {

    override fun getAllProducts(): Flow<List<Product>> =
        productDao.getAllProducts().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getExpiringProducts(withinDays: Int): Flow<List<Product>> =
        productDao.getExpiringProducts(withinDays).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getExpiredProducts(): Flow<List<Product>> =
        productDao.getExpiredProducts().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getProductById(id: Long): Product? =
        productDao.getProductById(id)?.toDomain()

    override suspend fun addProduct(product: Product): Long =
        productDao.insertProduct(product.toEntity())

    override suspend fun updateProduct(product: Product) =
        productDao.updateProduct(product.toEntity())

    override suspend fun deleteProduct(id: Long) =
        productDao.deleteProduct(id)

    override suspend fun getProductByBarcode(barcode: String): Product? {
        return try {
            val response = openFoodFactsApi.getProductByBarcode(barcode)

            // Now checking string "success" and result id "product_found"
            val isFound = response.status == "success" &&
                    response.result?.id == "product_found" &&
                    response.product != null

            if (isFound) {
                val remote = response.product!!

                // Use best available name — prefer Russian for KZ market
                val name = when {
                    !remote.productNameRu.isNullOrBlank() -> remote.productNameRu
                    !remote.productName.isNullOrBlank() -> remote.productName
                    !remote.productNameEn.isNullOrBlank() -> remote.productNameEn
                    !remote.brands.isNullOrBlank() -> remote.brands
                    else -> "Unknown Product"
                }

                Product(
                    name = name,
                    barcode = barcode,
                    imageUrl = remote.imageFrontUrl,
                    expiryDate = LocalDate.now().plusDays(7), // placeholder
                    category = mapCategory(remote.categoryTags)
                )
            } else null
        } catch (e: Exception) {
            android.util.Log.e("BARCODE_DEBUG", "API error: ${e.message}")
            null
        }
    }

    override suspend fun searchProducts(query: String): List<Product> =
        productDao.searchProducts(query).map { it.toDomain() }

    private fun mapCategory(tags: List<String>?): ProductCategory {
        if (tags == null) return ProductCategory.OTHER
        return when {
            tags.any { "dairy" in it }      -> ProductCategory.DAIRY
            tags.any { "meat" in it }       -> ProductCategory.MEAT
            tags.any { "vegetable" in it }  -> ProductCategory.VEGETABLES
            tags.any { "fruit" in it }      -> ProductCategory.FRUITS
            tags.any { "beverage" in it }   -> ProductCategory.BEVERAGES
            tags.any { "bread" in it ||
                    "bakery" in it }        -> ProductCategory.BAKERY
            tags.any { "frozen" in it }     -> ProductCategory.FROZEN
            tags.any { "snack" in it }      -> ProductCategory.SNACKS
            else                            -> ProductCategory.OTHER
        }
    }
}