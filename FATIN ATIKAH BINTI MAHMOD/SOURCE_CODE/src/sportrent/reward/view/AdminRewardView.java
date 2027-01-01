package sportrent.reward.view;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import sportrent.reward.controller.RewardController;
import sportrent.reward.model.RewardTransaction;

import sportrent.user.model.User;
import sportrent.user.view.AdminDashboard;
import sportrent.user.view.LoginView;

public class AdminRewardView extends JFrame {

    // ==========================================
    // CURRENT ADMIN SESSION
    // ==========================================

    private final User currentUser;

    private final RewardController controller =
            new RewardController();

    private List<RewardTransaction> transactionList =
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

    private final Color PURPLE =
            new Color(112, 75, 165);

    // ==========================================
    // GUI COMPONENTS
    // ==========================================

    private JLabel earnedPointsLabel;
    private JLabel redeemedPointsLabel;
    private JLabel balanceLabel;
    private JLabel discountLabel;

    private JTable transactionTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;

    private JComboBox<String> typeBox;

    private JButton detailsButton;
    private JButton balanceButton;

    private boolean dataLoaded = false;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm:ss");

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AdminRewardView(User currentUser) {

        if (currentUser == null ||

                !"Admin".equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Admin access is required.");
        }

        this.currentUser = currentUser;

        setTitle("SportRent - Reward Points Management");

        setSize(1350, 780);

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

            loadTransactions();

        } catch (SecurityException e) {

            dispose();

            throw e;

        } catch (SQLException e) {

            dispose();

            throw new IllegalStateException(
                    "Unable to load reward transactions.", e);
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
                createTransactionPanel(),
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
                "SPORTRENT | REWARD POINTS MANAGEMENT");

