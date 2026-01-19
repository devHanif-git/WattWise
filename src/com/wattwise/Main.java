package com.wattwise;

import com.wattwise.controllers.MainController;
import com.wattwise.util.JsonSeeder;

import javax.swing.*;

/**
 * WattWise - Intelligent Home Energy Manager
 *
 * Main entry point for the application.
 *
 * Prerequisites:
 * 1. MySQL server running with database 'wattwise_db' created
 * 2. Run sql/schema.sql in MySQL Workbench to create tables
 * 3. Add these JARs to lib/ folder and build path:
 *    - mysql-connector-j-8.x.jar
 *    - gson-2.10.1.jar
 *    - jfreechart-1.5.x.jar (and jcommon dependency)
 */
public class Main {

    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Continue with default look and feel
        }

        // Seed initial data from JSON
        System.out.println("WattWise - Intelligent Home Energy Manager");
        System.out.println("==========================================");
        System.out.println("Seeding initial data...");

        try {
            JsonSeeder seeder = new JsonSeeder();
            seeder.seedFromFile("data/initial_devices.json");
        } catch (Exception e) {
            System.err.println("Warning: Could not seed initial data. " + e.getMessage());
            System.err.println("You can add appliances manually through the GUI.");
        }

        // Start the application
        System.out.println("Starting application...");
        MainController controller = new MainController();
        controller.start();
    }
}
