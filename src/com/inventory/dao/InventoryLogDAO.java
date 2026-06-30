package com.inventory.dao;

import java.util.List;
import com.inventory.model.InventoryLog;

/**
 * Data Access Object (DAO) Interface for Inventory logs.
 * Supports insertions and timeline reports.
 */
public interface InventoryLogDAO {

    /**
     * Inserts an inventory modification event log entry.
     * 
     * @param log the InventoryLog details containing old/new stocks and action
     * @return true if insertion was successful, false otherwise
     */
    boolean addLog(InventoryLog log);

    /**
     * Retrieves all inventory transaction logs from the database, ordered by timestamp descending.
     * 
     * @return a List of InventoryLog entries
     */
    List<InventoryLog> getAllLogs();

    /**
     * Retrieves inventory transaction logs related to a specific product.
     * 
     * @param productId the ID of the product
     * @return a List of InventoryLog entries for the product
     */
    List<InventoryLog> getLogsByProductId(int productId);
}
