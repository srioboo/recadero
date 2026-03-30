package org.sirantar.recadero.modelo.db

import ListaCompraEntity
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface IListaCompraDAO {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertLista(lista: ListaCompraEntity): Long

    @Update
    suspend fun updateLista(lista: ListaCompraEntity)

    @Delete
    suspend fun deleteLista(lista: ListaCompraEntity)

    @Query("SELECT * FROM listas_compra")
    fun getAllListas(): Flow<List<ListaCompraEntity>>

    @Query("SELECT * FROM listas_compra WHERE _id = :id")
    fun getListaById(id: Long): Flow<ListaCompraEntity>

    @Query("SELECT * FROM listas_compra WHERE fecha_creacion BETWEEN :startDate AND :endDate")
    fun getListasByDateRange(startDate: Date, endDate: Date): Flow<List<ListaCompraEntity>>
}