package org.sirantar.recadero.modelo.bean

class Grupos(
    @JvmField var string: String?,
) {
    @JvmField
    val children: ArrayList<Productos?> = ArrayList<Productos?>()
}
