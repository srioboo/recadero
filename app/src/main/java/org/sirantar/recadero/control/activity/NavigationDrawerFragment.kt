package org.sirantar.recadero.control.activity

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import org.sirantar.recadero.R

/**
 * Fragment used for managing interactions for and presentation of a navigation drawer.
 */
class NavigationDrawerFragment : Fragment() {
    private var mCallbacks: NavigationDrawerCallbacks? = null
    private var mDrawerToggle: ActionBarDrawerToggle? = null
    private var mDrawerLayout: DrawerLayout? = null
    private var mDrawerRecyclerView: RecyclerView? = null
    private var mFragmentContainerView: View? = null

    private var mCurrentSelectedPosition = 0
    private var mFromSavedInstanceState = false
    private var mUserLearnedDrawer = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sp: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireContext())
        mUserLearnedDrawer = sp.getBoolean(PREF_USER_LEARNED_DRAWER, false)

        if (savedInstanceState != null) {
            mCurrentSelectedPosition = savedInstanceState.getInt(STATE_SELECTED_POSITION)
            mFromSavedInstanceState = true
        }

        selectItem(mCurrentSelectedPosition)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        mDrawerRecyclerView =
            inflater.inflate(
                R.layout.fragment_navigation_drawer,
                container,
                false,
            ) as RecyclerView?

        mDrawerRecyclerView?.apply {
            /* TODO: revisar
            onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
                selectItem(position)
            }

            adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_activated_1,
                android.R.id.text1,
                arrayOf(
                    getString(R.string.title_section1),
                    getString(R.string.title_section2),
                    getString(R.string.title_section3)
                )
            )
            setItemChecked(mCurrentSelectedPosition, true)*/
        }
        return mDrawerRecyclerView
    }

    val isDrawerOpen: Boolean
        get() = mDrawerLayout?.isDrawerOpen(mFragmentContainerView!!) == true

    fun setUp(
        fragmentId: Int,
        drawerLayout: DrawerLayout?,
    ) {
        mFragmentContainerView = requireActivity().findViewById(fragmentId)
        mDrawerLayout = drawerLayout

        mDrawerLayout?.setDrawerShadow(R.drawable.drawer_shadow, GravityCompat.START)

        val actionBar = supportActionBar
        actionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setHomeButtonEnabled(true)
        }

        mDrawerToggle =
            object : ActionBarDrawerToggle(
                requireActivity(),
                mDrawerLayout,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close,
            ) {
                override fun onDrawerClosed(drawerView: View) {
                    super.onDrawerClosed(drawerView)
                    if (!isAdded) return
                    requireActivity().invalidateOptionsMenu()
                }

                override fun onDrawerOpened(drawerView: View) {
                    super.onDrawerOpened(drawerView)
                    if (!isAdded) return

                    if (!mUserLearnedDrawer) {
                        mUserLearnedDrawer = true
                        PreferenceManager
                            .getDefaultSharedPreferences(requireContext())
                            .edit()
                            .putBoolean(PREF_USER_LEARNED_DRAWER, true)
                            .apply()
                    }
                    requireActivity().invalidateOptionsMenu()
                }
            }

        if (!mUserLearnedDrawer && !mFromSavedInstanceState) {
            mDrawerLayout?.openDrawer(mFragmentContainerView!!)
        }

        mDrawerLayout?.post { mDrawerToggle?.syncState() }
        mDrawerLayout?.addDrawerListener(mDrawerToggle!!)
    }

    private fun selectItem(position: Int) {
        mCurrentSelectedPosition = position
        mDrawerRecyclerView?.isSelected // .setItemChecked(position, true)
        mDrawerLayout?.closeDrawer(mFragmentContainerView!!)
        mCallbacks?.onNavigationDrawerItemSelected(position)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        try {
            mCallbacks = context as NavigationDrawerCallbacks
        } catch (e: ClassCastException) {
            throw ClassCastException("Activity must implement NavigationDrawerCallbacks.")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mCallbacks = null
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_SELECTED_POSITION, mCurrentSelectedPosition)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        mDrawerToggle?.onConfigurationChanged(newConfig)
    }

    override fun onCreateOptionsMenu(
        menu: Menu,
        inflater: MenuInflater,
    ) {
        if (mDrawerLayout != null && isDrawerOpen) {
            inflater.inflate(R.menu.global, menu)
            showGlobalContextActionBar()
        }
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (mDrawerToggle?.onOptionsItemSelected(item) == true) {
            return true
        }

        if (item.itemId == R.id.action_example) {
            Toast.makeText(requireContext(), "Example action.", Toast.LENGTH_SHORT).show()
            return true
        }

        return super.onOptionsItemSelected(item)
    }

    private fun showGlobalContextActionBar() {
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            navigationMode = ActionBar.NAVIGATION_MODE_STANDARD
            setTitle(R.string.app_name)
        }
    }

    private val supportActionBar: ActionBar?
        get() = (requireActivity() as AppCompatActivity).supportActionBar

    interface NavigationDrawerCallbacks {
        fun onNavigationDrawerItemSelected(position: Int)
    }

    companion object {
        private const val STATE_SELECTED_POSITION = "selected_navigation_drawer_position"
        private const val PREF_USER_LEARNED_DRAWER = "navigation_drawer_learned"
    }
}
