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
import org.sirantar.recadero.modelo.db.ListaCompraEntity
import org.sirantar.recadero.modelo.db.ListaCompraRepository

@OptIn(ExperimentalCoroutinesApi::class)
class ListaCompraViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ListaCompraRepository
    private lateinit var viewModel: ListaCompraViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        // Mock inicial para el constructor
        every { repository.getAllListas() } returns flowOf(emptyList())
        viewModel = ListaCompraViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadListas updates listasState with data from repository`() =
        runTest {
            // Arrange
            val listasMock =
                listOf(
                    ListaCompraEntity(id = 1, nombre = "Compra Semanal", productoId = 10),
                    ListaCompraEntity(id = 2, nombre = "Fiesta", productoId = 11),
                )
            every { repository.getAllListas() } returns flowOf(listasMock)

            // Act
            viewModel.loadListas()
            testDispatcher.scheduler.advanceUntilIdle()

            // Assert
            assertEquals(listasMock, viewModel.listasState.value)
            assertEquals(null, viewModel.errorMessage.value)
        }

    @Test
    fun `addLista calls repository insert`() =
        runTest {
            // Arrange
            val nombre = "Nueva Lista"
            val productoId = 5L
            coEvery { repository.insertLista(any()) } returns 1L

            // Act
            viewModel.addLista(nombre, productoId)
            testDispatcher.scheduler.advanceUntilIdle()

            // Assert
            coVerify {
                repository.insertLista(
                    match {
                        it.nombre == nombre && it.productoId == productoId
                    },
                )
            }
        }

    @Test
    fun `deleteLista calls repository delete`() =
        runTest {
            // Arrange
            val mockLista = ListaCompraEntity(id = 1, nombre = "Borrar", productoId = 1)

            // Act
            viewModel.deleteLista(mockLista)
            testDispatcher.scheduler.advanceUntilIdle()

            // Assert
            coVerify { repository.deleteLista(mockLista) }
        }
}
