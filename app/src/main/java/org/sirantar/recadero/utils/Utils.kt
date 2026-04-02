package org.sirantar.recadero.utils

import android.content.Context
import android.view.View
import android.widget.TextView
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.modelo.db.ProductoRepository
import java.math.BigDecimal

/**
 * Clase para utilidades varias
 *
 * @author salrio
 */
object Utils {
    /**
     * Obtiene valores totales y actualiza los campos de totales
     *
     * @param rootView
     * @param productos
     */
    fun actualizaTotales(
        rootView: View,
        productos: ArrayList<Productos?>,
    ) {
        // encontramos el total y lo asignamos a gastos total
        val iterProd: MutableIterator<Productos?> = productos.iterator()
        var total = BigDecimal.ZERO
        var totalMarcados = BigDecimal.ZERO
        while (iterProd.hasNext()) {
            val pro = iterProd.next()
            if (pro?.isSelected == true) {
                totalMarcados = totalMarcados.add(pro?.precio)
            }
            total = total.add(pro?.precio)
        }

        // Actualizamos los campos totales
        actualizaCamposTotales(arrayOf<BigDecimal?>(total, totalMarcados), rootView)
    }

    /**
     * Obtiene valores totales y actualiza los campos de totales
     *
     * @param rootView
     */
    @JvmStatic
    fun actualizaTotalesFromDB(rootView: View?) {
        // encontramos el total y lo asignamos a gastos total
        var resultado: Array<BigDecimal?>? = null

        val proManger: ProductoRepository = ProductoRepository()

        // SRN proManger.open();
        try {
            // obtenemos los productos de la lista para obtener el total previsto
            // TODO: FIX - resultado = proManger.obtenerTotales()
        } catch (e: Exception) {
            // TODO Auto-generated catch block
            e.printStackTrace()
        } finally {
            // TODO: unnecesary ? -- proManger.close()
        }

        // Actualizamos los campos totales
        Utils.actualizaCamposTotales(resultado!!, rootView)
    }

    /**
     * Obtiene valores totals y actualiza los campos de totales
     *
     * @param productos
     * @param totalCalculado
     * @param totalComprado
     */
    fun actualizatotales(
        productos: ArrayList<Productos?>,
        totalCalculado: TextView,
        totalComprado: TextView,
    ) {
        // obtenemos el total

        val totales = getTotals(productos)

        actualizaCamposTotales(totales, totalCalculado, totalComprado)
    }

    /**
     * Obtiene los resultados
     *
     * @param context
     * @param totalCalculado
     * @param totalComprado
     * @return
     */
    @JvmStatic
    fun actualizaTotalsFromDB(
        context: Context?,
        totalCalculado: TextView,
        totalComprado: TextView,
    ) {
        var resultado: Array<BigDecimal?>? = null

        val proManger: ProductoRepository = ProductoRepository()

        // SRN proManger.open();
        try {
            // obtenemos los productos de la lista para obtener el total previsto
            // TODO FIX - resultado = proManger.obtenerTotales()
        } catch (e: Exception) {
            // TODO Auto-generated catch block
            e.printStackTrace()
        } finally {
            // TODO: unnecesary ? -- proManger.close()
        }

        Utils.actualizaCamposTotales(resultado!!, totalCalculado, totalComprado)
    }

    /**
     * Obtiene los valores de los totales devolviendo un Double
     *
     * @param productos
     * @ return
     */
    private fun getTotals(productos: ArrayList<Productos?>): Array<BigDecimal?> {
        // TODO encontramos el total y lo asignamos a gastos total
        val iterProd: MutableIterator<Productos?> = productos.iterator()
        var total = BigDecimal.ZERO
        var totalMarcados = BigDecimal.ZERO
        while (iterProd.hasNext()) {
            val pro = iterProd.next()
            if (pro?.isSelected == true) {
                totalMarcados = totalMarcados.add(pro?.precio)
            }
            total = total.add(pro?.precio)
        }

        return arrayOf<BigDecimal?>(total, totalMarcados)
    }

    /**
     * Actualiza los campos totales
     *
     * @param rootView
     * @param totales
     */
    private fun actualizaCamposTotales(
        totales: Array<BigDecimal?>,
        rootView: View?,
    ) {
        val totalCalculado: TextView
        val totalComprado: TextView
        // Se actualizan los datos del precio y se actualizan los campos de texto
        totalCalculado = rootView?.findViewById<View?>(R.id.gasto_previsto) as TextView
        totalComprado = rootView?.findViewById<View?>(R.id.gasto_total) as TextView
        totalCalculado.setText(textToEuros(totales[0]))
        totalComprado.setText(textToEuros(totales[1]))
    }

    /**
     * Actualiza los campos totales, pasando totales y los TextView
     *
     * @param totales
     * @param totalCalculado
     * @param totalComprado
     */
    private fun actualizaCamposTotales(
        totales: Array<BigDecimal?>,
        totalCalculado: TextView,
        totalComprado: TextView,
    ) {
        // Se actualizan los datos del precio y se actualizan los campos de texto

        totalCalculado.setText(textToEuros(totales[0]))
        totalComprado.setText(textToEuros(totales[1]))
    }

    /**
     * Añade simbolo del euro a un texto
     *
     * @param text en formato BigDecimal
     * @return
     */
    @JvmStatic
    fun textToEuros(text: BigDecimal?): String = text.toString() + "€"

    @JvmStatic
    fun textToEuros(text: String?): String = text + "€"
}
