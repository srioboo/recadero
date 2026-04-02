package org.sirantar.recadero.vistas.adapters

import android.app.Activity
import android.content.Context
import android.database.SQLException
import android.os.Bundle
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnLongClickListener
import android.view.ViewGroup
import android.widget.BaseExpandableListAdapter
import android.widget.ExpandableListView
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.util.size
import org.sirantar.recadero.R
import org.sirantar.recadero.control.activity.ListasCompraActivity
import org.sirantar.recadero.modelo.bean.Grupos
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.modelo.db.ListaCompraRepository
import org.sirantar.recadero.utils.Utils.actualizaTotalsFromDB
import org.sirantar.recadero.utils.Utils.textToEuros
import org.sirantar.recadero.vistas.dialogs.DialogEditElementNumber
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow

class ComplexExpandableListAdapter : BaseExpandableListAdapter {
    // Objetos y variables
    private val grupos: SparseArray<Grupos?>
    var inflater: LayoutInflater
    var activity: Activity? = null
    var context: Context? = null

    // Constructor
    constructor(act: Activity, grupos: SparseArray<Grupos?>) {
        activity = act
        this.grupos = grupos
        inflater = act.getLayoutInflater()
    }

    // Constructor
    constructor(
        context: Context,
        grupos: SparseArray<Grupos?>,
    ) {
        this.context = context
        this.grupos = grupos
        inflater =
            context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
    }

    override fun getChild(
        groupPosition: Int,
        childPosition: Int,
    ): Any? {
        // obtenemos un hijo determinado
        return grupos.get(groupPosition)!!.children.get(childPosition)
    }

    override fun getChildId(
        groupPosition: Int,
        childPosition: Int,
    ): Long {
        // TODO Auto-generated method stub
        return 0
    }

