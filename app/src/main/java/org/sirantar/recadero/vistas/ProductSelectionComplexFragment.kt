package org.sirantar.recadero.vistas

import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.modelo.db.ProductoRepository

class ProductSelectionComplexFragment : ProductSelectionFragment() {
    /**
     * Obtención datos de la base de datos
     * 
     * @param context
     */
    override fun createData(context: android.content.Context?) {
        // obtener productos desde base de datos

        val prodManager: ProductoRepository = ProductoRepository()

        //SRN prodManager.open();
        try {
            if (productos != null) {
                // productos.clear()
                // TODO FIX val newProductos: java.util.ArrayList<Productos?>? = prodManager
                //    .obtenerProductosOrdenados(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD)
                //productos.addAll(newProductos);
            } else {
                productos = java.util.ArrayList<Productos?>()
                //	.obtenerProductosOrdenados(RecaderoSQLHelper.COLUMN_PROD_NOM_PROD);
            }
        } catch (e: android.database.SQLException) {
            // TODO Auto-generated catch block
            e.printStackTrace()
        } finally {
            // TODO UNNecesary: prodManager.close()
        }
    }
}
