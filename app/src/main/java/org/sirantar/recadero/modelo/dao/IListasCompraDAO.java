package org.sirantar.recadero.modelo.dao;

import org.sirantar.recadero.modelo.bean.ListaCompra;
import org.sirantar.recadero.modelo.bean.Productos;

import java.util.ArrayList;

public interface IListasCompraDAO {

    /**
     * Guarda una lista de la compra
     */
    public void guardarListas();

    /**
     * Obtiene las listas
     *
     * @return
     */
    public ArrayList<ListaCompra> obtenerListas();

    /**
     * Muestra la cantidad de producto en la lista,
     * mostrará 0 si no hay
     *
     * @param producto
     * @return
     */
    public int cantidadProductoEnLista(Productos producto);

    /**
     * guarda productos en la lista
     *
     * @param productos
     * @return numero de productos guardados
     */
    public int guardaProductosEnLista(ArrayList<Productos> productos);

    /**
     * guarda un producto en la lista
     *
     * @param producto
     * @return numero de productos guardados
     */
    public int guardaProductoEnLista(Productos producto);

    /**
     * incrementa la cantidad de un producto en la lista
     *
     * @param producto
     * @param cantidadProducto
     * @return
     */
    public int annadeProductoALista(Productos producto, int cantidadProducto);

    /**
     * incrementa la cantidad de un producto en la lista
     *
     * @param idProducto
     * @param cantidadProducto
     * @return
     */
    public int annadeProductoALista(int idProducto, int cantidadProducto);

    /**
     * Borra todos los productos de la lista
     *
     * @return
     */
    public int borrarTodosProductosDeLista();

    /**
     * borra un producto de la lista
     *
     * @param producto
     * @return
     */
    public int borrarProductoDeLista(Productos producto);

    /**
     * borra un producto de la lista
     *
     * @param productoId
     * @return
     */
    public int borrarProductoDeLista(int productoId);

    /**
     * Actualiza la seleccion del producto de la lista
     *
     * @param producto
     * @return
     */
    public int actualizaSeleccionProductoDeLista(Productos producto, boolean seleccionado);

    /**
     * Abre la base de datos
     */
    //public void open();

    /**
     * Cierra la base de datos
     */
    public void close();
}
