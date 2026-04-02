package org.sirantar.recadero.vistas.dialogs

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.bean.Productos

class DialogModifyProduct : DialogFragment() {
    var mListener: DialogModifyProductListener? = null
    private var situacion = 0
    private var nombreProducto: String? = null
    private var precioProducto = 0.0
    private var idProducto = 0

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)
        try {
            mListener = activity as DialogModifyProductListener
        } catch (e: ClassCastException) {
            // Si la actividad no se implementa se lanza la excepción
            throw ClassCastException(
                activity.toString() +
                    " debe implementar DialogModifyProductListener",
            )
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        var titulo = ""

        // Creamos el dialogo a través del builder
        val builder = AlertDialog.Builder(getActivity())

        // Inflater para obtener la vista
        val inflater = requireActivity().getLayoutInflater()

        // Creamos la vista a usar
        val vista = inflater.inflate(R.layout.dialog_add_product, null)

        // comprobar si tenemos un bundle
        val bun = this.getArguments()
        if (bun == null) { // si no tenemos Bundle creamos
            titulo = "Crear nuevo producto"

            situacion = 0
        } else { // si tenemos modificamos producto
            nombreProducto = bun.getString(Productos.NOMBRE_PRODUCTO)
            precioProducto = bun.getDouble(Productos.precioProducto)
            idProducto = bun.getInt(Productos.idProducto)

            // nombre y validacion de nombre
            val nombre = vista.findViewById<View?>(R.id.nombre_producto) as TextView
            val precio = vista.findViewById<View?>(R.id.precio_producto) as TextView

            nombre.setText(nombreProducto)
            if (nombre
                    .getText()
                    .toString()
                    .length == 0
            ) {
                nombre.setError("2se requiere el nombre el producto")
            }
            precio.setText(precioProducto.toString())

            titulo = "Modificar producto"

            situacion = 1
        }

        // Creamos el dialogo
        builder
            .setTitle(titulo)
            .setView(vista)
            /* TODO FIX .setNegativeButton(
                R.string.bt_dialog_cancel,
                DialogModifyProduct.CancelOnClickListener()
            )
            .setPositiveButton(
                R.string.bt_dialog_ok,
                DialogModifyProduct.OkOnClickListener()
            )*/

        return builder.create()
    }

    interface DialogModifyProductListener {
        fun onCreateProduct(
            dialog: DialogFragment?,
            nombreProducto: String?,
            precio: Double,
        )

        fun onEditProduct(
            dialog: DialogFragment?,
            idProducto: Int,
            nombre: String?,
            precio: Double,
        )
    }

    /**
     * Metodo de cancelacion
     *
     * @author salrio
     */
    private inner class CancelOnClickListener : DialogInterface.OnClickListener {
        override fun onClick(
            dialog: DialogInterface?,
            which: Int,
        ) {
            // Toast.makeText(getActivity(), "Activity will continue",
            // Toast.LENGTH_LONG).show();
            this@DialogModifyProduct.getDialog()!!.cancel() // cancelamos la edicion/añadido
        }
    }

    /**
     * Metodo Ok
     *
     * @author salrio
     */
    private inner class OkOnClickListener : DialogInterface.OnClickListener {
        override fun onClick(
            dialog: DialogInterface?,
            which: Int,
        ) {
            // Toast.makeText(getActivity(), "Pulsado elemento de la lista",
            // Toast.LENGTH_LONG).show();

            val nombre =
                this@DialogModifyProduct
                    .getDialog()!!
                    .findViewById<View?>(R.id.nombre_producto) as TextView
            if (nombre.getText().toString().length == 0) {
                nombre.setError("se requiere el nombre el producto")
            }
            val precio =
                this@DialogModifyProduct
                    .getDialog()!!
                    .findViewById<View?>(R.id.precio_producto) as TextView

            nombreProducto = nombre.getText().toString()
            precioProducto = precio.getText().toString().toDouble()

            if (situacion == 0 && nombre.getError() == null) { // creacion
                mListener!!.onCreateProduct(
                    this@DialogModifyProduct,
                    nombreProducto,
                    precioProducto,
                )
            } else if (situacion == 1 && nombre.getError() == null) { // Modificacion

                mListener!!.onEditProduct(
                    this@DialogModifyProduct,
                    idProducto,
                    nombreProducto,
                    precioProducto,
                )
            } else {
                this@DialogModifyProduct.getDialog()!!.show()
            }
        }
    }
}
