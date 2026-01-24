/*
 * EJEMPLO: Room Database (Reemplazo para SQLite puro)
 *
 * Estructura:
 * 1. Entity: Clase de datos que representa una tabla
 * 2. DAO: Data Access Object con operaciones CRUD
 * 3. Database: Clase abstracta que proporciona acceso a los DAOs
 * 4. Repository: (Opcional) Capa de abstracción sobre el DAO
 * 5. ViewModel: Maneja la lógica de negocio
 */

package org.sirantar.recadero.modelo.db

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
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

@Entity(
    tableName = "listas_compra",
    foreignKeys = [
        ForeignKey(
            entity = ProductoEntity::class,
            parentColumns = ["_id"],
            childColumns = ["producto_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ListaCompraEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "_id") val id: Long = 0,

    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "fecha_creacion") val fechaCreacion: Date = Date(),
    @ColumnInfo(name = "producto_id") val productoId: Long
)

@Entity(tableName = "tiendas")
data class TiendaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "_id") val id: Long = 0,

    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "ubicacion") val ubicacion: String? = null
)

// ============================================================
// 2. DAOs (Data Access Objects)
// ============================================================

@Dao
interface ProductoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducto(producto: ProductoEntity): Long

    @Update
    suspend fun updateProducto(producto: ProductoEntity)

    @Delete
    suspend fun deleteProducto(producto: ProductoEntity)

    @Query("SELECT * FROM productos")
    fun getAllProductos(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE _id = :id")
    fun getProductoById(id: Long): Flow<ProductoEntity>

    @Query("SELECT * FROM productos WHERE nom_prod LIKE :query")
    fun searchProductos(query: String): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE selected = 1")
    fun getProductosSeleccionados(): Flow<List<ProductoEntity>>

    @Query("DELETE FROM productos")
    suspend fun deleteAllProductos()
}

@Dao
interface ListaCompraDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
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

@Dao
interface TiendaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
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

// ============================================================
// 3. DATABASE
// ============================================================

@Database(
    entities = [ProductoEntity::class, ListaCompraEntity::class, TiendaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RecaderoDatabase : RoomDatabase() {

    abstract fun productoDao(): ProductoDao
    abstract fun listaCompraDao(): ListaCompraDao
    abstract fun tiendaDao(): TiendaDao

    companion object {
        @Volatile
        private var INSTANCE: RecaderoDatabase? = null

        fun getDatabase(context: Context): RecaderoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RecaderoDatabase::class.java,
                    "recadero.db"
                )
                    // .addMigrations(*migrations) // Para migraciones futuras
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ============================================================
// 4. REPOSITORY (Capa de abstracción recomendada)
// ============================================================

class ProductoRepository(
    private val productoDao: ProductoDao
) {

    // Operaciones CRUD
    fun getAllProductos(): Flow<List<ProductoEntity>> = productoDao.getAllProductos()

    fun getProductoById(id: Long): Flow<ProductoEntity> = productoDao.getProductoById(id)

    fun searchProductos(query: String): Flow<List<ProductoEntity>> =
        productoDao.searchProductos("%$query%")

    suspend fun insertProducto(producto: ProductoEntity) =
        productoDao.insertProducto(producto)

    suspend fun updateProducto(producto: ProductoEntity) =
        productoDao.updateProducto(producto)

    suspend fun deleteProducto(producto: ProductoEntity) =
        productoDao.deleteProducto(producto)
}

// ============================================================
// 5. FACTORY PARA VIEWMODEL
// ============================================================

class RecaderoViewModelFactory(
    private val productoRepository: ProductoRepository,
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductoViewModel(productoRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// ============================================================
// MIGRACION DE ANTIGUO SQLite A ROOM:
// ============================================================
/*
ANTES (ProductosDAO.java):
    - SQLiteDatabase database
    - Métodos CRUD manuales con ContentValues
    - Queries manualmente construidas
    - Manejo manual de Cursores
    - Gestión manual de transacciones
    - Error prone (SQL injection, casting errors)

AHORA (Room + Kotlin):
    - Type-safe
    - Coroutines para async
    - Compilación de queries en tiempo de compilación
    - Menos código boilerplate
    - Mejor performance
    - Automatic database migration support
*/

