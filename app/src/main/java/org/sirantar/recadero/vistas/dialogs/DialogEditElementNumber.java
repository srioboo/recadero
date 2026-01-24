package org.sirantar.recadero.vistas.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.app.Dialog;
import androidx.fragment.app.DialogFragment;;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.NumberPicker;

import org.sirantar.recadero.R;

public class DialogEditElementNumber extends DialogFragment {

    //private Productos producto;
    public NumberPicker numPick;
    public int idProducto;
    // Use this instance of the interface to deliver action events
    DialogEditElementNumberListener mListener;
    private AlertDialog dialog;

    // Override the Fragment.onAttach() method to instantiate the NoticeDialogListener
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        // Verify that the host activity implements the callback interface
        try {
            // Instantiate the NoticeDialogListener so we can send events to the host
            mListener = (DialogEditElementNumberListener) activity;
        } catch (ClassCastException e) {
            // The activity doesn't implement the interface, throw exception
            throw new ClassCastException(activity.toString()
                    + " debe implementar DialogEditElementNumberListener");
        }
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        // Usal el builder para crear el contructor del dialogo
        Builder builder = new AlertDialog.Builder(getActivity());

        //obtenemos el id del producto y su cantidad
        Bundle bun = this.getArguments();
        idProducto = bun.getInt("idProducto");

        int cantidad = 0;
        cantidad = bun.getInt("cantidad");

        // Inflater para obtener la vista
        LayoutInflater inflater = getActivity().getLayoutInflater();

        // Creamos la vista a usar
        View vista = inflater.inflate(R.layout.dialog_edit_list_product_av,
                null);

        // Modificamos el número de la vista y asignamos los valores al selector
        // de numeros
        numPick = (NumberPicker) vista.findViewById(R.id.numberPicker1);
        numPick.setMaxValue(9);
        numPick.setMinValue(1);
        numPick.setWrapSelectorWheel(false);
        String[] values = new String[]{"1", "2", "3", "4", "5", "6",
                "7", "8", "9"};
        numPick.setDisplayedValues(values); //asignamos los valores visibles
        numPick.setValue(cantidad); //asignamos la cantidad

        // Creamos el dialogo
        builder.setTitle("Modificación de la cantidad del producto")
                .setView(vista)
                .setNegativeButton(R.string.bt_dialog_cancel,
                        new CancelOnClickListener())
                .setPositiveButton(R.string.bt_dialog_ok,
                        new OkOnClickListener());

        // Create el objeto AlertDialog y devolverlo
        return builder.create();
    }

    /* The activity that creates an instance of this dialog fragment must
     * implement this interface in order to receive event callbacks.
     * Each method passes the DialogFragment in case the host needs to query it. */
    public interface DialogEditElementNumberListener {
        public void onDialogPositiveClick(DialogFragment dialog, int cancantidadProducto, int idProducto);

        public void onDialogNegativeClick(DialogFragment dialog);
    }

    /**
     * Metodo de cancelacion
     *
     * @author salrio
     */
    private final class CancelOnClickListener implements
            DialogInterface.OnClickListener {
        public void onClick(DialogInterface dialog, int which) {
            // Toast.makeText(getActivity(), "Activity will continue",
            // Toast.LENGTH_LONG).show();
            //SRN provisiolan DialogEditElementNumber.this.getDialog().cancel();
            mListener.onDialogNegativeClick(DialogEditElementNumber.this);
        }
    }

    /**
     * Metodo Ok
     *
     * @author salrio
     */
    private final class OkOnClickListener implements
            DialogInterface.OnClickListener {
        public void onClick(DialogInterface dialog, int which) {
            // DialogEditListaCompraRow.this.finish();
            // Toast.makeText(getActivity(), "Pulsado elemento de la lista",
            // Toast.LENGTH_LONG).show();
            int cantidadProducto = numPick.getValue();
            mListener.onDialogPositiveClick(DialogEditElementNumber.this, cantidadProducto, idProducto);

        }

    }

}
