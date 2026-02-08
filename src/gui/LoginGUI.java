package gui;

import javax.swing.*;

import manager.UserManager;
import model.User;

import java.awt.*;

public class LoginGUI extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;
    private static User currentUser;
    
    public LoginGUI() {
        setTitle("Quiz Application - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        
        initComponents();
        setVisible(true);
        
    }
    
    private void initComponents() {
        
        // Login Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBounds(68, 59, 273, 139);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel userLabel = new JLabel("Username:");
        addToForm(formPanel, userLabel, 0, 0, new Insets(10, 10, 10, 10));

        usernameField = new JTextField(15);
        addToForm(formPanel, usernameField, 1, 0, new Insets(10, 10, 10, 10));

        JLabel passLabel = new JLabel("Password:");
        addToForm(formPanel, passLabel, 0, 1, new Insets(10, 10, 10, 10));

        passwordField = new JPasswordField(15);
        addToForm(formPanel, passwordField, 1, 1, new Insets(10, 10, 10, 10));

        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBounds(0, 0, 0, 0);
        
        JLabel hintLabel = new JLabel("Default Admin: admin/admin123", SwingConstants.CENTER);
        hintLabel.setBounds(0, 250, 386, 13);
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        hintLabel.setForeground(Color.GRAY);
        getContentPane().setLayout(null);
        getContentPane().add(formPanel);
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        GridBagConstraints gbc_titlePanel = new GridBagConstraints();
        gbc_titlePanel.gridx = 0;
        gbc_titlePanel.gridy = 2;
        formPanel.add(titlePanel, gbc_titlePanel);
        getContentPane().add(buttonPanel);
        getContentPane().add(hintLabel);
        JLabel titleLabel = new JLabel("QUIZ APPLICATION");
        titleLabel.setBounds(78, 24, 187, 24);
        getContentPane().add(titleLabel);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));
        
        loginButton = new JButton("Login");
        loginButton.setBounds(109, 209, 71, 25);
        getContentPane().add(loginButton);
        
        loginButton.setBackground(Color.DARK_GRAY);
        loginButton.setForeground(Color.DARK_GRAY);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Event Listeners
        loginButton.addActionListener(e -> login());
        
        // Enter key to login
        getRootPane().setDefaultButton(loginButton);
        registerButton = new JButton("Register");
        registerButton.setBounds(190, 209, 89, 25);
        getContentPane().add(registerButton);
        
        registerButton.setBackground(Color.DARK_GRAY);
        registerButton.setForeground(Color.DARK_GRAY);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.addActionListener(e -> showRegistrationDialog());
    }
    
    private void addToForm(JPanel panel, Component comp, int x, int y, Insets insets) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.insets = insets;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(comp, gbc);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            String msg = "Please enter both username and password";

            JOptionPane.showMessageDialog(this,
                msg,
                "Input Required",
                JOptionPane.WARNING_MESSAGE);
            
            //Console message
            System.out.println("[LOGIN WARNING] " + msg);
            return;
        }
        
        currentUser = UserManager.authenticate(username, password);
        
        if (currentUser != null) {
            String msg = "Welcome, " + currentUser.getUsername() +
            		(currentUser.isAdmin() ? " (Administrator)" : "");

            JOptionPane.showMessageDialog(this,
                msg,
                "Login Successful",
                JOptionPane.INFORMATION_MESSAGE);
            
            //Login Success message in the console
            System.out.println("[LOGIN SUCCESS] " + msg);
            
            dispose();
            new DashboardGUI(currentUser);
            
        } else {
        	String msg = "Invalid username or password";

            JOptionPane.showMessageDialog(this,
                msg,
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);

            System.out.println("[LOGIN ERROR] " + msg);
        }
    }
    
    private void showRegistrationDialog() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField emailField = new JTextField();
        JCheckBox adminCheckbox = new JCheckBox("Register as Administrator");
        
        Object[] message = {
            "Username:", usernameField,
            "Password:", passwordField,
            "Email:", emailField,
            adminCheckbox
        };
        
        int option = JOptionPane.showConfirmDialog(this, 
            message, "Register New Account", 
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String email = emailField.getText().trim();
            boolean isAdmin = adminCheckbox.isSelected();
            
            if (username.isEmpty() || password.isEmpty()) {
                String msg = "Username and password are required";
                JOptionPane.showMessageDialog(this, msg, "Registration Failed", JOptionPane.ERROR_MESSAGE);
                System.out.println("[Registration Error] " + msg);
                return;
            }
            
            // Validate email
            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address",
                    "Invalid Email",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (isAdmin) {
                String adminCode = JOptionPane.showInputDialog(this,
                    "Enter admin authorization code:", 
                    "Admin Verification", 
                    JOptionPane.QUESTION_MESSAGE);
                
                if (!"ADMIN123".equals(adminCode)) {
                    JOptionPane.showMessageDialog(this,
                        "Invalid admin code. Registration as admin failed.",
                        "Access Denied",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            boolean success = UserManager.registerUser(username, password, email, isAdmin);
            
            if (success) {
                String msg = "Registration successful! You can now login.";
                JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
                System.out.println("[Registration Success] " + msg);
            } else {
            	String msg = "Registration failed. Username may already exist.";
            	JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
            	System.out.println("[Registration Error] " + msg);
            }
        }
    }
    
    // Email validation method using regex
    private boolean isValidEmail(String email) {
        String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return email.matches(emailRegex);
    }
    
    public static User getCurrentUser() {
        return currentUser;
    }
}