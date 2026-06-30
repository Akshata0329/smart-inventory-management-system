package com.inventory.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import com.inventory.model.InventoryLog;
import com.inventory.model.Product;
import com.inventory.service.InventoryService;
import com.inventory.service.ProductService;

/**
 * Reports Panel.
 * Features a tabbed pane dividing the Inventory Timeline (Transaction Logs)
 * and the Dead Stock Analysis utility.
 */
public class ReportsPanel extends JPanel {

    private final MainFrame mainFrame;
    private final InventoryService inventoryService;
    private final ProductService productService;

    // Timeline elements
    private JTable logTable;
    private DefaultTableModel logTableModel;

    // Dead Stock elements
    private JTable deadStockTable;
    private DefaultTableModel deadStockModel;
    private JTextField txtDaysThreshold;

    // Low Stock elements
    private JTable lowStockTable;
    private DefaultTableModel lowStockModel;

    public ReportsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.inventoryService = mainFrame.getInventoryService();
        this.productService = mainFrame.getProductService();

        setLayout(new BorderLayout(15, 15));
        setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header Title
        JLabel titleLabel = new JLabel("Business Reports & Analysis");
        titleLabel.setFont(com.inventory.utils.ThemeConstants.FONT_TITLE);
        titleLabel.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        add(titleLabel, BorderLayout.NORTH);

        // Tabbed Pane Container
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        tabbedPane.setBackground(Color.WHITE);

        // Tab 1: Timeline
        tabbedPane.addTab("📋 Inventory Timeline Log", createTimelineTabPanel());

        // Tab 2: Dead Stock
        tabbedPane.addTab("☠️ Dead Stock Analysis", createDeadStockTabPanel());

        // Tab 3: Low Stock Alerts
        tabbedPane.addTab("🚨 Low Stock Alerts", createLowStockTabPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Initial Load
        refreshData();
    }

