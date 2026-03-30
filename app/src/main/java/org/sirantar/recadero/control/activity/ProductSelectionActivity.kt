package org.sirantar.recadero.control.activity

import android.database.SQLException
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.modelo.db.ListaCompraRepository
import org.sirantar.recadero.modelo.db.ProductoEntity
import org.sirantar.recadero.modelo.db.ProductoRepository
import org.sirantar.recadero.vistas.ProductSelectionFragment
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow.DialogEditListaCompraRowListener
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct.DialogModifyProductListener
import java.util.Locale

/**
 * Actividad que muestra los productos y los añade a la lista de la compra
 */
class ProductSelectionActivity : AppCompatActivity(), DialogModifyProductListener,
    DialogEditListaCompraRowListener {
    
    var fragment: ProductSelectionFragment? = null
    var mSectionsPagerAdapter: SectionsPagerAdapter? = null
    var mViewPager: ViewPager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_selection)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowTitleEnabled(true)
            setTitle(R.string.title_add_product)
        }

        mSectionsPagerAdapter = SectionsPagerAdapter(supportFragmentManager)
        mViewPager = findViewById(R.id.pager)
        mViewPager?.adapter = mSectionsPagerAdapter

        // setup Tiendas Dropdown if needed, or other modern navigation
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.product_selection, menu)
        return true
    }

    fun addProductToList(view: View) {
        var contador = 0
        val lstCompMng: ListaCompraRepository = ListaCompraRepository()

        fragment?.productos?.forEach { producto ->
            if (producto?.isSelected == true) {
                /* TODO: change methods for dababase tasks
                val cantidad = lstCompMng.cantidadProductoEnLista(producto)
                if (cantidad <= 0) {
                    lstCompMng.updateLista(product)
                } else {
                    lstCompMng.annadeProductoALista(producto, cantidad + 1)
                }*/
                contador++
            }
        }

        // TODO is necesary? lstCompMng.close()

        if (contador == 0) {
            Toast.makeText(this, "Debe seleccionar uno o varios productos", Toast.LENGTH_SHORT).show()
        } else {
            setResult(RESULT_OK)
            finish()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_add_new -> {
                val dialog = DialogModifyProduct()
                dialog.show(supportFragmentManager, "DialogModifyProduct")
            }
            R.id.action_add_to_list -> addProductToList(findViewById(android.R.id.content))
            android.R.id.home -> {
                setResult(RESULT_CANCELED)
                finish()
            }
        }
        return true
    }

    override fun onCreateProduct(dialog: DialogFragment?, nombreProducto: String?, precio: Double) {
        val proMng: ProductoRepository = ProductoRepository()
        try {
            // TODO: replace methods - proMng.guardarProductos(nombreProducto, precio)
        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            // TODO is necesary? proMng.close()
        }
        actualizarLista()
    }

    override fun onEditProduct(
        dialog: DialogFragment?,
        idProducto: Int,
        nombre: String?,
        precio: Double
    ) {
        TODO("Not yet implemented")
        val prodMng: ProductoRepository = ProductoRepository()
        try {
            // TODO: upgrade prodMng.modificaProducto(idProducto.toString(), nombre, precio)
        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            // TODO is necesary? prodMng.close()
        }
        actualizarLista()
    }

    override fun onDialogPositiveClickEdit(
        dialog: DialogFragment?,
        idProducto: Int,
        nombre: String?,
        precio: Double
    ) {
        // TODO("Not yet implemented")
        dialog?.dismiss()
        val dialProMod = DialogModifyProduct()
        val bun = Bundle()
        bun.putInt(Productos.ID_PRODUCTO, idProducto)
        bun.putString(Productos.NOMBRE_PRODUCTO, nombre)
        bun.putDouble(Productos.PRECIO_PRODUCTO, precio)
        dialProMod.arguments = bun
        dialProMod.show(supportFragmentManager, "DialogModifyProduct")

    }

    override fun onDialogPositiveClickDelete(
        dialog: DialogFragment?,
        idProducto: Int
    ) {
        TODO("Not yet implemented")
        val proMng: ProductoRepository = ProductoRepository() // ProductosDAO(this)
        try {
            // TODO: modify - var producto = proMng.getProductoById(idProducto)
            // proMng.deleteProducto(producto)
        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            // TODO is necesary? proMng.close()
        }
        actualizarLista()
    }

    private fun actualizarLista() {
        fragment?.createData(applicationContext)
        fragment?.getAdapter()?.notifyDataSetChanged()
    }

    inner class SectionsPagerAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
        override fun getItem(position: Int): Fragment {
            val frag = ProductSelectionFragment()
            fragment = frag
            return frag
        }

        override fun getCount(): Int = 1

        override fun getPageTitle(position: Int): CharSequence {
            return "Productos".uppercase(Locale.getDefault())
        }
    }

    companion object {
        var lstProd: ListView? = null
        var productos: ArrayList<Productos?>? = null
    }
}
