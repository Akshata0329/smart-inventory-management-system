package com.inventory.model;

/**
 * Represents a Customer in the Smart Inventory Management System.
 */
public class Customer {
    private int customerId;
    private String name;
    private String phone;
    private String qrCode; // Custom QR Token/Content
    private int loyaltyPoints;

    // Constructors
    public Customer() {
    }

    public Customer(String name, String phone, String qrCode, int loyaltyPoints) {
        this.name = name;
        this.phone = phone;
        this.qrCode = qrCode;
        this.loyaltyPoints = loyaltyPoints;
    }

    public Customer(int customerId, String name, String phone, String qrCode, int loyaltyPoints) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.qrCode = qrCode;
        this.loyaltyPoints = loyaltyPoints;
    }

    // Getters and Setters
    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "customerId=" + customerId +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", qrCode='" + qrCode + '\'' +
                ", loyaltyPoints=" + loyaltyPoints +
                '}';
    }
}
