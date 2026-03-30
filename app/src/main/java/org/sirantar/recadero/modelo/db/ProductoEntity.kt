package org.sirantar.recadero.modelo.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.util.Date

// ============================================================
// 1. ENTITIES (Tablas de la base de datos)
// ============================================================

@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "_id") val id: Long = 0,

    @ColumnInfo(name = "nom_prod") val nombre: String,
    @ColumnInfo(name = "precio") val precio: BigDecimal,
    @ColumnInfo(name = "tienda") val tienda: String,
    @ColumnInfo(name = "marca") val marca: String,
    @ColumnInfo(name = "selected") val seleccionado: Boolean = false,
    @ColumnInfo(name = "fecha_caduca") val fechaCaducidad: Date? = null
)
