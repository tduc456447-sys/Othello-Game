package UI.Game;

import javax.swing.*;
import java.awt.*;

public class PlayerInfoPanel extends JPanel {
    private final JLabel nameLabel;
    private final JLabel timeLabel;
    private final ScaleLabel scoreLabel;

    public PlayerInfoPanel(boolean topLayout, Icon icon, String defaultName) {
        setOpaque(false);
        setLayout(new FlowLayout(topLayout ? FlowLayout.LEFT : FlowLayout.RIGHT));

        nameLabel = new JLabel(defaultName);
        timeLabel = new JLabel("00:00");
        scoreLabel = new ScaleLabel("2");

        scoreLabel.setIcon(icon);
        scoreLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        scoreLabel.setIconTextGap(6);

        nameLabel.setForeground(Color.WHITE);
        timeLabel.setForeground(Color.YELLOW);
        scoreLabel.setForeground(Color.WHITE);

        if (topLayout) {
            add(nameLabel);
            add(timeLabel);
            add(scoreLabel);
        } else {
            add(scoreLabel);
            add(timeLabel);
            add(nameLabel);
        }
    }

    public void setPlayerName(String name) {
        nameLabel.setText(name);
    }

    public void setTimeText(String time) {
        timeLabel.setText(time);
    }

    public void setActive(boolean active) {
        nameLabel.setForeground(active ? Color.YELLOW : Color.WHITE);
    }

    public void setScore(int score) {
        scoreLabel.setText(String.valueOf(score));
    }

    public int getScore() {
        try {
            return Integer.parseInt(scoreLabel.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    public void animateScore() {
        Timer t = new Timer(15, null);
        final float[] s = {1f};

        t.addActionListener(e -> {
            s[0] += 0.1f;

            if (s[0] >= 1.4f) {
                scoreLabel.setScale(1f);
                t.stop();
            } else {
                scoreLabel.setScale(s[0]);
            }
        });

        t.start();
    }

    static class ScaleLabel extends JLabel {
        private float scale = 1f;

        public ScaleLabel(String text) {
            super(text);
            setHorizontalAlignment(CENTER);
        }

        public void setScale(float s) {
            this.scale = s;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            int w = getWidth();
            int h = getHeight();

            g2.translate(w / 2, h / 2);
            g2.scale(scale, scale);
            g2.translate(-w / 2, -h / 2);

            super.paintComponent(g2);
            g2.dispose();
        }
    }
}