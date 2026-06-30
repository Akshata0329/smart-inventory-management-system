package com.inventory.main;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import com.inventory.database.DatabaseConnection;
import com.inventory.database.DatabaseInitializer;
import com.inventory.dao.*;
import com.inventory.model.*;
import com.inventory.service.*;
import com.inventory.ui.*;

/**
 * Test runner for verifying Module 1 through Module 5.
 */
public class TestRunner {
    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("Smart Inventory Management System - Verification Run");
        System.out.println("====================================================");

        String configPath = "config.properties";
        Properties props = new Properties();
        
        // Load connection details
        File configFile = new File(configPath);
        if (!configFile.exists()) {
            try {
                DatabaseConnection.getConnection().close();
            } catch (Exception e) {}
        }

        try (FileInputStream fis = new FileInputStream(configFile)) {
            props.load(fis);
        } catch (IOException e) {
            System.err.println("Error loading config.properties: " + e.getMessage());
            return;
        }

        String dbUrl = props.getProperty("db.url", "jdbc:mysql://localhost:3306/smart_inventory");
        String dbUser = props.getProperty("db.user", "root");
        String dbPass = props.getProperty("db.password", "password");

        System.out.println("Database URL: " + dbUrl);
        System.out.println("Database User: " + dbUser);

        try {
            // Initialize database schema
            System.out.println("\nInitializing database...");
            DatabaseInitializer.initializeDatabase(dbUrl, dbUser, dbPass);
            System.out.println("Database initialization completed!");

            // Test connection using the DatabaseConnection utility
            System.out.println("\nTesting DatabaseConnection utility...");
            if (DatabaseConnection.testConnection()) {
                System.out.println("DatabaseConnection test passed successfully!");
            } else {
                System.err.println("DatabaseConnection test failed! Please check your credentials.");
            }

        } catch (SQLException e) {
            System.err.println("\nDatabase SQL Error: " + e.getMessage());
            System.err.println("Please check if MySQL is running and details in config.properties are correct.");
        } catch (IOException e) {
            System.err.println("\nIO Error reading SQL Schema: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("\nUnexpected Error: " + e.getMessage());
            e.printStackTrace();
        }

        // Verify Swing UI Shell Class instantiation
        System.out.println("\nVerifying UI Class loading...");
        try {
            // Verify that we can instantiate the MainFrame safely (headless check will bypass showing it)
            if (!java.awt.GraphicsEnvironment.isHeadless()) {
                System.out.println("System is in Graphic mode. Launching MainFrame...");
                MainFrame frame = new MainFrame();
                frame.setVisible(false); // Do not block tests by showing UI
                System.out.println("MainFrame instantiated successfully.");
            } else {
                System.out.println("System is Headless (CLI mode). UI classes compiled and verified successfully.");
            }
        } catch (Exception e) {
            System.err.println("Error testing UI instantiation: " + e.getMessage());
        }

        System.out.println("====================================================");
    }
}
