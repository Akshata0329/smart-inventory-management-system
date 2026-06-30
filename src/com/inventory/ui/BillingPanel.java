package com.inventory.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import com.inventory.model.Bill;
import com.inventory.model.BillItem;
import com.inventory.model.Customer;
import com.inventory.model.Product;
import com.inventory.service.BillingService;
import com.inventory.service.CustomerService;
import com.inventory.service.ProductService;
import com.inventory.service.ServiceException;
import com.inventory.utils.QRCodeUtil;

/**
 * Interactive Checkout Screen.
 * Allows adding products to a cart, entering customer info (or scanning a QR image),
 * computing GST (18%), and committing the bill with inventory updates.
 */
public class BillingPanel extends JPanel {

    private final MainFrame mainFrame;
    private final BillingService billingService;
    private final ProductService productService;
    private final CustomerService customerService;

    // State Variables
    private Customer activeCustomer = null;
    private final List<CartItem> cartItems = new ArrayList<>();

    // UI Fields - Customer
    private JTextField txtCustPhone;
    private JLabel lblCustNameValue;
    private JLabel lblCustPointsValue;
    private JCheckBox chkGuest;

    // UI Fields - Product Cart Add
    private JTextField txtProdId;
    private JLabel lblProdNameValue;
    private JLabel lblProdStockValue;
    private JTextField txtQtyToBuy;
    private Product activeProduct = null;

    // UI Fields - Cart Table & Summary
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel lblSubtotal;
    private JLabel lblGst;
    private JLabel lblGrandTotal;

    // Constant GST Rate (18%)
    private static final double GST_RATE = 0.18;

    public BillingPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.billingService = mainFrame.getBillingService();
        this.productService = mainFrame.getProductService();
        this.customerService = mainFrame.getCustomerService();

        setLayout(new BorderLayout(15, 15));
        setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel titleLabel = new JLabel("Checkout Counter");
        titleLabel.setFont(com.inventory.utils.ThemeConstants.FONT_TITLE);
        titleLabel.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        add(titleLabel, BorderLayout.NORTH);

        // Grid container for Top Sections (Customer Detail & Product Add)
        JPanel topGridPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        topGridPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        
        // 1. Customer Section Panel
        topGridPanel.add(createCustomerPanel());

        // 2. Product Add Section Panel
        topGridPanel.add(createProductSelectorPanel());

        // Add top Grid to a North flow panel container
        JPanel northPanel = new JPanel(new BorderLayout(5, 5));
        northPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        northPanel.add(topGridPanel, BorderLayout.CENTER);
        add(northPanel, BorderLayout.CENTER);

        // South Panel: Cart JTable & Invoice Details
        JPanel southPanel = new JPanel(new BorderLayout(15, 15));
        southPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        southPanel.setPreferredSize(new Dimension(0, 320));
        
