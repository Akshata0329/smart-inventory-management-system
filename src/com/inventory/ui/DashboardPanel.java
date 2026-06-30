package com.inventory.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import com.inventory.service.CustomerService;
import com.inventory.service.InventoryService;
import com.inventory.service.ProductService;
import com.inventory.utils.ThemeConstants;

/**
 * Dashboard Panel presenting quick business summaries (Total products, customers, sales, low stock).
 * Styled with Slate design cards, hover cursor cards, and a Quick Actions deck.
 */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final ProductService productService;
    private final CustomerService customerService;
    private final InventoryService inventoryService;

    // UI Components to update
    private JLabel lblTotalProducts;
    private JLabel lblTotalCustomers;
    private JLabel lblTodaySales;
    private JLabel lblLowStockCount;
    
    private JTable tableTopSelling;
    private DefaultTableModel topSellingModel;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.productService = mainFrame.getProductService();
        this.customerService = mainFrame.getCustomerService();
        this.inventoryService = mainFrame.getInventoryService();

        setLayout(new BorderLayout(15, 15));
        setBackground(ThemeConstants.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeConstants.CONTENT_BG);
        
        JLabel headerLabel = new JLabel("Smart Dashboard");
        headerLabel.setFont(ThemeConstants.FONT_TITLE);
        headerLabel.setForeground(ThemeConstants.TEXT_DARK);
        headerPanel.add(headerLabel, BorderLayout.WEST);

        JButton btnRefresh = new JButton("🔄 Refresh Data");
        ThemeConstants.styleSecondaryButton(btnRefresh);
        btnRefresh.addActionListener(e -> refreshData());
        headerPanel.add(btnRefresh, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Center Split Panel (Cards & Quick Actions)
        JPanel mainContentPanel = new JPanel(new BorderLayout(15, 15));
        mainContentPanel.setBackground(ThemeConstants.CONTENT_BG);

        // Core Cards Panel (Grid 2x2)
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        cardsPanel.setBackground(ThemeConstants.CONTENT_BG);
        
        JPanel cardProd = createMetricCard("📦 TOTAL PRODUCTS", ThemeConstants.COLOR_INFO);
        lblTotalProducts = (JLabel) cardProd.getClientProperty("valueLabel");
        
        JPanel cardCust = createMetricCard("👥 TOTAL CUSTOMERS", ThemeConstants.COLOR_SUCCESS);
        lblTotalCustomers = (JLabel) cardCust.getClientProperty("valueLabel");
        
        JPanel cardSales = createMetricCard("💵 TODAY'S SALES", ThemeConstants.COLOR_WARNING);
        lblTodaySales = (JLabel) cardSales.getClientProperty("valueLabel");
        
        // Low Stock card is interactive
        JPanel cardLowStock = createMetricCard("🚨 LOW STOCK ALERT", ThemeConstants.COLOR_DANGER);
        lblLowStockCount = (JLabel) cardLowStock.getClientProperty("valueLabel");
        cardLowStock.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cardLowStock.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mainFrame.showPanel("Products");
                mainFrame.getProductPanel().filterLowStockOnly();
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                cardLowStock.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeConstants.COLOR_DANGER, 1),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                cardLowStock.setBorder(ThemeConstants.BORDER_CARD);
            }
        });

        cardsPanel.add(cardProd);
        cardsPanel.add(cardCust);
        cardsPanel.add(cardSales);
        cardsPanel.add(cardLowStock);
        mainContentPanel.add(cardsPanel, BorderLayout.CENTER);

        // Quick Actions Deck
        mainContentPanel.add(createQuickActionsPanel(), BorderLayout.SOUTH);
        
        add(mainContentPanel, BorderLayout.CENTER);

        // Top Selling Products Section
        add(createTopSellingPanel(), BorderLayout.SOUTH);

        // Load Initial Data
        refreshData();
    }

    /**
     * Helper to create a card displaying a metric name.
     */
    private JPanel createMetricCard(String title, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBorder(ThemeConstants.BORDER_CARD);
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(ThemeConstants.FONT_SUBTITLE);
        titleLabel.setForeground(ThemeConstants.TEXT_MUTED);
        card.add(titleLabel, BorderLayout.NORTH);

        JLabel valLabel = new JLabel("0", SwingConstants.LEFT);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        valLabel.setForeground(accentColor);
        card.add(valLabel, BorderLayout.CENTER);

        card.putClientProperty("valueLabel", valLabel);
        return card;
    }

    /**
     * Creates the Quick Actions Deck.
     */
    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(ThemeConstants.BORDER_CARD);

        JLabel title = new JLabel("⚡ Quick Actions");
        title.setFont(ThemeConstants.FONT_SUBTITLE);
        title.setForeground(ThemeConstants.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        btnRow.setBackground(Color.WHITE);

        JButton btnAddProduct = new JButton("+ Add Product");
        ThemeConstants.styleSecondaryButton(btnAddProduct);
        btnAddProduct.addActionListener(e -> {
            mainFrame.showPanel("Products");
            mainFrame.getProductPanel().showProductDialog(null);
        });

        JButton btnAddCustomer = new JButton("+ Register Customer");
        ThemeConstants.styleSecondaryButton(btnAddCustomer);
        btnAddCustomer.addActionListener(e -> {
            mainFrame.showPanel("Customers");
            mainFrame.getCustomerPanel().showCustomerDialog(null);
        });

        JButton btnNewBill = new JButton("🛒 New Bill");
        ThemeConstants.styleSecondaryButton(btnNewBill);
        btnNewBill.addActionListener(e -> mainFrame.showPanel("Billing"));

        JButton btnViewReports = new JButton("📊 View Reports");
        ThemeConstants.styleSecondaryButton(btnViewReports);
        btnViewReports.addActionListener(e -> mainFrame.showPanel("Reports"));

        btnRow.add(btnAddProduct);
        btnRow.add(btnAddCustomer);
        btnRow.add(btnNewBill);
        btnRow.add(btnViewReports);

        panel.add(btnRow, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates Top Selling Products JTable panel.
     */
    private JPanel createTopSellingPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(ThemeConstants.BORDER_CARD);
        panel.setPreferredSize(new Dimension(0, 220));

        JLabel title = new JLabel("🔥 Top Selling Products");
        title.setFont(ThemeConstants.FONT_SUBTITLE);
        title.setForeground(ThemeConstants.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"Product Name Description", "Units Sold"};
        topSellingModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tableTopSelling = new JTable(topSellingModel);
        ThemeConstants.styleTable(tableTopSelling);

        panel.add(new JScrollPane(tableTopSelling), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Refreshes the dashboard stats from the service layer.
     */
    public void refreshData() {
        try {
            int totalProducts = productService.getAllProducts().size();
            int totalCustomers = customerService.getAllCustomers().size();
            double todaySales = inventoryService.getTodaySales();
            int lowStock = inventoryService.getLowStockProducts().size();

            lblTotalProducts.setText(String.valueOf(totalProducts));
            lblTotalCustomers.setText(String.valueOf(totalCustomers));
            lblTodaySales.setText(com.inventory.utils.ThemeConstants.formatRupee(todaySales));
            lblLowStockCount.setText(String.valueOf(lowStock));

            // Load top selling
            topSellingModel.setRowCount(0);
            List<String> topSelling = inventoryService.getTopSellingProducts(5);
            if (topSelling.isEmpty()) {
                topSellingModel.addRow(new Object[]{"No sales recorded yet.", "0"});
            } else {
                for (String s : topSelling) {
                    // Split "Product Name (Sold: X)"
                    int sellIdx = s.lastIndexOf("(Sold: ");
                    if (sellIdx != -1) {
                        String name = s.substring(0, sellIdx).trim();
                        String qty = s.substring(sellIdx + 7, s.length() - 1).trim();
                        topSellingModel.addRow(new Object[]{name, qty});
                    } else {
                        topSellingModel.addRow(new Object[]{s, "N/A"});
                    }
                }
            }
            MainFrame.setStatus("Dashboard Refreshed");
        } catch (Exception e) {
            lblTotalProducts.setText("N/A");
            lblTotalCustomers.setText("N/A");
            lblTodaySales.setText("N/A");
            lblLowStockCount.setText("N/A");
            topSellingModel.setRowCount(0);
            topSellingModel.addRow(new Object[]{"Could not connect to database.", "0"});
            MainFrame.setStatus("Connection error - stats not loaded");
        }
    }
}
