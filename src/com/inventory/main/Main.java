package com.inventory.main;

import javax.swing.UIManager;
import com.inventory.ui.MainFrame;

/**
 * Main Entry Point class for the Smart Inventory Management System.
 * Configures the OS-native Look & Feel and launches the MainFrame UI.
 */
public class Main {
    
    /**
     * Application entry method.
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        try {
            // Apply native OS Look and Feel for clean professional layout
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not load OS Look & Feel: " + e.getMessage());
        }

        // Launch the Swing Application in the Event Dispatch Thread
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            } catch (Exception e) {
                System.err.println("Failed to launch application UI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
