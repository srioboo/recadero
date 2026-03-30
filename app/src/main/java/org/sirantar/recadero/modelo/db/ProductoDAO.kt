package org.sirantar.recadero.modelo.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import org.sirantar.recadero.modelo.RecaderoContract
import org.sirantar.recadero.modelo.RecaderoSQLHelper
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.modelo.db.IProductoDAO
import java.math.BigDecimal

/**
 * Clase que facilitará la gestión los productos
 *
 * @author salrio
 */
class ProductoDAO(context: Context?) : RecaderoSQLHelper(context), IProductoDAO, IProductosDAO {
    // Database fields
    private override val database: SQLiteDatabase?

    //private RecaderoSQLHelper dbHelper;
    private override val allColumns = arrayOf<String?>(
        RecaderoContract.ProductosEntry._ID,
        RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD,
        RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO,  // RecaderoSQLHelper.COLUMN_PROD_FECH_CAD,
        RecaderoContract.ProductosEntry.COLUMN_PROD_TIENDA,
        RecaderoContract.ProductosEntry.COLUMN_PROD_MARCA,
        RecaderoContract.ProductosEntry.COLUMN_PROD_SELECTED
    )

    // constructor
    init {
        //dbHelper = new RecaderoSQLHelper(context);
        super.open()
        database = super.database
    }

    /*public void open() throws SQLException {
        database = dbHelper.getWritableDatabase();
	}*/
    /**
     * cerramos la base de datos
     */
    override fun close() {
        if (database != null && database.isOpen()) {
            //database.close();
            super.close()
        }
    }

    /*public void close() {
		dbHelper.close();
	}*/
    override fun guardarProductos(nombreProducto: String?, precio: Double) {
        val values = ContentValues()
        values.put(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD, nombreProducto)
        values.put(RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO, precio)

        // Inserta los productos en la base de datos
        val insertados = database!!.insert(
            RecaderoContract.ProductosEntry.TABLE_PRODUCTOS,
            null, values
        )

        // if(insertado)
    }

    override fun modificaProducto(idProducto: String?, nombre: String?, precio: Double): Int {
        val values = ContentValues()
        values.put(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD, nombre)
        values.put(RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO, precio)

        //modificamos la entrada
        return database!!
            .update(
                RecaderoContract.ProductosEntry.TABLE_PRODUCTOS, values,
                (RecaderoContract.ProductosEntry._ID + " = "
                        + idProducto), null
            )
    }

    override fun obtenerProductos(): ArrayList<Productos?> {
        val result = ArrayList<Productos?>()

        // abrimos el cursor y l orecorremos
        val cursor = database!!.query(
            RecaderoContract.ProductosEntry.TABLE_PRODUCTOS,
            allColumns, null, null, null, null, null
        )

        while (cursor.moveToNext()) {
            // result.add(cursor.getInt(0)+" " +cursor.getString(1));
            val prod = Productos()
            prod.id = cursor.getInt(0)
            prod.nombreProducto = cursor.getString(1)
            // prod.setCantidad(cursor.getInt(1));
            prod.precio = BigDecimal.valueOf(cursor.getDouble(2))
            prod.tienda = cursor.getInt(3)
            prod.marca = cursor.getInt(4)

            result.add(prod) // añadimos productos
        }
        cursor.close() // cerramos cursor

        return result
    }

    override fun obtenerProductosOrdenados(column: String?): ArrayList<Productos?> {
        val result = ArrayList<Productos?>()

        // Obtenemos el cursor y lo recorremos
        val cursor = database!!.query(
            RecaderoContract.ProductosEntry.TABLE_PRODUCTOS,
            allColumns, null, null, null, null, column
        )

        while (cursor.moveToNext()) {
            // result.add(cursor.getInt(0)+" " +cursor.getString(1));
            val prod = Productos()
            prod.id = cursor.getInt(0)
            prod.nombreProducto = cursor.getString(1)
            // prod.setCantidad(cursor.getInt(1));
            prod.precio = BigDecimal.valueOf(cursor.getDouble(2))
            prod.tienda = cursor.getInt(3)
            prod.marca = cursor.getInt(4)

            result.add(prod) // añadimos productos
        }
        cursor.close() // cerramos cursor

        return result
    }

