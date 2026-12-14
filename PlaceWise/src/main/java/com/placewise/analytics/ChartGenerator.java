package com.placewise.analytics;

import com.placewise.util.ThemeManager;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.*;
import java.util.Map;

/**
 * Generates modern, publication-quality JFreeChart charts styled to match the PlaceWise UI theme.
 * Fully theme-aware with support for light and dark palettes, and flat modern bars (StandardBarPainter).
 */
public class ChartGenerator {

    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_PURPLE = new Color(99, 102, 241);

    /**
     * Creates a Bar Chart for Branch-wise placements.
     */
    public static ChartPanel createBranchPlacementsChart(Map<String, Integer> branchData) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (branchData != null) {
            branchData.forEach((branch, count) -> dataset.addValue(count, "Placed Students", branch));
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Placements by Engineering Branch",
                "Branch",
                "Number of Students Placed",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        styleCategoryChart(chart, ACCENT_BLUE);
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(450, 280));
        panel.setBackground(ThemeManager.getInstance().chartBg());
        return panel;
    }

    /**
     * Creates a Pie Chart for Application status breakdown.
     */
    public static ChartPanel createApplicationStatusChart(Map<String, Integer> statusData) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        if (statusData != null) {
            statusData.forEach((status, count) -> {
                if (count > 0) {
                    dataset.setValue(status.replace("_", " "), count);
                }
            });
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Application Status Breakdown",
                dataset,
                true, true, false
        );

        ThemeManager tm = ThemeManager.getInstance();
        Color bg = tm.chartBg();
        Color text = tm.chartText();
        Color titleColor = tm.textPrimary();

        chart.setBackgroundPaint(bg);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        chart.getTitle().setPaint(titleColor);

        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(bg);
            chart.getLegend().setItemPaint(text);
        }

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        plot.setBackgroundPaint(bg);
        plot.setOutlineVisible(false);
        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
        plot.setLabelPaint(text);
        plot.setLabelBackgroundPaint(bg);
        plot.setLabelOutlinePaint(tm.chartGrid());
        plot.setShadowPaint(null);

        // Custom palette
        Color[] colors = {
                new Color(59, 130, 246),
                new Color(99, 102, 241),
                new Color(249, 115, 22),
                new Color(34, 197, 94),
                new Color(239, 68, 68),
                new Color(168, 85, 247)
        };
        int idx = 0;
        for (Comparable<?> key : dataset.getKeys()) {
            plot.setSectionPaint(key, colors[idx % colors.length]);
            idx++;
        }

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(450, 280));
        panel.setBackground(bg);
        return panel;
    }

    /**
     * Creates a Bar Chart for Package/CTC distribution.
     */
    public static ChartPanel createSalaryDistributionChart(Map<String, Integer> salaryData) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (salaryData != null) {
            salaryData.forEach((range, count) -> dataset.addValue(count, "Offers", range));
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "CTC Package Distribution (LPA)",
                "Salary Bracket",
                "Total Offers Extended",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        styleCategoryChart(chart, ACCENT_PURPLE);
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(450, 280));
        panel.setBackground(ThemeManager.getInstance().chartBg());
        return panel;
    }

    /**
     * Creates an ATS score improvement comparison chart.
     */
    public static ChartPanel createScoreComparisonChart(int oldScore, int newScore, String driveRole) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(oldScore, "Score", "Previous Resume");
        dataset.addValue(newScore, "Score", "Revised Resume");

        JFreeChart chart = ChartFactory.createBarChart(
                "ATS Score Improvement: " + (driveRole != null ? driveRole : "Target Role"),
                "Resume Version",
                "ATS Match Score (0 - 100)",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        styleCategoryChart(chart, newScore >= oldScore ? new Color(34, 197, 94) : new Color(249, 115, 22));
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(450, 260));
        panel.setBackground(ThemeManager.getInstance().chartBg());
        return panel;
    }

    private static void styleCategoryChart(JFreeChart chart, Color barColor) {
        ThemeManager tm = ThemeManager.getInstance();
        Color bg = tm.chartBg();
        Color grid = tm.chartGrid();
        Color text = tm.chartText();
        Color titleColor = tm.textPrimary();

        chart.setBackgroundPaint(bg);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        chart.getTitle().setPaint(titleColor);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(bg);
        plot.setDomainGridlinePaint(grid);
        plot.setRangeGridlinePaint(grid);
        plot.setOutlineVisible(false);

        // Style axes
        if (plot.getDomainAxis() != null) {
            plot.getDomainAxis().setLabelPaint(text);
            plot.getDomainAxis().setTickLabelPaint(text);
        }
        if (plot.getRangeAxis() != null) {
            plot.getRangeAxis().setLabelPaint(text);
            plot.getRangeAxis().setTickLabelPaint(text);
        }

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        // Use flat bars (StandardBarPainter, no glossy gradient) as specified in requirements
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, barColor);
        renderer.setDrawBarOutline(false);
        renderer.setMaximumBarWidth(0.18);
        renderer.setShadowVisible(false);
    }
}
