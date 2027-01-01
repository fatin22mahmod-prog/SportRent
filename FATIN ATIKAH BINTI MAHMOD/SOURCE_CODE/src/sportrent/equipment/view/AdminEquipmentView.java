package sportrent.equipment.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import sportrent.equipment.controller.EquipmentController;
import sportrent.equipment.model.Equipment;

import sportrent.user.model.User;
import sportrent.user.view.AdminDashboard;
import sportrent.user.view.LoginView;

public class AdminEquipmentView extends JFrame {

    // ==========================================
    // CURRENT ADMIN SESSION
    // ==========================================

    private final User currentUser;

    private final EquipmentController controller =
            new EquipmentController();

    private List<Equipment> equipmentList =
            new ArrayList<>();

    // ==========================================
    // COLOUR THEME
    // ==========================================

    private final Color NAVY =
            new Color(25, 42, 70);

    private final Color BACKGROUND =
            new Color(240, 243, 248);

    private final Color BLUE =
            new Color(52, 120, 185);

    private final Color GREEN =
            new Color(39, 145, 90);

    private final Color ORANGE =
            new Color(230, 155, 35);

    private final Color RED =
            new Color(200, 65, 65);

    // ==========================================
    // GUI COMPONENTS
    // ==========================================

    private JLabel typesLabel;
    private JLabel totalStockLabel;
    private JLabel availableLabel;
    private JLabel rentedLabel;

    private JTable equipmentTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;

    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;

