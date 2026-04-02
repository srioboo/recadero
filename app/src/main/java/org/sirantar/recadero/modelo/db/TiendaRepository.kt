package org.sirantar.recadero.modelo.db

// import TiendaEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class TiendaRepository : ITiendaDAO {
    override suspend fun insertTienda(tienda: TiendaEntity): Long {
        // TODO("Not yet implemented")
        return 0
    }

    override suspend fun updateTienda(tienda: TiendaEntity) {
        // TODO("Not yet implemented")
    }

    override suspend fun deleteTienda(tienda: TiendaEntity) {
        // TODO("Not yet implemented")
    }

    override fun getAllTiendas(): Flow<List<TiendaEntity>> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }

    override fun getTiendaById(id: Long): Flow<TiendaEntity> {
        // TODO("Not yet implemented")
        return emptyFlow()
    }
}
