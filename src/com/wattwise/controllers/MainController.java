package com.wattwise.controllers;

import com.wattwise.views.MainFrame;
import javax.swing.SwingUtilities;

/**
 * Main controller that coordinates the application.
 */
public class MainController {
    private MainFrame mainFrame;
    private ApplianceController applianceController;
    private EnergyController energyController;

    public MainController() {
        this.applianceController = new ApplianceController();
        this.energyController = new EnergyController();
    }

    /**
     * Start the application.
     */
    public void start() {
        SwingUtilities.invokeLater(() -> {
            mainFrame = new MainFrame(this);
            mainFrame.setVisible(true);
        });
    }

    public ApplianceController getApplianceController() {
        return applianceController;
    }

    public EnergyController getEnergyController() {
        return energyController;
    }

    public MainFrame getMainFrame() {
        return mainFrame;
    }

    /**
     * Refresh all views.
     */
    public void refreshViews() {
        if (mainFrame != null) {
            mainFrame.refreshAll();
        }
    }
}
