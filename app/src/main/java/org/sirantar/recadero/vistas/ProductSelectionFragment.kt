package org.sirantar.recadero.vistas

import android.content.Context
import android.database.SQLException
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ListView
import androidx.fragment.app.Fragment
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.vistas.adapters.ListaProductosAdapter
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.db.ProductoRepository


/**
 * A dummy fragment representing a section of the app, but that simply
 * displays dummy text.
 */
open class ProductSelectionFragment  //public int pos;
    : Fragment() {
    //Objeto con los productos
    var productos: ArrayList<Productos?>? = null

    //adapter
    private var adapter: ListaProductosAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView: View = inflater.inflate(
            R.layout.fragment_product_selection, container, false
        )

        //obtenemos los datos de productos
        createData(rootView.getContext())

        // modificacion de la lista para que tenga checkbox
        val lstProd = rootView.findViewById<View?>(R.id.listaProdSelc) as ListView

        // creamos el listadapter complejo y añadimos los productos
        setAdapter(
            ListaProductosAdapter(
                rootView.getContext(), productos as ArrayList<Productos>
            )
        )

        // incluimos el adaptador en nuestra lista
        lstProd.setAdapter(getAdapter())

        //
        val campoBusqueda: EditText = rootView.findViewById<View?>(R.id.inputSearch) as EditText

        /**
         * Enabling Search Filter
         */
        campoBusqueda.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(cs: CharSequence?, arg1: Int, arg2: Int, arg3: Int) {
                // When user changed the Text
                adapter?.getFilter()?.filter(cs)
            }

            override fun beforeTextChanged(
                arg0: CharSequence?, arg1: Int, arg2: Int,
                arg3: Int
            ) {
                // TODO Auto-generated method stub
            }

            override fun afterTextChanged(arg0: Editable?) {
                // TODO Auto-generated method stub
            }
        })

        return rootView
    }

    /**
     * Obtención datos de la base de datos
     * 
     * @param context
     */
    open fun createData(context: Context?) {
        // obtener productos desde base de datos

        val prodManager: ProductoRepository = ProductoRepository()

        //SRN prodManager.open();
        try {
            if (productos != null) {
                productos!!.clear()
                // TODO FIX: val newProductos: ArrayList<Productos?> = prodManager
                //    .obtenerProductosOrdenados(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD)
                // productos!!.addAll(newProductos)
            } else {
                // TODO FIX: productos = prodManager
                //    .obtenerProductosOrdenados(RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD)
            }
        } catch (e: SQLException) {
            // TODO Auto-generated catch block
            e.printStackTrace()
        } finally {
            // TODO FIX prodManager.close()
        }
    }

    fun getAdapter(): ListaProductosAdapter? {
        return adapter
    }

    fun setAdapter(adapter: ListaProductosAdapter) {
        this.adapter = adapter
    }

    companion object {
        /**
         * The fragment argument representing the section number for this
         * fragment.
         */
        const val ARG_SECTION_NUMBER: String = "section_number"
        fun newInstance(sectionNumber: Int): ProductSelectionFragment {
            val fragment = ProductSelectionFragment()
            val args = Bundle()
            args.putInt(ARG_SECTION_NUMBER, sectionNumber)
            fragment.setArguments(args)
            return fragment
        }
    }
}
