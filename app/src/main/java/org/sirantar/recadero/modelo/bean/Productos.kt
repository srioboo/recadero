package org.sirantar.recadero.modelo.bean

import java.io.Serializable
import java.math.BigDecimal

class Productos : Serializable {
    @JvmField
    var nombreProducto: String? = null

    @JvmField
    var cantidad: Int = 0

    @JvmField
    var precio: BigDecimal? = null

    /*public Date getFechaCaducidad() {
       return fechaCaducidad;
   }

   public void setFechaCaducidad(Date fechaCaducidad) {
       this.fechaCaducidad = fechaCaducidad;
   }*/
    //private Date fechaCaducidad;
    @JvmField
    var tienda: Int = 0

    @JvmField
    var marca: Int = 0

    var isSelected: Boolean = false

    @JvmField
    var id: Int = 0


    companion object {
        /**
         * 
         */
        private const val serialVersionUID = 1L
        @JvmField
        var NOMBRE_PRODUCTO: String = "nombre"
        @JvmField
        var CANTIDAD_PRODUCTO: String = "cantidad"
        @JvmField
        var ID_PRODUCTO: String = "idProducto"
        @JvmField
        var PRECIO_PRODUCTO: String = "precio"
    }
}
