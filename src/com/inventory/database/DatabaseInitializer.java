package com.inventory.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Automates the database initialization process.
 * Connects to MySQL server, creates the database if it doesn't exist,
 * and executes the schema.sql script to build tables.
 */
public class DatabaseInitializer {

    private static final String SCHEMA_FILE = "db/schema.sql";

    /**
     * Initializes the database by creating it (if not exists) and running the schema script.
     * 
     * @param dbUrl Database URL (including database name)
     * @param user Username
     * @param password Password
     * @throws SQLException if a database error occurs
     * @throws IOException if the schema file cannot be read
     */
    public static void initializeDatabase(String dbUrl, String user, String password) throws SQLException, IOException {
        // Extract base URL (e.g. jdbc:mysql://localhost:3306/)
        int lastSlashIndex = dbUrl.lastIndexOf('/');
        if (lastSlashIndex == -1) {
            throw new SQLException("Invalid database URL format. Expected trailing slash followed by database name.");
        }
        String baseUrl = dbUrl.substring(0, lastSlashIndex + 1);
        String dbNameWithParams = dbUrl.substring(lastSlashIndex + 1);
        String dbName = dbNameWithParams;
        int questionMarkIndex = dbName.indexOf('?');
        if (questionMarkIndex != -1) {
            dbName = dbName.substring(0, questionMarkIndex);
        }

        // 1. Connect to MySQL server to create the database if it doesn't exist
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found in classpath.", e);
        }

        System.out.println("Connecting to MySQL server at " + baseUrl + " to verify database existence...");
        String baseConnectionUrl = baseUrl;
        if (questionMarkIndex != -1) {
            baseConnectionUrl += dbNameWithParams.substring(questionMarkIndex);
        }
        try (Connection conn = DriverManager.getConnection(baseConnectionUrl, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
            System.out.println("Database '" + dbName + "' verified/created successfully.");
        }

        // 2. Connect to the specific database to execute the schema script
        System.out.println("Connecting to database '" + dbName + "' to run schema setup...");
        try (Connection conn = DriverManager.getConnection(dbUrl, user, password)) {
            executeSqlScript(conn, SCHEMA_FILE);
            System.out.println("Database schema initialized successfully.");
            
            // Bootstrap demo data if database is empty
            bootstrapDemoData(conn);
        }
    }

    /**
     * Reads a SQL script file and executes its statements.
     */
    private static void executeSqlScript(Connection conn, String scriptPath) throws IOException, SQLException {
        StringBuilder sqlBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(scriptPath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Ignore comments and empty lines
                String trimmedLine = line.trim();
                if (trimmedLine.startsWith("--") || trimmedLine.startsWith("//") || trimmedLine.isEmpty()) {
                    continue;
                }
                sqlBuilder.append(line).append("\n");
            }
        }

