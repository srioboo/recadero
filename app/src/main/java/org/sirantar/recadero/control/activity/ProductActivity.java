package org.sirantar.recadero.control.activity;

import android.app.Activity;
import android.app.ActionBar;
import androidx.fragment.app.DialogFragment;;
import android.app.Fragment;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.modelo.bean.Tiendas;
import org.sirantar.recadero.modelo.dao.ITiendasDAO;
import org.sirantar.recadero.modelo.dao.TiendasDAO;
import org.sirantar.recadero.vistas.ProductSelectionFragment;
import org.sirantar.recadero.vistas.adapters.ListaProductosAdapter;
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow;
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct;

import java.util.ArrayList;
import java.util.List;

public class ProductActivity extends Activity implements
        DialogModifyProduct.DialogModifyProductListener, DialogEditListaCompraRow.DialogEditListaCompraRowListener, ActionBar.OnNavigationListener {

    /**
     * The serialization (saved instance state) Bundle key representing the
     * current dropdown position.
     */
    private static final String STATE_SELECTED_NAVIGATION_ITEM = "selected_navigation_item";

    //Objeto con los productos
    public ArrayList<Productos> productos;
    //adapter
    private ListaProductosAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_selection);

        // configuramos la action bar para mostrar una lista desplegable.
        final ActionBar actionBar = getActionBar();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_LIST);

        // activamos regreso al home
        actionBar.setDisplayHomeAsUpEnabled(true);

        //obtener las tiendas para mostrarlas en el actionBar
        ITiendasDAO ITiendasDAO = new TiendasDAO(getBaseContext());
        ArrayList<Tiendas> tiendas = ITiendasDAO.obtenerTiendas();
        List<String> listNombres = new ArrayList<String>();
        for(Tiendas tienda : tiendas){
            listNombres.add(tienda.getNombreTienda());
        }
        String[] nombreTienda =  listNombres.toArray(new String[listNombres.size()]);

        // cofiguramos la lista deplegable en la action bar.
        actionBar.setListNavigationCallbacks(
                // Esecificamos un SpinnerAdapter para rellenar la lista desplegable.
                new ArrayAdapter<String>(
                        actionBar.getThemedContext(),
                        android.R.layout.simple_list_item_1,
                        android.R.id.text1,
                        nombreTienda),
                this);
    }

    @Override
    public void onRestoreInstanceState(Bundle savedInstanceState) {
        // Restore the previously serialized current dropdown position.
        if (savedInstanceState.containsKey(STATE_SELECTED_NAVIGATION_ITEM)) {
            getActionBar().setSelectedNavigationItem(
                    savedInstanceState.getInt(STATE_SELECTED_NAVIGATION_ITEM));
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        // Serialize the current dropdown position.
        outState.putInt(STATE_SELECTED_NAVIGATION_ITEM,
                getActionBar().getSelectedNavigationIndex());
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.product_selection, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        switch (item.getItemId()) {
            case R.id.action_add_new:
                // Lanzamos el dialogo de modificación de productos
                DialogModifyProduct dialog = new DialogModifyProduct();
                dialog.show(getFragmentManager(), "DialogModifyProduct");

                break;
            case R.id.action_add_to_list:
                // Se añade un producto a la lista
                //TODO añadir metodo addProductToList(this.getCurrentFocus());
                break;

            case android.R.id.home: //cuando se pulsa el home se vuelve al anterior
                setResult(0);
                this.finish();
                break;

            default:
                break;
        }



        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        /*int id = item.getItemId();
        if (id == R.id.action_settings) {
            return true;
        }*/
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(int position, long id) {
        // When the given dropdown item is selected, show its contents in the
        // container view.
        getFragmentManager().beginTransaction()
                .replace(R.id.listaProdSelc, PlaceholderFragment.newInstance(position + 1))
                .commit();
        return true;
    }

    @Override
    public void onDialogPositiveClickEdit(DialogFragment dialog, int idProducto, String nombre, double precio) {
        // TODO
    }

    @Override
    public void onDialogPositiveClickDelete(DialogFragment dialog, int idProducto) {
        // TODO
    }

    @Override
    public void onCreateProduct(DialogFragment dialog, String nombreProducto, double precio) {
        // TODO
    }

    @Override
    public void onEditProduct(DialogFragment dialog, int idProducto, String nombre, double precio) {
        // TODO
    }

    /**
     * A placeholder fragment containing a simple view.
     */
    public static class PlaceholderFragment extends Fragment {
        /**
         * The fragment argument representing the section number for this
         * fragment.
         */
        private static final String ARG_SECTION_NUMBER = "section_number";

        /**
         * Returns a new instance of this fragment for the given section
         * number.
         */
        public static PlaceholderFragment newInstance(int sectionNumber) {
            PlaceholderFragment fragment = new PlaceholderFragment();
            Bundle args = new Bundle();
            args.putInt(ARG_SECTION_NUMBER, sectionNumber);
            fragment.setArguments(args);
            return fragment;
        }

        public PlaceholderFragment() {
        }

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                Bundle savedInstanceState) {
            View rootView = inflater.inflate(R.layout.fragment_product_selection, container, false);

            //TODO apaño temporal, añado un product seleccion fragment para envitar meter
            // mas metodos de la cuenta
            ProductSelectionFragment fragment = new ProductSelectionFragment();

            //TODO, aqui rellenamos los datos del fragmento
            //obtenemos los datos de productos
            fragment.createData(rootView.getContext());

            // modificacion de la lista para que tenga checkbox
            ListView lstProd = (ListView) rootView.findViewById(R.id.listaProdSelc);

            // TODO anadir adaptador creamos el listadapter complejo y añadimos los productos
            /*setAdapter(new ListaProductosAdapter(
                    rootView.getContext(), productos));

            // incluimos el adaptador en nuestra lista
            lstProd.setAdapter(getAdapter());*/

            //
            EditText campoBusqueda = (EditText) rootView.findViewById(R.id.inputSearch);

            /**
             * Enabling Search Filter
             * */
            campoBusqueda.addTextChangedListener(new TextWatcher() {

                @Override
                public void onTextChanged(CharSequence cs, int arg1, int arg2, int arg3) {
                    // When user changed the Text
                 // TODO SRN corregir   ProductSelectionFragment.this.adapter.getFilter().filter(cs);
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
    }

}
