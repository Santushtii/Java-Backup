package manager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.QuizResult;

/**
 * Data Access Object for Quiz operations
 */
public class QuizManager {
    
    /**
     * Saves quiz result
     * @param userId User ID
     * @param username Username
     * @param difficulty Difficulty level
     * @param totalQuestions Total questions
     * @param correctAnswers Correct answers
     * @param score Total score
     * @return true if successful
     */
    public static boolean saveResult(int userId, String username, String difficulty,
                                    int totalQuestions, int correctAnswers, int score) {
        String sql = "INSERT INTO quiz_results (user_id, username, difficulty, " +
                    "total_questions, correct_answers, score) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setString(2, username);
            pstmt.setString(3, difficulty);
            pstmt.setInt(4, totalQuestions);
            pstmt.setInt(5, correctAnswers);
            pstmt.setInt(6, score);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Gets leaderboard for a difficulty level
     * @param difficulty Difficulty level
     * @return List of results
     */
    public static List<QuizResult> getLeaderboard(String difficulty) {
        List<QuizResult> results = new ArrayList<>();
        String sql = "SELECT * FROM quiz_results WHERE difficulty = ? " +
                    "ORDER BY score DESC, correct_answers DESC LIMIT 10";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, difficulty);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                results.add(new QuizResult(
                    rs.getInt("result_id"),
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("difficulty"),
                    rs.getInt("total_questions"),
                    rs.getInt("correct_answers"),
                    rs.getInt("score"),
                    rs.getTimestamp("completion_time")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }
    
    /**
     * Gets user's quiz history
     * @param userId User ID
     * @return List of user's results
     */
    public static List<QuizResult> getUserHistory(int userId) {
        List<QuizResult> results = new ArrayList<>();
        String sql = "SELECT * FROM quiz_results WHERE user_id = ? ORDER BY completion_time DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                results.add(new QuizResult(
                    rs.getInt("result_id"),
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("difficulty"),
                    rs.getInt("total_questions"),
                    rs.getInt("correct_answers"),
                    rs.getInt("score"),
                    rs.getTimestamp("completion_time")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }
    
    /**
     * Gets highest score for each difficulty level
     * @return Array of highest scores [Beginner, Intermediate, Advanced]
     */
    public static int[] getHighestScores() {
        int[] highestScores = new int[3];
        String[] difficulties = {"Beginner", "Intermediate", "Advanced"};
        
        for (int i = 0; i < difficulties.length; i++) {
            String sql = "SELECT MAX(score) FROM quiz_results WHERE difficulty = ?";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, difficulties[i]);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    highestScores[i] = rs.getInt(1);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return highestScores;
    }
    
    /**
     * Gets total quiz attempts
     * @return count of quiz attempts
     */
    public static int getTotalAttempts() {
        String sql = "SELECT COUNT(*) FROM quiz_results";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}