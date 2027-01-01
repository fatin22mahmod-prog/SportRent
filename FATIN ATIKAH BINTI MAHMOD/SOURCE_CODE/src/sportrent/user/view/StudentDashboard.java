package sportrent.user.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import sportrent.user.model.User;

import sportrent.equipment.view.StudentEquipmentView;
import sportrent.rental.view.StudentRentalView;
import sportrent.reward.view.StudentRewardView;
import sportrent.calculation.view.StudentCalculationView;

public class StudentDashboard extends JFrame {

    // ==========================================
    // CURRENT STUDENT SESSION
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

    public StudentDashboard(User currentUser) {

        if (currentUser == null
                || !"Student".equals(currentUser.getRole())
                || !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Student access is required.");
        }

        this.currentUser = currentUser;

        setTitle("SportRent - Student Dashboard");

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
                new JLabel("Student Dashboard");

        subtitle.setFont(new Font(
                "Arial", Font.PLAIN, 15));

        subtitle.setForeground(
                new Color(203, 213, 225));

        titlePanel.add(title);

        titlePanel.add(
                Box.createVerticalStrut(5));

        titlePanel.add(subtitle);

        JLabel studentLabel =
                new JLabel("STUDENT");

        studentLabel.setFont(new Font(
                "Arial", Font.BOLD, 14));

        studentLabel.setForeground(Color.WHITE);

        header.add(
                titlePanel,
                BorderLayout.WEST);

        header.add(
                studentLabel,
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

                "Select a module to access "
                + "SportRent services.");

        descriptionLabel.setFont(new Font(
                "Arial", Font.PLAIN, 15));

        descriptionLabel.setForeground(
                Color.DARK_GRAY);

        JLabel userLabel = new JLabel(

                "Student ID: "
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
        // SIX INTEGRATED STUDENT SERVICES
        // ======================================

        JPanel modulePanel = new JPanel(

                new GridLayout(2, 3, 18, 18));

        modulePanel.setOpaque(false);

        // ======================================
        // MODULE 01 - AIN
        // BROWSE EQUIPMENT
        // ======================================

        modulePanel.add(createModuleCard(

                "01",

                "Browse Equipment",

                "View available sports equipment",

                () -> openBrowseEquipment()
        ));

        // ======================================
        // MODULE 02 - FATIN
        // RENT EQUIPMENT
        // ======================================

        modulePanel.add(createModuleCard(

                "02",

                "Rent Equipment",

                "Submit a rental request",

                () -> openRentalManagement()
        ));

        // ======================================
        // MODULE 03 - FATIN
        // RENTAL HISTORY
        // ======================================

        modulePanel.add(createModuleCard(

                "03",

                "Rental History",

                "Track rental status and due dates",

                () -> openRentalManagement()
        ));

        // ======================================
        // MODULE 04 - RAIHANA
        // REWARD POINTS
        // ======================================

        modulePanel.add(createModuleCard(

                "04",

                "Reward Points",

                "View and redeem reward points",

                () -> openRewardPoints()
        ));

        // ======================================
        // MODULE 05 - ZAZA
        // RENTAL FEES
        // ======================================

        modulePanel.add(createModuleCard(

                "05",

                "Rental Fees",

                "View rental charges, penalties "
                + "and discounts",

                () -> openRentalFees()
        ));

        // ======================================
        // MODULE 06 - AISYAH
        // MY PROFILE
        // ======================================

        modulePanel.add(createModuleCard(

                "06",

                "My Profile",

                "View account information",

                () -> showProfile()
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
    // MODULE 01 - BROWSE EQUIPMENT
    // ==========================================

    private void openBrowseEquipment() {

        try {

            StudentEquipmentView view =
                    new StudentEquipmentView(
                            currentUser);

            view.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied(e);

        } catch (RuntimeException e) {

            showNavigationError(
                    "Browse Equipment", e);
        }
    }

    // ==========================================
    // MODULE 02 & 03 - RENTAL MANAGEMENT
    // ==========================================

    private void openRentalManagement() {

        try {

            StudentRentalView view =
                    new StudentRentalView(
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

            StudentRewardView view =
                    new StudentRewardView(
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
    // MODULE 05 - RENTAL FEES
    // ==========================================

    private void openRentalFees() {

        try {

            StudentCalculationView view =
                    new StudentCalculationView(
                            currentUser);

            view.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied(e);

        } catch (RuntimeException e) {

            showNavigationError(
                    "Rental Fees", e);
        }
    }

    // ==========================================
    // MODULE 06 - MY PROFILE
    // ==========================================

    private void showProfile() {

        JPanel profilePanel =
                new JPanel(
                        new GridLayout(7, 2, 12, 12));

        profilePanel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        addProfileRow(

                profilePanel,

                "Student ID:",

                currentUser.getUserId());

        addProfileRow(

                profilePanel,

                "Full Name:",

                currentUser.getFullName());

        addProfileRow(

                profilePanel,

                "Username:",

                currentUser.getUsername());

        addProfileRow(

                profilePanel,

                "Email:",

                currentUser.getEmail());

        addProfileRow(

                profilePanel,

                "Phone Number:",

                currentUser.getPhoneNumber());

        addProfileRow(

                profilePanel,

                "Role:",

                currentUser.getRole());

        addProfileRow(

                profilePanel,

                "Account Status:",

                currentUser.getAccountStatus());

        JOptionPane.showMessageDialog(

                this,

                profilePanel,

                "My Profile",

                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // PROFILE INFORMATION ROW
    // ==========================================

    private void addProfileRow(

            JPanel panel,
            String label,
            String value) {

        JLabel fieldLabel =
                new JLabel(label);

        fieldLabel.setFont(new Font(
                "Arial", Font.BOLD, 13));

        fieldLabel.setForeground(NAVY);

        JLabel valueLabel = new JLabel(

                value == null || value.trim().isEmpty()

                ? "-"

                : value);

        valueLabel.setFont(new Font(
                "Arial", Font.PLAIN, 13));

        panel.add(fieldLabel);

        panel.add(valueLabel);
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