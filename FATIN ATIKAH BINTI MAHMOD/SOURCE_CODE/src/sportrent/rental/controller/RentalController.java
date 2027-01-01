package sportrent.rental.controller;

import sportrent.database.DatabaseConnection;
import sportrent.rental.model.Rental;
import sportrent.user.model.User;

import sportrent.calculation.controller.CalculationController;
import sportrent.reward.controller.RewardController;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RentalController {

    // ==========================================
    // ACCOUNT ACCESS VALIDATION
    // ==========================================

    private void requireRole(
            Connection conn,
            User currentUser,
            String requiredRole)
            throws SQLException {

        if (currentUser == null
                || currentUser.getUserId() == null
                || currentUser.getUserId().trim().isEmpty()
                || !requiredRole.equals(currentUser.getRole())
                || !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    requiredRole + " access is required.");
        }

        String sql =
                "SELECT user_id FROM users "
                + "WHERE user_id = ? "
                + "AND role = ? "
                + "AND account_status = 'Active'";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, currentUser.getUserId());
            stmt.setString(2, requiredRole);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new SecurityException(
                            "Access denied. "
                            + "Your account is inactive "
                            + "or unauthorized.");
                }
            }
        }
    }

    // ==========================================
    // ADMIN ACCESS VALIDATION
    // ==========================================

    private void requireAdmin(
            Connection conn,
            User currentUser)
            throws SQLException {

        requireRole(conn, currentUser, "Admin");
    }

    // ==========================================
    // STUDENT ACCESS VALIDATION
    // ==========================================

    private void requireStudent(
            Connection conn,
            User currentUser)
            throws SQLException {

        requireRole(conn, currentUser, "Student");
    }

    // ==========================================
    // GENERATE RENTAL ID
    // ==========================================

    public String generateRentalId() {

        return "R" + UUID.randomUUID()
                .toString().substring(0, 12);
    }

    // ==========================================
    // SUBMIT RENTAL REQUEST
    // ==========================================

    public boolean submitRental(
            User currentUser,
            String equipmentId,
            int duration) {

        if (duration < 1 || duration > 365) {

            return false;
        }

        if (equipmentId == null
                || equipmentId.trim().isEmpty()) {

            return false;
        }

        String equipmentSQL =
                "SELECT rental_rate FROM equipment "
                + "WHERE equipment_id = ? "
                + "AND available_quantity > 0";

        String rentalSQL =
                "INSERT INTO rentals "
                + "(rental_id, student_id, equipment_id, "
                + "duration, rental_date, due_date, "
                + "rental_fee, status, reward_discount) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireStudent(conn, currentUser);

            String studentId = currentUser.getUserId();

            try (PreparedStatement equipmentStmt =
                         conn.prepareStatement(equipmentSQL);

                 PreparedStatement rentalStmt =
                         conn.prepareStatement(rentalSQL)) {

                equipmentStmt.setString(1, equipmentId);

                try (ResultSet rs =
                             equipmentStmt.executeQuery()) {

                    if (!rs.next()) {

                        return false;
                    }

                    BigDecimal rate =
                            rs.getBigDecimal("rental_rate");

                    LocalDate rentalDate =
                            LocalDate.now();

                    LocalDate dueDate =
                            rentalDate.plusDays(duration);

                    // ==================================
                    // ZAZA - AUTOMATED RENTAL FEE
                    // ==================================

                    BigDecimal rentalFee =
                            CalculationController
                                    .calculateRentalFee(
                                            rate, duration);

                    rentalStmt.setString(
                            1, generateRentalId());

                    rentalStmt.setString(
                            2, studentId);

                    rentalStmt.setString(
                            3, equipmentId);

                    rentalStmt.setInt(
                            4, duration);

                    rentalStmt.setDate(
                            5, Date.valueOf(rentalDate));

                    rentalStmt.setDate(
                            6, Date.valueOf(dueDate));

                    rentalStmt.setBigDecimal(
                            7, rentalFee);

                    rentalStmt.setString(
                            8, "Pending");

                    rentalStmt.setBigDecimal(
                            9, new BigDecimal("0.00"));

                    return rentalStmt.executeUpdate() == 1;
                }
            }

        } catch (SQLException | IllegalArgumentException e) {

            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // VIEW ALL RENTAL RECORDS - ADMIN ONLY
    // ==========================================

    public List<Rental> getAllRentals(
            User currentUser) {

        List<Rental> rentals = new ArrayList<>();

        String sql =
                "SELECT * FROM rentals "
                + "ORDER BY rental_date DESC, rental_id";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAdmin(conn, currentUser);

            try (PreparedStatement stmt =
                         conn.prepareStatement(sql);

                 ResultSet rs =
                         stmt.executeQuery()) {

                while (rs.next()) {

                    rentals.add(readRental(rs));
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new IllegalStateException(
                    "Unable to load rental records.", e);
        }

        return rentals;
    }

    // ==========================================
    // VIEW OWN RENTAL HISTORY - STUDENT ONLY
    // ==========================================

    public List<Rental> getStudentRentals(
            User currentUser) {

        List<Rental> rentals = new ArrayList<>();

        String sql =
                "SELECT * FROM rentals "
                + "WHERE student_id = ? "
                + "ORDER BY rental_date DESC";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireStudent(conn, currentUser);

            String studentId =
                    currentUser.getUserId();

            try (PreparedStatement stmt =
                         conn.prepareStatement(sql)) {

                stmt.setString(1, studentId);

                try (ResultSet rs =
                             stmt.executeQuery()) {

                    while (rs.next()) {

                        rentals.add(readRental(rs));
                    }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new IllegalStateException(
                    "Unable to load rental history.", e);
        }

        return rentals;
    }

    // ==========================================
    // CONVERT DATABASE RECORD INTO RENTAL OBJECT
    // ==========================================

    private Rental readRental(ResultSet rs)
            throws SQLException {

        return new Rental(

                rs.getString("rental_id"),

                rs.getString("student_id"),

                rs.getString("equipment_id"),

                rs.getInt("duration"),

                rs.getDate("rental_date")
                        .toLocalDate(),

                rs.getDate("due_date")
                        .toLocalDate(),

                rs.getDouble("rental_fee"),

                rs.getString("status")
        );
    }

    // ==========================================
    // APPROVE RENTAL REQUEST - ADMIN ONLY
    // ==========================================

    public boolean approveRental(
            User currentUser,
            String rentalId) {

        String selectSQL =
                "SELECT equipment_id, duration, status "
                + "FROM rentals "
                + "WHERE rental_id = ? FOR UPDATE";

        String equipmentSQL =
                "UPDATE equipment "
                + "SET available_quantity = "
                + "available_quantity - 1 "
                + "WHERE equipment_id = ? "
                + "AND available_quantity > 0";

        String rentalSQL =
                "UPDATE rentals "
                + "SET status = 'Approved', "
                + "rental_date = ?, due_date = ? "
                + "WHERE rental_id = ? "
                + "AND status = 'Pending'";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAdmin(conn, currentUser);

            conn.setAutoCommit(false);

            try (PreparedStatement selectStmt =
                         conn.prepareStatement(selectSQL);

                 PreparedStatement equipmentStmt =
                         conn.prepareStatement(equipmentSQL);

                 PreparedStatement rentalStmt =
                         conn.prepareStatement(rentalSQL)) {

                selectStmt.setString(1, rentalId);

                String equipmentId;
                int duration;

                try (ResultSet rs =
                             selectStmt.executeQuery()) {

                    if (!rs.next()
                            || !"Pending".equals(
                                    rs.getString("status"))) {

                        conn.rollback();

                        return false;
                    }

                    equipmentId =
                            rs.getString("equipment_id");

                    duration =
                            rs.getInt("duration");
                }

                // ==================================
                // AIN - REDUCE AVAILABLE STOCK
                // ==================================

                equipmentStmt.setString(
                        1, equipmentId);

                if (equipmentStmt.executeUpdate() != 1) {

                    conn.rollback();

                    return false;
                }

                LocalDate today =
                        LocalDate.now();

                rentalStmt.setDate(
                        1, Date.valueOf(today));

                rentalStmt.setDate(
                        2, Date.valueOf(
                                today.plusDays(duration)));

                rentalStmt.setString(
                        3, rentalId);

                if (rentalStmt.executeUpdate() != 1) {

                    conn.rollback();

                    return false;
                }

                conn.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                rollbackTransaction(conn, e);

                throw e;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // REJECT RENTAL REQUEST - ADMIN ONLY
    // ==========================================

    public boolean rejectRental(
            User currentUser,
            String rentalId) {

        String sql =
                "UPDATE rentals "
                + "SET status = 'Rejected' "
                + "WHERE rental_id = ? "
                + "AND status = 'Pending'";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAdmin(conn, currentUser);

            try (PreparedStatement stmt =
                         conn.prepareStatement(sql)) {

                stmt.setString(1, rentalId);

                return stmt.executeUpdate() == 1;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // LOCK RENTAL OWNER ACCOUNT
    // ==========================================
    //
    // Lock the student account before locking
    // the rental record.
    //
    // This follows the same lock order used
    // by RewardController during redemption.
    // ==========================================

    private String lockRentalOwner(
            Connection conn,
            String rentalId)
            throws SQLException {

        String studentId;

        String ownerSQL =
                "SELECT student_id FROM rentals "
                + "WHERE rental_id = ?";

        try (PreparedStatement stmt =
                     conn.prepareStatement(ownerSQL)) {

            stmt.setString(1, rentalId);

            try (ResultSet rs =
                         stmt.executeQuery()) {

                if (!rs.next()) {

                    return null;
                }

                studentId =
                        rs.getString("student_id");
            }
        }

        String lockSQL =
                "SELECT user_id FROM users "
                + "WHERE user_id = ? "
                + "AND role = 'Student' "
                + "FOR UPDATE";

        try (PreparedStatement stmt =
                     conn.prepareStatement(lockSQL)) {

            stmt.setString(1, studentId);

            try (ResultSet rs =
                         stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new SQLException(
                            "Rental owner was not found.");
                }
            }
        }

        return studentId;
    }

    // ==========================================
    // CONFIRM EQUIPMENT RETURN - ADMIN ONLY
    // ==========================================
    //
    // FINAL MODULE INTEGRATION:
    //
    // FATIN   - Rental and Return Management
    // AIN     - Equipment Stock
    // ZAZA    - Automated Calculations
    // RAIHANA - Automatic Reward Points
    // ==========================================

    public boolean confirmReturn(
            User currentUser,
            String rentalId) {

        String selectSQL =
                "SELECT student_id, equipment_id, "
                + "due_date, status "
                + "FROM rentals "
                + "WHERE rental_id = ? FOR UPDATE";

        String returnSQL =
                "INSERT INTO returns "
                + "(return_id, rental_id, return_date, "
                + "overdue_days, late_fee) "
                + "VALUES (?, ?, ?, ?, ?)";

        String rentalSQL =
                "UPDATE rentals "
                + "SET status = 'Returned' "
                + "WHERE rental_id = ? "
                + "AND status = 'Approved'";

        String equipmentSQL =
                "UPDATE equipment "
                + "SET available_quantity = "
                + "available_quantity + 1 "
                + "WHERE equipment_id = ? "
                + "AND available_quantity < total_quantity";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAdmin(conn, currentUser);

            conn.setAutoCommit(false);

            try {

                // ==================================
                // LOCK STUDENT ACCOUNT FIRST
                // ==================================

                String lockedStudentId =
                        lockRentalOwner(conn, rentalId);

                if (lockedStudentId == null) {

                    conn.rollback();

                    return false;
                }

                try (PreparedStatement selectStmt =
                             conn.prepareStatement(selectSQL);

                     PreparedStatement returnStmt =
                             conn.prepareStatement(returnSQL);

                     PreparedStatement rentalStmt =
                             conn.prepareStatement(rentalSQL);

                     PreparedStatement equipmentStmt =
                             conn.prepareStatement(equipmentSQL)) {

                    selectStmt.setString(1, rentalId);

                    String equipmentId;

                    LocalDate dueDate;

                    // ==============================
                    // VALIDATE RENTAL STATUS
                    // ==============================

                    try (ResultSet rs =
                                 selectStmt.executeQuery()) {

                        if (!rs.next()
                                || !"Approved".equals(
                                        rs.getString("status"))
                                || !lockedStudentId.equals(
                                        rs.getString("student_id"))) {

                            conn.rollback();

                            return false;
                        }

                        equipmentId =
                                rs.getString("equipment_id");

                        dueDate =
                                rs.getDate("due_date")
                                        .toLocalDate();
                    }

                    LocalDate returnDate =
                            LocalDate.now();

                    // ==============================
                    // ZAZA - AUTOMATED OVERDUE DAYS
                    // ==============================

                    int overdueDays =
                            CalculationController
                                    .calculateOverdueDays(
                                            dueDate,
                                            returnDate);

                    // ==============================
                    // ZAZA - AUTOMATED LATE PENALTY
                    // ==============================

                    BigDecimal lateFee =
                            CalculationController
                                    .calculateLateFee(
                                            overdueDays);

                    String returnId =
                            "RT" + UUID.randomUUID()
                                    .toString()
                                    .substring(0, 12);

                    // ==============================
                    // FATIN - SAVE RETURN RECORD
                    // ==============================

                    returnStmt.setString(
                            1, returnId);

                    returnStmt.setString(
                            2, rentalId);

                    returnStmt.setDate(
                            3, Date.valueOf(returnDate));

                    returnStmt.setInt(
                            4, overdueDays);

                    returnStmt.setBigDecimal(
                            5, lateFee);

                    if (returnStmt.executeUpdate() != 1) {

                        conn.rollback();

                        return false;
                    }

                    // ==============================
                    // FATIN - UPDATE RENTAL STATUS
                    // ==============================

                    rentalStmt.setString(
                            1, rentalId);

                    if (rentalStmt.executeUpdate() != 1) {

                        conn.rollback();

                        return false;
                    }

                    // ==============================
                    // AIN - RESTORE EQUIPMENT STOCK
                    // ==============================

                    equipmentStmt.setString(
                            1, equipmentId);

                    if (equipmentStmt.executeUpdate() != 1) {

                        conn.rollback();

                        return false;
                    }

                    // ==============================
                    // RAIHANA - AUTOMATIC REWARD
                    // ==============================
                    //
                    // Early return   = 20 points
                    // On-time return = 10 points
                    // Late return    = 0 points
                    //
                    // Uses the SAME database
                    // connection and transaction.
                    // ==============================

                    RewardController.awardReturnPoints(
                            conn,
                            currentUser,
                            rentalId);

                    // ==============================
                    // COMMIT ALL DATABASE CHANGES
                    // ==============================

                    conn.commit();

                    return true;
                }

            } catch (SQLException | RuntimeException e) {

                rollbackTransaction(conn, e);

                throw e;
            }

        } catch (SQLException | IllegalArgumentException e) {

            e.printStackTrace();

            return false;
        }
    }

    // ==========================================
    // SAFE TRANSACTION ROLLBACK
    // ==========================================

    private void rollbackTransaction(
            Connection conn,
            Exception originalError) {

        try {

            conn.rollback();

        } catch (SQLException rollbackError) {

            originalError.addSuppressed(
                    rollbackError);
        }
    }

    // ==========================================
    // CHECK OVERDUE RENTAL
    // ==========================================

    public boolean isOverdue(Rental rental) {

        return rental != null

                && "Approved".equals(
                        rental.getStatus())

                && LocalDate.now().isAfter(
                        rental.getDueDate());
    }
}