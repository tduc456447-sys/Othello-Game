package UI.Panels;

import UI.Components.GameButton;
import UI.MainFrame;

import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {

    public SettingsPanel(MainFrame frame) {
        setOpaque(false);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel title = new JLabel("SETTINGS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JComboBox<String> musicList = new JComboBox<>(new String[]{
                "Nhạc 1", "Nhạc 2", "Nhạc 3"
        });

        JSlider volumeSlider = new JSlider(0, 100, 50);

        GameButton backBtn = new GameButton("BACK", null);
        backBtn.addActionListener(e -> frame.switchScreen("MENU"));

        gbc.gridy = 0;
        add(title, gbc);

        gbc.gridy = 1;
        add(new JLabel("Chọn nhạc"), gbc);

        gbc.gridy = 2;
        add(musicList, gbc);

        gbc.gridy = 3;
        add(new JLabel("Âm lượng"), gbc);

        gbc.gridy = 4;
        add(volumeSlider, gbc);

        gbc.gridy = 5;
        add(backBtn, gbc);
    }
}