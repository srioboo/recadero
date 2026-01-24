package org.sirantar.recadero.control.activity;

import android.app.ActionBar;
import androidx.fragment.app.DialogFragment;;
import android.content.Intent;
import android.database.SQLException;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.bean.Productos;
import org.sirantar.recadero.modelo.bean.Tiendas;
import org.sirantar.recadero.modelo.dao.IListasCompraDAO;
import org.sirantar.recadero.modelo.dao.ITiendasDAO;
import org.sirantar.recadero.modelo.dao.ListasCompraDAO;
import org.sirantar.recadero.modelo.dao.IProductosDAO;
import org.sirantar.recadero.modelo.dao.ProductosDAO;
import org.sirantar.recadero.modelo.dao.TiendasDAO;
import org.sirantar.recadero.vistas.ProductSelectionFragment;
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow.DialogEditListaCompraRowListener;
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct;
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct.DialogModifyProductListener;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Actividad que muestra los productos y los añade a la lista de la compra
 *
 * @author salrio
 */
public class ProductSelectionActivity extends FragmentActivity implements
        DialogModifyProductListener, DialogEditListaCompraRowListener, ActionBar.OnNavigationListener {

    private static final int CREATE_PRODUCT = 0;

    // obtener lista del fragmento
    static ListView lstProd;
    static ArrayList<Productos> productos;

    static TextView totalCalculado;
    static TextView totalComprado;

    ProductSelectionFragment fragment;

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
    ViewPager mViewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_selection);

        //paso el modo de navegación a tabs
        //getActionBar().setNavigationMode(ActionBar.NAVIGATION_MODE_TABS);

        //activo regreso a home en el action bar
        final ActionBar actionBar = getActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_LIST);

        // Crea el adaptador que devuelve el fragmento por cada una de las
        // secciones
        // principales de la aplicacion.
        mSectionsPagerAdapter = new SectionsPagerAdapter(
                getSupportFragmentManager());

        // onfigura el ViewPager con el sections adapter.
        mViewPager = (ViewPager) findViewById(R.id.pager);
        mViewPager.setAdapter(mSectionsPagerAdapter);


        //obtener las tiendas para mostrarlas en el actionBar
        ITiendasDAO ITiendasDAO = new TiendasDAO(this);

        ArrayList<Tiendas> tiendas = ITiendasDAO.obtenerTiendas();

        List<String> listNombres = new ArrayList<String>();
        for(Tiendas tienda : tiendas){
             listNombres.add(tienda.getNombreTienda());
        }
        String[] nombreTienda =  listNombres.toArray(new String[listNombres.size()]);

        // Set up the dropdown list navigation in the action bar.
        actionBar.setListNavigationCallbacks(
                // Specify a SpinnerAdapter to populate the dropdown list.
                new ArrayAdapter<String>(
                        actionBar.getThemedContext(),
                        android.R.layout.simple_list_item_1,
                        android.R.id.text1,
                        nombreTienda
                        ),
                this);

        // cambiando el nombre de la actividad
        this.setTitle(R.string.title_add_product);
    }

    /**
     * Recoge los datos de vuelta y vuelve a cargar la página
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        // Crea el adaptador que devuelve el fragmento por cada una de las
        // secciones
        // principales de la aplicacion.
        mSectionsPagerAdapter = new SectionsPagerAdapter(
                getSupportFragmentManager());

        // Configura el ViewPager con el sections adapter.
        mViewPager = (ViewPager) findViewById(R.id.pager);
        mViewPager.setAdapter(mSectionsPagerAdapter);

        // cambiando el nombre de la actividad
        this.setTitle(R.string.title_add_product);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.product_selection, menu);
        return true;
    }

    /**
     * Acción que se ejecuta al puser el botón añadir
     *
     * @param view
     */
    public void addProductToList(View view) {

        // variables
        int contador = 0;

        // obtenemos el manager de la lista
        IListasCompraDAO lstCompMng = new ListasCompraDAO(
                view.getContext());

        // abrimos base de datos
        //SRN lstCompMng.open();

        // iteramos sobre los productos del fragmento
        Iterator<Productos> iterPro = fragment.productos.iterator();
        while (iterPro.hasNext()) {
            Productos producto = iterPro.next();

            if (producto.isSelected()) {
                // TODO verificar si existe el elemento
                int cantidad = lstCompMng.cantidadProductoEnLista(producto);

                if (cantidad <= 0) {// si no hay producto
                    // addedProduct.add(producto);//añadimos al array para
                    // guardarlo
                    int insertados = lstCompMng.guardaProductoEnLista(producto);
                } else {// si hay productos lo incrementamos en uno
                    int aumentado = lstCompMng.annadeProductoALista(producto,
                            cantidad + 1);
                }
                contador++;
            }
        }

        // cerramos la base de datos
        lstCompMng.close();

        if (contador == 0) {
            Toast.makeText(getApplicationContext(),
                    "Debe seleccionar uno o varios productos de la lista",
                    Toast.LENGTH_SHORT).show();
        } else {

            // Volvermos al anterior activity
            // Intent result = new Intent();
            setResult(0);
            // setResult(2, result );
            this.finish();
        }
    }

    /**
     * Barra superior botones para añadir, settings, etc
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_add_new:

                // lanzamos la actividad correspondiente
                // SRN TODO modifado para lanzar un dialog
                // startActivityForResult(new Intent(this,
                // AddProductActivity.class), CREATE_PRODUCT);
                DialogModifyProduct dialog = new DialogModifyProduct();
                dialog.show(getFragmentManager(), "DialogModifyProduct");

                break;
            case R.id.action_add_to_list:
                // Toast.makeText(this, "Menu item 2 selected", Toast.LENGTH_SHORT)
                // .show();
                addProductToList(this.getCurrentFocus());
                break;

            case android.R.id.home: //cuando se pulsa el home se vuelve al anterior
                setResult(0);
                this.finish();
                break;

            default:
                break;
        }

        return true;
    }

    @Override
    public void onCreateProduct(DialogFragment dialog, String nombreProducto,
                                double precio) {

        // Codigo de creación del producto
        IProductosDAO proMng = new ProductosDAO(getApplicationContext());
        //SRN proMng.open();
        try {
            proMng.guardarProductos(nombreProducto, precio);
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            proMng.close();
        }
        //actualizamos la lista
        actualizarLista();
    }

    @Override
    public void onEditProduct(DialogFragment dialog, int idProducto,
                              String nombre, double precio) {
        String identificador = String.valueOf(idProducto);

        // Se edita el producto
        IProductosDAO prodMng = new ProductosDAO(this);
        //SRN prodMng.open();

        try {
            int modProduct = prodMng.modificaProducto(identificador, nombre,
                    precio);
        } catch (SQLException e) {
            // TODO: handle exception
        } finally {
            prodMng.close();
        }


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
        IProductosDAO proMng = new ProductosDAO(this);
        try {
            //SRN proMng.open();
            int borrados = proMng.borrarProducto(idProducto);
        } catch (SQLException e) {
            // TODO: handle exception
        } finally {
            proMng.close();
        }

        // actualizo la lista
        actualizarLista();

    }

    /**
     * Actualiza los datos de la lista de la compra
     */
    private void actualizarLista() {
        // Actualizo los datos de la lista en el fragmento
        fragment.createData(getApplicationContext());
        fragment.getAdapter().notifyDataSetChanged();
    }

    @Override
    public boolean onNavigationItemSelected(int itemPosition, long itemId) {
        // When the given dropdown item is selected, show its contents in the
        // container view.
       /* getFragmentManager().beginTransaction()
                .replace(R.id.LinearLayout1, DummySectionFragment.newInstance(itemPosition + 1))
                .commit();*/
        return true;
    }

    /**
     * A placeholder fragment containing a simple view.
     */
    public static class DummySectionFragment extends android.app.Fragment {
        /**
         * The fragment argument representing the section number for this
         * fragment.
         */
        private static final String ARG_SECTION_NUMBER = "section_number";

        /**
         * Returns a new instance of this fragment for the given section
         * number.
         */
        public static DummySectionFragment newInstance(int sectionNumber) {
            DummySectionFragment fragment = new DummySectionFragment();
            Bundle args = new Bundle();
            args.putInt(ARG_SECTION_NUMBER, sectionNumber);
            fragment.setArguments(args);
            return fragment;
        }

        public DummySectionFragment() {
        }

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {
            View rootView = inflater.inflate(R.layout.fragment_product_selection, container, false);
            return rootView;
        }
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
            // Return a ProductSelectionFragment (defined as a static
            // inner class
            // below) with the page number as its lone argument.
            // Fragment
            fragment = new ProductSelectionFragment();

			/* SRN test, esto permitira cambiar el modo de la seccion
			switch (position) {
				case 0:
					return new ProductSelectionFragment();
					//break;
				case 1:
					return new ProductSelectionComplexFragment();

				case 2:
					return new ListaCompraFragment();
					//break;

				default:
					break;
			}*/

			/*Bundle args = new Bundle();
			  args.putInt(ProductSelectionFragment.ARG_SECTION_NUMBER, position
			  + 1);
			  fragment.setArguments(args);
			 */
            return fragment;
        }

        @Override
        public int getCount() {
            // Show 3 total pages.
            // TODO detectar numero de secciones de la base de datos y mostrar
            // aqui
            // de momento solo se mostrará una
            return 1;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            Locale l = Locale.getDefault();
            switch (position) {
                case 0:
                    return "Productos".toUpperCase(l);
			/*case 1:
				return getString(R.string.title_section2).toUpperCase(l);

		    case 2:
		    	return getString(R.string.title_section3).toUpperCase(l);*/

            }
            return null;
        }
    }

}
