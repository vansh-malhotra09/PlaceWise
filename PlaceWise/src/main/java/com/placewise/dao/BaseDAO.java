package com.placewise.dao;

import com.placewise.database.DatabaseConnection;
import com.placewise.exception.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Base Data Access Object providing boilerplate JDBC transaction and query execution routines.
 */
public abstract class BaseDAO {

    protected DatabaseConnection getDb() {
        return DatabaseConnection.getInstance();
    }

    protected Connection getConnection() throws DatabaseException {
        return getDb().getConnection();
    }

    protected void releaseConnection(Connection connection) {
        getDb().releaseConnection(connection);
    }

    protected void closeQuietly(AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception ignored) {
            }
        }
    }
}
