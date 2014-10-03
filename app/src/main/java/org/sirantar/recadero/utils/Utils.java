package org.sirantar.recadero.utils;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.modelo.dao.IProductosDAO;
import org.sirantar.recadero.modelo.dao.ProductosDAO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Clase para utilidades varias
 *
 * @author salrio
 */
public class Utils {

    /**
     * Obtiene valores totales y actualiza los campos de totales
     *
     * @param rootView
     * @param productos
     */
    public static void actualizaTotales(View rootView, ArrayList<Productos> productos) {
        // encontramos el total y lo asignamos a gastos total
        Iterator<Productos> iterProd = productos.iterator();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal totalMarcados = BigDecimal.ZERO;
        while (iterProd.hasNext()) {
            Productos pro = iterProd.next();
            if (pro.isSelected()) {
                totalMarcados = totalMarcados.add(pro.getPrecio());
            }
            total = total.add(pro.getPrecio());

        }

        //Actualizamos los campos totales
        actualizaCamposTotales(new BigDecimal[]{total, totalMarcados}, rootView);
    }

    /**
     * Obtiene valores totales y actualiza los campos de totales
     *
     * @param rootView
     */
    public static void actualizaTotalesFromDB(View rootView) {
        //encontramos el total y lo asignamos a gastos total
        BigDecimal[] resultado = null;

        IProductosDAO proManger = new ProductosDAO(rootView.getContext());
        //SRN proManger.open();

        try {
            //obtenemos los productos de la lista para obtener el total previsto
            resultado = proManger.obtenerTotales();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            proManger.close();
        }

        //Actualizamos los campos totales
        actualizaCamposTotales(resultado, rootView);
    }

    /**
     * Obtiene valores totals y actualiza los campos de totales
     *
     * @param productos
     * @param totalCalculado
     * @param totalComprado
     */
    public static void actualizatotales(ArrayList<Productos> productos,
                                        TextView totalCalculado, TextView totalComprado) {

        //obtenemos el total
        BigDecimal[] totales = getTotals(productos);

        actualizaCamposTotales(totales, totalCalculado, totalComprado);

    }

    /**
     * Obtiene los resultados
     *
     * @param context
     * @param totalCalculado
     * @param totalComprado
     * @return
     */
    public static void actualizaTotalsFromDB(Context context,
                                             TextView totalCalculado, TextView totalComprado) {

        BigDecimal[] resultado = null;

        IProductosDAO proManger = new ProductosDAO(context);
        //SRN proManger.open();

        try {
            //obtenemos los productos de la lista para obtener el total previsto
            resultado = proManger.obtenerTotales();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            proManger.close();
        }

        actualizaCamposTotales(resultado, totalCalculado, totalComprado);

    }

    /////// metodos privados ////////////////////

    /**
     * Obtiene los valores de los totales devolviendo un Double
     *
     * @param productos
     * @return
     */
    private static BigDecimal[] getTotals(ArrayList<Productos> productos) {
        //TODO encontramos el total y lo asignamos a gastos total
        Iterator<Productos> iterProd = productos.iterator();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal totalMarcados = BigDecimal.ZERO;
        while (iterProd.hasNext()) {
            Productos pro = iterProd.next();
            if (pro.isSelected()) {
                totalMarcados = totalMarcados.add(pro.getPrecio());
            }
            total = total.add(pro.getPrecio());

        }

        return new BigDecimal[]{total, totalMarcados};
    }

    /**
     * Actualiza los campos totales
     *
     * @param rootView
     * @param totales
     */
    private static void actualizaCamposTotales(BigDecimal[] totales, View rootView) {
        TextView totalCalculado;
        TextView totalComprado;
        //Se actualizan los datos del precio y se actualizan los campos de texto
        totalCalculado = (TextView) rootView.findViewById(R.id.gasto_previsto);
        totalComprado = (TextView) rootView.findViewById(R.id.gasto_total);
        totalCalculado.setText(textToEuros(totales[0]));
        totalComprado.setText(textToEuros(totales[1]));
    }

    /**
     * Actualiza los campos totales, pasando totales y los TextView
     *
     * @param totales
     * @param totalCalculado
     * @param totalComprado
     */
    private static void actualizaCamposTotales(BigDecimal[] totales,
                                               TextView totalCalculado, TextView totalComprado) {

        //Se actualizan los datos del precio y se actualizan los campos de texto
        totalCalculado.setText(textToEuros(totales[0]));
        totalComprado.setText(textToEuros(totales[1]));
    }

    /**
     * Añade simbolo del euro a un texto
     *
     * @param text en formato BigDecimal
     * @return
     */
    public static String textToEuros(BigDecimal text) {
        return text + "€";
    }

    public static String textToEuros(String text) {
        return text + "€";
    }

}
