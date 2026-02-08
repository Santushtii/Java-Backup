package model;

// Build Name Class
public class Name {
// Create variables for first and last name
    private String firstName;
    private String lastName;
   
    /**
     * Returns first and last names
     * 
     * Constructor for creating a competitor with scores.
     * @param firstName Stores first name 
     * @param lastName Stores last name
     */
    public Name(String first, String last) {
        this.firstName = first;
        this.lastName = last;
    }
    
    // Getters and Setters
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getInitials() {
        return "" + firstName.charAt(0) + lastName.charAt(0);
    }
}

