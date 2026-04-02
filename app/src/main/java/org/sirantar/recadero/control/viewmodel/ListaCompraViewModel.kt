package org.sirantar.recadero.control.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.sirantar.recadero.modelo.db.ListaCompraEntity
import org.sirantar.recadero.modelo.db.ListaCompraRepository

class ListaCompraViewModel(
    private val repository: ListaCompraRepository,
) : ViewModel() {
    private val _listasState = MutableStateFlow<List<ListaCompraEntity>>(emptyList())
    val listasState: StateFlow<List<ListaCompraEntity>> = _listasState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadListas()
    }

    fun loadListas() {
        viewModelScope.launch {
            try {
                repository.getAllListas().collect { listas ->
                    _listasState.value = listas
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    fun addLista(
        nombre: String,
        productoId: Long,
    ) {
        viewModelScope.launch {
            try {
                val nuevaLista =
                    ListaCompraEntity(
                        nombre = nombre,
                        productoId = productoId,
                    )
                repository.insertLista(nuevaLista)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error al crear lista: ${e.message}"
            }
        }
    }

    fun deleteLista(lista: ListaCompraEntity) {
        viewModelScope.launch {
            try {
                repository.deleteLista(lista)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error al eliminar lista: ${e.message}"
            }
        }
    }
}
