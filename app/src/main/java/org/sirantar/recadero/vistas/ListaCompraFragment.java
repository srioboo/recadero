/**
 *
 */
package org.sirantar.recadero.vistas;

import android.content.Context;
import android.database.SQLException;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.bean.Grupos;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.modelo.dao.IProductosDAO;
import org.sirantar.recadero.modelo.dao.ProductosDAO;
import org.sirantar.recadero.utils.Utils;
import org.sirantar.recadero.vistas.adapters.ComplexExpandableListAdapter;

import java.util.ArrayList;

/**
 * Fragmenos correspondiente a la lista de la compra
 *
 * @author salrio
 */
public class ListaCompraFragment extends Fragment {

    // array de productos camprados y no comprados
    private static ArrayList<Productos> productos;
    private static ArrayList<Productos> productosComp;

    // grupos
    SparseArray<Grupos> groups = new SparseArray<Grupos>();

    // adapter
    private ComplexExpandableListAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View rootView = inflater.inflate(R.layout.fragment_listas_compra,
                container, false);

        // obtener productos desde base de datos y
        // rellenamos los datos de los grupos
        createData(rootView.getContext());

        // creamos el listadapter complejo y añadimos los grupos y sus productos
        ExpandableListView expListView = (ExpandableListView) rootView
                .findViewById(R.id.listaCompraExp);
        setAdapter(new ComplexExpandableListAdapter(rootView.getContext(),
                groups));
        expListView.setAdapter(getAdapter());

        // expandimos los grupos para que se puedan ver sus elementos
        expListView.expandGroup(0, true);
        expListView.expandGroup(1, true);

        //elimina la flecha indicador del grupo
        expListView.setGroupIndicator(null);

        // obtenemos los totales
        Utils.actualizaTotalesFromDB(rootView);

        //Vista para lista vacia
        expListView.setEmptyView(rootView.findViewById(android.R.id.empty));


        return rootView;
    }

    /**
     * Creación de datos para la lista Expandible
     *
     * @param context
     */
    public void createData(Context context) {

        // Rellenamos los productos por comprar
        IProductosDAO prodManager = new ProductosDAO(context);
        // SRN prodManager.open();
        try {
            productos = prodManager.obtenerProductosSelcDeLista(false);

            Grupos group = new Grupos(getResources().getString(R.string.lstheader_notbuy));
            for (Productos producto : productos) {
                group.children.add(producto);
            }
            groups.append(0, group);

            // Creamos los productos comprados
            // SRN prodManager.open();
            productosComp = prodManager.obtenerProductosSelcDeLista(true);

            Grupos groupComp = new Grupos(getResources().getString(R.string.lstheader_buy));
            for (Productos aProductosComp : productosComp) {
                groupComp.children.add(aProductosComp);
            }
            groups.append(1, groupComp);

        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            prodManager.close();
        }
    }

    public ComplexExpandableListAdapter getAdapter() {
        return adapter;
    }

    private void setAdapter(ComplexExpandableListAdapter adapter) {
        this.adapter = adapter;
    }

}
