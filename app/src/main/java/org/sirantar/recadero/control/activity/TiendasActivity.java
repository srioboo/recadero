package org.sirantar.recadero.control.activity;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;

import org.sirantar.recadero.R;
import org.sirantar.recadero.modelo.dao.ITiendasDAO;
import org.sirantar.recadero.modelo.dao.TiendasDAO;

public class TiendasActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tiendas);

        // mostramos la vuelta al home
        getActionBar().setDisplayHomeAsUpEnabled(true);

        // Obtenemos las tiendas
        ITiendasDAO ITiendasDAO = new TiendasDAO(this);
        Cursor cursor = ITiendasDAO.getTiendas();

        // preparamos el adaptador
        String[] colunmnas = new String[]{"nombreTienda"};
        int[] vistas = {android.R.id.text1};
        SimpleCursorAdapter cursorAdapter = new SimpleCursorAdapter(getBaseContext(),
                android.R.layout.simple_list_item_1, cursor, colunmnas, vistas, 0);

        // Mostramos las listas
        ListView listaTiendas = (ListView)findViewById(R.id.lstTiendas);
        listaTiendas.setAdapter(cursorAdapter);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.almacenados, menu);
        return true;
    }

}
