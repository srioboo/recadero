package org.sirantar.recadero.vistas.dialogs

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import org.sirantar.recadero.modelo.bean.Productos

class DialogEditListaCompraRow : DialogFragment() {
    // Usar esta instancia del interfa para enviar los eventos a los actions
    var mListener: DialogEditListaCompraRowListener? = null

    // Variables y objetos
    private var idProducto = 0
    private var nombre: String? = null
    private var cantidad: String? = null
    private var precio = 0.0
    private var eleccion = 0

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)

        // Verificación de que el host implementa el interface
        try {
            // Instaciar DialogEditListaCompraRowListener para poder enviar eventos al host
            mListener = activity as DialogEditListaCompraRowListener
        } catch (e: ClassCastException) {
            // La actividad no implentea el interfaz, lanzamos la excepcion
            throw ClassCastException(
                activity.toString() +
                    " debe implementar DialogEditListaCompraRowListener",
            )
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // variables

        val valores = arrayOf<CharSequence?>("Editar", "Borrar")
        val selected = -1

        // Usamos la clase Builder para la construcción adecuada del dialogo
        val builder = AlertDialog.Builder(getActivity())

        // Obtenemos los datos de identificación del producto
        val bun = this.getArguments()
        idProducto = bun!!.getInt(Productos.ID_PRODUCTO)
        nombre = bun.getString(Productos.NOMBRE_PRODUCTO)
        cantidad = bun.getString(Productos.CANTIDAD_PRODUCTO)
        precio = bun.getDouble(Productos.PRECIO_PRODUCTO)

        // construimos el dialog simplificando la gestión de borrar o editar
        builder // .setNegativeButton(R.string.bt_dialog_cancel, new CancelOnClickListener())
            .setItems(
                valores,
                object : DialogInterface.OnClickListener {
                    override fun onClick(
                        dialog: DialogInterface?,
                        which: Int,
                    ) {
                        // asignamos la elección e la lista
                        eleccion = which
                        if (eleccion == 0) {
                            mListener!!.onDialogPositiveClickEdit(
                                this@DialogEditListaCompraRow,
                                idProducto,
                                nombre,
                                precio,
                            )
                            // Toast.makeText(getActivity(), "Edicion:  " + eleccion,
                            // 	Toast.LENGTH_LONG).show();
                        } else if (eleccion == 1) {
                            // mListener.onDialogPositiveClickDelete(DialogEditListaCompraRow.this, idProducto);
                            // Toast.makeText(getActivity(), "Borrado:  " + eleccion,
                            // 	Toast.LENGTH_LONG).show();
                            val bldSure = AlertDialog.Builder(getActivity())
                            bldSure
                                .setTitle("¿Desea borrar este producto?")
                                .setMessage("El producto se eliminara")
                            /* TODO FIX .setPositiveButton(
                                R.string.bt_dialog_borrar,
                                DialogEditListaCompraRow.OkOnClickListener()
                            )
                            .setNegativeButton(
                                R.string.bt_dialog_cancel,
                                DialogEditListaCompraRow.CancelOnClickListener()
                            )*/
                            bldSure.create().show()
                        } else {
                            Toast
                                .makeText(
                                    getActivity(),
                                    "Eleccion incorrecta:  " + eleccion,
                                    Toast.LENGTH_LONG,
                                ).show()
                        }
                    }
                },
            )

        // Create el objeto AlertDialog y devolverlo
        return builder.create()
    }

    /* La actividad que crea una instancia de este dialog fragment debe
     * implementar este interface para recibir retorno de eventos.
     * Cada metodo pasa el DialogFragment en caso de que el host lo requiera. */
    interface DialogEditListaCompraRowListener {
        fun onDialogPositiveClickEdit(
            dialog: DialogFragment?,
            idProducto: Int,
            nombre: String?,
            precio: Double,
        )

        fun onDialogPositiveClickDelete(
            dialog: DialogFragment?,
            idProducto: Int,
        ) // public void onDialogNegativeClick(DialogFragment dialog);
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
            // 		Toast.LENGTH_LONG).show();
            this@DialogEditListaCompraRow.getDialog()!!.cancel()
        }
    }

    /**
     * Metodo OK
     *
     * @author salrio
     */
    private inner class OkOnClickListener : DialogInterface.OnClickListener {
        override fun onClick(
            dialog: DialogInterface?,
            which: Int,
        ) {
            // Toast.makeText(getActivity(), "Pulsado elemento de la lista: " + which,
            // 		Toast.LENGTH_LONG).show();

            if (eleccion == 0) {
                mListener!!.onDialogPositiveClickEdit(
                    this@DialogEditListaCompraRow,
                    idProducto,
                    nombre,
                    precio,
                )
            } else if (eleccion == 1) {
                mListener!!.onDialogPositiveClickDelete(this@DialogEditListaCompraRow, idProducto)
            } else {
                Toast
                    .makeText(
                        getActivity(),
                        "Eleccion incorrecta:  " + eleccion,
                        Toast.LENGTH_LONG,
                    ).show()
            }
        }
    }
}
