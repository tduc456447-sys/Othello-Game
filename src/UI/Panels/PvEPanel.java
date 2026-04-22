package UI.Panels;

import UI.Game.GamePanel;
import UI.Components.GameButton;
import UI.MainFrame;

import javax.swing.*;
import java.awt.*;

public class PvEPanel extends JPanel {

    public PvEPanel(MainFrame frame) {
        setOpaque(false);
        setLayout(new GridBagLayout());

        JPanel box = createBox();
        GridBagConstraints gbc = createGBC();

        // ===== TITLE =====
        JLabel title = new JLabel("PLAYER VS MACHINE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        // ===== PLAYER NAME =====
        JTextField player = new JTextField("Player");
        player.setPreferredSize(new Dimension(200, 35));

        // ===== LEVEL =====
        JLabel levelLabel = new JLabel("Độ khó");
        levelLabel.setForeground(Color.WHITE);

        JComboBox<String> levelBox = new JComboBox<>(new String[]{
                "Dễ", "Trung bình", "Khó"
        });

        // ===== TIME =====
        JLabel timeLabel = new JLabel("Thời gian");
        timeLabel.setForeground(Color.WHITE);

        JComboBox<String> timeBox = new JComboBox<>(new String[]{
                "3 phút", "5 phút", "10 phút"
        });

        // ===== START =====
        GameButton start = new GameButton("START", null);
        start.addActionListener(e -> {

            String name = player.getText().trim();
            if (name.isEmpty()) name = "Player";

            String level = (String) levelBox.getSelectedItem();
            int timeLimit = convertTime((String) timeBox.getSelectedItem());

            frame.getGamePanel().startGame(
                    GamePanel.GameMode.PVE,
                    name,
                    "AI",
                    timeLimit,
                    null,
                    level
            );

            frame.switchScreen("GAME");
        });

        // ===== BACK =====
        GameButton back = new GameButton("BACK", null);
        back.addActionListener(e -> frame.switchScreen("MODE"));

        // ===== ADD =====
        gbc.gridy = 0; box.add(title, gbc);
        gbc.gridy = 1; box.add(player, gbc);
        gbc.gridy = 2; box.add(levelLabel, gbc);
        gbc.gridy = 3; box.add(levelBox, gbc);
        gbc.gridy = 4; box.add(timeLabel, gbc);
        gbc.gridy = 5; box.add(timeBox, gbc);
        gbc.gridy = 6; box.add(start, gbc);
        gbc.gridy = 7; box.add(back, gbc);

        add(box);
    }

    private JPanel createBox() {
        JPanel box = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0,0,0,180));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
            }
        };
        box.setPreferredSize(new Dimension(320, 360));
        box.setLayout(new GridBagLayout());
        box.setOpaque(false);
        return box;
    }

    private GridBagConstraints createGBC() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,20,10,20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private int convertTime(String t) {
        if (t.equals("5 phút")) return 300;
        if (t.equals("10 phút")) return 600;
        return 180;
    }
}
