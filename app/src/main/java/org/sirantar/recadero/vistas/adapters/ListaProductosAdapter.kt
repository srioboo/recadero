package org.sirantar.recadero.vistas.adapters

import android.app.FragmentManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnLongClickListener
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.Filter
import android.widget.ImageView
import android.widget.TextView
import org.sirantar.recadero.R
import org.sirantar.recadero.control.activity.ProductSelectionActivity
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.utils.Utils.textToEuros
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow
import java.util.Locale

/**
 * Adaptador para las listas de productos
 * 
 * @author salrio
 */
class ListaProductosAdapter(// objetos y veriables
    private val context: Context, productos: ArrayList<Productos>
) : ArrayAdapter<Productos?>(
    context, R.layout.productos_rowlayout, productos
) {
    private val productosBackUp: ArrayList<Productos>
    var inflator: LayoutInflater
    private var productos: ArrayList<Productos>?
    private var dialogEdit: DialogEditListaCompraRow? = null

    //control del checkeo de la lista
    //private final boolean[] mCheckedState;
    //SRN anulado ProductViewHolder productosHolder;
    private var manager: FragmentManager? = null

    //Al checkear un elemento
    private val checkedChangeListener
            : CompoundButton.OnCheckedChangeListener =
        object : CompoundButton.OnCheckedChangeListener {
            override fun onCheckedChanged(
                checkedButton: CompoundButton, isChecked: Boolean
            ) {
                //obteniendo por getTag evitamos errores en el check de la lista

                val pro = checkedButton.getTag() as Productos
                pro.isSelected = isChecked
            }
        }

    // constructor
    init {
        this.productos = productos
        this.productosBackUp = productos //listado auxiliar de productos
        //this.mCheckedState = new boolean[productos.size()];
        inflator = context
            .getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var view = convertView

        var productosHolder = ProductViewHolder()

        val prod = getItem(position)

        // verificamos que converView no es null
        if (convertView == null) {
            // Es una nueva vista inflamos el nuevo layout
            //inflator = (LayoutInflater) context
            //		.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflator.inflate(R.layout.productos_rowlayout, null)

            // Rellenamos el layout con los valores correctos
            val name = view
                .findViewById<View?>(R.id.nombreProduct) as TextView
            val price = view
                .findViewById<View?>(R.id.precio_producto) as TextView
            // TODO SRN Comemtado hasta implementación final ImageView imageEdit
            // = (ImageView) view
            // .findViewById(R.id.imageEdit);
            val checkbox = view.findViewById<View?>(R.id.checkProduct) as CheckBox
            checkbox.setChecked(false)
            // cacheamos las vistas
            productosHolder.name = name
            productosHolder.price = price
            // TODO SRN comentado hasta implementación productosHolder.image =
            // imageEdit;
            productosHolder.checkbox = checkbox

            //se ejecuta al pulsar el checkbox
            productosHolder.checkbox!!
                .setOnCheckedChangeListener(checkedChangeListener)

            //Edición de la lista de la compra
            dialogEdit = DialogEditListaCompraRow()
            manager = (context as ProductSelectionActivity).getFragmentManager()


            // lincamos las vistas al view
            view.setTag(productosHolder)
        } else {
            productosHolder = view.getTag() as ProductViewHolder
        }

        if (productos != null) {
            productosHolder.name!!.setText(prod!!.nombreProducto)
            productosHolder.price!!.setText(textToEuros((prod.precio)))

            //esto se realiza asi para evitar errores en los check de las lista
            val producto = prod
            productosHolder.checkbox!!.setTag(producto)
            productosHolder.checkbox!!.setChecked(producto.isSelected)

            //indicamos que el producto se ha seleccionado
            prod.isSelected = producto.isSelected
        }

        //se ejecuta al pulsar prolongadamente, es necesario que esté aquí para obetener
        //correctamente los datos del producto
        view!!.setOnLongClickListener(object : OnLongClickListener {
            override fun onLongClick(v: View?): Boolean {
                val idProducto = prod!!.id
                val cantidad = prod.precio
                val nombre = prod.nombreProducto

                val args = Bundle()
                args.putString(Productos.NOMBRE_PRODUCTO, nombre)
                args.putDouble(Productos.PRECIO_PRODUCTO, cantidad!!.toDouble())
                args.putInt(Productos.ID_PRODUCTO, idProducto)
                dialogEdit!!.setArguments(args)
                // TODO fIX dialogEdit.show(manager, "DialogEditListaCompraRow")

                return false
            }
        })

        return view
    }

    override fun getCount(): Int {
        // el tamaño
        return productos!!.size
    }

    override fun getItem(arg0: Int): Productos? {
        // obtenemos el producto
        return productos!!.get(arg0)
    }

    override fun getItemId(arg0: Int): Long {
        // TODO Auto-generated method stub
        return 0
    }

    /**
     * Esto permite realizar el filtrado de los valores de la lista
     */
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence): FilterResults {
                //metodo auxiliar de filtrado

                val filteredResults = ArrayList<Productos?>()

                //comprobamos que esten en el backup de productos
                for (pro in productosBackUp) {
                    if (pro.nombreProducto!!.lowercase(Locale.getDefault())
                            .contains(constraint.toString())
                    ) {
                        //añadimos a los resultados filtrados
                        filteredResults.add(pro)
                    }
                }

                //devolvemos los valores filtrados
                val results = FilterResults()
                results.values = filteredResults

                return results
            }

            //publicamos los resultados
            override fun publishResults(
                constraint: CharSequence?,
                results: FilterResults
            ) {
                productos = results.values as ArrayList<Productos>?
                this@ListaProductosAdapter.notifyDataSetChanged()
            }
        }
    }

    /**
     * Contenedor de datos de la vista
     * 
     * @author salrio
     */
    private class ProductViewHolder {
        var name: TextView? = null
        var price: TextView? = null
        protected var image: ImageView? = null

        // protected TextView amount;
        var checkbox: CheckBox? = null
    }
}
