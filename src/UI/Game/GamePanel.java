package UI.Game;

import AI.BotPlayer;
import AI.GreedyBot;
import AI.MinimaxBot;
import AI.RandomBot;
import Core.GameController;
import Core.OthelloBoard;
import UI.Components.GameButton;
import UI.Dialogs.SettingsDialog;
import UI.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.Random;

public class GamePanel extends JPanel {
    private final MainFrame frame;

    public enum GameMode { PVP, PVE, EVE }

    private final OthelloBoard boardLogic = new OthelloBoard();
    private final float[][] scale = new float[8][8];

    private PlayerInfoPanel player1Panel;
    private PlayerInfoPanel player2Panel;
    private BoardPanel boardPanel;
    private GameController controller;

    private GameButton pauseButton;

    protected Image blackDisc;
    private final Image whiteDisc;
    protected ImageIcon whiteIcon;
    protected ImageIcon blackIcon;

    private final Random random = new Random();

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setOpaque(false);

        blackDisc = new ImageIcon(Objects.requireNonNull(
                getClass().getResource("/Resources/images/quan_den.png"))).getImage();

        whiteDisc = new ImageIcon(Objects.requireNonNull(
                getClass().getResource("/Resources/images/quan_trang.png"))).getImage();

        int iconSize = 18;

