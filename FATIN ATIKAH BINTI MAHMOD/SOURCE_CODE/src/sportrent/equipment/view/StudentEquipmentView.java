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
import java.util.TreeSet;
import java.util.regex.Pattern;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;

import sportrent.equipment.controller.EquipmentController;
import sportrent.equipment.model.Equipment;

import sportrent.rental.view.StudentRentalView;

import sportrent.user.model.User;
import sportrent.user.view.StudentDashboard;
import sportrent.user.view.LoginView;

public class StudentEquipmentView extends JFrame {

    // ==========================================
    // CURRENT STUDENT SESSION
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

    private JLabel totalTypesLabel;
    private JLabel availableTypesLabel;
    private JLabel availableUnitsLabel;

    private JTable equipmentTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;

    private JComboBox<String> categoryBox;

    private JCheckBox availableOnlyBox;

    private JButton detailsButton;
    private JButton rentButton;

    private boolean dataLoaded = false;

    private boolean updatingFilters = false;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public StudentEquipmentView(User currentUser) {

        if (currentUser == null ||

                !"Student".equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Student access is required.");
        }

        this.currentUser = currentUser;

        setTitle("SportRent - Browse Equipment");

        setSize(1150, 750);

        setMinimumSize(new Dimension(950, 650));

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
                "SPORTRENT | BROWSE EQUIPMENT");

        title.setFont(
                new Font("Arial", Font.BOLD, 24));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Explore Sports Equipment Available for Rental");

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

        JPanel panel =
                new JPanel(new GridLayout(1, 3, 15, 15));

        panel.setOpaque(false);

        totalTypesLabel = createValueLabel(NAVY);

        availableTypesLabel = createValueLabel(BLUE);

        availableUnitsLabel = createValueLabel(GREEN);

        panel.add(createCard(
                "Equipment Types",
                totalTypesLabel,
                NAVY));

        panel.add(createCard(
                "Available Equipment Types",
                availableTypesLabel,
                BLUE));

        panel.add(createCard(
                "Available Units",
                availableUnitsLabel,
                GREEN));

        return panel;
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
    // EQUIPMENT TABLE AND FILTERS
    // ==========================================

