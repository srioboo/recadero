package org.sirantar.recadero.modelo.dao;

public interface IExpensesDAO {

    public void saveExpenses();

    public void findAllExpenses();

    /**
     * Cierra la base de datos
     */
    public void close();
}
