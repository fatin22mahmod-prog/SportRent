package sportrent.user.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import sportrent.database.DatabaseConnection;
import sportrent.user.model.User;
import sportrent.user.util.PasswordUtil;

public class UserController {

    // ==========================================
    // GENERATE USER ID
    // ==========================================

    public String generateUserId() {

        return "ST" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();
    }

    // ==========================================
    // PASSWORD REQUIREMENTS
    // ==========================================

    public static boolean[] getPasswordRequirements(
            String password) {

        String value = password == null
                ? "" : password;

        boolean uppercase = value.chars()
                .anyMatch(c -> c >= 'A' && c <= 'Z');

        boolean lowercase = value.chars()
                .anyMatch(c -> c >= 'a' && c <= 'z');

        boolean number = value.chars()
                .anyMatch(c -> c >= '0' && c <= '9');

        boolean special = value.chars()
                .anyMatch(c ->
                        (c >= 33 && c <= 47) ||
                        (c >= 58 && c <= 64) ||
                        (c >= 91 && c <= 96) ||
                        (c >= 123 && c <= 126));

        boolean noWhitespace =
                !value.isEmpty() &&
                value.codePoints().noneMatch(c ->
                        Character.isWhitespace(c) ||
                        Character.isSpaceChar(c));

        return new boolean[] {

                value.length() >= 8 &&
                value.length() <= 128,

                uppercase,

                lowercase,

                number,

                special,

                noWhitespace
        };
    }

    // ==========================================
    // VALIDATE PASSWORD STRENGTH
    // ==========================================

    public static void validatePassword(
            String password) {

        boolean[] requirements =
                getPasswordRequirements(password);

        for (boolean requirement : requirements) {

            if (!requirement) {

                throw new IllegalArgumentException(

                        "Password must contain:\n" +

                        "- 8 to 128 characters\n" +

                        "- At least one uppercase letter\n" +

                        "- At least one lowercase letter\n" +

                        "- At least one number\n" +

                        "- At least one special character\n" +

                        "- No whitespace"
                );
            }
        }
    }

    // ==========================================
    // VALIDATE USER INFORMATION
    // ==========================================

    private void validateUserInformation(
            String fullName,
            String username,
            String email,
            String phoneNumber) {

        if (fullName == null ||
                fullName.trim().isEmpty() ||
                fullName.trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Please enter a valid full name."
            );
        }

        if (username == null ||
                !username.matches(
                        "[a-zA-Z0-9_]{4,50}")) {

            throw new IllegalArgumentException(
                    "Username must contain 4 to 50 letters, numbers or underscores."
            );
        }

        if (email == null ||
                email.length() > 100 ||
                !email.matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        if (phoneNumber == null ||
                !phoneNumber.matches("[0-9]{10,15}")) {

            throw new IllegalArgumentException(
                    "Please enter a valid phone number."
            );
        }
    }

    // ==========================================
    // CHECK DUPLICATE USERNAME
    // ==========================================

