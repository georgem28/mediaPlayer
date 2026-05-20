import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * AudioPlayer.java - Handles all audio playback functionality
 *
 * This class uses javax.sound.sampled (standard Java library).
 * In V1, only .wav files are fully supported.
 * It provides two main methods: load() and play().
 * Pause uses stop() for simplicity (true pause/resume can be added in V2).
 */

public class AudioPlayer {
    private Clip clip;
    private File currentFile;

    /**
     * Loads an audio file and prepares it for playback
     *
     * @param file The audio file to load
     */
    public void load(File file) {
        try {
            // Stop any currently playing audio
            if (clip != null && clip.isRunning()) {
                clip.stop();
            }

            // Close the old clip if it exists
            if (clip != null) {
                clip.close();
            }

            // Store the file reference
            currentFile = file;

            // Open the audio file
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);

            // Create a new Clip object
            clip = AudioSystem.getClip();

            // Load the audio data into the clip
            clip.open(audioStream);

        } catch (UnsupportedAudioFileException e) {
            System.err.println("Error: This audio format is not supported. Please use .wav files in V1.");
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("Error: Could not read the audio file.");
            e.printStackTrace();
        } catch (LineUnavailableException e) {
            System.err.println("Error: Audio line is not available.");
            e.printStackTrace();
        }
    }

    /**
     * Plays the currently loaded audio file from the beginning
     */
    public void play() {
        if (clip != null) {
            clip.setFramePosition(0); // Start from the beginning
            clip.start();
        } else {
            System.out.println("No audio file loaded. Please load a file first.");
        }
    }

    /**
     * Pauses the currently playing audio
     *
     * Note: In V1, this is a simple stop() call.
     * A true pause/resume that remembers position can be added in V2.
     */
    public void pause() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }
}