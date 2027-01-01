package sportrent.reward.controller;

import java.math.BigDecimal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import sportrent.database.DatabaseConnection;
import sportrent.reward.model.RewardTransaction;
import sportrent.calculation.controller.CalculationController;
import sportrent.calculation.model.Calculation;
import sportrent.user.model.User;

public class RewardController {

    // ==========================================
    // REWARD CONSTANTS
    // ==========================================

    public static final int EARLY_RETURN_POINTS = 20;

    public static final int ON_TIME_RETURN_POINTS = 10;

    public static final int LATE_RETURN_POINTS = 0;

    private static final BigDecimal ZERO =
            new BigDecimal("0.00");

    // ==========================================
    // ACCESS CONTROL
    // ==========================================

    private void requireAccess(

            Connection conn,
            User currentUser,
            String requiredRole,
            boolean lockAccount)

            throws SQLException {

        if (currentUser == null ||

                currentUser.getUserId() == null ||

                currentUser.getUserId().trim().isEmpty() ||

                !requiredRole.equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Unauthorized account access.");
        }

        String sql =

                "SELECT user_id FROM users "

                + "WHERE user_id = ? "

                + "AND role = ? "

                + "AND account_status = 'Active'";

        if (lockAccount) {

            sql += " FOR UPDATE";
        }

        try (PreparedStatement stmt =
                conn.prepareStatement(sql)) {

            stmt.setString(
                    1, currentUser.getUserId());

            stmt.setString(
                    2, requiredRole);

            try (ResultSet rs =
                    stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new SecurityException(
                            "Account is inactive or unauthorized.");
                }
            }
        }
    }

    // ==========================================
    // GENERATE TRANSACTION ID
    // ==========================================

    private static String generateTransactionId() {

        return "RW" + UUID.randomUUID()

                .toString()

                .replace("-", "")

                .substring(0, 16)

                .toUpperCase();
    }

    // ==========================================
    // CALCULATE EARNED POINTS
    // ==========================================

    public static int calculateEarnedPoints(

            LocalDate dueDate,
            LocalDate returnDate) {

        if (dueDate == null || returnDate == null) {

            throw new IllegalArgumentException(
                    "Due date and return date are required.");
        }

        if (returnDate.isBefore(dueDate)) {

            return EARLY_RETURN_POINTS;
        }

        if (returnDate.isEqual(dueDate)) {

            return ON_TIME_RETURN_POINTS;
        }

        return LATE_RETURN_POINTS;
    }

    // ==========================================
    // CALCULATE REWARD BALANCE
    // ==========================================

    private int calculateBalance(

            Connection conn,
            String studentId)

            throws SQLException {

        String sql =

                "SELECT COALESCE(SUM(points), 0) "

                + "AS balance "

                + "FROM reward_transactions "

                + "WHERE student_id = ?";

        try (PreparedStatement stmt =
                conn.prepareStatement(sql)) {

            stmt.setString(1, studentId);

            try (ResultSet rs =
                    stmt.executeQuery()) {

                if (rs.next()) {

                    return rs.getInt("balance");
                }
            }
        }

        return 0;
    }

    // ==========================================
    // STUDENT - GET OWN REWARD BALANCE
    // ==========================================

    public int getStudentBalance(User currentUser)
            throws SQLException {

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            requireAccess(

                    conn,
                    currentUser,
                    "Student",
                    false);

            return calculateBalance(

                    conn,

                    currentUser.getUserId());
        }
    }

    // ==========================================
    // ADMIN - GET SPECIFIC STUDENT BALANCE
    // ==========================================

    public int getStudentBalance(

            User currentUser,
            String studentId)

            throws SQLException {

        if (studentId == null ||
                studentId.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Student ID is required.");
        }

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            requireAccess(

                    conn,
                    currentUser,
                    "Admin",
                    false);

            return calculateBalance(

                    conn,

                    studentId.trim());
        }
    }

    // ==========================================
    // BASE REWARD TRANSACTION QUERY
    // ==========================================

    private String getBaseQuery() {

        return

                "SELECT "

                + "t.transaction_id, "

                + "t.student_id, "

                + "u.full_name AS student_name, "

                + "t.rental_id, "

                + "e.equipment_name, "

                + "t.transaction_type, "

                + "t.points, "

                + "t.discount_amount, "

                + "t.description, "

                + "t.transaction_date "

                + "FROM reward_transactions t "

                + "INNER JOIN users u "

                + "ON t.student_id = u.user_id "

                + "INNER JOIN rentals r "

                + "ON t.rental_id = r.rental_id "

                + "INNER JOIN equipment e "

                + "ON r.equipment_id = e.equipment_id ";
    }

    // ==========================================
    // CONVERT DATABASE RECORD TO MODEL
    // ==========================================

    private RewardTransaction readTransaction(
            ResultSet rs)

            throws SQLException {

        return new RewardTransaction(

                rs.getString("transaction_id"),

                rs.getString("student_id"),

                rs.getString("student_name"),

                rs.getString("rental_id"),

                rs.getString("equipment_name"),

                rs.getString("transaction_type"),

                rs.getInt("points"),

                rs.getBigDecimal("discount_amount"),

                rs.getString("description"),

                rs.getTimestamp("transaction_date")
                        .toLocalDateTime()
        );
    }

    // ==========================================
    // ADMIN - GET ALL REWARD TRANSACTIONS
    // ==========================================

    public List<RewardTransaction> getAllTransactions(
            User currentUser)

            throws SQLException {

        List<RewardTransaction> transactions =
                new ArrayList<>();

        String sql = getBaseQuery()

                + "ORDER BY t.transaction_date DESC, "

                + "t.transaction_id DESC";

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            requireAccess(

                    conn,
                    currentUser,
                    "Admin",
                    false);

            try (PreparedStatement stmt =
                    conn.prepareStatement(sql);

                    ResultSet rs =
                            stmt.executeQuery()) {

                while (rs.next()) {

                    transactions.add(
                            readTransaction(rs));
                }
            }
        }

        return transactions;
    }

    // ==========================================
    // STUDENT - GET OWN REWARD TRANSACTIONS
    // ==========================================

    public List<RewardTransaction> getStudentTransactions(
            User currentUser)

            throws SQLException {

        List<RewardTransaction> transactions =
                new ArrayList<>();

        String sql = getBaseQuery()

                + "WHERE t.student_id = ? "

                + "ORDER BY t.transaction_date DESC, "

                + "t.transaction_id DESC";

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            requireAccess(

                    conn,
                    currentUser,
                    "Student",
                    false);

            try (PreparedStatement stmt =
                    conn.prepareStatement(sql)) {

                stmt.setString(

                        1,

                        currentUser.getUserId());

                try (ResultSet rs =
                        stmt.executeQuery()) {

                    while (rs.next()) {

                        transactions.add(
                                readTransaction(rs));
                    }
                }
            }
        }

        return transactions;
    }

    // ==========================================
    // CHECK EXISTING REWARD TRANSACTION
    // ==========================================

    private static boolean transactionExists(

            Connection conn,
            String rentalId,
            String transactionType)

            throws SQLException {

        String sql =

                "SELECT transaction_id "

                + "FROM reward_transactions "

                + "WHERE rental_id = ? "

                + "AND transaction_type = ?";

        try (PreparedStatement stmt =
                conn.prepareStatement(sql)) {

            stmt.setString(1, rentalId);

            stmt.setString(2, transactionType);

            try (ResultSet rs =
                    stmt.executeQuery()) {

                return rs.next();
            }
        }
    }

    // ==========================================
    // INSERT REWARD TRANSACTION
    // ==========================================

    private static void insertTransaction(

            Connection conn,
            String studentId,
            String rentalId,
            String transactionType,
            int points,
            BigDecimal discountAmount,
            String description)

            throws SQLException {

        String sql =

                "INSERT INTO reward_transactions "

                + "(transaction_id, student_id, "

                + "rental_id, transaction_type, "

                + "points, discount_amount, description) "

                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt =
                conn.prepareStatement(sql)) {

            stmt.setString(

                    1,

                    generateTransactionId());

            stmt.setString(2, studentId);

            stmt.setString(3, rentalId);

            stmt.setString(4, transactionType);

            stmt.setInt(5, points);

            stmt.setBigDecimal(6, discountAmount);

            stmt.setString(7, description);

            if (stmt.executeUpdate() != 1) {

                throw new SQLException(
                        "Unable to save reward transaction.");
            }
        }
    }

    // ==========================================
    // AUTOMATIC REWARD AFTER CONFIRM RETURN
    // ==========================================
    //
    // This method uses the existing rental
    // database transaction.
    //
    // RentalController must call this method
    // after saving the return record and
    // updating the rental status to Returned.
    //
    // Commit and rollback are handled by
    // RentalController.
    // ==========================================

    public static int awardReturnPoints(

            Connection conn,
            User currentUser,
            String rentalId)

            throws SQLException {

        if (conn == null || conn.getAutoCommit()) {

            throw new IllegalStateException(
                    "An active database transaction is required.");
        }

        if (rentalId == null ||
                rentalId.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Rental ID is required.");
        }

        RewardController controller =
                new RewardController();

        controller.requireAccess(

                conn,
                currentUser,
                "Admin",
                false);

        String studentId;

        LocalDate dueDate;

        LocalDate returnDate;

        String sql =

                "SELECT r.student_id, r.due_date, "

                + "rt.return_date "

                + "FROM rentals r "

                + "INNER JOIN returns rt "

                + "ON r.rental_id = rt.rental_id "

                + "WHERE r.rental_id = ? "

                + "AND r.status = 'Returned' "

                + "FOR UPDATE";

        try (PreparedStatement stmt =
                conn.prepareStatement(sql)) {

            stmt.setString(1, rentalId);

            try (ResultSet rs =
                    stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new SQLException(
                            "A confirmed return record is required.");
                }

                studentId =
                        rs.getString("student_id");

                dueDate =
                        rs.getDate("due_date")
                                .toLocalDate();

                returnDate =
                        rs.getDate("return_date")
                                .toLocalDate();
            }
        }

        // ======================================
        // PREVENT DUPLICATE EARNED POINTS
        // ======================================

        if (transactionExists(

                conn,
                rentalId,
                "Earned")) {

            return 0;
        }

        int earnedPoints = calculateEarnedPoints(

                dueDate,
                returnDate);

        // Late returns do not receive points.

        if (earnedPoints == 0) {

            return 0;
        }

        String description;

        if (earnedPoints == EARLY_RETURN_POINTS) {

            description =
                    "Reward points for early equipment return.";

        } else {

            description =
                    "Reward points for on-time equipment return.";
        }

        insertTransaction(

                conn,

                studentId,

                rentalId,

                "Earned",

                earnedPoints,

                ZERO,

                description
        );

        return earnedPoints;
    }

    // ==========================================
    // STUDENT - GET ELIGIBLE RENTALS
    // ==========================================

    public List<Calculation> getEligibleRentals(
            User currentUser)

            throws SQLException {

        CalculationController calculationController =
                new CalculationController();

        List<Calculation> allRentals =

                calculationController
                        .getStudentCalculations(currentUser);

        List<Calculation> eligibleRentals =
                new ArrayList<>();

        for (Calculation calculation : allRentals) {

            if ("Approved".equals(
                    calculation.getStatus()) &&

                    calculation.getRewardDiscount()
                            .signum() == 0 &&

                    calculation.getRentalFee()
                            .compareTo(
                                    new BigDecimal("2.00")) >= 0) {

                eligibleRentals.add(calculation);
            }
        }

        return eligibleRentals;
    }

    // ==========================================
    // STUDENT - REDEEM REWARD POINTS
    // ==========================================

    public boolean redeemPoints(

            User currentUser,
            String rentalId,
            int pointsToRedeem)

            throws SQLException {

        if (rentalId == null ||

                rentalId.trim().isEmpty() ||

                rentalId.length() > 20) {

            throw new IllegalArgumentException(
                    "Invalid rental ID.");
        }

        if (pointsToRedeem != 50 &&
                pointsToRedeem != 100) {

            throw new IllegalArgumentException(
                    "Only 50 or 100 points can be redeemed.");
        }

        BigDecimal discount =

                CalculationController
                        .calculateRewardDiscount(
                                pointsToRedeem);

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Lock the student account to
                // serialize simultaneous redemptions.

                requireAccess(

                        conn,
                        currentUser,
                        "Student",
                        true);

                String studentId =
                        currentUser.getUserId();

                BigDecimal rentalFee;

                BigDecimal existingDiscount;

                // ==================================
                // VALIDATE RENTAL OWNERSHIP
                // ==================================

                String rentalSql =

                        "SELECT rental_fee, reward_discount "

                        + "FROM rentals "

                        + "WHERE rental_id = ? "

                        + "AND student_id = ? "

                        + "AND status = 'Approved' "

                        + "FOR UPDATE";

                try (PreparedStatement stmt =
                        conn.prepareStatement(rentalSql)) {

                    stmt.setString(1, rentalId);

                    stmt.setString(2, studentId);

                    try (ResultSet rs =
                            stmt.executeQuery()) {

                        if (!rs.next()) {

                            throw new IllegalArgumentException(

                                    "Only your own Approved "

                                    + "rentals are eligible "

                                    + "for reward redemption.");
                        }

                        rentalFee =

                                rs.getBigDecimal(
                                        "rental_fee");

                        existingDiscount =

                                rs.getBigDecimal(
                                        "reward_discount");
                    }
                }

                // ==================================
                // PREVENT MULTIPLE REDEMPTIONS
                // ==================================

                if (existingDiscount.signum() != 0 ||

                        transactionExists(

                                conn,
                                rentalId,
                                "Redeemed")) {

                    throw new IllegalArgumentException(

                            "Reward points have already "

                            + "been redeemed for this rental.");
                }

                // ==================================
                // VALIDATE DISCOUNT AMOUNT
                // ==================================

                if (discount.compareTo(rentalFee) > 0) {

                    throw new IllegalArgumentException(

                            "Reward discount cannot "

                            + "exceed the rental fee.");
                }

                // ==================================
                // VALIDATE AVAILABLE BALANCE
                // ==================================

                int currentBalance =

                        calculateBalance(
                                conn, studentId);

                if (currentBalance < pointsToRedeem) {

                    throw new IllegalArgumentException(

                            "Insufficient reward points. "

                            + "Available balance: "

                            + currentBalance + " points.");
                }

                // ==================================
                // UPDATE RENTAL DISCOUNT
                // ==================================

                String updateSql =

                        "UPDATE rentals "

                        + "SET reward_discount = ? "

                        + "WHERE rental_id = ? "

                        + "AND student_id = ? "

                        + "AND status = 'Approved' "

                        + "AND reward_discount = 0.00";

                try (PreparedStatement stmt =
                        conn.prepareStatement(updateSql)) {

                    stmt.setBigDecimal(1, discount);

                    stmt.setString(2, rentalId);

                    stmt.setString(3, studentId);

                    if (stmt.executeUpdate() != 1) {

                        throw new SQLException(

                                "Unable to apply "

                                + "reward discount.");
                    }
                }

                // ==================================
                // SAVE REDEMPTION TRANSACTION
                // ==================================

                String description =

                        "Redeemed "

                        + pointsToRedeem

                        + " points for RM "

                        + discount.toPlainString()

                        + " rental discount.";

                insertTransaction(

                        conn,

                        studentId,

                        rentalId,

                        "Redeemed",

                        -pointsToRedeem,

                        discount,

                        description
                );

                // ==================================
                // COMMIT BOTH DATABASE CHANGES
                // ==================================

                conn.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                try {

                    conn.rollback();

                } catch (SQLException rollbackError) {

                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }
}