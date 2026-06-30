package com.inventory.model;

import java.sql.Timestamp;

/**
 * Represents an entry in the Inventory Transaction Log.
 */
public class InventoryLog {
    private int logId;
    private Integer productId; // Nullable to handle deleted products (ON DELETE SET NULL)
    private int previousQuantity;
    private int newQuantity;
    private String action; // e.g., "ADD", "UPDATE", "SALE", "DELETE"
    private Timestamp timestamp;

    // Constructors
    public InventoryLog() {
    }

    public InventoryLog(Integer productId, int previousQuantity, int newQuantity, String action, Timestamp timestamp) {
        this.productId = productId;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.action = action;
        this.timestamp = timestamp;
    }

    public InventoryLog(int logId, Integer productId, int previousQuantity, int newQuantity, String action, Timestamp timestamp) {
        this.logId = logId;
        this.productId = productId;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.action = action;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public int getPreviousQuantity() {
        return previousQuantity;
    }

    public void setPreviousQuantity(int previousQuantity) {
        this.previousQuantity = previousQuantity;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public void setNewQuantity(int newQuantity) {
        this.newQuantity = newQuantity;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "InventoryLog{" +
                "logId=" + logId +
                ", productId=" + productId +
                ", previousQuantity=" + previousQuantity +
                ", newQuantity=" + newQuantity +
                ", action='" + action + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
