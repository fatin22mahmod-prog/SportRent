package sportrent.calculation.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import java.util.ArrayList;
import java.util.List;

import sportrent.database.DatabaseConnection;
import sportrent.calculation.model.Calculation;
import sportrent.user.model.User;

public class CalculationController {

    // ==========================================
    // CALCULATION CONSTANTS
    // ==========================================

    public static final BigDecimal LATE_PENALTY_RATE =
            new BigDecimal("2.00");

    private static final BigDecimal ZERO =
            new BigDecimal("0.00");

    private static final BigDecimal MAX_DATABASE_AMOUNT =
            new BigDecimal("99999999.99");

    // ==========================================
    // ACCESS CONTROL
    // ==========================================

    private void requireAccess(

            Connection conn,
            User currentUser,
            String requiredRole)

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
    // NORMALIZE MONEY
    // ==========================================

    private static BigDecimal normalizeMoney(
            BigDecimal amount) {

        if (amount == null ||
                amount.signum() < 0) {

            throw new IllegalArgumentException(
                    "Amount must not be negative or null.");
        }

        return amount.setScale(
                2, RoundingMode.HALF_UP);
    }

    // ==========================================
    // VALIDATE DATABASE AMOUNT
    // ==========================================

    private static BigDecimal validateDatabaseAmount(
            BigDecimal amount) {

        BigDecimal normalized =
                normalizeMoney(amount);

        if (normalized.compareTo(
                MAX_DATABASE_AMOUNT) > 0) {

            throw new IllegalArgumentException(
                    "Amount exceeds the supported limit.");
        }

        return normalized;
    }

    // ==========================================
    // CALCULATE RENTAL FEE
    // ==========================================

    public static BigDecimal calculateRentalFee(

            BigDecimal rentalRate,
            int duration) {

        if (rentalRate == null ||
                rentalRate.signum() <= 0) {

            throw new IllegalArgumentException(
                    "Rental rate must be greater than zero.");
        }

        if (duration < 1 || duration > 365) {

            throw new IllegalArgumentException(
                    "Rental duration must be between 1 and 365 days.");
        }

        BigDecimal rentalFee = rentalRate.multiply(
                BigDecimal.valueOf(duration));

        return validateDatabaseAmount(rentalFee);
    }

    // ==========================================
    // CALCULATE OVERDUE DAYS
    // ==========================================

    public static int calculateOverdueDays(

            LocalDate dueDate,
            LocalDate actualDate) {

        if (dueDate == null || actualDate == null) {

            throw new IllegalArgumentException(
                    "Due date and actual date are required.");
        }

        long days = ChronoUnit.DAYS.between(
                dueDate, actualDate);

        return Math.toIntExact(
                Math.max(0L, days));
    }

    // ==========================================
    // CALCULATE LATE PENALTY
    // ==========================================

    public static BigDecimal calculateLateFee(
            int overdueDays) {

        if (overdueDays < 0) {

            throw new IllegalArgumentException(
                    "Overdue days cannot be negative.");
        }

        BigDecimal lateFee =

                LATE_PENALTY_RATE.multiply(

                        BigDecimal.valueOf(overdueDays));

        return validateDatabaseAmount(lateFee);
    }

    // ==========================================
    // CALCULATE REWARD DISCOUNT
    // ==========================================

    public static BigDecimal calculateRewardDiscount(
            int redeemedPoints) {

        switch (redeemedPoints) {

            case 0:

                return ZERO;

            case 50:

                return new BigDecimal("2.00");

            case 100:

                return new BigDecimal("5.00");

            default:

                throw new IllegalArgumentException(
                        "Only 50 or 100 points can be redeemed.");
        }
    }

    // ==========================================
    // CALCULATE SUBTOTAL
    // ==========================================

    public static BigDecimal calculateSubtotal(

            BigDecimal rentalFee,
            BigDecimal lateFee) {

        return normalizeMoney(rentalFee)

                .add(normalizeMoney(lateFee))

                .setScale(2, RoundingMode.HALF_UP);
    }

    // ==========================================
    // CALCULATE TOTAL PAYABLE
    // ==========================================

    public static BigDecimal calculateTotalPayable(

            BigDecimal rentalFee,
            BigDecimal lateFee,
            BigDecimal rewardDiscount) {

        BigDecimal fee =
                normalizeMoney(rentalFee);

        BigDecimal discount =
                normalizeMoney(rewardDiscount);

        if (discount.compareTo(fee) > 0) {

            throw new IllegalArgumentException(
                    "Reward discount cannot exceed the rental fee.");
        }

        return calculateSubtotal(fee, lateFee)

                .subtract(discount)

                .max(ZERO)

                .setScale(2, RoundingMode.HALF_UP);
    }

    // ==========================================
    // BASE CALCULATION QUERY
    // ==========================================

    private String getBaseQuery() {

        return

                "SELECT "

                + "r.rental_id, "

                + "r.student_id, "

                + "u.full_name AS student_name, "

                + "e.equipment_name, "

                + "r.duration, "

                + "r.rental_date, "

                + "r.due_date, "

                + "r.rental_fee, "

                + "r.reward_discount, "

                + "r.status, "

                + "rt.return_date, "

                + "rt.overdue_days, "

                + "rt.late_fee "

                + "FROM rentals r "

                + "INNER JOIN users u "

                + "ON r.student_id = u.user_id "

                + "INNER JOIN equipment e "

                + "ON r.equipment_id = e.equipment_id "

                + "LEFT JOIN returns rt "

                + "ON r.rental_id = rt.rental_id ";
    }

