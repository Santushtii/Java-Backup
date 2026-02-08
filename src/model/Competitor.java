package model;
/*
 * Final Coursework: Object Oriented Design and Programming
 * Student Name: Santushti Lamichhane
 * Student ID: 2462325
 */

import java.util.Arrays;


/*
 * Represents a competitor 
 * Part 1: Stores ID, name, level and extra attributes 
 * Part 2: Stores scores 
 */
public class Competitor {
    private int competitorID;
    private Name name;
    private String level; // Levels: beginner, intermediate, advanced
    private int age;      // Extra attribute 
    
    private int[] scores; // Array of scores: Part 2

    /**
     * Constructor for creating a competitor with scores.
     * 
     * @param competitorID unique ID
     * @param Name First and last names of the competitor
     * @param level The competition level (Beginner/Intermediate/Advanced)
     * @param country The competitor's country
     * @param age The competitor's age
     * @param scores Array of 5 integer scores
     */ 
    public Competitor(int competitorID, Name name, String level, int age, int[] scores) {
        this.competitorID = competitorID;
        this.name = name;
        this.level = level;
        this.age = age;
        this.scores=scores;

    }
    
    /**
     * Returns total score of the competitor
     * Part 1: returned a fixed value of 5.
     * Part 2: returns average scores based on the level
     */
    public double getOverallScore() {

        if (scores == null || scores.length != 5) {
            return 0.0;
        }

        switch (level.toLowerCase()) {
            case "beginner":
                // Average of top 1 score
                return averageOfTopNScores(1);

            case "intermediate":
                // Weighted average
                return weightedAverageScore();

            case "advanced":
                // Average excluding highest and lowest
                return averageWithoutExtremes();

            default:
                return simpleAverage();
        }
    }
    
    /** 
     * Average of top n scores
     * For beginner's level
     * Reward best performance
     */
    private double averageOfTopNScores(int n) {
        int[] sorted = Arrays.copyOf(scores, scores.length);
        Arrays.sort(sorted);

        double sum = 0;
        for (int i = sorted.length - 1; i >= sorted.length - n; i--) {
            sum += sorted[i];
        }
        return sum / n;
    }
    
    /** 
     * Weighted average of scores
     * For intermediate level
     * Based on latter performances
     */
    private double weightedAverageScore() {
        double[] weights = {0.1, 0.15, 0.2, 0.25, 0.3};
        double sum = 0;

        for (int i = 0; i < scores.length; i++) {
            sum += scores[i] * weights[i];
        }
        return sum;
    }
    
    /** 
     * Average: highest and lowest
     * For advanced level
     * Based on consistency
     */
    private double averageWithoutExtremes() {
        int[] sorted = Arrays.copyOf(scores, scores.length);
        Arrays.sort(sorted);

        double sum = 0;
        for (int i = 1; i < sorted.length - 1; i++) {
            sum += sorted[i];
        }
        return sum / (sorted.length - 2);
    }
    
    // simple average in case of fallback
    private double simpleAverage() {
        double sum = 0;
        for (int s : scores) {
            sum += s;
        }
        return sum / scores.length;
    }
   
    // Set a method containing all the details of the competitor 
    public String getFullDetails() {
        return "Competitor number " + competitorID +
               ", name " + name.getFullName() +
               ", age " + age +
               ", level " + level +
               ", overall score " + getOverallScore();
    }
    
    // Set a method 
    public String getShortDetails() {
        return "CN " + competitorID +
               " (" + name.getInitials() + 
               ") has overall score " + getOverallScore();
    }
    
    public int[] getScoreArray() {
        return scores;
    }
    

    // Main method: Object creation
    public static void main(String[] args) {
        Name n = new Name("Santushti", "Lamichhane");
        // Manually enter scores
        int[] scores= {1,5,4,4,3};
        Competitor c = new Competitor(200, n, "Beginner", 20, scores);
        System.out.println(c.getFullDetails());
        System.out.println(c.getShortDetails());
    }
}
   
