package sportrent.rental.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

import sportrent.database.DatabaseConnection;
import sportrent.rental.controller.RentalController;
import sportrent.rental.model.Rental;
import sportrent.user.model.User;
import sportrent.user.view.LoginView;
import sportrent.user.view.StudentDashboard;

public class StudentRentalView extends JFrame {

    // ==========================================
    // CURRENT STUDENT SESSION
    // ==========================================

    private final User currentUser;

    private final String studentId;

    private final RentalController controller =
            new RentalController();

    private JComboBox<String> equipmentCombo;

    private JSpinner durationSpinner;

    private DefaultTableModel tableModel;

    private JTable rentalTable;

    private final Map<String, String> equipmentMap =
            new LinkedHashMap<>();

    private final Color navy =
            new Color(23, 53, 77);

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public StudentRentalView(User currentUser) {

        if (currentUser == null ||

                !"Student".equals(
                        currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus()) ||

                currentUser.getUserId() == null ||

                currentUser.getUserId().trim().isEmpty()) {

            throw new SecurityException(
                    "Student access is required."
            );
        }

        this.currentUser = currentUser;

        this.studentId = currentUser.getUserId();

        setTitle("SportRent - Student Rental Management");

        setSize(1000, 600);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE
        );

        setLayout(new BorderLayout(10, 10));

