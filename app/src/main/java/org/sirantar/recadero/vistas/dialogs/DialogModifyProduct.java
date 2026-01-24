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
import android.widget.TextView;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.bean.Productos;

public class DialogModifyProduct extends DialogFragment {

    DialogModifyProductListener mListener;
    private int situacion;
    private String nombre_producto;
    private double precio_producto;
    private int idProducto;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        try {
            mListener = (DialogModifyProductListener) activity;
        } catch (ClassCastException e) {
            // Si la actividad no se implementa se lanza la excepción
            throw new ClassCastException(activity.toString()
                    + " debe implementar DialogModifyProductListener");
        }
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        String titulo = "";

        // Creamos el dialogo a través del builder
        Builder builder = new AlertDialog.Builder(getActivity());

        // Inflater para obtener la vista
        LayoutInflater inflater = getActivity().getLayoutInflater();

        // Creamos la vista a usar
        View vista = inflater.inflate(R.layout.dialog_add_product, null);

        //comprobar si tenemos un bundle
        Bundle bun = this.getArguments();
        if (bun == null) {//si no tenemos Bundle creamos
            titulo = "Crear nuevo producto";

            situacion = 0;
        } else {//si tenemos modificamos producto
            nombre_producto = bun.getString(Productos.NOMBRE_PRODUCTO);
            precio_producto = bun.getDouble(Productos.PRECIO_PRODUCTO);
            idProducto = bun.getInt(Productos.ID_PRODUCTO);

            //nombre y validacion de nombre
            TextView nombre = (TextView) vista.findViewById(R.id.nombre_producto);
            TextView precio = (TextView) vista.findViewById(R.id.precio_producto);

            nombre.setText(nombre_producto);
            if (nombre.getText().toString().length() == 0)
                nombre.setError("2se requiere el nombre el producto");
            precio.setText(String.valueOf(precio_producto));

            titulo = "Modificar producto";

            situacion = 1;
        }

        // Creamos el dialogo
        builder.setTitle(titulo)
                .setView(vista)
                .setNegativeButton(R.string.bt_dialog_cancel,
                        new CancelOnClickListener())
                .setPositiveButton(R.string.bt_dialog_ok,
                        new OkOnClickListener());

        return builder.create();
    }

    public interface DialogModifyProductListener {
        public void onCreateProduct(DialogFragment dialog, String nombreProducto, double precio);

        public void onEditProduct(DialogFragment dialog, int idProducto, String nombre, double precio);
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
            // Toast.LENGTH_LONG).show();
            DialogModifyProduct.this.getDialog().cancel();//cancelamos la edicion/añadido
        }
    }

    /**
     * Metodo Ok
     *
     * @author salrio
     */
    private final class OkOnClickListener implements
            DialogInterface.OnClickListener {
        @Override
        public void onClick(DialogInterface dialog, int which) {
            //Toast.makeText(getActivity(), "Pulsado elemento de la lista",
            //Toast.LENGTH_LONG).show();

            TextView nombre = (TextView) DialogModifyProduct.this.getDialog().findViewById(R.id.nombre_producto);
            if (nombre.getText().toString().length() == 0) {
                nombre.setError("se requiere el nombre el producto");
            }
            TextView precio = (TextView) DialogModifyProduct.this.getDialog().findViewById(R.id.precio_producto);

            nombre_producto = nombre.getText().toString();
            precio_producto = Double.parseDouble( precio.getText().toString());


            if (situacion == 0 && nombre.getError() == null) {//creacion
                mListener.onCreateProduct(DialogModifyProduct.this, nombre_producto, precio_producto);
            } else if (situacion == 1 && nombre.getError() == null) {//Modificacion

                mListener.onEditProduct(DialogModifyProduct.this, idProducto, nombre_producto, precio_producto);
            } else {
                DialogModifyProduct.this.getDialog().show();
            }


        }

    }

}
