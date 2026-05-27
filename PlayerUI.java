import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;

public class PlayerUI extends JFrame {
    // Public fields so Main can access them directly without duplication
    public JButton openButton;
    public JButton playButton;
    public JButton pauseButton;
    public JSlider speedSlider;
    public JSlider strengthSlider;
    public JComboBox<String> effectComboBox;

    private JLabel speedLabel;
    private JLabel strengthLabel;
    private JLabel statusLabel;

    public PlayerUI() {
        setTitle("Modular Audio Workspace");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 350);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Control Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        openButton = new JButton("Open File");
        playButton = new JButton("Play");
        pauseButton = new JButton("Pause");
        buttonPanel.add(openButton);
        buttonPanel.add(playButton);
        buttonPanel.add(pauseButton);

        // 2. Speed Slider Layout (FIXED: No 'JSlider' keyword here)
        JPanel speedPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        speedLabel = new JLabel("Speed: 1.00x");
        speedSlider = new JSlider(50, 200, 100);
        speedSlider.setMajorTickSpacing(50);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);
        speedSlider.setPreferredSize(new Dimension(300, 50));

        speedSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                float val = speedSlider.getValue() / 100.0f;
                speedLabel.setText(String.format("Speed: %.2fx", val));
            }
        });
        speedPanel.add(speedLabel);
        speedPanel.add(speedSlider);

        // 3. Selection Menu (FIXED: No 'JComboBox' keyword here)
        JPanel effectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        effectComboBox = new JComboBox<>(new String[]{"None", "Echo", "Reverb", "Filter", "Wash", "Roll"});
        effectPanel.add(new JLabel("Effect:"));
        effectPanel.add(effectComboBox);

        // 4. Intensity Slider Layout (FIXED: No 'JSlider' keyword here)
        JPanel strengthPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        strengthLabel = new JLabel("Strength: 0%");
        strengthSlider = new JSlider(0, 100, 0);
        strengthSlider.setMajorTickSpacing(20);
        strengthSlider.setPaintTicks(true);
        strengthSlider.setPaintLabels(true);
        strengthSlider.setPreferredSize(new Dimension(300, 50));

        strengthSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                strengthLabel.setText("Strength: " + strengthSlider.getValue() + "%");
            }
        });
        strengthPanel.add(strengthLabel);
        strengthPanel.add(strengthSlider);

        // 5. Assemble layouts cleanly into center panel
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(buttonPanel);
        centerPanel.add(speedPanel);
        centerPanel.add(effectPanel);
        centerPanel.add(strengthPanel);

        // 6. Set up bottom status indicator label
        statusLabel = new JLabel("Status: System Ready");
        statusLabel.setHorizontalAlignment(JLabel.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    public void updateStatus(String msg) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(msg));
    }
}