package org.sirantar.recadero.modelo.bean;

import java.io.Serializable;

/**
 * Created by salrio on 3/05/14.
 * <p/>
 * Se implementa la Clase tienda para uso como bean de datos
 */
public class Tiendas implements Serializable {

    private String nombreTienda;

    private int idTienda;

    public int getIdTienda() {
        return idTienda;
    }

    public void setIdTienda(int idTienda) {
        this.idTienda = idTienda;
    }

    public String getNombreTienda() {
        return nombreTienda;
    }

    public void setNombreTienda(String nombreTienda) {
        this.nombreTienda = nombreTienda;
    }


}
