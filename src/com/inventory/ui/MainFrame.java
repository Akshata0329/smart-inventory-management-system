package com.inventory.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.BevelBorder;
import com.inventory.database.DatabaseConnection;
import com.inventory.service.BillingService;
import com.inventory.service.CustomerService;
import com.inventory.service.InventoryService;
import com.inventory.service.ProductService;

/**
 * Main Frame of the Smart Inventory Management System.
 * Houses the left navigation panel, bottom status bar, and central CardLayout.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel centerPanel;
    
    // Services Shared Across UI Panels
    private final ProductService productService;
    private final CustomerService customerService;
    private final BillingService billingService;
    private final InventoryService inventoryService;

    private DashboardPanel dashboardPanel;
    private ProductPanel productPanel;
    private CustomerPanel customerPanel;
    private BillingPanel billingPanel;
    private ReportsPanel reportsPanel;
    private static JLabel statusLabel;

    public MainFrame() {
        // Initialize services
        this.productService = new ProductService();
        this.customerService = new CustomerService();
        this.billingService = new BillingService();
        this.inventoryService = new InventoryService();

        // Frame Setup
        setTitle("Smart Inventory Management System v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Set custom inventory-themed window icon using drawn Unicode emoji
        try {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2d = img.createGraphics();
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 46));
            g2d.drawString("📦", 8, 48);
            g2d.dispose();
            setIconImage(img);
        } catch (Exception e) {
            System.err.println("Could not generate window icon: " + e.getMessage());
        }

        // Left Navigation Panel
        JPanel navPanel = createNavigationPanel();
        add(navPanel, BorderLayout.WEST);

        // Center Panel (CardLayout)
        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);
        
        // Instantiate Screen Panels
        dashboardPanel = new DashboardPanel(this);
        productPanel = new ProductPanel(this);
        customerPanel = new CustomerPanel(this);
        billingPanel = new BillingPanel(this);
        reportsPanel = new ReportsPanel(this);

        // Add Screen Panels to Container
        centerPanel.add(dashboardPanel, "Dashboard");
        centerPanel.add(productPanel, "Products");
        centerPanel.add(customerPanel, "Customers");
        centerPanel.add(billingPanel, "Billing");
        centerPanel.add(reportsPanel, "Reports");

        add(centerPanel, BorderLayout.CENTER);

        // Bottom Status Bar
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);

        // Verify Database Connection and set initial status
        checkDatabaseConnection();
    }

    /**
     * Navigates to a specific panel by card name.
     */
    public void showPanel(String name) {
        cardLayout.show(centerPanel, name);
        setStatus("Navigated to " + name);
    }

    public ProductPanel getProductPanel() {
        return productPanel;
    }

    /**
     * Obtains the customer panel reference.
     */
    public CustomerPanel getCustomerPanel() {
        return customerPanel;
    }

    /**
     * Refreshes all data views across the entire application instantly.
     */
    public void refreshDataViews() {
        if (dashboardPanel != null) {
            dashboardPanel.refreshData();
        }
        if (productPanel != null) {
            productPanel.loadProducts();
        }
        if (customerPanel != null) {
            customerPanel.loadCustomers();
        }
        if (reportsPanel != null) {
            reportsPanel.refreshData();
        }
    }


    /**
     * Creates the left sidebar navigation panel.
     */
    private JPanel createNavigationPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(210, 0));
        panel.setBackground(com.inventory.utils.ThemeConstants.SIDEBAR_BG);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(30, 41, 59)));

        // App Title / Branding
        JLabel titleLabel = new JLabel("Smart Inventory", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(25, 10, 5, 10));

        JLabel subtitleLabel = new JLabel("Management & Billing", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(new Color(148, 163, 184)); // Muted slate text
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 25, 10));

        panel.add(titleLabel);
        panel.add(subtitleLabel);
        panel.add(Box.createVerticalStrut(10));

        // Nav Buttons Panel
        JPanel buttonsPanel = new JPanel(new GridLayout(6, 1, 0, 8));
        buttonsPanel.setBackground(com.inventory.utils.ThemeConstants.SIDEBAR_BG);
        buttonsPanel.setMaximumSize(new Dimension(190, 280));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JButton btnDashboard = createNavButton("Dashboard", "📊");
        JButton btnProducts = createNavButton("Products", "📦");
        JButton btnCustomers = createNavButton("Customers", "👥");
        JButton btnBilling = createNavButton("Billing", "🛒");
        JButton btnReports = createNavButton("Reports", "📄");
        
        JButton btnExit = new JButton("🚪 Exit");
        btnExit.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        btnExit.setForeground(new Color(248, 113, 113)); // Soft red text
        btnExit.setBackground(com.inventory.utils.ThemeConstants.SIDEBAR_BG);
        btnExit.setFocusPainted(false);
        btnExit.setContentAreaFilled(false);
        btnExit.setOpaque(true);
        btnExit.setHorizontalAlignment(SwingConstants.LEFT);
        btnExit.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btnExit.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        btnExit.addActionListener(e -> System.exit(0));
        
        btnExit.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btnExit.setBackground(new Color(127, 29, 29)); // Dark red hover
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btnExit.setBackground(com.inventory.utils.ThemeConstants.SIDEBAR_BG);
            }
        });

        buttonsPanel.add(btnDashboard);
        buttonsPanel.add(btnProducts);
        buttonsPanel.add(btnCustomers);
        buttonsPanel.add(btnBilling);
        buttonsPanel.add(btnReports);
        buttonsPanel.add(btnExit);

        panel.add(buttonsPanel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    /**
     * Helper to create styled navigation button with an icon.
     */
    private JButton createNavButton(String name, String icon) {
        JButton button = new JButton(icon + "  " + name);
        button.setFont(com.inventory.utils.ThemeConstants.FONT_BODY_BOLD);
        button.setForeground(Color.WHITE);
        button.setBackground(com.inventory.utils.ThemeConstants.SIDEBAR_BG);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        
        button.addActionListener((ActionEvent e) -> {
            cardLayout.show(centerPanel, name);
            setStatus("Navigated to " + name);
        });

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(com.inventory.utils.ThemeConstants.SIDEBAR_ACTIVE);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(com.inventory.utils.ThemeConstants.SIDEBAR_BG);
            }
        });
        
        return button;
    }

    /**
     * Creates bottom status bar.
     */
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));
        statusBar.setPreferredSize(new Dimension(getWidth(), 30));
        statusBar.setBackground(Color.WHITE);

        statusLabel = new JLabel(" Ready");
        statusLabel.setFont(com.inventory.utils.ThemeConstants.FONT_SMALL_BOLD);
        statusLabel.setForeground(com.inventory.utils.ThemeConstants.TEXT_MUTED);
        statusBar.add(statusLabel);

        return statusBar;
    }

    /**
     * Set message text on the bottom status bar.
     */
    public static void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(" Status: " + message);
        }
    }

    /**
     * Triggers database connectivity check and sets status label.
     */
    private void checkDatabaseConnection() {
        new Thread(() -> {
            setStatus("Connecting to database...");
            if (DatabaseConnection.testConnection()) {
                setStatus("Connected to Database");
            } else {
                setStatus("Database connection failed! Verify config.properties");
            }
        }).start();
    }

    // Getters for Panels to access Shared Services
    public ProductService getProductService() {
        return productService;
    }

    public CustomerService getCustomerService() {
        return customerService;
    }

    public BillingService getBillingService() {
        return billingService;
    }

    public InventoryService getInventoryService() {
        return inventoryService;
    }

    /**
     * App Entry point for the Swing UI.
     */
    public static void main(String[] args) {
        try {
            // Apply System OS Look and Feel for clean professional layout
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not load OS Look & Feel: " + e.getMessage());
        }

        javax.swing.SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
