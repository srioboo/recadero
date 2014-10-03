package org.sirantar.recadero.vistas.adapters;

import android.app.Activity;
import android.app.FragmentManager;
import android.content.Context;
import android.database.SQLException;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnLongClickListener;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.sirantar.recadero.R;
import org.sirantar.recadero.control.activity.ListasCompraActivity;
import org.sirantar.recadero.modelo.bean.Grupos;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.modelo.dao.IListasCompraDAO;
import org.sirantar.recadero.modelo.dao.ListasCompraDAO;
import org.sirantar.recadero.utils.Utils;
import org.sirantar.recadero.vistas.dialogs.DialogEditElementNumber;
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow;

import java.math.BigDecimal;

public class ComplexExpandableListAdapter extends BaseExpandableListAdapter {

    // Objetos y variables
    private final SparseArray<Grupos> grupos;
    public LayoutInflater inflater;
    public Activity activity;
    public Context context;

    // Constructor
    public ComplexExpandableListAdapter(Activity act, SparseArray<Grupos> grupos) {
        activity = act;
        this.grupos = grupos;
        inflater = act.getLayoutInflater();
    }

    // Constructor
    public ComplexExpandableListAdapter(Context context,
                                        SparseArray<Grupos> grupos) {
        this.context = context;
        this.grupos = grupos;
        inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        // obtenemos un hijo determinado
        return grupos.get(groupPosition).children.get(childPosition);
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public View getChildView(final int groupPosition, final int childPosition,
                             boolean isLastChild, View convertView, ViewGroup parent) {

        // Obteniendo el producto
        final Productos child = (Productos) getChild(groupPosition,
                childPosition);

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.lista_compra_rowlayout,
                    null);
        }

        final ListaCompraViewHolder productosHolder = new ListaCompraViewHolder();

        TextView nombre = (TextView) convertView.findViewById(R.id.nombre);
        TextView precio = (TextView) convertView
                .findViewById(R.id.precio_producto);
        TextView cantidad = (TextView) convertView.findViewById(R.id.cantidad);

        //cambiamos el color del indicador de cantidad dependiendo de la sublista en la que este
        if(groupPosition == 0){
				cantidad.setBackgroundColor(convertView.getResources().getColor(R.color.myblue));
		} else {
            cantidad.setBackgroundColor(convertView.getResources().getColor(R.color.mygreen));
        }


        ImageView imageEdit = (ImageView) convertView.findViewById(R.id.edit_lista_row);

        // cacheamos las vistas
        productosHolder.name = nombre;
        productosHolder.price = precio;
        productosHolder.amount = cantidad;

        nombre.setText(child.getNombreProducto());
        precio.setText(Utils.textToEuros(String.valueOf(child.getPrecio())));
        cantidad.setText(String.valueOf(child.getCantidad()));

        // la lista de la compra
        final ListasCompraActivity listasComprAct = (ListasCompraActivity) context;
        final TextView totalCalculado = (TextView) listasComprAct
                .findViewById(R.id.gasto_previsto);
        final TextView totalComprado = (TextView) listasComprAct
                .findViewById(R.id.gasto_total);

        // obtenemos el adaptador
        final ExpandableListView listado = (ExpandableListView) listasComprAct
                .findViewById(R.id.listaCompraExp);
        final ComplexExpandableListAdapter adaptador = (ComplexExpandableListAdapter) listado
                .getExpandableListAdapter();

