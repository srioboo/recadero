package org.sirantar.recadero.control.activity

import androidx.fragment.app.DialogFragment

class ProductActivity : android.app.Activity(), DialogModifyProductListener,
    DialogEditListaCompraRowListener, OnNavigationListener {
    //Objeto con los productos
    var productos: java.util.ArrayList<Productos?>? = null

    //adapter
    private val adapter: ListaProductosAdapter? = null

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_selection)

        // configuramos la action bar para mostrar una lista desplegable.
        val actionBar: ActionBar? = getActionBar()
        actionBar.setDisplayShowTitleEnabled(false)
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_LIST)

        // activamos regreso al home
        actionBar.setDisplayHomeAsUpEnabled(true)

        //obtener las tiendas para mostrarlas en el actionBar
        val ITiendasDAO: ITiendasDAO = TiendasDAO(getBaseContext())
        val tiendas: java.util.ArrayList<Tiendas> = ITiendasDAO.obtenerTiendas()
        val listNombres: kotlin.collections.MutableList<kotlin.String?> =
            java.util.ArrayList<kotlin.String?>()
        for (tienda in tiendas) {
            listNombres.add(tienda.getNombreTienda())
        }
        val nombreTienda = listNombres.toTypedArray<kotlin.String?>()

        // cofiguramos la lista deplegable en la action bar.
        actionBar.setListNavigationCallbacks( // Esecificamos un SpinnerAdapter para rellenar la lista desplegable.
            ArrayAdapter<kotlin.String?>(
                actionBar.getThemedContext(),
                android.R.layout.simple_list_item_1,
                android.R.id.text1,
                nombreTienda
            ),
            this
        )
    }

    public override fun onRestoreInstanceState(savedInstanceState: android.os.Bundle) {
        // Restore the previously serialized current dropdown position.
        if (savedInstanceState.containsKey(ProductActivity.Companion.STATE_SELECTED_NAVIGATION_ITEM)) {
            getActionBar()!!.setSelectedNavigationItem(
                savedInstanceState.getInt(ProductActivity.Companion.STATE_SELECTED_NAVIGATION_ITEM)
            )
        }
    }

    public override fun onSaveInstanceState(outState: android.os.Bundle) {
        // Serialize the current dropdown position.
        outState.putInt(
            ProductActivity.Companion.STATE_SELECTED_NAVIGATION_ITEM,
            getActionBar()!!.getSelectedNavigationIndex()
        )
    }


    override fun onCreateOptionsMenu(menu: android.view.Menu?): kotlin.Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.product_selection, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): kotlin.Boolean {
        when (item.getItemId()) {
            R.id.action_add_new -> {
                // Lanzamos el dialogo de modificación de productos
                val dialog: DialogModifyProduct = DialogModifyProduct()
                dialog.show(getFragmentManager(), "DialogModifyProduct")
            }

            R.id.action_add_to_list -> {}
            android.R.id.home -> {
                setResult(0)
                this.finish()
            }

            else -> {}
        }


        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        /*int id = item.getItemId();
        if (id == R.id.action_settings) {
            return true;
        }*/
        return super.onOptionsItemSelected(item)
    }

    override fun onNavigationItemSelected(position: kotlin.Int, id: kotlin.Long): kotlin.Boolean {
        // When the given dropdown item is selected, show its contents in the
        // container view.
        getFragmentManager().beginTransaction()
            .replace(
                R.id.listaProdSelc,
                org.sirantar.recadero.control.activity.ProductActivity.PlaceholderFragment.Companion.newInstance(
                    position + 1
                )
            )
            .commit()
        return true
    }

    override fun onDialogPositiveClickEdit(
        dialog: DialogFragment?,
        idProducto: kotlin.Int,
        nombre: kotlin.String?,
        precio: kotlin.Double
    ) {
        // TODO
    }

    override fun onDialogPositiveClickDelete(dialog: DialogFragment?, idProducto: kotlin.Int) {
        // TODO
    }

    override fun onCreateProduct(
        dialog: DialogFragment?,
        nombreProducto: kotlin.String?,
        precio: kotlin.Double
    ) {
        // TODO
    }

    override fun onEditProduct(
        dialog: DialogFragment?,
        idProducto: kotlin.Int,
        nombre: kotlin.String?,
        precio: kotlin.Double
    ) {
        // TODO
    }

    /**
     * A placeholder fragment containing a simple view.
     */
    class PlaceholderFragment : android.app.Fragment() {
        override fun onCreateView(
            inflater: LayoutInflater, container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): android.view.View {
            val rootView: android.view.View =
                inflater.inflate(R.layout.fragment_product_selection, container, false)

            //TODO apaño temporal, añado un product seleccion fragment para envitar meter
            // mas metodos de la cuenta
            val fragment: ProductSelectionFragment = ProductSelectionFragment()

            //TODO, aqui rellenamos los datos del fragmento
            //obtenemos los datos de productos
            fragment.createData(rootView.getContext())

            // modificacion de la lista para que tenga checkbox
            val lstProd =
                rootView.findViewById<android.view.View?>(R.id.listaProdSelc) as android.widget.ListView?

            // TODO anadir adaptador creamos el listadapter complejo y añadimos los productos
            /*setAdapter(new ListaProductosAdapter(
                    rootView.getContext(), productos));

            // incluimos el adaptador en nuestra lista
            lstProd.setAdapter(getAdapter());*/

            //
            val campoBusqueda: EditText =
                rootView.findViewById<android.view.View?>(R.id.inputSearch) as EditText

            /**
             * Enabling Search Filter
             */
            campoBusqueda.addTextChangedListener(object : TextWatcher {
                override fun onTextChanged(
                    cs: kotlin.CharSequence?,
                    arg1: kotlin.Int,
                    arg2: kotlin.Int,
                    arg3: kotlin.Int
                ) {
                    // When user changed the Text
                    // TODO SRN corregir   ProductSelectionFragment.this.adapter.getFilter().filter(cs);
                }

                override fun beforeTextChanged(
                    arg0: kotlin.CharSequence?, arg1: kotlin.Int, arg2: kotlin.Int,
                    arg3: kotlin.Int
                ) {
                    // TODO Auto-generated method stub
                }

                override fun afterTextChanged(arg0: Editable?) {
                    // TODO Auto-generated method stub
                }
            })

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
            fun newInstance(sectionNumber: kotlin.Int): org.sirantar.recadero.control.activity.ProductActivity.PlaceholderFragment {
                val fragment =
                    org.sirantar.recadero.control.activity.ProductActivity.PlaceholderFragment()
                val args = android.os.Bundle()
                args.putInt(
                    org.sirantar.recadero.control.activity.ProductActivity.PlaceholderFragment.Companion.ARG_SECTION_NUMBER,
                    sectionNumber
                )
                fragment.setArguments(args)
                return fragment
            }
        }
    }

    companion object {
        /**
         * The serialization (saved instance state) Bundle key representing the
         * current dropdown position.
         */
        private const val STATE_SELECTED_NAVIGATION_ITEM = "selected_navigation_item"
    }
}
