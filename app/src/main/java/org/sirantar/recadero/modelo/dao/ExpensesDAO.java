package org.sirantar.recadero.modelo.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import org.sirantar.recadero.modelo.RecaderoSQLHelper;
import org.sirantar.recadero.modelo.RecaderoContract.ExpensesEntry;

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
    public void saveExpenses() {
        // TODO Auto-generated method stub

    }

    @Override
    public void findAllExpenses() {
        // TODO Auto-generated method stub

    }

}
