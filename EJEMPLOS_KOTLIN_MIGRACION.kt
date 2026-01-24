/*
// AHORA: import androidx.drawerlayout.widget.DrawerLayout;
// ANTES: import android.support.v4.widget.DrawerLayout;
//
// AHORA: import androidx.appcompat.app.ActionBarDrawerToggle;
// ANTES: import android.support.v4.app.ActionBarDrawerToggle;
//
// AHORA: import androidx.viewpager2.widget.ViewPager2;
// ANTES: import android.support.v4.view.ViewPager;
//
// AHORA: import androidx.appcompat.app.AppCompatActivity;
// ANTES: import android.support.v4.app.FragmentActivity;
// IMPORTS IMPORTANTES COMPARADOS CON VERSIÓN ANTERIOR:

}
    }
        }
            }
                else -> ListaCompraFragment()
                2 -> TiendasFragment()
                1 -> ProductSelectionFragment()
                0 -> ListaCompraFragment()
            return when (position) {
        override fun createFragment(position: Int): Fragment {

        override fun getItemCount(): Int = 3 // Número de tabs/fragments

        FragmentStateAdapter(activity) {
    private inner class ScreenSlidePagerAdapter(activity: AppCompatActivity) :
     */
     * Nota: ViewPager2 usa FragmentStateAdapter en lugar de FragmentPagerAdapter
     * Adaptador para ViewPager2
    /**

    }
        // Manejar modificación de producto
    override fun onDialogModifyProductClicked(producto: Productos, price: Double) {

    }
        // Manejar edición de fila
    override fun onDialogEditListaCompraRowClicked(nombreProducto: String, quantity: Int) {

    }
        // Manejar cambios de cantidad
    override fun onDialogEditElementNumberClicked(position: Int, quantity: Int) {
    // ====== Callbacks from Fragments/Dialogs ======

    }
        expensesDAO.close()
        listasDAO.close()
        productosDAO.close()
        // Cerrar DAOs
        super.onDestroy()
    override fun onDestroy() {

    }
        }
            else -> super.onOptionsItemSelected(item)
            drawerToggle.onOptionsItemSelected(item) -> true
        return when {
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

    }
        return true
        menuInflater.inflate(R.menu.activity_listas_compra, menu)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

    }
        viewPager.adapter = adapter
        val adapter = ScreenSlidePagerAdapter(this)
    private fun setupViewPager() {

    }
        drawerToggle.syncState()
        drawerLayout.addDrawerListener(drawerToggle)
        )
            R.string.navigation_drawer_close
            R.string.navigation_drawer_open,
            drawerLayout,
            this,
        drawerToggle = ActionBarDrawerToggle(
    private fun setupDrawer() {

    }
        setupViewPager()
        setupDrawer()
        setSupportActionBar(findViewById(R.id.toolbar))
        // Configurar ActionBar

        }
            Toast.makeText(this, "Error al inicializar la base de datos", Toast.LENGTH_SHORT).show()
        } catch (e: SQLException) {
            expensesDAO = ExpensesDAO(this)
            listasDAO = ListasCompraDAO(this)
            productosDAO = ProductosDAO(this)
        try {
        // Inicializar DAOs (idealmente usar Repository + ViewModel)

        viewPager = findViewById(R.id.view_pager)
        drawerLayout = findViewById(R.id.drawer_layout)
        // Inicializar vistas

        setContentView(R.layout.activity_listas_compra)
        super.onCreate(savedInstanceState)
    override fun onCreate(savedInstanceState: Bundle?) {

    private lateinit var expensesDAO: IExpensesDAO
    private lateinit var listasDAO: IListasCompraDAO
    private lateinit var productosDAO: IProductosDAO
    // ====== Data Access ======

    private lateinit var drawerToggle: ActionBarDrawerToggle
    private lateinit var viewPager: ViewPager2
    private lateinit var drawerLayout: DrawerLayout
    // ====== Views ======

    DialogModifyProductListener {
    DialogEditListaCompraRowListener,
    DialogEditElementNumberListener,
class ListasCompraActivity : AppCompatActivity(),

import java.util.Locale
import java.util.ArrayList
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct.DialogModifyProductListener
import org.sirantar.recadero.vistas.dialogs.DialogModifyProduct
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow.DialogEditListaCompraRowListener
import org.sirantar.recadero.vistas.dialogs.DialogEditListaCompraRow
import org.sirantar.recadero.vistas.dialogs.DialogEditElementNumber.DialogEditElementNumberListener
import org.sirantar.recadero.vistas.ListaCompraFragment
import org.sirantar.recadero.utils.Utils
import org.sirantar.recadero.modelo.dao.ProductosDAO
import org.sirantar.recadero.modelo.dao.IProductosDAO
import org.sirantar.recadero.modelo.dao.ListasCompraDAO
import org.sirantar.recadero.modelo.dao.IListasCompraDAO
import org.sirantar.recadero.modelo.dao.IExpensesDAO
import org.sirantar.recadero.modelo.dao.ExpensesDAO
import org.sirantar.recadero.modelo.bean.Productos
import org.sirantar.recadero.R
import kotlinx.coroutines.launch
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.lifecycle.lifecycleScope
import androidx.fragment.app.Fragment
import androidx.fragment.app.DialogFragment
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.ActionBarDrawerToggle
import android.widget.Toast
import android.view.MenuItem
import android.view.Menu
import android.os.Bundle
import android.database.SQLException
import android.content.Intent

package org.sirantar.recadero.control.activity

 */
 * - Lifecycle methods modernizados
 * - Mutable fields → lazy initialization
 * - ViewPager (deprecated) → ViewPager2
 * - support library imports → androidx imports
 * - FragmentActivity → AppCompatActivity
 * Cambios principales:
 *
 * EJEMPLO: Migración de ListasCompraActivity.java → ListasCompraActivity.kt

