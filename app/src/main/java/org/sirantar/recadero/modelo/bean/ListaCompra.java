package org.sirantar.recadero.modelo.bean;

import java.io.Serializable;

public class ListaCompra implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    private String nombreLista;

    private int idProducto;

    private int cantidadProducto;

    public String getNombreLista() {
        return nombreLista;
    }

    public void setNombreLista(String nombreLista) {
        this.nombreLista = nombreLista;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public int getCantidadProducto() {
        return cantidadProducto;
    }

    public void setCantidadProducto(int cantidadProducto) {
        this.cantidadProducto = cantidadProducto;
    }

}
