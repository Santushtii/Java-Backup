package gui;

import javax.swing.*;

import manager.QuestionManager;
import manager.QuizManager;
import model.Question;
import model.User;

import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class QuizFrameGUI extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private User currentUser;
    private String difficulty;
    private java.util.List<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int correctAnswers = 0;
    
    private JLabel questionLabel;
    private JRadioButton optionARadio, optionBRadio, optionCRadio, optionDRadio;
    private ButtonGroup optionsGroup;
    private JButton nextButton;
    private JLabel statusLabel;
    private JLabel timerLabel;
    private JProgressBar progressBar;
    private javax.swing.Timer timer;
    private int timeRemaining = 60;
    
    public QuizFrameGUI(User user, String difficulty) {
        this.currentUser = user;
        this.difficulty = difficulty;
        
        setTitle("Quiz - " + difficulty + " Level");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        
        // Load questions
        questions = QuestionManager.getQuestionsByDifficulty(difficulty, 5);
        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions available for this level!");
            dispose();
            return;
        }
        
        Collections.shuffle(questions);
        
        initComponents();
        showQuestion();
        startTimer();
        setVisible(true);
    }
        
    private void initComponents() {
        getContentPane().setLayout(new BorderLayout());
        
        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        statusLabel = new JLabel("Question 1 of " + questions.size());
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        timerLabel = new JLabel("Time: 60s");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        timerLabel.setForeground(Color.RED);
        
        progressBar = new JProgressBar(0, questions.size());
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        
        topPanel.add(statusLabel, BorderLayout.WEST);
        topPanel.add(timerLabel, BorderLayout.EAST);
        topPanel.add(progressBar, BorderLayout.SOUTH);
        
        // Question Panel
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        questionLabel = new JLabel();
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        JScrollPane scrollPane = new JScrollPane(questionLabel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Question"));
        
        questionPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Options Panel
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        optionsPanel.setBorder(BorderFactory.createTitledBorder("Select Answer"));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        optionARadio = new JRadioButton();
        optionBRadio = new JRadioButton();
        optionCRadio = new JRadioButton();
        optionDRadio = new JRadioButton();
        
        Font radioFont = new Font("Arial", Font.PLAIN, 14);
        optionARadio.setFont(radioFont);
        optionBRadio.setFont(radioFont);
        optionCRadio.setFont(radioFont);
        optionDRadio.setFont(radioFont);
        
        optionsPanel.add(optionARadio);
        optionsPanel.add(optionBRadio);
        optionsPanel.add(optionCRadio);
        optionsPanel.add(optionDRadio);
        
        optionsGroup = new ButtonGroup();
        optionsGroup.add(optionARadio);
        optionsGroup.add(optionBRadio);
        optionsGroup.add(optionCRadio);
        optionsGroup.add(optionDRadio);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        nextButton = new JButton("Next Question");
        JButton quitButton = new JButton("Quit Quiz");
        
        nextButton.setBackground(SystemColor.inactiveCaptionText);
        nextButton.setForeground(SystemColor.inactiveCaptionText);
        nextButton.setFont(new Font("Arial", Font.BOLD, 14));
        nextButton.setPreferredSize(new Dimension(150, 35));
        
        quitButton.setBackground(SystemColor.inactiveCaptionText);
        quitButton.setForeground(SystemColor.inactiveCaptionText);
        quitButton.setFont(new Font("Arial", Font.BOLD, 14));
        quitButton.setPreferredSize(new Dimension(120, 35));
        
        buttonPanel.add(nextButton);
        buttonPanel.add(quitButton);
        
        // Add panels
        getContentPane().add(topPanel, BorderLayout.NORTH);
        getContentPane().add(questionPanel, BorderLayout.CENTER);
        getContentPane().add(optionsPanel, BorderLayout.WEST);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);
        
        // Action Listeners
        nextButton.addActionListener(e -> nextQuestion());
        quitButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to quit? Your progress will be lost.",
                "Confirm Quit", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
            }
        });
        
        // Timer
        timer = new javax.swing.Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeRemaining--;
                timerLabel.setText("Time: " + timeRemaining + "s");
                
                if (timeRemaining <= 0) {
                    timer.stop();
                    JOptionPane.showMessageDialog(QuizFrameGUI.this,
                        "Time's up! Moving to next question.");
                    nextQuestion();
                }
            }
        });
    }
    
    private void showQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            endQuiz();
            return;
        }
        
        Question question = questions.get(currentQuestionIndex);
        
        // Update status
        statusLabel.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
        progressBar.setValue(currentQuestionIndex);
        progressBar.setString((currentQuestionIndex) + "/" + questions.size() + " questions");
        
        // Reset timer
        timeRemaining = 60;
        timer.restart();
        
        // Set question
        questionLabel.setText("<html><body style='width: 400px;'>" + 
            (currentQuestionIndex + 1) + ". " + question.getQuestionText() + "</body></html>");
        
        // Set options
        optionARadio.setText("A. " + question.getOptionA());
        optionBRadio.setText("B. " + question.getOptionB());
        optionCRadio.setText("C. " + (question.getOptionC() != null ? question.getOptionC() : ""));
        optionDRadio.setText("D. " + (question.getOptionD() != null ? question.getOptionD() : ""));
        
        // Disable empty options
        optionCRadio.setEnabled(question.getOptionC() != null && !question.getOptionC().isEmpty());
        optionDRadio.setEnabled(question.getOptionD() != null && !question.getOptionD().isEmpty());
        
        // Clear selection
        optionsGroup.clearSelection();
        
        // Update button text
        if (currentQuestionIndex == questions.size() - 1) {
            nextButton.setText("Finish Quiz");
        }
    }
    
    private void nextQuestion() {
        // Check if answer is selected
        if (!optionARadio.isSelected() && !optionBRadio.isSelected() &&
            !optionCRadio.isSelected() && !optionDRadio.isSelected()) {
            JOptionPane.showMessageDialog(this,
                "Please select an answer before proceeding!",
                "No Answer Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get selected answer
        char selectedAnswer = ' ';
        if (optionARadio.isSelected()) selectedAnswer = 'A';
        else if (optionBRadio.isSelected()) selectedAnswer = 'B';
        else if (optionCRadio.isSelected()) selectedAnswer = 'C';
        else if (optionDRadio.isSelected()) selectedAnswer = 'D';
        
        // Check if correct
        Question currentQuestion = questions.get(currentQuestionIndex);
        if (currentQuestion.isCorrect(selectedAnswer)) {
            score += currentQuestion.getPoints();
            correctAnswers++;
        }
        
        // Move to next question
        currentQuestionIndex++;
        showQuestion();
    }
    
    private void endQuiz() {
        timer.stop();
        
        // Save result
        boolean saved = QuizManager.saveResult(
            currentUser.getUserId(),
            currentUser.getUsername(),
            difficulty,
            questions.size(),
            correctAnswers,
            score
        );
        
        // Show results
        new ResultsDialog(this, saved);
        dispose();
    }
    
    private void startTimer() {
        timer.start();
    }
    
    // Results Dialog Inner Class
    class ResultsDialog extends JDialog {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		public ResultsDialog(JFrame parent, boolean saved) {
            super(parent, "Quiz Results", true);
            setSize(500, 400);
            setLocationRelativeTo(parent);
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            // Title
            JLabel titleLabel = new JLabel("🎉 QUIZ COMPLETED! 🎉", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
            titleLabel.setForeground(new Color(0, 102, 204));
            
            // Results Panel
            JPanel resultsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            resultsPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
            
            resultsPanel.add(createResultLabel("Player:", currentUser.getUsername()));
            resultsPanel.add(createResultLabel("Difficulty Level:", difficulty));
            resultsPanel.add(createResultLabel("Total Questions:", String.valueOf(questions.size())));
            resultsPanel.add(createResultLabel("Correct Answers:", String.valueOf(correctAnswers)));
            resultsPanel.add(createResultLabel("Score:", score + " points"));
            
            double accuracy = (correctAnswers * 100.0) / questions.size();
            resultsPanel.add(createResultLabel("Accuracy:", String.format("%.1f%%", accuracy)));
            
            if (saved) {
                resultsPanel.add(createResultLabel("Status:", "Result saved to database"));
            } else {
                resultsPanel.add(createResultLabel("Status:", " Could not save result"));
            }
            
            // Performance message
            JTextArea messageArea = new JTextArea(getPerformanceMessage(accuracy));
            messageArea.setEditable(false);
            messageArea.setFont(new Font("Arial", Font.PLAIN, 14));
            messageArea.setBackground(getParent().getBackground());
            messageArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // Print to console
            System.out.println("[Quiz Result] " + getPerformanceMessage(accuracy));
            
            // Buttons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            JButton okButton = new JButton("OK");
            JButton viewLeaderboardButton = new JButton("View Leaderboard");
            
            okButton.setPreferredSize(new Dimension(100, 35));
            viewLeaderboardButton.setPreferredSize(new Dimension(150, 35));
            
            okButton.addActionListener(e -> dispose());
            viewLeaderboardButton.addActionListener(e -> {
                dispose();
                new LeaderboardFrameGUI();
            });
            
            buttonPanel.add(okButton);
            buttonPanel.add(viewLeaderboardButton);
            
            // Add components
            mainPanel.add(titleLabel, BorderLayout.NORTH);
            mainPanel.add(resultsPanel, BorderLayout.CENTER);
            mainPanel.add(new JScrollPane(messageArea), BorderLayout.EAST);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
            
            add(mainPanel);
            setVisible(true);
        }
        
        private JLabel createResultLabel(String label, String value) {
            JLabel resultLabel = new JLabel("<html><b>" + label + "</b> " + value + "</html>");
            resultLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            return resultLabel;
        }
        
        private String getPerformanceMessage(double accuracy) {
            int mark; // 5–1 scale

            if (accuracy >= 90) mark = 5;
            else if (accuracy >= 75) mark = 4;
            else if (accuracy >= 60) mark = 3;
            else if (accuracy >= 50) mark = 2;
            else mark = 1;

            String msg;
            switch (mark) {
                case 5 -> msg = "Outstanding!";
                case 4 -> msg = "Excellent: has a few mistakes";
                case 3 -> msg = "Good";
                case 2 -> msg = "Adequate";
                default -> msg = "Poor. Try again";
            }

            return "Mark: " + mark + "/5 - " + msg;
        }
    }
}