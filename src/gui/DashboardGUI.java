package gui;

import javax.swing.*;

import model.User;

import java.awt.*;

public class DashboardGUI extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private User currentUser;
    
    public DashboardGUI(User user) {
        this.currentUser = user;
        setTitle("Quiz Dashboard - " + user.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        
        initComponents();
        setVisible(true);
    }
    
    
    private void initComponents() {
        getContentPane().setLayout(new BorderLayout());
        
        // Welcome Panel
        JPanel welcomePanel = new JPanel();
        String welcomeText = "Welcome, " + currentUser.getUsername();
        if (currentUser.isAdmin()) {
            welcomeText += " (Administrator)";
        }
        
        JLabel welcomeLabel = new JLabel(welcomeText);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(currentUser.isAdmin() ? Color.RED : Color.BLUE);
        welcomePanel.add(welcomeLabel);
        
        // Main Menu Panel
        JPanel menuPanel = new JPanel(new GridLayout(4, 1, 15, 15));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        // Quiz Button
        JButton quizButton = new JButton("Take Quiz");
        quizButton.setFont(new Font("Arial", Font.BOLD, 16));
        quizButton.setBackground(new Color(102, 102, 102));
        quizButton.setForeground(Color.DARK_GRAY);
        
        // Leaderboard Button
        JButton leaderboardButton = new JButton("View Leaderboard");
        leaderboardButton.setFont(new Font("Arial", Font.BOLD, 16));
        leaderboardButton.setBackground(new Color(102, 102, 102));
        leaderboardButton.setForeground(new Color(51, 0, 0));
        
        // Admin Panel Button (only for admins)
        JButton adminButton = null;
        if (currentUser.isAdmin()) {
            adminButton = new JButton(" Admin Panel");
            adminButton.setFont(new Font("Arial", Font.BOLD, 16));
            adminButton.setBackground(new Color(178, 34, 34));
            adminButton.setForeground(Color.DARK_GRAY);
            menuPanel.add(adminButton);
        }
        
        // Reports Button
        JButton reportsButton = new JButton(" View My Reports");
        reportsButton.setBackground(Color.DARK_GRAY);
        reportsButton.setFont(new Font("Arial", Font.BOLD, 16));
        reportsButton.setForeground(new Color(102, 0, 102));
        
        // Logout Button
        JButton logoutButton = new JButton(" Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 16));
        logoutButton.setBackground(Color.DARK_GRAY);
        logoutButton.setForeground(new Color(128, 0, 0));
        
        // Add buttons to menu panel
        menuPanel.add(quizButton);
        menuPanel.add(leaderboardButton);
        menuPanel.add(reportsButton);
        if (currentUser.isAdmin()) menuPanel.add(adminButton);
        menuPanel.add(logoutButton);
        
        // Action Listeners
        if (!currentUser.isAdmin()) {
        quizButton.addActionListener(e -> {
        	// Open difficulty selection dialog
            String[] difficulties = {"Beginner", "Intermediate", "Advanced"};
            String difficulty = (String) JOptionPane.showInputDialog(
                DashboardGUI.this,
                "Select difficulty level:",
                "Choose Quiz Difficulty",
                JOptionPane.QUESTION_MESSAGE,
                null,
                difficulties,
                difficulties[0]
            );
            
            if (difficulty != null) {
                // Dispose current dashboard
                dispose();
                // Open QuizFrameGUI with selected difficulty
                new QuizFrameGUI(currentUser, difficulty);
            }
        });
        }
        
        leaderboardButton.addActionListener(e -> {
            new LeaderboardFrameGUI();
        });
        
        reportsButton.addActionListener(e -> {
            new ReportFrameGUI(currentUser);
        });
        
        if (currentUser.isAdmin()) {
            adminButton.addActionListener(e -> {
                new AdminPanel(currentUser);
                
            });
        }
        
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginGUI();
            }
        });
        
        // Add panels
        getContentPane().add(welcomePanel, BorderLayout.NORTH);
        getContentPane().add(menuPanel, BorderLayout.CENTER);
    }
}