    private boolean dataLoaded = false;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AdminEquipmentView(User currentUser) {

        if (currentUser == null ||

                !"Admin".equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Admin access is required.");
        }

        this.currentUser = currentUser;

        setTitle("SportRent - Equipment Management");

        setSize(1280, 750);

        setMinimumSize(new Dimension(1000, 650));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                backToDashboard();
            }
        });

        initializeUI();

        try {

            loadEquipment();

        } catch (SecurityException e) {

            dispose();

            throw e;

        } catch (SQLException e) {

            dispose();

            throw new IllegalStateException(
                    "Unable to load equipment data.", e);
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

        mainPanel.add(
                createHeader(),
                BorderLayout.NORTH);

        JPanel contentPanel =
                new JPanel(new BorderLayout(15, 15));

        contentPanel.setBackground(BACKGROUND);

        contentPanel.setBorder(
                new EmptyBorder(20, 20, 20, 20));

        contentPanel.add(
                createSummaryPanel(),
                BorderLayout.NORTH);

        contentPanel.add(
                createEquipmentPanel(),
                BorderLayout.CENTER);

        contentPanel.add(
                createActionPanel(),
                BorderLayout.SOUTH);

        mainPanel.add(
                contentPanel,
                BorderLayout.CENTER);

        mainPanel.add(
                createFooter(),
                BorderLayout.SOUTH);
    }

    // ==========================================
    // HEADER
    // ==========================================

    private JPanel createHeader() {

        JPanel header =
                new JPanel(new BorderLayout());

        header.setBackground(NAVY);

        header.setBorder(
                new EmptyBorder(20, 25, 20, 25));

        JPanel titlePanel =
                new JPanel(new GridLayout(2, 1, 0, 5));

        titlePanel.setOpaque(false);

        JLabel title = new JLabel(
                "SPORTRENT | EQUIPMENT MANAGEMENT");

        title.setFont(
                new Font("Arial", Font.BOLD, 24));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Manage Sports Equipment and Inventory");

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 13));

        subtitle.setForeground(
                new Color(210, 220, 235));

        titlePanel.add(title);

        titlePanel.add(subtitle);

        header.add(
                titlePanel,
                BorderLayout.CENTER);

        return header;
    }

    // ==========================================
    // SUMMARY CARDS
    // ==========================================

    private JPanel createSummaryPanel() {

        JPanel summaryPanel =
                new JPanel(new GridLayout(1, 4, 15, 15));

        summaryPanel.setOpaque(false);

        typesLabel = createValueLabel(NAVY);

        totalStockLabel = createValueLabel(BLUE);

        availableLabel = createValueLabel(GREEN);

        rentedLabel = createValueLabel(ORANGE);

        summaryPanel.add(
                createCard(
                        "Equipment Types",
                        typesLabel,
                        NAVY));

        summaryPanel.add(
                createCard(
                        "Total Stock",
                        totalStockLabel,
                        BLUE));

        summaryPanel.add(
                createCard(
                        "Available Units",
                        availableLabel,
                        GREEN));

        summaryPanel.add(
                createCard(
                        "Rented Units",
                        rentedLabel,
                        ORANGE));

        return summaryPanel;
    }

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

        JPanel card =
                new JPanel(new BorderLayout(5, 8));

        card.setBackground(Color.WHITE);

        card.setBorder(

                BorderFactory.createCompoundBorder(

                        BorderFactory.createMatteBorder(
                                0, 5, 0, 0, accentColor),

                        new EmptyBorder(15, 15, 15, 15)
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        titleLabel.setForeground(Color.DARK_GRAY);

        card.add(
                titleLabel,
                BorderLayout.NORTH);

        card.add(
                valueLabel,
                BorderLayout.CENTER);

        return card;
    }

    // ==========================================
    // EQUIPMENT TABLE AND SEARCH
    // ==========================================

    private JPanel createEquipmentPanel() {

        JPanel panel =
                new JPanel(new BorderLayout(10, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        JPanel searchPanel =
                new JPanel(new BorderLayout(10, 0));

        searchPanel.setOpaque(false);

        JLabel searchLabel =
                new JLabel("Search Equipment:");

        searchLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        searchField = new JTextField();

        searchField.setFont(
                new Font("Arial", Font.PLAIN, 14));

        searchField.setPreferredSize(
                new Dimension(250, 35));

        searchPanel.add(
                searchLabel,
                BorderLayout.WEST);

        searchPanel.add(
                searchField,
                BorderLayout.CENTER);

        panel.add(
                searchPanel,
                BorderLayout.NORTH);

        String[] columns = {

                "Equipment ID",
                "Equipment Name",
                "Category",
                "Rental Rate (RM/day)",
                "Total Stock",
                "Available",
                "Rented",
                "Status"
        };

        tableModel = new DefaultTableModel(
                columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 3) {

                    return Double.class;
                }

                if (column >= 4 && column <= 6) {

                    return Integer.class;
                }

                return String.class;
            }
        };

        equipmentTable = new JTable(tableModel);

        equipmentTable.setRowHeight(32);

        equipmentTable.setFont(
                new Font("Arial", Font.PLAIN, 12));

        equipmentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));

        equipmentTable.getTableHeader()
                .setBackground(NAVY);

        equipmentTable.getTableHeader()
                .setForeground(Color.WHITE);

        equipmentTable.getTableHeader()
                .setReorderingAllowed(false);

        equipmentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        equipmentTable.setFillsViewportHeight(true);

        equipmentTable.setSelectionBackground(
                new Color(220, 235, 250));

        equipmentTable.setSelectionForeground(NAVY);

        equipmentTable.getColumnModel()
                .getColumn(1).setPreferredWidth(190);

        equipmentTable.getColumnModel()
                .getColumn(3).setPreferredWidth(145);

        equipmentTable.getColumnModel()
                .getColumn(7).setPreferredWidth(110);

        equipmentTable.getColumnModel()
                .getColumn(3).setCellRenderer(

                new javax.swing.table.DefaultTableCellRenderer() {

                    @Override
                    protected void setValue(Object value) {

                        if (value instanceof Number) {

                            setText(String.format(
                                    "%.2f",
                                    ((Number) value).doubleValue()));

                        } else {

                            super.setValue(value);
                        }
                    }
                }
        );

        sorter = new TableRowSorter<>(tableModel);

        equipmentTable.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {

                        filterEquipment();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {

                        filterEquipment();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {

                        filterEquipment();
                    }
                });

        equipmentTable.getSelectionModel()
                .addListSelectionListener(
                        e -> updateButtonStates());

        JScrollPane scrollPane =
                new JScrollPane(equipmentTable);

        panel.add(
                scrollPane,
                BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // SEARCH FILTER
    // ==========================================

    private void filterEquipment() {

        String keyword =
                searchField.getText().trim();

        if (keyword.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(

                    RowFilter.regexFilter(

                            "(?i)" + Pattern.quote(keyword)
                    )
            );
        }

        updateButtonStates();
    }

    // ==========================================
    // ACTION BUTTONS
    // ==========================================

    private JPanel createActionPanel() {

        JPanel panel =
                new JPanel(new GridLayout(1, 5, 12, 0));

        panel.setOpaque(false);

        addButton = createButton(
                "Add Equipment", GREEN);

        editButton = createButton(
                "Edit Equipment", BLUE);

        deleteButton = createButton(
                "Delete Equipment", RED);

        JButton refreshButton = createButton(
                "Refresh", ORANGE);

        JButton backButton = createButton(
                "Back to Dashboard", NAVY);

        addButton.addActionListener(
                e -> addEquipment());

        editButton.addActionListener(
                e -> editEquipment());

        deleteButton.addActionListener(
                e -> deleteEquipment());

        refreshButton.addActionListener(
                e -> refreshEquipment());

        backButton.addActionListener(
                e -> backToDashboard());

        panel.add(addButton);

        panel.add(editButton);

        panel.add(deleteButton);

        panel.add(refreshButton);

        panel.add(backButton);

        addButton.setEnabled(false);

        editButton.setEnabled(false);

        deleteButton.setEnabled(false);

        return panel;
    }

    private JButton createButton(
            String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 13));

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setPreferredSize(
                new Dimension(150, 42));

        return button;
    }

    // ==========================================
    // FOOTER
    // ==========================================

    private JPanel createFooter() {

        JPanel footer =
                new JPanel(new BorderLayout());

        footer.setBackground(Color.WHITE);

        footer.setBorder(
                new EmptyBorder(12, 20, 12, 20));

        JLabel label = new JLabel(

                "Logged in as: "

                + currentUser.getFullName()

                + " | Admin ID: "

                + currentUser.getUserId());

        label.setFont(
                new Font("Arial", Font.PLAIN, 12));

        label.setForeground(NAVY);

        footer.add(
                label,
                BorderLayout.WEST);

        return footer;
    }

    // ==========================================
    // LOAD EQUIPMENT DATA
    // ==========================================

    private void loadEquipment()
            throws SQLException {

        List<Equipment> loadedEquipment =
                controller.getAllEquipment(currentUser);

        dataLoaded = false;

        equipmentList = loadedEquipment;

        tableModel.setRowCount(0);

        long totalStock = 0;

        long availableStock = 0;

        long rentedStock = 0;

        for (Equipment equipment : equipmentList) {

            tableModel.addRow(new Object[] {

                    equipment.getEquipmentId(),

                    equipment.getEquipmentName(),

                    equipment.getCategory(),

                    equipment.getRentalRate(),

                    equipment.getTotalQuantity(),

                    equipment.getAvailableQuantity(),

                    equipment.getRentedQuantity(),

                    equipment.getAvailabilityStatus()
            });

            totalStock +=
                    equipment.getTotalQuantity();

            availableStock +=
                    equipment.getAvailableQuantity();

            rentedStock +=
                    equipment.getRentedQuantity();
        }

        typesLabel.setText(
                String.valueOf(equipmentList.size()));

        totalStockLabel.setText(
                String.valueOf(totalStock));

        availableLabel.setText(
                String.valueOf(availableStock));

        rentedLabel.setText(
                String.valueOf(rentedStock));

        dataLoaded = true;

        filterEquipment();

        updateButtonStates();
    }

    // ==========================================
    // CLEAR EQUIPMENT DATA
    // ==========================================

    private void clearEquipmentData() {

        dataLoaded = false;

        equipmentList = new ArrayList<>();

        tableModel.setRowCount(0);

        typesLabel.setText("--");

        totalStockLabel.setText("--");

        availableLabel.setText("--");

        rentedLabel.setText("--");

        updateButtonStates();
    }

    // ==========================================
    // REFRESH EQUIPMENT
    // ==========================================

    private void refreshEquipment() {

        try {

            loadEquipment();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearEquipmentData();

            showDatabaseError(e);
        }
    }

    // ==========================================
    // GET SELECTED EQUIPMENT
    // ==========================================

    private Equipment getSelectedEquipment() {

        int selectedRow =
                equipmentTable.getSelectedRow();

        if (selectedRow < 0) {

            return null;
        }

        int modelRow =
                equipmentTable.convertRowIndexToModel(
                        selectedRow);

        String equipmentId =

                tableModel.getValueAt(
                        modelRow, 0).toString();

        for (Equipment equipment : equipmentList) {

            if (equipment.getEquipmentId()
                    .equals(equipmentId)) {

                return equipment;
            }
        }

        return null;
    }

    // ==========================================
    // UPDATE BUTTON STATES
    // ==========================================

    private void updateButtonStates() {

        if (addButton == null ||
                editButton == null ||
                deleteButton == null) {

            return;
        }

        Equipment selected =
                getSelectedEquipment();

        addButton.setEnabled(dataLoaded);

        editButton.setEnabled(
                dataLoaded && selected != null);

        deleteButton.setEnabled(

                dataLoaded &&

                selected != null &&

                selected.getRentedQuantity() == 0
        );
    }

    // ==========================================
    // ADD EQUIPMENT
    // ==========================================

    private void addEquipment() {

        showEquipmentForm(null);
    }

    // ==========================================
    // EDIT EQUIPMENT
    // ==========================================

    private void editEquipment() {

        Equipment selected =
                getSelectedEquipment();

        if (selected == null) {

            JOptionPane.showMessageDialog(

                    this,

                    "Please select an equipment.",

                    "Selection Required",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        showEquipmentForm(selected);
    }

    // ==========================================
    // ADD / EDIT EQUIPMENT FORM
    // ==========================================

    private void showEquipmentForm(
            Equipment equipment) {

        boolean editing = equipment != null;

        JTextField idField = new JTextField(

                editing

                ? equipment.getEquipmentId()

                : "Auto-generated");

        idField.setEditable(false);

        JTextField nameField = new JTextField(

                editing

                ? equipment.getEquipmentName()

                : "");

        JTextField categoryField = new JTextField(

                editing

                ? equipment.getCategory()

                : "");

        JTextField rateField = new JTextField(

                editing

                ? String.valueOf(
                        equipment.getRentalRate())

                : "");

        JTextField quantityField = new JTextField(

                editing

                ? String.valueOf(
                        equipment.getTotalQuantity())

                : "");

        JTextArea descriptionArea = new JTextArea(

                editing

                ? equipment.getDescription()

                : "", 4, 25);

        descriptionArea.setLineWrap(true);

        descriptionArea.setWrapStyleWord(true);

        JPanel fieldsPanel =

                new JPanel(new GridLayout(0, 2, 10, 10));

        fieldsPanel.add(new JLabel("Equipment ID:"));

        fieldsPanel.add(idField);

        fieldsPanel.add(new JLabel("Equipment Name:"));

        fieldsPanel.add(nameField);

        fieldsPanel.add(new JLabel("Category:"));

        fieldsPanel.add(categoryField);

        fieldsPanel.add(new JLabel("Rental Rate (RM/day):"));

        fieldsPanel.add(rateField);

        fieldsPanel.add(new JLabel("Total Quantity:"));

        fieldsPanel.add(quantityField);

        if (editing) {

            fieldsPanel.add(
                    new JLabel("Currently Rented:"));

            fieldsPanel.add(
                    new JLabel(String.valueOf(
                            equipment.getRentedQuantity())));
        }

        JPanel descriptionPanel =

                new JPanel(new BorderLayout(5, 5));

        descriptionPanel.add(

                new JLabel("Description:"),

                BorderLayout.NORTH);

        descriptionPanel.add(

                new JScrollPane(descriptionArea),

                BorderLayout.CENTER);

        JPanel formPanel =
                new JPanel(new BorderLayout(10, 15));

        formPanel.setPreferredSize(
                new Dimension(480, 330));

        formPanel.add(
                fieldsPanel,
                BorderLayout.NORTH);

        formPanel.add(
                descriptionPanel,
                BorderLayout.CENTER);

        String title = editing

                ? "Edit Equipment"

                : "Add New Equipment";

        while (true) {

            int result = JOptionPane.showConfirmDialog(

                    this,

                    formPanel,

                    title,

                    JOptionPane.OK_CANCEL_OPTION,

                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {

                return;
            }

            try {

                String name =
                        nameField.getText().trim();

                String category =
                        categoryField.getText().trim();

                String description =
                        descriptionArea.getText().trim();

                double rate = Double.parseDouble(

                        rateField.getText().trim());

                int quantity = Integer.parseInt(

                        quantityField.getText().trim());

                boolean success;

                if (editing) {

                    success = controller.updateEquipment(

                            currentUser,

                            equipment.getEquipmentId(),

                            name,

                            category,

                            description,

                            rate,

                            quantity
                    );

                } else {

                    success = controller.addEquipment(

                            currentUser,

                            name,

                            category,

                            description,

                            rate,

                            quantity
                    );
                }

                if (success) {

                    JOptionPane.showMessageDialog(

                            this,

                            editing

                            ? "Equipment updated successfully."

                            : "Equipment added successfully.",

                            "Success",

                            JOptionPane.INFORMATION_MESSAGE
                    );

                } else {

                    JOptionPane.showMessageDialog(

                            this,

                            "Unable to save equipment information.",

                            "Operation Failed",

                            JOptionPane.WARNING_MESSAGE
                    );
                }

                refreshEquipment();

                return;

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(

                        this,

                        "Please enter a valid rental rate "

                        + "and whole-number quantity.",

                        "Invalid Input",

                        JOptionPane.WARNING_MESSAGE
                );

            } catch (IllegalArgumentException e) {

                JOptionPane.showMessageDialog(

                        this,

                        e.getMessage(),

                        "Invalid Input",

                        JOptionPane.WARNING_MESSAGE
                );

            } catch (SecurityException e) {

                handleAccessDenied();

                return;

            } catch (IllegalStateException e) {

                JOptionPane.showMessageDialog(

                        this,

                        e.getMessage(),

                        "Stock Error",

                        JOptionPane.ERROR_MESSAGE
                );

                refreshEquipment();

                return;

            } catch (SQLException e) {

                showDatabaseError(e);

                return;
            }
        }
    }

    // ==========================================
    // DELETE EQUIPMENT
    // ==========================================

    private void deleteEquipment() {

        Equipment selected =
                getSelectedEquipment();

        if (selected == null) {

            JOptionPane.showMessageDialog(

                    this,

                    "Please select an equipment.",

                    "Selection Required",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(

                this,

                "Are you sure you want to delete this equipment?\n\n"

                + "Equipment ID: "

                + selected.getEquipmentId()

                + "\nEquipment Name: "

                + selected.getEquipmentName()

                + "\n\nThis action cannot be undone.",

                "Confirm Delete",

                JOptionPane.YES_NO_OPTION,

                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            boolean success = controller.deleteEquipment(

                    currentUser,

                    selected.getEquipmentId()
            );

            if (success) {

                JOptionPane.showMessageDialog(

                        this,

                        "Equipment deleted successfully.",

                        "Success",

                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(

                        this,

                        "Equipment cannot be deleted.\n"

                        + "It may have existing rental records "

                        + "or rented units.",

                        "Delete Restricted",

                        JOptionPane.WARNING_MESSAGE
                );
            }

            refreshEquipment();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {

                JOptionPane.showMessageDialog(

                        this,

                        "Equipment cannot be deleted because "

                        + "related records exist.",

                        "Delete Restricted",

                        JOptionPane.WARNING_MESSAGE
                );

                refreshEquipment();

            } else {

                showDatabaseError(e);
            }
        }
    }

    // ==========================================
    // ACCESS DENIED
    // ==========================================

    private void handleAccessDenied() {

        clearEquipmentData();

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
    // DATABASE ERROR
    // ==========================================

    private void showDatabaseError(SQLException e) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(

                this,

                "Unable to complete the database operation.\n"

                + "Please check your database connection.",

                "Database Error",

                JOptionPane.ERROR_MESSAGE
        );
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