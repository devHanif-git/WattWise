package com.wattwise.views;

import com.wattwise.controllers.ApplianceController;
import com.wattwise.controllers.MainController;
import com.wattwise.models.Appliance;
import com.wattwise.models.Category;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Form panel for adding and editing appliances.
 */
public class ApplianceFormPanel extends JPanel {
    private MainController controller;
    private ApplianceController applianceController;

    public enum Mode { ADD, EDIT }
    private Mode currentMode = Mode.ADD;
    private Integer editingId = null;

    private JTextField codeField;
    private JTextField nameField;
    private JSpinner wattsSpinner;
    private JComboBox<Category> categoryCombo;
    private JComboBox<String> typeCombo;

    private JLabel titleLabel;
    private JButton saveButton;

    public ApplianceFormPanel(MainController controller) {
        this.controller = controller;
        this.applianceController = controller.getApplianceController();
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        setBackground(new Color(245, 245, 245));

        // Title
        titleLabel = new JLabel("Add New Appliance");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Code
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Code:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        codeField = new JTextField(20);
        codeField.setToolTipText("Unique code (e.g., AC001, LIGHT01)");
        panel.add(codeField, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Name:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        nameField = new JTextField(20);
        nameField.setToolTipText("Appliance name (e.g., Living Room AC)");
        panel.add(nameField, gbc);

        // Watts
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Base Watts:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        SpinnerNumberModel wattsModel = new SpinnerNumberModel(100, 1, 10000, 10);
        wattsSpinner = new JSpinner(wattsModel);
        wattsSpinner.setToolTipText("Power consumption in watts");
        panel.add(wattsSpinner, gbc);

        // Category
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Category:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        categoryCombo = new JComboBox<>();
        loadCategories();
        panel.add(categoryCombo, gbc);

        // Type
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Type:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        typeCombo = new JComboBox<>(new String[]{"CONSTANT", "VARIABLE"});
        typeCombo.setToolTipText("CONSTANT: Fixed power | VARIABLE: Has power modes (Low/Med/High)");
        panel.add(typeCombo, gbc);

        // Help text
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JLabel helpLabel = new JLabel("<html><i>CONSTANT: Fixed power draw (e.g., Light, Fan)<br>" +
            "VARIABLE: Has power modes - Low/Medium/High (e.g., AC, Heater)</i></html>");
        helpLabel.setForeground(Color.GRAY);
        helpLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(helpLabel, gbc);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        panel.setBackground(new Color(245, 245, 245));

        saveButton = new JButton("Save Appliance");
        saveButton.setBackground(new Color(76, 175, 80));
        saveButton.setForeground(Color.WHITE);
        saveButton.setPreferredSize(new Dimension(150, 40));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveAppliance());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setPreferredSize(new Dimension(100, 40));
        cancelButton.addActionListener(e -> {
            clearForm();
            controller.getMainFrame().showPanel(MainFrame.APPLIANCE_LIST);
        });

        panel.add(saveButton);
        panel.add(cancelButton);

        return panel;
    }

    private void loadCategories() {
        categoryCombo.removeAllItems();
        List<Category> categories = applianceController.getAllCategories();
        for (Category category : categories) {
            categoryCombo.addItem(category);
        }
    }

    /**
     * Set the form mode (ADD or EDIT).
     */
    public void setMode(Mode mode, Integer applianceId) {
        this.currentMode = mode;
        this.editingId = applianceId;

        loadCategories();

        if (mode == Mode.ADD) {
            titleLabel.setText("Add New Appliance");
            saveButton.setText("Save Appliance");
            clearForm();
        } else {
            titleLabel.setText("Edit Appliance");
            saveButton.setText("Update Appliance");
            loadAppliance(applianceId);
        }
    }

    private void loadAppliance(int id) {
        Appliance appliance = applianceController.getAppliance(id);
        if (appliance != null) {
            codeField.setText(appliance.getCode());
            nameField.setText(appliance.getName());
            wattsSpinner.setValue(appliance.getBaseWatts());
            typeCombo.setSelectedItem(appliance.getApplianceType());

            // Select correct category
            for (int i = 0; i < categoryCombo.getItemCount(); i++) {
                Category cat = categoryCombo.getItemAt(i);
                if (cat.getId() == appliance.getCategory().getId()) {
                    categoryCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        wattsSpinner.setValue(100);
        if (categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
        typeCombo.setSelectedIndex(0);
    }

    private void saveAppliance() {
        // Validate
        String code = codeField.getText().trim();
        String name = nameField.getText().trim();
        int watts = (Integer) wattsSpinner.getValue();
        Category category = (Category) categoryCombo.getSelectedItem();
        String type = (String) typeCombo.getSelectedItem();

        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a code.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            codeField.requestFocus();
            return;
        }

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a name.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocus();
            return;
        }

        if (category == null) {
            JOptionPane.showMessageDialog(this, "Please select a category.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success;
        if (currentMode == Mode.ADD) {
            // Check if code exists
            if (applianceController.codeExists(code)) {
                JOptionPane.showMessageDialog(this, "An appliance with this code already exists.",
                    "Duplicate Code", JOptionPane.ERROR_MESSAGE);
                codeField.requestFocus();
                return;
            }
            success = applianceController.createAppliance(code, name, watts, category.getId(), type);
        } else {
            success = applianceController.updateAppliance(editingId, code, name, watts, category.getId(), type);
        }

        if (success) {
            JOptionPane.showMessageDialog(this,
                currentMode == Mode.ADD ? "Appliance added successfully!" : "Appliance updated successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            controller.getMainFrame().showPanel(MainFrame.APPLIANCE_LIST);
            controller.refreshViews();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save appliance. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
