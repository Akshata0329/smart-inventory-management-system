package com.inventory.service;

import java.awt.GraphicsEnvironment;
import javax.swing.JOptionPane;

/**
 * Service for sending user-friendly status notifications.
 * Uses JOptionPane in GUI mode and falls back to stdout in headless environment.
 */
public class NotificationService {

    /**
     * Display a generic informational message.
     */
    public static void showInfo(String message) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[INFO] " + message);
        } else {
            JOptionPane.showMessageDialog(null, message, "Information", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Display a generic warning message.
     */
    public static void showWarning(String message) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("[WARNING] " + message);
        } else {
            JOptionPane.showMessageDialog(null, message, "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Display a generic error message.
     */
    public static void showError(String message) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("[ERROR] " + message);
        } else {
            JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Notify when a product is added successfully.
     */
    public static void showProductAdded() {
        showInfo("Product added successfully.");
    }

    /**
     * Notify when a product is updated successfully.
     */
    public static void showProductUpdated() {
        showInfo("Product updated successfully.");
    }

    /**
     * Notify when stock is updated.
     */
    public static void showStockUpdated() {
        showInfo("Stock updated.");
    }

    /**
     * Notify when low stock is detected.
     */
    public static void showLowStockDetected(String productName, int quantity) {
        showWarning("Low stock detected: " + productName + " (Qty: " + quantity + ")");
    }

    /**
     * Notify when billing is completed.
     */
    public static void showBillingCompleted() {
        showInfo("Billing completed.");
    }

    /**
     * Notify when a customer is registered.
     */
    public static void showCustomerRegistered() {
        showInfo("Customer registered.");
    }

    /**
     * Notify when a QR code is generated successfully.
     */
    public static void showQRGenerated() {
        showInfo("QR generated successfully.");
    }
}
