package model;

/**
 * Represents a user (player or admin)
 */
public class User {
    private int userId;
    private String username;
    private String email;
    private boolean isAdmin;
    
    public User(int userId, String username, String email, boolean isAdmin) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.isAdmin = isAdmin;
    }
    
    // Getters
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public boolean isAdmin() { return isAdmin; }
    
    // Setters
    public void setAdmin(boolean isAdmin) { this.isAdmin = isAdmin; }
    
    @Override
    public String toString() {
        return username + (isAdmin ? " (Admin)" : " (Player)");
    }
}
