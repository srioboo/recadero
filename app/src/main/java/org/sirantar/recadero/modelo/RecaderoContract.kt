package org.sirantar.recadero.modelo

import android.provider.BaseColumns


/**
 * Created by salrio on 13/09/14.
 * 
 * Clase contract para la gestión de la base de datos, nombres de tablas, columnas
 * y gestion de los Content Provider
 */
class RecaderoContract {
    object ListaCompraEntry : BaseColumns {
        //tabla lista de la compra
        const val TABLE_LISTACOMPRA: String = "listacompra"

        //nombre de la lista
        const val COLUMN_LSTCOM_NOM_LISTA: String = "nombreLista"

        //id que se relaciona con tabla producto
        const val COLUMN_LSTCOM_ID_PROD: String = "idProducto"

        //cantidad del producto
        const val COLUMN_LSTCOM_CANT_PROD: String = "cantidadProducto"

        //TODO comnentar mejor indica si se ha seleccionado el producto
        const val COLUMN_LSTCOM_SELECCIONADO: String = "seleccionado"

        //comentario,
        const val COLUMN_LSTCOM_COMMENT: String = "comment"
    }

    object ProductosEntry : BaseColumns {
        //tabla de productos
        const val TABLE_PRODUCTOS: String = "productos"

        //nombre del productos
        const val COLUMN_PROD_NOM_PROD: String = "nombreProducto"

        //precio del producto
        const val COLUMN_PROD_PRECIO: String = "precio"

        //tienda a la que pertenece (id de la tienda)
        const val COLUMN_PROD_TIENDA: String = "tienda"

        //marca del producto
        const val COLUMN_PROD_MARCA: String = "marca"

        //TODO comentar mejor, indica si el producto se ha seleccionado
        const val COLUMN_PROD_SELECTED: String = "selected"
    }

    object ShopEntry : BaseColumns {
        //tabla de tiendas
        const val TABLE_TIENDAS: String = "tiendas"

        //nombre de la tienda
        const val COLUMN_TIEN_NOM_TIEN: String = "nombreTienda"
    }

    object ExpensesEntry : BaseColumns {
        //tabla de gastos
        const val TABLE_EXPENSES: String = "expenses"

        //fecha de almacenamiento o compra
        const val COLUMN_EXPE_DATE: String = "expenses_date"

        //precio de la compra
        const val COLUMN_EXPE_AMOUNT: String = "amount"
    }
}
