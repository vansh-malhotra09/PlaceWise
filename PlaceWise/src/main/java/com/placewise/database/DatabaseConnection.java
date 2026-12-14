package com.placewise.database;

import com.placewise.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Thread-safe Database Connection Pool for PlaceWise using MySQL 8.x Connector/J.
 * Configured via resources/db.properties and overrideable via environment variables.
 */
public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    private static DatabaseConnection instance;

    private String url;
    private String username;
    private String password;
    private int poolSize = 10;
    private BlockingQueue<Connection> connectionPool;
    private volatile boolean available = false;
    private volatile long lastAvailabilityCheckMs = 0L;
    private static final long AVAILABILITY_RETRY_COOLDOWN_MS = 30_000L;

    private DatabaseConnection() {
        loadConfiguration();
        initializePool();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "db.properties not found or could not be loaded", e);
        }

        // Environment variables override db.properties for security and university lab setups
        this.url = System.getenv().getOrDefault("PLACEWISE_DB_URL",
                props.getProperty("db.url", "jdbc:mysql://localhost:3306/placewise_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"));
        this.username = System.getenv().getOrDefault("PLACEWISE_DB_USER",
                props.getProperty("db.username", "root"));
        this.password = System.getenv().getOrDefault("PLACEWISE_DB_PASS",
                props.getProperty("db.password", ""));

        try {
            this.poolSize = Integer.parseInt(props.getProperty("db.pool.size", "10"));
        } catch (NumberFormatException e) {
            this.poolSize = 10;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found in classpath!", e);
        }
    }

    private void initializePool() {
        connectionPool = new ArrayBlockingQueue<>(poolSize);
        try (Connection testConn = createRawConnection()) {
            lastAvailabilityCheckMs = System.currentTimeMillis();
            if (testConn != null && !testConn.isClosed()) {
                available = true;
                LOGGER.info("Successfully connected to MySQL database: " + url);
                // Pre-populate pool
                for (int i = 0; i < Math.min(3, poolSize); i++) {
                    connectionPool.offer(createRawConnection());
                }
            }
        } catch (SQLException e) {
            available = false;
            lastAvailabilityCheckMs = System.currentTimeMillis();
            LOGGER.log(Level.WARNING, "MySQL server currently unreachable at " + url + " (" + e.getMessage() + ")");
        }
    }

    private Connection createRawConnection() throws SQLException {
        DriverManager.setLoginTimeout(2);
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Checks whether live MySQL connectivity is established.
     * Uses a 30-second cooldown when offline so UI/test operations remain fast.
     */
    public boolean isAvailable() {
        long now = System.currentTimeMillis();
        if (!available && (now - lastAvailabilityCheckMs) >= AVAILABILITY_RETRY_COOLDOWN_MS) {
            lastAvailabilityCheckMs = now;
            try (Connection c = createRawConnection()) {
                available = (c != null && !c.isClosed());
            } catch (SQLException e) {
                available = false;
            }
        }
        return available;
    }

    /**
     * Obtains a connection from the pool or opens a new one.
     */
    public Connection getConnection() throws DatabaseException {
        try {
            Connection conn = connectionPool.poll();
            if (conn == null || conn.isClosed()) {
                conn = createRawConnection();
            }
            return conn;
        } catch (SQLException e) {
            available = false;
            throw new DatabaseException("Failed to acquire MySQL database connection: " + e.getMessage(), e);
        }
    }

    /**
     * Releases or returns a connection to the pool.
     */
    public void releaseConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.setAutoCommit(true);
                    if (!connectionPool.offer(connection)) {
                        connection.close();
                    }
                }
            } catch (SQLException e) {
                try {
                    connection.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Shuts down all open pool connections.
     */
    public void shutdown() {
        Connection conn;
        while ((conn = connectionPool.poll()) != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }
}
