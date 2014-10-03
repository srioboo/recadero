package org.sirantar.recadero.modelo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.sirantar.recadero.modelo.RecaderoContract;
import org.sirantar.recadero.modelo.RecaderoSQLHelper;
import org.sirantar.recadero.modelo.bean.ListaCompra;
import org.sirantar.recadero.modelo.bean.Productos;

import java.util.ArrayList;

public class ListasCompraDAO extends RecaderoSQLHelper implements IListasCompraDAO {

    // Database fields
    private SQLiteDatabase database;
    //private RecaderoSQLHelper dbHelper;

    private String[] allColumns = {RecaderoContract.ListaCompraEntry._ID,
            RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_COMMENT,
            RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA,
            RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD,
            RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD,
    };

    // constructor
    public ListasCompraDAO(Context context) {
        super(context);
        //dbHelper = new RecaderoSQLHelper(context);
        super.open();
        database = super.getDatabase();
    }

/*	public void open() throws SQLException {
        database = dbHelper.getWritableDatabase();
	}*/

    public void close() {
        if (database != null && database.isOpen()) {
            //database.close();
            super.close();
        }
    }

    @Override
    public void guardarListas() {
        // TODO Auto-generated method stub

    }

    @Override
    public int guardaProductosEnLista(ArrayList<Productos> productos) {

        //variables
        int numProductos = 0;
        ContentValues values = null;

        for(Productos prod : productos){

            if (prod.isSelected()) {
                values = new ContentValues();
                values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA, "lista compra test");
                values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD, 1);
                values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD, prod.getId());
                values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_COMMENT, "comentario");
                values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_SELECCIONADO, false);

                long test = database.insert(RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA, null, values);
                numProductos++;
            }
        }

        return numProductos;
    }

    @Override
    public int guardaProductoEnLista(Productos pro) {

        //variables
        int numProductos = 1;
        ContentValues values = new ContentValues();
        values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA, "lista compra test");
        values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD, 1);
        values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD, pro.getId());
        values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_COMMENT, "comentario");
        values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_SELECCIONADO, false);

        long test = database.insert(RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA, null, values);

        return numProductos;
    }

    @Override
    public ArrayList<ListaCompra> obtenerListas() {

        //Obtenemos la lista
        ArrayList<ListaCompra> listado = new ArrayList<ListaCompra>();

        //TODO esto obtiene todas las listas, con duplicados, porque cada lista tendrá muchos productos
        //tengo que hacer un distinct
        Cursor cursor = database.query(RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA, allColumns, null, null, null, null, null);

        while (cursor.moveToNext()) {
            ListaCompra lstComp = new ListaCompra();

            //lstComp.setCantidadProducto();
            //lstComp.setIdProducto();
            lstComp.setNombreLista(cursor.getString(3));

            listado.add(lstComp);
        }


        return listado;
    }

    @Override
    public int borrarTodosProductosDeLista() {
        // Borra todos los productos de la lista
        return database.delete(RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA, null, null);
    }

    @Override
    public int borrarProductoDeLista(Productos producto) {
        // Borra el producto de la lista
        return database.delete(RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA, RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " = " + producto.getId(), null);
    }

    @Override
    public int borrarProductoDeLista(int productoId) {
        // Borra el producto de la lista
        return database.delete(RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA, RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " = " + productoId, null);
    }

    @Override
    public int actualizaSeleccionProductoDeLista(Productos producto, boolean seleccionado) {

        //conversión seleccionado
        int select = 0;
        if (seleccionado) {
            select = 1;
        }

        //Asignamos la clausula where
        String whereClause = RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " = " + producto.getId();

        //Asignamos los valores a cambiar
        ContentValues values = new ContentValues();
        values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_SELECCIONADO, select);

        //actualizamos
        return database.update(RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA, values, whereClause, null);
    }

    @Override
    public int cantidadProductoEnLista(Productos producto) {

        //variables
        int cantidad = 0;

        //Asignamos la clausula where, groupBy, etc
        String whereClause = RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " = " + producto.getId();
        String groupBy = RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD;

        Cursor cursor = database.query(true, RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA,
                new String[]{RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD, RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD},
                whereClause, null, groupBy, null, null, null);

        while (cursor.moveToNext()) {
            int cant = cursor.getInt(1);
            cantidad = cantidad + cant;
        }

        return cantidad;
    }

    @Override
    public int annadeProductoALista(Productos producto, int cantidadProducto) {

        int resultado = 0;

        if (producto != null) {
            resultado = this.annadeProductoALista(producto.getId(), cantidadProducto);
        }

        return resultado;
    }

    @Override
    public int annadeProductoALista(int idProducto, int cantidadProducto) {

        // Asignamos la clausula where
        String whereClause = RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " = "
                + idProducto;

        // Asignamos los valores a cambiar
        ContentValues values = new ContentValues();
        values.put(RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD, cantidadProducto);

        // actualizamos
        return database.update(RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA,
                values, whereClause, null);
    }

}
