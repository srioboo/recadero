package org.sirantar.recadero.control.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.sirantar.recadero.modelo.db.ProductoEntity
import org.sirantar.recadero.modelo.db.ProductoRepository
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ProductoRepository
    private lateinit var viewModel: ProductoViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        // Mock loadProductos initialization
        every { repository.getAllProductos() } returns flowOf(emptyList())
        viewModel = ProductoViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addProducto calls repository insert and clears error`() =
        runTest {
            // Arrange
            val nombre = "Leche"
            val precio = 1.50
            val tienda = "Mercadona"
            val marca = "Hacendado"

            coEvery { repository.insertProducto(any()) } returns 1L

            // Act
            viewModel.addProducto(nombre, precio, tienda, marca)
            testDispatcher.scheduler.advanceUntilIdle()

            // Assert
            coVerify {
                repository.insertProducto(
                    match {
                        it.nombre == nombre &&
                            it.precio == BigDecimal(precio) &&
                            it.tienda == tienda &&
                            it.marca == marca
                    },
                )
            }
            assertEquals(null, viewModel.errorMessage.value)
        }

    @Test
    fun `selectProducto updates selectedProducto state`() =
        runTest {
            // Arrange
            val productoId = 1L
            val mockProducto =
                ProductoEntity(
                    id = productoId,
                    nombre = "Pan",
                    precio = BigDecimal("0.85"),
                    tienda = "Panadería",
                    marca = "Propia",
                )
            every { repository.getProductoById(productoId) } returns flowOf(mockProducto)

            // Act
            viewModel.selectProducto(productoId)
            testDispatcher.scheduler.advanceUntilIdle()

            // Assert
            assertEquals(mockProducto, viewModel.selectedProducto.value)
        }

    @Test
    fun `deleteProducto calls repository delete`() =
        runTest {
            // Arrange
            val mockProducto =
                ProductoEntity(
                    id = 10L,
                    nombre = "Manzanas",
                    precio = BigDecimal("2.30"),
                    tienda = "Frutería",
                    marca = "Gala",
                )

            // Act
            viewModel.deleteProducto(mockProducto)
            testDispatcher.scheduler.advanceUntilIdle()

            // Assert
            coVerify { repository.deleteProducto(mockProducto) }
            assertEquals(null, viewModel.errorMessage.value)
        }
}
