import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

/**
 * PlayerUI.java - The main GUI window for the audio player
 *
 * This class creates the window, buttons, and file chooser.
 * It uses composition: it creates and manages an AudioPlayer instance internally.
 * When the user clicks buttons, PlayerUI communicates with AudioPlayer.
 */

public class PlayerUI extends JFrame {
    private AudioPlayer audioPlayer;
    private JButton openButton;
    private JButton playButton;
    private JButton pauseButton;
    private JLabel statusLabel;

    public PlayerUI() {
        // Initialize the AudioPlayer (composition)
        audioPlayer = new AudioPlayer();

        // Set up the window
        setTitle("Audio Player v1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 150);
        setLocationRelativeTo(null); // Center on screen

        // Create the main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create the button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());

        // Create the Open File button
        openButton = new JButton("Open File");
        openButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openFile();
            }
        });
        buttonPanel.add(openButton);

        // Create the Play button
        playButton = new JButton("Play");
        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                audioPlayer.play();
                updateStatus("Playing...");
            }
        });
        buttonPanel.add(playButton);

        // Create the Pause button
        pauseButton = new JButton("Pause");
        pauseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                audioPlayer.pause();
                updateStatus("Paused");
            }
        });
        buttonPanel.add(pauseButton);

        // Create the status label
        statusLabel = new JLabel("Ready");
        statusLabel.setHorizontalAlignment(JLabel.CENTER);

        // Add panels to the main panel
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);

        // Add main panel to the frame
        add(mainPanel);
    }

    /**
     * Opens a file chooser dialog for selecting an audio file.
     * Currently accepts any audio extension, but only .wav will work in V1.
     */
    private void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        // Set file filter for audio files (V1 supports .wav, but accepts others for V2 compatibility)
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Audio Files", "wav", "mp3", "m4a"));

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            audioPlayer.load(selectedFile);
            updateStatus("Loaded: " + selectedFile.getName());
        }
    }

    /**
     * Updates the status label to show the current player state
     */
    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
}
