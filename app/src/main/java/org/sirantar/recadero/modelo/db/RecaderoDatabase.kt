/*
 * RecaderoDatabase: Room Database configuration
 */

package org.sirantar.recadero.modelo.db

import IProductoDAO
import ListaCompraEntity
import TiendaEntity
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ProductoEntity::class, ListaCompraEntity::class, TiendaEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class RecaderoDatabase : RoomDatabase() {

    abstract fun productoDao(): IProductoDAO
    abstract fun listaCompraDao(): IListaCompraDAO
    abstract fun tiendaDao(): ITiendaDAO

    companion object {
        @Volatile
        private var INSTANCE: RecaderoDatabase? = null

        fun getDatabase(context: Context): RecaderoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RecaderoDatabase::class.java,
                    "recadero.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
