package manager;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import database.DBConnection;
import model.Question;

/**
 * Data Access Object for Question operations
 */
public class QuestionManager {
    
    /**
     * Gets questions by difficulty level
     * @param difficulty Difficulty level
     * @param limit Number of questions
     * @return List of questions
     */
    public static List<Question> getQuestionsByDifficulty(String difficulty, int limit) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE difficulty = ? ORDER BY RAND() LIMIT ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, difficulty);
            pstmt.setInt(2, limit);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                questions.add(new Question(
                    rs.getInt("question_id"),
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_answer").charAt(0),
                    rs.getString("difficulty"),
                    rs.getString("category"),
                    rs.getInt("points")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Shuffle questions for randomness
        Collections.shuffle(questions);
        return questions;
    }
    
    /**
     * Adds a new question
     * @param question Question object
     * @return true if successful
     */
    public static boolean addQuestion(Question question) {
        String sql = "INSERT INTO questions (question_text, option_a, option_b, option_c, " +
                    "option_d, correct_answer, difficulty, category, points) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, question.getQuestionText());
            pstmt.setString(2, question.getOptionA());
            pstmt.setString(3, question.getOptionB());
            pstmt.setString(4, question.getOptionC());
            pstmt.setString(5, question.getOptionD());
            pstmt.setString(6, String.valueOf(question.getCorrectAnswer()));
            pstmt.setString(7, question.getDifficulty());
            pstmt.setString(8, question.getCategory());
            pstmt.setInt(9, question.getPoints());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Deletes a question
     * @param questionId Question ID
     * @return true if successful
     */
    public static boolean deleteQuestion(int questionId) {
        String sql = "DELETE FROM questions WHERE question_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, questionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Gets all questions
     * @return List of all questions
     */
    public static List<Question> getAllQuestions() {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions ORDER BY difficulty, question_id";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                questions.add(new Question(
                    rs.getInt("question_id"),
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_answer").charAt(0),
                    rs.getString("difficulty"),
                    rs.getString("category"),
                    rs.getInt("points")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return questions;
    }
    
    /**
     * Gets total number of questions
     * @return count of questions
     */
    public static int getTotalQuestions() {
        String sql = "SELECT COUNT(*) FROM questions";
        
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
