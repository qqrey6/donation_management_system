import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Login screen of the Donate Management System.
 * Member A - Authentication module.
 *
 * Features: user login, user registration, clear form,
 * input validation and exception handling.
 */
public class LoginFrame extends JFrame {

    private static final int MIN_PASSWORD_LENGTH = 4;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;
    private JButton btnClear;

    public LoginFrame() {
        setTitle("Donate Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 280);
        setLocationRelativeTo(null);
        setResizable(false);

        add(createTitlePanel(), BorderLayout.NORTH);
        add(createFormPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTitlePanel() {
        JPanel pnlTitle = new JPanel();
        pnlTitle.setBackground(new Color(0, 102, 153));
        pnlTitle.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JLabel lblTitle = new JLabel("Donate Management System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        pnlTitle.add(lblTitle);

        return pnlTitle;
    }

    private JPanel createFormPanel() {
        JPanel pnlLogin = new JPanel(new GridBagLayout());
        pnlLogin.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblUsername = new JLabel("Username :");
        JLabel lblPassword = new JLabel("Password :");
        txtUsername = new JTextField(15);
        txtPassword = new JPasswordField(15);

        gbc.gridx = 0;
        gbc.gridy = 0;
        pnlLogin.add(lblUsername, gbc);
        gbc.gridx = 1;
        pnlLogin.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        pnlLogin.add(lblPassword, gbc);
        gbc.gridx = 1;
        pnlLogin.add(txtPassword, gbc);

        return pnlLogin;
    }

    private JPanel createButtonPanel() {
        JPanel pnlButton = new JPanel();
        pnlButton.setBorder(BorderFactory.createEmptyBorder(0, 10, 15, 10));

        btnLogin = new JButton("Login");
        btnRegister = new JButton("Register");
        btnClear = new JButton("Clear");

        // Event handling: every button is linked to one method.
        btnLogin.addActionListener(e -> loginUser());
        btnRegister.addActionListener(e -> registerUser());
        btnClear.addActionListener(e -> clearLoginForm());

        pnlButton.add(btnLogin);
        pnlButton.add(btnRegister);
        pnlButton.add(btnClear);

        getRootPane().setDefaultButton(btnLogin);
        return pnlButton;
    }

    /**
     * Checks the username and password, then opens the dashboard.
     */
    private void loginUser() {
        if (!validateLoginInput()) {
            return;
        }

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        try {
            User currentUser = findUserByUsername(username);

            if (currentUser == null) {
                throw new IllegalArgumentException("Username not found. Please register first.");
            }
            if (!currentUser.getPassword().equals(password)) {
                throw new IllegalArgumentException("Incorrect password. Please try again.");
            }

            showSuccessMessage("Login successful.\nWelcome, " + currentUser.getUsername()
                    + " (" + currentUser.getRole() + ")");

            MainDashboard mainDashboard = new MainDashboard(currentUser);
            mainDashboard.setVisible(true);
            dispose();

        } catch (IllegalArgumentException e) {
            showErrorMessage(e.getMessage());
            txtPassword.setText("");
        }
    }

    /**
     * Registration form. New user is added to DataManager.userList.
     */
    private void registerUser() {
        JTextField txtNewUsername = new JTextField(15);
        JPasswordField txtNewPassword = new JPasswordField(15);
        JPasswordField txtConfirmPassword = new JPasswordField(15);
        JComboBox<String> cmbRole = new JComboBox<>(new String[] { "Donor", "Recipient", "Admin" });

        JPanel pnlRegister = new JPanel(new GridLayout(4, 2, 5, 5));
        pnlRegister.setPreferredSize(new Dimension(300, 110));
        pnlRegister.add(new JLabel("Username :"));
        pnlRegister.add(txtNewUsername);
        pnlRegister.add(new JLabel("Password :"));
        pnlRegister.add(txtNewPassword);
        pnlRegister.add(new JLabel("Confirm Password :"));
        pnlRegister.add(txtConfirmPassword);
        pnlRegister.add(new JLabel("Role :"));
        pnlRegister.add(cmbRole);

        int option = JOptionPane.showConfirmDialog(this, pnlRegister, "Register New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String username = txtNewUsername.getText().trim();
        String password = new String(txtNewPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();
        String role = (String) cmbRole.getSelectedItem();

        try {
            if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                throw new IllegalArgumentException("Please fill in all the fields.");
            }
            if (username.contains(",") || password.contains(",")) {
                throw new IllegalArgumentException("Comma ( , ) is not allowed in username or password.");
            }
            if (password.length() < MIN_PASSWORD_LENGTH) {
                throw new IllegalArgumentException(
                        "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
            }
            if (!password.equals(confirmPassword)) {
                throw new IllegalArgumentException("Password and Confirm Password do not match.");
            }
            // Duplicate record detection.
            if (findUserByUsername(username) != null) {
                throw new IllegalArgumentException("Username \"" + username + "\" is already taken.");
            }

            User newUser = new User(generateUserID(), username, password, role);
            DataManager.userList.add(newUser);
            FileHandler.saveUsers(DataManager.userList); // save into users.csv

            showSuccessMessage("Registration successful.\nYour User ID is " + newUser.getUserID()
                    + ".\nPlease login with your new account.");
            txtUsername.setText(username);
            txtPassword.setText("");
            txtPassword.requestFocus();

        } catch (IllegalArgumentException e) {
            showErrorMessage(e.getMessage());
        }
    }

    private void clearLoginForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtUsername.requestFocus();
    }

    /**
     * Empty field validation for the login form.
     */
    private boolean validateLoginInput() {
        if (txtUsername.getText().trim().isEmpty()) {
            showErrorMessage("Please enter your username.");
            txtUsername.requestFocus();
            return false;
        }
        if (new String(txtPassword.getPassword()).trim().isEmpty()) {
            showErrorMessage("Please enter your password.");
            txtPassword.requestFocus();
            return false;
        }
        return true;
    }

    private User findUserByUsername(String username) {
        for (User user : DataManager.userList) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Generates the next user ID: U001, U002, U003 ...
     */
    private String generateUserID() {
        return String.format("U%03d", DataManager.userList.size() + 1);
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
