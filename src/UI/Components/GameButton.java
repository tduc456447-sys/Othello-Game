package UI.Components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameButton extends JButton {

    private Color normalColor = new Color(30, 30, 30);
    private Color hoverColor = new Color(70, 130, 180);
    private Color pressColor = new Color(20, 90, 140);

    private boolean hovering = false;
    private boolean pressing = false;

    private float scale = 1f;
    private float pulse = 0f;

    public GameButton(String text, String iconPath) {
        super(text);

        if (iconPath != null) {
            setIcon(new ImageIcon(getClass().getResource(iconPath)));
        }

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 18));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        setPreferredSize(new Dimension(240, 55));

        setHorizontalAlignment(SwingConstants.CENTER);
        setMargin(new Insets(0, 0, 0, 0));
        setBorder(BorderFactory.createEmptyBorder());

        new Timer(40, e -> {
            pulse += 0.05f;
            repaint();
        }).start();

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                hovering = true;
                repaint();
            }

            public void mouseExited(MouseEvent e) {
                hovering = false;
                pressing = false;
                scale = 1f;
                repaint();
            }

            public void mousePressed(MouseEvent e) {
                pressing = true;
                scale = 0.95f;
                repaint();
            }

            public void mouseReleased(MouseEvent e) {
                pressing = false;
                scale = 1f;
                repaint();
            }
        });
        if (iconPath != null) {
            ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
            Image img = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
            setIcon(new ImageIcon(img));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.translate(w / 2, h / 2);
        g2.scale(scale, scale);
        g2.translate(-w / 2, -h / 2);

        float glow = (float) (Math.sin(pulse) * 0.5 + 0.5);

        if (hovering) {
            g2.setColor(new Color(0, 200, 255, (int)(80 + glow * 100)));
            g2.fillRoundRect(-6, -6, w + 12, h + 12, 30, 30);
        }

        if (pressing) g2.setColor(pressColor);
        else if (hovering) g2.setColor(hoverColor);
        else g2.setColor(normalColor);

        g2.fillRoundRect(0, 0, w, h, 25, 25);

        g2.dispose();

        super.paintComponent(g);
    }
}