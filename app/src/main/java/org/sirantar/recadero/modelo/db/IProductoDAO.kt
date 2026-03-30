package org.sirantar.recadero.modelo.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import org.sirantar.recadero.modelo.db.ProductoEntity

@Dao
interface IProductoDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducto(producto: ProductoEntity): Long

    @Update
    suspend fun updateProducto(producto: ProductoEntity)

    @Delete
    suspend fun deleteProducto(producto: ProductoEntity)

    @Query("SELECT * FROM productos")
    fun getAllProductos(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE _id = :id")
    fun getProductoById(id: Long): Flow<ProductoEntity>

    @Query("SELECT * FROM productos WHERE nom_prod LIKE :query")
    fun searchProductos(query: String): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE selected = 1")
    fun getProductosSeleccionados(): Flow<List<ProductoEntity>>

    @Query("DELETE FROM productos")
    suspend fun deleteAllProductos()
}