        // ======================================
        // WINDOW CLOSE NAVIGATION
        // ======================================

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                backToDashboard();
            }
        });

        // ======================================
        // HEADER
        // ======================================

        JPanel header =
                new JPanel(new GridLayout(2, 1));

        header.setBackground(navy);

        header.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 20));

        JLabel title = new JLabel("SportRent");

        title.setFont(new Font(
                "Arial", Font.BOLD, 28));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(

                "Student Rental Management | "
                + studentId);

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 14));

        subtitle.setForeground(Color.WHITE);

        header.add(title);

        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // ======================================
        // MAIN PANEL
        // ======================================

        JPanel mainPanel =
                new JPanel(new BorderLayout(10, 15));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 20, 20, 20));

        // ======================================
        // RENTAL FORM
        // ======================================

        JPanel formPanel = new JPanel(
                new GridLayout(4, 2, 10, 10));

        formPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "New Rental Request"));

        equipmentCombo = new JComboBox<>();

        durationSpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 365, 1));

        JButton submitButton =
                createButton("Submit Rental Request");

        JButton refreshButton =
                createButton("Refresh");

        formPanel.add(
                new JLabel("Student ID:"));

        formPanel.add(
                new JLabel(studentId));

        formPanel.add(
                new JLabel("Sport Equipment:"));

        formPanel.add(equipmentCombo);

        formPanel.add(
                new JLabel("Rental Duration (Days):"));

        formPanel.add(durationSpinner);

        formPanel.add(submitButton);

        formPanel.add(refreshButton);

        mainPanel.add(
                formPanel,
                BorderLayout.NORTH);

        // ======================================
        // RENTAL HISTORY TABLE
        // ======================================

        String[] columns = {

                "Rental ID",

                "Equipment ID",

                "Duration (Days)",

                "Rental Date",

                "Due Date",

                "Rental Fee (RM)",

                "Status"
        };

        tableModel =
                new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        rentalTable = new JTable(tableModel);

        rentalTable.setRowHeight(28);

        rentalTable.setFillsViewportHeight(true);

        rentalTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane =
                new JScrollPane(rentalTable);

        JPanel historyPanel =
                new JPanel(new BorderLayout());

        historyPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "My Rental History"));

        historyPanel.add(
                scrollPane,
                BorderLayout.CENTER);

        mainPanel.add(
                historyPanel,
                BorderLayout.CENTER);

        // ======================================
        // FOOTER NAVIGATION
        // ======================================

        JPanel footerPanel =
                new JPanel(new BorderLayout());

        JLabel studentLabel = new JLabel(

                "Logged in as: "
                + currentUser.getFullName());

        studentLabel.setFont(new Font(
                "Arial", Font.PLAIN, 13));

        studentLabel.setForeground(navy);

        JButton backButton =
                createButton("Back to Dashboard");

        backButton.setPreferredSize(
                new Dimension(180, 38));

        footerPanel.add(
                studentLabel,
                BorderLayout.WEST);

        footerPanel.add(
                backButton,
                BorderLayout.EAST);

        mainPanel.add(
                footerPanel,
                BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // ======================================
        // BUTTON ACTIONS
        // ======================================

        submitButton.addActionListener(
                e -> submitRental());

        refreshButton.addActionListener(
                e -> refreshRentalData());

        backButton.addActionListener(
                e -> backToDashboard());

        // ======================================
        // INITIAL DATABASE LOADING
        // ======================================

        loadRentalHistory();

        loadEquipment();
    }

    // ==========================================
    // CREATE BUTTON
    // ==========================================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(navy);

        button.setForeground(Color.WHITE);

        button.setFont(new Font(
                "Arial", Font.BOLD, 13));

        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ==========================================
    // CLEAR RENTAL DATA
    // ==========================================

    private void clearRentalData() {

        tableModel.setRowCount(0);

        equipmentCombo.removeAllItems();

        equipmentMap.clear();
    }

    // ==========================================
    // LOAD AVAILABLE EQUIPMENT
    // ==========================================

    private void loadEquipment() {

        equipmentCombo.removeAllItems();

        equipmentMap.clear();

        String accountSQL =
                "SELECT user_id FROM users "
                + "WHERE user_id = ? "
                + "AND role = 'Student' "
                + "AND account_status = 'Active'";

        String equipmentSQL =

                "SELECT equipment_id, equipment_name, "

                + "rental_rate, available_quantity "

                + "FROM equipment "

                + "WHERE available_quantity > 0 "

                + "ORDER BY equipment_name";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            // Verify active student account

            try (PreparedStatement accountStmt =
                         conn.prepareStatement(accountSQL)) {

                accountStmt.setString(
                        1, currentUser.getUserId());

                try (ResultSet accountResult =
                             accountStmt.executeQuery()) {

                    if (!accountResult.next()) {

                        throw new SecurityException(
                                "Student access denied.");
                    }
                }
            }

            // Load available equipment

            try (PreparedStatement stmt =
                         conn.prepareStatement(equipmentSQL);

                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    String id =
                            rs.getString("equipment_id");

                    String display = id + " - "

                            + rs.getString("equipment_name")

                            + " (RM "

                            + String.format("%.2f",
                                    rs.getDouble("rental_rate"))

                            + "/day)";

                    equipmentMap.put(display, id);

                    equipmentCombo.addItem(display);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new IllegalStateException(
                    "Unable to load equipment.", e);
        }
    }

    // ==========================================
    // SUBMIT RENTAL REQUEST
    // AUTHENTICATED STUDENT REQUIRED
    // ==========================================

    private void submitRental() {

        String selectedEquipment =
                (String) equipmentCombo.getSelectedItem();

        if (selectedEquipment == null) {

            JOptionPane.showMessageDialog(

                    this,

                    "No equipment available.");

            return;
        }

        String equipmentId =
                equipmentMap.get(selectedEquipment);

        int duration =
                (Integer) durationSpinner.getValue();

        int confirm = JOptionPane.showConfirmDialog(

                this,

                "Submit this rental request?",

                "Confirmation",

                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            boolean success =
                    controller.submitRental(

                            currentUser,

                            equipmentId,

                            duration);

            if (success) {

                JOptionPane.showMessageDialog(

                        this,

                        "Rental request submitted successfully!\n"

                        + "Status: Pending");

                durationSpinner.setValue(1);

                refreshRentalData();

            } else {

                JOptionPane.showMessageDialog(

                        this,

                        "Failed to submit rental request.\n"

                        + "Please check equipment availability "

                        + "and database connection.",

                        "Error",

                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (IllegalStateException e) {

            showDatabaseError();
        }
    }

    // ==========================================
    // LOAD OWN RENTAL HISTORY
    // AUTHENTICATED STUDENT REQUIRED
    // ==========================================

    private void loadRentalHistory() {

        tableModel.setRowCount(0);

        List<Rental> rentals =
                controller.getStudentRentals(currentUser);

        for (Rental rental : rentals) {

            String status = rental.getStatus();

            if (controller.isOverdue(rental)) {

                status = "Overdue";
            }

            tableModel.addRow(new Object[] {

                    rental.getRentalId(),

                    rental.getEquipmentId(),

                    rental.getDuration(),

                    rental.getRentalDate(),

                    rental.getDueDate(),

                    String.format("%.2f",
                            rental.getRentalFee()),

                    status
            });
        }
    }

    // ==========================================
    // REFRESH RENTAL DATA
    // ==========================================

    private void refreshRentalData() {

        try {

            loadRentalHistory();

            loadEquipment();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (IllegalStateException e) {

            clearRentalData();

            showDatabaseError();
        }
    }

    // ==========================================
    // HANDLE UNAUTHORIZED ACCESS
    // ==========================================

    private void handleAccessDenied() {

        clearRentalData();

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

                "Unable to complete the database operation.\n"

                + "Please check your database connection.",

                "Database Error",

                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==========================================
    // BACK TO STUDENT DASHBOARD
    // ==========================================

    private void backToDashboard() {

        try {

            StudentDashboard dashboard =
                    new StudentDashboard(currentUser);

            dashboard.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (RuntimeException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(

                    this,

                    "Unable to return to Student Dashboard.",

                    "Navigation Error",

                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}