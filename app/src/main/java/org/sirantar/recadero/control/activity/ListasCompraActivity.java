package org.sirantar.recadero.control.activity;

import androidx.fragment.app.DialogFragment;;
import android.content.Intent;
import android.database.SQLException;
import android.os.Bundle;
import androidx.appcompat.app.ActionBarDrawerToggle;;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;;
import androidx.drawerlayout.widget.DrawerLayout;;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.modelo.dao.ExpensesDAO;
import org.sirantar.recadero.modelo.dao.IExpensesDAO;
import org.sirantar.recadero.modelo.dao.IListasCompraDAO;
import org.sirantar.recadero.modelo.dao.ListasCompraDAO;
import org.sirantar.recadero.modelo.dao.IProductosDAO;
import org.sirantar.recadero.modelo.dao.ProductosDAO;
import org.sirantar.recadero.utils.Utils;
import org.sirantar.recadero.vistas.ListaCompraFragment;
import org.sirantar.recadero.vistas.dialogs.DialogEditElementNumber.DialogEditElementNumberListener;
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow;
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow.DialogEditListaCompraRowListener;
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct;
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct.DialogModifyProductListener;

import java.util.ArrayList;
import java.util.Locale;

public class ListasCompraActivity extends FragmentActivity implements
        DialogEditElementNumberListener, DialogEditListaCompraRowListener,
        DialogModifyProductListener {

    /**
     * FIN DRAWER
     */

    private static final int REQ_CODE_ADD = 0;
    private static final int REQ_CODE_ALM = 1;
    // Variables y objetos
    static ListView lstProd;
    static ArrayList<Productos> productos;
    private ListaCompraFragment fragment;
    /**
     * The {@link android.support.v4.view.PagerAdapter} that will provide
     * fragments for each of the sections. We use a
     * {@link android.support.v4.app.FragmentPagerAdapter} derivative, which
     * will keep every loaded fragment in memory. If this becomes too memory
     * intensive, it may be best to switch to a
     * {@link android.support.v4.app.FragmentStatePagerAdapter}.
     */
    SectionsPagerAdapter mSectionsPagerAdapter;
    /**
     * The {@link ViewPager} that will host the section contents.
     */
    private ViewPager mViewPager;
    /**
     * DRAWER
     */
    private DrawerLayout mDrawerLayout;
    private ActionBarDrawerToggle mDrawerToggle;
    private CharSequence mDrawerTitle;
    private CharSequence mTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listas_compra);

        configurarInicializar();

    }

    /**
     * Recoge los datos de vuelta y vuelve a cargar la página
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        configurarInicializar();

    }

    /**
     * Configura el action bar, adaptador y el ViewPager, tanto al incio como en
     * el retorno a la página.
     */
    private void configurarInicializar() {
        // Configuramos la barra de acciones.
        //final ActionBar actionBar = getActionBar();
        //getActionBar().setNavigationMode(ActionBar.NAVIGATION_MODE_STANDARD);
        //actionBar.setIcon(R.drawable.ic_drawer);

        /** activando menu lateral **/
        //SRN como es el home esto no tiene sentido, no volvemos a home
        //actionBar.setDisplayHomeAsUpEnabled(true);
        //actionBar.setHomeButtonEnabled(true);
        //getActionBar().setDisplayHomeAsUpEnabled(true);
        getActionBar().setHomeButtonEnabled(true);
        getActionBar().setIcon(R.drawable.ic_drawer);

        /*****************************/

        /** implementación del menu lateral */
        mTitle = mDrawerTitle = getTitle();
        mDrawerLayout = (DrawerLayout) findViewById(R.id.menu_lateral);

        mDrawerToggle = new ActionBarDrawerToggle(this, // host Activity
                mDrawerLayout, // DrawerLayout object
                R.drawable.ic_drawer, // nav drawer icon to replace 'Up' caret
                R.string.drawer_open, // "open drawer" description
                R.string.drawer_close // "close drawer" description
        ) {

            // Called when a drawer has settled in a completely closed state.
            public void onDrawerClosed(View view) {
                getActionBar().setTitle(mTitle);
                invalidateOptionsMenu(); //esto parece anular el uso del botón menú
            }

            // Called when a drawer has settled in a completely open state.
            public void onDrawerOpened(View drawerView) {
                getActionBar().setTitle(mDrawerTitle);
                invalidateOptionsMenu(); //esto parece anular el uso del botón menú
            }
        };

        ListView mDrawerList = (ListView) this.findViewById(R.id.left_drawer);

        //TODO añadir menu en res
        String[] mMenuTitles = new String[]{ //"Listas de la compra",
                "Productos", "Tiendas", "Productos New","RecaderoMain"};
        // Set the adapter for the list view
        mDrawerList.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1, mMenuTitles));

        // Set the list's click listener
        // mDrawerList.setOnItemClickListener(new DrawerItemClickListener());*/
        mDrawerList.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position,
                                    long id) {
                // Toast.makeText(this, "Pulsado: " + mPlanetTitles[arg2],
                // Toast.LENGTH_SHORT).show();

				/*if(position == 0){
					Toast.makeText(parent.getContext(), mPlanetTitles[position], Toast.LENGTH_SHORT).show();
				} else*/
                if (position == 0) {
                    //Toast.makeText(parent.getContext(), mPlanetTitles[position], Toast.LENGTH_SHORT).show();
                    // lanzamos la actividad correspondiente al añadir
                     startActivityForResult(new Intent(parent.getContext(),
                            ProductSelectionActivity.class), REQ_CODE_ADD);
                } else if (position == 1) {
                    //Toast.makeText(parent.getContext(), mPlanetTitles[position] + ": aún no implementado", Toast.LENGTH_SHORT).show();
                    // lanzamos la actividad correspondiente a Almacenados
                    startActivityForResult(new Intent(parent.getContext(),
                            TiendasActivity.class), REQ_CODE_ALM);
                } else if (position == 2){
                    startActivityForResult(new Intent(parent.getContext(),
                            ProductActivity.class), REQ_CODE_ADD);
                } else if (position == 3){
                    startActivityForResult(new Intent(parent.getContext(),
                            RecaderoMainActivity.class), REQ_CODE_ADD);
                }

                mDrawerLayout.closeDrawers();
            }

        });

        // Set the drawer toggle as the DrawerListener
        mDrawerLayout.setDrawerListener(mDrawerToggle);
        /** fin implementacion menu lateral */

        // Creamos el adaptador que devolverá un fragmento por cada una
        // de las secciones principales de la aplicación.
        mSectionsPagerAdapter = new SectionsPagerAdapter(
                getSupportFragmentManager());

        // Configuramos el ViewPager con la secciones del adaptador.
        mViewPager = (ViewPager) findViewById(R.id.pager);
        mViewPager.setAdapter(mSectionsPagerAdapter);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        // getMenuInflater().inflate(R.menu.listas_compra, menu);
        // return true;
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.listas_compra, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        // Pass the event to ActionBarDrawerToggle, if it returns
        // true, then it has handled the app icon touch event
        if (mDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }

        switch (item.getItemId()) {
            case R.id.action_add:

                // lanzamos la actividad correspondiente al añadir
                startActivityForResult(new Intent(this,
                        ProductSelectionActivity.class), REQ_CODE_ADD);
                break;
		/*
		 * case R.id.action_settings: Toast.makeText(this,
		 * "Menu settings selected", Toast.LENGTH_SHORT) .show(); break;
		 */

            case R.id.action_archivar:
                // TODO implementar el archivado
                Toast.makeText(this, "Menu archivar selected", Toast.LENGTH_SHORT)
                        .show();
                IExpensesDAO almMng = new ExpensesDAO(this);
                almMng.saveExpenses();

                break;

            case R.id.action_borrar:
                // borrado de los elementos de la lista, en caso de querer limpiarla
                // completa
                //Toast.makeText(this, "Menu borrar selected", Toast.LENGTH_SHORT)
                //		.show();
                IListasCompraDAO lstComMng = new ListasCompraDAO(this);
                //lstComMng.open();
                try {
                    lstComMng.borrarTodosProductosDeLista();
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } finally {
                    lstComMng.close();
                }
                actualizarLista();
                break;

            default:
			/*
			 * Toast.makeText(this, "Menu lateral selected", Toast.LENGTH_SHORT)
			 * .show();
			 */

                break;
        }

        return true;
    }

    /**
     * Muestra dialogo de edición de producto de la lista
     *
     * @param view
     */
    public void editarProductoLista(View view) {
        // Toast.makeText(this, "pulsado", Toast.LENGTH_SHORT).show();

        View viewRoot = view.getRootView();

        TextView txtNombre = (TextView) viewRoot.findViewById(R.id.nombre);
        String nombre = txtNombre.getText().toString();

        int idProducto = -1;

		/*
		 * Iterator<Productos> iter = productos.iterator();
		 * while(iter.hasNext()){ Productos prod = iter.next();
		 * if(nombre.equals(prod.getNombreProducto())){ idProducto =
		 * prod.getId(); } }
		 */
        // txtNombre.getTag().toString();

        DialogEditListaCompraRow dialog = new DialogEditListaCompraRow();
        // dialog.
        Bundle args = new Bundle();
        args.putInt(Productos.ID_PRODUCTO, idProducto);
        dialog.setArguments(args);
        dialog.show(getFragmentManager(), "DialogEditListaCompraRow");
    }

    @Override
    public void onDialogPositiveClick(DialogFragment dialog,
                                      int cantidadProducto, int idProducto) {

        // Actualizo los datos en la base de datos
        IListasCompraDAO lstMng = new ListasCompraDAO(this);
        //lstMng.open();
        int borrados = lstMng
                .annadeProductoALista(idProducto, cantidadProducto);
        lstMng.close();

        actualizarLista();
    }

    @Override
    public void onDialogPositiveClickEdit(DialogFragment dialog,
                                          int idProducto, String nombre, double precio) {
        // Accede a la edición de un elemento de la lista
        // lanzará la opción de edición del producto
        dialog.dismiss();

        DialogModifyProduct dialProMod = new DialogModifyProduct();
        Bundle bun = new Bundle();
        bun.putInt(Productos.ID_PRODUCTO, idProducto);
        bun.putString(Productos.NOMBRE_PRODUCTO, nombre);
        bun.putDouble(Productos.PRECIO_PRODUCTO, precio);
        dialProMod.setArguments(bun);
        dialProMod.show(getFragmentManager(), "DialogModifyProduct");

    }

    @Override
    public void onDialogPositiveClickDelete(DialogFragment dialog,
                                            int idProducto) {
        // Realiza el borrado de un elemento de la lista
        IListasCompraDAO lstMng = new ListasCompraDAO(this);
        //SRN lstMng.open();
        int borrados = lstMng.borrarProductoDeLista(idProducto);
        lstMng.close();

        actualizarLista();
    }

    /**
     * Actualiza los datos de la lista de la compra
     */
    private void actualizarLista() {
        // Actualizo los datos de la lista en el fragmento
        fragment.createData(getApplicationContext());
        fragment.getAdapter().notifyDataSetChanged();

        // y actualizo los totales
        Utils.actualizaTotalesFromDB(fragment.getView());
    }

    @Override
    public void onCreateProduct(DialogFragment dialog, String nombreProducto,
                                double precio) {
        // TODO Auto-generated method stub

    }

    @Override
    public void onEditProduct(DialogFragment dialog, int idProducto,
                              String nombre, double precio) {

        String identificador = String.valueOf(idProducto);

        // Se edita el producto
        IProductosDAO prodMng = new ProductosDAO(this);
        //SRN prodMng.open();
        try {
            int modProduct = prodMng
                    .modificaProducto(identificador, nombre, precio);
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            prodMng.close();
        }

        actualizarLista();
    }

    @Override
    public void onDialogNegativeClick(DialogFragment dialog) {
        // se cierra el dialogo
        dialog.dismiss();
    }

    /**
     * A {@link FragmentPagerAdapter} that returns a fragment corresponding to
     * one of the sections/tabs/pages.
     */
    public class SectionsPagerAdapter extends FragmentPagerAdapter {

        public SectionsPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            // getItem is called to instantiate the fragment for the given page.
            // Return a ProductSelectionFragment (defined as a static inner
            // class
            // below) with the page number as its lone argument.
			/*
			 * SRN comentada la sección dummie Fragment fragment = new
			 * ProductSelectionFragment(); Bundle args = new Bundle();
			 * args.putInt(ProductSelectionFragment.ARG_SECTION_NUMBER, position
			 * + 1); fragment.setArguments(args);
			 */

            // Obtenemos el fragmento a usar
            fragment = new ListaCompraFragment();

            return fragment;
        }

        @Override
        public int getCount() {
            // Mostramos un total de dos paginas
            return 1;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            Locale l = Locale.getDefault();
            switch (position) {
                case 0:
                    return getString(R.string.title_section1).toUpperCase(l);
                case 1:
                    return getString(R.string.title_section2).toUpperCase(l);
				/*
				 * case 2: return
				 * getString(R.string.title_section3).toUpperCase(l);
				 */
            }
            return null;
        }
    }

}
