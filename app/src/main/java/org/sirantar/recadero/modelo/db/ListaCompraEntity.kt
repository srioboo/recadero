import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import org.sirantar.recadero.modelo.db.ProductoEntity
import java.util.Date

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
