package com.inventory.dao;

import java.util.List;
import com.inventory.model.Bill;
import com.inventory.model.BillItem;

/**
 * Data Access Object (DAO) Interface for Billing operations.
 * Manages insertions and retrievals of invoices and their items.
 */
public interface BillDAO {

    /**
     * Inserts a new bill header into the database.
     * 
     * @param bill the Bill object containing date, customer reference, amount, and GST
     * @return the auto-generated bill_id if successful, -1 otherwise
     */
    int addBill(Bill bill);

    /**
     * Inserts a bill line item into the database.
     * 
     * @param item the BillItem containing the quantity, price, and product reference
     * @return true if insertion was successful, false otherwise
     */
    boolean addBillItem(BillItem item);

    /**
     * Retrieves a bill header by its unique ID.
     * 
     * @param billId the ID of the bill
     * @return the Bill object if found, null otherwise
     */
    Bill getBillById(int billId);

    /**
     * Retrieves all bills from the database.
     * 
     * @return a List of all Bill objects
     */
    List<Bill> getAllBills();

    /**
     * Retrieves all bills associated with a specific customer.
     * 
     * @param customerId the ID of the customer
     * @return a List of Bills associated with the customer
     */
    List<Bill> getBillsByCustomerId(int customerId);

    /**
     * Retrieves all line items belonging to a specific bill.
     * 
     * @param billId the ID of the bill
     * @return a List of BillItem objects associated with the bill
     */
    List<BillItem> getBillItemsByBillId(int billId);
}