    override fun obtenerProductosDeLista(): ArrayList<Productos?> {
        val result = ArrayList<Productos?>()

        val sql = ("SELECT " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD + " , "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD + " , "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO + " , "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry._ID + " FROM "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + " INNER JOIN "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + " ON "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " = "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry._ID + " AND "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA
                + " = 'lista compra test'" + " ORDER BY "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD)

        // Obtenemos curso de datos
        val cursor = database!!.rawQuery(sql, null)

        // recorremos el cursor
        while (cursor.moveToNext()) {
            // result.add(cursor.getInt(0)+" " +cursor.getString(1));
            val prod = Productos()
            prod.nombreProducto = cursor.getString(0)
            prod.cantidad = cursor.getInt(1)
            prod.precio = BigDecimal.valueOf(cursor.getDouble(2))
            prod.id = cursor.getInt(3)

            result.add(prod) // añadimos los productos
        }
        cursor.close() // cerramos cursor

        return result
    }

    override fun obtenerProductosSelcDeLista(seleccionado: Boolean): ArrayList<Productos?> {
        val result = ArrayList<Productos?>()

        // conversion de boolean
        var select = 0
        if (seleccionado) {
            select = 1
        }

        val sql = ("SELECT " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD + " , "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD + " , "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO + " , "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry._ID + " FROM "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + " INNER JOIN "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + " ON "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " = "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry._ID + " AND "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA
                + " = 'lista compra test'" + " AND "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_SELECCIONADO + " = " + select
                + " ORDER BY " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD)

        // Obtenemos curso de datos
        val cursor = database!!.rawQuery(sql, null)

        // recorremos el cursor
        while (cursor.moveToNext()) {
            // result.add(cursor.getInt(0)+" " +cursor.getString(1));
            val prod = Productos()
            prod.nombreProducto = cursor.getString(0)
            prod.cantidad = cursor.getInt(1)
            prod.precio = BigDecimal.valueOf(cursor.getDouble(2))
            prod.id = cursor.getInt(3)

            result.add(prod) // añadimos los productos
        }
        cursor.close() // cerramos cursor

        return result
    }

    override fun obtenerTotales(): Array<BigDecimal?> {
        var total = BigDecimal.ZERO
        var totalComprados = BigDecimal.ZERO

        // Consulta
        val sql = ("SELECT " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD + " , "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD + " , "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO + " , "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry._ID + " , "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_SELECCIONADO + " FROM "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + " INNER JOIN "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + " ON "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " = "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry._ID + " AND "
                + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + "."
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA
                + " = 'lista compra test'" + " ORDER BY "
                + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD)

        // Obtenemos curso de datos
        val cursor = database!!.rawQuery(sql, null)

        // recorremos el cursor
        while (cursor.moveToNext()) {
            val seleccionado = cursor.getInt(4)
            if (seleccionado == 1) { // si esta seleccionado

                val cant = BigDecimal(cursor.getInt(1))
                val precioUnidad = BigDecimal.valueOf(
                    cursor
                        .getDouble(2)
                )

                val precio = cant.multiply(precioUnidad)

                totalComprados = totalComprados.add(precio)
            }

            val cant = BigDecimal(cursor.getInt(1))
            val precioUnidad = BigDecimal.valueOf(cursor.getDouble(2))

            val precio = cant.multiply(precioUnidad)

            total = total.add(precio)
        }
        cursor.close() // cerramos cursor

        return arrayOf<BigDecimal?>(total, totalComprados)
    }

    override fun borrarProducto(idProducto: Int): Int {
        // borra el producto
        return database!!.delete(
            RecaderoContract.ProductosEntry.TABLE_PRODUCTOS,
            RecaderoContract.ProductosEntry._ID + " = " + idProducto,
            null
        )
    }
}