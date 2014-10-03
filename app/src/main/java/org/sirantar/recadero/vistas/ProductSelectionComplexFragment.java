package org.sirantar.recadero.vistas;

import android.content.Context;
import android.database.SQLException;

import org.sirantar.recadero.modelo.RecaderoContract;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.modelo.dao.IProductosDAO;
import org.sirantar.recadero.modelo.dao.ProductosDAO;

import java.util.ArrayList;

public class ProductSelectionComplexFragment extends ProductSelectionFragment {

    /**
     * Obtención datos de la base de datos
     *
     * @param context
     */
    public void createData(Context context) {

        // obtener productos desde base de datos
        IProductosDAO prodManager = new ProductosDAO(
                context);
        //SRN prodManager.open();

        try {
            if (productos != null) {
                productos.clear();
                ArrayList<Productos> newProductos = prodManager
                        .obtenerProductosOrdenados(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD);
                //productos.addAll(newProductos);
            } else {

                productos = new ArrayList<Productos>();
                //	.obtenerProductosOrdenados(RecaderoSQLHelper.COLUMN_PROD_NOM_PROD);
            }

        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            prodManager.close();
        }
    }

}
