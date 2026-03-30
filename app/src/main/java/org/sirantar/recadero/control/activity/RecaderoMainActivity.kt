package org.sirantar.recadero.control.activity

import androidx.drawerlayout.widget.DrawerLayout

class RecaderoMainActivity : android.app.Activity(), NavigationDrawerCallbacks {
    /**
     * Fragment managing the behaviors, interactions and presentation of the navigation drawer.
     */
    private var mNavigationDrawerFragment: NavigationDrawerFragment? = null

    /**
     * Used to store the last screen title. For use in [.restoreActionBar].
     */
    private var mTitle: kotlin.CharSequence? = null

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_navigation_drawer)

        mNavigationDrawerFragment =
            getFragmentManager().findFragmentById(R.id.navigation_drawer) as NavigationDrawerFragment
        mTitle = getTitle()

        // Set up the drawer.
        mNavigationDrawerFragment!!.setUp(
            R.id.navigation_drawer,
            findViewById<android.view.View?>(R.id.drawer_layout) as DrawerLayout?
        )
    }

    override fun onNavigationDrawerItemSelected(position: kotlin.Int) {
        // update the main content by replacing fragments
        val fragmentManager: FragmentManager = getFragmentManager()
        fragmentManager.beginTransaction()
            .replace(
                R.id.container,
                org.sirantar.recadero.control.activity.RecaderoMainActivity.PlaceholderFragment.Companion.newInstance(
                    position + 1
                )
            )
            .commit()
    }

    fun onSectionAttached(number: kotlin.Int) {
        when (number) {
            1 -> mTitle = getString(R.string.title_section1)
            2 -> mTitle = getString(R.string.title_section2)
            3 -> mTitle = getString(R.string.title_section3)
        }
    }

    fun restoreActionBar() {
        val actionBar: ActionBar? = getActionBar()
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_STANDARD)
        actionBar.setDisplayShowTitleEnabled(true)
        actionBar.setTitle(mTitle)
    }


    override fun onCreateOptionsMenu(menu: android.view.Menu?): kotlin.Boolean {
        if (!mNavigationDrawerFragment!!.isDrawerOpen) {
            // Only show items in the action bar relevant to this screen
            // if the drawer is not showing. Otherwise, let the drawer
            // decide what to show in the action bar.
            getMenuInflater().inflate(R.menu.navigation_drawer, menu)
            restoreActionBar()
            return true
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): kotlin.Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        val id = item.getItemId()
        if (id == R.id.action_settings) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    /**
     * A placeholder fragment containing a simple view.
     */
    class PlaceholderFragment : android.app.Fragment() {
        override fun onCreateView(
            inflater: LayoutInflater, container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): android.view.View? {
            val rootView: android.view.View? =
                inflater.inflate(R.layout.fragment_navigation_drawer, container, false)
            return rootView
        }

        override fun onAttach(activity: android.app.Activity) {
            super.onAttach(activity)
            (activity as RecaderoMainActivity).onSectionAttached(
                getArguments().getInt(org.sirantar.recadero.control.activity.RecaderoMainActivity.PlaceholderFragment.Companion.ARG_SECTION_NUMBER)
            )
        }

        companion object {
            /**
             * The fragment argument representing the section number for this
             * fragment.
             */
            private const val ARG_SECTION_NUMBER = "section_number"

            /**
             * Returns a new instance of this fragment for the given section
             * number.
             */
            fun newInstance(sectionNumber: kotlin.Int): org.sirantar.recadero.control.activity.RecaderoMainActivity.PlaceholderFragment {
                val fragment =
                    org.sirantar.recadero.control.activity.RecaderoMainActivity.PlaceholderFragment()
                val args = android.os.Bundle()
                args.putInt(
                    org.sirantar.recadero.control.activity.RecaderoMainActivity.PlaceholderFragment.Companion.ARG_SECTION_NUMBER,
                    sectionNumber
                )
                fragment.setArguments(args)
                return fragment
            }
        }
    }
}
