package sportrent.analytics.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import sportrent.analytics.controller.AnalyticsController;
import sportrent.analytics.model.EquipmentStatistics;
import sportrent.analytics.model.MonthlyStatistics;
import sportrent.analytics.model.RentalStatistics;
import sportrent.user.model.User;
import sportrent.user.view.AdminDashboard;
import sportrent.user.view.LoginView;

public class AnalyticsDashboard extends JFrame {

    // ==========================================
    // CURRENT ADMIN SESSION
    // ==========================================

    private final User currentUser;

    private final AnalyticsController controller =
            new AnalyticsController();

    private final Color NAVY = new Color(25, 42, 70);
    private final Color BACKGROUND = new Color(240, 243, 248);
    private final Color BLUE = new Color(52, 120, 185);
    private final Color GREEN = new Color(39, 145, 90);
    private final Color ORANGE = new Color(230, 155, 35);
    private final Color RED = new Color(200, 65, 65);
    private final Color PURPLE = new Color(125, 85, 170);

    private JLabel totalLabel;
    private JLabel pendingLabel;
    private JLabel approvedLabel;
    private JLabel rejectedLabel;
    private JLabel returnedLabel;
    private JLabel overdueLabel;
    private JLabel feesLabel;

    private JLabel statusLabel;

    private JPanel chartContainer;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AnalyticsDashboard(User currentUser) {

        if (currentUser == null ||

                currentUser.getUserId() == null ||

                currentUser.getUserId().trim().isEmpty() ||

                !"Admin".equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Admin access is required."
            );
        }

        this.currentUser = currentUser;

        setTitle("SportRent - Sport Analytics");

        setSize(1280, 850);

