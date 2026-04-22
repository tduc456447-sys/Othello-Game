package UI.Components;

import javax.swing.*;
import java.awt.*;

public class BackgroundPanel extends JPanel {

    private Image bgImage;
    private float alpha = 1f;

    // 🔥 thêm biến scale
    private float scale = 1f;

    public BackgroundPanel() {
        bgImage = new ImageIcon(getClass().getResource("/Resources/images/nen.jpeg")).getImage();
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
        repaint();
    }

    // 🔥 thêm hàm chỉnh size background
    public void setScale(float scale) {
        this.scale = scale;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        int w = getWidth();
        int h = getHeight();

        // 🔥 tính size mới (thu nhỏ)
        int newW = (int)(w * scale);
        int newH = (int)(h * scale);

        int x = (w - newW) / 2;
        int y = (h - newH) / 2;

        // vẽ background nhỏ lại ở giữa
        g2.drawImage(bgImage, x, y, newW, newH, this);

        // lớp phủ tối
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRect(0, 0, w, h);

        g2.dispose();
    }
}