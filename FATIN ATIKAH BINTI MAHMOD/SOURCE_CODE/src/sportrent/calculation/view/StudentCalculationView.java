package sportrent.calculation.view;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.math.BigDecimal;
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

import sportrent.calculation.controller.CalculationController;
import sportrent.calculation.model.Calculation;

import sportrent.user.model.User;
import sportrent.user.view.StudentDashboard;
import sportrent.user.view.LoginView;

public class StudentCalculationView extends JFrame {

    // ==========================================
    // CURRENT STUDENT SESSION
    // ==========================================

    private final User currentUser;

    private final CalculationController controller =
            new CalculationController();

    private List<Calculation> calculationList =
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

    private JLabel rentalFeeLabel;
    private JLabel lateFeeLabel;
    private JLabel discountLabel;
    private JLabel payableLabel;

    private JTable calculationTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;

    private JComboBox<String> statusBox;

    private JButton detailsButton;

    private boolean dataLoaded = false;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public StudentCalculationView(User currentUser) {

        if (currentUser == null ||

                !"Student".equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Student access is required.");
        }

        this.currentUser = currentUser;

        setTitle("SportRent - My Rental Fees");

        setSize(1250, 750);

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

            loadCalculations();

        } catch (SecurityException e) {

            dispose();

            throw e;

        } catch (SQLException e) {

            dispose();

            throw new IllegalStateException(
                    "Unable to load rental charges.", e);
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
                createSummarySection(),
                BorderLayout.NORTH);

        contentPanel.add(
                createCalculationPanel(),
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
                "SPORTRENT | MY RENTAL FEES");