        whiteIcon = new ImageIcon(
                new ImageIcon(Objects.requireNonNull(
                        getClass().getResource("/Resources/images/quan_trang_icon.png")))
                        .getImage().getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH)
        );

        blackIcon = new ImageIcon(
                new ImageIcon(Objects.requireNonNull(
                        getClass().getResource("/Resources/images/quan_den_icon.png")))
                        .getImage().getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH)
        );

        controller = new GameController(boardLogic, scale, new GameController.Listener() {
            @Override
            public void onBoardChanged() {
                if (boardPanel != null) {
                    boardPanel.repaint();
                }
            }

            @Override
            public void onScoresChanged(int p1, int p2) {
                int oldP1 = player1Panel.getScore();
                int oldP2 = player2Panel.getScore();

                player1Panel.setScore(p1);
                player2Panel.setScore(p2);

                if (p1 > oldP1) player1Panel.animateScore();
                if (p2 > oldP2) player2Panel.animateScore();
            }

            @Override
            public void onTurnChanged(boolean player1Turn, int p1TimeLeft, int p2TimeLeft) {
                player1Panel.setTimeText(formatTime(p1TimeLeft));
                player2Panel.setTimeText(formatTime(p2TimeLeft));

                player1Panel.setActive(player1Turn);
                player2Panel.setActive(!player1Turn);
            }

            @Override
            public void onTurnMessage(String message) {
                if (boardPanel != null) {
                    boardPanel.repaint();
                }
            }

            @Override
            public void onGameOver(String result, int p1Score, int p2Score, int winner) {
                if (frame.getResultPanel() != null) {
                    frame.getResultPanel().setResult(result, p1Score, p2Score, winner);
                    frame.switchScreen("RESULT");
                }
            }
        });

        JPanel topBar = createTopBar();

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);

        player1Panel = new PlayerInfoPanel(true, whiteIcon, "Player 1");
        player2Panel = new PlayerInfoPanel(false, blackIcon, "Player 2");

        boardPanel = new BoardPanel(
                boardLogic,
                scale,
                whiteDisc,
                blackDisc,
                controller::isPaused,
                controller::isBotThinking,
                controller::isGameOver,
                controller::isShowHint,
                () -> controller.getGameMode() != GameMode.EVE,
                controller::getCurrentPlayer,
                controller::getLastRow,
                controller::getLastCol,
                controller::getTurnMessage,
                controller::handleMove
        );

        center.add(player1Panel, BorderLayout.NORTH);
        center.add(boardPanel, BorderLayout.CENTER);
        center.add(player2Panel, BorderLayout.SOUTH);

        add(topBar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        GameButton back = new GameButton("", "/Resources/images/icons/back.png");
        back.setPreferredSize(new Dimension(40, 40));
        back.addActionListener(e -> {
            controller.stop();
            frame.switchScreen("MODE");
        });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.setOpaque(false);
        left.add(back);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        GameButton hint = new GameButton("", "/Resources/images/icons/hint.png");
        pauseButton = new GameButton("", "/Resources/images/icons/pause.png");
        GameButton setting = new GameButton("", "/Resources/images/icons/setting.png");

        Dimension size = new Dimension(42, 42);
        hint.setPreferredSize(size);
        pauseButton.setPreferredSize(size);
        setting.setPreferredSize(size);

        hint.addActionListener(e -> controller.setShowHint(!controller.isShowHint()));

        pauseButton.addActionListener(e -> {
            controller.togglePause();

            if (controller.isPaused()) {
                pauseButton.setIcon(new ImageIcon(
                        new ImageIcon(Objects.requireNonNull(
                                getClass().getResource("/Resources/images/icons/continue.png")))
                                .getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH)
                ));
            } else {
                resetPauseButtonIcon();
            }
        });

        setting.addActionListener(e -> new SettingsDialog(frame).setVisible(true));

        right.add(hint);
        right.add(pauseButton);
        right.add(setting);

        topBar.add(left, BorderLayout.WEST);
        topBar.add(right, BorderLayout.EAST);

        return topBar;
    }

    public void startGame(GameMode mode,
                          String p1,
                          String p2,
                          int time,
                          String ai1,
                          String ai2) {

        player1Panel.setPlayerName(p1);
        player2Panel.setPlayerName(p2);

        BotPlayer p1Bot = null;
        BotPlayer p2Bot = null;

        if (mode == GameMode.PVE) {
            p2Bot = createBot(ai2);
        } else if (mode == GameMode.EVE) {
            p1Bot = createBotForEve(ai1, true);
            p2Bot = createBotForEve(ai2, false);
        }

        resetPauseButtonIcon();
        controller.startGame(mode, p1, p2, time, p1Bot, p2Bot);
    }

    private BotPlayer createBot(String aiName) {
        if (aiName == null) return new RandomBot();

        String name = aiName.trim().toLowerCase();

        if (name.contains("expert") || name.contains("chuyên gia")) {
            return new MinimaxBot(4, MinimaxBot.BotStyle.BALANCED);
        }

        if (name.contains("hard") || name.contains("khó")) {
            return new MinimaxBot(3, MinimaxBot.BotStyle.BALANCED);
        }

        if (name.contains("greedy") || name.contains("medium") || name.contains("trung bình")) {
            return new GreedyBot();
        }

        if (name.contains("random") || name.contains("easy") || name.contains("dễ")) {
            return new RandomBot();
        }

        return new RandomBot();
    }

    private BotPlayer createBotForEve(String aiName, boolean firstBot) {
        if (aiName == null) return new RandomBot();

        String name = aiName.trim().toLowerCase();

        if (name.contains("expert") || name.contains("chuyên gia")) {
            return new MinimaxBot(4, getRandomHardStyle(firstBot));
        }

        if (name.contains("hard") || name.contains("khó")) {
            return new MinimaxBot(3, getRandomHardStyle(firstBot));
        }

        if (name.contains("greedy") || name.contains("medium") || name.contains("trung bình")) {
            return new GreedyBot();
        }

        if (name.contains("random") || name.contains("easy") || name.contains("dễ")) {
            return new RandomBot();
        }

        return new RandomBot();
    }

    private MinimaxBot.BotStyle getRandomHardStyle(boolean firstBot) {
        MinimaxBot.BotStyle[] styles = {
                MinimaxBot.BotStyle.BALANCED,
                MinimaxBot.BotStyle.AGGRESSIVE,
                MinimaxBot.BotStyle.MOBILITY,
                MinimaxBot.BotStyle.CORNER
        };

        if (firstBot) {
            return styles[random.nextInt(styles.length)];
        }
        return styles[random.nextInt(styles.length)];
    }

    private void resetPauseButtonIcon() {
        if (pauseButton != null) {
            pauseButton.setIcon(new ImageIcon(
                    new ImageIcon(Objects.requireNonNull(
                            getClass().getResource("/Resources/images/icons/pause.png")))
                            .getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH)
            ));
        }
    }

    private String formatTime(int t) {
        int m = t / 60;
        int s = t % 60;
        return String.format("%02d:%02d", m, s);
    }
}