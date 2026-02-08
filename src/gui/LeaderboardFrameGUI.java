package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import manager.QuizManager;
import model.QuizResult;

import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class LeaderboardFrameGUI extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTable leaderboardTable;
    private JComboBox<String> difficultyCombo;
    private JLabel topScoreLabel, avgScoreLabel, totalPlayersLabel;
    
    public LeaderboardFrameGUI() {
        setTitle("Quiz Leaderboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        
        initComponents();
        loadLeaderboard("Beginner");
        setVisible(true);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("🏆 LEADERBOARD");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(255, 140, 0));
        titlePanel.add(titleLabel);
        
        // Control Panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel difficultyLabel = new JLabel("Select Difficulty:");
        difficultyLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        difficultyCombo = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
        difficultyCombo.addActionListener(e -> {
            String selected = (String) difficultyCombo.getSelectedItem();
            loadLeaderboard(selected);
        });
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            String selected = (String) difficultyCombo.getSelectedItem();
            loadLeaderboard(selected);
        });
        
        controlPanel.add(difficultyLabel);
        controlPanel.add(difficultyCombo);
        controlPanel.add(refreshButton);
        
        // Table
        String[] columns = {"Rank", "Username", "Score", "Correct", "Total", "Accuracy", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0 || column == 2 || column == 3 || column == 4) {
                    return Integer.class;
                } else if (column == 5) {
                    return Double.class;
                }
                return String.class;
            }
        };
        
        leaderboardTable = new JTable(model);
        leaderboardTable.setRowHeight(30);
        leaderboardTable.setFont(new Font("Arial", Font.PLAIN, 12));
        leaderboardTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Center align
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < 7; i++) {
            if (i != 1 && i != 6) {
                leaderboardTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
        
        // Percentage renderer
        leaderboardTable.getColumnModel().getColumn(5).setCellRenderer(new PercentageRenderer());
        
        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        
        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        topScoreLabel = new JLabel("🏅 Top Score: --", SwingConstants.CENTER);
        avgScoreLabel = new JLabel("📊 Avg Score: --", SwingConstants.CENTER);
        totalPlayersLabel = new JLabel("👥 Total Players: --", SwingConstants.CENTER);
        
        topScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        avgScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalPlayersLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        topScoreLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        avgScoreLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        totalPlayersLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        
        statsPanel.add(topScoreLabel);
        statsPanel.add(avgScoreLabel);
        statsPanel.add(totalPlayersLabel);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(closeButton);
        
        // Add components
        add(titlePanel, BorderLayout.NORTH);
        add(controlPanel, BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.SOUTH);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadLeaderboard(String difficulty) {
        DefaultTableModel model = (DefaultTableModel) leaderboardTable.getModel();
        model.setRowCount(0);
        
        List<QuizResult> results = QuizManager.getLeaderboard(difficulty);
        
        int rank = 1;
        int totalScore = 0;
        int topScore = 0;
        
        for (QuizResult result : results) {
            double accuracy = result.getAccuracy();
            
            model.addRow(new Object[]{
                rank,
                result.getUsername(),
                result.getScore(),
                result.getCorrectAnswers(),
                result.getTotalQuestions(),
                accuracy,
                result.getCompletionTime().toString().substring(0, 19)
            });
            
            totalScore += result.getScore();
            if (rank == 1) {
                topScore = result.getScore();
            }
            
            rank++;
        }
        
        // Update stats
        topScoreLabel.setText("🏅 Top Score: " + (results.isEmpty() ? "--" : topScore));
        avgScoreLabel.setText("📊 Avg Score: " + 
            (results.isEmpty() ? "--" : String.format("%.1f", (double)totalScore/results.size())));
        totalPlayersLabel.setText("👥 Total Players: " + results.size());
    }
    
    // Percentage Renderer
    class PercentageRenderer extends DefaultTableCellRenderer {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		public PercentageRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
        }
        
        @Override
        protected void setValue(Object value) {
            if (value instanceof Double) {
                setText(String.format("%.1f%%", (Double)value));
            } else {
                super.setValue(value);
            }
        }
    }
}