package org.sirantar.recadero.control.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.sirantar.recadero.modelo.db.ProductoEntity
import org.sirantar.recadero.modelo.db.ProductoRepository

// Estados para la UI
sealed class UiState<T> {
    object Loading : UiState<Nothing>()

    data class Success<T>(
        val data: T,
    ) : UiState<T>()

    data class Error<T>(
        val exception: Throwable,
    ) : UiState<T>()
}

class ProductoViewModel(
    private val repository: ProductoRepository,
) : ViewModel() {
    // State para productos
    // private val _productosState = MutableStateFlow<UiState<List<ProductoEntity>>>(UiState.Loading)
    // val productosState: StateFlow<UiState<List<ProductoEntity>>> = _productosState.asStateFlow()

    // State para un producto individual
    private val _selectedProducto = MutableStateFlow<ProductoEntity?>(null)
    val selectedProducto: StateFlow<ProductoEntity?> = _selectedProducto.asStateFlow()

    // State para errores
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadProductos()
    }

    // ====== Métodos de negocio ======

    fun loadProductos() {
        viewModelScope.launch {
            /*try {
                _productosState.value = UiState.Loading
                repository.getAllProductos().collect { productos ->
                    _productosState.value = UiState.Success(productos)
                }
            } catch (e: Exception) {
                _productosState.value = UiState.Error(e)
                _errorMessage.value = e.message
            }*/
        }
    }

    fun selectProducto(id: Long) {
        viewModelScope.launch {
            try {
                repository.getProductoById(id).collect { producto ->
                    _selectedProducto.value = producto
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    fun addProducto(
        nombre: String,
        precio: Double,
        tienda: String,
        marca: String,
    ) {
        viewModelScope.launch {
            try {
                val producto =
                    ProductoEntity(
                        nombre = nombre,
                        precio = java.math.BigDecimal(precio),
                        tienda = tienda,
                        marca = marca,
                    )
                repository.insertProducto(producto)
                loadProductos()
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error al agregar producto: ${e.message}"
            }
        }
    }

    fun updateProducto(producto: ProductoEntity) {
        viewModelScope.launch {
            try {
                repository.updateProducto(producto)
                loadProductos()
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error al actualizar producto: ${e.message}"
            }
        }
    }

    fun deleteProducto(producto: ProductoEntity) {
        viewModelScope.launch {
            try {
                repository.deleteProducto(producto)
                loadProductos()
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error al eliminar producto: ${e.message}"
            }
        }
    }

    fun searchProductos(query: String) {
        viewModelScope.launch {
            try {
                if (query.isEmpty()) {
                    loadProductos()
                } else {
                    /*repository.searchProductos(query).collect { productos ->
                        _productosState.value = UiState.Success(productos)
                    }*/
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
