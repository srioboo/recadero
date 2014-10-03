package org.sirantar.recadero.modelo.dao;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.sirantar.recadero.modelo.RecaderoContract;
import org.sirantar.recadero.modelo.RecaderoSQLHelper;
import org.sirantar.recadero.modelo.bean.Tiendas;

import java.util.ArrayList;

/**
 * Created by salrio on 3/05/14.
 * <p/>
 * Implementación del DAO de la tienda
 */
public class TiendasDAO extends RecaderoSQLHelper implements ITiendasDAO {

    private SQLiteDatabase database;

    private String[] allcolumns = {RecaderoContract.ShopEntry._ID,
                                   RecaderoContract.ShopEntry.COLUMN_TIEN_NOM_TIEN};

    //contructor
    public TiendasDAO(Context context) {
        super(context);
        super.open();

        database = super.getDatabase();
    }

    @Override
    public ArrayList<Tiendas> obtenerTiendas() {

        ArrayList<Tiendas> tiendas = new ArrayList<Tiendas>();

        Cursor cursor = database.query(RecaderoContract.ShopEntry.TABLE_TIENDAS, allcolumns, null, null, null, null, null);

        //recorremos los datos y los introductimos
        while(cursor.moveToNext()){
            Tiendas tienda = new Tiendas();

            tienda.setIdTienda(cursor.getInt(0));
            tienda.setNombreTienda(cursor.getString(1));

            tiendas.add(tienda);
        }
        close();//cerramos la base de datos

        return tiendas;
    }

    @Override
    public Cursor getTiendas(){
        return database.query(RecaderoContract.ShopEntry.TABLE_TIENDAS, allcolumns, null, null, null, null, null);
    }

    @Override
    public Tiendas obtenerTiendaPorId() {
        return null;
    }

    //@Override
   /* public void open() {

    }*/

    @Override
    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
