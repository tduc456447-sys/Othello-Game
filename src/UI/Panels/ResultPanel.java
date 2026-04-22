package UI.Panels;

import UI.Components.GameButton;
import UI.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class ResultPanel extends JPanel {

    private JLabel resultLabel;
    private JLabel scoreLabel;

    private JLabel leftIcon;
    private JLabel rightIcon;

    private ImageIcon whiteIcon;
    private ImageIcon blackIcon;

    public ResultPanel(MainFrame frame) {

        setOpaque(false);
        setLayout(new GridBagLayout());

        // ===== LOAD ICON (scale chuẩn) =====
        whiteIcon = loadIcon("/Resources/images/quan_trang_icon.png", 28);
        blackIcon = loadIcon("/Resources/images/quan_den_icon.png", 28);

        JPanel box = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 0, 0, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };

        box.setPreferredSize(new Dimension(420, 300));
        box.setLayout(new GridBagLayout());
        box.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);

        // ===== TITLE =====
        resultLabel = new JLabel("KẾT THÚC", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        resultLabel.setForeground(Color.WHITE);

        // ===== SCORE =====
        leftIcon = new JLabel();
        rightIcon = new JLabel();

        scoreLabel = new JLabel("0 - 0");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        scoreLabel.setForeground(Color.WHITE);

        JPanel scorePanel = new JPanel();
        scorePanel.setOpaque(false);
        scorePanel.add(leftIcon);
        scorePanel.add(scoreLabel);
        scorePanel.add(rightIcon);

        // ===== BUTTON =====
        GameButton replay = new GameButton("REPLAY", null);
        GameButton menu = new GameButton("MENU", null);

        replay.addActionListener(_ -> frame.switchScreen("MODE"));
        menu.addActionListener(_ -> frame.switchScreen("MENU"));

        // ===== ADD =====
        gbc.gridy = 0;
        box.add(resultLabel, gbc);

        gbc.gridy = 1;
        box.add(scorePanel, gbc);

        gbc.gridy = 2;
        box.add(replay, gbc);

        gbc.gridy = 3;
        box.add(menu, gbc);

        add(box);
    }

    // ===== SET RESULT =====
    public void setResult(String text, int p1, int p2, int winner) {

        resultLabel.setText(text);

        scoreLabel.setText(p1 + "  -  " + p2);

        // ===== SET ICON + HIGHLIGHT =====
        if (winner == 1) {
            leftIcon.setIcon(whiteIcon);
            rightIcon.setIcon(blackIcon);

            scoreLabel.setText("<html><b>" + p1 + "</b> - " + p2 + "</html>");
        }
        else if (winner == 2) {
            leftIcon.setIcon(whiteIcon);
            rightIcon.setIcon(blackIcon);

            scoreLabel.setText("<html>" + p1 + " - <b>" + p2 + "</b></html>");
        }
        else {
            // HÒA
            leftIcon.setIcon(whiteIcon);
            rightIcon.setIcon(blackIcon);

            scoreLabel.setText(p1 + " - " + p2 + " (HÒA)");
        }
    }

    private ImageIcon loadIcon(String path, int size) {
        Image img = new ImageIcon(getClass().getResource(path)).getImage();
        Image scaled = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}