        convertView.setOnLongClickListener(new OnLongClickListener() {

            @Override
            public boolean onLongClick(View v) {
                // TODO Auto-generated method stub

                // obtenemos el manejador de bases de datos de la lista de la
                // compra
                IListasCompraDAO lstManger = new ListasCompraDAO(
                        context);
                //lstManger.open(); // abro la base de datos

                try {
                    // si está marcado
                    if (groupPosition == 0) {

                        // Grupos de lista de compras y productos comprados
                        Grupos compras = (Grupos) getGroup(0);
                        Grupos comprados = (Grupos) getGroup(1);

                        // actualizo los elementos de la lista
                        compras.children.remove(child);
                        comprados.children.add(child);

                        // actualizarlo en la lista como comprado
                        int iComprado = lstManger
                                .actualizaSeleccionProductoDeLista(child, true);

                        if (iComprado > 0) {
                            Toast.makeText(context, "COMPRADO", Toast.LENGTH_SHORT)
                                    .show();
                        }

                    } else if (groupPosition == 1) {

                        // Grupos de lista de compras y productos comprados
                        Grupos compras = (Grupos) getGroup(0);
                        Grupos comprados = (Grupos) getGroup(1);

                        compras.children.add(child);
                        comprados.children.remove(child);

                        // actualizarlo en la lista como no comprado
                        int iAdquirir = lstManger
                                .actualizaSeleccionProductoDeLista(child, false);

                        if (iAdquirir > 0) {
                            Toast.makeText(context, "DEVUELTO", Toast.LENGTH_SHORT)
                                    .show();
                        }
                    }

                    // actualizo el adaptador para ver los cambios
                    adaptador.notifyDataSetChanged();
                } catch (SQLException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } finally {
                    // cerramos la base de datos
                    lstManger.close();
                }

                // Obtenemos los totales
                Utils.actualizaTotalsFromDB(context, totalCalculado, totalComprado);

                return true;
            }
        });

        //Edición de la lista de la compra
        final DialogEditListaCompraRow dialogEdit = new DialogEditListaCompraRow();
        final FragmentManager manager = listasComprAct.getFragmentManager();

        //if(imageEdit != null){
        imageEdit.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                int idProducto = child.getId();
                BigDecimal cantidad = child.getPrecio();
                String nombre = child.getNombreProducto();

                Bundle args = new Bundle();
                args.putString(Productos.NOMBRE_PRODUCTO, nombre);
                args.putDouble(Productos.PRECIO_PRODUCTO, cantidad.doubleValue());
                args.putInt(Productos.ID_PRODUCTO, idProducto);
                dialogEdit.setArguments(args);
                dialogEdit.show(manager, "DialogEditListaCompraRow");
            }
        });
        //}

        //Edición de número de elementos
        final DialogEditElementNumber dialogNumber = new DialogEditElementNumber();

        //Al pulsar en el texto de la cantidad
        cantidad.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                //Toast.makeText(context, "pulsado", Toast.LENGTH_SHORT).show();
                int idProducto = child.getId();


                Bundle args = new Bundle();
                args.putInt(Productos.ID_PRODUCTO, idProducto);
                args.putInt(Productos.CANTIDAD_PRODUCTO, child.getCantidad());
                dialogNumber.setArguments(args);
                dialogNumber.show(manager, "DialogEditElementNumber");
            }
        });

        return convertView;
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        // El numero de hijos
        return grupos.get(groupPosition).children.size();
    }

    @Override
    public Object getGroup(int groupPosition) {

        // El grupo
        return grupos.get(groupPosition);
    }

    @Override
    public int getGroupCount() {
        // el número de grupos
        return grupos.size();
    }

    @Override
    public long getGroupId(int groupPosition) {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded,
                             View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.lista_compra_grouplayout,
                    null);
        }
        Grupos group = (Grupos) getGroup(groupPosition);
        //((CheckedTextView) convertView).setText(group.string);
        //((CheckedTextView) convertView).setChecked(isExpanded);
        ((TextView) convertView.findViewById(R.id.lblListHeader)).setText(group.children.size() + " " + group.string);

        //((TextView) convertView).setChecked(isExpanded);

        return convertView;
    }

    @Override
    public boolean hasStableIds() {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        // TODO Auto-generated method stub
        return false;
    }

    /**
     * Contenedor de datos de la vista
     *
     * @author salrio
     */
    private static class ListaCompraViewHolder {
        protected TextView name;
        protected TextView price;
        protected ImageView imageEdit;
        protected TextView amount;
    }

}
