package com.wattwise.views;

import com.wattwise.controllers.MainController;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window using CardLayout for panel navigation.
 */
public class MainFrame extends JFrame {
    private MainController controller;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    private DashboardPanel dashboardPanel;
    private ApplianceListPanel applianceListPanel;
    private ApplianceFormPanel applianceFormPanel;
    private SettingsPanel settingsPanel;

    // Panel identifiers
    public static final String DASHBOARD = "DASHBOARD";
    public static final String APPLIANCE_LIST = "APPLIANCE_LIST";
    public static final String APPLIANCE_FORM = "APPLIANCE_FORM";
    public static final String SETTINGS = "SETTINGS";

    public MainFrame(MainController controller) {
        this.controller = controller;
        initializeFrame();
        initializeComponents();
        showPanel(DASHBOARD);
    }

    private void initializeFrame() {
        setTitle("WattWise - Intelligent Home Energy Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel
        }
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        // Create navigation panel
        JPanel navPanel = createNavigationPanel();
        add(navPanel, BorderLayout.NORTH);

        // Create content panel with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // Initialize panels
        dashboardPanel = new DashboardPanel(controller);
        applianceListPanel = new ApplianceListPanel(controller);
        applianceFormPanel = new ApplianceFormPanel(controller);
        settingsPanel = new SettingsPanel(controller);

        // Add panels to card layout
        contentPanel.add(dashboardPanel, DASHBOARD);
        contentPanel.add(applianceListPanel, APPLIANCE_LIST);
        contentPanel.add(applianceFormPanel, APPLIANCE_FORM);
        contentPanel.add(settingsPanel, SETTINGS);

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createNavigationPanel() {
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        navPanel.setBackground(new Color(51, 51, 51));
        navPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Title
        JLabel titleLabel = new JLabel("WattWise");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(76, 175, 80));
        navPanel.add(titleLabel);

        navPanel.add(Box.createHorizontalStrut(30));

        // Navigation buttons
        JButton dashboardBtn = createNavButton("Dashboard", DASHBOARD);
        JButton appliancesBtn = createNavButton("Appliances", APPLIANCE_LIST);
        JButton settingsBtn = createNavButton("Settings", SETTINGS);

        navPanel.add(dashboardBtn);
        navPanel.add(appliancesBtn);
        navPanel.add(settingsBtn);

        return navPanel;
    }

    private JButton createNavButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(new Color(70, 70, 70));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> showPanel(panelName));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(76, 175, 80));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 70, 70));
            }
        });

        return button;
    }

    /**
     * Show a specific panel.
     */
    public void showPanel(String panelName) {
        cardLayout.show(contentPanel, panelName);

        // Refresh panel data when shown
        switch (panelName) {
            case DASHBOARD:
                dashboardPanel.refresh();
                break;
            case APPLIANCE_LIST:
                applianceListPanel.refresh();
                break;
            case SETTINGS:
                settingsPanel.refresh();
                break;
        }
    }

    /**
     * Show appliance form for adding new appliance.
     */
    public void showAddApplianceForm() {
        applianceFormPanel.setMode(ApplianceFormPanel.Mode.ADD, null);
        showPanel(APPLIANCE_FORM);
    }

    /**
     * Show appliance form for editing.
     */
    public void showEditApplianceForm(int applianceId) {
        applianceFormPanel.setMode(ApplianceFormPanel.Mode.EDIT, applianceId);
        showPanel(APPLIANCE_FORM);
    }

    /**
     * Refresh all panels.
     */
    public void refreshAll() {
        dashboardPanel.refresh();
        applianceListPanel.refresh();
        settingsPanel.refresh();
    }

    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }

    public ApplianceListPanel getApplianceListPanel() {
        return applianceListPanel;
    }
}
