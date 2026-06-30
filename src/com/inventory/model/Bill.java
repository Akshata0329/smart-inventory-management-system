package com.inventory.model;

import java.sql.Timestamp;

/**
 * Represents a Billing invoice in the Smart Inventory Management System.
 */
public class Bill {
    private int billId;
    private Integer customerId; // Nullable for guest checkouts
    private Timestamp billDate;
    private double totalAmount;
    private double gst;

    // Constructors
    public Bill() {
    }

    public Bill(Integer customerId, Timestamp billDate, double totalAmount, double gst) {
        this.customerId = customerId;
        this.billDate = billDate;
        this.totalAmount = totalAmount;
        this.gst = gst;
    }

    public Bill(int billId, Integer customerId, Timestamp billDate, double totalAmount, double gst) {
        this.billId = billId;
        this.customerId = customerId;
        this.billDate = billDate;
        this.totalAmount = totalAmount;
        this.gst = gst;
    }

    // Getters and Setters
    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Timestamp getBillDate() {
        return billDate;
    }

    public void setBillDate(Timestamp billDate) {
        this.billDate = billDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getGst() {
        return gst;
    }

    public void setGst(double gst) {
        this.gst = gst;
    }

    @Override
    public String toString() {
        return "Bill{" +
                "billId=" + billId +
                ", customerId=" + customerId +
                ", billDate=" + billDate +
                ", totalAmount=" + totalAmount +
                ", gst=" + gst +
                '}';
    }
}
