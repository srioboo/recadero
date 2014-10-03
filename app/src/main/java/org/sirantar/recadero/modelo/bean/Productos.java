package org.sirantar.recadero.modelo.bean;

import java.io.Serializable;
import java.math.BigDecimal;

public class Productos implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1L;
    public static String NOMBRE_PRODUCTO = "nombre";
    public static String CANTIDAD_PRODUCTO = "cantidad";
    public static String ID_PRODUCTO = "idProducto";
    public static String PRECIO_PRODUCTO = "precio";
    private String nombreProducto;

    private int cantidad;

    private BigDecimal precio;

    //private Date fechaCaducidad;

    private int tienda;

    private int marca;

    private boolean selected;

    private int id;

	/*public Date getFechaCaducidad() {
        return fechaCaducidad;
	}

	public void setFechaCaducidad(Date fechaCaducidad) {
		this.fechaCaducidad = fechaCaducidad;
	}*/

    public int getTienda() {
        return tienda;
    }

    public void setTienda(int tienda) {
        this.tienda = tienda;
    }

    public int getMarca() {
        return marca;
    }

    public void setMarca(int marca) {
        this.marca = marca;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


}
