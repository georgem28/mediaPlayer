import javax.swing.*;
import java.io.File;

public class Main {
    private AudioPlayer audioPlayer;
    private PlayerUI ui;

    public Main() {
        // Instantiate decoupled functional layers
        audioPlayer = new AudioPlayer();
        ui = new PlayerUI();

        // Connect Interactive Action Listeners across class layers
        ui.openButton.addActionListener(e -> handleOpenFile());
        ui.playButton.addActionListener(e -> handlePlay());
        ui.pauseButton.addActionListener(e -> handlePause());

        // Make window layout visible
        ui.setVisible(true);
    }

    private void handleOpenFile() {
        JFileChooser fileChooser = new JFileChooser();
        // FIXED: Using correct swing package filter
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Audio Files", "wav"));

        if (fileChooser.showOpenDialog(ui) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            audioPlayer.load(selectedFile);
            ui.updateStatus("Loaded: " + audioPlayer.getFileName());
        }
    }

    private void handlePlay() {
        if (!audioPlayer.isFileLoaded()) {
            ui.updateStatus("Error: No file loaded!");
            return;
        }

        // Pull active parameters safely from the verified UI components
        float speed = ui.speedSlider.getValue() / 100.0f;
        String effect = (String) ui.effectComboBox.getSelectedItem();
        int strength = ui.strengthSlider.getValue();

        String statusMessage = "Playing: " + String.format("%.2fx", speed) + " | " + effect + " @ " + strength + "%";
        ui.updateStatus(statusMessage);
        System.out.println("[DIAGNOSTIC] Main reading UI values: " + statusMessage);

        // Spin heavy audio parsing out onto a background worker thread
        new Thread(() -> {
            try {
                audioPlayer.play(speed, effect, strength);
            } catch (Exception ex) {
                ui.updateStatus("Audio Pipeline Execution Error!");
                ex.printStackTrace();
            }
        }, "Audio Thread").start();
    }

    private void handlePause() {
        audioPlayer.pause();
        ui.updateStatus("Paused");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}