        // JTable for Cart Items
        String[] cols = {"Product ID", "Product Name", "Unit Price", "Qty", "Subtotal"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        cartTable = new JTable(tableModel);
        com.inventory.utils.ThemeConstants.styleTable(cartTable);

        // Configure column sizes to prioritize readability of cart item names
        if (cartTable.getColumnModel().getColumnCount() >= 5) {
            cartTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
            cartTable.getColumnModel().getColumn(1).setPreferredWidth(210); // Name
            cartTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Unit Price
            cartTable.getColumnModel().getColumn(3).setPreferredWidth(70);  // Qty
            cartTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Subtotal
        }
        
        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        southPanel.add(scrollPane, BorderLayout.CENTER);

        // Cart Summaries & Checkout actions Panel
        JPanel checkoutControlsPanel = new JPanel(new BorderLayout(10, 15));
        checkoutControlsPanel.setBackground(Color.WHITE);
        checkoutControlsPanel.setPreferredSize(new Dimension(270, 0));
        checkoutControlsPanel.setBorder(com.inventory.utils.ThemeConstants.BORDER_CARD);

        // Summary details
        JPanel sumPanel = new JPanel(new GridLayout(3, 2, 5, 8));
        sumPanel.setBackground(Color.WHITE);
        
        JLabel lblSub = new JLabel("Subtotal:");
        lblSub.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        lblSub.setForeground(com.inventory.utils.ThemeConstants.TEXT_MUTED);
        sumPanel.add(lblSub);
        lblSubtotal = new JLabel("₹0.00", SwingConstants.RIGHT);
        lblSubtotal.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblSubtotal.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        sumPanel.add(lblSubtotal);

        JLabel lblGstTag = new JLabel("GST (18%):");
        lblGstTag.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        lblGstTag.setForeground(com.inventory.utils.ThemeConstants.TEXT_MUTED);
        sumPanel.add(lblGstTag);
        lblGst = new JLabel("₹0.00", SwingConstants.RIGHT);
        lblGst.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblGst.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        sumPanel.add(lblGst);

        JLabel lblTotalTag = new JLabel("Grand Total:");
        lblTotalTag.setFont(com.inventory.utils.ThemeConstants.FONT_SUBTITLE);
        lblTotalTag.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        sumPanel.add(lblTotalTag);
        lblGrandTotal = new JLabel("₹0.00", SwingConstants.RIGHT);
        lblGrandTotal.setFont(com.inventory.utils.ThemeConstants.FONT_SUBTITLE);
        lblGrandTotal.setForeground(com.inventory.utils.ThemeConstants.COLOR_SUCCESS);
        sumPanel.add(lblGrandTotal);

        checkoutControlsPanel.add(sumPanel, BorderLayout.NORTH);

        // Buttons Panel
        JPanel actionButtonPanel = new JPanel(new GridLayout(3, 1, 0, 8));
        actionButtonPanel.setBackground(Color.WHITE);
        
        JButton btnSubmit = new JButton("Complete Checkout");
        com.inventory.utils.ThemeConstants.styleSuccessButton(btnSubmit);
        btnSubmit.addActionListener(e -> completeCheckout());

        JButton btnRemoveItem = new JButton("🗑️ Remove Selected");
        com.inventory.utils.ThemeConstants.styleDangerButton(btnRemoveItem);
        btnRemoveItem.addActionListener(e -> removeSelectedCartItem());

        JButton btnClearCart = new JButton("Clear Cart");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnClearCart);
        btnClearCart.addActionListener(e -> clearCart());

        actionButtonPanel.add(btnSubmit);
        actionButtonPanel.add(btnRemoveItem);
        actionButtonPanel.add(btnClearCart);
        
