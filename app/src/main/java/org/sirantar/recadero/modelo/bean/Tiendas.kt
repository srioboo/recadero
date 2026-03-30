package org.sirantar.recadero.modelo.bean

import java.io.Serializable

/**
 * Created by salrio on 3/05/14.
 * 
 * 
 * Se implementa la Clase tienda para uso como bean de datos
 */
class Tiendas : Serializable {
    @JvmField
    var nombreTienda: String? = null

    @JvmField
    var idTienda: Int = 0
}
