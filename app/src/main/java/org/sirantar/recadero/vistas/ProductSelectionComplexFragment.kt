package org.sirantar.recadero.vistas

import android.content.Context
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.modelo.db.ProductoRepository

class ProductSelectionComplexFragment : ProductSelectionFragment() {
    /**
     * Obtención datos de la base de datos
     *
     * @param context
     */
    override fun createData(context: Context) {
        // obtener productos desde base de datos
        val prodManager = ProductoRepository()

        lifecycleScope.launch {
            try {
                // Obtenemos el primer valor del Flow de productos
                val entities = prodManager.getAllProductos().firstOrNull()

                if (entities != null) {
                    // Mapeamos de ProductoEntity (Base de datos) a Productos (Modelo de vista)
                    // Esto resuelve el error de tipo y asegura que la lista no contenga nulos
                    productos =
                        entities.map { entity ->
                            Productos(
                                id = entity.id.toInt(),
                                nombreProducto = entity.nombre,
                                precio = entity.precio,
                                fechaCaducidad = entity.fechaCaducidad,
                                tienda = entity.tienda.toIntOrNull() ?: 0,
                                marca = entity.marca.toIntOrNull() ?: 0,
                                isSelected = entity.seleccionado,
                            )
                        }
                    // Actualizamos el adaptador con los nuevos datos
                    getAdapter()?.submitList(productos)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
