package org.sirantar.recadero.modelo.bean;

import java.io.Serializable;
import java.util.Date;

public class Almacenados implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    private int idProducto;
    private int cantidadProducto;
    private Date fechaCaducidad;
    private String lugarAlmacenado;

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

    public Date getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(Date fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }

    public String getLugarAlmacenado() {
        return lugarAlmacenado;
    }

    public void setLugarAlmacenado(String lugarAlmacenado) {
        this.lugarAlmacenado = lugarAlmacenado;
    }

}