    public boolean isUsernameExists(String username)
            throws SQLException {

        String sql =
                "SELECT user_id FROM users WHERE username = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {

                return rs.next();
            }
        }
    }

    // ==========================================
    // CHECK DUPLICATE EMAIL
    // ==========================================

    public boolean isEmailExists(String email)
            throws SQLException {

        String sql =
                "SELECT user_id FROM users WHERE email = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {

                return rs.next();
            }
        }
    }

    // ==========================================
    // REGISTER STUDENT
    // ==========================================

    public boolean registerStudent(
            String fullName,
            String username,
            String password,
            String email,
            String phoneNumber)
            throws SQLException {

        validateUserInformation(
                fullName,
                username,
                email,
                phoneNumber
        );

        // PASSWORD STRENGTH VALIDATION

        validatePassword(password);

        if (isUsernameExists(username)) {

            throw new IllegalArgumentException(
                    "Username already exists."
            );
        }

        if (isEmailExists(email)) {

            throw new IllegalArgumentException(
                    "Email already exists."
            );
        }

        String userId = generateUserId();

        String passwordHash =
                PasswordUtil.hashPassword(password);

        String sql =
                "INSERT INTO users " +
                "(user_id, full_name, role, username, " +
                "password_hash, email, phone_number, " +
                "account_status) " +
                "VALUES (?, ?, 'Student', ?, ?, ?, ?, 'Active')";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            stmt.setString(2, fullName.trim());
            stmt.setString(3, username);
            stmt.setString(4, passwordHash);
            stmt.setString(5, email);
            stmt.setString(6, phoneNumber);

            return stmt.executeUpdate() == 1;
        }
    }

    // ==========================================
    // CONVERT DATABASE RECORD TO USER OBJECT
    // ==========================================

    private User readUser(ResultSet rs)
            throws SQLException {

        return new User(

                rs.getString("user_id"),
                rs.getString("full_name"),
                rs.getString("role"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("phone_number"),
                rs.getString("account_status")
        );
    }

    // ==========================================
    // USER LOGIN
    // ==========================================

    public User login(
            String username,
            String password)
            throws SQLException {

        if (username == null ||
                username.trim().isEmpty() ||
                password == null ||
                password.isEmpty() ||
                password.length() > 128) {

            return null;
        }

        String sql =
                "SELECT * FROM users " +
                "WHERE username = ? " +
                "AND account_status = 'Active' " +
                "AND role IN ('Admin', 'Student')";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    String storedHash =
                            rs.getString("password_hash");

                    if (PasswordUtil.verifyPassword(
                            password, storedHash)) {

                        return readUser(rs);
                    }
                }
            }
        }

        return null;
    }

    // ==========================================
    // CHECK ADMIN AUTHORIZATION
    // ==========================================

    private void requireAdmin(
            Connection conn,
            User currentUser)
            throws SQLException {

        if (currentUser == null ||
                !"Admin".equals(currentUser.getRole())) {

            throw new SecurityException(
                    "Admin access is required."
            );
        }

        String sql =
                "SELECT user_id FROM users " +
                "WHERE user_id = ? " +
                "AND role = 'Admin' " +
                "AND account_status = 'Active'";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(
                    1, currentUser.getUserId()
            );

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {

                    throw new SecurityException(
                            "Admin account is not authorized."
                    );
                }
            }
        }
    }

    // ==========================================
    // GET ALL USERS
    // ==========================================

    public List<User> getAllUsers(User currentUser)
            throws SQLException {

        List<User> users = new ArrayList<>();

        String sql =
                "SELECT user_id, full_name, role, " +
                "username, email, phone_number, " +
                "account_status FROM users " +
                "ORDER BY user_id";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAdmin(conn, currentUser);

            try (PreparedStatement stmt =
                         conn.prepareStatement(sql);

                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    users.add(readUser(rs));
                }
            }
        }

        return users;
    }

    // ==========================================
    // UPDATE STUDENT INFORMATION
    // ==========================================

    public boolean updateUser(
            User currentUser,
            String userId,
            String fullName,
            String username,
            String email,
            String phoneNumber)
            throws SQLException {

        validateUserInformation(
                fullName,
                username,
                email,
                phoneNumber
        );

        String sql =
                "UPDATE users SET full_name = ?, " +
                "username = ?, email = ?, phone_number = ? " +
                "WHERE user_id = ? AND role = 'Student'";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAdmin(conn, currentUser);

            try (PreparedStatement stmt =
                         conn.prepareStatement(sql)) {

                stmt.setString(1, fullName.trim());
                stmt.setString(2, username);
                stmt.setString(3, email);
                stmt.setString(4, phoneNumber);
                stmt.setString(5, userId);

                return stmt.executeUpdate() == 1;
            }
        }
    }

    // ==========================================
    // UPDATE ACCOUNT STATUS
    // ==========================================

    public boolean updateAccountStatus(
            User currentUser,
            String userId,
            String status)
            throws SQLException {

        if (!"Active".equals(status) &&
                !"Inactive".equals(status)) {

            throw new IllegalArgumentException(
                    "Invalid account status."
            );
        }

        String sql =
                "UPDATE users SET account_status = ? " +
                "WHERE user_id = ? AND role = 'Student'";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAdmin(conn, currentUser);

            try (PreparedStatement stmt =
                         conn.prepareStatement(sql)) {

                stmt.setString(1, status);
                stmt.setString(2, userId);

                return stmt.executeUpdate() == 1;
            }
        }
    }

    // ==========================================
    // DELETE ELIGIBLE STUDENT ACCOUNT
    // ==========================================

    public boolean deleteUser(
            User currentUser,
            String userId)
            throws SQLException {

        String sql =
                "DELETE FROM users " +
                "WHERE user_id = ? " +
                "AND role = 'Student' " +
                "AND account_status = 'Inactive' " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM rentals " +
                "WHERE student_id = ?" +
                ")";

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            requireAdmin(conn, currentUser);

            try (PreparedStatement stmt =
                         conn.prepareStatement(sql)) {

                stmt.setString(1, userId);
                stmt.setString(2, userId);

                return stmt.executeUpdate() == 1;
            }
        }
    }
}