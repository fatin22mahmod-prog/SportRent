package sportrent.user.view;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import sportrent.user.controller.UserController;
import sportrent.user.model.User;

public class UserManagementView extends JFrame {

    // ==========================================
    // COLOR SETTINGS
    // ==========================================

    private static final Color NAVY =
            new Color(20, 45, 78);

    private static final Color BACKGROUND =
            new Color(241, 245, 249);

    private static final Color GREEN =
            new Color(22, 128, 60);

    private static final Color ORANGE =
            new Color(183, 121, 31);

    private static final Color RED =
            new Color(185, 28, 28);

    // ==========================================
    // USER AND CONTROLLER
    // ==========================================

    private final User currentUser;

    private final UserController controller =
            new UserController();

    private List<User> users = new ArrayList<>();

    // ==========================================
    // COMPONENTS
    // ==========================================

    private JTable userTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;

    private JLabel totalUsersLabel;

    private JLabel activeUsersLabel;

    private JLabel inactiveUsersLabel;

    private JButton editButton;

    private JButton activateButton;

    private JButton deactivateButton;

    private JButton deleteButton;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public UserManagementView(User currentUser) {

        if (currentUser == null ||
                !"Admin".equals(currentUser.getRole()) ||
                !"Active".equals(currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Admin access is required."
            );
        }

        this.currentUser = currentUser;

        setTitle("SportRent - User Management");

        setSize(1200, 760);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE
        );

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        add(createHeader(), BorderLayout.NORTH);

        add(createContent(), BorderLayout.CENTER);

