package sportrent.analytics.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import sportrent.database.DatabaseConnection;

import sportrent.analytics.model.RentalStatistics;
import sportrent.analytics.model.EquipmentStatistics;
import sportrent.analytics.model.MonthlyStatistics;

import sportrent.user.model.User;

public class AnalyticsController {

    // ==========================================
    // ADMIN ACCESS VALIDATION
    // ==========================================

    private void requireAdmin(
            Connection conn,
            User currentUser) throws SQLException {

        if (currentUser == null ||

                currentUser.getUserId() == null ||

                currentUser.getUserId().trim().isEmpty() ||

                !"Admin".equals(currentUser.getRole()) ||

                !"Active".equals(
                        currentUser.getAccountStatus())) {

            throw new SecurityException(
                    "Admin access is required.");
        }

        String sql =
                "SELECT user_id FROM users " +
                "WHERE user_id = ? " +
                "AND role = 'Admin' " +
                "AND account_status = 'Active'";

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(
                    1, currentUser.getUserId());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new SecurityException(
                            "Admin access denied.");
                }
            }
        }
    }

    // ==========================================
    // RENTAL SUMMARY STATISTICS
    // AUTHENTICATED ADMIN REQUIRED
    // ==========================================

    public RentalStatistics getRentalStatistics(
            User currentUser) throws SQLException {

        String sql =
                "SELECT COUNT(*) AS total_rentals, " +
                "COALESCE(SUM(CASE WHEN status = 'Pending' " +
                "THEN 1 ELSE 0 END), 0) AS pending_rentals, " +
                "COALESCE(SUM(CASE WHEN status = 'Approved' " +
                "AND due_date >= CURDATE() " +
                "THEN 1 ELSE 0 END), 0) AS approved_rentals, " +
                "COALESCE(SUM(CASE WHEN status = 'Rejected' " +
                "THEN 1 ELSE 0 END), 0) AS rejected_rentals, " +
                "COALESCE(SUM(CASE WHEN status = 'Returned' " +
                "THEN 1 ELSE 0 END), 0) AS returned_rentals, " +
                "COALESCE(SUM(CASE WHEN status = 'Approved' " +
                "AND due_date < CURDATE() " +
                "THEN 1 ELSE 0 END), 0) AS overdue_rentals, " +
                "COALESCE(SUM(CASE WHEN status IN " +
                "('Approved', 'Returned') " +
                "THEN rental_fee ELSE 0 END), 0) " +
                "AS total_rental_fees " +
                "FROM rentals";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            // Validate active Admin account

            requireAdmin(conn, currentUser);

            // Retrieve rental statistics

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);

                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new RentalStatistics(

                            rs.getInt("total_rentals"),

                            rs.getInt("pending_rentals"),

                            rs.getInt("approved_rentals"),

                            rs.getInt("rejected_rentals"),

                            rs.getInt("returned_rentals"),

                            rs.getInt("overdue_rentals"),

                            rs.getDouble("total_rental_fees")
                    );
                }
            }
        }

        return new RentalStatistics(
                0, 0, 0, 0, 0, 0, 0.0);
    }

    // ==========================================
    // EQUIPMENT POPULARITY STATISTICS
    // AUTHENTICATED ADMIN REQUIRED
    // ==========================================

    public List<EquipmentStatistics>
            getEquipmentStatistics(
                    User currentUser) throws SQLException {

        List<EquipmentStatistics> statistics =
                new ArrayList<>();

        String sql =
                "SELECT e.equipment_id, e.equipment_name, " +
                "COUNT(r.rental_id) AS total_rentals, " +
                "COALESCE(SUM(r.rental_fee), 0) " +
                "AS total_rental_fees " +
                "FROM equipment e " +
                "LEFT JOIN rentals r " +
                "ON e.equipment_id = r.equipment_id " +
                "AND r.status IN ('Approved', 'Returned') " +
                "GROUP BY e.equipment_id, e.equipment_name " +
                "ORDER BY total_rentals DESC, " +
                "e.equipment_name ASC";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            // Validate active Admin account

            requireAdmin(conn, currentUser);

            // Retrieve equipment statistics

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);

                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    statistics.add(

                            new EquipmentStatistics(

                                    rs.getString("equipment_id"),

                                    rs.getString("equipment_name"),

                                    rs.getInt("total_rentals"),

                                    rs.getDouble("total_rental_fees")
                            )
                    );
                }
            }
        }

        return statistics;
    }

    // ==========================================
    // MONTHLY RENTAL STATISTICS
    // AUTHENTICATED ADMIN REQUIRED
    // ==========================================

    public List<MonthlyStatistics>
            getMonthlyStatistics(
                    User currentUser) throws SQLException {

        List<MonthlyStatistics> statistics =
                new ArrayList<>();

        String sql =
                "SELECT DATE_FORMAT(rental_date, '%Y-%m') " +
                "AS rental_month, " +
                "COUNT(*) AS total_rentals, " +
                "COALESCE(SUM(rental_fee), 0) " +
                "AS total_rental_fees " +
                "FROM rentals " +
                "WHERE status IN ('Approved', 'Returned') " +
                "GROUP BY DATE_FORMAT(rental_date, '%Y-%m') " +
                "ORDER BY rental_month ASC";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            // Validate active Admin account

            requireAdmin(conn, currentUser);

            // Retrieve monthly statistics

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);

                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    statistics.add(

                            new MonthlyStatistics(

                                    rs.getString("rental_month"),

                                    rs.getInt("total_rentals"),

                                    rs.getDouble("total_rental_fees")
                            )
                    );
                }
            }
        }

        return statistics;
    }
}