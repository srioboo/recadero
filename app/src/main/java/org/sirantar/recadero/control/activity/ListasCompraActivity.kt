package org.sirantar.recadero.control.activity

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView.OnItemClickListener
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.utils.Utils
import org.sirantar.recadero.vistas.ListaCompraFragment
import org.sirantar.recadero.vistas.dialogs.DialogEditElementNumber.DialogEditElementNumberListener
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow.DialogEditListaCompraRowListener
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct.DialogModifyProductListener

class ListasCompraActivity : AppCompatActivity(), DialogEditElementNumberListener,
    DialogEditListaCompraRowListener, DialogModifyProductListener {

    private var fragment: ListaCompraFragment? = null
    var mSectionsPagerAdapter: SectionsPagerAdapter? = null
    private var mViewPager: ViewPager? = null

    private var mDrawerLayout: DrawerLayout? = null
    private var mDrawerToggle: ActionBarDrawerToggle? = null
    private var mDrawerTitle: CharSequence? = null
    private var mTitle: CharSequence? = null

    // Launcher moderno para resultados de actividades
    private val activityLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        configurarInicializar()
    }

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_listas_compra)

        configurarInicializar()
    }

    private fun configurarInicializar() {
        supportActionBar?.apply {
            setHomeButtonEnabled(true)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_drawer)
        }

        mDrawerTitle = title
        mTitle = mDrawerTitle
        mDrawerLayout = findViewById(R.id.menu_lateral)

        mDrawerToggle = object : ActionBarDrawerToggle(
            this,
            mDrawerLayout,
            R.string.drawer_open,
            R.string.drawer_close
        ) {
            override fun onDrawerClosed(view: View) {
                super.onDrawerClosed(view)
                supportActionBar?.title = mTitle
                invalidateOptionsMenu()
            }

            override fun onDrawerOpened(drawerView: View) {
                super.onDrawerOpened(drawerView)
                supportActionBar?.title = mDrawerTitle
                invalidateOptionsMenu()
            }
        }

        val mDrawerList = findViewById<ListView>(R.id.left_drawer)
        val mMenuTitles = arrayOf("Productos", "Tiendas", "Productos New", "RecaderoMain")
        
        mDrawerList.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mMenuTitles)

        mDrawerList.onItemClickListener = OnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> activityLauncher.launch(Intent(this, ProductSelectionActivity::class.java))
                1 -> activityLauncher.launch(Intent(this, TiendasActivity::class.java))
                2 -> activityLauncher.launch(Intent(this, ProductActivity::class.java))
                3 -> activityLauncher.launch(Intent(this, RecaderoMainActivity::class.java))
            }
            mDrawerLayout?.closeDrawers()
        }

        mDrawerLayout?.addDrawerListener(mDrawerToggle!!)

        mSectionsPagerAdapter = SectionsPagerAdapter(supportFragmentManager)
        mViewPager = findViewById(R.id.pager)
        mViewPager?.adapter = mSectionsPagerAdapter
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.listas_compra, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (mDrawerToggle?.onOptionsItemSelected(item) == true) {
            return true
        }

        when (item.itemId) {
            R.id.action_add -> activityLauncher.launch(Intent(this, ProductSelectionActivity::class.java))
            R.id.action_archivar -> {
                Toast.makeText(this, "Menu archivar selected", Toast.LENGTH_SHORT).show()
            }
            R.id.action_borrar -> {
                actualizarLista()
            }
        }
        return true
    }

    fun editarProductoLista(view: View) {
        val dialog = DialogEditListaCompraRow()
        val args = Bundle()
        args.putInt(Productos.ID_PRODUCTO, -1)
        dialog.arguments = args
        dialog.show(supportFragmentManager, "DialogEditListaCompraRow")
    }

    override fun onDialogPositiveClick(dialog: DialogFragment?, cantidadProducto: Int, idProducto: Int) {
        actualizarLista()
    }

    override fun onDialogNegativeClick(dialog: DialogFragment?) {
        // TODO("Not yet implemented")
        dialog?.dismiss()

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

    override fun onDialogPositiveClickDelete(dialog: DialogFragment?, idProducto: Int) {
        actualizarLista()
    }

    private fun actualizarLista() {
        fragment?.createData(applicationContext)
        fragment?.getAdapter()?.notifyDataSetChanged()
        Utils.actualizaTotalesFromDB(fragment?.view)
    }

    override fun onCreateProduct(dialog: DialogFragment?, nombreProducto: String?, precio: Double) {}

    override fun onEditProduct(dialog: DialogFragment?, idProducto: Int, nombre: String?, precio: Double) {
        actualizarLista()
    }

    inner class SectionsPagerAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
        override fun getItem(position: Int): Fragment {
            val frag = ListaCompraFragment()
            fragment = frag
            return frag
        }

        override fun getCount(): Int = 1

        override fun getPageTitle(position: Int): CharSequence? {
            return when (position) {
                0 -> getString(R.string.title_section1).uppercase()
                1 -> getString(R.string.title_section2).uppercase()
                else -> null
            }
        }
    }

    companion object {
        var lstProd: ListView? = null
        var productos: ArrayList<Productos?>? = null
    }
}
