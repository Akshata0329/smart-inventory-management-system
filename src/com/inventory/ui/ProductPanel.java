package com.inventory.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import com.inventory.model.Product;
import com.inventory.service.InventoryService;
import com.inventory.service.ProductService;
import com.inventory.service.ServiceException;

/**
 * Panel for managing products.
 * Provides JTable listing, search, and Dialogs for CRUD operations.
 */
public class ProductPanel extends JPanel {

    private final MainFrame mainFrame;
    private final ProductService productService;
    private final InventoryService inventoryService;

    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JLabel lblLowStockAlert;

    public ProductPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.productService = mainFrame.getProductService();
        this.inventoryService = mainFrame.getInventoryService();

        setLayout(new BorderLayout(15, 15));
        setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Panel: Header & Search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        
        JLabel titleLabel = new JLabel("Product Inventory");
        titleLabel.setFont(com.inventory.utils.ThemeConstants.FONT_TITLE);
        titleLabel.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        topPanel.add(titleLabel, BorderLayout.WEST);

        // Search Bar Area
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        txtSearch = new JTextField(20);
        com.inventory.utils.ThemeConstants.styleTextField(txtSearch);
        
        JButton btnSearch = new JButton("Search");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnSearch);
        btnSearch.addActionListener(e -> performSearch());
        
        JButton btnClear = new JButton("Clear");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnClear);
        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            loadProducts();
        });

        JLabel lblSearch = new JLabel("Search: ");
        lblSearch.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblSearch.setForeground(com.inventory.utils.ThemeConstants.TEXT_MUTED);

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);
        topPanel.add(searchPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Products JTable
        String[] columnNames = {"Product ID", "Name", "Category", "Price", "Quantity", "Min Stock", "Health Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only cells
            }
        };

        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        com.inventory.utils.ThemeConstants.styleTable(productTable);

        // Configure column sizes to prioritize readability of product names
        if (productTable.getColumnModel().getColumnCount() >= 7) {
            productTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Product ID
            productTable.getColumnModel().getColumn(1).setPreferredWidth(260); // Name
            productTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Category
            productTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Price
            productTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Quantity
            productTable.getColumnModel().getColumn(5).setPreferredWidth(90);  // Min Stock
            productTable.getColumnModel().getColumn(6).setPreferredWidth(120); // Health Status
        }

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240))); // Slate 200
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel: Control Buttons & Status Alert
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        
        JButton btnAdd = new JButton("+ Add Product");
        com.inventory.utils.ThemeConstants.stylePrimaryButton(btnAdd);
        
        JButton btnUpdate = new JButton("✏️ Edit Product");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnUpdate);
        
        JButton btnDelete = new JButton("🗑️ Delete Product");
        com.inventory.utils.ThemeConstants.styleDangerButton(btnDelete);
        
        JButton btnRefresh = new JButton("🔄 Refresh");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnRefresh);

        btnAdd.addActionListener(e -> showProductDialog(null));
        btnUpdate.addActionListener(e -> handleUpdateAction());
        btnDelete.addActionListener(e -> handleDeleteAction());
        btnRefresh.addActionListener(e -> loadProducts());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        bottomPanel.add(buttonPanel, BorderLayout.WEST);

        // Low stock summary indicator
        lblLowStockAlert = new JLabel("Low Stock Items: 0");
        lblLowStockAlert.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblLowStockAlert.setForeground(com.inventory.utils.ThemeConstants.COLOR_DANGER);
        lblLowStockAlert.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        bottomPanel.add(lblLowStockAlert, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Initial Load
        loadProducts();
    }

    /**
     * Loads product records from the service layer into the JTable.
     */
    public void loadProducts() {
        tableModel.setRowCount(0);
        try {
            List<Product> products = productService.getAllProducts();
            int lowStockCount = 0;
            for (Product p : products) {
                String health = inventoryService.getInventoryHealth(p);
                if ("Warning".equals(health) || "Critical".equals(health)) {
                    lowStockCount++;
                }
                tableModel.addRow(new Object[]{
                        p.getProductId(),
                        p.getName(),
                        p.getCategory(),
                        com.inventory.utils.ThemeConstants.formatRupee(p.getPrice()),
                        p.getQuantity(),
                        p.getMinimumStock(),
                        health
                });
            }
            lblLowStockAlert.setText("Low Stock Items: " + lowStockCount);
            MainFrame.setStatus("Products Loaded successfully.");
        } catch (Exception e) {
            MainFrame.setStatus("Error loading products - check database connection");
        }
    }

    /**
     * Filters the products table to only show items below the low stock warning/critical threshold.
     */
    public void filterLowStockOnly() {
        tableModel.setRowCount(0);
        try {
            List<Product> products = productService.getAllProducts();
            int lowStockCount = 0;
            for (Product p : products) {
                String health = inventoryService.getInventoryHealth(p);
                if ("Warning".equals(health) || "Critical".equals(health)) {
                    lowStockCount++;
                    tableModel.addRow(new Object[]{
                            p.getProductId(),
                            p.getName(),
                            p.getCategory(),
                            com.inventory.utils.ThemeConstants.formatRupee(p.getPrice()),
                            p.getQuantity(),
                            p.getMinimumStock(),
                            health
                    });
                }
            }
            lblLowStockAlert.setText("Low Stock Items: " + lowStockCount);
            txtSearch.setText(""); // Reset search field for clarity
            MainFrame.setStatus("Filtered showing only low stock products.");
        } catch (Exception e) {
            MainFrame.setStatus("Error filtering products - check database connection");
        }
    }

    /**
     * Searches products using search keyword.
     */
    private void performSearch() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a product name or category to search.", "Empty Search", JOptionPane.WARNING_MESSAGE);
            loadProducts();
            return;
        }
        tableModel.setRowCount(0);
        try {
            List<Product> results = productService.searchProducts(keyword);
            for (Product p : results) {
                String health = inventoryService.getInventoryHealth(p);
                tableModel.addRow(new Object[]{
                        p.getProductId(),
                        p.getName(),
                        p.getCategory(),
                        com.inventory.utils.ThemeConstants.formatRupee(p.getPrice()),
                        p.getQuantity(),
                        p.getMinimumStock(),
                        health
                });
            }
            MainFrame.setStatus("Search completed for: " + keyword);
        } catch (Exception e) {
            MainFrame.setStatus("Error running search query");
        }
    }

    /**
     * Handles product update button action.
     */
    private void handleUpdateAction() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int productId = (int) productTable.getValueAt(selectedRow, 0);
        Product product = productService.getProductById(productId);
        if (product != null) {
            showProductDialog(product);
        }
    }

    /**
     * Handles product delete action.
     */
    private void handleDeleteAction() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int productId = (int) productTable.getValueAt(selectedRow, 0);
        String name = (String) productTable.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete product '" + name + "'?\nThis will clear its references in future billing transactions.", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = productService.deleteProduct(productId);
            if (deleted) {
                MainFrame.setStatus("Product deleted");
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete product.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Displays a Dialog window to add or update product fields.
     */
    public void showProductDialog(Product product) {
        boolean isEdit = (product != null);
        JDialog dialog = new JDialog(mainFrame, isEdit ? "Update Product Details" : "Add New Product", true);
        dialog.setSize(350, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        dialog.getContentPane().setBackground(Color.WHITE);

        // Form Fields
        JTextField txtName = new JTextField(15);
        JTextField txtCategory = new JTextField(15);
        JTextField txtPrice = new JTextField(15);
        JTextField txtQuantity = new JTextField(15);
        JTextField txtMinStock = new JTextField(15);

        txtName.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        txtName.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        
        txtCategory.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        txtCategory.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        
        txtPrice.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        txtPrice.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        
        txtQuantity.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        txtQuantity.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        
        txtMinStock.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        txtMinStock.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);

        // Populate if edit
        if (isEdit) {
            txtName.setText(product.getName());
            txtCategory.setText(product.getCategory());
            txtPrice.setText(String.valueOf(product.getPrice()));
            txtQuantity.setText(String.valueOf(product.getQuantity()));
            txtMinStock.setText(String.valueOf(product.getMinimumStock()));
        }

        // Add to dialog layout
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(createDialogLabel("Product Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(createDialogLabel("Category:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtCategory, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(createDialogLabel("Price (₹):"), gbc);
        gbc.gridx = 1;
        dialog.add(txtPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(createDialogLabel("Stock Quantity:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtQuantity, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(createDialogLabel("Min Stock Alert:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtMinStock, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        JButton btnSave = new JButton("Save");
        com.inventory.utils.ThemeConstants.stylePrimaryButton(btnSave);
        JButton btnCancel = new JButton("Cancel");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnCancel);
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        btnSave.addActionListener(e -> {
            // Reset borders to standard look and feel border
            javax.swing.border.Border defaultBorder = javax.swing.UIManager.getBorder("TextField.border");
            txtName.setBorder(defaultBorder);
            txtCategory.setBorder(defaultBorder);
            txtPrice.setBorder(defaultBorder);
            txtQuantity.setBorder(defaultBorder);
            txtMinStock.setBorder(defaultBorder);

            String name = txtName.getText().trim();
            String category = txtCategory.getText().trim();
            String priceStr = txtPrice.getText().trim();
            String qtyStr = txtQuantity.getText().trim();
            String minStockStr = txtMinStock.getText().trim();

            // 1. Validate Product Name
            if (name.isEmpty() || name.length() < 3 || name.length() > 50) {
                txtName.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Product Name must be between 3 and 50 characters (cannot be only spaces or empty).", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (name.contains("'") || name.contains("\"") || name.contains(";") || name.contains("--")) {
                txtName.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Product Name contains invalid special SQL characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 2. Validate Category
            if (category.isEmpty() || category.length() > 50) {
                txtCategory.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Category cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (category.contains("'") || category.contains("\"") || category.contains(";") || category.contains("--")) {
                txtCategory.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Category contains invalid special SQL characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Validate Price
            if (!priceStr.matches("^[0-9]+(\\.[0-9]{1,2})?$")) {
                txtPrice.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Price must be a valid positive number with at most 2 decimal places (no letters allowed).", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            double price = 0.0;
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) {
                    txtPrice.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                    JOptionPane.showMessageDialog(dialog, "Price must be greater than 0.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                txtPrice.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Price must be a valid decimal number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 4. Validate Quantity
            if (!qtyStr.matches("^[0-9]+$")) {
                txtQuantity.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Quantity must be an integer and cannot be negative.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int quantity = Integer.parseInt(qtyStr);

            // 5. Validate Minimum Stock
            if (!minStockStr.matches("^[0-9]+$")) {
                txtMinStock.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Minimum Stock must be an integer and cannot be negative.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int minStock = Integer.parseInt(minStockStr);

            // 6. Validate that Minimum Stock threshold does not exceed quantity on new products
            if (!isEdit && minStock > quantity) {
                txtMinStock.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Minimum stock alert threshold cannot exceed initial available quantity for new products.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                if (isEdit) {
                    product.setName(name);
                    product.setCategory(category);
                    product.setPrice(price);
                    product.setQuantity(quantity);
                    product.setMinimumStock(minStock);
                    
                    productService.updateProduct(product);
                    MainFrame.setStatus("Product Updated");
                } else {
                    Product newProd = new Product(name, category, price, quantity, minStock);
                    productService.addProduct(newProd);
                    MainFrame.setStatus("Product Added");
                }
                
                dialog.dispose();
                loadProducts();
            } catch (ServiceException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        dialog.add(btnPanel, gbc);

        dialog.setVisible(true);
    }

    private JLabel createDialogLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        label.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        return label;
    }
}
