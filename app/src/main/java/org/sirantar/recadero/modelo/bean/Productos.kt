package org.sirantar.recadero.modelo.bean

import java.io.Serializable
import java.math.BigDecimal
import java.util.Date

data class Productos(
    var nombreProducto: String? = null,
    var cantidad: Int = 0,
    var precio: BigDecimal? = null,
    var fechaCaducidad: Date? = null,
    var tienda: Int = 0,
    var marca: Int = 0,
    var isSelected: Boolean = false,
    var id: Int = 0,
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L

        @JvmField
        var nombreProducto: String = "nombre"

        @JvmField
        var cantidadProducto: String = "cantidad"

        @JvmField
        var idProducto: String = "idProducto"

        @JvmField
        var precioProducto: String = "precio"
    }
}
