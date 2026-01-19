package com.wattwise.views;

import com.wattwise.controllers.EnergyController;
import com.wattwise.controllers.MainController;
import com.wattwise.dao.UsageLogDAO;
import com.wattwise.models.PowerSettings;
import com.wattwise.models.PowerSettings.CutoffBehavior;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * Settings panel for configuring power limits and cutoff behavior.
 */
public class SettingsPanel extends JPanel {
    private MainController controller;
    private EnergyController energyController;
    private UsageLogDAO logDAO;

    private JSpinner maxLoadSpinner;
    private JRadioButton blockRadio;
    private JRadioButton autoShutdownRadio;
    private JLabel autoShutdownCountLabel;

    public SettingsPanel(MainController controller) {
        this.controller = controller;
        this.energyController = controller.getEnergyController();
        this.logDAO = new UsageLogDAO();
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        setBackground(new Color(245, 245, 245));

        // Title
        JLabel titleLabel = new JLabel("Power Settings");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        // Main content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(245, 245, 245));

        // Power limit settings
        JPanel powerLimitPanel = createPowerLimitPanel();
        contentPanel.add(powerLimitPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // Cutoff behavior settings
        JPanel cutoffPanel = createCutoffBehaviorPanel();
        contentPanel.add(cutoffPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // Statistics panel
        JPanel statsPanel = createStatsPanel();
        contentPanel.add(statsPanel);

        add(contentPanel, BorderLayout.CENTER);

        // Save button
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createPowerLimitPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(76, 175, 80), 2),
            "Maximum Power Load",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14)
        ));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel label = new JLabel("Max Load (Watts):");
        label.setFont(new Font("Arial", Font.PLAIN, 14));

        SpinnerNumberModel model = new SpinnerNumberModel(3000, 500, 50000, 100);
        maxLoadSpinner = new JSpinner(model);
        maxLoadSpinner.setPreferredSize(new Dimension(120, 30));
        maxLoadSpinner.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel hintLabel = new JLabel("(typical home: 3000-5000W)");
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 12));

        panel.add(label);
        panel.add(maxLoadSpinner);
        panel.add(hintLabel);

        return panel;
    }

    private JPanel createCutoffBehaviorPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(33, 150, 243), 2),
            "Overload Behavior",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14)
        ));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        ButtonGroup group = new ButtonGroup();

        // BLOCK option
        blockRadio = new JRadioButton("BLOCK - Prevent turning on (recommended for safety)");
        blockRadio.setFont(new Font("Arial", Font.PLAIN, 13));
        blockRadio.setBackground(Color.WHITE);
        blockRadio.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel blockDesc = new JLabel("    Shows error message when limit would be exceeded");
        blockDesc.setForeground(Color.GRAY);
        blockDesc.setFont(new Font("Arial", Font.ITALIC, 11));
        blockDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        // AUTO_SHUTDOWN option
        autoShutdownRadio = new JRadioButton("AUTO_SHUTDOWN - Automatically turn off lower priority devices");
        autoShutdownRadio.setFont(new Font("Arial", Font.PLAIN, 13));
        autoShutdownRadio.setBackground(Color.WHITE);
        autoShutdownRadio.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel autoDesc = new JLabel("    Turns off low-priority devices to make room for higher priority");
        autoDesc.setForeground(Color.GRAY);
        autoDesc.setFont(new Font("Arial", Font.ITALIC, 11));
        autoDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        group.add(blockRadio);
        group.add(autoShutdownRadio);

        panel.add(Box.createVerticalStrut(10));
        panel.add(blockRadio);
        panel.add(blockDesc);
        panel.add(Box.createVerticalStrut(15));
        panel.add(autoShutdownRadio);
        panel.add(autoDesc);
        panel.add(Box.createVerticalStrut(10));

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            "Statistics",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14)
        ));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        autoShutdownCountLabel = new JLabel("Auto-shutdown events: 0");
        autoShutdownCountLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        panel.add(autoShutdownCountLabel);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        panel.setBackground(new Color(245, 245, 245));

        JButton saveButton = new JButton("Save Settings");
        saveButton.setBackground(new Color(76, 175, 80));
        saveButton.setForeground(Color.WHITE);
        saveButton.setPreferredSize(new Dimension(150, 40));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveSettings());

        JButton resetButton = new JButton("Reset to Defaults");
        resetButton.setPreferredSize(new Dimension(150, 40));
        resetButton.addActionListener(e -> resetToDefaults());

        panel.add(saveButton);
        panel.add(resetButton);

        return panel;
    }

    /**
     * Refresh the settings display.
     */
    public void refresh() {
        energyController.refreshSettings();
        PowerSettings settings = energyController.getSettings();

        maxLoadSpinner.setValue(settings.getMaxLoadWatts());

        if (settings.getCutoffBehavior() == CutoffBehavior.BLOCK) {
            blockRadio.setSelected(true);
        } else {
            autoShutdownRadio.setSelected(true);
        }

        // Update statistics
        int shutdownCount = logDAO.getAutoShutdownCount();
        autoShutdownCountLabel.setText("Auto-shutdown events: " + shutdownCount);
    }

    private void saveSettings() {
        int maxLoad = (Integer) maxLoadSpinner.getValue();
        CutoffBehavior behavior = blockRadio.isSelected() ?
            CutoffBehavior.BLOCK : CutoffBehavior.AUTO_SHUTDOWN;

        if (energyController.updateSettings(maxLoad, behavior)) {
            JOptionPane.showMessageDialog(this,
                "Settings saved successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            controller.refreshViews();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to save settings.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetToDefaults() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Reset to default settings?\n(Max Load: 3000W, Behavior: BLOCK)",
            "Confirm Reset",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            maxLoadSpinner.setValue(3000);
            blockRadio.setSelected(true);
            saveSettings();
        }
    }
}
