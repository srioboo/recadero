package org.sirantar.recadero.modelo.db

import kotlinx.coroutines.flow.Flow

class ProductoRepository(
    private val productoDao: ProductoDao
) {

    // Operaciones CRUD
    fun getAllProductos(): Flow<List<ProductoEntity>> = productoDao.getAllProductos()

    fun getProductoById(id: Long): Flow<ProductoEntity> = productoDao.getProductoById(id)

    fun searchProductos(query: String): Flow<List<ProductoEntity>> =
        productoDao.searchProductos("%$query%")

    suspend fun insertProducto(producto: ProductoEntity) =
        productoDao.insertProducto(producto)

    suspend fun updateProducto(producto: ProductoEntity) =
        productoDao.updateProducto(producto)

    suspend fun deleteProducto(producto: ProductoEntity) =
        productoDao.deleteProducto(producto)
}
