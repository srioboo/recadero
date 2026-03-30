package org.sirantar.recadero.modelo.db

import TiendaEntity
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ITiendaDAO {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertTienda(tienda: TiendaEntity): Long

    @Update
    suspend fun updateTienda(tienda: TiendaEntity)

    @Delete
    suspend fun deleteTienda(tienda: TiendaEntity)

    @Query("SELECT * FROM tiendas")
    fun getAllTiendas(): Flow<List<TiendaEntity>>

    @Query("SELECT * FROM tiendas WHERE _id = :id")
    fun getTiendaById(id: Long): Flow<TiendaEntity>
}