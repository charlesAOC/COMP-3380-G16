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
    public void executeQuery() {
        System.out.println("-- Error: unimplemented method --");
    }

    /**
     * method called to execute a query with arguments
     * 
     * @param arg string arguments that can be passed to the query (more than one)
     */
    public void executeQuery(String... args) {
        System.out.println("-- Error: unimplemented method --");
    }

    /**
     * @param tableName name of the table being queried
     * @return string respresenting the SQL server table name
     */
    protected String table(TableName tableName) {
        return AccountHelper.GetUsername() + "." + tableName.getTableName();
    }
}
