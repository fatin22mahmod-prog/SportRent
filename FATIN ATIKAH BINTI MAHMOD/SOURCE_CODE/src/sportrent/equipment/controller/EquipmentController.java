package sportrent.equipment.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import sportrent.database.DatabaseConnection;
import sportrent.equipment.model.Equipment;
import sportrent.user.model.User;

public class EquipmentController {

    // ==========================================
    // ACCOUNT ACCESS VALIDATION
    // ==========================================

    private void requireAccess(
            Connection conn,
            User currentUser,
            boolean adminOnly) throws SQLException {

        if (currentUser == null ||
                currentUser.getUserId() == null ||
                currentUser.getUserId().trim().isEmpty() ||
                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Active account is required.");
        }

        String role = currentUser.getRole();

        if (adminOnly && !"Admin".equals(role)) {

            throw new SecurityException(
                    "Admin access is required.");
        }

        if (!"Admin".equals(role) &&
                !"Student".equals(role)) {

            throw new SecurityException(
                    "Unauthorized account.");
        }

        String sql =
                "SELECT user_id FROM users " +
                "WHERE user_id = ? " +
                "AND role = ? " +
                "AND account_status = 'Active'";

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, currentUser.getUserId());
            ps.setString(2, role);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new SecurityException(
                            "Account access denied.");
                }
            }
        }
    }

    // ==========================================
    // GENERATE EQUIPMENT ID
    // ==========================================

    private String generateEquipmentId() {

        return "EQ" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();
    }

    // ==========================================
    // VALIDATE EQUIPMENT INFORMATION
    // ==========================================

    private void validateEquipment(

            String equipmentName,
            String category,
            String description,
            double rentalRate,
            int totalQuantity) {

        if (equipmentName == null ||
                equipmentName.trim().isEmpty() ||
                equipmentName.trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Equipment name must contain 1 to 100 characters.");
        }

        if (category == null ||
                category.trim().isEmpty() ||
                category.trim().length() > 50) {

            throw new IllegalArgumentException(
                    "Category must contain 1 to 50 characters.");
        }

        if (description == null ||
                description.trim().length() > 255) {

            throw new IllegalArgumentException(
                    "Description cannot exceed 255 characters.");
        }

        if (!Double.isFinite(rentalRate) ||
                rentalRate <= 0 ||
                rentalRate > 99999999.99) {

            throw new IllegalArgumentException(
                    "Please enter a valid rental rate.");
        }

        if (BigDecimal.valueOf(rentalRate)
                .stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "Rental rate must have at most 2 decimal places.");
        }

        if (totalQuantity < 0) {

            throw new IllegalArgumentException(
                    "Total quantity cannot be negative.");
        }
    }

    // ==========================================
    // VALIDATE EQUIPMENT ID
    // ==========================================

    private void validateEquipmentId(
            String equipmentId) {

        if (equipmentId == null ||
                equipmentId.trim().isEmpty() ||
                equipmentId.length() > 10) {

            throw new IllegalArgumentException(
                    "Invalid equipment ID.");
        }
    }

    // ==========================================
    // CONVERT DATABASE RECORD TO OBJECT
    // ==========================================

    private Equipment readEquipment(ResultSet rs)
            throws SQLException {

        return new Equipment(

                rs.getString("equipment_id"),

                rs.getString("equipment_name"),

                rs.getString("category"),

                rs.getString("description"),

                rs.getDouble("rental_rate"),

                rs.getInt("total_quantity"),

                rs.getInt("available_quantity")
        );
    }

    // ==========================================
    // CREATE EQUIPMENT
    // ADMIN ONLY
    // ==========================================

    public boolean addEquipment(

            User currentUser,
            String equipmentName,
            String category,
            String description,
            double rentalRate,
            int totalQuantity) throws SQLException {

        String sql =
                "INSERT INTO equipment " +
                "(equipment_id, equipment_name, " +
                "category, description, rental_rate, " +
                "total_quantity, available_quantity) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAccess(conn, currentUser, true);

            validateEquipment(
                    equipmentName,
                    category,
                    description,
                    rentalRate,
                    totalQuantity);

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setString(
                        1, generateEquipmentId());

                ps.setString(
                        2, equipmentName.trim());

                ps.setString(
                        3, category.trim());

                ps.setString(
                        4, description.trim());

                ps.setBigDecimal(
                        5, BigDecimal.valueOf(rentalRate)
                                .setScale(
                                        2, RoundingMode.UNNECESSARY));

                ps.setInt(6, totalQuantity);

                // New equipment has no active rentals.

                ps.setInt(7, totalQuantity);

                return ps.executeUpdate() == 1;
            }
        }
    }

    // ==========================================
    // READ ALL EQUIPMENT
    // ADMIN AND STUDENT
    // ==========================================

    public List<Equipment> getAllEquipment(
            User currentUser) throws SQLException {

        List<Equipment> equipmentList =
                new ArrayList<>();

        String sql =
                "SELECT * FROM equipment " +
                "ORDER BY equipment_name ASC, equipment_id ASC";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAccess(conn, currentUser, false);

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);

                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    equipmentList.add(
                            readEquipment(rs));
                }
            }
        }

        return equipmentList;
    }

    // ==========================================
    // READ AVAILABLE EQUIPMENT
    // ADMIN AND STUDENT
    // ==========================================

    public List<Equipment> getAvailableEquipment(
            User currentUser) throws SQLException {

        List<Equipment> equipmentList =
                new ArrayList<>();

        String sql =
                "SELECT * FROM equipment " +
                "WHERE available_quantity > 0 " +
                "ORDER BY equipment_name ASC, equipment_id ASC";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAccess(conn, currentUser, false);

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);

                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    equipmentList.add(
                            readEquipment(rs));
                }
            }
        }

        return equipmentList;
    }

    // ==========================================
    // SEARCH EQUIPMENT
    // ADMIN AND STUDENT
    // ==========================================

    public List<Equipment> searchEquipment(

            User currentUser,
            String keyword) throws SQLException {

        List<Equipment> equipmentList =
                new ArrayList<>();

        if (keyword == null) {

            keyword = "";
        }

        String searchValue =
                "%" + keyword.trim() + "%";

        String sql =
                "SELECT * FROM equipment " +
                "WHERE equipment_id LIKE ? " +
                "OR equipment_name LIKE ? " +
                "OR category LIKE ? " +
                "OR description LIKE ? " +
                "ORDER BY equipment_name ASC, equipment_id ASC";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAccess(conn, currentUser, false);

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setString(1, searchValue);
                ps.setString(2, searchValue);
                ps.setString(3, searchValue);
                ps.setString(4, searchValue);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        equipmentList.add(
                                readEquipment(rs));
                    }
                }
            }
        }

        return equipmentList;
    }

    // ==========================================
    // FIND EQUIPMENT BY ID
    // ADMIN AND STUDENT
    // ==========================================

    public Equipment getEquipmentById(

            User currentUser,
            String equipmentId) throws SQLException {

        String sql =
                "SELECT * FROM equipment " +
                "WHERE equipment_id = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAccess(conn, currentUser, false);

            validateEquipmentId(equipmentId);

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setString(1, equipmentId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return readEquipment(rs);
                    }
                }
            }
        }

        return null;
    }

    // ==========================================
    // UPDATE EQUIPMENT
    // ADMIN ONLY
    // ==========================================

    public boolean updateEquipment(

            User currentUser,
            String equipmentId,
            String equipmentName,
            String category,
            String description,
            double rentalRate,
            int newTotalQuantity) throws SQLException {

        String selectSql =
                "SELECT total_quantity, available_quantity " +
                "FROM equipment " +
                "WHERE equipment_id = ? FOR UPDATE";

        String updateSql =
                "UPDATE equipment SET " +
                "equipment_name = ?, " +
                "category = ?, " +
                "description = ?, " +
                "rental_rate = ?, " +
                "total_quantity = ?, " +
                "available_quantity = ? " +
                "WHERE equipment_id = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAccess(conn, currentUser, true);

            validateEquipmentId(equipmentId);

            validateEquipment(
                    equipmentName,
                    category,
                    description,
                    rentalRate,
                    newTotalQuantity);

            conn.setAutoCommit(false);

            try {

                int rentedQuantity;

                try (PreparedStatement ps =
                             conn.prepareStatement(selectSql)) {

                    ps.setString(1, equipmentId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            conn.rollback();

                            return false;
                        }

                        int oldTotalQuantity =
                                rs.getInt("total_quantity");

                        int oldAvailableQuantity =
                                rs.getInt("available_quantity");

                        if (oldAvailableQuantity < 0 ||
                                oldTotalQuantity <
                                        oldAvailableQuantity) {

                            throw new IllegalStateException(
                                    "Invalid existing stock information.");
                        }

                        rentedQuantity =
                                oldTotalQuantity -
                                oldAvailableQuantity;
                    }
                }

                // Prevent stock from becoming lower
                // than the quantity currently rented.

                if (newTotalQuantity < rentedQuantity) {

                    throw new IllegalArgumentException(

                            "Total quantity cannot be lower than " +

                            "the currently rented quantity (" +

                            rentedQuantity + ").");
                }

                int newAvailableQuantity =
                        newTotalQuantity - rentedQuantity;

                try (PreparedStatement ps =
                             conn.prepareStatement(updateSql)) {

                    ps.setString(
                            1, equipmentName.trim());

                    ps.setString(
                            2, category.trim());

                    ps.setString(
                            3, description.trim());

                    ps.setBigDecimal(
                            4, BigDecimal.valueOf(rentalRate)
                                    .setScale(
                                            2, RoundingMode.UNNECESSARY));

                    ps.setInt(
                            5, newTotalQuantity);

                    ps.setInt(
                            6, newAvailableQuantity);

                    ps.setString(
                            7, equipmentId);

                    ps.executeUpdate();
                }

                conn.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();

                throw e;
            }
        }
    }

    // ==========================================
    // DELETE EQUIPMENT
    // ADMIN ONLY
    // ==========================================

    public boolean deleteEquipment(

            User currentUser,
            String equipmentId) throws SQLException {

        String sql =
                "DELETE FROM equipment " +
                "WHERE equipment_id = ? " +
                "AND total_quantity = available_quantity " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM rentals " +
                "WHERE rentals.equipment_id = equipment.equipment_id" +
                ")";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAccess(conn, currentUser, true);

            validateEquipmentId(equipmentId);

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setString(1, equipmentId);

                return ps.executeUpdate() == 1;
            }
        }
    }
}