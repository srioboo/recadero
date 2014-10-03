package org.sirantar.recadero.modelo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.sirantar.recadero.modelo.RecaderoContract;
import org.sirantar.recadero.modelo.RecaderoSQLHelper;
import org.sirantar.recadero.modelo.bean.Productos;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * Clase que facilitará la gestión los productos
 *
 * @author salrio
 */
public class ProductosDAO extends RecaderoSQLHelper implements IProductosDAO {

    // Database fields
    private SQLiteDatabase database;
    //private RecaderoSQLHelper dbHelper;

    private String[] allColumns = {
            RecaderoContract.ProductosEntry._ID,
            RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD,
            RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO,
            // RecaderoSQLHelper.COLUMN_PROD_FECH_CAD,
            RecaderoContract.ProductosEntry.COLUMN_PROD_TIENDA,
            RecaderoContract.ProductosEntry.COLUMN_PROD_MARCA,
            RecaderoContract.ProductosEntry.COLUMN_PROD_SELECTED};

    // constructor
    public ProductosDAO(Context context) {
        //dbHelper = new RecaderoSQLHelper(context);
        super(context);
        super.open();
        database = super.getDatabase();
    }

	/*public void open() throws SQLException {
        database = dbHelper.getWritableDatabase();
	}*/

    /**
     * cerramos la base de datos
     */
    public void close() {
        if (database != null && database.isOpen()) {
            //database.close();
            super.close();
        }
    }
	/*public void close() {
		dbHelper.close();
	}*/

    @Override
    public void guardarProductos(String nombreProducto, double precio) {
        ContentValues values = new ContentValues();
        values.put(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD, nombreProducto);
        values.put(RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO, precio);

        // Inserta los productos en la base de datos
        long insertados = database.insert(RecaderoContract.ProductosEntry.TABLE_PRODUCTOS,
                null, values);

        // if(insertado)
    }

    @Override
    public int modificaProducto(String idProducto, String nombre, double precio) {
        ContentValues values = new ContentValues();
        values.put(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD, nombre);
        values.put(RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO, precio);

        //modificamos la entrada
        return database
                .update(RecaderoContract.ProductosEntry.TABLE_PRODUCTOS, values,
                        RecaderoContract.ProductosEntry._ID + " = "
                                + idProducto, null
                );
    }

    @Override
    public ArrayList<Productos> obtenerProductos() {
        ArrayList<Productos> result = new ArrayList<Productos>();

        // abrimos el cursor y l orecorremos
        Cursor cursor = database.query(RecaderoContract.ProductosEntry.TABLE_PRODUCTOS,
                allColumns, null, null, null, null, null);

        while (cursor.moveToNext()) {
            // result.add(cursor.getInt(0)+" " +cursor.getString(1));
            Productos prod = new Productos();
            prod.setId(cursor.getInt(0));
            prod.setNombreProducto(cursor.getString(1));
            // prod.setCantidad(cursor.getInt(1));
            prod.setPrecio(BigDecimal.valueOf(cursor.getDouble(2)));
            prod.setTienda(cursor.getInt(3));
            prod.setMarca(cursor.getInt(4));

            result.add(prod);// añadimos productos
        }
        cursor.close();// cerramos cursor

        return result;
    }

    @Override
    public ArrayList<Productos> obtenerProductosOrdenados(String column) {

        ArrayList<Productos> result = new ArrayList<Productos>();

        // Obtenemos el cursor y lo recorremos
        Cursor cursor = database.query(RecaderoContract.ProductosEntry.TABLE_PRODUCTOS,
                allColumns, null, null, null, null, column);

        while (cursor.moveToNext()) {
            // result.add(cursor.getInt(0)+" " +cursor.getString(1));
            Productos prod = new Productos();
            prod.setId(cursor.getInt(0));
            prod.setNombreProducto(cursor.getString(1));
            // prod.setCantidad(cursor.getInt(1));
            prod.setPrecio(BigDecimal.valueOf(cursor.getDouble(2)));
            prod.setTienda(cursor.getInt(3));
            prod.setMarca(cursor.getInt(4));

            result.add(prod);// añadimos productos
        }
        cursor.close();// cerramos cursor

        return result;

    }

    @Override
    public ArrayList<Productos> obtenerProductosDeLista() {
        ArrayList<Productos> result = new ArrayList<Productos>();

        String sql = "SELECT " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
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
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD;

        // Obtenemos curso de datos
        Cursor cursor = database.rawQuery(sql, null);

        // recorremos el cursor
        while (cursor.moveToNext()) {
            // result.add(cursor.getInt(0)+" " +cursor.getString(1));
            Productos prod = new Productos();
            prod.setNombreProducto(cursor.getString(0));
            prod.setCantidad(cursor.getInt(1));
            prod.setPrecio(BigDecimal.valueOf(cursor.getDouble(2)));
            prod.setId(cursor.getInt(3));

            result.add(prod);// añadimos los productos
        }
        cursor.close();// cerramos cursor

        return result;
    }

    @Override
    public ArrayList<Productos> obtenerProductosSelcDeLista(boolean seleccionado) {
        ArrayList<Productos> result = new ArrayList<Productos>();

        // conversion de boolean
        int select = 0;
        if (seleccionado) {
            select = 1;
        }

        String sql = "SELECT " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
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
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD;

        // Obtenemos curso de datos
        Cursor cursor = database.rawQuery(sql, null);

        // recorremos el cursor
        while (cursor.moveToNext()) {
            // result.add(cursor.getInt(0)+" " +cursor.getString(1));
            Productos prod = new Productos();
            prod.setNombreProducto(cursor.getString(0));
            prod.setCantidad(cursor.getInt(1));
            prod.setPrecio(BigDecimal.valueOf(cursor.getDouble(2)));
            prod.setId(cursor.getInt(3));

            result.add(prod);// añadimos los productos
        }
        cursor.close();// cerramos cursor

        return result;
    }

    @Override
    public BigDecimal[] obtenerTotales() {

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal totalComprados = BigDecimal.ZERO;

        // Consulta
        String sql = "SELECT " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + "."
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
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD;

        // Obtenemos curso de datos
        Cursor cursor = database.rawQuery(sql, null);

        // recorremos el cursor
        while (cursor.moveToNext()) {

            int seleccionado = cursor.getInt(4);
            if (seleccionado == 1) {// si esta seleccionado

                BigDecimal cant = new BigDecimal(cursor.getInt(1));
                BigDecimal precioUnidad = BigDecimal.valueOf(cursor
                        .getDouble(2));

                BigDecimal precio = cant.multiply(precioUnidad);

                totalComprados = totalComprados.add(precio);

            }

            BigDecimal cant = new BigDecimal(cursor.getInt(1));
            BigDecimal precioUnidad = BigDecimal.valueOf(cursor.getDouble(2));

            BigDecimal precio = cant.multiply(precioUnidad);

            total = total.add(precio);
        }
        cursor.close();// cerramos cursor

        return new BigDecimal[]{total, totalComprados};

    }

    @Override
    public int borrarProducto(int idProducto) {
        // borra el producto
        return database.delete(RecaderoContract.ProductosEntry.TABLE_PRODUCTOS, RecaderoContract.ProductosEntry._ID + " = " + idProducto, null);
    }
}
