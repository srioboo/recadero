package org.sirantar.recadero.control.activity

import android.R
import android.app.Fragment
import android.content.Intent
import android.database.SQLException
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import java.util.Locale

/**
 * Actividad que muestra los productos y los añade a la lista de la compra
 * 
 * @author salrio
 */
class ProductSelectionActivity : FragmentActivity(), DialogModifyProductListener,
    DialogEditListaCompraRowListener, OnNavigationListener {
    var fragment: ProductSelectionFragment? = null

    /**
     * The [android.support.v4.view.PagerAdapter] that will provide
     * fragments for each of the sections. We use a
     * [android.support.v4.app.FragmentPagerAdapter] derivative, which
     * will keep every loaded fragment in memory. If this becomes too memory
     * intensive, it may be best to switch to a
     * [android.support.v4.app.FragmentStatePagerAdapter].
     */
    var mSectionsPagerAdapter: SectionsPagerAdapter? = null

    /**
     * The [ViewPager] that will host the section contents.
     */
    var mViewPager: ViewPager? = null

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_selection)

        //paso el modo de navegación a tabs
        //getActionBar().setNavigationMode(ActionBar.NAVIGATION_MODE_TABS);

        //activo regreso a home en el action bar
        val actionBar: ActionBar = getActionBar()
        actionBar.setDisplayHomeAsUpEnabled(true)
        actionBar.setDisplayShowTitleEnabled(false)
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_LIST)

        // Crea el adaptador que devuelve el fragmento por cada una de las
        // secciones
        // principales de la aplicacion.
        mSectionsPagerAdapter = ProductSelectionActivity.SectionsPagerAdapter(
            getSupportFragmentManager()
        )

        // onfigura el ViewPager con el sections adapter.
        mViewPager = findViewById(R.id.pager) as ViewPager
        mViewPager.setAdapter(mSectionsPagerAdapter)


        //obtener las tiendas para mostrarlas en el actionBar
        val ITiendasDAO: ITiendasDAO = TiendasDAO(this)

        val tiendas: ArrayList<Tiendas> = ITiendasDAO.obtenerTiendas()

        val listNombres: MutableList<String?> = ArrayList<String?>()
        for (tienda in tiendas) {
            listNombres.add(tienda.getNombreTienda())
        }
        val nombreTienda = listNombres.toTypedArray<String?>()

        // Set up the dropdown list navigation in the action bar.
        actionBar.setListNavigationCallbacks( // Specify a SpinnerAdapter to populate the dropdown list.
            ArrayAdapter<String?>(
                actionBar.getThemedContext(),
                R.layout.simple_list_item_1,
                R.id.text1,
                nombreTienda
            ),
            this
        )

        // cambiando el nombre de la actividad
        this.setTitle(R.string.title_add_product)
    }

    /**
     * Recoge los datos de vuelta y vuelve a cargar la página
     */
    protected override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        // Crea el adaptador que devuelve el fragmento por cada una de las
        // secciones
        // principales de la aplicacion.

        mSectionsPagerAdapter = ProductSelectionActivity.SectionsPagerAdapter(
            getSupportFragmentManager()
        )

        // Configura el ViewPager con el sections adapter.
        mViewPager = findViewById(R.id.pager) as ViewPager
        mViewPager.setAdapter(mSectionsPagerAdapter)

        // cambiando el nombre de la actividad
        this.setTitle(R.string.title_add_product)
    }

    public override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.product_selection, menu)
        return true
    }

    /**
     * Acción que se ejecuta al puser el botón añadir
     * 
     * @param view
     */
    fun addProductToList(view: View) {
        // variables

        var contador = 0

        // obtenemos el manager de la lista
        val lstCompMng: IListasCompraDAO = ListasCompraDAO(
            view.getContext()
        )

        // abrimos base de datos
        //SRN lstCompMng.open();

        // iteramos sobre los productos del fragmento
        val iterPro: MutableIterator<Productos> = fragment.productos.iterator()
        while (iterPro.hasNext()) {
            val producto: Productos = iterPro.next()

            if (producto.isSelected()) {
                // TODO verificar si existe el elemento
                val cantidad: Int = lstCompMng.cantidadProductoEnLista(producto)

                if (cantidad <= 0) { // si no hay producto
                    // addedProduct.add(producto);//añadimos al array para
                    // guardarlo
                    val insertados: Int = lstCompMng.guardaProductoEnLista(producto)
                } else { // si hay productos lo incrementamos en uno
                    val aumentado: Int = lstCompMng.annadeProductoALista(
                        producto,
                        cantidad + 1
                    )
                }
                contador++
            }
        }

        // cerramos la base de datos
        lstCompMng.close()

        if (contador == 0) {
            Toast.makeText(
                getApplicationContext(),
                "Debe seleccionar uno o varios productos de la lista",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            // Volvermos al anterior activity
            // Intent result = new Intent();

            setResult(0)
            // setResult(2, result );
            this.finish()
        }
    }

    /**
     * Barra superior botones para añadir, settings, etc
     */
    public override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.getItemId()) {
            R.id.action_add_new -> {
                // lanzamos la actividad correspondiente
                // SRN TODO modifado para lanzar un dialog
                // startActivityForResult(new Intent(this,
                // AddProductActivity.class), CREATE_PRODUCT);
                val dialog: DialogModifyProduct = DialogModifyProduct()
                dialog.show(getFragmentManager(), "DialogModifyProduct")
            }

            R.id.action_add_to_list ->                 // Toast.makeText(this, "Menu item 2 selected", Toast.LENGTH_SHORT)
                // .show();
                addProductToList(this.getCurrentFocus())

            R.id.home -> {
                setResult(0)
                this.finish()
            }

            else -> {}
        }

        return true
    }

    override fun onCreateProduct(
        dialog: DialogFragment?, nombreProducto: String?,
        precio: Double
    ) {
        // Codigo de creación del producto

        val proMng: IProductosDAO = ProductosDAO(getApplicationContext())
        //SRN proMng.open();
        try {
            proMng.guardarProductos(nombreProducto, precio)
        } catch (e: SQLException) {
            // TODO Auto-generated catch block
            e.printStackTrace()
        } finally {
            proMng.close()
        }
        //actualizamos la lista
        actualizarLista()
    }

    override fun onEditProduct(
        dialog: DialogFragment?, idProducto: Int,
        nombre: String?, precio: Double
    ) {
        val identificador = idProducto.toString()

        // Se edita el producto
        val prodMng: IProductosDAO = ProductosDAO(this)

        //SRN prodMng.open();
        try {
            val modProduct: Int = prodMng.modificaProducto(
                identificador, nombre,
                precio
            )
        } catch (e: SQLException) {
            // TODO: handle exception
        } finally {
            prodMng.close()
        }


        actualizarLista()
    }

    override fun onDialogPositiveClickEdit(
        dialog: DialogFragment,
        idProducto: Int, nombre: String?, precio: Double
    ) {
        // Accede a la edición de un elemento de la lista
        // lanzará la opción de edición del producto

        dialog.dismiss()

        val dialProMod: DialogModifyProduct = DialogModifyProduct()
        val bun = Bundle()
        bun.putInt(Productos.ID_PRODUCTO, idProducto)
        bun.putString(Productos.NOMBRE_PRODUCTO, nombre)
        bun.putDouble(Productos.PRECIO_PRODUCTO, precio)
        dialProMod.setArguments(bun)
        dialProMod.show(getFragmentManager(), "DialogModifyProduct")
    }

    override fun onDialogPositiveClickDelete(
        dialog: DialogFragment?,
        idProducto: Int
    ) {
        // Realiza el borrado de un elemento de la lista
        val proMng: IProductosDAO = ProductosDAO(this)
        try {
            //SRN proMng.open();
            val borrados: Int = proMng.borrarProducto(idProducto)
        } catch (e: SQLException) {
            // TODO: handle exception
        } finally {
            proMng.close()
        }

        // actualizo la lista
        actualizarLista()
    }

    /**
     * Actualiza los datos de la lista de la compra
     */
    private fun actualizarLista() {
        // Actualizo los datos de la lista en el fragmento
        fragment.createData(getApplicationContext())
        fragment.getAdapter().notifyDataSetChanged()
    }

    override fun onNavigationItemSelected(itemPosition: Int, itemId: Long): Boolean {
        // When the given dropdown item is selected, show its contents in the
        // container view.
        /* getFragmentManager().beginTransaction()
                .replace(R.id.LinearLayout1, DummySectionFragment.newInstance(itemPosition + 1))
                .commit();*/
        return true
    }

    /**
     * A placeholder fragment containing a simple view.
     */
    class DummySectionFragment : Fragment() {
        override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View? {
            val rootView: View? =
                inflater.inflate(R.layout.fragment_product_selection, container, false)
            return rootView
        }

        companion object {
            /**
             * The fragment argument representing the section number for this
             * fragment.
             */
            private const val ARG_SECTION_NUMBER = "section_number"

            /**
             * Returns a new instance of this fragment for the given section
             * number.
             */
            fun newInstance(sectionNumber: Int): DummySectionFragment {
                val fragment = DummySectionFragment()
                val args = Bundle()
                args.putInt(ARG_SECTION_NUMBER, sectionNumber)
                fragment.setArguments(args)
                return fragment
            }
        }
    }

    /**
     * A [FragmentPagerAdapter] that returns a fragment corresponding to
     * one of the sections/tabs/pages.
     */
    inner class SectionsPagerAdapter(fm: FragmentManager?) : FragmentPagerAdapter(fm) {
        public override fun getItem(position: Int): Fragment {
            // getItem is called to instantiate the fragment for the given page.
            // Return a ProductSelectionFragment (defined as a static
            // inner class
            // below) with the page number as its lone argument.
            // Fragment
            fragment = ProductSelectionFragment()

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
            return fragment
        }

        val count: Int
            get() =// Show 3 total pages.
            // TODO detectar numero de secciones de la base de datos y mostrar
            // aqui
                // de momento solo se mostrará una
                1

        public override fun getPageTitle(position: Int): CharSequence? {
            val l = Locale.getDefault()
            when (position) {
                0 -> return "Productos".uppercase(l)

            }
            return null
        }
    }

    companion object {
        private const val CREATE_PRODUCT = 0

        // obtener lista del fragmento
        var lstProd: ListView? = null
        var productos: ArrayList<Productos?>? = null

        var totalCalculado: TextView? = null
        var totalComprado: TextView? = null
    }
}
