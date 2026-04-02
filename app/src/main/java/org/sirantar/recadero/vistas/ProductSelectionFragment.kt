package org.sirantar.recadero.vistas

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.vistas.adapters.ListaProductosAdapter

/**
 * Fragmento para la selección de productos.
 */
open class ProductSelectionFragment : Fragment() {
    // Lista completa de productos
    var productos: List<Productos> = emptyList()

    // Adapter
    private var adapter: ListaProductosAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val rootView: View =
            inflater.inflate(
                R.layout.fragment_product_selection,
                container,
                false,
            )

        // Inicializar RecyclerView
        val recyclerView = rootView.findViewById<RecyclerView>(R.id.listaProdSelc)
        adapter = ListaProductosAdapter()
        recyclerView.adapter = adapter

        // Cargar datos
        loadData(rootView.context)

        // Configurar búsqueda
        val campoBusqueda: EditText = rootView.findViewById(R.id.inputSearch)
        campoBusqueda.addTextChangedListener(
            object : TextWatcher {
                override fun onTextChanged(
                    cs: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int,
                ) {
                    filter(cs.toString())
                }

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {}

                override fun afterTextChanged(s: Editable?) {}
            },
        )

        return rootView
    }

    /**
     * Filtra la lista de productos basándose en el texto de búsqueda.
     */
    private fun filter(query: String) {
        val filteredList =
            if (query.isEmpty()) {
                productos
            } else {
                productos.filter { it.nombreProducto?.contains(query, ignoreCase = true) == true }
            }
        adapter?.submitList(filteredList)
    }

    /**
     * Obtención de datos (Simulada por ahora, integrando con Repositorio pronto)
     */
    open fun loadData(context: Context) {
        // TODO: Obtener productos desde el repositorio usando Coroutines/Flow
        // Por ahora, si 'productos' estuviera poblado, lo enviamos al adapter
        adapter?.submitList(productos)
    }

    open fun createData(context: Context) {
        loadData(context)
    }

    fun getAdapter(): ListaProductosAdapter? = adapter

    companion object {
        const val ARG_SECTION_NUMBER: String = "section_number"

        fun newInstance(sectionNumber: Int): ProductSelectionFragment {
            val fragment = ProductSelectionFragment()
            val args = Bundle()
            args.putInt(ARG_SECTION_NUMBER, sectionNumber)
            fragment.arguments = args
            return fragment
        }
    }
}