        title.setFont(
                new Font("Arial", Font.BOLD, 25));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "View Your Rental Charges, "
                + "Late Penalties and Reward Discounts");

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 13));

        subtitle.setForeground(
                new Color(210, 220, 235));

        titlePanel.add(title);
        titlePanel.add(subtitle);

        JLabel studentLabel = new JLabel(
                "STUDENT ID: " + currentUser.getUserId());

        studentLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        studentLabel.setForeground(Color.WHITE);

        header.add(
                titlePanel,
                BorderLayout.CENTER);

        header.add(
                studentLabel,
                BorderLayout.EAST);

        return header;
    }

    // ==========================================
    // SUMMARY SECTION
    // ==========================================

    private JPanel createSummarySection() {

        JPanel section =
                new JPanel(new BorderLayout(0, 10));

        section.setOpaque(false);

        JPanel cards =
                new JPanel(new GridLayout(1, 4, 15, 15));

        cards.setOpaque(false);

        rentalFeeLabel = createValueLabel(BLUE);

        lateFeeLabel = createValueLabel(RED);

        discountLabel = createValueLabel(ORANGE);

        payableLabel = createValueLabel(GREEN);

        cards.add(createCard(
                "My Rental Fees",
                rentalFeeLabel,
                BLUE));

        cards.add(createCard(
                "My Late Penalties",
                lateFeeLabel,
                RED));

        cards.add(createCard(
                "My Reward Discounts",
                discountLabel,
                ORANGE));

        cards.add(createCard(
                "Total Rental Charges",
                payableLabel,
                GREEN));

        JLabel note = new JLabel(

                "Summary includes your Approved and Returned "
                + "rentals only. Payment status is not tracked.");

        note.setFont(
                new Font("Arial", Font.PLAIN, 12));

        note.setForeground(Color.DARK_GRAY);

        section.add(cards, BorderLayout.CENTER);

        section.add(note, BorderLayout.SOUTH);

        return section;
    }

    private JLabel createValueLabel(Color color) {

        JLabel label = new JLabel("--");

        label.setFont(
                new Font("Arial", Font.BOLD, 25));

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
    // CALCULATION TABLE
    // ==========================================

    private JPanel createCalculationPanel() {

        JPanel panel =
                new JPanel(new BorderLayout(10, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        JPanel filterPanel =
                new JPanel(new BorderLayout(15, 0));

        filterPanel.setOpaque(false);

        JPanel searchPanel =
                new JPanel(new BorderLayout(10, 0));

        searchPanel.setOpaque(false);

        JLabel searchLabel =
                new JLabel("Search Rental:");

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

        JPanel statusPanel =
                new JPanel(new BorderLayout(10, 0));

        statusPanel.setOpaque(false);

        JLabel statusLabel =
                new JLabel("Rental Status:");

        statusLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        statusBox = new JComboBox<>(new String[] {

                "All Statuses",
                "Pending",
                "Approved",
                "Overdue",
                "Returned",
                "Rejected"
        });

        statusBox.setPreferredSize(
                new Dimension(150, 35));

        statusPanel.add(
                statusLabel,
                BorderLayout.WEST);

        statusPanel.add(
                statusBox,
                BorderLayout.CENTER);

        filterPanel.add(
                searchPanel,
                BorderLayout.CENTER);

        filterPanel.add(
                statusPanel,
                BorderLayout.EAST);

        panel.add(
                filterPanel,
                BorderLayout.NORTH);

        String[] columns = {

                "Rental ID",
                "Equipment",
                "Duration",
                "Due Date",
                "Rental Fee (RM)",
                "Overdue Days",
                "Late Fee (RM)",
                "Discount (RM)",
                "Payable (RM)",
                "Rental Status",
                "Calculation Status"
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

                if (column == 2 || column == 5) {

                    return Integer.class;
                }

                if (column == 4 ||
                        column == 6 ||
                        column == 7 ||
                        column == 8) {

                    return BigDecimal.class;
                }

                return String.class;
            }
        };

        calculationTable = new JTable(tableModel);

        calculationTable.setRowHeight(34);

        calculationTable.setFont(
                new Font("Arial", Font.PLAIN, 12));

        calculationTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));

        calculationTable.getTableHeader()
                .setBackground(NAVY);

        calculationTable.getTableHeader()
                .setForeground(Color.WHITE);

        calculationTable.getTableHeader()
                .setReorderingAllowed(false);

        calculationTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        calculationTable.setFillsViewportHeight(true);

        calculationTable.setSelectionBackground(
                new Color(220, 235, 250));

        calculationTable.setSelectionForeground(NAVY);

        calculationTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        int[] widths = {

                150, 180, 80, 110,
                120, 110, 110, 110,
                120, 110, 170
        };

        for (int i = 0; i < widths.length; i++) {

            calculationTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        sorter = new TableRowSorter<>(tableModel);

        calculationTable.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(

                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {

                        filterCalculations();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {

                        filterCalculations();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {

                        filterCalculations();
                    }
                });

        statusBox.addActionListener(
                e -> filterCalculations());

        calculationTable.getSelectionModel()
                .addListSelectionListener(
                        e -> updateButtonStates());

        panel.add(

                new JScrollPane(calculationTable),

                BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // SEARCH AND STATUS FILTER
    // ==========================================

    private void filterCalculations() {

        if (sorter == null) {

            return;
        }

        String keyword =
                searchField.getText().trim();

        String status =
                (String) statusBox.getSelectedItem();

        List<RowFilter<DefaultTableModel, Integer>>
                filters = new ArrayList<>();

        if (!keyword.isEmpty()) {

            filters.add(

                    RowFilter.regexFilter(

                            "(?i)" + Pattern.quote(keyword)
                    )
            );
        }

        if (status != null &&
                !"All Statuses".equals(status)) {

            filters.add(

                    RowFilter.regexFilter(

                            "^" + Pattern.quote(status) + "$",

                            9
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
                "View Fee Details", BLUE);

        JButton rulesButton = createButton(
                "Calculation Rules", GREEN);

        JButton refreshButton = createButton(
                "Refresh", ORANGE);

        JButton backButton = createButton(
                "Back to Dashboard", NAVY);

        detailsButton.addActionListener(
                e -> viewCalculationDetails());

        rulesButton.addActionListener(
                e -> showCalculationRules());

        refreshButton.addActionListener(
                e -> refreshCalculations());

        backButton.addActionListener(
                e -> backToDashboard());

        panel.add(detailsButton);
        panel.add(rulesButton);
        panel.add(refreshButton);
        panel.add(backButton);

        detailsButton.setEnabled(false);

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

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        button.setPreferredSize(
                new Dimension(180, 42));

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
    // FORMAT MONEY
    // ==========================================

    private String formatMoney(BigDecimal amount) {

        return "RM " + amount.toPlainString();
    }

    // ==========================================
    // LOAD STUDENT CALCULATIONS
    // ==========================================

    private void loadCalculations()
            throws SQLException {

        List<Calculation> loadedCalculations =
                controller.getStudentCalculations(
                        currentUser);

        dataLoaded = false;

        calculationList = loadedCalculations;

        tableModel.setRowCount(0);

        BigDecimal totalRentalFees =
                new BigDecimal("0.00");

        BigDecimal totalLateFees =
                new BigDecimal("0.00");

        BigDecimal totalDiscounts =
                new BigDecimal("0.00");

        BigDecimal totalPayable =
                new BigDecimal("0.00");

        for (Calculation calculation : calculationList) {

            String displayStatus =

                    calculation.isOverdue()

                    ? "Overdue"

                    : calculation.getStatus();

            tableModel.addRow(new Object[] {

                    calculation.getRentalId(),

                    calculation.getEquipmentName(),

                    calculation.getDuration(),

                    calculation.getDueDate().toString(),

                    calculation.getRentalFee(),

                    calculation.getOverdueDays(),

                    calculation.getLateFee(),

                    calculation.getRewardDiscount(),

                    calculation.getTotalPayable(),

                    displayStatus,

                    calculation.getCalculationStatus()
            });

            if ("Approved".equals(
                    calculation.getStatus()) ||

                    "Returned".equals(
                            calculation.getStatus())) {

                totalRentalFees = totalRentalFees.add(
                        calculation.getRentalFee());

                totalLateFees = totalLateFees.add(
                        calculation.getLateFee());

                totalDiscounts = totalDiscounts.add(
                        calculation.getRewardDiscount());

                totalPayable = totalPayable.add(
                        calculation.getTotalPayable());
            }
        }

        rentalFeeLabel.setText(
                formatMoney(totalRentalFees));

        lateFeeLabel.setText(
                formatMoney(totalLateFees));

        discountLabel.setText(
                formatMoney(totalDiscounts));

        payableLabel.setText(
                formatMoney(totalPayable));

        dataLoaded = true;

        filterCalculations();

        updateButtonStates();
    }

    // ==========================================
    // CLEAR CALCULATION DATA
    // ==========================================

    private void clearCalculationData() {

        dataLoaded = false;

        calculationList = new ArrayList<>();

        tableModel.setRowCount(0);

        rentalFeeLabel.setText("--");

        lateFeeLabel.setText("--");

        discountLabel.setText("--");

        payableLabel.setText("--");

        updateButtonStates();
    }

    // ==========================================
    // REFRESH CALCULATIONS
    // ==========================================

    private void refreshCalculations() {

        try {

            loadCalculations();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearCalculationData();

            showDatabaseError(e);
        }
    }

    // ==========================================
    // GET SELECTED CALCULATION
    // ==========================================

    private Calculation getSelectedCalculation() {

        int selectedRow =
                calculationTable.getSelectedRow();

        if (selectedRow < 0) {

            return null;
        }

        int modelRow =

                calculationTable.convertRowIndexToModel(
                        selectedRow);

        String rentalId =

                tableModel.getValueAt(
                        modelRow, 0).toString();

        for (Calculation calculation : calculationList) {

            if (calculation.getRentalId()
                    .equals(rentalId)) {

                return calculation;
            }
        }

        return null;
    }

    // ==========================================
    // UPDATE BUTTON STATES
    // ==========================================

    private void updateButtonStates() {

        if (detailsButton == null) {

            return;
        }

        detailsButton.setEnabled(

                dataLoaded &&

                getSelectedCalculation() != null
        );
    }

    // ==========================================
    // VIEW CALCULATION DETAILS
    // ==========================================

    private void viewCalculationDetails() {

        Calculation selected =
                getSelectedCalculation();

        if (selected == null) {

            JOptionPane.showMessageDialog(

                    this,

                    "Please select a rental record.",

                    "Selection Required",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            Calculation calculation =

                    controller.getCalculationByRentalId(

                            currentUser,

                            selected.getRentalId());

            if (calculation == null) {

                JOptionPane.showMessageDialog(

                        this,

                        "Rental record was not found.",

                        "Record Not Found",

                        JOptionPane.WARNING_MESSAGE
                );

                refreshCalculations();

                return;
            }

            JPanel detailsPanel =
                    new JPanel(new BorderLayout(10, 15));

            detailsPanel.setBorder(
                    new EmptyBorder(10, 10, 10, 10));

            JPanel informationPanel =

                    new JPanel(
                            new GridLayout(0, 2, 12, 10));

            addDetailRow(

                    informationPanel,

                    "Rental ID:",

                    calculation.getRentalId());

            addDetailRow(

                    informationPanel,

                    "Student ID:",

                    calculation.getStudentId());

            addDetailRow(

                    informationPanel,

                    "Equipment:",

                    calculation.getEquipmentName());

            addDetailRow(

                    informationPanel,

                    "Duration:",

                    calculation.getDuration() + " day(s)");

            addDetailRow(

                    informationPanel,

                    "Rental Date:",

                    calculation.getRentalDate().toString());

            addDetailRow(

                    informationPanel,

                    "Due Date:",

                    calculation.getDueDate().toString());

            addDetailRow(

                    informationPanel,

                    "Return Date:",

                    calculation.getReturnDate() == null

                    ? "Not returned"

                    : calculation.getReturnDate().toString());

            addDetailRow(

                    informationPanel,

                    "Rental Status:",

                    calculation.isOverdue()

                    ? "Overdue"

                    : calculation.getStatus());

            addDetailRow(

                    informationPanel,

                    "Calculation Status:",

                    calculation.getCalculationStatus());

            JPanel chargesPanel =

                    new JPanel(
                            new GridLayout(0, 2, 12, 10));

            chargesPanel.setBorder(

                    BorderFactory.createTitledBorder(
                            "My Rental Charge Breakdown"));

            addDetailRow(

                    chargesPanel,

                    "Rental Fee:",

                    formatMoney(
                            calculation.getRentalFee()));

            addDetailRow(

                    chargesPanel,

                    "Overdue Days:",

                    String.valueOf(
                            calculation.getOverdueDays()));

            addDetailRow(

                    chargesPanel,

                    "Late Penalty:",

                    formatMoney(
                            calculation.getLateFee()));

            addDetailRow(

                    chargesPanel,

                    "Subtotal:",

                    formatMoney(
                            calculation.getSubtotal()));

            addDetailRow(

                    chargesPanel,

                    "Reward Discount:",

                    "- " + formatMoney(
                            calculation.getRewardDiscount()));

            JLabel totalTitle =
                    new JLabel("TOTAL PAYABLE:");

            totalTitle.setFont(
                    new Font("Arial", Font.BOLD, 16));

            totalTitle.setForeground(NAVY);

            JLabel totalValue = new JLabel(

                    formatMoney(
                            calculation.getTotalPayable()));

            totalValue.setFont(
                    new Font("Arial", Font.BOLD, 20));

            totalValue.setForeground(GREEN);

            chargesPanel.add(totalTitle);

            chargesPanel.add(totalValue);

            JPanel innerPanel =
                    new JPanel(new BorderLayout(0, 15));

            innerPanel.add(

                    informationPanel,

                    BorderLayout.NORTH);

            innerPanel.add(

                    chargesPanel,

                    BorderLayout.CENTER);

            String noteText;

            if (calculation.isFinalized()) {

                noteText =
                        "Final charges. Payment is not verified.";

            } else if ("Rejected".equals(
                    calculation.getStatus())) {

                noteText =
                        "This rental has no payable charges.";

            } else {

                noteText =
                        "Estimated charges may change before return.";
            }

            JLabel note = new JLabel(noteText);

            note.setFont(
                    new Font("Arial", Font.ITALIC, 12));

            detailsPanel.add(

                    innerPanel,

                    BorderLayout.CENTER);

            detailsPanel.add(

                    note,

                    BorderLayout.SOUTH);

            JScrollPane scrollPane =
                    new JScrollPane(detailsPanel);

            scrollPane.setPreferredSize(
                    new Dimension(520, 530));

            scrollPane.getVerticalScrollBar()
                    .setUnitIncrement(16);

            JOptionPane.showMessageDialog(

                    this,

                    scrollPane,

                    "My Rental Fee Details",

                    JOptionPane.PLAIN_MESSAGE
            );

            refreshCalculations();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearCalculationData();

            showDatabaseError(e);
        }
    }

    // ==========================================
    // ADD DETAIL ROW
    // ==========================================

    private void addDetailRow(

            JPanel panel,

            String label,

            String value) {

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        fieldLabel.setForeground(NAVY);

        JLabel valueLabel = new JLabel(

                value == null ? "-" : value);

        valueLabel.setFont(
                new Font("Arial", Font.PLAIN, 13));

        panel.add(fieldLabel);

        panel.add(valueLabel);
    }

    // ==========================================
    // SHOW CALCULATION RULES
    // ==========================================

    private void showCalculationRules() {

        String rules =

                "SPORTRENT RENTAL FEE GUIDE\n\n"

                + "1. Rental Fee\n"

                + "Rental Rate x Rental Duration\n\n"

                + "2. Overdue Days\n"

                + "Actual Date - Due Date (minimum 0)\n\n"

                + "3. Late Penalty\n"

                + "Overdue Days x RM "

                + CalculationController.LATE_PENALTY_RATE
                        .toPlainString()

                + "\n\n"

                + "4. Reward Discount\n"

                + "50 points = RM 2.00\n"

                + "100 points = RM 5.00\n\n"

                + "Reward redemption is managed through "
                + "the Reward Points module.\n\n"

                + "5. Total Payable\n"

                + "Rental Fee + Late Penalty - Discount\n\n"

                + "Pending / Approved: Estimated charges\n"

                + "Returned: Finalized charges\n"

                + "Rejected: No charges\n\n"

                + "Return equipment on time to avoid "
                + "late penalties.";

        JTextArea rulesArea = new JTextArea(rules);

        rulesArea.setEditable(false);

        rulesArea.setFont(
                new Font("Arial", Font.PLAIN, 14));

        rulesArea.setLineWrap(true);

        rulesArea.setWrapStyleWord(true);

        rulesArea.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        rulesArea.setCaretPosition(0);

        JScrollPane scrollPane =
                new JScrollPane(rulesArea);

        scrollPane.setPreferredSize(
                new Dimension(480, 480));

        JOptionPane.showMessageDialog(

                this,

                scrollPane,

                "Rental Fee Guide",

                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // ACCESS DENIED
    // ==========================================

    private void handleAccessDenied() {

        clearCalculationData();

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

                "Unable to retrieve your rental charges.\n"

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