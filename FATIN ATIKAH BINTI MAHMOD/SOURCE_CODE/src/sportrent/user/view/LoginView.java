package sportrent.user.view;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import sportrent.user.controller.UserController;
import sportrent.user.model.User;

public class LoginView extends JFrame {

    // ==========================================
    // COLOR SETTINGS
    // ==========================================

    private static final Color NAVY =
            new Color(20, 45, 78);

    private static final Color BACKGROUND =
            new Color(241, 245, 249);

    // ==========================================
    // CONTROLLER
    // ==========================================

    private final UserController controller =
            new UserController();

    // ==========================================
    // FORM COMPONENTS
    // ==========================================

    private JTextField usernameField;

    private JPasswordField passwordField;

    private JCheckBox showPasswordCheckBox;

    private JButton loginButton;

    private JButton registerButton;

    private char defaultEchoChar;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public LoginView() {

        setTitle("SportRent - User Login");

        setSize(540, 560);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        createHeader();

        createLoginForm();
    }

    // ==========================================
    // CREATE HEADER
    // ==========================================

    private void createHeader() {

        JPanel header = new JPanel();

        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBackground(NAVY);

        header.setBorder(
                new EmptyBorder(25, 25, 25, 25)
        );

        JLabel title = new JLabel("SPORTRENT");

        title.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Sports Equipment Rental Management System"
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        subtitle.setForeground(Color.WHITE);

        header.add(title);

        header.add(Box.createVerticalStrut(5));

        header.add(subtitle);

        add(header, BorderLayout.NORTH);
    }

    // ==========================================
    // CREATE LOGIN FORM
    // ==========================================