    /**
     * Creates Timeline Tab Panel.
     */
    private JPanel createTimelineTabPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] cols = {"Log ID", "Product", "Action", "Prev Stock", "New Stock", "Timestamp"};
        logTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        logTable = new JTable(logTableModel);
        com.inventory.utils.ThemeConstants.styleTable(logTable);

        // Adjust column sizes for log timeline
        if (logTable.getColumnModel().getColumnCount() >= 6) {
            logTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Log ID
            logTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Product
            logTable.getColumnModel().getColumn(2).setPreferredWidth(110); // Action
            logTable.getColumnModel().getColumn(3).setPreferredWidth(90);  // Prev Stock
            logTable.getColumnModel().getColumn(4).setPreferredWidth(90);  // New Stock
            logTable.getColumnModel().getColumn(5).setPreferredWidth(150); // Timestamp
        }

        JScrollPane scroll = new JScrollPane(logTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        panel.add(scroll, BorderLayout.CENTER);

        // Control
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ctrl.setBackground(Color.WHITE);
        JButton btnRefresh = new JButton("Refresh Timeline");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnRefresh);
        btnRefresh.addActionListener(e -> loadTimelineLogs());
        ctrl.add(btnRefresh);
        panel.add(ctrl, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates Dead Stock Tab Panel.
     */
    private JPanel createDeadStockTabPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Parameters Top Panel
        JPanel paramPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        paramPanel.setBackground(Color.WHITE);
        txtDaysThreshold = new JTextField("30", 5);
        com.inventory.utils.ThemeConstants.styleTextField(txtDaysThreshold);
        JButton btnAnalyze = new JButton("Analyze Dead Stock");
        com.inventory.utils.ThemeConstants.stylePrimaryButton(btnAnalyze);
        btnAnalyze.addActionListener(e -> runDeadStockAnalysis());

        JLabel lblThreshold = new JLabel("Sales inactivity threshold (in Days): ");
        lblThreshold.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblThreshold.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);

        paramPanel.add(lblThreshold);
        paramPanel.add(txtDaysThreshold);
        paramPanel.add(btnAnalyze);
        panel.add(paramPanel, BorderLayout.NORTH);

        // Results Table
        String[] cols = {"Product ID", "Product Name", "Category", "Current Stock", "Price"};
        deadStockModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        deadStockTable = new JTable(deadStockModel);
        com.inventory.utils.ThemeConstants.styleTable(deadStockTable);

        // Adjust column sizes for dead stock report
        if (deadStockTable.getColumnModel().getColumnCount() >= 5) {
            deadStockTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
            deadStockTable.getColumnModel().getColumn(1).setPreferredWidth(260); // Name
            deadStockTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Category
            deadStockTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Current Stock
            deadStockTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Price
        }

        JScrollPane scroll = new JScrollPane(deadStockTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Loads timeline logs into the table.
     */
    private void loadTimelineLogs() {
        logTableModel.setRowCount(0);
        try {
            List<InventoryLog> logs = inventoryService.getInventoryTimeline();
            for (InventoryLog log : logs) {
                // Try resolving product name
                String productDesc = "Deleted Product (ID: " + log.getProductId() + ")";
                if (log.getProductId() != null) {
                    Product p = productService.getProductById(log.getProductId());
                    if (p != null) {
                        productDesc = p.getName() + " (ID: " + p.getProductId() + ")";
                    }
                }

                logTableModel.addRow(new Object[]{
                        log.getLogId(),
                        productDesc,
                        log.getAction(),
                        log.getPreviousQuantity(),
                        log.getNewQuantity(),
                        log.getTimestamp() != null ? log.getTimestamp().toString() : "N/A"
                });
            }
            MainFrame.setStatus("Inventory logs loaded.");
        } catch (Exception e) {
            MainFrame.setStatus("Error loading timeline logs.");
        }
    }

    /**
     * Runs the dead stock algorithm and loads results.
     */
    private void runDeadStockAnalysis() {
        try {
            int days = Integer.parseInt(txtDaysThreshold.getText().trim());
            if (days <= 0) {
                JOptionPane.showMessageDialog(this, "Days threshold must be greater than zero.", "Format Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            deadStockModel.setRowCount(0);
            List<Product> results = inventoryService.getDeadStock(days);
            
            for (Product p : results) {
                deadStockModel.addRow(new Object[]{
                        p.getProductId(),
                        p.getName(),
                        p.getCategory(),
                        p.getQuantity(),
                        com.inventory.utils.ThemeConstants.formatRupee(p.getPrice())
                });
            }

            MainFrame.setStatus("Dead stock analysis completed for: " + days + " days.");
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No dead stock identified! All products have recorded sales within " + days + " days.", 
                        "Analysis Result", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number of days.", "Format Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            MainFrame.setStatus("Error running dead stock analysis.");
        }
    }

    /**
     * Creates Low Stock Tab Panel.
     */
    private JPanel createLowStockTabPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Product ID", "Product Name", "Category", "Quantity", "Min Stock", "Health Status"};
        lowStockModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        lowStockTable = new JTable(lowStockModel);
        com.inventory.utils.ThemeConstants.styleTable(lowStockTable);

        // Adjust column sizes for low stock report
        if (lowStockTable.getColumnModel().getColumnCount() >= 6) {
            lowStockTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
            lowStockTable.getColumnModel().getColumn(1).setPreferredWidth(260); // Name
            lowStockTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Category
            lowStockTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Quantity
            lowStockTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Min Stock
            lowStockTable.getColumnModel().getColumn(5).setPreferredWidth(120); // Health Status
        }

        JScrollPane scroll = new JScrollPane(lowStockTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ctrl.setBackground(Color.WHITE);
        JButton btnRefresh = new JButton("Refresh Alerts");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnRefresh);
        btnRefresh.addActionListener(e -> loadLowStockReport());
        ctrl.add(btnRefresh);
        panel.add(ctrl, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Loads low stock records into the tab table.
     */
    private void loadLowStockReport() {
        lowStockModel.setRowCount(0);
        try {
            List<Product> products = inventoryService.getLowStockProducts();
            for (Product p : products) {
                lowStockModel.addRow(new Object[]{
                        p.getProductId(),
                        p.getName(),
                        p.getCategory(),
                        p.getQuantity(),
                        p.getMinimumStock(),
                        inventoryService.getInventoryHealth(p)
                });
            }
        } catch (Exception e) {
            MainFrame.setStatus("Error loading low stock report.");
        }
    }

    /**
     * Refreshes all reports.
     */
    public void refreshData() {
        loadTimelineLogs();
        loadLowStockReport();
    }
}
