package org.sirantar.recadero.modelo;

import android.content.Context;
import android.database.DatabaseErrorHandler;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabase.CursorFactory;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class RecaderoSQLHelper extends SQLiteOpenHelper {
    //implements ListasCompraManager {

    //Datos de la base de datos
    private static final String DATABASE_NAME = "recadero.db";
    private static final int DATABASE_VERSION = 1;
    // Database fields
    private SQLiteDatabase database;

    //constructor
    public RecaderoSQLHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    //constructor
    private RecaderoSQLHelper(Context context, String name,
                              CursorFactory factory, int version,
                              DatabaseErrorHandler errorHandler) {
        super(context, name, factory, version, errorHandler);
    }

    /**
     * abrimos la base de datos
     *
     * @throws SQLException
     */
    protected void open() throws SQLException {
        this.setDatabase(this.getWritableDatabase());
    }

    /**
     * Cerramos la base de datos
     */
    public void close() {
        if (database != null) {
            database.close();
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Creamos las talbas base de datos

        //tabla lista de la compra
        String createDB = "CREATE TABLE " + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + " ("
                + RecaderoContract.ListaCompraEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_COMMENT + " TEXT, "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA + " TEXT, "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + " INTEGER, "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD + " INTEGER DEFAULT 0, "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_SELECCIONADO + " INTEGER DEFAULT 0)";
        db.execSQL(createDB);

        //tabla productos
        createDB = "CREATE TABLE " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + " ("
                + RecaderoContract.ProductosEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD + " TEXT, "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO + " NUMBER, "
                // + COLUMN_PROD_FECH_CAD + " DATE, "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_TIENDA + " INTEGER, "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_MARCA + " TEXT, "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_SELECTED + " BOOLEAN)";
        db.execSQL(createDB);

        //tabla tiendas
        createDB = "CREATE TABLE " + RecaderoContract.ShopEntry.TABLE_TIENDAS + " ("
                + RecaderoContract.ShopEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + RecaderoContract.ShopEntry.COLUMN_TIEN_NOM_TIEN + " TEXT)";
        db.execSQL(createDB);

        //insertar datos
        inserccionDatosTest(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // log del upgrade
        Log.w(RecaderoSQLHelper.class.getName(),
                "Actualizando Base de datos desde la version " + oldVersion + " a "
                        + newVersion + ", esto destruirá todos los datos anteriores"
        );

        //borrado de tabla lista de la compra
        db.execSQL("DROP TABLE IF EXISTS " + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA);
        db.execSQL("DROP TABLE IF EXISTS " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS);
        db.execSQL("DROP TABLE IF EXISTS " + RecaderoContract.ShopEntry.TABLE_TIENDAS);

        onCreate(db);
    }

    //TODO metodo de pruebas
    private void inserccionDatosTest(SQLiteDatabase db) {


        //ArrayList<Productos> m_productos = testProductos();

			/*for (Productos productos : m_productos) {
			
				// Insertamos los datos en la tabla productos
				db.execSQL("INSERT INTO " + TABLE_PRODUCTOS + " (" 
						+ COLUMN_PROD_NOM_PROD + ", " 
						+ COLUMN_PROD_PRECIO + ", "
						//+ COLUMN_PROD_FECH_CAD + ", "
						+ COLUMN_PROD_TIENDA + ", "
						+ COLUMN_PROD_MARCA + ", "
						+ COLUMN_PROD_SELECTED + ") "
						+ "VALUES ('" 
						+ productos.getNombreProducto() + "', "
						+ productos.getPrecio() + ", "
						//+ productos.getFechaCaducidad() + "', "
						+ productos.getTienda() + ", "
						+ productos.getMarca() + ", '"
						+ productos.isSelected()
						+ "')");
				
			} */

        db.execSQL("INSERT INTO " + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + " ("
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_COMMENT + ", "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA + ", "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + ", "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD + ") "
                + "VALUES ('esta es una lista de pruebas', 'lista compra test', 1, 3)");
        db.execSQL("INSERT INTO " + RecaderoContract.ListaCompraEntry.TABLE_LISTACOMPRA + " ("
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_COMMENT + ", "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_NOM_LISTA + ", "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_ID_PROD + ", "
                + RecaderoContract.ListaCompraEntry.COLUMN_LSTCOM_CANT_PROD + ") "
                + "VALUES ('esta es una lista de pruebas', 'lista compra test', 2, 2)");
        db.execSQL("INSERT INTO " + RecaderoContract.ShopEntry.TABLE_TIENDAS + " ("
                + RecaderoContract.ShopEntry.COLUMN_TIEN_NOM_TIEN + ") "
                + "VALUES ('Mercadona')");
        db.execSQL("INSERT INTO " + RecaderoContract.ShopEntry.TABLE_TIENDAS + " ("
                + RecaderoContract.ShopEntry.COLUMN_TIEN_NOM_TIEN + ") "
                + "VALUES ('Dia')");
        db.execSQL("INSERT INTO " + RecaderoContract.ShopEntry.TABLE_TIENDAS + " ("
                + RecaderoContract.ShopEntry.COLUMN_TIEN_NOM_TIEN + ") "
                + "VALUES ('Carrefour')");
        db.execSQL("INSERT INTO " + RecaderoContract.ShopEntry.TABLE_TIENDAS + " ("
                + RecaderoContract.ShopEntry.COLUMN_TIEN_NOM_TIEN + ") "
                + "VALUES ('OpenCor')");

        //Insertamos productos de prueba
        insertarProductosBasicos(db);
    }

    // TODO metodo dummy para rellenar los productosTEXT
		/* public ArrayList<Productos> testProductos() {

			ArrayList<Productos> m_productos = new ArrayList<Productos>();

			try {

				Productos o1 = new Productos();
				o1.setNombreProducto("Pan");
				o1.setPrecio(BigDecimal.valueOf(2.0));
				

				Productos o2 = new Productos();
				o2.setNombreProducto("morcilla");
				// o2.setProductosImage(R.drawable.ic_launcher);
				o2.setPrecio(BigDecimal.valueOf(1.2));
				

				Productos o3 = new Productos();
				o3.setNombreProducto("cafe");
				// o3.setProductosImage(R.drawable.ic_launcher);
				o3.setPrecio(BigDecimal.valueOf(2.0));
				
				
				Productos o4 = new Productos();
				o4.setNombreProducto("pizza");
				// o4.setProductosImage(R.drawable.ic_launcher);
				o4.setPrecio(BigDecimal.valueOf(4.5));
				

				Productos o5 = new Productos();
				o5.setNombreProducto("Cola");
				// o5.setProductosImage(R.drawable.ic_launcher);
				o5.setPrecio(BigDecimal.valueOf(2.0));
				

				m_productos.add(o1);
				m_productos.add(o2);
				m_productos.add(o3);
				m_productos.add(o4);
				m_productos.add(o5);
				Log.i("Productoses añadidos ", "" + m_productos.size());
			} catch (Exception e) {
				Log.e("BACKGROUND_PROC", e.getMessage());
			}

			return m_productos;
			
		}*/


    private void insertarProductosBasicos(SQLiteDatabase db) {

        String insert = "INSERT INTO " + RecaderoContract.ProductosEntry.TABLE_PRODUCTOS + " ("
                + RecaderoContract.ProductosEntry.COLUMN_PROD_NOM_PROD + ", "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_PRECIO + ", "
                //+ COLUMN_PROD_FECH_CAD + ", "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_TIENDA + ", "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_MARCA + ", "
                + RecaderoContract.ProductosEntry.COLUMN_PROD_SELECTED + ") "
                + "VALUES (";

        ArrayList<String> valores = new ArrayList<String>();

        //HECHO
        valores.add("'Pizza', 2.39, 1, 1, 'false'");
        valores.add("'Jabón de manos', 0.75, 1, 1, 'false'");
        valores.add("'Galletas chocolate', 1.55, 1, 1, 'false'");
        valores.add("'Palomitas', 1.55, 1, 1, 'false'");
        valores.add("'Almendras', 2.15, 1, 1, 'false'");
        valores.add("'Tomate frito', 0.65, 1, 1, 'false'");
        valores.add("'Tomate ensalada', 1.34, 1, 1, 'false'");
        valores.add("'Gel ducha', 1.35, 1, 1, 'false'");
        valores.add("'Pipas aguasal', 0.85, 1, 1, 'false'");
        valores.add("'Pan chapata', 1.0, 1, 1, 'false'");
        valores.add("'Pan Soja', 1.0, 1, 1, 'false'");
        valores.add("'Pan Rallado', 0.88, 1, 1, 'false'");
        valores.add("'Pan Centeno', 1.0, 1, 1, 'false'");
        valores.add("'Plátanos', 1.5, 1, 1, 'false'");
        valores.add("'Bien Dormir', 1.99, 1, 1, 'false'");
        valores.add("'Agua Pack Font Natura', 1.62, 1, 1, 'false'");
        valores.add("'Cola Light sin caf', 0.61, 1, 1, 'false'");
        valores.add("'Yogurht Bebible', 1.85, 1, 1, 'false'");
        valores.add("'Aceite oliva 0.4', 3.10, 1, 1, 'false'");
        valores.add("'Lejia densa', 1.0, 1, 1, 'false'");
        valores.add("'Helado Crocan Stick', 1.80, 1, 1, 'false'");
        valores.add("'Helado bombon almendra', 2.00, 1, 1, 'false'");
        valores.add("'Propoleo', 4.95, 1, 1, 'false'");
        valores.add("'Refresco de Naranja', 0.79, 1, 1, 'false'");
        valores.add("'Isotonica', 1.0, 1, 1, 'false'");
        valores.add("'Relleno Fajitas', 1.35, 1, 1, 'false'");
        valores.add("'Salteado de Lomo', 2.10, 1, 1, 'false'");
        valores.add("'Tortitas Mexicanas', 1.20, 1, 1, 'false'");
        valores.add("'Zumo Frutas con leche Hacendado', 0.97, 1, 1, 'false'");
        valores.add("'Yogur con fruta', 2.65, 1, 1, 'false'");
        valores.add("'Café con leche', 4.60, 1, 1, 'false'");
        valores.add("'Chococcino', 4.85, 1, 1, 'false'");
        valores.add("'Té verde', 0.65, 1, 1, 'false'");
        valores.add("'Suavizante', 1.85, 1, 1, 'false'");
        valores.add("'Papel Higienico Doble', 3.80, 1, 1, 'false'");
        valores.add("'Fanta Naranja Zero', 1.17, 1, 1, 'false'");
        valores.add("'Fanta Limon Zero', 1.17, 1, 1, 'false'");
        valores.add("'Pechuga de Pavo', 1.89, 1, 1, 'false'");
        valores.add("'Natillas Vainilla', 3.00, 1, 1, 'false'");
        valores.add("'Queso Semicurado', 2.66, 1, 1, 'false'");
        valores.add("'Queso Fresco', 1.70, 1, 1, 'false'");
        valores.add("'Mini Pizzas Barbacoa', 1.99, 1, 1, 'false'");
        valores.add("'Pizza Pollo', 2.39, 1, 1, 'false'");
        valores.add("'Jamon Trevelez', 2.55, 1, 1, 'false'");
        valores.add("'Leche Semidesnatada', 0.89, 1, 1, 'false'");
        valores.add("'Flan Vainilla', 0.75, 1, 1, 'false'");
        valores.add("'Yogurt Griego Stracciatella', 1.70, 1, 1, 'false'");
        valores.add("'Yogurt Griego F. Secos', 1.65, 1, 1, 'false'");
        valores.add("'Atun Claro Sin Aceite', 3.45, 1, 1, 'false'");
        valores.add("'Atun Claro con Aceite', 1.79, 1, 1, 'false'");
        valores.add("'Aceite Girasol', 1.28, 1, 1, 'false'");
        valores.add("'Tarta Limon', 1.79, 1, 1, 'false'");
        valores.add("'Sopa Campesina', 1.10, 1, 1, 'false'");
        valores.add("'Sopa Juliana', 1.10, 1, 1, 'false'");
        valores.add("'Café molido descafeinado', 1.46, 1, 1, 'false'");
        valores.add("'Lechuga cogollos', 1.09, 1, 1, 'false'");
        valores.add("'Mixto salchichón/Chorizo', 1.69, 1, 1, 'false'");
        valores.add("'Sacarina', 1.05, 1, 1, 'false'");
        valores.add("'Detergente ropa blanca', 3.59, 1, 1, 'false'");
        valores.add("'Bolsa basura', 1.6, 1, 1, 'false'");
        valores.add("'Dentrifico Herbal', 1.75, 1, 1, 'false'");
        valores.add("'Hielo', 0.9, 1, 1, 'false'");
        valores.add("'Nata Montar', 1.44, 1, 1, 'false'");
        valores.add("'Harina de trigo', 0.45, 1, 1, 'false'");
        valores.add("'Recipiente Hermetico', 1.85, 1, 1, 'false'");
        valores.add("'Canela en Polvo', 0.51, 1, 1, 'false'");
        valores.add("'Levadura', 0.67, 1, 1, 'false'");
        valores.add("'Cocktail Crugiente', 1.95, 1, 1, 'false'");
        valores.add("'Tila 25 sobres', 0.50, 1, 1, 'false'");
        valores.add("'Fanta Naranja Zero', 1.17, 1, 1, 'false'");
        valores.add("'Mayonesa', 1.29, 1, 1, 'false'");
        valores.add("'Pipas Calabaza', 0.80, 1, 1, 'false'");
        valores.add("'Sal Normal', 0.23, 1, 1, 'false'");
        valores.add("'Harina de Freir', 0.99, 1, 1, 'false'");
        valores.add("'Tortita Nevada', 1.0, 1, 1, 'false'");
        valores.add("'Natilla Reina', 1.18, 1, 1, 'false'");
        valores.add("'Mousse Chocolate', 1.60, 1, 1, 'false'");
        valores.add("'Hamburguesa Pavo-Pollo', 2.60, 1, 1, 'false'");
        valores.add("'Manzanilla Ani', 0.85, 1, 1, 'false'");
        valores.add("'Manzanilla C/M', 0.99, 1, 1, 'false'");
        valores.add("'Longaniza', 2.0, 1, 1, 'false'");
        valores.add("'Yogurt desnatado natural x6', 0.89, 1, 1, 'false'");
        valores.add("'Papel Higiénico x6', 3.80, 1, 1, 'false'");
        valores.add("'Maíz para Palomitas', 0.70, 1, 1, 'false'");
        valores.add("'Maíz dulce x3', 1.30, 1, 1, 'false'");
        valores.add("'Stevia', 1.90, 1, 1, 'false'");
        valores.add("'Dentrifico Herbal', 1.75, 1, 1, 'false'");
        valores.add("'Nocilla Hacendado', 1.59, 1, 1, 'false'");
        valores.add("'Ajo', 0.54, 1, 1, 'false'");
        valores.add("'Azucar', 0.93, 1, 1, 'false'");
        valores.add("'Piña x3', 1.70, 1, 1, 'false'");
        valores.add("'Mezcladitos', 1.45, 1, 1, 'false'");
        valores.add("'Pate Atún x3', 2.20, 1, 1, 'false'");
        valores.add("'Tomate frito', 0.65, 1, 1, 'false'");
        valores.add("'Vino Blanco Brick', 0.82, 1, 1, 'false'");
        valores.add("'Pimiento Asado', 1.05, 1, 1, 'false'");
        valores.add("'Agua Mineral', 0.55, 1, 1, 'false'");
        valores.add("'Canelones', 1.95, 1, 1, 'false'");
        valores.add("'Cacahuete Frito', 0.79, 1, 1, 'false'");
        valores.add("'Pipas Gigantes', 0.76, 1, 1, 'false'");
        valores.add("'Cerveza', 0.25, 1, 1, 'false'");
        valores.add("'Dados Jamón', 2.05, 1, 1, 'false'");
        valores.add("'Patatas Fritas', 1.35, 1, 1, 'false'");
        valores.add("'Patatas Fritas Jamon', 1.30, 1, 1, 'false'");
        valores.add("'Margarina Vegetal', 0.99, 1, 1, 'false'");
        valores.add("'Margarina', 1.55, 1, 1, 'false'");
        valores.add("'Jamón Trevelez', 0.00, 1, 1, 'false'");
        valores.add("'Servilletas', 0.95, 1, 1, 'false'");
        valores.add("'Isotonica Naranja', 1.00, 1, 1, 'false'");
        valores.add("'Sopa Campesina', 1.10, 1, 1, 'false'");
        valores.add("'Fanta Naranja Zero 33', 0.43, 1, 1, 'false'");
        valores.add("'Garbanzos', 0.43, 1, 1, 'false'");
        valores.add("'Tomate Canario', 0.61, 1, 1, 'false'");
        valores.add("'Arroz con Leche', 1.12, 1, 1, 'false'");
        valores.add("'Pimienta Negra', 0.70, 1, 1, 'false'");
        valores.add("'Galletas linea v', 1.89, 1, 1, 'false'");
        valores.add("'Salchichas Pavo-Pollo', 1.59, 1, 1, 'false'");
        valores.add("'Papel Horno', 1.35, 1, 1, 'false'");
        valores.add("'Churros', 2.0, 1, 1, 'false'");
        valores.add("'Antical 40 TAB', 3.45, 1, 1, 'false'");
        valores.add("'Pistacho', 3.0, 1, 1, 'false'");
        valores.add("'Cepillo Bolsillo', 1.0, 1, 1, 'false'");
        valores.add("'Café cortado', 4.60, 1, 1, 'false'");
        valores.add("'Café con leche', 4.70, 1, 1, 'false'");
        valores.add("'Yatekomo Pollo', 1.10, 1, 1, 'false'");
        valores.add("'Uvas Almibar', 1.89, 1, 1, 'false'");
        valores.add("'Tiras de maiz', 0.59, 1, 1, 'false'");
        valores.add("'Espagueti huevo', 0.99, 1, 1, 'false'");
        valores.add("'Desodorante 4Scuare Classic', 1.50, 1, 1, 'false'");
        valores.add("'Nueces mondada', 2.85, 1, 1, 'false'");
        valores.add("'Mermelada cereza', 1.70, 1, 1, 'false'");
        valores.add("'Mantequilla', 1.39, 1, 1, 'false'");
        valores.add("'Aloe Gel', 3.75, 1, 1, 'false'");
        //HECHO

        valores.add("'Espuma de afeitar', 0.0, 1, 1, 'false'");
        valores.add("'Nata', 0.0, 1, 1, 'false'");
        valores.add("'Papel cocina', 0.0, 1, 1, 'false'");
        valores.add("'Pilas AA', 0.0, 1, 1, 'false'");
        valores.add("'Pilas AAA', 0.0, 1, 1, 'false'");
        valores.add("'Salsa agridulce', 0.0, 1, 1, 'false'");
        valores.add("'Manzana', 0.0, 1, 1, 'false'");
        valores.add("'Huevos', 0.0, 1, 1, 'false'");
        valores.add("'Limpia baño', 0.0, 1, 1, 'false'");
        valores.add("'Bolsas de congelación', 0.0, 1, 1, 'false'");

        valores.add("'Limpiaparabrisas', 0.0, 1, 1, 'false'");
        valores.add("'Hilo dental', 0.0, 1, 1, 'false'");

        for (String valore : valores) {

            String valor = valore + ")";

            db.execSQL(insert + valor);

        }

    }

    /**
     * setter de la base de datos
     *
     * @return
     */
    protected SQLiteDatabase getDatabase() {
        return database;
    }

    void setDatabase(SQLiteDatabase database) {
        this.database = database;
    }
}