        // Split queries by semicolon (simple split, sufficient for schema.sql)
        String[] queries = sqlBuilder.toString().split(";");
        try (Statement stmt = conn.createStatement()) {
            for (String query : queries) {
                String trimmedQuery = query.trim();
                if (!trimmedQuery.isEmpty()) {
                    stmt.execute(trimmedQuery);
                }
            }
        }
    }

    /**
     * Bootstraps 10 products, 5 customers (generating QR codes for them), and 3 bills
     * when the system is initialized for the first time.
     */
    private static void bootstrapDemoData(Connection conn) throws SQLException {
        // 1. Check if database already has products
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products")) {
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Database already populated. Skipping demo bootstrapping.");
                return;
            }
        }

        System.out.println("Database is empty. Injecting sample hackathon demo data...");

        // 2. Insert 10 Products
        String prodSql = "INSERT INTO products (name, category, price, quantity, minimum_stock) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(prodSql)) {
            Object[][] products = {
                {"Wireless Keyboard", "Peripherals", 29.99, 50, 10},
                {"Gaming Mouse", "Peripherals", 49.99, 30, 8},
                {"LED Monitor 24\"", "Displays", 149.99, 15, 5},
                {"USB-C Hub", "Accessories", 39.99, 100, 15},
                {"Noise Cancelling Headphones", "Audio", 199.99, 20, 5},
                {"Bluetooth Speaker", "Audio", 79.99, 4, 5}, // Low stock
                {"External SSD 1TB", "Storage", 119.99, 12, 4},
                {"HD Webcam 1080p", "Video", 59.99, 2, 3},  // Low stock
                {"Ergonomic Office Chair", "Furniture", 249.99, 8, 2},
                {"Mechanical Keyboard", "Peripherals", 89.99, 0, 5} // Out of stock
            };
            for (Object[] p : products) {
                ps.setString(1, (String) p[0]);
                ps.setString(2, (String) p[1]);
                ps.setDouble(3, (Double) p[2]);
                ps.setInt(4, (Integer) p[3]);
                ps.setInt(5, (Integer) p[4]);
                ps.executeUpdate();
            }
        }

        // 3. Insert 5 Customers
        String custSql = "INSERT INTO customers (name, phone, qr_code, loyalty_points) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(custSql, Statement.RETURN_GENERATED_KEYS)) {
            Object[][] customers = {
                {"Alice Johnson", "9876543211", "QR_CUST_1", 120},
                {"Bob Smith", "9876543222", "QR_CUST_2", 45},
                {"Charlie Brown", "9876543233", "QR_CUST_3", 0},
                {"Diana Prince", "9876543244", "QR_CUST_4", 310},
                {"Ethan Hunt", "9876543255", "QR_CUST_5", 85}
            };
            for (Object[] c : customers) {
                ps.setString(1, (String) c[0]);
                ps.setString(2, (String) c[1]);
                ps.setString(3, (String) c[2]);
                ps.setInt(4, (Integer) c[3]);
                ps.executeUpdate();
                
                // Get the generated customer ID
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        int cid = gk.getInt(1);
                        // Generate the QR PNG file dynamically using our utility
                        com.inventory.model.Customer customerObj = new com.inventory.model.Customer(cid, (String) c[0], (String) c[1], (String) c[2], (Integer) c[3]);
                        com.inventory.utils.QRCodeUtil.generateCustomerQRCode(customerObj);
                    }
                }
            }
        }

        // 4. Insert 3 Bills and items
        // Bill 1: Alice Johnson (Cust #1) bought 1 x Gaming Mouse and 1 x Wireless Keyboard
        insertDemoBill(conn, 1, 79.98, 12.20, new int[]{2, 1}, new int[]{1, 1}, new double[]{49.99, 29.99});
        
        // Bill 2: Bob Smith (Cust #2) bought 1 x Noise Cancelling Headphones and 1 x Wireless Keyboard
        insertDemoBill(conn, 2, 229.98, 35.08, new int[]{5, 1}, new int[]{1, 1}, new double[]{199.99, 29.99});
        
        // Bill 3: Diana Prince (Cust #4) bought 2 x USB-C Hub and 1 x Ergonomic Office Chair
        insertDemoBill(conn, 4, 329.97, 50.33, new int[]{4, 9}, new int[]{2, 1}, new double[]{39.99, 249.99});

        // 5. Create initial inventory logs for initial stocks
        String logSql = "INSERT INTO inventory_logs (product_id, previous_quantity, new_quantity, action) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(logSql)) {
            // Log for product 6 (Bluetooth Speaker): let's pretend it was added with 4 stock
            ps.setInt(1, 6);
            ps.setInt(2, 0);
            ps.setInt(3, 4);
            ps.setString(4, "INITIAL_LOAD");
            ps.executeUpdate();
            
            // Log for product 8 (HD Webcam)
            ps.setInt(1, 8);
            ps.setInt(2, 0);
            ps.setInt(3, 2);
            ps.setString(4, "INITIAL_LOAD");
            ps.executeUpdate();
        }

        System.out.println("Demo bootstrapping completed successfully!");
    }

    private static void insertDemoBill(Connection conn, int customerId, double totalAmount, double gst, int[] productIds, int[] quantities, double[] prices) throws SQLException {
        // Insert Bill
        String billSql = "INSERT INTO bills (customer_id, total_amount, gst) VALUES (?, ?, ?)";
        int billId = -1;
        try (PreparedStatement ps = conn.prepareStatement(billSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.setDouble(2, totalAmount);
            ps.setDouble(3, gst);
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) {
                if (gk.next()) {
                    billId = gk.getInt(1);
                }
            }
        }

        if (billId == -1) return;

        // Insert items and deduct stock
        String itemSql = "INSERT INTO bill_items (bill_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE products SET quantity = quantity - ? WHERE product_id = ?";
        String logSql = "INSERT INTO inventory_logs (product_id, previous_quantity, new_quantity, action) VALUES (?, ?, ?, ?)";

        try (PreparedStatement psItem = conn.prepareStatement(itemSql);
             PreparedStatement psUpdate = conn.prepareStatement(updateStockSql);
             PreparedStatement psLog = conn.prepareStatement(logSql)) {
             
            for (int i = 0; i < productIds.length; i++) {
                int pid = productIds[i];
                int qty = quantities[i];
                double price = prices[i];

                // Item
                psItem.setInt(1, billId);
                psItem.setInt(2, pid);
                psItem.setInt(3, qty);
                psItem.setDouble(4, price);
                psItem.executeUpdate();

                // Get current stock
                int currentStock = 0;
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT quantity FROM products WHERE product_id = " + pid)) {
                    if (rs.next()) {
                        currentStock = rs.getInt(1);
                    }
                }

                // Update stock
                psUpdate.setInt(1, qty);
                psUpdate.setInt(2, pid);
                psUpdate.executeUpdate();

                // Log
                psLog.setInt(1, pid);
                psLog.setInt(2, currentStock + qty); // previous quantity (before sale)
                psLog.setInt(3, currentStock); // new quantity (after sale)
                psLog.setString(4, "SALE (Bill #" + billId + ")");
                psLog.executeUpdate();
            }
        }
    }
}
