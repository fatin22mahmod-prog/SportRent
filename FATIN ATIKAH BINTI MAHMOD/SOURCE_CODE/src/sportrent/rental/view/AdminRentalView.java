package sportrent.rental.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import sportrent.equipment.controller.EquipmentController;
import sportrent.equipment.model.Equipment;

import sportrent.rental.controller.RentalController;
import sportrent.rental.model.Rental;

import sportrent.user.model.User;
import sportrent.user.view.AdminDashboard;
import sportrent.user.view.LoginView;

public class AdminRentalView extends JFrame {

    // ==========================================
    // CURRENT ADMIN SESSION
    // ==========================================

    private final User currentUser;

    private final RentalController controller =
            new RentalController();

    private final EquipmentController equipmentController =
            new EquipmentController();

    private final Color navy =
            new Color(23, 53, 77);

    private JTable rentalTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JLabel pendingLabel;
    private JLabel approvedLabel;
    private JLabel returnedLabel;
    private JLabel overdueLabel;

    private JTextField searchField;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AdminRentalView(User currentUser) {

        if (currentUser == null ||

                !"Admin".equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Admin access is required.");
        }

        this.currentUser = currentUser;

        setTitle("SportRent - Admin Rental Management");

        setSize(1250, 650);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE);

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
                "Admin - Rental Management");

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
        // SUMMARY PANEL
        // ======================================

        JPanel summaryPanel =
                new JPanel(new GridLayout(1, 4, 10, 10));

        pendingLabel = createSummaryLabel();

        approvedLabel = createSummaryLabel();

        returnedLabel = createSummaryLabel();

        overdueLabel = createSummaryLabel();

        summaryPanel.add(createSummaryCard(
                "Pending", pendingLabel));

        summaryPanel.add(createSummaryCard(
                "Approved", approvedLabel));

        summaryPanel.add(createSummaryCard(
                "Returned", returnedLabel));

        summaryPanel.add(createSummaryCard(
                "Overdue", overdueLabel));

        // ======================================
        // SEARCH PANEL
        // ======================================

        JPanel searchPanel =
                new JPanel(new BorderLayout(10, 10));

        searchField = new JTextField();

        searchPanel.add(
                new JLabel("Search Rental:"),
                BorderLayout.WEST);

        searchPanel.add(
                searchField,
                BorderLayout.CENTER);

        JPanel topPanel =
                new JPanel(new BorderLayout(10, 15));

        topPanel.add(
                summaryPanel,
                BorderLayout.NORTH);

        topPanel.add(
                searchPanel,
                BorderLayout.SOUTH);

        mainPanel.add(
                topPanel,
                BorderLayout.NORTH);

        // ======================================
        // RENTAL TABLE
        // DISPLAY EQUIPMENT NAME
        // ======================================

        String[] columns = {

                "Rental ID",

                "Student ID",

                "Equipment Name",

                "Duration",

                "Rental Date",

                "Due Date",

                "Fee (RM)",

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

        rentalTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        rentalTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));

        // ======================================
        // TABLE COLUMN WIDTH
        // ======================================

        rentalTable.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(150);

        rentalTable.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(120);

        rentalTable.getColumnModel()
                .getColumn(2)
                .setPreferredWidth(230);

        rentalTable.getColumnModel()
                .getColumn(3)
                .setPreferredWidth(80);

        rentalTable.getColumnModel()
                .getColumn(4)
                .setPreferredWidth(115);

        rentalTable.getColumnModel()
                .getColumn(5)
                .setPreferredWidth(115);

        rentalTable.getColumnModel()
                .getColumn(6)
                .setPreferredWidth(100);

        rentalTable.getColumnModel()
                .getColumn(7)
                .setPreferredWidth(100);

        sorter = new TableRowSorter<>(tableModel);

        rentalTable.setRowSorter(sorter);

        JScrollPane scrollPane =
                new JScrollPane(rentalTable);

        mainPanel.add(
                scrollPane,
                BorderLayout.CENTER);

        // ======================================
        // ACTION BUTTONS
        // ======================================

        JPanel buttonPanel =
                new JPanel(new GridLayout(1, 5, 10, 10));

        JButton approveButton = createButton(

                "Approve Rental",

                new Color(40, 121, 77));

        JButton rejectButton = createButton(

                "Reject Rental",

                new Color(183, 71, 71));

        JButton returnButton = createButton(

                "Confirm Return",

                navy);

        JButton refreshButton = createButton(

                "Refresh",

                new Color(100, 116, 139));

        JButton backButton = createButton(

                "Back to Dashboard",

                navy);

        buttonPanel.add(approveButton);

        buttonPanel.add(rejectButton);

        buttonPanel.add(returnButton);

        buttonPanel.add(refreshButton);

        buttonPanel.add(backButton);

        mainPanel.add(
                buttonPanel,
                BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // ======================================
        // BUTTON ACTIONS
        // ======================================

        approveButton.addActionListener(
                e -> approveRental());

        rejectButton.addActionListener(
                e -> rejectRental());

        returnButton.addActionListener(
                e -> confirmReturn());

        refreshButton.addActionListener(
                e -> refreshRentals());

        backButton.addActionListener(
                e -> backToDashboard());

        // ======================================
        // SEARCH FUNCTION
        // ======================================

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {

                searchRentals();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {

                searchRentals();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {

                searchRentals();
            }
        });

        // Initial loading

        loadRentals();
    }

    // ==========================================
    // CREATE SUMMARY LABEL
    // ==========================================

    private JLabel createSummaryLabel() {

        JLabel label = new JLabel(
                "0", SwingConstants.CENTER);

        label.setFont(
                new Font("Arial", Font.BOLD, 28));

        label.setForeground(navy);

        return label;
    }

    // ==========================================
    // CREATE SUMMARY CARD
    // ==========================================

    private JPanel createSummaryCard(
            String title, JLabel value) {

        JPanel panel = new JPanel(new GridLayout(2, 1));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 210, 210)));

        JLabel titleLabel = new JLabel(
                title, SwingConstants.CENTER);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 14));

        panel.add(titleLabel);

        panel.add(value);

        panel.setPreferredSize(
                new Dimension(180, 85));

        return panel;
    }

    // ==========================================
    // CREATE BUTTON
    // ==========================================

    private JButton createButton(
            String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 13));

        button.setFocusPainted(false);

        return button;
    }

    // ==========================================
    // CLEAR RENTAL DATA
    // ==========================================

    private void clearRentalData() {

        tableModel.setRowCount(0);

        pendingLabel.setText("0");

        approvedLabel.setText("0");

        returnedLabel.setText("0");

        overdueLabel.setText("0");
    }

    // ==========================================
    // LOAD EQUIPMENT NAMES
    // ==========================================

    private Map<String, String> loadEquipmentNames() {

        Map<String, String> equipmentNames =
                new HashMap<>();

        try {

            for (Equipment equipment :

                    equipmentController.getAllEquipment(
                            currentUser)) {

                equipmentNames.put(

                        equipment.getEquipmentId(),

                        equipment.getEquipmentName());
            }

        } catch (SQLException e) {

            throw new IllegalStateException(

                    "Unable to load equipment names.",

                    e);
        }

        return equipmentNames;
    }

    // ==========================================
    // LOAD ALL RENTALS
    // ADMIN SESSION REQUIRED
    // ==========================================

    private void loadRentals() {

        clearRentalData();

        Map<String, String> equipmentNames =
                loadEquipmentNames();

        int pending = 0;

        int approved = 0;

        int returned = 0;

        int overdue = 0;

        for (Rental rental :

                controller.getAllRentals(currentUser)) {

            String status = rental.getStatus();

            if (controller.isOverdue(rental)) {

                status = "Overdue";

                overdue++;

            } else if (status.equals("Pending")) {

                pending++;

            } else if (status.equals("Approved")) {

                approved++;

            } else if (status.equals("Returned")) {

                returned++;
            }

            // ==================================
            // CONVERT EQUIPMENT ID TO NAME
            // ==================================

            String equipmentName =
                    equipmentNames.getOrDefault(

                            rental.getEquipmentId(),

                            "Unknown Equipment ("
                            + rental.getEquipmentId()
                            + ")");

            tableModel.addRow(new Object[] {

                    rental.getRentalId(),

                    rental.getStudentId(),

                    equipmentName,

                    rental.getDuration(),

                    rental.getRentalDate(),

                    rental.getDueDate(),

                    String.format("%.2f",
                            rental.getRentalFee()),

                    status
            });
        }

        pendingLabel.setText(
                String.valueOf(pending));

        approvedLabel.setText(
                String.valueOf(approved));

        returnedLabel.setText(
                String.valueOf(returned));

        overdueLabel.setText(
                String.valueOf(overdue));
    }

    // ==========================================
    // REFRESH RENTAL RECORDS
    // ==========================================

    private void refreshRentals() {

        try {

            loadRentals();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (IllegalStateException e) {

            clearRentalData();

            showDatabaseError();
        }
    }

    // ==========================================
    // SEARCH RENTAL RECORDS
    // ==========================================

    private void searchRentals() {

        String keyword =
                searchField.getText().trim();

        if (keyword.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(keyword)));
        }
    }

    // ==========================================
    // GET SELECTED RENTAL ID
    // ==========================================

    private String getSelectedRentalId() {

        int selectedRow =
                rentalTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(

                    this,

                    "Please select a rental record.");

            return null;
        }

        int modelRow =
                rentalTable.convertRowIndexToModel(
                        selectedRow);

        return tableModel.getValueAt(
                modelRow, 0).toString();
    }

    // ==========================================
    // APPROVE RENTAL
    // ADMIN SESSION REQUIRED
    // ==========================================

    private void approveRental() {

        String rentalId =
                getSelectedRentalId();

        if (rentalId == null) {

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(

                this,

                "Approve rental " + rentalId + "?",

                "Confirmation",

                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            boolean success =
                    controller.approveRental(
                            currentUser,
                            rentalId);

            if (success) {

                JOptionPane.showMessageDialog(

                        this,

                        "Rental approved successfully!");

            } else {

                JOptionPane.showMessageDialog(

                        this,

                        "Unable to approve rental.\n"

                        + "Only pending rentals with available "

                        + "equipment can be approved.\n"

                        + "Please check the database connection "

                        + "if the problem continues.",

                        "Error",

                        JOptionPane.ERROR_MESSAGE);
            }

            refreshRentals();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (IllegalStateException e) {

            showDatabaseError();
        }
    }

    // ==========================================
    // REJECT RENTAL
    // ADMIN SESSION REQUIRED
    // ==========================================

    private void rejectRental() {

        String rentalId =
                getSelectedRentalId();

        if (rentalId == null) {

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(

                this,

                "Reject rental " + rentalId + "?",

                "Confirmation",

                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            boolean success =
                    controller.rejectRental(
                            currentUser,
                            rentalId);

            if (success) {

                JOptionPane.showMessageDialog(

                        this,

                        "Rental rejected successfully!");

            } else {

                JOptionPane.showMessageDialog(

                        this,

                        "Unable to reject rental.\n"

                        + "Only pending rentals can be rejected.",

                        "Error",

                        JOptionPane.ERROR_MESSAGE);
            }

            refreshRentals();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (IllegalStateException e) {

            showDatabaseError();
        }
    }

    // ==========================================
    // CONFIRM EQUIPMENT RETURN
    // ADMIN SESSION REQUIRED
    // ==========================================

    private void confirmReturn() {

        String rentalId =
                getSelectedRentalId();

        if (rentalId == null) {

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(

                this,

                "Confirm equipment return for "

                        + rentalId + "?",

                "Confirmation",

                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            boolean success =
                    controller.confirmReturn(
                            currentUser,
                            rentalId);

            if (success) {

                JOptionPane.showMessageDialog(

                        this,

                        "Equipment returned successfully!");

            } else {

                JOptionPane.showMessageDialog(

                        this,

                        "Unable to confirm return.\n"

                        + "Only approved rentals can be returned.\n"

                        + "Please check the database connection "

                        + "if the problem continues.",

                        "Error",

                        JOptionPane.ERROR_MESSAGE);
            }

            refreshRentals();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (IllegalStateException e) {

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

                JOptionPane.ERROR_MESSAGE);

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

                JOptionPane.ERROR_MESSAGE);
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