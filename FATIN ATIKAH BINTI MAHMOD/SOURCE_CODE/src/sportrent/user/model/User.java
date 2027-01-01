package sportrent.user.model;

public class User {

    // ==========================================
    // PRIVATE ATTRIBUTES
    // ==========================================

    private String userId;
    private String fullName;
    private String role;
    private String username;
    private String email;
    private String phoneNumber;
    private String accountStatus;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public User(String userId, String fullName,
                String role, String username,
                String email, String phoneNumber,
                String accountStatus) {

        this.userId = userId;
        this.fullName = fullName;
        this.role = role;
        this.username = username;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.accountStatus = accountStatus;
    }

    // ==========================================
    // GETTER METHODS
    // ==========================================

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    // ==========================================
    // SETTER METHODS
    // ==========================================

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }
}