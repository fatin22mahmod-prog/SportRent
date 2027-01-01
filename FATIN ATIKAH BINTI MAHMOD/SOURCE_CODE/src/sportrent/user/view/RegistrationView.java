package sportrent.user.view;

import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import sportrent.user.controller.UserController;

public class RegistrationView extends JFrame {

    // ==========================================
    // COLOR SETTINGS
    // ==========================================

    private static final Color NAVY =
            new Color(20, 45, 78);

    private static final Color BACKGROUND =
            new Color(241, 245, 249);

    private static final Color GREEN =
            new Color(22, 128, 60);

    private static final Color RED =
            new Color(185, 28, 28);

    // ==========================================
    // CONTROLLER
    // ==========================================

    private final UserController controller =
            new UserController();

    // ==========================================
    // FORM COMPONENTS
    // ==========================================

    private JTextField fullNameField;
    private JTextField usernameField;
    private JTextField emailField;
    private JTextField phoneField;

    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    private JButton registerButton;
    private JButton clearButton;

    private JCheckBox showPasswordCheckBox;

    private char passwordEchoChar;
    private char confirmEchoChar;

    private boolean registrationInProgress = false;

    // ==========================================
    // PASSWORD REQUIREMENT COMPONENTS
    // ==========================================

    private JLabel[] requirementLabels;

    private JLabel passwordStatusLabel;

    private JProgressBar passwordProgressBar;

