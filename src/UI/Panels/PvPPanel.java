package UI.Panels;

import UI.Game.GamePanel;
import UI.Components.GameButton;
import UI.MainFrame;

import javax.swing.*;
import java.awt.*;

public class PvPPanel extends JPanel {

    public PvPPanel(MainFrame frame) {
        setOpaque(false);
        setLayout(new GridBagLayout());

        // ===== BOX NỀN MỜ =====
        JPanel box = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 0, 0, 180));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };

        box.setPreferredSize(new Dimension(320, 340));
        box.setLayout(new GridBagLayout());
        box.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL; // 🔥 QUAN TRỌNG

        // ===== TITLE =====
        JLabel title = new JLabel("PLAYER VS PLAYER", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        // ===== INPUT =====
        JTextField player1 = new JTextField();
        JTextField player2 = new JTextField();

        player1.setPreferredSize(new Dimension(200, 35));
        player2.setPreferredSize(new Dimension(200, 35));

        player1.setColumns(15);
        player2.setColumns(15);

        player1.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        player2.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        player1.setFocusable(true);
        player2.setFocusable(true);

        JLabel timeLabel = new JLabel("Thời gian", SwingConstants.CENTER);
        timeLabel.setForeground(Color.WHITE);

        JComboBox<String> timeBox = new JComboBox<>(new String[]{
                "3 phút", "5 phút", "10 phút"
        });
        timeBox.setPreferredSize(new Dimension(200, 30));

        GameButton startBtn = new GameButton("START GAME", null);
        startBtn.addActionListener(e -> {

            String p1 = player1.getText().trim();
            String p2 = player2.getText().trim();

            if (p1.isEmpty()) p1 = "Player 1";
            if (p2.isEmpty()) p2 = "Player 2";

            int time = convertTime((String) timeBox.getSelectedItem());

            frame.getGamePanel().startGame(
                    GamePanel.GameMode.PVP,
                    p1,
                    p2,
                    time,
                    null,
                    null
            );

            frame.switchScreen("GAME");
        });

        GameButton backBtn = new GameButton("BACK", null);
        backBtn.addActionListener(e -> frame.switchScreen("MODE"));

        gbc.gridx = 0;

        gbc.gridy = 0;
        box.add(title, gbc);

        gbc.gridy = 1;
        box.add(player1, gbc);

        gbc.gridy = 2;
        box.add(player2, gbc);

        gbc.gridy = 3;
        box.add(timeLabel, gbc);

        gbc.gridy = 4;
        box.add(timeBox, gbc);

        gbc.gridy = 5;
        box.add(startBtn, gbc);

        gbc.gridy = 6;
        box.add(backBtn, gbc);

        add(box);
    }
    private int convertTime(String t) {
        if (t == null) return 180;

        t = t.trim();

        switch (t) {
            case "3 phút": return 180;
            case "5 phút": return 300;
            case "10 phút": return 600;
            default: return 180;
        }
    }
}