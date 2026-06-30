package com.inventory.database;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages database connection setup using JDBC and DriverManager.
 * Configuration is loaded from config.properties if available, 
 * otherwise it defaults to localhost MySQL with standard port 3306.
 */
public class DatabaseConnection {
    private static final String CONFIG_FILE = "config.properties";
    
    // Default values
    private static String dbUrl = "jdbc:mysql://localhost:3306/smart_inventory";
    private static String dbUser = "root";
    private static String dbPassword = "password";

    static {
        loadConfig();
    }

    /**
     * Loads database configuration from config.properties.
     * If the file does not exist, it creates a template with default values.
     */
    private static void loadConfig() {
        Properties props = new Properties();
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
                dbUrl = props.getProperty("db.url", dbUrl);
                dbUser = props.getProperty("db.user", dbUser);
                dbPassword = props.getProperty("db.password", dbPassword);
            } catch (IOException e) {
                System.err.println("Warning: Could not read config.properties. Using default settings. " + e.getMessage());
            }
        } else {
            // Write defaults to template config file so the user can easily modify it.
            props.setProperty("db.url", dbUrl);
            props.setProperty("db.user", dbUser);
            props.setProperty("db.password", dbPassword);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                props.store(fos, "Smart Inventory System Database Configurations");
            } catch (IOException e) {
                System.err.println("Warning: Could not create config.properties template. " + e.getMessage());
            }
        }
    }

    /**
     * Obtains a new database connection.
     * 
     * @return SQL Connection object
     * @throws SQLException if a database access error occurs or url is invalid
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Register MySQL JDBC Driver explicitly
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Please ensure mysql-connector-j.jar is in the classpath.", e);
        }
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    /**
     * Closes the database connection safely.
     * 
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Tests connection to the database.
     * 
     * @return true if connection is successful, false otherwise
     */
    public static boolean testConnection() {
        Connection conn = null;
        try {
            conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        } finally {
            closeConnection(conn);
        }
    }
}