    override fun getChildView(
        groupPosition: Int,
        childPosition: Int,
        isLastChild: Boolean,
        convertView: View?,
        parent: ViewGroup?,
    ): View {
        // Obteniendo el producto

        var convertView = convertView
        val child =
            getChild(
                groupPosition,
                childPosition,
            ) as Productos?

        if (convertView == null) {
            convertView =
                inflater.inflate(
                    R.layout.lista_compra_rowlayout,
                    parent,
                    false,
                )
        }

        val productosHolder = ListaCompraViewHolder()

        val nombre = convertView.findViewById<View?>(R.id.nombre) as TextView
        val precio =
            convertView
                .findViewById<View?>(R.id.precio_producto) as TextView
        val cantidad = convertView.findViewById<View?>(R.id.cantidad) as TextView

        // cambiamos el color del indicador de cantidad dependiendo de la sublista en la que este
        if (groupPosition == 0) {
            cantidad.setBackgroundColor(ContextCompat.getColor(convertView.context, R.color.myblue))
        } else {
            cantidad.setBackgroundColor(ContextCompat.getColor(convertView.context, R.color.mygreen))
        }

        val imageEdit = convertView.findViewById<View?>(R.id.edit_lista_row) as ImageView

        // cacheamos las vistas
        productosHolder.name = nombre
        productosHolder.price = precio
        productosHolder.amount = cantidad

        nombre.setText(child!!.nombreProducto)
        precio.setText(textToEuros(child.precio.toString()))
        cantidad.setText(child.cantidad.toString())

        // la lista de la compra
        val listasComprAct = context as ListasCompraActivity
        val totalCalculado =
            listasComprAct
                .findViewById<View?>(R.id.gasto_previsto) as TextView
        val totalComprado =
            listasComprAct
                .findViewById<View?>(R.id.gasto_total) as TextView

        // obtenemos el adaptador
        val listado =
            listasComprAct
                .findViewById<View?>(R.id.listaCompraExp) as ExpandableListView
        val adaptador =
            listado
                .getExpandableListAdapter() as ComplexExpandableListAdapter

        convertView.setOnLongClickListener(
            object : OnLongClickListener {
                override fun onLongClick(v: View?): Boolean {
                    // TODO Auto-generated method stub

                    // obtenemos el manejador de bases de datos de la lista de la
                    // compra

                    val lstManger: ListaCompraRepository? = ListaCompraRepository()

                    // lstManger.open(); // abro la base de datos
                    try {
                        // si está marcado
                        if (groupPosition == 0) {
                            // Grupos de lista de compras y productos comprados

                            val compras = getGroup(0) as Grupos
                            val comprados = getGroup(1) as Grupos

                            // actualizo los elementos de la lista
                            compras.children.remove(child)
                            comprados.children.add(child)

                            // actualizarlo en la lista como comprado
                            // TODO FIX - int iComprado = lstManger.actualizaSeleccionProductoDeLista(child, true);

                        /* TODO FIX - if (iComprado > 0) {
                            Toast.makeText(context, "COMPRADO", Toast.LENGTH_SHORT)
                                    .show();
                        }*/
                        } else if (groupPosition == 1) {
                            // Grupos de lista de compras y productos comprados

                            val compras = getGroup(0) as Grupos
                            val comprados = getGroup(1) as Grupos

                            compras.children.add(child)
                            comprados.children.remove(child)

                            // actualizarlo en la lista como no comprado

                        /* TODO FIX int iAdquirir = lstManger
                                .actualizaSeleccionProductoDeLista(child, false);

                        if (iAdquirir > 0) {
                            Toast.makeText(context, "DEVUELTO", Toast.LENGTH_SHORT)
                                    .show();
                        }*/
                        }

                        // actualizo el adaptador para ver los cambios
                        adaptador.notifyDataSetChanged()
                    } catch (e: SQLException) {
                        // TODO Auto-generated catch block
                        e.printStackTrace()
                    } finally {
                        // cerramos la base de datos
                        // TODO unnecesary? lstManger.close();
                    }

                    // Obtenemos los totales
                    actualizaTotalsFromDB(context, totalCalculado, totalComprado)

                    return true
                }
            },
        )

        // Edición de la lista de la compra
        val dialogEdit = DialogEditListaCompraRow()
        val manager = listasComprAct.getFragmentManager()

        // if(imageEdit != null){
        imageEdit.setOnClickListener(
            object : View.OnClickListener {
                override fun onClick(v: View?) {
                    val idProducto = child.id
                    val cantidad = child.precio
                    val nombre = child.nombreProducto

                    val args = Bundle()
                    args.putString(Productos.nombreProducto, nombre)
                    args.putDouble(Productos.precioProducto, cantidad!!.toDouble())
                    args.putInt(Productos.idProducto, idProducto)
                    dialogEdit.setArguments(args)
                    // TODO FIX dialogEdit.show(manager, "DialogEditListaCompraRow");
                }
            },
        )

        // }

        // Edición de número de elementos
        val dialogNumber = DialogEditElementNumber()

        // Al pulsar en el texto de la cantidad
        cantidad.setOnClickListener(
            object : View.OnClickListener {
                override fun onClick(v: View?) {
                    // TODO Auto-generated method stub
                    // Toast.makeText(context, "pulsado", Toast.LENGTH_SHORT).show();
                    val idProducto = child.id

                    val args = Bundle()
                    args.putInt(Productos.idProducto, idProducto)
                    args.putInt(Productos.cantidadProducto, child.cantidad)
                    dialogNumber.setArguments(args)
                    // TODO FIX dialogNumber.show(manager, "DialogEditElementNumber");
                }
            },
        )

        return convertView
    }

    override fun getChildrenCount(groupPosition: Int): Int {
        // El numero de hijos
        return grupos.get(groupPosition)!!.children.size
    }

    override fun getGroup(groupPosition: Int): Any? {
        // El grupo

        return grupos.get(groupPosition)
    }

    override fun getGroupCount(): Int {
        // el número de grupos
        return grupos.size
    }

    override fun getGroupId(groupPosition: Int): Long {
        // TODO Auto-generated method stub
        return 0
    }

    override fun getGroupView(
        groupPosition: Int,
        isExpanded: Boolean,
        convertView: View?,
        parent: ViewGroup?,
    ): View {
        var convertView = convertView
        if (convertView == null) {
            convertView =
                inflater.inflate(
                    R.layout.lista_compra_grouplayout,
                    parent,
                    false,
                )
        }
        val group = getGroup(groupPosition) as Grupos
        // ((CheckedTextView) convertView).setText(group.string);
        // ((CheckedTextView) convertView).setChecked(isExpanded);
        (convertView.findViewById<View?>(R.id.lblListHeader) as TextView).setText(group.children.size.toString() + " " + group.string)

        // ((TextView) convertView).setChecked(isExpanded);
        return convertView
    }

    override fun hasStableIds(): Boolean {
        // TODO Auto-generated method stub
        return false
    }

    override fun isChildSelectable(
        groupPosition: Int,
        childPosition: Int,
    ): Boolean {
        // TODO Auto-generated method stub
        return false
    }

    /**
     * Contenedor de datos de la vista
     *
     * @author salrio
     */
    private class ListaCompraViewHolder {
        var name: TextView? = null
        var price: TextView? = null
        protected var imageEdit: ImageView? = null
        var amount: TextView? = null
    }
}
