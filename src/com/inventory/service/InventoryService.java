package com.inventory.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.inventory.dao.*;
import com.inventory.model.Product;
import com.inventory.model.InventoryLog;
import com.inventory.model.Bill;
import com.inventory.model.BillItem;

/**
 * Service Layer class managing inventory health, low stock checks,
 * transaction timelines, and dead stock reports.
 */
public class InventoryService {
    private final ProductDAO productDAO;
    private final InventoryLogDAO logDAO;
    private final BillDAO billDAO;

    public InventoryService() {
        this.productDAO = new ProductDAOImpl();
        this.logDAO = new InventoryLogDAOImpl();
        this.billDAO = new BillDAOImpl();
    }

    public InventoryService(ProductDAO productDAO, InventoryLogDAO logDAO, BillDAO billDAO) {
        this.productDAO = productDAO;
        this.logDAO = logDAO;
        this.billDAO = billDAO;
    }

    /**
     * Retrieves all products whose stock levels are at or below minimum threshold.
     */
    public List<Product> getLowStockProducts() {
        List<Product> allProducts = productDAO.getAllProducts();
        List<Product> lowStock = new ArrayList<>();
        for (Product product : allProducts) {
            if (product.getQuantity() <= product.getMinimumStock()) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }

    /**
     * Determines the Inventory Health Status for a product.
     * 
     * @param product the Product to check
     * @return "Critical" if quantity <= 0,
     *         "Warning" if quantity <= minimumStock,
     *         "Healthy" otherwise.
     */
    public String getInventoryHealth(Product product) {
        if (product == null) {
            return "Unknown";
        }
        if (product.getQuantity() <= 0) {
            return "Critical";
        } else if (product.getQuantity() <= product.getMinimumStock()) {
            return "Warning";
        } else {
            return "Healthy";
        }
    }

    /**
     * Retrieves the complete chronological inventory timeline logs.
     */
    public List<InventoryLog> getInventoryTimeline() {
        return logDAO.getAllLogs();
    }

    /**
     * Identifies "Dead Stock" products (products with no sales in the last N days).
     * 
     * @param daysThreshold the number of days of sales inactivity
     * @return a List of Product entities with zero sales within the threshold
     */
    public List<Product> getDeadStock(int daysThreshold) {
        List<Product> allProducts = productDAO.getAllProducts();
        List<Bill> allBills = billDAO.getAllBills();
        
        long thresholdMillis = System.currentTimeMillis() - (daysThreshold * 24L * 60 * 60 * 1000);
        Set<Integer> soldProductIds = new HashSet<>();
        
        // Find all products sold within the threshold window
        for (Bill bill : allBills) {
            if (bill.getBillDate().getTime() >= thresholdMillis) {
                List<BillItem> items = billDAO.getBillItemsByBillId(bill.getBillId());
                for (BillItem item : items) {
                    if (item.getProductId() != null) {
                        soldProductIds.add(item.getProductId());
                    }
                }
            }
        }
        
        // Products not sold in the threshold window are dead stock
        List<Product> deadStock = new ArrayList<>();
        for (Product prod : allProducts) {
            if (!soldProductIds.contains(prod.getProductId())) {
                deadStock.add(prod);
            }
        }
        return deadStock;
    }

    /**
     * Computes the total sum of sales for today.
     * 
     * @return today's sales total
     */
    public double getTodaySales() {
        List<Bill> bills = billDAO.getAllBills();
        double sum = 0.0;
        java.time.LocalDate today = java.time.LocalDate.now();
        for (Bill bill : bills) {
            if (bill.getBillDate() != null) {
                java.time.LocalDate billDate = bill.getBillDate().toLocalDateTime().toLocalDate();
                if (billDate.equals(today)) {
                    sum += bill.getTotalAmount();
                }
            }
        }
        return sum;
    }

    /**
     * Aggregates the quantity sold per product and returns the top selling product descriptions.
     * 
     * @param limit maximum number of top selling products to return
     * @return List of product description strings
     */
    public List<String> getTopSellingProducts(int limit) {
        List<Bill> bills = billDAO.getAllBills();
        java.util.Map<Integer, Integer> productQuantities = new java.util.HashMap<>();
        for (Bill bill : bills) {
            List<BillItem> items = billDAO.getBillItemsByBillId(bill.getBillId());
            for (BillItem item : items) {
                if (item.getProductId() != null) {
                    productQuantities.put(item.getProductId(), 
                        productQuantities.getOrDefault(item.getProductId(), 0) + item.getQuantity());
                }
            }
        }

        // Sort products by quantity sold descending
        List<java.util.Map.Entry<Integer, Integer>> list = new ArrayList<>(productQuantities.entrySet());
        list.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));
        
        List<String> topSelling = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, list.size()); i++) {
            int prodId = list.get(i).getKey();
            int qtySold = list.get(i).getValue();
            Product p = productDAO.getProductById(prodId);
            if (p != null) {
                topSelling.add(p.getName() + " (Sold: " + qtySold + ")");
            }
        }
        return topSelling;
    }
}