    private JPanel createEquipmentPanel() {

        JPanel panel =
                new JPanel(new BorderLayout(10, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        JPanel filterPanel =
                new JPanel(new BorderLayout(15, 10));

        filterPanel.setOpaque(false);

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

        JPanel categoryPanel =
                new JPanel(new BorderLayout(10, 0));

        categoryPanel.setOpaque(false);

        JLabel categoryLabel =
                new JLabel("Category:");

        categoryLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        categoryBox = new JComboBox<>();

        categoryBox.addItem("All Categories");

        categoryBox.setPreferredSize(
                new Dimension(160, 35));

        categoryPanel.add(
                categoryLabel,
                BorderLayout.WEST);

        categoryPanel.add(
                categoryBox,
                BorderLayout.CENTER);

        availableOnlyBox =
                new JCheckBox("Available Only");

        availableOnlyBox.setOpaque(false);

        availableOnlyBox.setFont(
                new Font("Arial", Font.PLAIN, 13));

        JPanel rightFilters =
                new JPanel(new BorderLayout(15, 0));

        rightFilters.setOpaque(false);

        rightFilters.add(
                categoryPanel,
                BorderLayout.CENTER);

        rightFilters.add(
                availableOnlyBox,
                BorderLayout.EAST);

        filterPanel.add(
                searchPanel,
                BorderLayout.CENTER);

        filterPanel.add(
                rightFilters,
                BorderLayout.EAST);

        panel.add(
                filterPanel,
                BorderLayout.NORTH);

        // ======================================
        // TABLE MODEL
        // ======================================

        String[] columns = {

                "Equipment ID",
                "Equipment Name",
                "Category",
                "Rental Rate (RM/day)",
                "Available Units",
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
            public Class<?> getColumnClass(
                    int column) {

                if (column == 3) {

                    return Double.class;
                }

                if (column == 4) {

                    return Integer.class;
                }

                return String.class;
            }
        };

        equipmentTable = new JTable(tableModel);

        equipmentTable.setRowHeight(34);

        equipmentTable.setFont(
                new Font("Arial", Font.PLAIN, 13));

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
                .getColumn(1).setPreferredWidth(200);

        equipmentTable.getColumnModel()
                .getColumn(3).setPreferredWidth(150);

        equipmentTable.getColumnModel()
                .getColumn(5).setPreferredWidth(110);

        // RENTAL RATE FORMAT

        equipmentTable.getColumnModel()
                .getColumn(3).setCellRenderer(

                new DefaultTableCellRenderer() {

                    @Override
                    protected void setValue(Object value) {

                        if (value instanceof Number) {

                            setText(String.format(
                                    "%.2f",
                                    ((Number) value)
                                            .doubleValue()));

                        } else {

                            super.setValue(value);
                        }
                    }
                }
        );

        // AVAILABILITY STATUS COLOUR

        equipmentTable.getColumnModel()
                .getColumn(5).setCellRenderer(

                new DefaultTableCellRenderer() {

                    @Override
                    public java.awt.Component
                            getTableCellRendererComponent(

                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {

                        super.getTableCellRendererComponent(

                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column);

                        setFont(new Font(
                                "Arial", Font.BOLD, 12));

                        if ("Available".equals(value)) {

                            setForeground(GREEN);

                        } else {

                            setForeground(RED);
                        }

                        return this;
                    }
                }
        );

        sorter = new TableRowSorter<>(tableModel);

        equipmentTable.setRowSorter(sorter);

        // ======================================
        // SEARCH AND FILTER LISTENERS
        // ======================================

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

        categoryBox.addActionListener(
                e -> filterEquipment());

        availableOnlyBox.addActionListener(
                e -> filterEquipment());

        equipmentTable.getSelectionModel()
                .addListSelectionListener(
                        e -> updateButtonStates());

        panel.add(

                new JScrollPane(equipmentTable),

                BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // SEARCH AND CATEGORY FILTER
    // ==========================================

    private void filterEquipment() {

        if (updatingFilters || sorter == null) {

            return;
        }

        String keyword =
                searchField.getText().trim();

        String category =
                (String) categoryBox.getSelectedItem();

        List<RowFilter<DefaultTableModel, Integer>>
                filters = new ArrayList<>();

        if (!keyword.isEmpty()) {

            filters.add(

                    RowFilter.regexFilter(

                            "(?i)" + Pattern.quote(keyword)
                    )
            );
        }

        if (categoryBox.getSelectedIndex() > 0 &&
                category != null) {

            filters.add(

                    RowFilter.regexFilter(

                            "^" + Pattern.quote(category) + "$",

                            2
                    )
            );
        }

        if (availableOnlyBox.isSelected()) {

            filters.add(

                    RowFilter.numberFilter(

                            RowFilter.ComparisonType.AFTER,

                            0,

                            4
                    )
            );
        }

        if (filters.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.andFilter(filters));
        }

        updateButtonStates();
    }

    // ==========================================
    // ACTION BUTTONS
    // ==========================================

    private JPanel createActionPanel() {

        JPanel panel =
                new JPanel(new GridLayout(1, 4, 12, 0));

        panel.setOpaque(false);

        detailsButton = createButton(
                "View Details", BLUE);

        rentButton = createButton(
                "Go to Rental Form", GREEN);

        JButton refreshButton = createButton(
                "Refresh", ORANGE);

        JButton backButton = createButton(
                "Back to Dashboard", NAVY);

        detailsButton.addActionListener(
                e -> viewEquipmentDetails());

        rentButton.addActionListener(
                e -> openRentalManagement());

        refreshButton.addActionListener(
                e -> refreshEquipment());

        backButton.addActionListener(
                e -> backToDashboard());

        panel.add(detailsButton);

        panel.add(rentButton);

        panel.add(refreshButton);

        panel.add(backButton);

        detailsButton.setEnabled(false);

        rentButton.setEnabled(false);

        return panel;
    }

    private JButton createButton(

            String text,
            Color color) {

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

                + " | Student ID: "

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

        int availableTypes = 0;

        long availableUnits = 0;

        TreeSet<String> categories =
                new TreeSet<>();

        for (Equipment equipment : equipmentList) {

            tableModel.addRow(new Object[] {

                    equipment.getEquipmentId(),

                    equipment.getEquipmentName(),

                    equipment.getCategory(),

                    equipment.getRentalRate(),

                    equipment.getAvailableQuantity(),

                    equipment.getAvailabilityStatus()
            });

            categories.add(
                    equipment.getCategory());

            if (equipment.isAvailable()) {

                availableTypes++;
            }

            availableUnits +=
                    equipment.getAvailableQuantity();
        }

        totalTypesLabel.setText(
                String.valueOf(equipmentList.size()));

        availableTypesLabel.setText(
                String.valueOf(availableTypes));

        availableUnitsLabel.setText(
                String.valueOf(availableUnits));

        // UPDATE CATEGORY FILTER

        String previousCategory =
                (String) categoryBox.getSelectedItem();

        boolean hadCategory =
                categoryBox.getSelectedIndex() > 0;

        updatingFilters = true;

        try {

            categoryBox.removeAllItems();

            categoryBox.addItem("All Categories");

            for (String category : categories) {

                categoryBox.addItem(category);
            }

            categoryBox.setSelectedIndex(0);

            if (hadCategory &&
                    previousCategory != null) {

                for (int i = 1;
                        i < categoryBox.getItemCount();
                        i++) {

                    if (previousCategory.equals(
                            categoryBox.getItemAt(i))) {

                        categoryBox.setSelectedIndex(i);

                        break;
                    }
                }
            }

        } finally {

            updatingFilters = false;
        }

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

        totalTypesLabel.setText("--");

        availableTypesLabel.setText("--");

        availableUnitsLabel.setText("--");

        updatingFilters = true;

        try {

            categoryBox.removeAllItems();

            categoryBox.addItem("All Categories");

        } finally {

            updatingFilters = false;
        }

        filterEquipment();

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

        if (detailsButton == null ||
                rentButton == null) {

            return;
        }

        Equipment selected =
                getSelectedEquipment();

        detailsButton.setEnabled(

                dataLoaded && selected != null);

        boolean hasAvailableEquipment = false;

        for (Equipment equipment : equipmentList) {

            if (equipment.isAvailable()) {

                hasAvailableEquipment = true;

                break;
            }
        }

        rentButton.setEnabled(

                dataLoaded && hasAvailableEquipment);
    }

    // ==========================================
    // VIEW EQUIPMENT DETAILS
    // ==========================================

    private void viewEquipmentDetails() {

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

        try {

            // Retrieve the latest equipment information.

            Equipment equipment =
                    controller.getEquipmentById(

                            currentUser,

                            selected.getEquipmentId());

            if (equipment == null) {

                JOptionPane.showMessageDialog(

                        this,

                        "Equipment is no longer available.",

                        "Equipment Not Found",

                        JOptionPane.WARNING_MESSAGE
                );

                refreshEquipment();

                return;
            }

            JPanel detailsPanel =
                    new JPanel(new BorderLayout(10, 15));

            JPanel informationPanel =

                    new JPanel(
                            new GridLayout(0, 2, 10, 10));

            informationPanel.add(
                    new JLabel("Equipment ID:"));

            informationPanel.add(
                    new JLabel(equipment.getEquipmentId()));

            informationPanel.add(
                    new JLabel("Equipment Name:"));

            informationPanel.add(
                    new JLabel(equipment.getEquipmentName()));

            informationPanel.add(
                    new JLabel("Category:"));

            informationPanel.add(
                    new JLabel(equipment.getCategory()));

            informationPanel.add(
                    new JLabel("Rental Rate:"));

            informationPanel.add(

                    new JLabel(String.format(

                            "RM %.2f / day",

                            equipment.getRentalRate())));

            informationPanel.add(
                    new JLabel("Available Units:"));

            informationPanel.add(

                    new JLabel(String.valueOf(
                            equipment.getAvailableQuantity())));

            informationPanel.add(
                    new JLabel("Status:"));

            JLabel status = new JLabel(
                    equipment.getAvailabilityStatus());

            status.setForeground(

                    equipment.isAvailable()

                    ? GREEN

                    : RED);

            informationPanel.add(status);

            JTextArea descriptionArea =

                    new JTextArea(
                            equipment.getDescription(), 4, 25);

            descriptionArea.setEditable(false);

            descriptionArea.setLineWrap(true);

            descriptionArea.setWrapStyleWord(true);

            JPanel descriptionPanel =
                    new JPanel(new BorderLayout(5, 5));

            descriptionPanel.add(

                    new JLabel("Description:"),

                    BorderLayout.NORTH);

            descriptionPanel.add(

                    new JScrollPane(descriptionArea),

                    BorderLayout.CENTER);

            detailsPanel.setPreferredSize(
                    new Dimension(450, 300));

            detailsPanel.add(
                    informationPanel,
                    BorderLayout.NORTH);

            detailsPanel.add(
                    descriptionPanel,
                    BorderLayout.CENTER);

            JOptionPane.showMessageDialog(

                    this,

                    detailsPanel,

                    "Equipment Details",

                    JOptionPane.PLAIN_MESSAGE
            );

            refreshEquipment();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearEquipmentData();

            showDatabaseError(e);
        }
    }

    // ==========================================
    // OPEN RENTAL MANAGEMENT
    // ==========================================

    private void openRentalManagement() {

        try {

            List<Equipment> availableEquipment =
                    controller.getAvailableEquipment(
                            currentUser);

            if (availableEquipment.isEmpty()) {

                JOptionPane.showMessageDialog(

                        this,

                        "No equipment is currently available.",

                        "Out of Stock",

                        JOptionPane.WARNING_MESSAGE
                );

                refreshEquipment();

                return;
            }

            StudentRentalView rentalView =
                    new StudentRentalView(currentUser);

            rentalView.setVisible(true);

            dispose();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearEquipmentData();

            showDatabaseError(e);

        } catch (RuntimeException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(

                    this,

                    "Unable to open Rental Management.",

                    "Navigation Error",

                    JOptionPane.ERROR_MESSAGE
            );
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

                "Unable to retrieve equipment information.\n"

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