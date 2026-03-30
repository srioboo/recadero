package org.sirantar.recadero.control.activity

import android.app.Activity
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.ListView
import android.widget.SimpleCursorAdapter
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.dao.ITiendasDAO

class TiendasActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tiendas)

        // mostramos la vuelta al home
        getActionBar()!!.setDisplayHomeAsUpEnabled(true)

        // Obtenemos las tiendas
        val ITiendasDAO: ITiendasDAO = TiendasDAO(this)
        val cursor = ITiendasDAO.tiendas

        // preparamos el adaptador
        val colunmnas: Array<String?> = arrayOf<String>("nombreTienda")
        val vistas = intArrayOf(android.R.id.text1)
        val cursorAdapter = SimpleCursorAdapter(
            getBaseContext(),
            android.R.layout.simple_list_item_1, cursor, colunmnas, vistas, 0
        )

        // Mostramos las listas
        val listaTiendas: ListView =
            (ListView)<View> findViewById < android . view . View ? > (R.id.lstTiendas)
        listaTiendas.setAdapter(cursorAdapter)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.almacenados, menu)
        return true
    }
}
