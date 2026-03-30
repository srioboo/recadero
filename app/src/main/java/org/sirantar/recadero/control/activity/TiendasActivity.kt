package org.sirantar.recadero.control.activity

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import org.sirantar.recadero.R

class TiendasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tiendas)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Nota: Esta actividad usa patrones de Cursor antiguos que deberían migrarse a Room
        // Por ahora, solo actualizamos a AppCompatActivity y AndroidX
        // val productDAO = ProductoDAO(this)
        // val cursor = productDAO.obtenerCursorTiendas() // Ejemplo de lo que debería haber

        // preparamos el adaptador
        val columnas = arrayOf("nombreTienda")
        val vistas = intArrayOf(android.R.id.text1)
        
        /* 
        val cursorAdapter = SimpleCursorAdapter(
            this,
            android.R.layout.simple_list_item_1, null, columnas, vistas, 0
        )

        val listaTiendas: ListView = findViewById(R.id.lstTiendas)
        listaTiendas.adapter = cursorAdapter
        */
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.almacenados, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
