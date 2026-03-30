package org.sirantar.recadero.modelo.db

import ListaCompraEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

class ListaCompraRepository : IListaCompraDAO {
    override suspend fun insertLista(lista: ListaCompraEntity): Long {
        TODO("Not yet implemented")
    }

    override suspend fun updateLista(lista: ListaCompraEntity) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteLista(lista: ListaCompraEntity) {
        TODO("Not yet implemented")
    }

    override fun getAllListas(): Flow<List<ListaCompraEntity>> {
        TODO("Not yet implemented")
    }

    override fun getListaById(id: Long): Flow<ListaCompraEntity> {
        TODO("Not yet implemented")
    }

    override fun getListasByDateRange(
        startDate: Date,
        endDate: Date
    ): Flow<List<ListaCompraEntity>> {
        TODO("Not yet implemented")
    }
}