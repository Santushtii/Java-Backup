package gui;

import javax.swing.*;

import manager.QuestionManager;
import model.Question;
import java.awt.*;

public class AdminQuestionGUI extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextArea questionArea;
    private JTextField optionAField, optionBField, optionCField, optionDField;
    private JComboBox<String> answerCombo, difficultyCombo, categoryCombo;
    
    public AdminQuestionGUI() {
        setTitle("Add New Question");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        initComponents();
        setVisible(true);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Title
        JLabel titleLabel = new JLabel("➕ ADD NEW QUESTION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.BLUE);
        
        // Main Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Question
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Question:"), gbc);
        
        questionArea = new JTextArea(3, 40);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        JScrollPane questionScroll = new JScrollPane(questionArea);
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(questionScroll, gbc);
        
        // Options
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Option A:"), gbc);
        
        optionAField = new JTextField(30);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(optionAField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Option B:"), gbc);
        
        optionBField = new JTextField(30);
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(optionBField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Option C:"), gbc);
        
        optionCField = new JTextField(30);
        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(optionCField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Option D:"), gbc);
        
        optionDField = new JTextField(30);
        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(optionDField, gbc);
        
        // Settings
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Correct Answer:"), gbc);
        
        answerCombo = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        gbc.gridx = 1; gbc.gridy = 5;
        formPanel.add(answerCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Difficulty:"), gbc);
        
        difficultyCombo = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
        gbc.gridx = 1; gbc.gridy = 6;
        formPanel.add(difficultyCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        formPanel.add(new JLabel("Category:"), gbc);
        
        categoryCombo = new JComboBox<>(new String[]{"General Knowledge", "Higher Understanding" });
        gbc.gridx = 1; gbc.gridy = 7;
        formPanel.add(categoryCombo, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton saveButton = new JButton("Save Question");
        JButton clearButton = new JButton("Clear Form");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.setBackground(new Color(70, 130, 180));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        clearButton.setBackground(Color.LIGHT_GRAY);
        clearButton.setFont(new Font("Arial", Font.PLAIN, 14));
        
        cancelButton.setBackground(new Color(220, 20, 60));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        saveButton.addActionListener(e -> saveQuestion());
        clearButton.addActionListener(e -> clearForm());
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(cancelButton);
        
        // Add all
        add(titleLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void saveQuestion() {
        // Validation
        if (questionArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a question!");
            return;
        }
        
        if (optionAField.getText().trim().isEmpty() || optionBField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Options A and B are required!");
            return;
        }
        
        // Create question object
        int points = 10;
        String difficulty = (String) difficultyCombo.getSelectedItem();
        if (difficulty.equals("Intermediate")) points = 15;
        else if (difficulty.equals("Advanced")) points = 20;
        
        Question question = new Question(
            0,
            questionArea.getText().trim(),
            optionAField.getText().trim(),
            optionBField.getText().trim(),
            optionCField.getText().trim(),
            optionDField.getText().trim(),
            ((String) answerCombo.getSelectedItem()).charAt(0),
            difficulty,
            (String) categoryCombo.getSelectedItem(),
            points
        );
        
        // Save to database
        boolean success = QuestionManager.addQuestion(question);
        
        if (success) {
            JOptionPane.showMessageDialog(this, "Question saved successfully!");
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save question!");
        }
    }
    
    private void clearForm() {
        questionArea.setText("");
        optionAField.setText("");
        optionBField.setText("");
        optionCField.setText("");
        optionDField.setText("");
        answerCombo.setSelectedIndex(0);
        difficultyCombo.setSelectedIndex(0);
        categoryCombo.setSelectedIndex(0);
    }
}