    private void createLoginForm() {

        JPanel wrapper = new JPanel(
                new BorderLayout()
        );

        wrapper.setBackground(BACKGROUND);

        wrapper.setBorder(
                new EmptyBorder(20, 30, 20, 30)
        );

        JPanel form = new JPanel();

        form.setLayout(
                new BoxLayout(form, BoxLayout.Y_AXIS)
        );

        form.setBackground(Color.WHITE);

        form.setBorder(
                new EmptyBorder(25, 25, 25, 25)
        );

        JLabel formTitle = new JLabel(
                "Welcome Back"
        );

        formTitle.setFont(
                new Font("Arial", Font.BOLD, 24)
        );

        formTitle.setForeground(NAVY);

        formTitle.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        form.add(formTitle);

        form.add(Box.createVerticalStrut(5));

        JLabel description = new JLabel(
                "Please log in to your account."
        );

        description.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        description.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        form.add(description);

        form.add(Box.createVerticalStrut(25));

        // ======================================
        // USERNAME FIELD
        // ======================================

        usernameField = new JTextField();

        addFormField(
                form, "Username", usernameField
        );

        // ======================================
        // PASSWORD FIELD
        // ======================================

        passwordField = new JPasswordField();

        defaultEchoChar =
                passwordField.getEchoChar();

        addFormField(
                form, "Password", passwordField
        );

        // ======================================
        // SHOW PASSWORD
        // ======================================

        showPasswordCheckBox =
                new JCheckBox("Show Password");

        showPasswordCheckBox.setBackground(
                Color.WHITE
        );

        showPasswordCheckBox.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        showPasswordCheckBox.addActionListener(e -> {

            if (showPasswordCheckBox.isSelected()) {

                passwordField.setEchoChar((char) 0);

            } else {

                passwordField.setEchoChar(
                        defaultEchoChar
                );
            }
        });

        form.add(showPasswordCheckBox);

        form.add(Box.createVerticalStrut(20));

        // ======================================
        // LOGIN BUTTON
        // ======================================

        loginButton = new JButton("LOGIN");

        loginButton.setBackground(NAVY);

        loginButton.setForeground(Color.WHITE);

        loginButton.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        loginButton.setFocusPainted(false);

        loginButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40)
        );

        loginButton.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        loginButton.addActionListener(
                e -> loginUser()
        );

        form.add(loginButton);

        getRootPane().setDefaultButton(loginButton);

        form.add(Box.createVerticalStrut(20));

        // ======================================
        // REGISTRATION SECTION
        // ======================================

        JLabel registerLabel = new JLabel(
                "Don't have an account?"
        );

        registerLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        form.add(registerLabel);

        form.add(Box.createVerticalStrut(8));

        registerButton = new JButton(
                "Register Student Account"
        );

        registerButton.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        registerButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        registerButton.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        registerButton.addActionListener(
                e -> openRegistration()
        );

        form.add(registerButton);

        wrapper.add(form, BorderLayout.CENTER);

        JScrollPane scrollPane =
                new JScrollPane(wrapper);

        scrollPane.setBorder(null);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    // ==========================================
    // ADD FORM FIELD
    // ==========================================

    private void addFormField(
            JPanel panel,
            String labelText,
            JTextField field) {

        JLabel label = new JLabel(labelText);

        label.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        label.setForeground(NAVY);

        label.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        field.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        field.setPreferredSize(
                new Dimension(400, 36)
        );

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36)
        );

        field.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        panel.add(label);

        panel.add(Box.createVerticalStrut(5));

        panel.add(field);

        panel.add(Box.createVerticalStrut(15));
    }

    // ==========================================
    // OPEN REGISTRATION PAGE
    // ==========================================

    private void openRegistration() {

        RegistrationView registration =
                new RegistrationView();

        registration.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        registration.addWindowListener(
                new WindowAdapter() {

            @Override
            public void windowClosed(WindowEvent e) {

                LoginView.this.setVisible(true);

                usernameField.requestFocusInWindow();
            }
        });

        passwordField.setText("");

        setVisible(false);

        registration.setVisible(true);
    }

    // ==========================================
    // LOGIN USER
    // ==========================================

    private void loginUser() {

        String username =
                usernameField.getText().trim();

        char[] passwordChars =
                passwordField.getPassword();

        try {

            if (username.isEmpty() ||
                    passwordChars.length == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter your username and password.",
                        "Login Error",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            String password =
                    new String(passwordChars);

            loginButton.setEnabled(false);

            registerButton.setEnabled(false);

            usernameField.setEnabled(false);

            passwordField.setEnabled(false);

            showPasswordCheckBox.setEnabled(false);

            SwingWorker<User, Void> worker =
                    new SwingWorker<User, Void>() {

                @Override
                protected User doInBackground()
                        throws Exception {

                    return controller.login(
                            username,
                            password
                    );
                }

                @Override
                protected void done() {

                    try {

                        User user = get();

                        if (user == null) {

                            JOptionPane.showMessageDialog(
                                    LoginView.this,
                                    "Invalid username or password, or account is inactive.",
                                    "Login Failed",
                                    JOptionPane.ERROR_MESSAGE
                            );

                            passwordField.setText("");

                            return;
                        }

                        // OPEN DASHBOARD BASED ON ROLE

                        openDashboard(user);

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                    } catch (ExecutionException e) {

                        Throwable cause = e.getCause();

                        String message;

                        if (cause instanceof SQLException) {

                            message =
                                    "Database connection error.";

                        } else {

                            message =
                                    "An unexpected error occurred.";
                        }

                        JOptionPane.showMessageDialog(
                                LoginView.this,
                                message,
                                "Login Error",
                                JOptionPane.ERROR_MESSAGE
                        );

                    } finally {

                        passwordField.setText("");

                        if (LoginView.this.isDisplayable()) {

                            loginButton.setEnabled(true);

                            registerButton.setEnabled(true);

                            usernameField.setEnabled(true);

                            passwordField.setEnabled(true);

                            showPasswordCheckBox.setEnabled(true);

                            passwordField.requestFocusInWindow();
                        }
                    }
                }
            };

            worker.execute();

        } finally {

            Arrays.fill(passwordChars, '\0');
        }
    }

    // ==========================================
    // ROLE-BASED DASHBOARD NAVIGATION
    // ==========================================

    private void openDashboard(User user) {

        if (!"Active".equalsIgnoreCase(
                user.getAccountStatus())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Your account is inactive.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        JFrame dashboard;

        if ("Admin".equalsIgnoreCase(user.getRole())) {

            dashboard = new AdminDashboard(user);

        } else if ("Student".equalsIgnoreCase(
                user.getRole())) {

            dashboard = new StudentDashboard(user);

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid user role.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Login successful!\n\n" +
                "Welcome, " +
                user.getFullName() +
                "\nUser ID: " +
                user.getUserId() +
                "\nRole: " +
                user.getRole(),
                "Login Successful",
                JOptionPane.INFORMATION_MESSAGE
        );

        passwordField.setText("");

        dashboard.setVisible(true);

        dispose();
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            LoginView login = new LoginView();

            login.setVisible(true);
        });
    }
}