package model;

import java.sql.Timestamp;

/**
 * Represents a quiz attempt result
 */
public class QuizResult {
    private int resultId;
    private int userId;
    private String username;
    private String difficulty;
    private int totalQuestions;
    private int correctAnswers;
    private int score;
    private Timestamp completionTime;
    
    public QuizResult(int resultId, int userId, String username, String difficulty,
                     int totalQuestions, int correctAnswers, int score, Timestamp completionTime) {
        this.resultId = resultId;
        this.userId = userId;
        this.username = username;
        this.difficulty = difficulty;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.score = score;
        this.completionTime = completionTime;
    }
    
    // Getters
    public int getResultId() { return resultId; }
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getDifficulty() { return difficulty; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getCorrectAnswers() { return correctAnswers; }
    public int getScore() { return score; }
    public Timestamp getCompletionTime() { return completionTime; }
    
    /**
     * Calculates accuracy percentage
     * @return accuracy percentage
     */
    public double getAccuracy() {
        if (totalQuestions == 0) return 0;
        return (correctAnswers * 100.0) / totalQuestions;
    }
}
