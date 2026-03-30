package org.sirantar.recadero.modelo.bean

import java.io.Serializable

class ListaCompra : Serializable {
    @JvmField
    var nombreLista: String? = null

    var idProducto: Int = 0

    var cantidadProducto: Int = 0

    companion object {
        /**
         * 
         */
        private const val serialVersionUID = 1L
    }
}
