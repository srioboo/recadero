package org.sirantar.recadero.modelo.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class ProductoRepository : IProductoDAO {
    // Operaciones CRUD
    // fun getAllProductos(): Flow<List<ProductoEntity>> = productoDao.getAllProductos()

    // fun getProductoById(id: Long): Flow<ProductoEntity> = productoDao.getProductoById(id)

    // fun searchProductos(query: String): Flow<List<ProductoEntity>> =
    //   productoDao.searchProductos("%$query%")

    // suspend fun insertProducto(producto: ProductoEntity) =
    //    productoDao.insertProducto(producto)

    // suspend fun updateProducto(producto: ProductoEntity) =
    //    productoDao.updateProducto(producto)

    // suspend fun deleteProducto(producto: ProductoEntity) =
    //    productoDao.deleteProducto(producto)
    override suspend fun insertProducto(producto: ProductoEntity): Long {
        // TODO("Not yet implemented")
        return 0
    }

    override suspend fun updateProducto(producto: ProductoEntity) {
        // TODO("Not yet implemented")
    }

    override suspend fun deleteProducto(producto: ProductoEntity) {
        // TODO("Not yet implemented")
    }

    suspend fun deleteProducto(producto: Flow<ProductoEntity>) {
        // TODO("Not yet implemented")
    }

    override fun getAllProductos(): Flow<List<ProductoEntity>> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }

    override fun getProductoById(id: Long): Flow<ProductoEntity> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }

    override fun searchProductos(query: String): Flow<List<ProductoEntity>> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }

    override fun getProductosSeleccionados(): Flow<List<ProductoEntity>> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }

    override suspend fun deleteAllProductos() {
        // TODO("Not yet implemented")
    }
}
