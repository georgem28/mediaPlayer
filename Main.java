/**
 * Main.java - Entry point for the Audio Player application
 *
 * This class simply creates the PlayerUI window and makes it visible.
 * All the GUI components and functionality are handled by PlayerUI.
 */

public class Main {
    public static void main(String[] args) {
        // Create and display the player GUI
        PlayerUI player = new PlayerUI();
        player.setVisible(true);
    }
}