        add(createFooter(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                backToDashboard();
            }
        });

        // Initial database loading.
        // Authorization errors are handled by AdminDashboard.

        loadUsers();
    }

    // ==========================================
    // HEADER
    // ==========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout()
        );

        header.setBackground(NAVY);

        header.setBorder(
                new EmptyBorder(22, 30, 22, 30)
        );

        JPanel titlePanel = new JPanel();

        titlePanel.setOpaque(false);

        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel title = new JLabel(
                "User Management"
        );

        title.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Manage registered SportRent accounts"
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        subtitle.setForeground(
                new Color(203, 213, 225)
        );

        titlePanel.add(title);

        titlePanel.add(
                Box.createVerticalStrut(5)
        );

        titlePanel.add(subtitle);

        JLabel adminLabel = new JLabel(
                "Admin: " + currentUser.getFullName()
        );

        adminLabel.setForeground(Color.WHITE);

        adminLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        header.add(titlePanel, BorderLayout.WEST);

        header.add(adminLabel, BorderLayout.EAST);

        return header;
    }

    // ==========================================
    // MAIN CONTENT
    // ==========================================

    private JPanel createContent() {

        JPanel content = new JPanel(
                new BorderLayout(0, 18)
        );

        content.setBackground(BACKGROUND);

        content.setBorder(
                new EmptyBorder(20, 25, 20, 25)
        );

        JPanel topPanel = new JPanel(
                new BorderLayout(0, 18)
        );

        topPanel.setOpaque(false);

        topPanel.add(
                createSummaryPanel(),
                BorderLayout.NORTH
        );

        topPanel.add(
                createSearchPanel(),
                BorderLayout.SOUTH
        );

        content.add(
                topPanel,
                BorderLayout.NORTH
        );

        content.add(
                createTablePanel(),
                BorderLayout.CENTER
        );

        content.add(
                createActionPanel(),
                BorderLayout.SOUTH
        );

        return content;
    }

    // ==========================================
    // SUMMARY CARDS
    // ==========================================

    private JPanel createSummaryPanel() {

        JPanel summaryPanel = new JPanel(
                new GridLayout(1, 3, 15, 15)
        );

        summaryPanel.setOpaque(false);

        totalUsersLabel = new JLabel("0");

        activeUsersLabel = new JLabel("0");

        inactiveUsersLabel = new JLabel("0");

        summaryPanel.add(
                createSummaryCard(
                        "Total Users",
                        totalUsersLabel,
                        NAVY
                )
        );

        summaryPanel.add(
                createSummaryCard(
                        "Active Users",
                        activeUsersLabel,
                        GREEN
                )
        );

        summaryPanel.add(
                createSummaryCard(
                        "Inactive Users",
                        inactiveUsersLabel,
                        RED
                )
        );

        return summaryPanel;
    }

    private JPanel createSummaryCard(
            String title,
            JLabel valueLabel,
            Color valueColor) {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);

        card.setLayout(
                new BoxLayout(
                        card,
                        BoxLayout.Y_AXIS
                )
        );

        card.setBorder(
                BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(
                                new Color(220, 226, 235)
                        ),

                        new EmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        titleLabel.setForeground(NAVY);

        titleLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 32)
        );

        valueLabel.setForeground(valueColor);

        valueLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(8)
        );

        card.add(valueLabel);

        return card;
    }

    // ==========================================
    // SEARCH PANEL
    // ==========================================

    private JPanel createSearchPanel() {

        JPanel searchPanel = new JPanel(
                new BorderLayout(10, 0)
        );

        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search:");

        searchLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        searchLabel.setForeground(NAVY);

        searchField = new JTextField();

        searchField.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        searchField.setPreferredSize(
                new Dimension(350, 36)
        );

        JButton refreshButton =
                createButton("Refresh Data", NAVY);

        refreshButton.addActionListener(
                e -> refreshUsers()
        );

        searchField.getDocument()
                .addDocumentListener(
                        new DocumentListener() {

            @Override
            public void insertUpdate(
                    DocumentEvent e) {

                filterUsers();
            }

            @Override
            public void removeUpdate(
                    DocumentEvent e) {

                filterUsers();
            }

            @Override
            public void changedUpdate(
                    DocumentEvent e) {

                filterUsers();
            }
        });

        searchPanel.add(
                searchLabel,
                BorderLayout.WEST
        );

        searchPanel.add(
                searchField,
                BorderLayout.CENTER
        );

        searchPanel.add(
                refreshButton,
                BorderLayout.EAST
        );

        return searchPanel;
    }

    // ==========================================
    // USER TABLE
    // ==========================================

    private JScrollPane createTablePanel() {

        String[] columns = {

                "User ID",
                "Full Name",
                "Username",
                "Email",
                "Phone Number",
                "Role",
                "Account Status"
        };

        tableModel = new DefaultTableModel(
                columns, 0
        ) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return false;
            }
        };

        userTable = new JTable(tableModel);

        userTable.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        userTable.setRowHeight(32);

        userTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        userTable.setSelectionBackground(
                new Color(219, 234, 254)
        );

        userTable.setSelectionForeground(
                Color.BLACK
        );

        userTable.setFillsViewportHeight(true);

        userTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        userTable.getTableHeader()
                .setBackground(NAVY);

        userTable.getTableHeader()
                .setForeground(Color.WHITE);

        userTable.getTableHeader()
                .setReorderingAllowed(false);

        int[] widths = {
                90, 180, 120, 210, 120, 80, 110
        };

        for (int i = 0; i < widths.length; i++) {

            userTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        sorter = new TableRowSorter<>(tableModel);

        userTable.setRowSorter(sorter);

        userTable.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {

                        updateButtonStates();
                    }
                });

        JScrollPane scrollPane =
                new JScrollPane(userTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 226, 235)
                )
        );

        return scrollPane;
    }

    // ==========================================
    // ACTION BUTTONS
    // ==========================================

    private JPanel createActionPanel() {

        JPanel actionPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER,
                        12,
                        5
                )
        );

        actionPanel.setOpaque(false);

        editButton =
                createButton("Edit User", NAVY);

        activateButton =
                createButton("Activate", GREEN);

        deactivateButton =
                createButton("Deactivate", ORANGE);

        deleteButton =
                createButton("Delete User", RED);

        editButton.addActionListener(
                e -> editUser()
        );

        activateButton.addActionListener(
                e -> changeAccountStatus("Active")
        );

        deactivateButton.addActionListener(
                e -> changeAccountStatus("Inactive")
        );

        deleteButton.addActionListener(
                e -> deleteUser()
        );

        actionPanel.add(editButton);

        actionPanel.add(activateButton);

        actionPanel.add(deactivateButton);

        actionPanel.add(deleteButton);

        updateButtonStates();

        return actionPanel;
    }

    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setPreferredSize(
                new Dimension(150, 38)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // ==========================================
    // LOAD USERS FROM DATABASE - FIXED
    // ==========================================

    private void loadUsers() {

        try {

            List<User> loadedUsers =
                    controller.getAllUsers(currentUser);

            userTable.clearSelection();

            tableModel.setRowCount(0);

            users = loadedUsers;

            int activeCount = 0;

            int inactiveCount = 0;

            for (User user : users) {

                tableModel.addRow(
                        new Object[] {

                                user.getUserId(),

                                user.getFullName(),

                                user.getUsername(),

                                user.getEmail(),

                                user.getPhoneNumber(),

                                user.getRole(),

                                user.getAccountStatus()
                        }
                );

                if ("Active".equals(
                        user.getAccountStatus())) {

                    activeCount++;

                } else if ("Inactive".equals(
                        user.getAccountStatus())) {

                    inactiveCount++;
                }
            }

            totalUsersLabel.setText(
                    String.valueOf(users.size())
            );

            activeUsersLabel.setText(
                    String.valueOf(activeCount)
            );

            inactiveUsersLabel.setText(
                    String.valueOf(inactiveCount)
            );

            filterUsers();

            updateButtonStates();

        } catch (SQLException e) {

            clearUserData();

            e.printStackTrace();

            showError(
                    "Unable to retrieve users from the database."
            );

        } catch (SecurityException e) {

            clearUserData();

            throw e;
        }
    }

    // ==========================================
    // REFRESH USERS SAFELY
    // ==========================================

    private void refreshUsers() {

        try {

            loadUsers();

        } catch (SecurityException e) {

            handleAccessDenied(e);
        }
    }

    private void clearUserData() {

        userTable.clearSelection();

        tableModel.setRowCount(0);

        users = new ArrayList<>();

        totalUsersLabel.setText("-");

        activeUsersLabel.setText("-");

        inactiveUsersLabel.setText("-");

        updateButtonStates();
    }

    // ==========================================
    // SEARCH USERS
    // ==========================================

    private void filterUsers() {

        if (sorter == null) {

            return;
        }

        String keyword =
                searchField.getText().trim();

        if (keyword.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(

                    RowFilter.regexFilter(

                            "(?i)" +
                            Pattern.quote(keyword)
                    )
            );
        }

        updateButtonStates();
    }

    // ==========================================
    // GET SELECTED USER
    // ==========================================

    private User getSelectedUser() {

        int selectedRow =
                userTable.getSelectedRow();

        if (selectedRow == -1) {

            return null;
        }

        int modelRow =
                userTable.convertRowIndexToModel(
                        selectedRow
                );

        String selectedId =
                String.valueOf(
                        tableModel.getValueAt(
                                modelRow, 0
                        )
                );

        for (User user : users) {

            if (user.getUserId()
                    .equals(selectedId)) {

                return user;
            }
        }

        return null;
    }

    // ==========================================
    // ENABLE OR DISABLE BUTTONS
    // ==========================================

    private void updateButtonStates() {

        if (editButton == null ||
                activateButton == null ||
                deactivateButton == null ||
                deleteButton == null) {

            return;
        }

        User selectedUser =
                getSelectedUser();

        boolean isStudent =
                selectedUser != null &&
                "Student".equals(
                        selectedUser.getRole()
                );

        boolean isActive =
                isStudent &&
                "Active".equals(
                        selectedUser.getAccountStatus()
                );

        boolean isInactive =
                isStudent &&
                "Inactive".equals(
                        selectedUser.getAccountStatus()
                );

        editButton.setEnabled(isStudent);

        activateButton.setEnabled(isInactive);

        deactivateButton.setEnabled(isActive);

        deleteButton.setEnabled(isInactive);
    }

    // ==========================================
    // EDIT STUDENT INFORMATION
    // ==========================================

    private void editUser() {

        User selectedUser =
                getSelectedUser();

        if (selectedUser == null ||
                !"Student".equals(
                        selectedUser.getRole())) {

            showError(
                    "Please select a student account."
            );

            return;
        }

        JTextField nameField =
                new JTextField(
                        selectedUser.getFullName(), 25
                );

        JTextField usernameField =
                new JTextField(
                        selectedUser.getUsername(), 25
                );

        JTextField emailField =
                new JTextField(
                        selectedUser.getEmail(), 25
                );

        JTextField phoneField =
                new JTextField(
                        selectedUser.getPhoneNumber(), 25
                );

        JPanel editPanel = new JPanel(
                new GridLayout(6, 2, 10, 12)
        );

        editPanel.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        editPanel.add(
                new JLabel("User ID:")
        );

        editPanel.add(
                new JLabel(selectedUser.getUserId())
        );

        editPanel.add(
                new JLabel("Full Name:")
        );

        editPanel.add(nameField);

        editPanel.add(
                new JLabel("Username:")
        );

        editPanel.add(usernameField);

        editPanel.add(
                new JLabel("Email:")
        );

        editPanel.add(emailField);

        editPanel.add(
                new JLabel("Phone Number:")
        );

        editPanel.add(phoneField);

        editPanel.add(
                new JLabel("Role:")
        );

        editPanel.add(
                new JLabel("Student")
        );

        while (true) {

            int choice =
                    JOptionPane.showConfirmDialog(

                            this,

                            editPanel,

                            "Edit Student Account",

                            JOptionPane.OK_CANCEL_OPTION,

                            JOptionPane.PLAIN_MESSAGE
                    );

            if (choice != JOptionPane.OK_OPTION) {

                return;
            }

            try {

                boolean updated =
                        controller.updateUser(

                                currentUser,

                                selectedUser.getUserId(),

                                nameField.getText().trim(),

                                usernameField.getText().trim(),

                                emailField.getText().trim(),

                                phoneField.getText().trim()
                        );

                if (updated) {

                    showSuccess(
                            "Student information updated successfully."
                    );

                } else {

                    showError(
                            "Student information could not be updated."
                    );
                }

                refreshUsers();

                return;

            } catch (IllegalArgumentException e) {

                showError(e.getMessage());

            } catch (SQLException e) {

                if (e.getErrorCode() == 1062) {

                    showError(
                            "Username or email already exists."
                    );

                } else {

                    e.printStackTrace();

                    showError(
                            "Database error while updating the student."
                    );

                    return;
                }

            } catch (SecurityException e) {

                handleAccessDenied(e);

                return;
            }
        }
    }

    // ==========================================
    // ACTIVATE OR DEACTIVATE ACCOUNT
    // ==========================================

    private void changeAccountStatus(
            String newStatus) {

        User selectedUser =
                getSelectedUser();

        if (selectedUser == null ||
                !"Student".equals(
                        selectedUser.getRole())) {

            showError(
                    "Please select a student account."
            );

            return;
        }

        if (newStatus.equals(
                selectedUser.getAccountStatus())) {

            showError(
                    "Account already has this status."
            );

            return;
        }

        String action =
                "Active".equals(newStatus)
                ? "activate"
                : "deactivate";

        int choice =
                JOptionPane.showConfirmDialog(

                        this,

                        "Are you sure you want to " +
                        action + " this account?\n\n" +

                        "User ID: " +
                        selectedUser.getUserId() +

                        "\nName: " +
                        selectedUser.getFullName(),

                        "Confirm Account Status",

                        JOptionPane.YES_NO_OPTION,

                        JOptionPane.WARNING_MESSAGE
                );

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            boolean updated =
                    controller.updateAccountStatus(

                            currentUser,

                            selectedUser.getUserId(),

                            newStatus
                    );

            if (updated) {

                showSuccess(
                        "Account status changed to " +
                        newStatus + "."
                );

            } else {

                showError(
                        "Unable to update account status."
                );
            }

            refreshUsers();

        } catch (SQLException e) {

            e.printStackTrace();

            showError(
                    "Database error while updating account status."
            );

        } catch (SecurityException e) {

            handleAccessDenied(e);
        }
    }

    // ==========================================
    // DELETE STUDENT ACCOUNT
    // ==========================================

    private void deleteUser() {

        User selectedUser =
                getSelectedUser();

        if (selectedUser == null ||
                !"Student".equals(
                        selectedUser.getRole())) {

            showError(
                    "Please select a student account."
            );

            return;
        }

        if (!"Inactive".equals(
                selectedUser.getAccountStatus())) {

            showError(
                    "Deactivate the account before deleting it."
            );

            return;
        }

        int choice =
                JOptionPane.showConfirmDialog(

                        this,

                        "Are you sure you want to permanently delete this account?\n\n" +

                        "User ID: " +
                        selectedUser.getUserId() +

                        "\nName: " +
                        selectedUser.getFullName() +

                        "\n\nThis action cannot be undone.",

                        "Confirm Delete Account",

                        JOptionPane.YES_NO_OPTION,

                        JOptionPane.WARNING_MESSAGE
                );

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            boolean deleted =
                    controller.deleteUser(

                            currentUser,

                            selectedUser.getUserId()
                    );

            if (deleted) {

                showSuccess(
                        "Student account deleted successfully."
                );

            } else {

                showError(
                        "Account cannot be deleted.\n\n" +

                        "Only inactive student accounts " +

                        "without rental records can be deleted."
                );
            }

            refreshUsers();

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {

                showError(
                        "Account cannot be deleted because it has related records."
                );

            } else {

                e.printStackTrace();

                showError(
                        "Database error while deleting account."
                );
            }

        } catch (SecurityException e) {

            handleAccessDenied(e);
        }
    }

    // ==========================================
    // HANDLE ACCESS DENIED
    // ==========================================

    private void handleAccessDenied(
            SecurityException e) {

        clearUserData();

        showError(e.getMessage());

        new LoginView().setVisible(true);

        dispose();
    }

    // ==========================================
    // MESSAGE DIALOGS
    // ==========================================

    private void showSuccess(String message) {

        JOptionPane.showMessageDialog(

                this,

                message,

                "Success",

                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(

                this,

                message,

                "Error",

                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==========================================
    // FOOTER
    // ==========================================

    private JPanel createFooter() {

        JPanel footer = new JPanel(
                new BorderLayout()
        );

        footer.setBackground(Color.WHITE);

        footer.setBorder(
                new EmptyBorder(15, 25, 15, 25)
        );

        JLabel footerLabel = new JLabel(
                "SportRent | User Management Module"
        );

        footerLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        footerLabel.setForeground(Color.GRAY);

        JButton backButton =
                createButton(
                        "Back to Dashboard",
                        NAVY
                );

        backButton.setPreferredSize(
                new Dimension(190, 40)
        );

        backButton.addActionListener(
                e -> backToDashboard()
        );

        footer.add(
                footerLabel,
                BorderLayout.WEST
        );

        footer.add(
                backButton,
                BorderLayout.EAST
        );

        return footer;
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

            handleAccessDenied(e);
        }
    }
}