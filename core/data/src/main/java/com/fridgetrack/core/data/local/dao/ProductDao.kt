package com.fridgetrack.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fridgetrack.core.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY expiryDate ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    // Gets products expiring within N days from today
    // We compare string dates — works because format is YYYY-MM-DD
    @Query("""
    SELECT * FROM products 
    WHERE date(expiryDate) BETWEEN date('now') AND date('now', '+' || :withinDays || ' days')
    ORDER BY expiryDate ASC
""")
    fun getExpiringProducts(withinDays: Int): Flow<List<ProductEntity>>

    // Fix expired products query
    @Query("""
    SELECT * FROM products 
    WHERE date(expiryDate) < date('now')
    ORDER BY expiryDate ASC
""")
    fun getExpiredProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%'")
    suspend fun searchProducts(query: String): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: Long)
}