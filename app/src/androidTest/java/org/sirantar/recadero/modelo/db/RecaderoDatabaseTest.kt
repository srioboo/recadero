package org.sirantar.recadero.modelo.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal
import java.util.Date

@RunWith(AndroidJUnit4::class)
class RecaderoDatabaseTest {
    private lateinit var db: RecaderoDatabase
    private lateinit var productoDao: IProductoDAO
    private lateinit var listaCompraDao: IListaCompraDAO

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Usamos base de datos en memoria para que se borre al terminar el test
        db =
            Room
                .inMemoryDatabaseBuilder(context, RecaderoDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        productoDao = db.productoDao()
        listaCompraDao = db.listaCompraDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun writeProductoAndReadInList() =
        runBlocking {
            val producto =
                ProductoEntity(
                    nombre = "Tomates",
                    precio = BigDecimal("1.99"),
                    tienda = "Frutería",
                    marca = "Del Monte",
                )
            val id = productoDao.insertProducto(producto)

            val allProductos = productoDao.getAllProductos().first()
            assertEquals(1, allProductos.size)
            assertEquals("Tomates", allProductos[0].nombre)
            assertEquals(id, allProductos[0].id)
        }

    @Test
    fun insertListaCompraWithForeignKey() =
        runBlocking {
            // Primero necesitamos un producto para la clave foránea
            val producto =
                ProductoEntity(
                    nombre = "Leche",
                    precio = BigDecimal("0.95"),
                    tienda = "Super",
                    marca = "Pascual",
                )
            val productoId = productoDao.insertProducto(producto)

            val lista =
                ListaCompraEntity(
                    nombre = "Compra Lunes",
                    productoId = productoId,
                    fechaCreacion = Date(),
                )
            listaCompraDao.insertLista(lista)

            val allListas = listaCompraDao.getAllListas().first()
            assertEquals(1, allListas.size)
            assertEquals("Compra Lunes", allListas[0].nombre)
            assertEquals(productoId, allListas[0].productoId)
        }

    @Test
    fun deleteProductoAlsoDeletesListaCompraDueToCascade() =
        runBlocking {
            // Arrange: Insertar producto y lista asociada
            val producto =
                ProductoEntity(
                    nombre = "Pan",
                    precio = BigDecimal("0.50"),
                    tienda = "Bakery",
                    marca = "Bimbo",
                )
            val productoId = productoDao.insertProducto(producto)
            val productoEntity = producto.copy(id = productoId)

            val lista =
                ListaCompraEntity(
                    nombre = "Lista Pan",
                    productoId = productoId,
                )
            listaCompraDao.insertLista(lista)

            // Act: Eliminar el producto
            productoDao.deleteProducto(productoEntity)

            // Assert: La lista de compra debe haberse borrado por ON DELETE CASCADE
            val allListas = listaCompraDao.getAllListas().first()
            assertTrue("La lista debería estar vacía tras borrar el producto (Cascade)", allListas.isEmpty())
        }

    @Test
    fun searchProductosByName() =
        runBlocking {
            val p1 = ProductoEntity(nombre = "Arroz", precio = BigDecimal.ZERO, tienda = "T", marca = "M")
            val p2 = ProductoEntity(nombre = "Azúcar", precio = BigDecimal.ZERO, tienda = "T", marca = "M")
            val p3 = ProductoEntity(nombre = "Pasta", precio = BigDecimal.ZERO, tienda = "T", marca = "M")

            productoDao.insertProducto(p1)
            productoDao.insertProducto(p2)
            productoDao.insertProducto(p3)

            // Buscamos "Az"
            val results = productoDao.searchProductos("%Az%").first()
            assertEquals(1, results.size)
            assertEquals("Azúcar", results[0].nombre)
        }
}
