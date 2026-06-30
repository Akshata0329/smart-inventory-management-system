package com.inventory.service;

import java.sql.Timestamp;
import java.util.List;
import com.inventory.dao.*;
import com.inventory.model.*;

/**
 * Service Layer class handling the Checkout process.
 * Verifies stock availability, decrements inventory, awards loyalty points, 
 * creates the invoice tables, and logs all stock changes.
 */
public class BillingService {
    private final BillDAO billDAO;
    private final ProductDAO productDAO;
    private final CustomerDAO customerDAO;
    private final InventoryLogDAO logDAO;

    public BillingService() {
        this.billDAO = new BillDAOImpl();
        this.productDAO = new ProductDAOImpl();
        this.customerDAO = new CustomerDAOImpl();
        this.logDAO = new InventoryLogDAOImpl();
    }

    public BillingService(BillDAO billDAO, ProductDAO productDAO, CustomerDAO customerDAO, InventoryLogDAO logDAO) {
        this.billDAO = billDAO;
        this.productDAO = productDAO;
        this.customerDAO = customerDAO;
        this.logDAO = logDAO;
    }

    /**
     * Conducts checkout for a customer.
     * Validates stocks, persists the bill header/details, reduces inventory, 
     * registers loyalty points, and writes transaction logs.
     * 
     * @param bill the Bill header object
     * @param items the list of BillItem details
     * @return true if billing completed successfully, false otherwise
     * @throws ServiceException if validation or transaction fails
     */
    public boolean checkout(Bill bill, List<BillItem> items) throws ServiceException {
        // 1. Basic Validations
        if (items == null || items.isEmpty()) {
            throw new ServiceException("Cannot create a bill with zero items.");
        }
        if (bill.getTotalAmount() < 0) {
            throw new ServiceException("Bill total amount cannot be negative.");
        }

        // 2. Validate Stock for all products first (Fail-Fast)
        for (BillItem item : items) {
            if (item.getProductId() == null) {
                throw new ServiceException("Invalid product referenced in bill.");
            }
            if (item.getQuantity() <= 0) {
                throw new ServiceException("Item quantity must be greater than zero.");
            }

            Product product = productDAO.getProductById(item.getProductId());
            if (product == null) {
                throw new ServiceException("Product ID " + item.getProductId() + " not found.");
            }

            if (product.getQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(product.getName(), item.getQuantity(), product.getQuantity());
            }
        }

        // 3. Insert Bill Header
        int billId = billDAO.addBill(bill);
        if (billId == -1) {
            throw new ServiceException("Failed to generate invoice header. Transaction aborted.");
        }
        bill.setBillId(billId);

        // 4. Process each item (Reduce Stock, Insert Line Item, Add Log Entry)
        for (BillItem item : items) {
            item.setBillId(billId);
            boolean itemAdded = billDAO.addBillItem(item);
            if (!itemAdded) {
                throw new ServiceException("Failed to save bill item details.");
            }

            // Update Stock
            Product product = productDAO.getProductById(item.getProductId());
            int previousQty = product.getQuantity();
            int newQty = previousQty - item.getQuantity();
            
            boolean stockDeducted = productDAO.updateStock(product.getProductId(), newQty);
            if (!stockDeducted) {
                throw new ServiceException("Failed to update stock level for " + product.getName());
            }

            // Create Inventory Log
            InventoryLog log = new InventoryLog(
                    product.getProductId(),
                    previousQty,
                    newQty,
                    "SALE (Bill #" + billId + ")",
                    new Timestamp(System.currentTimeMillis())
            );
            logDAO.addLog(log);

            // Trigger low-stock warning if threshold is crossed
            if (newQty <= product.getMinimumStock()) {
                NotificationService.showLowStockDetected(product.getName(), newQty);
            }
        }

        // 5. Update Loyalty Points (1 point for every $10 spent)
        if (bill.getCustomerId() != null) {
            Customer customer = customerDAO.getCustomerById(bill.getCustomerId());
            if (customer != null) {
                int earnedPoints = (int) (bill.getTotalAmount() / 10.0);
                if (earnedPoints > 0) {
                    customer.setLoyaltyPoints(customer.getLoyaltyPoints() + earnedPoints);
                    customerDAO.updateCustomer(customer);
                }
            }
        }

        NotificationService.showBillingCompleted();
        return true;
    }

    /**
     * Retrieves a Bill by its ID.
     */
    public Bill getBillById(int billId) {
        return billDAO.getBillById(billId);
    }

    /**
     * Retrieves all bills.
     */
    public List<Bill> getAllBills() {
        return billDAO.getAllBills();
    }

    /**
     * Retrieves bill items for a bill.
     */
    public List<BillItem> getBillItemsByBillId(int billId) {
        return billDAO.getBillItemsByBillId(billId);
    }
}
