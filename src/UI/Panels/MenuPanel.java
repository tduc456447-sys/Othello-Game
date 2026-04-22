package UI.Panels;

import UI.Components.GameButton;
import UI.Dialogs.SettingsDialog;
import UI.MainFrame;

import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {

    public MenuPanel(MainFrame frame) {
        setOpaque(false);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("CỜ LẬT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        GameButton startBtn = new GameButton("START", null);
        startBtn.addActionListener(_ -> frame.switchScreen("MODE"));

        GameButton settingBtn = new GameButton("SETTINGS", null);
        settingBtn.addActionListener(_ -> new SettingsDialog(frame).setVisible(true));

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 40, 0);
        add(title, gbc);

        gbc.gridy = 1;
        add(startBtn, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(20, 0, 0, 0);
        add(settingBtn, gbc);
    }
}