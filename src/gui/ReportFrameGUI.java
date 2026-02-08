package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import manager.QuizManager;
import model.QuizResult;
import model.User;

import java.awt.*;
import java.util.List;

public class ReportFrameGUI extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private User currentUser;
    private JTable reportTable;
    private JLabel statsLabel;
    
    public ReportFrameGUI(User user) {
        this.currentUser = user;
        setTitle("My Quiz Reports - " + user.getUsername());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        
        initComponents();
        loadReports();
        setVisible(true);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("📊 MY QUIZ REPORTS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 102, 204));
        titlePanel.add(titleLabel);
        
        // Table
        String[] columns = {"Date", "Difficulty", "Score", "Correct", "Total", "Accuracy"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 2 || column == 3 || column == 4) {
                    return Integer.class;
                } else if (column == 5) {
                    return Double.class;
                }
                return String.class;
            }
        };
        
        reportTable = new JTable(model);
        reportTable.setRowHeight(30);
        reportTable.setFont(new Font("Arial", Font.PLAIN, 12));
        reportTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(reportTable);
        
        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Your Statistics"));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        statsLabel = new JLabel("Loading statistics...");
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");
        
        refreshButton.addActionListener(e -> loadReports());
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);
        
        // Add components
        add(titlePanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.SOUTH);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadReports() {
        DefaultTableModel model = (DefaultTableModel) reportTable.getModel();
        model.setRowCount(0);
        
        List<QuizResult> results = QuizManager.getUserHistory(currentUser.getUserId());
        
        if (results.isEmpty()) {
            model.addRow(new Object[]{"No quiz attempts found", "", "", "", "", ""});
            statsLabel.setText("No quiz attempts yet. Take a quiz to see your statistics!");
            return;
        }
        
        int totalScore = 0;
        int totalCorrect = 0;
        int totalQuestions = 0;
        int beginnerAttempts = 0, intermediateAttempts = 0, advancedAttempts = 0;
        int highestScore = 0;
        
        for (QuizResult result : results) {
            double accuracy = result.getAccuracy();
            
            model.addRow(new Object[]{
                result.getCompletionTime().toString().substring(0, 19),
                result.getDifficulty(),
                result.getScore(),
                result.getCorrectAnswers(),
                result.getTotalQuestions(),
                accuracy
            });
            
            totalScore += result.getScore();
            totalCorrect += result.getCorrectAnswers();
            totalQuestions += result.getTotalQuestions();
            
            if (result.getScore() > highestScore) {
                highestScore = result.getScore();
            }
            
            switch (result.getDifficulty()) {
                case "Beginner": beginnerAttempts++; break;
                case "Intermediate": intermediateAttempts++; break;
                case "Advanced": advancedAttempts++; break;
            }
        }
        
        // Calculate statistics
        double overallAccuracy = (totalCorrect * 100.0) / totalQuestions;
        double averageScore = (double) totalScore / results.size();
        
        // Update stats label
        String statsText = String.format(
            "<html>" +
            "<b>Total Attempts:</b> %d<br>" +
            "<b>Highest Score:</b> %d<br>" +
            "<b>Average Score:</b> %.1f<br>" +
            "<b>Overall Accuracy:</b> %.1f%%<br>" +
            "<b>Attempts by Level:</b> Beginner: %d, Intermediate: %d, Advanced: %d" +
            "</html>",
            results.size(),
            highestScore,
            averageScore,
            overallAccuracy,
            beginnerAttempts,
            intermediateAttempts,
            advancedAttempts
        );
        
        statsLabel.setText(statsText);
    }
}
