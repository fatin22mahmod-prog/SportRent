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

import sportrent.calculation.controller.CalculationController;
import sportrent.calculation.model.Calculation;

import sportrent.user.model.User;
import sportrent.user.view.StudentDashboard;
import sportrent.user.view.LoginView;

public class StudentRewardView extends JFrame {

    // ==========================================
    // CURRENT STUDENT SESSION
    // ==========================================

    private final User currentUser;

    private final RewardController controller =
            new RewardController();

    private List<RewardTransaction> transactionList =
            new ArrayList<>();

    private List<Calculation> eligibleRentals =
            new ArrayList<>();

    private int currentBalance = 0;

    private boolean dataLoaded = false;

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

    private final Color RED =
            new Color(200, 65, 65);

    // ==========================================
    // GUI COMPONENTS
    // ==========================================

    private JLabel balanceLabel;
    private JLabel earnedLabel;
    private JLabel redeemedLabel;
    private JLabel discountLabel;

    private JLabel redemptionStatusLabel;
    private JLabel previewLabel;

    private JComboBox<String> rentalBox;
    private JComboBox<String> rewardBox;

    private JButton redeemButton;
    private JButton detailsButton;

    private JTable transactionTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;

    private JComboBox<String> typeBox;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm:ss");

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public StudentRewardView(User currentUser) {

        if (currentUser == null ||

                !"Student".equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Student access is required.");
        }

        this.currentUser = currentUser;

        setTitle("SportRent - My Reward Points");

        setSize(1250, 820);

        setMinimumSize(new Dimension(1000, 700));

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

            loadRewardData();

        } catch (SecurityException e) {

            dispose();

            throw e;

        } catch (SQLException e) {

            dispose();

            throw new IllegalStateException(
                    "Unable to load reward information.", e);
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

        JPanel topPanel =
                new JPanel(new BorderLayout(0, 15));

        topPanel.setOpaque(false);

        topPanel.add(
                createSummarySection(),
                BorderLayout.NORTH);

        topPanel.add(
                createRedemptionPanel(),
                BorderLayout.CENTER);

        contentPanel.add(
                topPanel,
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
                "SPORTRENT | MY REWARD POINTS");

        title.setFont(
                new Font("Arial", Font.BOLD, 25));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(

                "Earn Points, Redeem Rewards "
                + "and Enjoy Rental Discounts");

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 13));

        subtitle.setForeground(
                new Color(210, 220, 235));

        titlePanel.add(title);

        titlePanel.add(subtitle);

        JLabel studentLabel = new JLabel(

                "STUDENT ID: "
                + currentUser.getUserId());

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
    // SUMMARY CARDS
    // ==========================================

    private JPanel createSummarySection() {

        JPanel cards =
                new JPanel(new GridLayout(1, 4, 15, 15));

        cards.setOpaque(false);

        balanceLabel = createValueLabel(BLUE);

        earnedLabel = createValueLabel(GREEN);

        redeemedLabel = createValueLabel(ORANGE);

        discountLabel = createValueLabel(PURPLE);

        cards.add(createCard(

                "Available Reward Points",

                balanceLabel,

                BLUE));

        cards.add(createCard(

                "Total Earned Points",

                earnedLabel,

                GREEN));

        cards.add(createCard(

                "Total Redeemed Points",

                redeemedLabel,

                ORANGE));

        cards.add(createCard(

                "Total Discounts Received",

                discountLabel,

                PURPLE));

        return cards;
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
    // REDEMPTION PANEL
    // ==========================================

    private JPanel createRedemptionPanel() {

        JPanel panel =
                new JPanel(new BorderLayout(10, 12));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                new EmptyBorder(15, 18, 15, 18));

        JLabel title = new JLabel(
                "REDEEM YOUR REWARD POINTS");

        title.setFont(
                new Font("Arial", Font.BOLD, 17));

        title.setForeground(NAVY);

        panel.add(
                title,
                BorderLayout.NORTH);

        JPanel formPanel =
                new JPanel(new GridLayout(2, 1, 0, 10));

        formPanel.setOpaque(false);

        JPanel fieldsPanel =
                new JPanel(new GridLayout(1, 3, 15, 0));

        fieldsPanel.setOpaque(false);

        rentalBox = new JComboBox<>();

        rentalBox.setFont(
                new Font("Arial", Font.PLAIN, 13));

        rentalBox.setPreferredSize(
                new Dimension(350, 35));

        rewardBox = new JComboBox<>(new String[] {

                "50 Points - RM 2.00 Discount",

                "100 Points - RM 5.00 Discount"
        });

        rewardBox.setFont(
                new Font("Arial", Font.PLAIN, 13));

        rewardBox.setPreferredSize(
                new Dimension(250, 35));

        fieldsPanel.add(

                createFormField(

                        "Select Approved Rental",

                        rentalBox));

        fieldsPanel.add(

                createFormField(

                        "Select Reward",

                        rewardBox));

        redeemButton = createButton(

                "Redeem Points",

                GREEN);

        redeemButton.setEnabled(false);

        redeemButton.addActionListener(

                e -> redeemReward());

        JPanel buttonPanel =
                new JPanel(new BorderLayout(0, 5));

        buttonPanel.setOpaque(false);

        JLabel buttonLabel =
                new JLabel("Confirm Redemption");

        buttonLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        buttonLabel.setForeground(NAVY);

        buttonPanel.add(
                buttonLabel,
                BorderLayout.NORTH);

        buttonPanel.add(
                redeemButton,
                BorderLayout.CENTER);

        fieldsPanel.add(buttonPanel);

        formPanel.add(fieldsPanel);

        JPanel informationPanel =
                new JPanel(new GridLayout(2, 1, 0, 5));

        informationPanel.setOpaque(false);

        previewLabel = new JLabel(
                "Select a rental to preview your discount.");

        previewLabel.setFont(
                new Font("Arial", Font.BOLD, 13));

        previewLabel.setForeground(BLUE);

        redemptionStatusLabel = new JLabel(
                "Loading reward information...");

        redemptionStatusLabel.setFont(
                new Font("Arial", Font.PLAIN, 12));

        redemptionStatusLabel.setForeground(
                Color.DARK_GRAY);

        informationPanel.add(previewLabel);

        informationPanel.add(redemptionStatusLabel);

        formPanel.add(informationPanel);

        panel.add(
                formPanel,
                BorderLayout.CENTER);

        rentalBox.addActionListener(

                e -> updateRedemptionPreview());

        rewardBox.addActionListener(

                e -> updateRedemptionPreview());

        return panel;
    }

    private JPanel createFormField(

            String title,
            JComponent component) {

        JPanel panel =
                new JPanel(new BorderLayout(0, 5));

        panel.setOpaque(false);

        JLabel label = new JLabel(title);

        label.setFont(
                new Font("Arial", Font.BOLD, 13));

        label.setForeground(NAVY);

        panel.add(
                label,
                BorderLayout.NORTH);

        panel.add(
                component,
                BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // TRANSACTION HISTORY TABLE
    // ==========================================

    private JPanel createTransactionPanel() {

        JPanel panel =
                new JPanel(new BorderLayout(10, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        JPanel topPanel =
                new JPanel(new BorderLayout(0, 10));

        topPanel.setOpaque(false);

        JLabel title =
                new JLabel("MY REWARD TRANSACTION HISTORY");

        title.setFont(
                new Font("Arial", Font.BOLD, 16));

        title.setForeground(NAVY);

        topPanel.add(
                title,
                BorderLayout.NORTH);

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

        topPanel.add(
                filterPanel,
                BorderLayout.CENTER);

        panel.add(
                topPanel,
                BorderLayout.NORTH);

        String[] columns = {

                "Transaction ID",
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

                if (column == 4) {

                    return Integer.class;
                }

                if (column == 5) {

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

                190, 150, 180, 100,

                80, 120, 350, 180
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

                            3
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

                "Transaction Details",

                BLUE);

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

        rulesButton.addActionListener(

                e -> showRewardRules());

        refreshButton.addActionListener(

                e -> refreshRewardData());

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
    // LOAD STUDENT REWARD DATA
    // ==========================================

    private void loadRewardData()
            throws SQLException {

        dataLoaded = false;

        List<RewardTransaction> loadedTransactions =

                controller.getStudentTransactions(
                        currentUser);

        List<Calculation> loadedRentals =

                controller.getEligibleRentals(
                        currentUser);

        transactionList = loadedTransactions;

        eligibleRentals = loadedRentals;

        tableModel.setRowCount(0);

        int totalEarned = 0;

        int totalRedeemed = 0;

        BigDecimal totalDiscount =
                new BigDecimal("0.00");

        for (RewardTransaction transaction
                : transactionList) {

            tableModel.addRow(new Object[] {

                    transaction.getTransactionId(),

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

        currentBalance =
                totalEarned - totalRedeemed;

        balanceLabel.setText(

                currentBalance + " pts");

        earnedLabel.setText(

                totalEarned + " pts");

        redeemedLabel.setText(

                totalRedeemed + " pts");

        discountLabel.setText(

                formatMoney(totalDiscount));

        rentalBox.removeAllItems();

        if (eligibleRentals.isEmpty()) {

            rentalBox.addItem(
                    "No eligible approved rentals");

        } else {

            for (Calculation calculation
                    : eligibleRentals) {

                rentalBox.addItem(

                        calculation.getRentalId()

                        + " | "

                        + calculation.getEquipmentName()

                        + " | "

                        + formatMoney(
                                calculation.getRentalFee())
                );
            }
        }

        dataLoaded = true;

        filterTransactions();

        updateRedemptionPreview();

        updateButtonStates();
    }

    // ==========================================
    // GET SELECTED RENTAL
    // ==========================================

    private Calculation getSelectedRental() {

        int index = rentalBox.getSelectedIndex();

        if (index < 0 ||
                index >= eligibleRentals.size()) {

            return null;
        }

        return eligibleRentals.get(index);
    }

    // ==========================================
    // GET SELECTED REWARD POINTS
    // ==========================================

    private int getSelectedRewardPoints() {

        return rewardBox.getSelectedIndex() == 1

                ? 100

                : 50;
    }

    // ==========================================
    // REDEMPTION PREVIEW
    // ==========================================

    private void updateRedemptionPreview() {

        if (redeemButton == null ||
                previewLabel == null ||
                redemptionStatusLabel == null) {

            return;
        }

        redeemButton.setEnabled(false);

        if (!dataLoaded) {

            previewLabel.setText(
                    "Reward information is unavailable.");

            redemptionStatusLabel.setText(
                    "Please refresh your reward information.");

            redemptionStatusLabel.setForeground(RED);

            return;
        }

        Calculation selected =
                getSelectedRental();

        if (selected == null) {

            previewLabel.setText(
                    "No eligible rental available.");

            redemptionStatusLabel.setText(

                    "You need an Approved rental "
                    + "without an existing reward discount.");

            redemptionStatusLabel.setForeground(
                    Color.DARK_GRAY);

            return;
        }

        int pointsToRedeem =
                getSelectedRewardPoints();

        BigDecimal discount =

                CalculationController
                        .calculateRewardDiscount(
                                pointsToRedeem);

        if (discount.compareTo(
                selected.getRentalFee()) > 0) {

            previewLabel.setText(

                    "Selected discount: "
                    + formatMoney(discount));

            redemptionStatusLabel.setText(

                    "Discount cannot exceed "
                    + "the rental fee.");

            redemptionStatusLabel.setForeground(RED);

            return;
        }

        BigDecimal estimatedPayable =

                CalculationController
                        .calculateTotalPayable(

                                selected.getRentalFee(),

                                selected.getLateFee(),

                                discount);

        previewLabel.setText(

                "Rental: "

                + formatMoney(
                        selected.getRentalFee())

                + "  |  Late Fee: "

                + formatMoney(
                        selected.getLateFee())

                + "  |  Discount: -"

                + formatMoney(discount)

                + "  |  Estimated Payable: "

                + formatMoney(estimatedPayable));

        if (currentBalance < pointsToRedeem) {

            int requiredPoints =
                    pointsToRedeem - currentBalance;

            redemptionStatusLabel.setText(

                    "Insufficient points. Earn "

                    + requiredPoints

                    + " more points to redeem this reward.");

            redemptionStatusLabel.setForeground(RED);

            return;
        }

        redemptionStatusLabel.setText(

                "Eligible for redemption. Remaining balance: "

                + (currentBalance - pointsToRedeem)

                + " points.");

        redemptionStatusLabel.setForeground(GREEN);

        redeemButton.setEnabled(true);
    }

    // ==========================================
    // REDEEM REWARD POINTS
    // ==========================================

    private void redeemReward() {

        if (!dataLoaded) {

            return;
        }

        Calculation selected =
                getSelectedRental();

        if (selected == null) {

            JOptionPane.showMessageDialog(

                    this,

                    "Please select an eligible rental.",

                    "Selection Required",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int pointsToRedeem =
                getSelectedRewardPoints();

        BigDecimal discount =

                CalculationController
                        .calculateRewardDiscount(
                                pointsToRedeem);

        if (currentBalance < pointsToRedeem) {

            JOptionPane.showMessageDialog(

                    this,

                    "Insufficient reward points.",

                    "Redemption Failed",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (discount.compareTo(
                selected.getRentalFee()) > 0) {

            JOptionPane.showMessageDialog(

                    this,

                    "Discount cannot exceed the rental fee.",

                    "Invalid Reward",

                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        BigDecimal estimatedPayable =

                CalculationController
                        .calculateTotalPayable(

                                selected.getRentalFee(),

                                selected.getLateFee(),

                                discount);

        String confirmation =

                "Confirm Reward Redemption?\n\n"

                + "Rental ID: "

                + selected.getRentalId()

                + "\nEquipment: "

                + selected.getEquipmentName()

                + "\n\nAvailable Points: "

                + currentBalance

                + "\nPoints to Redeem: "

                + pointsToRedeem

                + "\nEstimated Remaining Points: "

                + (currentBalance - pointsToRedeem)

                + "\n\nRental Fee: "

                + formatMoney(
                        selected.getRentalFee())

                + "\nEstimated Late Fee: "

                + formatMoney(
                        selected.getLateFee())

                + "\nReward Discount: -"

                + formatMoney(discount)

                + "\nEstimated Total Payable: "

                + formatMoney(estimatedPayable)

                + "\n\nOnly one redemption is allowed "

                + "per rental.\n"

                + "Final charges may change before return.";

        int choice = JOptionPane.showConfirmDialog(

                this,

                confirmation,

                "Confirm Redemption",

                JOptionPane.YES_NO_OPTION,

                JOptionPane.QUESTION_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        redeemButton.setEnabled(false);

        try {

            boolean success = controller.redeemPoints(

                    currentUser,

                    selected.getRentalId(),

                    pointsToRedeem);

            if (success) {

                JOptionPane.showMessageDialog(

                        this,

                        "Reward redemption successful!\n\n"

                        + "Points Redeemed: "

                        + pointsToRedeem

                        + "\nDiscount Applied: "

                        + formatMoney(discount)

                        + "\n\nYou can view your updated "

                        + "charges in Rental Fees.",

                        "Redemption Successful",

                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(

                        this,

                        "Unable to redeem reward points.",

                        "Redemption Failed",

                        JOptionPane.WARNING_MESSAGE
                );
            }

            refreshRewardData();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(

                    this,

                    e.getMessage(),

                    "Redemption Not Allowed",

                    JOptionPane.WARNING_MESSAGE
            );

            refreshRewardData();

        } catch (SQLException e) {

            clearRewardData();

            e.printStackTrace();

            JOptionPane.showMessageDialog(

                    this,

                    "Unable to confirm the redemption result.\n"

                    + "Refresh and check your transaction "

                    + "history before trying again.",

                    "Database Error",

                    JOptionPane.ERROR_MESSAGE
            );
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

        if (detailsButton == null) {

            return;
        }

        detailsButton.setEnabled(

                dataLoaded &&

                getSelectedTransaction() != null);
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

            List<RewardTransaction> latestTransactions =

                    controller.getStudentTransactions(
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

                refreshRewardData();

                return;
            }

            JPanel panel =
                    new JPanel(new GridLayout(0, 2, 12, 12));

            panel.setBorder(
                    new EmptyBorder(15, 15, 15, 15));

            addDetailRow(

                    panel,

                    "Transaction ID:",

                    transaction.getTransactionId());

            addDetailRow(

                    panel,

                    "Student ID:",

                    transaction.getStudentId());

            addDetailRow(

                    panel,

                    "Rental ID:",

                    transaction.getRentalId());

            addDetailRow(

                    panel,

                    "Equipment:",

                    transaction.getEquipmentName());

            addDetailRow(

                    panel,

                    "Transaction Type:",

                    transaction.getTransactionType());

            addDetailRow(

                    panel,

                    "Points:",

                    transaction.getFormattedPoints()

                    + " pts");

            addDetailRow(

                    panel,

                    "Reward Discount:",

                    transaction.getFormattedDiscount());

            addDetailRow(

                    panel,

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

            descriptionArea.setRows(3);

            descriptionArea.setFont(
                    new Font("Arial", Font.PLAIN, 13));

            panel.add(descriptionLabel);

            panel.add(
                    new JScrollPane(descriptionArea));

            JScrollPane scrollPane =
                    new JScrollPane(panel);

            scrollPane.setPreferredSize(
                    new Dimension(580, 420));

            scrollPane.getVerticalScrollBar()
                    .setUnitIncrement(16);

            JOptionPane.showMessageDialog(

                    this,

                    scrollPane,

                    "My Reward Transaction Details",

                    JOptionPane.PLAIN_MESSAGE
            );

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearRewardData();

            showDatabaseError(e);
        }
    }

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
    // SHOW REWARD RULES
    // ==========================================

    private void showRewardRules() {

        String rules =

                "SPORTRENT REWARD POINTS GUIDE\n\n"

                + "1. HOW TO EARN POINTS\n\n"

                + "Early Return: +"

                + RewardController.EARLY_RETURN_POINTS

                + " points\n"

                + "Return equipment before the due date.\n\n"

                + "On-Time Return: +"

                + RewardController.ON_TIME_RETURN_POINTS

                + " points\n"

                + "Return equipment on the due date.\n\n"

                + "Late Return: "

                + RewardController.LATE_RETURN_POINTS

                + " points\n"

                + "Return equipment after the due date.\n\n"

                + "2. REDEEM YOUR POINTS\n\n"

                + "50 points = RM 2.00 discount\n"

                + "100 points = RM 5.00 discount\n\n"

                + "3. REDEMPTION CONDITIONS\n\n"

                + "- You must have sufficient reward points.\n"

                + "- Select your own Approved rental.\n"

                + "- Only one redemption per rental.\n"

                + "- Discount cannot exceed rental fee.\n"

                + "- Redeem before the rental is returned.\n\n"

                + "4. IMPORTANT INFORMATION\n\n"

                + "Reward points are awarded after Admin "

                + "confirms an eligible equipment return.\n\n"

                + "Returns completed before reward integration "

                + "are not credited automatically.\n\n"

                + "Redeemed discounts are reflected in "

                + "the Rental Fees module.";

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
                new Dimension(500, 530));

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        JOptionPane.showMessageDialog(

                this,

                scrollPane,

                "Reward Points Guide",

                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // CLEAR REWARD DATA
    // ==========================================

    private void clearRewardData() {

        dataLoaded = false;

        currentBalance = 0;

        transactionList = new ArrayList<>();

        eligibleRentals = new ArrayList<>();

        tableModel.setRowCount(0);

        rentalBox.removeAllItems();

        rentalBox.addItem(
                "Reward information unavailable");

        balanceLabel.setText("--");

        earnedLabel.setText("--");

        redeemedLabel.setText("--");

        discountLabel.setText("--");

        updateRedemptionPreview();

        updateButtonStates();
    }

    // ==========================================
    // REFRESH REWARD DATA
    // ==========================================

    private void refreshRewardData() {

        try {

            loadRewardData();

        } catch (SecurityException e) {

            handleAccessDenied();

        } catch (SQLException e) {

            clearRewardData();

            showDatabaseError(e);
        }
    }

    // ==========================================
    // ACCESS DENIED
    // ==========================================

    private void handleAccessDenied() {

        clearRewardData();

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

                "Unable to retrieve your reward information.\n"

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