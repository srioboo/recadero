/**
 * 
 */
package org.sirantar.recadero.vistas

import android.content.Context
import android.database.SQLException
import android.os.Bundle
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ExpandableListView
import androidx.fragment.app.Fragment
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.bean.Grupos
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.modelo.db.IProductoDAO
import org.sirantar.recadero.modelo.db.ProductoRepository
import org.sirantar.recadero.utils.Utils
import org.sirantar.recadero.vistas.adapters.ComplexExpandableListAdapter

/**
 * Fragmenos correspondiente a la lista de la compra
 * 
 * @author salrio
 */
class ListaCompraFragment : Fragment() {
    // grupos
    var groups: SparseArray<Grupos?> = SparseArray<Grupos?>()

    // adapter
    private var adapter: ComplexExpandableListAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView: View = inflater.inflate(
            R.layout.fragment_listas_compra,
            container, false
        )

        // obtener productos desde base de datos y
        // rellenamos los datos de los grupos
        createData(rootView.getContext())

        // creamos el listadapter complejo y añadimos los grupos y sus productos
        val expListView: ExpandableListView = rootView
            .findViewById<View?>(R.id.listaCompraExp) as ExpandableListView
        setAdapter(
            ComplexExpandableListAdapter(
                rootView.getContext(),
                groups
            )
        )
        expListView.setAdapter(getAdapter())

        // expandimos los grupos para que se puedan ver sus elementos
        expListView.expandGroup(0, true)
        expListView.expandGroup(1, true)

        //elimina la flecha indicador del grupo
        expListView.setGroupIndicator(null)

        // obtenemos los totales
        Utils.actualizaTotalesFromDB(rootView)

        //Vista para lista vacia
        expListView.setEmptyView(rootView.findViewById<View?>(android.R.id.empty))


        return rootView
    }

    /**
     * Creación de datos para la lista Expandible
     * 
     * @param context
     */
    fun createData(context: Context?) {
        // Rellenamos los productos por comprar

        val prodManager: ProductoRepository = ProductoRepository()
        // SRN prodManager.open();
        try {
            // TODO FIX: productos = prodManager.obtenerProductosSelcDeLista(false)

            val group: Grupos = Grupos(getResources().getString(R.string.lstheader_notbuy))
            if (productos != null) {
                for (producto in productos!!) {
                    group.children.add(producto)
                }
            }
            groups.append(0, group)

            // Creamos los productos comprados
            // SRN prodManager.open();
            // TODO FIX: productosComp = prodManager.obtenerProductosSelcDeLista(true)

            val groupComp: Grupos = Grupos(getResources().getString(R.string.lstheader_buy))
            if (productosComp != null) {
                for (aProductosComp in productosComp!!) {
                    groupComp.children.add(aProductosComp)
                }
            }
            groups.append(1, groupComp)
        } catch (e: SQLException) {
            // TODO Auto-generated catch block
            e.printStackTrace()
        } finally {
            // TODO FIX: prodManager.close()
        }
    }

    fun getAdapter(): ComplexExpandableListAdapter? {
        return adapter
    }

    private fun setAdapter(adapter: ComplexExpandableListAdapter?) {
        this.adapter = adapter
    }

    companion object {
        // array de productos camprados y no comprados
        private var productos: ArrayList<Productos?>? = null
        private var productosComp: ArrayList<Productos?>? = null
    }
}
