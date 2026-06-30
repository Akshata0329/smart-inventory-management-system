package com.inventory.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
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
import com.inventory.model.Customer;
import com.inventory.model.Bill;
import com.inventory.service.CustomerService;
import com.inventory.service.ServiceException;
import com.inventory.utils.QRCodeUtil;

/**
 * Panel for managing Customer details and purchase histories.
 * Connects with CustomerService and provides QR generation hooks.
 */
public class CustomerPanel extends JPanel {

    private final MainFrame mainFrame;
    private final CustomerService customerService;

    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;

    public CustomerPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.customerService = mainFrame.getCustomerService();

        setLayout(new BorderLayout(15, 15));
        setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Panel: Header & Search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        
        JLabel titleLabel = new JLabel("Customer Directory");
        titleLabel.setFont(com.inventory.utils.ThemeConstants.FONT_TITLE);
        titleLabel.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        topPanel.add(titleLabel, BorderLayout.WEST);

        // Search Bar Area
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        txtSearch = new JTextField(15);
        com.inventory.utils.ThemeConstants.styleTextField(txtSearch);
        
        JButton btnSearch = new JButton("Search Phone");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnSearch);
        btnSearch.addActionListener(e -> performSearch());
        
        JButton btnClear = new JButton("Clear");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnClear);
        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            loadCustomers();
        });

        JLabel lblSearch = new JLabel("Search Phone: ");
        lblSearch.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        lblSearch.setForeground(com.inventory.utils.ThemeConstants.TEXT_MUTED);

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);
        topPanel.add(searchPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Customers JTable
        String[] columnNames = {"Customer ID", "Name", "Phone", "Loyalty Points", "QR Code Token"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        com.inventory.utils.ThemeConstants.styleTable(customerTable);

        // Configure column sizes to prioritize readability of customer details
        if (customerTable.getColumnModel().getColumnCount() >= 5) {
            customerTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
            customerTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Name
            customerTable.getColumnModel().getColumn(2).setPreferredWidth(130); // Phone
            customerTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Loyalty Points
            customerTable.getColumnModel().getColumn(4).setPreferredWidth(150); // QR Code Token
        }

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240))); // Slate 200
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel: Control Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(com.inventory.utils.ThemeConstants.CONTENT_BG);
        
        JButton btnAdd = new JButton("+ Add Customer");
        com.inventory.utils.ThemeConstants.stylePrimaryButton(btnAdd);
        
        JButton btnUpdate = new JButton("✏️ Update Profile");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnUpdate);
        
        JButton btnHistory = new JButton("📋 Purchase History");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnHistory);
        
        JButton btnQR = new JButton("🖼️ Generate QR");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnQR);
        
        JButton btnRefresh = new JButton("🔄 Refresh");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnRefresh);

        btnAdd.addActionListener(e -> showCustomerDialog(null));
        btnUpdate.addActionListener(e -> handleUpdateAction());
        btnHistory.addActionListener(e -> handleHistoryAction());
        btnQR.addActionListener(e -> handleQRAction());
        btnRefresh.addActionListener(e -> loadCustomers());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnHistory);
        buttonPanel.add(btnQR);
        buttonPanel.add(btnRefresh);

        add(buttonPanel, BorderLayout.SOUTH);

        // Initial Load
        loadCustomers();
    }

    /**
     * Loads customers from the database.
     */
    public void loadCustomers() {
        tableModel.setRowCount(0);
        try {
            List<Customer> customers = customerService.getAllCustomers();
            for (Customer c : customers) {
                tableModel.addRow(new Object[]{
                        c.getCustomerId(),
                        c.getName(),
                        c.getPhone(),
                        c.getLoyaltyPoints(),
                        c.getQrCode()
                });
            }
            MainFrame.setStatus("Customers loaded successfully.");
        } catch (Exception e) {
            MainFrame.setStatus("Error loading customers.");
        }
    }

    /**
     * Searches customers by phone number.
     */
    private void performSearch() {
        String phone = txtSearch.getText().trim();
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a phone number to search.", "Empty Search", JOptionPane.WARNING_MESSAGE);
            loadCustomers();
            return;
        }
        tableModel.setRowCount(0);
        try {
            Customer c = customerService.getCustomerByPhone(phone);
            if (c != null) {
                tableModel.addRow(new Object[]{
                        c.getCustomerId(),
                        c.getName(),
                        c.getPhone(),
                        c.getLoyaltyPoints(),
                        c.getQrCode()
                });
                MainFrame.setStatus("Customer found.");
            } else {
                MainFrame.setStatus("No customer found with phone: " + phone);
            }
        } catch (Exception e) {
            MainFrame.setStatus("Error searching customer.");
        }
    }

    /**
     * Updates selected customer details.
     */
    private void handleUpdateAction() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int customerId = (int) customerTable.getValueAt(selectedRow, 0);
        Customer customer = customerService.getCustomerById(customerId);
        if (customer != null) {
            showCustomerDialog(customer);
        }
    }

    /**
     * Displays a dialog showing customer bill history.
     */
    private void handleHistoryAction() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer to view history.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int customerId = (int) customerTable.getValueAt(selectedRow, 0);
        String customerName = (String) customerTable.getValueAt(selectedRow, 1);

        try {
            List<Bill> bills = customerService.getCustomerPurchaseHistory(customerId);
            
            JDialog historyDialog = new JDialog(mainFrame, "Purchase History - " + customerName, true);
            historyDialog.setSize(500, 350);
            historyDialog.setLocationRelativeTo(this);
            historyDialog.setLayout(new BorderLayout(5, 5));
            historyDialog.getContentPane().setBackground(Color.WHITE);

            String[] cols = {"Bill ID", "Date", "Total Amount", "GST"};
            DefaultTableModel model = new DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int col) { return false; }
            };

            JTable histTable = new JTable(model);
            com.inventory.utils.ThemeConstants.styleTable(histTable);
            for (Bill b : bills) {
                model.addRow(new Object[]{
                        b.getBillId(),
                        b.getBillDate() != null ? b.getBillDate().toString() : "N/A",
                        com.inventory.utils.ThemeConstants.formatRupee(b.getTotalAmount()),
                        com.inventory.utils.ThemeConstants.formatRupee(b.getGst())
                });
            }

            JScrollPane scrollPane = new JScrollPane(histTable);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
            historyDialog.add(scrollPane, BorderLayout.CENTER);
            
            JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
            closePanel.setBackground(Color.WHITE);
            JButton btnClose = new JButton("Close");
            com.inventory.utils.ThemeConstants.styleSecondaryButton(btnClose);
            btnClose.addActionListener(e -> historyDialog.dispose());
            closePanel.add(btnClose);
            historyDialog.add(closePanel, BorderLayout.SOUTH);

            historyDialog.setVisible(true);
        } catch (Exception e) {
            MainFrame.setStatus("Error displaying purchase history.");
        }
    }

    /**
     * Triggers QR code generation for the selected customer.
     */
    private void handleQRAction() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer to generate QR code.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int customerId = (int) customerTable.getValueAt(selectedRow, 0);
        Customer customer = customerService.getCustomerById(customerId);
        if (customer != null) {
            try {
                boolean success = QRCodeUtil.generateCustomerQRCode(customer);
                if (success) {
                    // Update customer record with QR code token
                    customer.setQrCode("QR_CUST_" + customer.getCustomerId());
                    customerService.updateCustomer(customer);
                    loadCustomers();
                    
                    JOptionPane.showMessageDialog(this, 
                            "QR Code generated successfully for " + customer.getName() + ".\nSaved to: qrcodes/cust_" + customer.getCustomerId() + ".png", 
                            "QR Generated", JOptionPane.INFORMATION_MESSAGE);
                    MainFrame.setStatus("Customer QR generated");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to generate QR Code. Verify ZXing libraries.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error generating QR Code: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void showCustomerDialog(Customer customer) {
        boolean isEdit = (customer != null);
        JDialog dialog = new JDialog(mainFrame, isEdit ? "Update Customer Profile" : "Register Customer", true);
        dialog.setSize(320, 220);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField(15);
        JTextField txtPhone = new JTextField(15);
        txtName.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        txtName.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);
        
        txtPhone.setFont(com.inventory.utils.ThemeConstants.FONT_BODY);
        txtPhone.setForeground(com.inventory.utils.ThemeConstants.TEXT_DARK);

        if (isEdit) {
            txtName.setText(customer.getName());
            txtPhone.setText(customer.getPhone());
        }

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(createDialogLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(createDialogLabel("Phone Number:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtPhone, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        JButton btnSave = new JButton("Save");
        com.inventory.utils.ThemeConstants.stylePrimaryButton(btnSave);
        JButton btnCancel = new JButton("Cancel");
        com.inventory.utils.ThemeConstants.styleSecondaryButton(btnCancel);
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        btnSave.addActionListener(e -> {
            // Reset borders
            javax.swing.border.Border defaultBorder = javax.swing.UIManager.getBorder("TextField.border");
            txtName.setBorder(defaultBorder);
            txtPhone.setBorder(defaultBorder);

            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();

            // 1. Validate Customer Name
            if (name.isEmpty() || name.length() < 3 || name.length() > 50) {
                txtName.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Customer Name must be between 3 and 50 characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!name.matches("^[a-zA-Z\\s]+$")) {
                txtName.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Customer Name can only contain alphabets and spaces.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (name.contains("'") || name.contains("\"") || name.contains(";") || name.contains("--")) {
                txtName.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Customer Name contains invalid special SQL characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 2. Validate Phone Number
            if (phone.isEmpty()) {
                txtPhone.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Phone Number cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!phone.matches("^[6-9][0-9]{9}$")) {
                txtPhone.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
                JOptionPane.showMessageDialog(dialog, "Phone Number must contain exactly 10 digits and start with 6, 7, 8, or 9.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                if (isEdit) {
                    customer.setName(name);
                    customer.setPhone(phone);
                    customerService.updateCustomer(customer);
                    MainFrame.setStatus("Customer profile updated");
                } else {
                    Customer newCust = new Customer(name, phone, "PENDING_QR", 0);
                    customerService.addCustomer(newCust);
                    MainFrame.setStatus("Customer registered");
                }
                
                dialog.dispose();
                loadCustomers();
            } catch (ServiceException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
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