        title.setFont(
                new Font("Arial", Font.BOLD, 24));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Monitor Student Reward Points, "
                + "Redemptions and Rental Discounts");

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
    // SUMMARY SECTION
    // ==========================================

    private JPanel createSummarySection() {

        JPanel section =
                new JPanel(new BorderLayout(0, 10));

        section.setOpaque(false);

        JPanel cards =
                new JPanel(new GridLayout(1, 4, 15, 15));

        cards.setOpaque(false);

        earnedPointsLabel =
                createValueLabel(GREEN);

        redeemedPointsLabel =
                createValueLabel(ORANGE);

        balanceLabel =
                createValueLabel(BLUE);

        discountLabel =
                createValueLabel(PURPLE);

        cards.add(createCard(

                "Total Earned Points",

                earnedPointsLabel,

                GREEN));

        cards.add(createCard(

                "Total Redeemed Points",

                redeemedPointsLabel,

                ORANGE));

        cards.add(createCard(

                "Total Available Points",

                balanceLabel,

                BLUE));

        cards.add(createCard(

                "Total Reward Discounts",

                discountLabel,

                PURPLE));

        JLabel note = new JLabel(

                "Summary covers all recorded reward "
                + "transactions across student accounts.");

        note.setFont(
                new Font("Arial", Font.PLAIN, 12));

        note.setForeground(Color.DARK_GRAY);

        section.add(
                cards,
                BorderLayout.CENTER);

        section.add(
                note,
                BorderLayout.SOUTH);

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

                        new EmptyBorder(
                                15, 15, 15, 15)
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
    // TRANSACTION TABLE
    // ==========================================

    private JPanel createTransactionPanel() {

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
                new JLabel("Search Transaction:");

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

        JPanel typePanel =
                new JPanel(new BorderLayout(10, 0));

        typePanel.setOpaque(false);

        JLabel typeLabel =
                new JLabel("Transaction Type:");

        typeLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        typeBox = new JComboBox<>(new String[] {

                "All Types",
                "Earned",
                "Redeemed"
        });

        typeBox.setPreferredSize(
                new Dimension(150, 35));

        typePanel.add(
                typeLabel,
                BorderLayout.WEST);

        typePanel.add(
                typeBox,
                BorderLayout.CENTER);

        filterPanel.add(
                searchPanel,
                BorderLayout.CENTER);

        filterPanel.add(
                typePanel,
                BorderLayout.EAST);

        panel.add(
                filterPanel,
                BorderLayout.NORTH);

        String[] columns = {

                "Transaction ID",
                "Student ID",
                "Student Name",
                "Rental ID",
                "Equipment",
                "Type",
                "Points",
                "Discount (RM)",
                "Description",
                "Transaction Date"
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

                if (column == 6) {

                    return Integer.class;
                }

                if (column == 7) {

                    return BigDecimal.class;
                }

                return String.class;
            }
        };

        transactionTable = new JTable(tableModel);

        transactionTable.setRowHeight(34);

        transactionTable.setFont(
                new Font("Arial", Font.PLAIN, 12));

        transactionTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));

        transactionTable.getTableHeader()
                .setBackground(NAVY);

        transactionTable.getTableHeader()
                .setForeground(Color.WHITE);

        transactionTable.getTableHeader()
                .setReorderingAllowed(false);

        transactionTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        transactionTable.setFillsViewportHeight(true);

        transactionTable.setSelectionBackground(
                new Color(220, 235, 250));

        transactionTable.setSelectionForeground(NAVY);

        transactionTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        int[] widths = {

                190, 110, 180, 150, 180,

                100, 80, 120, 350, 180
        };

        for (int i = 0; i < widths.length; i++) {

            transactionTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        sorter = new TableRowSorter<>(tableModel);

        transactionTable.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(

                new DocumentListener() {

                    @Override
                    public void insertUpdate(
                            DocumentEvent e) {

                        filterTransactions();
                    }

                    @Override
                    public void removeUpdate(
                            DocumentEvent e) {

                        filterTransactions();
                    }

                    @Override
                    public void changedUpdate(
                            DocumentEvent e) {

                        filterTransactions();
                    }
                });

        typeBox.addActionListener(
                e -> filterTransactions());

        transactionTable.getSelectionModel()
                .addListSelectionListener(

                        e -> updateButtonStates());

        panel.add(

                new JScrollPane(transactionTable),

                BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // SEARCH AND FILTER
    // ==========================================

    private void filterTransactions() {

        if (sorter == null) {

            return;
        }

        String keyword =
                searchField.getText().trim();

        String type =
                (String) typeBox.getSelectedItem();

        List<RowFilter<DefaultTableModel, Integer>>
                filters = new ArrayList<>();

        if (!keyword.isEmpty()) {

            filters.add(

                    RowFilter.regexFilter(

                            "(?i)" + Pattern.quote(keyword)
                    )
            );
        }

        if (type != null &&
                !"All Types".equals(type)) {

            filters.add(

                    RowFilter.regexFilter(

                            "^" + Pattern.quote(type) + "$",

                            5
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
                new JPanel(new GridLayout(1, 5, 10, 0));

        panel.setOpaque(false);

        detailsButton = createButton(

                "Transaction Details",

                BLUE);

        balanceButton = createButton(

                "Student Balance",

                PURPLE);

        JButton rulesButton = createButton(

                "Reward Rules",

                GREEN);

        JButton refreshButton = createButton(

                "Refresh",

                ORANGE);

        JButton backButton = createButton(

                "Back to Dashboard",

                NAVY);

        detailsButton.addActionListener(
                e -> viewTransactionDetails());

        balanceButton.addActionListener(
                e -> viewStudentBalance());

        rulesButton.addActionListener(
                e -> showRewardRules());

        refreshButton.addActionListener(
                e -> refreshTransactions());

        backButton.addActionListener(
                e -> backToDashboard());

        panel.add(detailsButton);

        panel.add(balanceButton);

        panel.add(rulesButton);

        panel.add(refreshButton);

        panel.add(backButton);

        detailsButton.setEnabled(false);

        balanceButton.setEnabled(false);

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
    // LOAD ALL REWARD TRANSACTIONS
    // ==========================================

    private void loadTransactions()
            throws SQLException {

        List<RewardTransaction> loadedTransactions =

                controller.getAllTransactions(
                        currentUser);

        dataLoaded = false;

        transactionList = loadedTransactions;

        tableModel.setRowCount(0);

        long totalEarned = 0;

        long totalRedeemed = 0;

        BigDecimal totalDiscount =
                new BigDecimal("0.00");

        for (RewardTransaction transaction
                : transactionList) {

            tableModel.addRow(new Object[] {

                    transaction.getTransactionId(),

                    transaction.getStudentId(),

                    transaction.getStudentName(),

                    transaction.getRentalId(),

                    transaction.getEquipmentName(),

                    transaction.getTransactionType(),

                    transaction.getPoints(),

                    transaction.getDiscountAmount(),

                    transaction.getDescription(),

                    transaction.getTransactionDate()
                            .format(dateFormatter)
            });

            totalEarned +=
                    transaction.getEarnedPoints();

            totalRedeemed +=
                    transaction.getRedeemedPoints();

            totalDiscount = totalDiscount.add(

                    transaction.getDiscountAmount());
        }

        long totalBalance =
                totalEarned - totalRedeemed;

        earnedPointsLabel.setText(

                totalEarned + " pts");

        redeemedPointsLabel.setText(

                totalRedeemed + " pts");

        balanceLabel.setText(

                totalBalance + " pts");

        discountLabel.setText(

                "RM " + totalDiscount.toPlainString());

        dataLoaded = true;

        filterTransactions();

        updateButtonStates();
    }

    // ==========================================
    // CLEAR TRANSACTION DATA
    // ==========================================

    private void clearTransactionData() {

        dataLoaded = false;

        transactionList = new ArrayList<>();

        tableModel.setRowCount(0);

        earnedPointsLabel.setText("--");

        redeemedPointsLabel.setText("--");

        balanceLabel.setText("--");

        discountLabel.setText("--");

        updateButtonStates();
    }

    // ==========================================
    // REFRESH TRANSACTIONS
    // ==========================================

    private void refreshTransactions() {

        try {

            loadTransactions();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearTransactionData();

            showDatabaseError(e);
        }
    }

    // ==========================================
    // GET SELECTED TRANSACTION
    // ==========================================

    private RewardTransaction getSelectedTransaction() {

        int selectedRow =
                transactionTable.getSelectedRow();

        if (selectedRow < 0) {

            return null;
        }

        int modelRow =

                transactionTable.convertRowIndexToModel(
                        selectedRow);

        String transactionId =

                tableModel.getValueAt(
                        modelRow, 0).toString();

        for (RewardTransaction transaction
                : transactionList) {

            if (transaction.getTransactionId()
                    .equals(transactionId)) {

                return transaction;
            }
        }

        return null;
    }

    // ==========================================
    // UPDATE BUTTON STATES
    // ==========================================

    private void updateButtonStates() {

        if (detailsButton == null ||
                balanceButton == null) {

            return;
        }

        boolean hasSelection =

                dataLoaded &&

                getSelectedTransaction() != null;

        detailsButton.setEnabled(hasSelection);

        balanceButton.setEnabled(dataLoaded);
    }

    // ==========================================
    // VIEW TRANSACTION DETAILS
    // ==========================================

    private void viewTransactionDetails() {

        RewardTransaction selected =
                getSelectedTransaction();

        if (selected == null) {

            JOptionPane.showMessageDialog(

                    this,

                    "Please select a reward transaction.",

                    "Selection Required",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            // Recheck access and retrieve latest records.

            List<RewardTransaction> latestTransactions =

                    controller.getAllTransactions(
                            currentUser);

            RewardTransaction transaction = null;

            for (RewardTransaction item
                    : latestTransactions) {

                if (item.getTransactionId().equals(

                        selected.getTransactionId())) {

                    transaction = item;

                    break;
                }
            }

            if (transaction == null) {

                JOptionPane.showMessageDialog(

                        this,

                        "Reward transaction was not found.",

                        "Record Not Found",

                        JOptionPane.WARNING_MESSAGE
                );

                refreshTransactions();

                return;
            }

            JPanel detailsPanel =
                    new JPanel(new GridLayout(0, 2, 12, 12));

            detailsPanel.setBorder(
                    new EmptyBorder(15, 15, 15, 15));

            addDetailRow(

                    detailsPanel,

                    "Transaction ID:",

                    transaction.getTransactionId());

            addDetailRow(

                    detailsPanel,

                    "Student ID:",

                    transaction.getStudentId());

            addDetailRow(

                    detailsPanel,

                    "Student Name:",

                    transaction.getStudentName());

            addDetailRow(

                    detailsPanel,

                    "Rental ID:",

                    transaction.getRentalId());

            addDetailRow(

                    detailsPanel,

                    "Equipment:",

                    transaction.getEquipmentName());

            addDetailRow(

                    detailsPanel,

                    "Transaction Type:",

                    transaction.getTransactionType());

            addDetailRow(

                    detailsPanel,

                    "Points:",

                    transaction.getFormattedPoints()
                            + " pts");

            addDetailRow(

                    detailsPanel,

                    "Reward Discount:",

                    transaction.getFormattedDiscount());

            addDetailRow(

                    detailsPanel,

                    "Transaction Date:",

                    transaction.getTransactionDate()
                            .format(dateFormatter));

            JLabel descriptionLabel =
                    new JLabel("Description:");

            descriptionLabel.setFont(
                    new Font("Arial", Font.BOLD, 13));

            descriptionLabel.setForeground(NAVY);

            JTextArea descriptionArea =
                    new JTextArea(
                            transaction.getDescription());

            descriptionArea.setEditable(false);

            descriptionArea.setLineWrap(true);

            descriptionArea.setWrapStyleWord(true);

            descriptionArea.setFont(
                    new Font("Arial", Font.PLAIN, 13));

            descriptionArea.setRows(3);

            detailsPanel.add(descriptionLabel);

            detailsPanel.add(
                    new JScrollPane(descriptionArea));

            JScrollPane scrollPane =
                    new JScrollPane(detailsPanel);

            scrollPane.setPreferredSize(
                    new Dimension(600, 480));

            scrollPane.getVerticalScrollBar()
                    .setUnitIncrement(16);

            JOptionPane.showMessageDialog(

                    this,

                    scrollPane,

                    "Reward Transaction Details",

                    JOptionPane.PLAIN_MESSAGE
            );

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearTransactionData();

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
    // VIEW STUDENT BALANCE
    // ==========================================

    private void viewStudentBalance() {

        RewardTransaction selected =
                getSelectedTransaction();

        String defaultStudentId =

                selected == null

                ? ""

                : selected.getStudentId();

        String studentId =

                JOptionPane.showInputDialog(

                        this,

                        "Enter Student ID:",

                        defaultStudentId);

        if (studentId == null) {

            return;
        }

        studentId = studentId.trim();

        if (studentId.isEmpty() ||
                studentId.length() > 10) {

            JOptionPane.showMessageDialog(

                    this,

                    "Please enter a valid Student ID.",

                    "Invalid Student ID",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            int balance = controller.getStudentBalance(

                    currentUser,

                    studentId);

            JPanel panel =
                    new JPanel(new GridLayout(0, 1, 5, 10));

            panel.setBorder(
                    new EmptyBorder(15, 25, 15, 25));

            JLabel studentLabel = new JLabel(

                    "Student ID: " + studentId,

                    SwingConstants.CENTER);

            studentLabel.setFont(
                    new Font("Arial", Font.BOLD, 15));

            JLabel titleLabel = new JLabel(

                    "Recorded Reward Balance",

                    SwingConstants.CENTER);

            titleLabel.setFont(
                    new Font("Arial", Font.PLAIN, 14));

            JLabel valueLabel = new JLabel(

                    balance + " POINTS",

                    SwingConstants.CENTER);

            valueLabel.setFont(
                    new Font("Arial", Font.BOLD, 30));

            valueLabel.setForeground(GREEN);

            JLabel noteLabel = new JLabel(

                    "<html><center>Zero points may indicate "
                    + "no reward records.<br>"
                    + "This lookup does not verify "
                    + "account existence.</center></html>",

                    SwingConstants.CENTER);

            noteLabel.setFont(
                    new Font("Arial", Font.PLAIN, 12));

            panel.add(studentLabel);

            panel.add(titleLabel);

            panel.add(valueLabel);

            panel.add(noteLabel);

            JOptionPane.showMessageDialog(

                    this,

                    panel,

                    "Student Reward Balance",

                    JOptionPane.PLAIN_MESSAGE
            );

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearTransactionData();

            showDatabaseError(e);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(

                    this,

                    e.getMessage(),

                    "Invalid Information",

                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // ==========================================
    // SHOW REWARD RULES
    // ==========================================

    private void showRewardRules() {

        String rules =

                "SPORTRENT REWARD POINTS RULES\n\n"

                + "1. EARNING REWARD POINTS\n\n"

                + "Early Return: +"

                + RewardController.EARLY_RETURN_POINTS

                + " points\n"

                + "Return before the due date.\n\n"

                + "On-Time Return: +"

                + RewardController.ON_TIME_RETURN_POINTS

                + " points\n"

                + "Return on the due date.\n\n"

                + "Late Return: "

                + RewardController.LATE_RETURN_POINTS

                + " points\n"

                + "Return after the due date.\n\n"

                + "2. REWARD REDEMPTION\n\n"

                + "50 points = RM 2.00 discount\n"

                + "100 points = RM 5.00 discount\n\n"

                + "3. REDEMPTION CONDITIONS\n\n"

                + "- Student must have sufficient points.\n"

                + "- Rental must belong to the student.\n"

                + "- Rental status must be Approved.\n"

                + "- Only one redemption per rental.\n"

                + "- Discount cannot exceed rental fee.\n\n"

                + "4. AUTOMATIC REWARD COLLECTION\n\n"

                + "Points are awarded when an eligible "
                + "return is confirmed by Admin.\n\n"

                + "Historical returns before reward "
                + "integration are not credited automatically.\n\n"

                + "Admin cannot manually modify "
                + "reward transactions.";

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
                new Dimension(520, 530));

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        JOptionPane.showMessageDialog(

                this,

                scrollPane,

                "Reward Points Rules",

                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // ACCESS DENIED
    // ==========================================

    private void handleAccessDenied() {

        clearTransactionData();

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

                "Unable to retrieve reward information.\n"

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