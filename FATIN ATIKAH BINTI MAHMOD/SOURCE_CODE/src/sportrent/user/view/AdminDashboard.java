package sportrent.user.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import sportrent.user.model.User;

import sportrent.equipment.view.AdminEquipmentView;
import sportrent.rental.view.AdminRentalView;
import sportrent.reward.view.AdminRewardView;
import sportrent.calculation.view.AdminCalculationView;
import sportrent.analytics.view.AnalyticsDashboard;

public class AdminDashboard extends JFrame {

    // ==========================================
    // CURRENT ADMIN SESSION
    // ==========================================

    private final User currentUser;

    // ==========================================
    // COLOUR THEME
    // ==========================================

    private final Color NAVY =
            new Color(20, 45, 78);

    private final Color BACKGROUND =
            new Color(241, 245, 249);

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AdminDashboard(User currentUser) {

        if (currentUser == null
                || !"Admin".equals(currentUser.getRole())
                || !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Admin access is required.");
        }

        this.currentUser = currentUser;

        setTitle("SportRent - Admin Dashboard");

        setSize(1050, 750);

        setMinimumSize(
                new Dimension(950, 650));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE);

        initializeUI();
    }

    // ==========================================
    // INITIALIZE USER INTERFACE
    // ==========================================

    private void initializeUI() {

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(BACKGROUND);

        mainPanel.add(
                createHeader(),
                BorderLayout.NORTH);

        mainPanel.add(
                createDashboard(),
                BorderLayout.CENTER);

        mainPanel.add(
                createFooter(),
                BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    // ==========================================
    // HEADER
    // ==========================================

    private JPanel createHeader() {

        JPanel header =
                new JPanel(new BorderLayout());

        header.setBackground(NAVY);

        header.setBorder(
                new EmptyBorder(22, 30, 22, 30));

        JPanel titlePanel = new JPanel();

        titlePanel.setOpaque(false);

        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS));

        JLabel title =
                new JLabel("SPORTRENT");

        title.setFont(new Font(
                "Arial", Font.BOLD, 30));

        title.setForeground(Color.WHITE);

        JLabel subtitle =
                new JLabel("Admin Dashboard");

        subtitle.setFont(new Font(
                "Arial", Font.PLAIN, 15));

        subtitle.setForeground(
                new Color(203, 213, 225));

        titlePanel.add(title);

        titlePanel.add(
                Box.createVerticalStrut(5));

        titlePanel.add(subtitle);

        JLabel adminLabel =
                new JLabel("ADMINISTRATOR");

        adminLabel.setFont(new Font(
                "Arial", Font.BOLD, 14));

        adminLabel.setForeground(Color.WHITE);

        header.add(
                titlePanel,
                BorderLayout.WEST);

        header.add(
                adminLabel,
                BorderLayout.EAST);

        return header;
    }

    // ==========================================
    // DASHBOARD CONTENT
    // ==========================================

    private JPanel createDashboard() {

        JPanel content =
                new JPanel(new BorderLayout(0, 20));

        content.setBackground(BACKGROUND);

        content.setBorder(
                new EmptyBorder(25, 30, 25, 30));

        JPanel welcomePanel = new JPanel();

        welcomePanel.setOpaque(false);

        welcomePanel.setLayout(
                new BoxLayout(
                        welcomePanel,
                        BoxLayout.Y_AXIS));

        JLabel welcomeLabel = new JLabel(

                "Welcome, "
                + currentUser.getFullName()
                + "!");

        welcomeLabel.setFont(new Font(
                "Arial", Font.BOLD, 26));

        welcomeLabel.setForeground(NAVY);

        JLabel descriptionLabel = new JLabel(

                "Select a module to manage "
                + "the SportRent system.");

        descriptionLabel.setFont(new Font(
                "Arial", Font.PLAIN, 15));

        descriptionLabel.setForeground(
                Color.DARK_GRAY);

        JLabel userLabel = new JLabel(

                "User ID: "
                + currentUser.getUserId()

                + "  |  Role: "
                + currentUser.getRole());

        userLabel.setFont(new Font(
                "Arial", Font.PLAIN, 13));

        userLabel.setForeground(Color.GRAY);

        welcomePanel.add(welcomeLabel);

        welcomePanel.add(
                Box.createVerticalStrut(8));

        welcomePanel.add(descriptionLabel);

        welcomePanel.add(
                Box.createVerticalStrut(8));

        welcomePanel.add(userLabel);

        // ======================================
        // SIX INTEGRATED MODULES
        // ======================================

        JPanel modulePanel = new JPanel(

                new GridLayout(2, 3, 18, 18));

        modulePanel.setOpaque(false);

        // ======================================
        // MODULE 01 - AISYAH
        // USER MANAGEMENT
        // ======================================

        modulePanel.add(createModuleCard(

                "01",

                "User Management",

                "Manage student accounts",

                () -> openUserManagement()
        ));

        // ======================================
        // MODULE 02 - AIN
        // SPORT EQUIPMENT
        // ======================================

        modulePanel.add(createModuleCard(

                "02",

                "Sport Equipment",

                "Manage equipment and inventory",

                () -> openSportEquipment()
        ));

        // ======================================
        // MODULE 03 - FATIN
        // RENTAL MANAGEMENT
        // ======================================

        modulePanel.add(createModuleCard(

                "03",

                "Rental Management",

                "Manage rental requests and returns",

                () -> openRentalManagement()
        ));

        // ======================================
        // MODULE 04 - RAIHANA
        // REWARD POINTS
        // ======================================

        modulePanel.add(createModuleCard(

                "04",

                "Reward Points",

                "Monitor student reward points "
                + "and transactions",

                () -> openRewardPoints()
        ));

        // ======================================
        // MODULE 05 - ZAZA
        // AUTOMATED CALCULATIONS
        // ======================================

        modulePanel.add(createModuleCard(

                "05",

                "Automated Calculations",

                "Monitor rental fees, penalties "
                + "and discounts",

                () -> openAutomatedCalculations()
        ));

        // ======================================
        // MODULE 06 - BALQIS
        // SPORT ANALYTICS
        // ======================================

        modulePanel.add(createModuleCard(

                "06",

                "Sport Analytics",

                "Monitor rental statistics "
                + "and performance",

                () -> openSportAnalytics()
        ));

        content.add(
                welcomePanel,
                BorderLayout.NORTH);

        content.add(
                modulePanel,
                BorderLayout.CENTER);

        return content;
    }

    // ==========================================
    // MODULE CARD
    // ==========================================

    private JPanel createModuleCard(

            String number,
            String title,
            String description,
            Runnable action) {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);

        card.setLayout(
                new BoxLayout(
                        card,
                        BoxLayout.Y_AXIS));

        card.setBorder(

                BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(
                                new Color(220, 226, 235)),

                        new EmptyBorder(
                                18, 12, 18, 12)
                )
        );

        JLabel numberLabel =
                new JLabel(number);

        numberLabel.setFont(new Font(
                "Arial", Font.BOLD, 30));

        numberLabel.setForeground(NAVY);

        numberLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel titleLabel =
                new JLabel(title);

        titleLabel.setFont(new Font(
                "Arial", Font.BOLD, 17));

        titleLabel.setForeground(NAVY);

        titleLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel descriptionLabel = new JLabel(

                "<html><center>"
                + description
                + "</center></html>");

        descriptionLabel.setFont(new Font(
                "Arial", Font.PLAIN, 13));

        descriptionLabel.setForeground(Color.GRAY);

        descriptionLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JButton openButton =
                new JButton("Open Module");

        openButton.setFont(new Font(
                "Arial", Font.BOLD, 13));

        openButton.setBackground(NAVY);

        openButton.setForeground(Color.WHITE);

        openButton.setFocusPainted(false);

        openButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        openButton.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        openButton.setMaximumSize(
                new Dimension(160, 38));

        openButton.addActionListener(
                e -> action.run());

        card.add(Box.createVerticalGlue());

        card.add(numberLabel);

        card.add(Box.createVerticalStrut(10));

        card.add(titleLabel);

        card.add(Box.createVerticalStrut(8));

        card.add(descriptionLabel);

        card.add(Box.createVerticalStrut(18));

        card.add(openButton);

        card.add(Box.createVerticalGlue());

        return card;
    }

    // ==========================================
    // FOOTER
    // ==========================================

    private JPanel createFooter() {

        JPanel footer =
                new JPanel(new BorderLayout());

        footer.setBackground(Color.WHITE);

        footer.setBorder(
                new EmptyBorder(15, 30, 15, 30));

        JLabel footerLabel = new JLabel(

                "SportRent | Sports Equipment "
                + "Rental Management System");

        footerLabel.setFont(new Font(
                "Arial", Font.PLAIN, 12));

        footerLabel.setForeground(Color.GRAY);

        JButton logoutButton =
                new JButton("Logout");

        logoutButton.setFont(new Font(
                "Arial", Font.BOLD, 13));

        logoutButton.setBackground(NAVY);

        logoutButton.setForeground(Color.WHITE);

        logoutButton.setFocusPainted(false);

        logoutButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        logoutButton.setPreferredSize(
                new Dimension(120, 38));

        logoutButton.addActionListener(
                e -> logout());

        footer.add(
                footerLabel,
                BorderLayout.WEST);

        footer.add(
                logoutButton,
                BorderLayout.EAST);

        return footer;
    }

    // ==========================================
    // MODULE 01 - USER MANAGEMENT
    // ==========================================

    private void openUserManagement() {

        try {

            UserManagementView view =
                    new UserManagementView(
                            currentUser);

            view.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied(e);

        } catch (RuntimeException e) {

            showNavigationError(
                    "User Management", e);
        }
    }

    // ==========================================
    // MODULE 02 - SPORT EQUIPMENT
    // ==========================================

    private void openSportEquipment() {

        try {

            AdminEquipmentView view =
                    new AdminEquipmentView(
                            currentUser);

            view.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied(e);

        } catch (RuntimeException e) {

            showNavigationError(
                    "Sport Equipment", e);
        }
    }

    // ==========================================
    // MODULE 03 - RENTAL MANAGEMENT
    // ==========================================

    private void openRentalManagement() {

        try {

            AdminRentalView view =
                    new AdminRentalView(
                            currentUser);

            view.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied(e);

        } catch (RuntimeException e) {

            showNavigationError(
                    "Rental Management", e);
        }
    }

    // ==========================================
    // MODULE 04 - REWARD POINTS
    // ==========================================

    private void openRewardPoints() {

        try {

            AdminRewardView view =
                    new AdminRewardView(
                            currentUser);

            view.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied(e);

        } catch (RuntimeException e) {

            showNavigationError(
                    "Reward Points", e);
        }
    }

    // ==========================================
    // MODULE 05 - AUTOMATED CALCULATIONS
    // ==========================================

    private void openAutomatedCalculations() {

        try {

            AdminCalculationView view =
                    new AdminCalculationView(
                            currentUser);

            view.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied(e);

        } catch (RuntimeException e) {

            showNavigationError(
                    "Automated Calculations", e);
        }
    }

    // ==========================================
    // MODULE 06 - SPORT ANALYTICS
    // ==========================================

    private void openSportAnalytics() {

        try {

            AnalyticsDashboard view =
                    new AnalyticsDashboard(
                            currentUser);

            view.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied(e);

        } catch (RuntimeException e) {

            showNavigationError(
                    "Sport Analytics", e);
        }
    }

    // ==========================================
    // HANDLE UNAUTHORIZED ACCESS
    // ==========================================

    private void handleAccessDenied(
            SecurityException e) {

        JOptionPane.showMessageDialog(

                this,

                "Access denied.\n"

                + "Your account is inactive "
                + "or unauthorized.\n"

                + "Please log in again.",

                "Access Denied",

                JOptionPane.ERROR_MESSAGE
        );

        LoginView loginView =
                new LoginView();

        loginView.setVisible(true);

        dispose();
    }

    // ==========================================
    // HANDLE MODULE NAVIGATION ERROR
    // ==========================================

    private void showNavigationError(

            String moduleName,
            RuntimeException e) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(

                this,

                "Unable to open "
                + moduleName
                + ".\n"

                + "Please check the database "
                + "connection or try again.",

                "Navigation Error",

                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(

                this,

                "Are you sure you want to logout?",

                "Confirm Logout",

                JOptionPane.YES_NO_OPTION,

                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            LoginView loginView =
                    new LoginView();

            loginView.setVisible(true);

            dispose();
        }
    }
}