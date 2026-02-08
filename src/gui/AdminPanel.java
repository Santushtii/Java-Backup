package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import manager.QuestionManager;
import manager.UserManager;
import model.Question;
import model.User;

import java.awt.*;
import java.util.List;

public class AdminPanel extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private User currentAdmin;
    private JTabbedPane tabbedPane;
    
    public AdminPanel(User admin) {
        this.currentAdmin = admin;
        setTitle("Admin Panel - " + admin.getUsername());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        
        initComponents();
        setVisible(true);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel(" ADMINISTRATOR PANEL");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.RED);
        titlePanel.add(titleLabel);
        
        // Tabbed Pane
        tabbedPane = new JTabbedPane();
        
        // Tab 1: Manage Questions
        tabbedPane.addTab("Manage Questions", createQuestionsTab());
        
        // Tab 2: View All Reports
        tabbedPane.addTab("View Reports", createReportsTab());
        
        // Tab 3: Statistics
        tabbedPane.addTab("Statistics", createStatisticsTab());
        
        // Tab 4: Manage Users
        tabbedPane.addTab("Manage Users", createUsersTab());
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        JButton backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            dispose();
            new DashboardGUI(currentAdmin);
        });
        
        buttonPanel.add(backButton);
        
        // Add components
        add(titlePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createQuestionsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton addButton = new JButton(" Add New Question");
        JButton refreshButton = new JButton("Refresh");
        JButton deleteButton = new JButton("Delete Selected");
        
        addButton.addActionListener(e -> new AdminQuestionGUI());
        refreshButton.addActionListener(e -> refreshQuestionsTable());
        deleteButton.addActionListener(e -> deleteSelectedQuestion());
        
        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        
        // Table
        String[] columns = {"ID", "Question", "Difficulty", "Category", "Answer", "Points"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable questionsTable = new JTable(model);
        questionsTable.setRowHeight(25);
        loadQuestionsTable(model);
        
        JScrollPane scrollPane = new JScrollPane(questionsTable);
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createReportsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Table
        String[] columns = {"ID", "Username", "Difficulty", "Score", "Correct", "Total", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        JTable reportsTable = new JTable(model);
        loadAllReports(model);
        
        JScrollPane scrollPane = new JScrollPane(reportsTable);
        
        panel.add(new JLabel("All Quiz Reports", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatisticsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JTextArea statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statsArea.setText(getSystemStatistics());
        
        JScrollPane scrollPane = new JScrollPane(statsArea);
        
        panel.add(new JLabel("System Statistics", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createUsersTab() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Table
        String[] columns = {"ID", "Username", "Email", "Type", "Registration Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        JTable usersTable = new JTable(model);
        loadUsersTable(model);
        
        JScrollPane scrollPane = new JScrollPane(usersTable);
        
        panel.add(new JLabel("All Users", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadQuestionsTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Question> questions = QuestionManager.getAllQuestions();
        
        for (Question q : questions) {
            String questionText = q.getQuestionText();
            if (questionText.length() > 50) {
                questionText = questionText.substring(0, 47) + "...";
            }
            
            model.addRow(new Object[]{
                q.getQuestionId(),
                questionText,
                q.getDifficulty(),
                q.getCategory() != null ? q.getCategory() : "General",
                q.getCorrectAnswer(),
                q.getPoints()
            });
        }
    }
    
    private void loadAllReports(DefaultTableModel model) {
        model.setRowCount(0);
        // Load all quiz results
        // Implementation depends on your QuizDAO.getAllResults() method
    }
    
    private void loadUsersTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<User> users = UserManager.getAllUsers();
        
        for (User user : users) {
            model.addRow(new Object[]{
                user.getUserId(),
                user.getUsername(),
                user.getEmail() != null ? user.getEmail() : "N/A",
                user.isAdmin() ? "Admin" : "Player",
                "N/A" // You can add registration date to User model
            });
        }
    }
    
    private String getSystemStatistics() {
        StringBuilder stats = new StringBuilder();
        stats.append("=== SYSTEM STATISTICS ===\n\n");
        
        int totalUsers = UserManager.getAllUsers().size();
        int totalAdmins = (int) UserManager.getAllUsers().stream()
            .filter(User::isAdmin).count();
        
        stats.append("Users:\n");
        stats.append("  Total Users: ").append(totalUsers).append("\n");
        stats.append("  Administrators: ").append(totalAdmins).append("\n");
        stats.append("  Regular Players: ").append(totalUsers - totalAdmins).append("\n\n");
        
        stats.append("Questions:\n");
        List<Question> questions = QuestionManager.getAllQuestions();
        stats.append("  Total Questions: ").append(questions.size()).append("\n");
        
        // Count by difficulty
        long beginnerCount = questions.stream().filter(q -> q.getDifficulty().equals("Beginner")).count();
        long intermediateCount = questions.stream().filter(q -> q.getDifficulty().equals("Intermediate")).count();
        long advancedCount = questions.stream().filter(q -> q.getDifficulty().equals("Advanced")).count();
        
        stats.append("  Beginner: ").append(beginnerCount).append("\n");
        stats.append("  Intermediate: ").append(intermediateCount).append("\n");
        stats.append("  Advanced: ").append(advancedCount).append("\n\n");
        
        stats.append("Quiz Attempts:\n");
        // Add quiz attempt statistics here
        
        return stats.toString();
    }
    
    private void refreshQuestionsTable() {
        JPanel questionsTab = (JPanel) tabbedPane.getComponentAt(0);
        JScrollPane scrollPane = (JScrollPane) questionsTab.getComponent(1);
        JTable table = (JTable) scrollPane.getViewport().getView();
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadQuestionsTable(model);
    }
    
    private void deleteSelectedQuestion() {
        JPanel questionsTab = (JPanel) tabbedPane.getComponentAt(0);
        JScrollPane scrollPane = (JScrollPane) questionsTab.getComponent(1);
        JTable table = (JTable) scrollPane.getViewport().getView();
        
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a question to delete!");
            return;
        }
        
        int questionId = (int) table.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this question?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = QuestionManager.deleteQuestion(questionId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Question deleted successfully!");
                refreshQuestionsTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete question!");
            }
        }
    }
}