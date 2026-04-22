package UI.Game;

import Core.OthelloBoard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;
import java.util.function.BiConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class BoardPanel extends JPanel {
    private final OthelloBoard boardLogic;
    private final float[][] scale;
    private final Image whiteDisc;
    private final Image blackDisc;

    private final Supplier<Boolean> pausedSupplier;
    private final Supplier<Boolean> botThinkingSupplier;
    private final Supplier<Boolean> gameOverSupplier;
    private final Supplier<Boolean> showHintSupplier;
    private final Supplier<Boolean> showThinkingOverlaySupplier;

    private final IntSupplier currentPlayerSupplier;
    private final IntSupplier lastRowSupplier;
    private final IntSupplier lastColSupplier;
    private final Supplier<String> turnMessageSupplier;

    private final BiConsumer<Integer, Integer> onCellClicked;

    private int hoverRow = -1;
    private int hoverCol = -1;

    public BoardPanel(
            OthelloBoard boardLogic,
            float[][] scale,
            Image whiteDisc,
            Image blackDisc,
            Supplier<Boolean> pausedSupplier,
            Supplier<Boolean> botThinkingSupplier,
            Supplier<Boolean> gameOverSupplier,
            Supplier<Boolean> showHintSupplier,
            Supplier<Boolean> showThinkingOverlaySupplier,
            IntSupplier currentPlayerSupplier,
            IntSupplier lastRowSupplier,
            IntSupplier lastColSupplier,
            Supplier<String> turnMessageSupplier,
            BiConsumer<Integer, Integer> onCellClicked
    ) {
        this.boardLogic = boardLogic;
        this.scale = scale;
        this.whiteDisc = whiteDisc;
        this.blackDisc = blackDisc;
        this.pausedSupplier = pausedSupplier;
        this.botThinkingSupplier = botThinkingSupplier;
        this.gameOverSupplier = gameOverSupplier;
        this.showHintSupplier = showHintSupplier;
        this.showThinkingOverlaySupplier = showThinkingOverlaySupplier;
        this.currentPlayerSupplier = currentPlayerSupplier;
        this.lastRowSupplier = lastRowSupplier;
        this.lastColSupplier = lastColSupplier;
        this.turnMessageSupplier = turnMessageSupplier;
        this.onCellClicked = onCellClicked;

        setPreferredSize(new Dimension(520, 520));
        setOpaque(false);

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int[] rc = getCell(e.getX(), e.getY());
                hoverRow = rc[0];
                hoverCol = rc[1];
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (pausedSupplier.get() || gameOverSupplier.get() || botThinkingSupplier.get()) return;

                int[] rc = getCell(e.getX(), e.getY());
                int r = rc[0];
                int c = rc[1];

                if (r == -1) return;

                onCellClicked.accept(r, c);
            }
        });
    }

    private int[] getCell(int x, int y) {
        int size = Math.min(getWidth(), getHeight()) / 8;
        int offsetX = (getWidth() - size * 8) / 2;
        int offsetY = (getHeight() - size * 8) / 2;

        if (x < offsetX || y < offsetY ||
                x >= offsetX + size * 8 ||
                y >= offsetY + size * 8) {
            return new int[]{-1, -1};
        }

        int col = (int) ((x - offsetX) / (float) size);
        int row = (int) ((y - offsetY) / (float) size);

        return new int[]{row, col};
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        boolean paused = pausedSupplier.get();
        boolean showHint = showHintSupplier.get();
        boolean botThinking = botThinkingSupplier.get();
        boolean showThinkingOverlay = showThinkingOverlaySupplier.get();

        int currentPlayer = currentPlayerSupplier.getAsInt();
        int lastRow = lastRowSupplier.getAsInt();
        int lastCol = lastColSupplier.getAsInt();
        String turnMessage = turnMessageSupplier.get();

        int size = Math.min(getWidth(), getHeight()) / 8;
        int offsetX = (getWidth() - size * 8) / 2;
        int offsetY = (getHeight() - size * 8) / 2;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                int x = offsetX + j * size;
                int y = offsetY + i * size;

                g2.setColor(new Color(0, 130, 0));
                g2.fillRect(x, y, size, size);

                if (i == hoverRow && j == hoverCol && !paused && !botThinking) {
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillRect(x, y, size, size);
                }

                if (showHint
                        && !botThinking
                        && boardLogic.isEmpty(i, j)
                        && boardLogic.isValidMove(i, j, currentPlayer)) {
                    g2.setColor(new Color(255, 255, 0, 120));
                    g2.fillRect(x, y, size, size);
                }

                if (i == lastRow && j == lastCol) {
                    g2.setColor(new Color(0, 255, 255, 120));
                    g2.fillRect(x, y, size, size);
                }

                g2.setColor(Color.BLACK);
                g2.drawRect(x, y, size, size);

                if (boardLogic.getCell(i, j) != OthelloBoard.EMPTY) {
                    Image img = (boardLogic.getCell(i, j) == OthelloBoard.PLAYER_1)
                            ? whiteDisc
                            : blackDisc;

                    AffineTransform old = g2.getTransform();

                    g2.translate(x + size / 2, y + size / 2);
                    g2.scale(scale[i][j], 1);
                    g2.translate(-(x + size / 2), -(y + size / 2));

                    g2.drawImage(img, x + 6, y + 6, size - 12, size - 12, null);
                    g2.setTransform(old);
                }
            }
        }

        if (paused) {
            g2.setColor(new Color(0, 0, 0, 200));
            g2.fillRect(offsetX, offsetY, size * 8, size * 8);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 36));
            g2.drawString("TẠM DỪNG", getWidth() / 2 - 120, getHeight() / 2);
        }

        if (botThinking && !paused && showThinkingOverlay) {
            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillRoundRect(getWidth() / 2 - 120, 20, 240, 40, 18, 18);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));

            FontMetrics fm = g2.getFontMetrics();
            String text = "AI đang suy nghĩ...";
            int textWidth = fm.stringWidth(text);

            g2.drawString(text, (getWidth() - textWidth) / 2, 46);
        }

        if (!turnMessage.isEmpty() && !paused) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRoundRect(getWidth() / 2 - 130, 20, 260, 45, 20, 20);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));

            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(turnMessage);
            g2.drawString(turnMessage, (getWidth() - textWidth) / 2, 50);
        }
    }
}