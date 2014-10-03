package org.sirantar.recadero.modelo.dao;

import android.database.Cursor;

import org.sirantar.recadero.modelo.bean.Tiendas;

import java.util.ArrayList;

/**
 * Created by salrio on 3/05/14.
 */
public interface ITiendasDAO {

    /**
     * obtiene todas las tiendas
     *
     * @return todas las tiendas
     */
    public ArrayList<Tiendas> obtenerTiendas();

    /**
     * obtiene las tiendas en formato cursor
     *
     * @return tiendas en cursor
     */
    public Cursor getTiendas();

    /**
     * Obtiene datos de una tienda
     *
     * @return obtiene una tienda dado su ide
     */
    public Tiendas obtenerTiendaPorId();

    /**
     * abre base de datos
     *
     */
    //public void open();

    /**
     * cierrabase de datos
     */
    public void close();
}
