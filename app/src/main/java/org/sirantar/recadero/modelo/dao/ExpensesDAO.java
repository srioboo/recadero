package org.sirantar.recadero.modelo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import org.sirantar.recadero.modelo.RecaderoContract;
import org.sirantar.recadero.modelo.RecaderoContract.ExpensesEntry;
import org.sirantar.recadero.modelo.RecaderoSQLHelper;

import java.math.BigDecimal;
import java.sql.Date;

public class ExpensesDAO extends RecaderoSQLHelper implements IExpensesDAO {

    // Database fields
    private SQLiteDatabase database;

    private String[] allColumns = {ExpensesEntry._ID,
            ExpensesEntry.COLUMN_EXPE_AMOUNT,
            ExpensesEntry.COLUMN_EXPE_DATE
    };

    // constructor
    public ExpensesDAO(Context context) {
        super(context);
        super.open();
        database = super.getDatabase();
    }

    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
    }

    @Override
    public void saveExpenses(double precio) {
        ContentValues values = new ContentValues();
        values.put(ExpensesEntry.COLUMN_EXPE_AMOUNT, precio);
       // values.put(ExpensesEntry.COLUMN_EXPE_DATE, new Date( System.currentTimeMillis()));



        // TODO Auto-generated method stub
        database.insert(ExpensesEntry.TABLE_EXPENSES, null, values);
    }

    @Override
    public void findAllExpenses() {
        // TODO Auto-generated method stub

    }

}
