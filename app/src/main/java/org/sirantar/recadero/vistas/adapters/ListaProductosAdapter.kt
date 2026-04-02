package org.sirantar.recadero.vistas.adapters

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.utils.Utils.textToEuros
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow

class ListaProductosAdapter : ListAdapter<Productos, ListaProductosAdapter.ProductViewHolder>(ProductoDiffCallback) {
    // El ViewHolder ahora es una clase interna que hereda de RecyclerView.ViewHolder
    inner class ProductViewHolder(
        view: View,
    ) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.nombreProduct)
        val price: TextView = view.findViewById(R.id.precio_producto)
        val checkbox: CheckBox = view.findViewById(R.id.checkProduct)

        fun bind(prod: Productos) {
            name.text = prod.nombreProducto
            price.text = textToEuros(prod.precio)

            // Evitamos el bug de reciclaje quitando el listener antes de cambiar el estado
            checkbox.setOnCheckedChangeListener(null)
            checkbox.isChecked = prod.isSelected

            checkbox.setOnCheckedChangeListener { _, isChecked ->
                prod.isSelected = isChecked
            }

            // Evento de pulsación larga para editar
            itemView.setOnLongClickListener {
                val activity = itemView.context as? FragmentActivity
                activity?.let {
                    val dialogEdit = DialogEditListaCompraRow()
                    val args =
                        Bundle().apply {
                            putString(Productos.NOMBRE_PRODUCTO, prod.nombreProducto)
                            putDouble(Productos.PRECIO_PRODUCTO, prod.precio?.toDouble() ?: 0.0)
                            putInt(Productos.ID_PRODUCTO, prod.id)
                        }
                    dialogEdit.arguments = args
                    dialogEdit.show(it.supportFragmentManager, "DialogEditListaCompraRow")
                }
                true
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ProductViewHolder {
        val view =
            LayoutInflater
                .from(parent.context)
                .inflate(R.layout.productos_rowlayout, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    // Movido dentro como companion object para mejor organización
    companion object ProductoDiffCallback : DiffUtil.ItemCallback<Productos>() {
        override fun areItemsTheSame(
            oldItem: Productos,
            newItem: Productos,
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Productos,
            newItem: Productos,
        ): Boolean {
            // Asegúrate de que la clase Productos sea una 'data class'
            // para que el operador == funcione correctamente
            return oldItem == newItem
        }
    }
}
