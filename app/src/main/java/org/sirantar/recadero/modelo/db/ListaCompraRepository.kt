package org.sirantar.recadero.modelo.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.util.Date

class ListaCompraRepository : IListaCompraDAO {
    override suspend fun insertLista(lista: ListaCompraEntity): Long {
        // TODO("Not yet implemented")
        return 0
    }

    override suspend fun updateLista(lista: ListaCompraEntity) {
        // TODO("Not yet implemented")
    }

    override suspend fun deleteLista(lista: ListaCompraEntity) {
        // TODO("Not yet implemented")
    }

    override fun getAllListas(): Flow<List<ListaCompraEntity>> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }

    override fun getListaById(id: Long): Flow<ListaCompraEntity> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }

    override fun getListasByDateRange(
        startDate: Date,
        endDate: Date,
    ): Flow<List<ListaCompraEntity>> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }
}
