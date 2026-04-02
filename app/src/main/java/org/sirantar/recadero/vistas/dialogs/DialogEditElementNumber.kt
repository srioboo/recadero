package org.sirantar.recadero.vistas.dialogs

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.NumberPicker
import androidx.fragment.app.DialogFragment
import org.sirantar.recadero.R

class DialogEditElementNumber : DialogFragment() {
    // private Productos producto;
    var numPick: NumberPicker? = null
    var idProducto: Int = 0

    // Use this instance of the interface to deliver action events
    var mListener: DialogEditElementNumberListener? = null
    private val dialog: AlertDialog? = null

    // Override the Fragment.onAttach() method to instantiate the NoticeDialogListener
    override fun onAttach(activity: Activity) {
        super.onAttach(activity)
        // Verify that the host activity implements the callback interface
        try {
            // Instantiate the NoticeDialogListener so we can send events to the host
            mListener = activity as DialogEditElementNumberListener
        } catch (e: ClassCastException) {
            // The activity doesn't implement the interface, throw exception
            throw ClassCastException(
                activity.toString() +
                    " debe implementar DialogEditElementNumberListener",
            )
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Usal el builder para crear el contructor del dialogo

        val builder = AlertDialog.Builder(getActivity())

        // obtenemos el id del producto y su cantidad
        val bun = this.getArguments()
        idProducto = bun!!.getInt("idProducto")

        var cantidad = 0
        cantidad = bun.getInt("cantidad")

        // Inflater para obtener la vista
        val inflater = requireActivity().getLayoutInflater()

        // Creamos la vista a usar
        val vista =
            inflater.inflate(
                R.layout.dialog_edit_list_product_av,
                null,
            )

        // Modificamos el número de la vista y asignamos los valores al selector
        // de numeros
        numPick = vista.findViewById<View?>(R.id.numberPicker1) as NumberPicker
        numPick!!.setMaxValue(9)
        numPick!!.setMinValue(1)
        numPick!!.setWrapSelectorWheel(false)
        val values: Array<String?> =
            arrayOf<String>(
                "1",
                "2",
                "3",
                "4",
                "5",
                "6",
                "7",
                "8",
                "9",
            ) as Array<String?>
        numPick!!.setDisplayedValues(values) // asignamos los valores visibles
        numPick!!.setValue(cantidad) // asignamos la cantidad

        // Creamos el dialogo
        builder
            .setTitle("Modificación de la cantidad del producto")
            .setView(vista)
            /* TODO FIX? .setNegativeButton(
                R.string.bt_dialog_cancel,
                DialogEditElementNumber.CancelOnClickListener()
            )
            .setPositiveButton(
                R.string.bt_dialog_ok,
                DialogEditElementNumber.OkOnClickListener()
            )*/

        // Create el objeto AlertDialog y devolverlo
        return builder.create()
    }

    /* The activity that creates an instance of this dialog fragment must
     * implement this interface in order to receive event callbacks.
     * Each method passes the DialogFragment in case the host needs to query it. */
    interface DialogEditElementNumberListener {
        fun onDialogPositiveClick(
            dialog: DialogFragment?,
            cancantidadProducto: Int,
            idProducto: Int,
        )

        fun onDialogNegativeClick(dialog: DialogFragment?)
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
            // SRN provisiolan DialogEditElementNumber.this.getDialog().cancel();
            mListener!!.onDialogNegativeClick(this@DialogEditElementNumber)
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
            // DialogEditListaCompraRow.this.finish();
            // Toast.makeText(getActivity(), "Pulsado elemento de la lista",
            // Toast.LENGTH_LONG).show();
            val cantidadProducto = numPick!!.getValue()
            mListener!!.onDialogPositiveClick(
                this@DialogEditElementNumber,
                cantidadProducto,
                idProducto,
            )
        }
    }
}