        setMinimumSize(new Dimension(950, 650));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                backToDashboard();
            }
        });

        initializeUI();

        // Initial loading must validate Admin access.
        // Security errors are passed to AdminDashboard.

        try {

            loadDashboardData();

        } catch (SecurityException e) {

            clearDashboardData();

            dispose();

            throw e;

        } catch (SQLException e) {

            clearDashboardData();

            dispose();

            throw new IllegalStateException(
                    "Unable to load analytics data.", e);
        }
    }

    // ==========================================
    // INITIALIZE USER INTERFACE
    // ==========================================

    private void initializeUI() {

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(BACKGROUND);

        setContentPane(mainPanel);

        // HEADER

        JPanel header =
                new JPanel(new BorderLayout());

        header.setBackground(NAVY);

        header.setBorder(
                new EmptyBorder(20, 25, 20, 25));

        JPanel titlePanel = new JPanel(
                new GridLayout(2, 1, 0, 5));

        titlePanel.setOpaque(false);

        JLabel title = new JLabel(
                "SPORTRENT | SPORT ANALYTICS");

        title.setFont(new Font(
                "Arial", Font.BOLD, 24));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Rental Performance and Equipment Insights");

        subtitle.setFont(new Font(
                "Arial", Font.PLAIN, 13));

        subtitle.setForeground(
                new Color(210, 220, 235));

        titlePanel.add(title);

        titlePanel.add(subtitle);

        JButton refreshButton = new JButton(
                "Refresh Data");

        refreshButton.setFont(
                new Font("Arial", Font.BOLD, 13));

        refreshButton.setBackground(Color.WHITE);

        refreshButton.setForeground(NAVY);

        refreshButton.setFocusPainted(false);

        refreshButton.addActionListener(
                e -> refreshDashboardData());

        header.add(titlePanel, BorderLayout.CENTER);

        header.add(refreshButton, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // DASHBOARD CONTENT

        JPanel contentPanel = new JPanel(
                new BorderLayout(15, 15));

        contentPanel.setBackground(BACKGROUND);

        contentPanel.setBorder(
                new EmptyBorder(20, 20, 20, 20));

        // SUMMARY CARDS

        JPanel summaryPanel =
                new JPanel(new GridLayout(2, 4, 12, 12));

        summaryPanel.setOpaque(false);

        totalLabel = createValueLabel(NAVY);

        pendingLabel = createValueLabel(ORANGE);

        approvedLabel = createValueLabel(BLUE);

        rejectedLabel = createValueLabel(RED);

        returnedLabel = createValueLabel(GREEN);

        overdueLabel = createValueLabel(RED);

        feesLabel = createValueLabel(PURPLE);

        summaryPanel.add(createCard(
                "Total Rental Requests", totalLabel, NAVY));

        summaryPanel.add(createCard(
                "Pending Rentals", pendingLabel, ORANGE));

        summaryPanel.add(createCard(
                "Approved Rentals", approvedLabel, BLUE));

        summaryPanel.add(createCard(
                "Rejected Rentals", rejectedLabel, RED));

        summaryPanel.add(createCard(
                "Returned Rentals", returnedLabel, GREEN));

        summaryPanel.add(createCard(
                "Overdue Rentals", overdueLabel, RED));

        summaryPanel.add(createCard(
                "Total Rental Fees (RM)", feesLabel, PURPLE));

        JPanel emptyPanel = new JPanel();

        emptyPanel.setOpaque(false);

        summaryPanel.add(emptyPanel);

        contentPanel.add(
                summaryPanel, BorderLayout.NORTH);

        // CHART CONTAINER

        chartContainer = new JPanel(
                new GridLayout(2, 2, 15, 15));

        chartContainer.setOpaque(false);

        contentPanel.add(
                chartContainer, BorderLayout.CENTER);

        JScrollPane scrollPane =
                new JScrollPane(contentPanel);

        scrollPane.setBorder(null);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        mainPanel.add(
                scrollPane, BorderLayout.CENTER);

        // ======================================
        // FOOTER AND NAVIGATION
        // ======================================

        JPanel footerPanel = new JPanel(
                new BorderLayout(15, 0));

        footerPanel.setBackground(Color.WHITE);

        footerPanel.setBorder(
                new EmptyBorder(12, 20, 12, 20));

        JPanel informationPanel = new JPanel(
                new GridLayout(2, 1, 0, 5));

        informationPanel.setOpaque(false);

        statusLabel = new JLabel(
                "Loading analytics data...");

        statusLabel.setFont(
                new Font("Arial", Font.PLAIN, 12));

        statusLabel.setForeground(Color.DARK_GRAY);

        JLabel adminLabel = new JLabel(

                "Logged in as: "

                + currentUser.getFullName()

                + " | Admin ID: "

                + currentUser.getUserId());

        adminLabel.setFont(
                new Font("Arial", Font.PLAIN, 12));

        adminLabel.setForeground(NAVY);

        informationPanel.add(statusLabel);

        informationPanel.add(adminLabel);

        JButton backButton = new JButton(
                "Back to Dashboard");

        backButton.setFont(
                new Font("Arial", Font.BOLD, 13));

        backButton.setBackground(NAVY);

        backButton.setForeground(Color.WHITE);

        backButton.setFocusPainted(false);

        backButton.setPreferredSize(
                new Dimension(180, 40));

        backButton.addActionListener(
                e -> backToDashboard());

        footerPanel.add(
                informationPanel, BorderLayout.CENTER);

        footerPanel.add(
                backButton, BorderLayout.EAST);

        mainPanel.add(
                footerPanel, BorderLayout.SOUTH);
    }

    // ==========================================
    // CREATE SUMMARY CARD
    // ==========================================

    private JLabel createValueLabel(Color color) {

        JLabel label = new JLabel("--");

        label.setFont(
                new Font("Arial", Font.BOLD, 28));

        label.setForeground(color);

        return label;
    }

    private JPanel createCard(

            String title,

            JLabel valueLabel,

            Color accentColor) {

        JPanel card = new JPanel(
                new BorderLayout(5, 8));

        card.setBackground(Color.WHITE);

        card.setBorder(

                BorderFactory.createCompoundBorder(

                        BorderFactory.createMatteBorder(

                                0, 5, 0, 0, accentColor),

                        new EmptyBorder(12, 15, 12, 15)

                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        titleLabel.setForeground(Color.DARK_GRAY);

        card.add(titleLabel, BorderLayout.NORTH);

        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // ==========================================
    // CLEAR DASHBOARD DATA
    // ==========================================

    private void clearDashboardData() {

        totalLabel.setText("--");

        pendingLabel.setText("--");

        approvedLabel.setText("--");

        rejectedLabel.setText("--");

        returnedLabel.setText("--");

        overdueLabel.setText("--");

        feesLabel.setText("--");

        chartContainer.removeAll();

        chartContainer.revalidate();

        chartContainer.repaint();
    }

    // ==========================================
    // LOAD DATABASE STATISTICS
    // AUTHENTICATED ADMIN REQUIRED
    // ==========================================

    private void loadDashboardData()
            throws SQLException {

        // Controller validates the Admin account
        // before retrieving each set of statistics.

        RentalStatistics rentalStats =
                controller.getRentalStatistics(currentUser);

        List<EquipmentStatistics> equipmentStats =
                controller.getEquipmentStatistics(currentUser);

        List<MonthlyStatistics> monthlyStats =
                controller.getMonthlyStatistics(currentUser);

        totalLabel.setText(

                String.valueOf(
                        rentalStats.getTotalRentals()));

        pendingLabel.setText(

                String.valueOf(
                        rentalStats.getPendingRentals()));

        approvedLabel.setText(

                String.valueOf(
                        rentalStats.getApprovedRentals()));

        rejectedLabel.setText(

                String.valueOf(
                        rentalStats.getRejectedRentals()));

        returnedLabel.setText(

                String.valueOf(
                        rentalStats.getReturnedRentals()));

        overdueLabel.setText(

                String.valueOf(
                        rentalStats.getOverdueRentals()));

        feesLabel.setText(

                String.format("%.2f",
                        rentalStats.getTotalRentalFees()));

        chartContainer.removeAll();

        chartContainer.add(
                createStatusChart(rentalStats));

        chartContainer.add(
                createEquipmentChart(equipmentStats));

        chartContainer.add(
                createMonthlyRentalChart(monthlyStats));

        chartContainer.add(
                createMonthlyFeesChart(monthlyStats));

        chartContainer.revalidate();

        chartContainer.repaint();

        statusLabel.setText(
                "Data loaded successfully from SportRent database.");
    }

    // ==========================================
    // REFRESH DASHBOARD DATA
    // ==========================================

    private void refreshDashboardData() {

        try {

            loadDashboardData();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearDashboardData();

            statusLabel.setText(
                    "Failed to load analytics data.");

            e.printStackTrace();

            showDatabaseError();
        }
    }

    // ==========================================
    // HANDLE UNAUTHORIZED ACCESS
    // ==========================================

    private void handleAccessDenied() {

        clearDashboardData();

        statusLabel.setText("Access denied.");

        JOptionPane.showMessageDialog(

                this,

                "Access denied.\n"

                + "Your account is inactive or unauthorized.\n"

                + "Please log in again.",

                "Access Denied",

                JOptionPane.ERROR_MESSAGE
        );

        LoginView loginView = new LoginView();

        loginView.setVisible(true);

        dispose();
    }

    // ==========================================
    // HANDLE DATABASE ERROR
    // ==========================================

    private void showDatabaseError() {

        JOptionPane.showMessageDialog(

                this,

                "Unable to load analytics data.\n"

                + "Please check your database connection.",

                "Analytics Error",

                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==========================================
    // PIE CHART - RENTAL STATUS
    // ==========================================

    private ChartPanel createStatusChart(
            RentalStatistics stats) {

        DefaultPieDataset<String> dataset =
                new DefaultPieDataset<>();

        dataset.setValue(
                "Pending", stats.getPendingRentals());

        dataset.setValue(
                "Approved", stats.getApprovedRentals());

        dataset.setValue(
                "Rejected", stats.getRejectedRentals());

        dataset.setValue(
                "Returned", stats.getReturnedRentals());

        dataset.setValue(
                "Overdue", stats.getOverdueRentals());

        JFreeChart chart = ChartFactory.createPieChart(

                "Rental Status Distribution",

                dataset,

                true,

                true,

                false
        );

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();

        plot.setSectionPaint("Pending", ORANGE);

        plot.setSectionPaint("Approved", BLUE);

        plot.setSectionPaint("Rejected", RED);

        plot.setSectionPaint("Returned", GREEN);

        plot.setSectionPaint("Overdue", PURPLE);

        plot.setBackgroundPaint(Color.WHITE);

        plot.setOutlineVisible(false);

        plot.setIgnoreZeroValues(true);

        return createChartPanel(chart);
    }

    // ==========================================
    // BAR CHART - EQUIPMENT POPULARITY
    // ==========================================

    private ChartPanel createEquipmentChart(
            List<EquipmentStatistics> statistics) {

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (EquipmentStatistics item : statistics) {

            dataset.addValue(

                    item.getTotalRentals(),

                    "Rentals",

                    item.getEquipmentName()
            );
        }

        JFreeChart chart = ChartFactory.createBarChart(

                "Equipment Popularity",

                "Sports Equipment",

                "Number of Rentals",

                dataset,

                PlotOrientation.HORIZONTAL,

                false,

                true,

                false
        );

        styleCategoryChart(chart, BLUE, true);

        return createChartPanel(chart);
    }

    // ==========================================
    // LINE CHART - MONTHLY RENTAL TREND
    // ==========================================

    private ChartPanel createMonthlyRentalChart(
            List<MonthlyStatistics> statistics) {

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (MonthlyStatistics item : statistics) {

            dataset.addValue(

                    item.getTotalRentals(),

                    "Rentals",

                    item.getMonth()
            );
        }

        JFreeChart chart = ChartFactory.createLineChart(

                "Monthly Rental Trend",

                "Month",

                "Number of Rentals",

                dataset,

                PlotOrientation.VERTICAL,

                false,

                true,

                false
        );

        styleCategoryChart(chart, GREEN, true);

        org.jfree.chart.renderer.category.LineAndShapeRenderer renderer =

                (org.jfree.chart.renderer.category.LineAndShapeRenderer)

                        chart.getCategoryPlot().getRenderer();

        renderer.setSeriesShapesVisible(0, true);

        renderer.setSeriesShapesFilled(0, true);

        return createChartPanel(chart);
    }

    // ==========================================
    // BAR CHART - MONTHLY RENTAL FEES
    // ==========================================

    private ChartPanel createMonthlyFeesChart(
            List<MonthlyStatistics> statistics) {

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (MonthlyStatistics item : statistics) {

            dataset.addValue(

                    item.getTotalRentalFees(),

                    "Rental Fees",

                    item.getMonth()
            );
        }

        JFreeChart chart = ChartFactory.createBarChart(

                "Monthly Rental Fees",

                "Month",

                "Rental Fees (RM)",

                dataset,

                PlotOrientation.VERTICAL,

                false,

                true,

                false
        );

        styleCategoryChart(chart, PURPLE, false);

        return createChartPanel(chart);
    }

    // ==========================================
    // CHART DESIGN
    // ==========================================

    private void styleCategoryChart(

            JFreeChart chart,

            Color color,

            boolean integerAxis) {

        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(Color.WHITE);

        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        plot.setOutlineVisible(false);

        plot.getRenderer().setSeriesPaint(0, color);

        if (integerAxis) {

            org.jfree.chart.axis.NumberAxis axis =

                    (org.jfree.chart.axis.NumberAxis)

                            plot.getRangeAxis();

            axis.setStandardTickUnits(

                    org.jfree.chart.axis.NumberAxis

                            .createIntegerTickUnits());
        }
    }

    private ChartPanel createChartPanel(JFreeChart chart) {

        chart.setBackgroundPaint(Color.WHITE);

        chart.getTitle().setFont(

                new Font("Arial", Font.BOLD, 16));

        chart.getTitle().setPaint(NAVY);

        ChartPanel panel = new ChartPanel(chart);

        panel.setPreferredSize(
                new Dimension(500, 280));

        panel.setBorder(
                new EmptyBorder(8, 8, 8, 8));

        panel.setMouseWheelEnabled(true);

        return panel;
    }

    // ==========================================
    // BACK TO ADMIN DASHBOARD
    // ==========================================

    private void backToDashboard() {

        try {

            AdminDashboard dashboard =
                    new AdminDashboard(currentUser);

            dashboard.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (RuntimeException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(

                    this,

                    "Unable to return to Admin Dashboard.",

                    "Navigation Error",

                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}