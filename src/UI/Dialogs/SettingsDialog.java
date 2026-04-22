package UI.Dialogs;

import Managers.SettingsManager;
import UI.Components.GameButton;
import UI.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class SettingsDialog extends JDialog {

    public SettingsDialog(MainFrame frame) {
        super(frame, true);

        setSize(360, 380);
        setLocationRelativeTo(frame);
        setUndecorated(true);

        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 0, 0, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };

        panel.setLayout(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;   // 🔥 QUAN TRỌNG
        gbc.weightx = 1;                            // 🔥 QUAN TRỌNG

        // ===== TITLE =====
        JLabel title = new JLabel("SETTINGS", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        // ===== MUSIC =====
        Map<String, String> musicMap = new LinkedHashMap<>();
        musicMap.put("🎵 Beginning", "/Resources/Sounds/beginning.wav");
        musicMap.put("🎵 Creepy", "/Resources/Sounds/creepy.wav");
        musicMap.put("🎵 Intro", "/Resources/Sounds/intro.wav");
        musicMap.put("🎵 Melody", "/Resources/Sounds/melody.wav");
        musicMap.put("🎵 Pianos", "/Resources/Sounds/pianos.wav");
        musicMap.put("🎵 Animation", "/Resources/Sounds/soundanimation.wav");

        JComboBox<String> music = new JComboBox<>(
                musicMap.keySet().toArray(new String[0])
        );

        JLabel currentMusic = new JLabel("Đang phát", SwingConstants.CENTER);
        currentMusic.setForeground(Color.WHITE);

        music.addActionListener(e -> {
            String name = (String) music.getSelectedItem();
            String path = musicMap.get(name);

            currentMusic.setText("Đang phát: " + name);
            frame.sound.play(path);
        });

        // ===== PAUSE / CONTINUE BUTTON (ICON ONLY) =====
        JButton pauseBtn = new JButton();

        pauseBtn.setContentAreaFilled(false);
        pauseBtn.setBorderPainted(false);
        pauseBtn.setFocusPainted(false);
        pauseBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        Runnable setPauseIcon = () -> {
            ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/Resources/images/icons/pause.png")));
            Image img = icon.getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
            pauseBtn.setIcon(new ImageIcon(img));
        };

        Runnable setContinueIcon = () -> {
            ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/Resources/images/icons/continue.png")));
            Image img = icon.getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
            pauseBtn.setIcon(new ImageIcon(img));
        };

        final boolean[] isPaused = {false};

        setPauseIcon.run();
        if (frame.sound.isPaused()) {
            setContinueIcon.run();
        } else {
            setPauseIcon.run();
        }

        pauseBtn.addActionListener(e -> {
            if (frame.sound.isPlaying()) {
                frame.sound.pause();
                setContinueIcon.run();
            } else if (frame.sound.isPaused()) {
                frame.sound.resume();
                setPauseIcon.run();
            }
        });

        int savedVolume = SettingsManager.loadVolume();

        JLabel volumeLabel = new JLabel("Âm lượng", SwingConstants.CENTER);
        volumeLabel.setForeground(Color.WHITE);

        JSlider volume = new JSlider(0, 100, savedVolume);
        volume.setBackground(new Color(0,0,0,0));
        volume.setForeground(Color.WHITE);

        volume.setMajorTickSpacing(20);
        volume.setPaintTicks(false);
        volume.setPaintLabels(false);

        frame.sound.setVolume(savedVolume);

        volume.addChangeListener(e -> {
            int value = volume.getValue();
            frame.sound.setVolume(value);
            SettingsManager.saveVolume(value);
        });

        // ===== CLOSE =====
        GameButton close = new GameButton("ĐÓNG", null);
        close.setPreferredSize(new Dimension(200, 45));
        close.addActionListener(e -> dispose());

        // ===== ADD =====
        gbc.gridx = 0;

        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridy = 1;
        panel.add(currentMusic, gbc);

        gbc.gridy = 2;
        panel.add(music, gbc);

        gbc.gridy = 3;
        panel.add(pauseBtn, gbc);

        gbc.gridy = 4;
        panel.add(volumeLabel, gbc);

        gbc.gridy = 5;
        panel.add(volume, gbc);

        gbc.gridy = 6;
        panel.add(close, gbc);

        add(panel);
    }

    // ===== SCALE ICON =====
    private void setIcon(JButton btn, String path) {
        ImageIcon icon = new ImageIcon(getClass().getResource(path));
        Image img = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
        btn.setIcon(new ImageIcon(img));
    }
}