    private final String[] requirementTexts = {

            "8 to 128 characters",

            "At least one uppercase letter (A-Z)",

            "At least one lowercase letter (a-z)",

            "At least one number (0-9)",

            "At least one special character",

            "No spaces allowed",

            "Passwords match"
    };

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public RegistrationView() {

        setTitle("SportRent - Student Registration");

        setSize(560, 760);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        createHeader();

        createRegistrationForm();

        addValidationListeners();

        updatePasswordRequirements();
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
                new EmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel("SPORTRENT");

        title.setFont(
                new Font("Arial", Font.BOLD, 26)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Student Account Registration"
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        subtitle.setForeground(Color.WHITE);

        header.add(title);

        header.add(Box.createVerticalStrut(5));

        header.add(subtitle);

        add(header, BorderLayout.NORTH);
    }

    // ==========================================
    // CREATE REGISTRATION FORM
    // ==========================================

    private void createRegistrationForm() {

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
                new EmptyBorder(20, 25, 20, 25)
        );

        JLabel formTitle = new JLabel(
                "Create Your Account"
        );

        formTitle.setFont(
                new Font("Arial", Font.BOLD, 21)
        );

        formTitle.setForeground(NAVY);

        formTitle.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        form.add(formTitle);

        form.add(Box.createVerticalStrut(5));

        JLabel description = new JLabel(
                "Complete your information to register."
        );

        description.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        description.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        form.add(description);

        form.add(Box.createVerticalStrut(18));

        // ======================================
        // FORM INPUT FIELDS
        // ======================================

        fullNameField = new JTextField();

        usernameField = new JTextField();

        emailField = new JTextField();

        phoneField = new JTextField();

        passwordField = new JPasswordField();

        confirmPasswordField = new JPasswordField();

        passwordEchoChar =
                passwordField.getEchoChar();

        confirmEchoChar =
                confirmPasswordField.getEchoChar();

        addFormField(
                form, "Full Name", fullNameField
        );

        addFormField(
                form, "Username", usernameField
        );

        addFormField(
                form, "Email Address", emailField
        );

        addFormField(
                form, "Phone Number", phoneField
        );

        addFormField(
                form, "Password", passwordField
        );

        addFormField(
                form,
                "Confirm Password",
                confirmPasswordField
        );

        // ======================================
        // SHOW PASSWORD
        // ======================================

        showPasswordCheckBox =
                new JCheckBox("Show Password");

        showPasswordCheckBox.setBackground(
                Color.WHITE
        );

        showPasswordCheckBox.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        showPasswordCheckBox.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        showPasswordCheckBox.addActionListener(
                e -> togglePasswordVisibility()
        );

        form.add(showPasswordCheckBox);

        form.add(Box.createVerticalStrut(12));

        // ======================================
        // PASSWORD REQUIREMENTS
        // ======================================

        form.add(createPasswordRequirementsPanel());

        form.add(Box.createVerticalStrut(18));

        // ======================================
        // ROLE INFORMATION
        // ======================================

        JLabel roleLabel = new JLabel(
                "Account Role: Student"
        );

        roleLabel.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        roleLabel.setForeground(NAVY);

        roleLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        form.add(roleLabel);

        form.add(Box.createVerticalStrut(15));

        // ======================================
        // REGISTER BUTTON
        // ======================================

        registerButton = new JButton(
                "REGISTER ACCOUNT"
        );

        registerButton.setBackground(NAVY);

        registerButton.setForeground(Color.WHITE);

        registerButton.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        registerButton.setFocusPainted(false);

        registerButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40)
        );

        registerButton.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        registerButton.setEnabled(false);

        registerButton.addActionListener(
                e -> registerStudent()
        );

        form.add(registerButton);

        form.add(Box.createVerticalStrut(10));

        // ======================================
        // CLEAR BUTTON
        // ======================================

        clearButton = new JButton("Clear Form");

        clearButton.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        clearButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 35)
        );

        clearButton.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        clearButton.addActionListener(
                e -> clearForm()
        );

        form.add(clearButton);

        // ======================================
        // BACK TO LOGIN BUTTON
        // ======================================

        form.add(Box.createVerticalStrut(10));

        JButton backButton =
                new JButton("Back to Login");

        backButton.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        backButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 35)
        );

        backButton.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        backButton.addActionListener(e -> {

            if (!registrationInProgress) {

                dispose();
            }
        });

        form.add(backButton);

        wrapper.add(form, BorderLayout.CENTER);

        JScrollPane scrollPane =
                new JScrollPane(wrapper);

        scrollPane.setBorder(null);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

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

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34)
        );

        field.setPreferredSize(
                new Dimension(400, 34)
        );

        field.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        panel.add(label);

        panel.add(Box.createVerticalStrut(5));

        panel.add(field);

        panel.add(Box.createVerticalStrut(12));
    }

    // ==========================================
    // PASSWORD REQUIREMENTS PANEL
    // ==========================================

    private JPanel createPasswordRequirementsPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(
                new Color(248, 250, 252)
        );

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        panel.setBorder(
                BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(
                                new Color(220, 226, 235)
                        ),

                        new EmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );

        JLabel title = new JLabel(
                "Password Requirements"
        );

        title.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        title.setForeground(NAVY);

        title.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        panel.add(title);

        panel.add(Box.createVerticalStrut(10));

        requirementLabels =
                new JLabel[requirementTexts.length];

        for (int i = 0;
             i < requirementTexts.length;
             i++) {

            requirementLabels[i] =
                    new JLabel(
                            "\u2717 " +
                            requirementTexts[i]
                    );

            requirementLabels[i].setFont(
                    new Font(
                            "Dialog",
                            Font.PLAIN,
                            12
                    )
            );

            requirementLabels[i].setForeground(RED);

            requirementLabels[i].setAlignmentX(
                    Component.LEFT_ALIGNMENT
            );

            panel.add(requirementLabels[i]);

            panel.add(Box.createVerticalStrut(5));
        }

        panel.add(Box.createVerticalStrut(8));

        // ======================================
        // REQUIREMENT PROGRESS BAR
        // ======================================

        passwordProgressBar =
                new JProgressBar(
                        0,
                        requirementTexts.length
                );

        passwordProgressBar.setValue(0);

        passwordProgressBar.setStringPainted(true);

        passwordProgressBar.setString(
                "0 / 7 requirements"
        );

        passwordProgressBar.setForeground(RED);

        passwordProgressBar.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE, 20
                )
        );

        passwordProgressBar.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        panel.add(passwordProgressBar);

        panel.add(Box.createVerticalStrut(8));

        passwordStatusLabel = new JLabel(
                "Password requirements not satisfied."
        );

        passwordStatusLabel.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        passwordStatusLabel.setForeground(RED);

        passwordStatusLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        panel.add(passwordStatusLabel);

        return panel;
    }

    // ==========================================
    // LIVE VALIDATION LISTENERS
    // ==========================================

    private void addValidationListeners() {

        DocumentListener listener =
                new DocumentListener() {

            @Override
            public void insertUpdate(
                    DocumentEvent e) {

                updatePasswordRequirements();
            }

            @Override
            public void removeUpdate(
                    DocumentEvent e) {

                updatePasswordRequirements();
            }

            @Override
            public void changedUpdate(
                    DocumentEvent e) {

                updatePasswordRequirements();
            }
        };

        passwordField.getDocument()
                .addDocumentListener(listener);

        confirmPasswordField.getDocument()
                .addDocumentListener(listener);

        fullNameField.getDocument()
                .addDocumentListener(listener);

        usernameField.getDocument()
                .addDocumentListener(listener);

        emailField.getDocument()
                .addDocumentListener(listener);

        phoneField.getDocument()
                .addDocumentListener(listener);
    }

    // ==========================================
    // UPDATE PASSWORD REQUIREMENTS
    // ==========================================

    private void updatePasswordRequirements() {

        char[] passwordChars =
                passwordField.getPassword();

        char[] confirmChars =
                confirmPasswordField.getPassword();

        try {

            String password =
                    new String(passwordChars);

            boolean[] passwordRules =
                    UserController
                    .getPasswordRequirements(password);

            boolean[] results =
                    new boolean[7];

            for (int i = 0;
                 i < passwordRules.length;
                 i++) {

                results[i] = passwordRules[i];
            }

            results[6] =
                    passwordChars.length > 0 &&
                    Arrays.equals(
                            passwordChars,
                            confirmChars
                    );

            int passedCount = 0;

            for (int i = 0;
                 i < results.length;
                 i++) {

                if (results[i]) {

                    requirementLabels[i].setText(
                            "\u2713 " +
                            requirementTexts[i]
                    );

                    requirementLabels[i]
                            .setForeground(GREEN);

                    passedCount++;

                } else {

                    requirementLabels[i].setText(
                            "\u2717 " +
                            requirementTexts[i]
                    );

                    requirementLabels[i]
                            .setForeground(RED);
                }
            }

            passwordProgressBar.setValue(
                    passedCount
            );

            passwordProgressBar.setString(
                    passedCount +
                    " / 7 requirements"
            );

            boolean passwordValid =
                    passedCount == results.length;

            if (passwordValid) {

                passwordProgressBar
                        .setForeground(GREEN);

                passwordStatusLabel.setText(
                        "All password requirements satisfied."
                );

                passwordStatusLabel
                        .setForeground(GREEN);

            } else {

                passwordProgressBar
                        .setForeground(RED);

                passwordStatusLabel.setText(
                        "Password requirements not satisfied."
                );

                passwordStatusLabel
                        .setForeground(RED);
            }

            boolean formComplete =

                    !fullNameField.getText()
                            .trim().isEmpty() &&

                    !usernameField.getText()
                            .trim().isEmpty() &&

                    !emailField.getText()
                            .trim().isEmpty() &&

                    !phoneField.getText()
                            .trim().isEmpty();

            registerButton.setEnabled(

                    passwordValid &&

                    formComplete &&

                    !registrationInProgress
            );

        } finally {

            Arrays.fill(passwordChars, '\0');

            Arrays.fill(confirmChars, '\0');
        }
    }

    // ==========================================
    // SHOW OR HIDE PASSWORD
    // ==========================================

    private void togglePasswordVisibility() {

        if (showPasswordCheckBox.isSelected()) {

            passwordField.setEchoChar((char) 0);

            confirmPasswordField.setEchoChar((char) 0);

        } else {

            passwordField.setEchoChar(
                    passwordEchoChar
            );

            confirmPasswordField.setEchoChar(
                    confirmEchoChar
            );
        }
    }

    // ==========================================
    // REGISTER STUDENT
    // ==========================================

    private void registerStudent() {

        if (registrationInProgress) {

            return;
        }

        String fullName =
                fullNameField.getText().trim();

        String username =
                usernameField.getText().trim();

        String email =
                emailField.getText().trim();

        String phone =
                phoneField.getText().trim();

        char[] passwordChars =
                passwordField.getPassword();

        char[] confirmChars =
                confirmPasswordField.getPassword();

        try {

            if (fullName.isEmpty() ||
                    username.isEmpty() ||
                    email.isEmpty() ||
                    phone.isEmpty() ||
                    passwordChars.length == 0 ||
                    confirmChars.length == 0) {

                showRegistrationError(
                        "Please complete all fields."
                );

                return;
            }

            if (!Arrays.equals(
                    passwordChars, confirmChars)) {

                showRegistrationError(
                        "Passwords do not match."
                );

                return;
            }

            String password =
                    new String(passwordChars);

            // ==================================
            // VALIDATE PASSWORD BEFORE REGISTER
            // ==================================

            try {

                UserController.validatePassword(
                        password
                );

            } catch (IllegalArgumentException e) {

                showRegistrationError(
                        e.getMessage()
                );

                return;
            }

            // ==================================
            // DISABLE FORM DURING REGISTRATION
            // ==================================

            setRegistrationInProgress(true);

            SwingWorker<Boolean, Void> worker =
                    new SwingWorker<Boolean, Void>() {

                @Override
                protected Boolean doInBackground()
                        throws Exception {

                    return controller.registerStudent(

                            fullName,

                            username,

                            password,

                            email,

                            phone
                    );
                }

                @Override
                protected void done() {

                    try {

                        if (get()) {

                            JOptionPane.showMessageDialog(

                                    RegistrationView.this,

                                    "Student account registered successfully!",

                                    "Registration Successful",

                                    JOptionPane.INFORMATION_MESSAGE
                            );

                            clearForm();

                        } else {

                            showRegistrationError(
                                    "Registration failed."
                            );
                        }

                    } catch (InterruptedException e) {

                        Thread.currentThread()
                                .interrupt();

                    } catch (ExecutionException e) {

                        Throwable cause =
                                e.getCause();

                        String message;

                        if (cause instanceof
                                IllegalArgumentException) {

                            message =
                                    cause.getMessage();

                        } else if (cause instanceof
                                SQLException) {

                            SQLException sqlError =
                                    (SQLException) cause;

                            if (sqlError.getErrorCode()
                                    == 1062) {

                                message =
                                        "Username or email already exists.";

                            } else {

                                message =
                                        "Database error. Please check your information or connection.";
                            }

                        } else {

                            message =
                                    "An unexpected error occurred.";
                        }

                        showRegistrationError(
                                message
                        );

                    } finally {

                        setRegistrationInProgress(
                                false
                        );

                        updatePasswordRequirements();
                    }
                }
            };

            worker.execute();

        } finally {

            Arrays.fill(passwordChars, '\0');

            Arrays.fill(confirmChars, '\0');
        }
    }

    // ==========================================
    // REGISTRATION PROGRESS
    // ==========================================

    private void setRegistrationInProgress(
            boolean inProgress) {

        registrationInProgress = inProgress;

        fullNameField.setEnabled(!inProgress);

        usernameField.setEnabled(!inProgress);

        emailField.setEnabled(!inProgress);

        phoneField.setEnabled(!inProgress);

        passwordField.setEnabled(!inProgress);

        confirmPasswordField.setEnabled(!inProgress);

        showPasswordCheckBox.setEnabled(!inProgress);

        clearButton.setEnabled(!inProgress);

        setDefaultCloseOperation(

                inProgress

                ? JFrame.DO_NOTHING_ON_CLOSE

                : JFrame.DISPOSE_ON_CLOSE
        );

        if (inProgress) {

            registerButton.setEnabled(false);

            registerButton.setText(
                    "REGISTERING..."
            );

        } else {

            registerButton.setText(
                    "REGISTER ACCOUNT"
            );

            updatePasswordRequirements();
        }
    }

    // ==========================================
    // REGISTRATION ERROR MESSAGE
    // ==========================================

    private void showRegistrationError(
            String message) {

        JOptionPane.showMessageDialog(

                this,

                message,

                "Registration Error",

                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==========================================
    // CLEAR FORM
    // ==========================================

    private void clearForm() {

        fullNameField.setText("");

        usernameField.setText("");

        emailField.setText("");

        phoneField.setText("");

        passwordField.setText("");

        confirmPasswordField.setText("");

        showPasswordCheckBox.setSelected(false);

        togglePasswordVisibility();

        updatePasswordRequirements();

        fullNameField.requestFocusInWindow();
    }
}