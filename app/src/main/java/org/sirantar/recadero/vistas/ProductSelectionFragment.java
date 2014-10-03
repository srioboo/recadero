package org.sirantar.recadero.vistas;

import android.content.Context;
import android.database.SQLException;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.RecaderoContract;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.modelo.dao.IProductosDAO;
import org.sirantar.recadero.modelo.dao.ProductosDAO;
import org.sirantar.recadero.vistas.adapters.ListaProductosAdapter;

import java.util.ArrayList;

/**
 * A dummy fragment representing a section of the app, but that simply
 * displays dummy text.
 */
public class ProductSelectionFragment extends Fragment {

    /**
     * The fragment argument representing the section number for this
     * fragment.
     */
    public static final String ARG_SECTION_NUMBER = "section_number";
    //Objeto con los productos
    public ArrayList<Productos> productos;
    //adapter
    private ListaProductosAdapter adapter;

    public static ProductSelectionFragment newInstance(int sectionNumber){
        ProductSelectionFragment fragment = new ProductSelectionFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SECTION_NUMBER, sectionNumber);
        fragment.setArguments(args);
        return fragment;
    }

    //public int pos;
    public ProductSelectionFragment() {
        /**SRN*/
        /*Bundle bundle = this.getArguments();
		if(bundle != null){
			pos = bundle.getInt(ProductSelectionFragment.ARG_SECTION_NUMBER);
		} else {
			pos = 0;
		}*/
        /*****/
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(
                R.layout.fragment_product_selection, container, false);

        //obtenemos los datos de productos
        createData(rootView.getContext());

        // modificacion de la lista para que tenga checkbox
        ListView lstProd = (ListView) rootView.findViewById(R.id.listaProdSelc);

        // creamos el listadapter complejo y añadimos los productos
        setAdapter(new ListaProductosAdapter(
                rootView.getContext(), productos));

        // incluimos el adaptador en nuestra lista
        lstProd.setAdapter(getAdapter());

        //
        EditText campoBusqueda = (EditText) rootView.findViewById(R.id.inputSearch);

        /**
         * Enabling Search Filter
         * */
        campoBusqueda.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence cs, int arg1, int arg2, int arg3) {
                // When user changed the Text
                ProductSelectionFragment.this.adapter.getFilter().filter(cs);
            }

            @Override
            public void beforeTextChanged(CharSequence arg0, int arg1, int arg2,
                                          int arg3) {
                // TODO Auto-generated method stub

            }

            @Override
            public void afterTextChanged(Editable arg0) {
                // TODO Auto-generated method stub
            }
        });

        return rootView;
    }

    /**
     * Obtención datos de la base de datos
     *
     * @param context
     */
    public void createData(Context context) {

        // obtener productos desde base de datos
        IProductosDAO prodManager = new ProductosDAO(
                context);
        //SRN prodManager.open();

        try {
            if (productos != null) {
                productos.clear();
                ArrayList<Productos> newProductos = prodManager
                        .obtenerProductosOrdenados(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD);
                productos.addAll(newProductos);
            } else {

                productos = prodManager
                        .obtenerProductosOrdenados(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD);
            }
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            prodManager.close();
        }
    }

    public ListaProductosAdapter getAdapter() {
        return adapter;
    }

    public void setAdapter(ListaProductosAdapter adapter) {
        this.adapter = adapter;
    }

}