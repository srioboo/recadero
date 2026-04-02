package org.sirantar.recadero.control.activity

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.vistas.ProductSelectionFragment
import org.sirantar.recadero.vistas.adapters.ListaProductosAdapter
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct

/**
 * Actividad moderna para la gestión de productos usando AndroidX
 */
class ProductActivity :
    AppCompatActivity(),
    DialogModifyProduct.DialogModifyProductListener,
    DialogEditListaCompraRow.DialogEditListaCompraRowListener {
    var productos: ArrayList<Productos?>? = null
    private val adapter: ListaProductosAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_selection)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowTitleEnabled(true)
            title = getString(R.string.title_add_product)
        }

        // Configuración de Fragmentos y ViewPager si es necesario
        // En una versión moderna, usaríamos ViewPager2
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.product_selection, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            R.id.action_add_new -> {
                val dialog = DialogModifyProduct()
                dialog.show(supportFragmentManager, "DialogModifyProduct")
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }

    override fun onDialogPositiveClickEdit(
        dialog: DialogFragment?,
        idProducto: Int,
        nombre: String?,
        precio: Double,
    ) {
        // Implementación pendiente
    }

    override fun onDialogPositiveClickDelete(
        dialog: DialogFragment?,
        idProducto: Int,
    ) {
        // Implementación pendiente
    }

    override fun onCreateProduct(
        dialog: DialogFragment?,
        nombreProducto: String?,
        precio: Double,
    ) {
        // Implementación pendiente
    }

    override fun onEditProduct(
        dialog: DialogFragment?,
        idProducto: Int,
        nombre: String?,
        precio: Double,
    ) {
        // Implementación pendiente
    }

    class PlaceholderFragment : Fragment() {
        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?,
        ): View? {
            val rootView = inflater.inflate(R.layout.fragment_product_selection, container, false)
            val fragment = ProductSelectionFragment()
            fragment.loadData(requireContext()) // Cargar datos desde el repositorio

            val campoBusqueda = rootView.findViewById<EditText>(R.id.inputSearch)
            campoBusqueda.addTextChangedListener(
                object : TextWatcher {
                    override fun onTextChanged(
                        cs: CharSequence?,
                        arg1: Int,
                        arg2: Int,
                        arg3: Int,
                    ) {
                        // Implementar filtro
                    }

                    override fun beforeTextChanged(
                        arg0: CharSequence?,
                        arg1: Int,
                        arg2: Int,
                        arg3: Int,
                    ) {}

                    override fun afterTextChanged(arg0: Editable?) {}
                },
            )

            return rootView
        }

        companion object {
            private const val ARG_SECTION_NUMBER = "section_number"

            fun newInstance(sectionNumber: Int): PlaceholderFragment {
                val fragment = PlaceholderFragment()
                val args = Bundle()
                args.putInt(ARG_SECTION_NUMBER, sectionNumber)
                fragment.arguments = args
                return fragment
            }
        }
    }
}