        checkoutControlsPanel.add(actionButtonPanel, BorderLayout.SOUTH);
        southPanel.add(checkoutControlsPanel, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);
    }

    /**
     * Builds Customer Details Panel UI.
     */
    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        
        javax.swing.border.TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                "Customer Verification",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                com.inventory.utils.ThemeConstants.FONT_SUBTITLE,
                com.inventory.utils.ThemeConstants.TEXT_DARK
        );
        panel.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCustPhone = new JTextField(10);
        com.inventory.utils.ThemeConstants.styleTextField(txtCustPhone);
        
        JButton btnLoad = new JButton("Load");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnLoad);
        btnLoad.addActionListener(e -> loadCustomerByPhone());
        
        chkGuest = new JCheckBox("Guest Checkout");
        chkGuest.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        chkGuest.setBackground(Color.WHITE);
        chkGuest.addActionListener(e -> handleGuestCheckboxToggle());

        JButton btnExpress = new JButton("⚡ Express Bill (Scan QR)");
        com.inventory.utils.ThemeConstants.stylePrimaryButton(btnExpress);
        btnExpress.addActionListener(e -> performExpressQRScan());

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createFormLabel("Phone:"), gbc);
        
        JPanel lookupRow = new JPanel(new BorderLayout(5, 0));
        lookupRow.setBackground(Color.WHITE);
        lookupRow.add(txtCustPhone, BorderLayout.CENTER);
        lookupRow.add(btnLoad, BorderLayout.EAST);
        
        gbc.gridx = 1;
        panel.add(lookupRow, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(chkGuest, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createFormLabel("Name:"), gbc);
        lblCustNameValue = new JLabel("Guest / Unknown");
        lblCustNameValue.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblCustNameValue.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        gbc.gridx = 1;
        panel.add(lblCustNameValue, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createFormLabel("Loyalty Pts:"), gbc);
        lblCustPointsValue = new JLabel("0");
        lblCustPointsValue.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblCustPointsValue.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        gbc.gridx = 1;
        panel.add(lblCustPointsValue, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 8, 6, 8);
        panel.add(btnExpress, gbc);

        return panel;
    }

    /**
     * Builds Product Add/Selector UI.
     */
    private JPanel createProductSelectorPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        javax.swing.border.TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                "Add Item to Cart",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                com.inventory.utils.ThemeConstants.FONT_SUBTITLE,
                com.inventory.utils.ThemeConstants.TEXT_DARK
        );
        panel.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtProdId = new JTextField(8);
        com.inventory.utils.ThemeConstants.styleTextField(txtProdId);
        
        JButton btnFindProd = new JButton("Find");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnFindProd);
        btnFindProd.addActionListener(e -> findProductById());

        lblProdNameValue = new JLabel("-");
        lblProdNameValue.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblProdNameValue.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        
        lblProdStockValue = new JLabel("0");
        lblProdStockValue.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblProdStockValue.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);

        txtQtyToBuy = new JTextField(8);
        com.inventory.utils.ThemeConstants.styleTextField(txtQtyToBuy);
        
        JButton btnAddCart = new JButton("+ Add to Cart");
        com.inventory.utils.ThemeConstants.stylePrimaryButton(btnAddCart);
        btnAddCart.addActionListener(e -> addProductToCart());

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createFormLabel("Product ID:"), gbc);
        
        JPanel lookupRow = new JPanel(new BorderLayout(5, 0));
        lookupRow.setBackground(Color.WHITE);
        lookupRow.add(txtProdId, BorderLayout.CENTER);
        lookupRow.add(btnFindProd, BorderLayout.EAST);
        
        gbc.gridx = 1;
        panel.add(lookupRow, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createFormLabel("Product Name:"), gbc);
        gbc.gridx = 1;
        panel.add(lblProdNameValue, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createFormLabel("Available Stock:"), gbc);
        gbc.gridx = 1;
        panel.add(lblProdStockValue, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createFormLabel("Quantity to Buy:"), gbc);
        gbc.gridx = 1;
        panel.add(txtQtyToBuy, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 8, 6, 8);
        panel.add(btnAddCart, gbc);

        return panel;
    }

    /**
     * Loads customer profile by phone lookup.
     */
    private void loadCustomerByPhone() {
        String phone = txtCustPhone.getText().trim();
        if (phone.isEmpty()) {
            return;
        }
        Customer customer = customerService.getCustomerByPhone(phone);
        if (customer != null) {
            activeCustomer = customer;
            chkGuest.setSelected(false);
            lblCustNameValue.setText(customer.getName());
            lblCustPointsValue.setText(String.valueOf(customer.getLoyaltyPoints()));
            MainFrame.setStatus("Customer Loaded: " + customer.getName());
        } else {
            activeCustomer = null;
            lblCustNameValue.setText("Not Found");
            lblCustPointsValue.setText("0");
            JOptionPane.showMessageDialog(this, "No customer found with phone: " + phone + "\nPlease register them first or select Guest Checkout.", 
                    "Not Found", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Toggles guest checkout mode.
     */
    private void handleGuestCheckboxToggle() {
        if (chkGuest.isSelected()) {
            activeCustomer = null;
            txtCustPhone.setText("");
            txtCustPhone.setEnabled(false);
            lblCustNameValue.setText("Guest Checkout");
            lblCustPointsValue.setText("0");
            MainFrame.setStatus("Guest checkout selected");
        } else {
            txtCustPhone.setEnabled(true);
            lblCustNameValue.setText("Guest / Unknown");
            MainFrame.setStatus("Customer phone login mode enabled");
        }
    }

    /**
     * Prompts file chooser to scan/decode customer details from a QR image.
     */
    private void performExpressQRScan() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Customer QR Code Image");
        fileChooser.setFileFilter(new FileNameExtensionFilter("QR Images (*.png, *.jpg)", "png", "jpg"));
        
        // Default to project root or subdirectory
        fileChooser.setCurrentDirectory(new File("qrcodes"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File qrFile = fileChooser.getSelectedFile();
            try {
                // Decode QR
                String decodedToken = QRCodeUtil.decodeQRCode(qrFile);
                if (decodedToken != null && !decodedToken.isEmpty()) {
                    // QR content is saved as QR_CUST_ID, e.g. "QR_CUST_1" or "QR-JOHN-1"
                    Customer customer = customerService.getCustomerByQRCode(decodedToken);
                    if (customer != null) {
                        activeCustomer = customer;
                        chkGuest.setSelected(false);
                        txtCustPhone.setText(customer.getPhone());
                        lblCustNameValue.setText(customer.getName());
                        lblCustPointsValue.setText(String.valueOf(customer.getLoyaltyPoints()));
                        
                        JOptionPane.showMessageDialog(this, 
                                "Welcome back, " + customer.getName() + "!\nLoyalty Points: " + customer.getLoyaltyPoints(), 
                                "Express Check-In Successful", JOptionPane.INFORMATION_MESSAGE);
                        MainFrame.setStatus("Express billing customer loaded");
                    } else {
                        JOptionPane.showMessageDialog(this, "QR Code decoded (" + decodedToken + ") but no matching customer found in database.", 
                                "Customer Not Found", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to decode QR code token from image.", "Decode Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error scanning QR Image: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Queries product details for the cart.
     */
    private void findProductById() {
        try {
            int prodId = Integer.parseInt(txtProdId.getText().trim());
            Product product = productService.getProductById(prodId);
            if (product != null) {
                activeProduct = product;
                lblProdNameValue.setText(product.getName());
                lblProdStockValue.setText(String.valueOf(product.getQuantity()));
                txtQtyToBuy.setText("1");
                MainFrame.setStatus("Product found: " + product.getName());
            } else {
                activeProduct = null;
                lblProdNameValue.setText("Not Found");
                lblProdStockValue.setText("0");
                txtQtyToBuy.setText("");
                MainFrame.setStatus("Product not found");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric Product ID.", "Format Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Adds the selected active product and quantity to the cart.
     */
    private void addProductToCart() {
        if (activeProduct == null) {
            JOptionPane.showMessageDialog(this, "Please find and select a product first.", "Select Product", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int qtyToBuy = Integer.parseInt(txtQtyToBuy.getText().trim());
            if (qtyToBuy <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.", "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (activeProduct.getQuantity() < qtyToBuy) {
                JOptionPane.showMessageDialog(this, "Insufficient stock. Only " + activeProduct.getQuantity() + " available.", 
                        "Stock Shortfall", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Check if item already in cart, if so, update quantity
            boolean exists = false;
            for (CartItem ci : cartItems) {
                if (ci.getProduct().getProductId() == activeProduct.getProductId()) {
                    int combinedQty = ci.getQuantity() + qtyToBuy;
                    if (activeProduct.getQuantity() < combinedQty) {
                        JOptionPane.showMessageDialog(this, "Cannot add more. Combined cart quantity (" + combinedQty + ") exceeds available stock.", 
                                "Stock Shortfall", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    ci.setQuantity(combinedQty);
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                cartItems.add(new CartItem(activeProduct, qtyToBuy));
            }

            refreshCartTable();
            clearProductSelection();
            MainFrame.setStatus("Item added to cart");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric quantity.", "Format Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Refreshes the Cart JTable rows and calculates totals.
     */
    private void refreshCartTable() {
        tableModel.setRowCount(0);
        double subtotal = 0.0;
        
        for (CartItem item : cartItems) {
            double total = item.getProduct().getPrice() * item.getQuantity();
            subtotal += total;
            tableModel.addRow(new Object[]{
                    item.getProduct().getProductId(),
                    item.getProduct().getName(),
                    com.inventory.utils.ThemeConstants.formatRupee(item.getProduct().getPrice()),
                    item.getQuantity(),
                    com.inventory.utils.ThemeConstants.formatRupee(total)
            });
        }

        double gst = subtotal * GST_RATE;
        double grandTotal = subtotal + gst;

        lblSubtotal.setText(com.inventory.utils.ThemeConstants.formatRupee(subtotal));
        lblGst.setText(com.inventory.utils.ThemeConstants.formatRupee(gst));
        lblGrandTotal.setText(com.inventory.utils.ThemeConstants.formatRupee(grandTotal));
    }

    /**
     * Removes selected item in cart.
     */
    private void removeSelectedCartItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an item in the cart to remove.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        cartItems.remove(selectedRow);
        refreshCartTable();
        MainFrame.setStatus("Cart item removed");
    }

    /**
     * Clears cart.
     */
    private void clearCart() {
        cartItems.clear();
        refreshCartTable();
        MainFrame.setStatus("Cart cleared");
    }

    /**
     * Complete checkout and save bill.
     */
    private void completeCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cannot complete checkout with empty cart.", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (activeCustomer == null && !chkGuest.isSelected()) {
            JOptionPane.showMessageDialog(this, "Please verify a customer or check Guest Checkout.", "Customer Validation Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Calculate final totals
        double subtotal = 0.0;
        for (CartItem item : cartItems) {
            subtotal += item.getProduct().getPrice() * item.getQuantity();
        }
        double gst = subtotal * GST_RATE;
        double grandTotal = subtotal + gst;

        try {
            Integer custId = (activeCustomer != null) ? activeCustomer.getCustomerId() : null;
            Bill bill = new Bill(custId, new Timestamp(System.currentTimeMillis()), grandTotal, gst);

            List<BillItem> billItems = new ArrayList<>();
            for (CartItem ci : cartItems) {
                // bill_id will be linked in service layer transaction
                billItems.add(new BillItem(0, ci.getProduct().getProductId(), ci.getQuantity(), ci.getProduct().getPrice()));
            }

            boolean checkoutSuccess = billingService.checkout(bill, billItems);
            if (checkoutSuccess) {
                // Clear fields
                clearCart();
                clearCustomerSelection();
                clearProductSelection();
                MainFrame.setStatus("Billing Completed");
                
                // Automatically refresh Dashboard, Products, and Reports views
                mainFrame.refreshDataViews();
                
                JOptionPane.showMessageDialog(this, 
                        String.format("Bill #%d generated successfully!\nGrand Total: %s (includes %s GST)", 
                                bill.getBillId(), 
                                com.inventory.utils.ThemeConstants.formatRupee(grandTotal), 
                                com.inventory.utils.ThemeConstants.formatRupee(gst)), 
                        "Bill Generated", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (ServiceException ex) {
            JOptionPane.showMessageDialog(this, "Checkout Failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            MainFrame.setStatus("Billing failed: stock/validation error");
        }
    }

    private void clearProductSelection() {
        activeProduct = null;
        txtProdId.setText("");
        lblProdNameValue.setText("-");
        lblProdStockValue.setText("0");
        txtQtyToBuy.setText("");
    }

    private void clearCustomerSelection() {
        activeCustomer = null;
        txtCustPhone.setText("");
        lblCustNameValue.setText("Guest / Unknown");
        lblCustPointsValue.setText("0");
        chkGuest.setSelected(false);
        txtCustPhone.setEnabled(true);
    }

    /**
     * Inner helper class representing a product and checkout quantity.
     */
    private static class CartItem {
        private final Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        label.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        return label;
    }
}
