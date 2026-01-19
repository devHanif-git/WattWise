package com.wattwise.views;

import com.wattwise.controllers.EnergyController;
import com.wattwise.controllers.MainController;
import com.wattwise.controllers.EnergyController.TurnOnResult;
import com.wattwise.dao.ApplianceDAO;
import com.wattwise.models.Appliance;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

/**
 * Dashboard panel showing real-time power usage and controls.
 */
public class DashboardPanel extends JPanel {
    private MainController controller;
    private EnergyController energyController;
    private ApplianceDAO applianceDAO;

    private JLabel currentLoadLabel;
    private JLabel maxLoadLabel;
    private JProgressBar loadProgressBar;
    private JPanel applianceControlPanel;
    private ChartPanel chartPanel;

    public DashboardPanel(MainController controller) {
        this.controller = controller;
        this.energyController = controller.getEnergyController();
        this.applianceDAO = new ApplianceDAO();
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 245, 245));

        // Top panel - Load meter
        JPanel loadMeterPanel = createLoadMeterPanel();
        add(loadMeterPanel, BorderLayout.NORTH);

        // Center - Split between chart and controls
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        // Left - Chart
        JPanel chartContainer = createChartPanel();
        splitPane.setLeftComponent(chartContainer);

        // Right - Quick controls
        JScrollPane controlsScrollPane = createApplianceControlsPanel();
        splitPane.setRightComponent(controlsScrollPane);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createLoadMeterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(76, 175, 80), 2),
            "Power Load Monitor",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14)
        ));
        panel.setBackground(Color.WHITE);

        // Labels panel
        JPanel labelsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        labelsPanel.setBackground(Color.WHITE);

        currentLoadLabel = new JLabel("Current: 0W");
        currentLoadLabel.setFont(new Font("Arial", Font.BOLD, 24));

        maxLoadLabel = new JLabel("/ Max: 3000W");
        maxLoadLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        maxLoadLabel.setForeground(Color.GRAY);

        labelsPanel.add(currentLoadLabel);
        labelsPanel.add(maxLoadLabel);

        // Progress bar
        loadProgressBar = new JProgressBar(0, 100);
        loadProgressBar.setStringPainted(true);
        loadProgressBar.setPreferredSize(new Dimension(0, 30));
        loadProgressBar.setFont(new Font("Arial", Font.BOLD, 12));

        panel.add(labelsPanel, BorderLayout.NORTH);
        panel.add(loadProgressBar, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            "Power Distribution",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);

        // Create initial empty chart
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("No devices ON", 1);

        JFreeChart chart = ChartFactory.createPieChart(
            null,
            dataset,
            true,
            true,
            false
        );

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(null);
        plot.setSectionPaint("No devices ON", new Color(200, 200, 200));

        chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(400, 300));
        panel.add(chartPanel, BorderLayout.CENTER);

        return panel;
    }

    private JScrollPane createApplianceControlsPanel() {
        applianceControlPanel = new JPanel();
        applianceControlPanel.setLayout(new BoxLayout(applianceControlPanel, BoxLayout.Y_AXIS));
        applianceControlPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            "Quick Controls",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12)
        ));
        applianceControlPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(applianceControlPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        return scrollPane;
    }

    /**
     * Refresh the dashboard data.
     */
    public void refresh() {
        energyController.refreshSettings();
        updateLoadMeter();
        updateChart();
        updateApplianceControls();
    }

    private void updateLoadMeter() {
        double currentLoad = energyController.getCurrentLoad();
        int maxLoad = energyController.getMaxLoad();
        double percentage = energyController.getLoadPercentage();

        currentLoadLabel.setText(String.format("Current: %.0fW", currentLoad));
        maxLoadLabel.setText(String.format("/ Max: %dW", maxLoad));

        loadProgressBar.setValue((int) percentage);
        loadProgressBar.setString(String.format("%.1f%%", percentage));

        // Color based on load level
        if (percentage >= 90) {
            loadProgressBar.setForeground(new Color(244, 67, 54)); // Red
            currentLoadLabel.setForeground(new Color(244, 67, 54));
        } else if (percentage >= 70) {
            loadProgressBar.setForeground(new Color(255, 152, 0)); // Orange
            currentLoadLabel.setForeground(new Color(255, 152, 0));
        } else {
            loadProgressBar.setForeground(new Color(76, 175, 80)); // Green
            currentLoadLabel.setForeground(new Color(76, 175, 80));
        }
    }

    private void updateChart() {
        List<Appliance> onAppliances = applianceDAO.findAllOn();
        DefaultPieDataset dataset = new DefaultPieDataset();

        if (onAppliances.isEmpty()) {
            dataset.setValue("No devices ON", 1);
        } else {
            for (Appliance appliance : onAppliances) {
                dataset.setValue(appliance.getName(), appliance.calculateCurrentWattage());
            }
        }

        JFreeChart chart = ChartFactory.createPieChart(null, dataset, true, true, false);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(null);

        // Custom colors
        Color[] colors = {
            new Color(76, 175, 80),   // Green
            new Color(33, 150, 243),  // Blue
            new Color(255, 152, 0),   // Orange
            new Color(156, 39, 176),  // Purple
            new Color(244, 67, 54),   // Red
            new Color(0, 188, 212),   // Cyan
        };

        int colorIndex = 0;
        for (Object key : dataset.getKeys()) {
            if (!"No devices ON".equals(key)) {
                plot.setSectionPaint((Comparable<?>) key, colors[colorIndex % colors.length]);
                colorIndex++;
            } else {
                plot.setSectionPaint((Comparable<?>) key, new Color(200, 200, 200));
            }
        }

        chartPanel.setChart(chart);
    }

    private void updateApplianceControls() {
        applianceControlPanel.removeAll();

        List<Appliance> appliances = applianceDAO.findAllActive();

        for (Appliance appliance : appliances) {
            JPanel controlRow = createApplianceControlRow(appliance);
            applianceControlPanel.add(controlRow);
            applianceControlPanel.add(Box.createVerticalStrut(5));
        }

        if (appliances.isEmpty()) {
            JLabel emptyLabel = new JLabel("No appliances found. Add some from the Appliances page.");
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            applianceControlPanel.add(emptyLabel);
        }

        applianceControlPanel.revalidate();
        applianceControlPanel.repaint();
    }

    private JPanel createApplianceControlRow(Appliance appliance) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        row.setBackground(Color.WHITE);

        // Left - Name and info
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(appliance.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel wattsLabel = new JLabel(String.format("%dW - %s",
            appliance.getBaseWatts(), appliance.getCategory().getName()));
        wattsLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        wattsLabel.setForeground(Color.GRAY);

        infoPanel.add(nameLabel);
        infoPanel.add(wattsLabel);

        // Right - Toggle button
        JToggleButton toggleBtn = new JToggleButton(appliance.isOn() ? "ON" : "OFF");
        toggleBtn.setSelected(appliance.isOn());
        toggleBtn.setPreferredSize(new Dimension(70, 35));
        toggleBtn.setFocusPainted(false);
        updateToggleButtonStyle(toggleBtn, appliance.isOn());

        toggleBtn.addActionListener(e -> {
            if (toggleBtn.isSelected()) {
                // Try to turn on
                TurnOnResult result = energyController.turnOn(appliance);
                if (result.isSuccess()) {
                    toggleBtn.setText("ON");
                    updateToggleButtonStyle(toggleBtn, true);

                    // Show message if auto-shutdown occurred
                    if (!result.getShutdownAppliances().isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                            result.getMessage(),
                            "Auto-Shutdown Notice",
                            JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    toggleBtn.setSelected(false);
                    JOptionPane.showMessageDialog(this,
                        result.getMessage(),
                        "Cannot Turn On",
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                // Turn off
                energyController.turnOff(appliance);
                toggleBtn.setText("OFF");
                updateToggleButtonStyle(toggleBtn, false);
            }
            refresh();
        });

        row.add(infoPanel, BorderLayout.CENTER);
        row.add(toggleBtn, BorderLayout.EAST);

        return row;
    }

    private void updateToggleButtonStyle(JToggleButton btn, boolean isOn) {
        if (isOn) {
            btn.setBackground(new Color(76, 175, 80));
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(200, 200, 200));
            btn.setForeground(Color.BLACK);
        }
    }
}
