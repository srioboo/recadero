package org.sirantar.recadero.modelo;


import android.provider.BaseColumns;

/**
 * Created by salrio on 13/09/14.
 *
 * Clase contract para la gestión de la base de datos, nombres de tablas, columnas
 * y gestion de los Content Provider
 */
public class RecaderoContract {

    public static class ListaCompraEntry implements BaseColumns {

        //tabla lista de la compra
        public static final String TABLE_LISTACOMPRA = "listacompra";

        //nombre de la lista
        public static final String COLUMN_LSTCOM_NOM_LISTA = "nombreLista";

        //id que se relaciona con tabla producto
        public static final String COLUMN_LSTCOM_ID_PROD = "idProducto";
        //cantidad del producto
        public static final String COLUMN_LSTCOM_CANT_PROD = "cantidadProducto";
        //TODO comnentar mejor indica si se ha seleccionado el producto
        public static final String COLUMN_LSTCOM_SELECCIONADO = "seleccionado";
        //comentario,
        public static final String COLUMN_LSTCOM_COMMENT = "comment";
    }

    public static class ProductosEntry implements BaseColumns {

        //tabla de productos
        public static final String TABLE_PRODUCTOS = "productos";
        //nombre del productos
        public static final String COLUMN_PROD_NOM_PROD = "nombreProducto";
        //precio del producto
        public static final String COLUMN_PROD_PRECIO = "precio";
        //tienda a la que pertenece (id de la tienda)
        public static final String COLUMN_PROD_TIENDA = "tienda";
        //marca del producto
        public static final String COLUMN_PROD_MARCA = "marca";
        //TODO comentar mejor, indica si el producto se ha seleccionado
        public static final String COLUMN_PROD_SELECTED = "selected";
    }

    public static class ShopEntry implements BaseColumns {

        //tabla de tiendas
        public static final String TABLE_TIENDAS = "tiendas";

        //nombre de la tienda
        public static final String COLUMN_TIEN_NOM_TIEN = "nombreTienda";
    }

    public static class ExpensesEntry implements BaseColumns {

        //tabla de gastos
        public static final String TABLE_EXPENSES = "expenses";

        //fecha de almacenamiento o compra
        public static final String COLUMN_EXPE_DATE = "expenses_date";

        //precio de la compra
        public static final String COLUMN_EXPE_AMOUNT = "amount";
    }
}
