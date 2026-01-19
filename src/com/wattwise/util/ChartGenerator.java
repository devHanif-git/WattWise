package com.wattwise.util;

import com.wattwise.dao.UsageLogDAO;
import com.wattwise.models.Appliance;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.*;
import java.util.List;

/**
 * Utility class for generating charts using JFreeChart.
 * Demonstrates third-party library integration for visualization.
 */
public class ChartGenerator {
    private UsageLogDAO logDAO;

    // Color palette for charts
    private static final Color[] CHART_COLORS = {
        new Color(76, 175, 80),   // Green
        new Color(33, 150, 243),  // Blue
        new Color(255, 152, 0),   // Orange
        new Color(156, 39, 176),  // Purple
        new Color(244, 67, 54),   // Red
        new Color(0, 188, 212),   // Cyan
        new Color(255, 193, 7),   // Amber
        new Color(121, 85, 72),   // Brown
    };

    public ChartGenerator() {
        this.logDAO = new UsageLogDAO();
    }

    /**
     * Create a pie chart showing power distribution among ON appliances.
     */
    public JFreeChart createPowerDistributionChart(List<Appliance> onAppliances) {
        DefaultPieDataset dataset = new DefaultPieDataset();

        if (onAppliances == null || onAppliances.isEmpty()) {
            dataset.setValue("No devices ON", 1);
        } else {
            for (Appliance appliance : onAppliances) {
                dataset.setValue(appliance.getName(), appliance.calculateCurrentWattage());
            }
        }

        JFreeChart chart = ChartFactory.createPieChart(
            "Current Power Distribution",
            dataset,
            true,  // legend
            true,  // tooltips
            false  // urls
        );

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(null);
        plot.setLabelFont(new Font("Arial", Font.PLAIN, 11));

        // Apply custom colors
        int colorIndex = 0;
        for (Object key : dataset.getKeys()) {
            if (!"No devices ON".equals(key)) {
                plot.setSectionPaint((Comparable<?>) key, CHART_COLORS[colorIndex % CHART_COLORS.length]);
                colorIndex++;
            } else {
                plot.setSectionPaint((Comparable<?>) key, new Color(200, 200, 200));
            }
        }

        return chart;
    }

    /**
     * Create a bar chart showing usage summary by appliance.
     */
    public JFreeChart createUsageSummaryChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        List<Object[]> summary = logDAO.getUsageSummary();

        if (summary.isEmpty()) {
            dataset.addValue(0, "Watts", "No data");
        } else {
            for (Object[] row : summary) {
                String name = (String) row[0];
                Double totalWatts = (Double) row[1];
                dataset.addValue(totalWatts, "Total Watts Used", name);
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(
            "Usage Summary by Appliance",
            "Appliance",
            "Total Watts",
            dataset,
            PlotOrientation.VERTICAL,
            false,  // legend
            true,   // tooltips
            false   // urls
        );

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(76, 175, 80));

        return chart;
    }

    /**
     * Create a pie chart showing category distribution.
     */
    public JFreeChart createCategoryDistributionChart(List<Appliance> appliances) {
        DefaultPieDataset dataset = new DefaultPieDataset();

        if (appliances == null || appliances.isEmpty()) {
            dataset.setValue("No appliances", 1);
        } else {
            // Count by category
            java.util.Map<String, Integer> categoryCounts = new java.util.HashMap<>();
            for (Appliance appliance : appliances) {
                String catName = appliance.getCategory().getName();
                categoryCounts.put(catName, categoryCounts.getOrDefault(catName, 0) + 1);
            }

            for (java.util.Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
                dataset.setValue(entry.getKey(), entry.getValue());
            }
        }

        JFreeChart chart = ChartFactory.createPieChart(
            "Appliances by Category",
            dataset,
            true,
            true,
            false
        );

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);

        // Category-specific colors
        plot.setSectionPaint("Critical", new Color(244, 67, 54));    // Red
        plot.setSectionPaint("High-Load", new Color(255, 152, 0));   // Orange
        plot.setSectionPaint("Low-Load", new Color(76, 175, 80));    // Green

        return chart;
    }
}
