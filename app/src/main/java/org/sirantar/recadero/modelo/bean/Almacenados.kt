package org.sirantar.recadero.modelo.bean

import java.io.Serializable
import java.util.Date

class Almacenados : Serializable {
    var idProducto: Int = 0
    var cantidadProducto: Int = 0
    var fechaCaducidad: Date? = null
    var lugarAlmacenado: String? = null

    companion object {
        /**
         * 
         */
        private const val serialVersionUID = 1L
    }
}