    // ==========================================
    // CONVERT DATABASE RECORD TO MODEL
    // ==========================================

    private Calculation readCalculation(

            ResultSet rs,
            LocalDate today)

            throws SQLException {

        String rentalId =
                rs.getString("rental_id");

        String studentId =
                rs.getString("student_id");

        String studentName =
                rs.getString("student_name");

        String equipmentName =
                rs.getString("equipment_name");

        int duration =
                rs.getInt("duration");

        LocalDate rentalDate =
                rs.getDate("rental_date").toLocalDate();

        LocalDate dueDate =
                rs.getDate("due_date").toLocalDate();

        Date databaseReturnDate =
                rs.getDate("return_date");

        LocalDate returnDate =

                databaseReturnDate == null

                ? null

                : databaseReturnDate.toLocalDate();

        BigDecimal rentalFee =
                rs.getBigDecimal("rental_fee");

        BigDecimal rewardDiscount =
                rs.getBigDecimal("reward_discount");

        String status =
                rs.getString("status");

        int overdueDays = 0;

        BigDecimal lateFee = ZERO;

        // ======================================
        // RETURNED RENTAL
        // Use saved final return information.
        // ======================================

        if ("Returned".equals(status)) {

            if (returnDate == null) {

                throw new SQLException(
                        "Missing return record for rental "
                        + rentalId);
            }

            overdueDays =
                    rs.getInt("overdue_days");

            lateFee =
                    rs.getBigDecimal("late_fee");

        // ======================================
        // APPROVED RENTAL
        // Calculate current estimated penalty.
        // ======================================

        } else if ("Approved".equals(status)) {

            overdueDays = calculateOverdueDays(

                    dueDate,

                    today);

            lateFee =
                    calculateLateFee(overdueDays);

        // ======================================
        // REJECTED RENTAL
        // No charges are payable.
        // ======================================

        } else if ("Rejected".equals(status)) {

            rentalFee = ZERO;

            rewardDiscount = ZERO;
        }

        // ======================================
        // CREATE CALCULATION MODEL
        // ======================================

        return new Calculation(

                rentalId,

                studentId,

                studentName,

                equipmentName,

                duration,

                rentalDate,

                dueDate,

                returnDate,

                rentalFee,

                overdueDays,

                lateFee,

                rewardDiscount,

                status
        );
    }

    // ==========================================
    // ADMIN - GET ALL CALCULATIONS
    // ==========================================

    public List<Calculation> getAllCalculations(
            User currentUser)

            throws SQLException {

        List<Calculation> calculations =
                new ArrayList<>();

        String sql = getBaseQuery()

                + "ORDER BY r.rental_date DESC, "

                + "r.rental_id DESC";

        LocalDate today = LocalDate.now();

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            requireAccess(
                    conn, currentUser, "Admin");

            try (PreparedStatement stmt =
                    conn.prepareStatement(sql);

                    ResultSet rs =
                            stmt.executeQuery()) {

                while (rs.next()) {

                    calculations.add(
                            readCalculation(rs, today));
                }
            }
        }

        return calculations;
    }

    // ==========================================
    // STUDENT - GET OWN CALCULATIONS
    // ==========================================

    public List<Calculation> getStudentCalculations(
            User currentUser)

            throws SQLException {

        List<Calculation> calculations =
                new ArrayList<>();

        String sql = getBaseQuery()

                + "WHERE r.student_id = ? "

                + "ORDER BY r.rental_date DESC, "

                + "r.rental_id DESC";

        LocalDate today = LocalDate.now();

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            requireAccess(
                    conn, currentUser, "Student");

            try (PreparedStatement stmt =
                    conn.prepareStatement(sql)) {

                stmt.setString(
                        1, currentUser.getUserId());

                try (ResultSet rs =
                        stmt.executeQuery()) {

                    while (rs.next()) {

                        calculations.add(
                                readCalculation(rs, today));
                    }
                }
            }
        }

        return calculations;
    }

    // ==========================================
    // GET SPECIFIC RENTAL CALCULATION
    // ==========================================

    public Calculation getCalculationByRentalId(

            User currentUser,
            String rentalId)

            throws SQLException {

        if (currentUser == null) {

            throw new SecurityException(
                    "Login is required.");
        }

        if (rentalId == null ||
                rentalId.trim().isEmpty() ||
                rentalId.length() > 20) {

            throw new IllegalArgumentException(
                    "Invalid rental ID.");
        }

        String role =
                currentUser.getRole();

        if (!"Admin".equals(role) &&
                !"Student".equals(role)) {

            throw new SecurityException(
                    "Unauthorized account access.");
        }

        boolean isStudent =
                "Student".equals(role);

        String sql = getBaseQuery()

                + "WHERE r.rental_id = ? ";

        if (isStudent) {

            sql += "AND r.student_id = ?";
        }

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            requireAccess(
                    conn, currentUser, role);

            try (PreparedStatement stmt =
                    conn.prepareStatement(sql)) {

                stmt.setString(
                        1, rentalId.trim());

                if (isStudent) {

                    stmt.setString(
                            2, currentUser.getUserId());
                }

                try (ResultSet rs =
                        stmt.executeQuery()) {

                    if (rs.next()) {

                        return readCalculation(
                                rs, LocalDate.now());
                    }
                }
            }
        }

        return null;
    }
}