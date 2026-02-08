package model;

/**
 * Represents a quiz question
 */
public class Question {
    private int questionId;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private char correctAnswer;
    private String difficulty;
    private String category;
    private int points;
    
    public Question(int questionId, String questionText, String optionA, String optionB, 
                   String optionC, String optionD, char correctAnswer, 
                   String difficulty, String category, int points) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
        this.difficulty = difficulty;
        this.category = category;
        this.points = points;
    }
    
    // Getters
    public int getQuestionId() { return questionId; }
    public String getQuestionText() { return questionText; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public char getCorrectAnswer() { return correctAnswer; }
    public String getDifficulty() { return difficulty; }
    public String getCategory() { return category; }
    public int getPoints() { return points; }
    
    /**
     * Checks if the answer is correct
     * @param answer User's answer
     * @return true if correct
     */
    public boolean isCorrect(char answer) {
        return Character.toUpperCase(answer) == Character.toUpperCase(correctAnswer);
    }
}