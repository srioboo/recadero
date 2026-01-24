package org.sirantar.recadero.vistas.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.app.Dialog;
import androidx.fragment.app.DialogFragment;;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.Toast;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.bean.Productos;

public class DialogEditListaCompraRow extends DialogFragment {

    // Usar esta instancia del interfa para enviar los eventos a los actions
    DialogEditListaCompraRowListener mListener;
    //Variables y objetos
    private int idProducto;
    private String nombre;
    private String cantidad;
    private double precio;
    private int eleccion;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);

        //Verificación de que el host implementa el interface
        try {// Instaciar DialogEditListaCompraRowListener para poder enviar eventos al host
            mListener = (DialogEditListaCompraRowListener) activity;
        } catch (ClassCastException e) {
            // La actividad no implentea el interfaz, lanzamos la excepcion
            throw new ClassCastException(activity.toString()
                    + " debe implementar DialogEditListaCompraRowListener");
        }
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        //variables
        final CharSequence[] valores = {"Editar", "Borrar"};
        int selected = -1;

        // Usamos la clase Builder para la construcción adecuada del dialogo
        Builder builder = new AlertDialog.Builder(getActivity());

        //Obtenemos los datos de identificación del producto
        Bundle bun = this.getArguments();
        idProducto = bun.getInt(Productos.ID_PRODUCTO);
        nombre = bun.getString(Productos.NOMBRE_PRODUCTO);
        cantidad = bun.getString(Productos.CANTIDAD_PRODUCTO);
        precio = bun.getDouble(Productos.PRECIO_PRODUCTO);

        //construimos el dialog simplificando la gestión de borrar o editar
        builder //.setNegativeButton(R.string.bt_dialog_cancel, new CancelOnClickListener())
                .setItems(valores, new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //asignamos la elección e la lista
                        eleccion = which;
                        if (eleccion == 0) {
                            mListener.onDialogPositiveClickEdit(DialogEditListaCompraRow.this, idProducto, nombre, precio);
                            //Toast.makeText(getActivity(), "Edicion:  " + eleccion,
                            //	Toast.LENGTH_LONG).show();
                        } else if (eleccion == 1) {
                            //mListener.onDialogPositiveClickDelete(DialogEditListaCompraRow.this, idProducto);
                            //Toast.makeText(getActivity(), "Borrado:  " + eleccion,
                            //	Toast.LENGTH_LONG).show();
                            Builder bldSure = new AlertDialog.Builder(getActivity());
                            bldSure.setTitle("¿Desea borrar este producto?")
                                    .setMessage("El producto se eliminara")
                                    .setPositiveButton(R.string.bt_dialog_borrar, new OkOnClickListener())
                                    .setNegativeButton(R.string.bt_dialog_cancel, new CancelOnClickListener());
                            bldSure.create().show();
                        } else {
                            Toast.makeText(getActivity(), "Eleccion incorrecta:  " + eleccion,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });

        // Create el objeto AlertDialog y devolverlo
        return builder.create();
    }

    /* La actividad que crea una instancia de este dialog fragment debe
     * implementar este interface para recibir retorno de eventos.
     * Cada metodo pasa el DialogFragment en caso de que el host lo requiera. */
    public interface DialogEditListaCompraRowListener {
        public void onDialogPositiveClickEdit(DialogFragment dialog, int idProducto, String nombre, double precio);

        public void onDialogPositiveClickDelete(DialogFragment dialog, int idProducto);
        //public void onDialogNegativeClick(DialogFragment dialog);
    }

    /**
     * Metodo de cancelacion
     *
     * @author salrio
     */
    private final class CancelOnClickListener implements
            DialogInterface.OnClickListener {
        public void onClick(DialogInterface dialog, int which) {
            //Toast.makeText(getActivity(), "Activity will continue",
            //		Toast.LENGTH_LONG).show();
            DialogEditListaCompraRow.this.getDialog().cancel();
        }
    }

    /**
     * Metodo OK
     *
     * @author salrio
     */
    private final class OkOnClickListener implements
            DialogInterface.OnClickListener {
        public void onClick(DialogInterface dialog, int which) {
            //Toast.makeText(getActivity(), "Pulsado elemento de la lista: " + which,
            //		Toast.LENGTH_LONG).show();

            if (eleccion == 0) {
                mListener.onDialogPositiveClickEdit(DialogEditListaCompraRow.this, idProducto, nombre, precio);
            } else if (eleccion == 1) {
                mListener.onDialogPositiveClickDelete(DialogEditListaCompraRow.this, idProducto);
            } else {
                Toast.makeText(getActivity(), "Eleccion incorrecta:  " + eleccion,
                        Toast.LENGTH_LONG).show();
            }

        }

    }

}
