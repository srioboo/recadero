package org.sirantar.recadero.modelo.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tiendas")
data class TiendaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "_id") val id: Long = 0,

    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "ubicacion") val ubicacion: String? = null
)
