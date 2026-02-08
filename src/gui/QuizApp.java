package gui;

import javax.swing.*;

/**
 * Main class to launch the application
 */
public class QuizApp{
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
       
        // Launch login frame
        SwingUtilities.invokeLater(() -> {
            new LoginGUI();
        });
    }
}