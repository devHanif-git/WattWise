package com.wattwise.views;

import com.wattwise.controllers.ApplianceController;
import com.wattwise.controllers.MainController;
import com.wattwise.models.Appliance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Panel for viewing and managing appliances with search functionality.
 */
public class ApplianceListPanel extends JPanel {
    private MainController controller;
    private ApplianceController applianceController;

    private JTextField searchField;
    private JTable applianceTable;
    private DefaultTableModel tableModel;

    private static final String[] COLUMN_NAMES = {"ID", "Code", "Name", "Watts", "Type", "Category", "Status"};

    public ApplianceListPanel(MainController controller) {
        this.controller = controller;
        this.applianceController = controller.getApplianceController();
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 245, 245));

        // Top panel - Search and Add button
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Center - Table
        JScrollPane tableScrollPane = createTablePanel();
        add(tableScrollPane, BorderLayout.CENTER);

        // Bottom - Action buttons
        JPanel actionPanel = createActionPanel();
        add(actionPanel, BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(new Color(245, 245, 245));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(245, 245, 245));

        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(200, 30));
        JButton searchBtn = new JButton("Search");

        searchBtn.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        // Add button
        JButton addBtn = new JButton("+ Add Appliance");
        addBtn.setBackground(new Color(76, 175, 80));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(e -> controller.getMainFrame().showAddApplianceForm());

        panel.add(searchPanel, BorderLayout.WEST);
        panel.add(addBtn, BorderLayout.EAST);

        return panel;
    }

    private JScrollPane createTablePanel() {
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        applianceTable = new JTable(tableModel);
        applianceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applianceTable.setRowHeight(35);
        applianceTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        applianceTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Hide ID column but keep data
        applianceTable.getColumnModel().getColumn(0).setMinWidth(0);
        applianceTable.getColumnModel().getColumn(0).setMaxWidth(0);

        // Set column widths
        applianceTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // Code
        applianceTable.getColumnModel().getColumn(2).setPreferredWidth(200); // Name
        applianceTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Watts
        applianceTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Type
        applianceTable.getColumnModel().getColumn(5).setPreferredWidth(100); // Category
        applianceTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // Status

        // Custom renderer for status column
        applianceTable.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

        // Double-click to edit
        applianceTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    editSelectedAppliance();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(applianceTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        return scrollPane;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(new Color(245, 245, 245));

        JButton viewBtn = new JButton("View");
        viewBtn.addActionListener(e -> viewSelectedAppliance());

        JButton editBtn = new JButton("Edit");
        editBtn.addActionListener(e -> editSelectedAppliance());

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(new Color(244, 67, 54));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> deleteSelectedAppliance());

        panel.add(viewBtn);
        panel.add(editBtn);
        panel.add(deleteBtn);

        return panel;
    }

    /**
     * Refresh the table data.
     */
    public void refresh() {
        List<Appliance> appliances = applianceController.getAllAppliances();
        updateTable(appliances);
    }

    private void performSearch() {
        String keyword = searchField.getText().trim();
        List<Appliance> appliances = applianceController.searchAppliances(keyword);
        updateTable(appliances);
    }

    private void updateTable(List<Appliance> appliances) {
        tableModel.setRowCount(0);

        for (Appliance appliance : appliances) {
            Object[] row = {
                appliance.getId(),
                appliance.getCode(),
                appliance.getName(),
                appliance.getBaseWatts() + "W",
                appliance.getApplianceType(),
                appliance.getCategory().getName(),
                appliance.isOn() ? "ON" : "OFF"
            };
            tableModel.addRow(row);
        }
    }

    private int getSelectedApplianceId() {
        int selectedRow = applianceTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appliance first.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        return (int) tableModel.getValueAt(selectedRow, 0);
    }

    private void viewSelectedAppliance() {
        int id = getSelectedApplianceId();
        if (id == -1) return;

        Appliance appliance = applianceController.getAppliance(id);
        if (appliance != null) {
            String info = String.format(
                "Code: %s\nName: %s\nBase Watts: %dW\nType: %s\nCategory: %s (Priority: %d)\nStatus: %s",
                appliance.getCode(),
                appliance.getName(),
                appliance.getBaseWatts(),
                appliance.getApplianceType(),
                appliance.getCategory().getName(),
                appliance.getCategory().getPriorityLevel(),
                appliance.isOn() ? "ON" : "OFF"
            );
            JOptionPane.showMessageDialog(this, info, "Appliance Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void editSelectedAppliance() {
        int id = getSelectedApplianceId();
        if (id == -1) return;

        controller.getMainFrame().showEditApplianceForm(id);
    }

    private void deleteSelectedAppliance() {
        int id = getSelectedApplianceId();
        if (id == -1) return;

        Appliance appliance = applianceController.getAppliance(id);
        if (appliance == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete \"" + appliance.getName() + "\"?\n(This is a soft delete - data can be recovered)",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (applianceController.deleteAppliance(id)) {
                JOptionPane.showMessageDialog(this, "Appliance deleted successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                refresh();
                controller.getMainFrame().getDashboardPanel().refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete appliance.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Custom cell renderer for status column.
     */
    private class StatusCellRenderer extends JLabel implements TableCellRenderer {
        public StatusCellRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Arial", Font.BOLD, 11));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            String status = (String) value;

            if ("ON".equals(status)) {
                setBackground(new Color(76, 175, 80));
                setForeground(Color.WHITE);
            } else {
                setBackground(new Color(200, 200, 200));
                setForeground(Color.BLACK);
            }

            if (isSelected) {
                setBorder(BorderFactory.createLineBorder(table.getSelectionBackground(), 2));
            } else {
                setBorder(null);
            }

            setText(status);
            return this;
        }
    }
}
