package persistence;

import logic.AccountHelper;
import logic.TableName;

/**
 * Query
 * abstract class to serve as the parent class for all querries
 */
public abstract class Query {

    /**
     * method called to execute query
     */
    public abstract void executeQuery();

    /**
     * overloaded method called to execute a query with arguments
     * 
     * if called on a sub-class that does not implement this method, call the
     * default method
     * 
     * @param arg string arguments that can be passed to the query (more than one)
     */
    public void executeQuery(String... args) {
        executeQuery();
    }

    /**
     * @param tableName name of the table being queried
     * @return string respresenting the SQL server table name
     */
    protected String table(TableName tableName) {
        return AccountHelper.GetUsername() + "." + tableName.getTableName();
    }
}
