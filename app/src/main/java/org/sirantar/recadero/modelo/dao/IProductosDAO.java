package org.sirantar.recadero.modelo.dao;

import org.sirantar.recadero.modelo.bean.Productos;

import java.math.BigDecimal;
import java.util.ArrayList;

public interface IProductosDAO {


    /**
     * Guarda los productos en la base de datos
     * <p/>
     * TODO por generar el guardado de productos
     */
    public void guardarProductos(String nombreProducto, double precio);

    /**
     * Modifica un producto
     *
     * @param idProducto
     * @param nombre
     * @param precio
     */
    public int modificaProducto(String idProducto, String nombre, double precio);

    /**
     * Lista los productos de la base de datos
     */
    public ArrayList<Productos> obtenerProductos();

    /**
     * Listados de productos en orden
     */
    public ArrayList<Productos> obtenerProductosOrdenados(String column);

    /**
     * Obtiene los productos de una lista
     *
     * @return
     */
    public ArrayList<Productos> obtenerProductosDeLista();

    /**
     * Obtiene los productos seleccionados o no de la lista dependiendo
     * del parametro seleccionado, si es true devuelve los seleccionados
     * si es false devuelve todos
     *
     * @param seleccionado
     * @return
     */
    public ArrayList<Productos> obtenerProductosSelcDeLista(boolean seleccionado);

    /**
     * Borra un producto de la lista
     *
     * @param idProducto
     * @return
     */
    public int borrarProducto(int idProducto);

    /**
     * Obtiene los totales
     */
    public BigDecimal[] obtenerTotales();

    /**
     * Abre la base de datos
     */
    // public void open();

    /**
     * Cierra la base de datos
     */
    public void close();
}
