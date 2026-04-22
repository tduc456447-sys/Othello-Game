package Core;

import AI.BotPlayer;
import UI.Game.GamePanel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.Arrays;
import java.util.List;

public class GameController {
    public interface Listener {
        void onBoardChanged();
        void onScoresChanged(int p1, int p2);
        void onTurnChanged(boolean player1Turn, int p1TimeLeft, int p2TimeLeft);
        void onTurnMessage(String message);
        void onGameOver(String result, int p1Score, int p2Score, int winner);
    }

    private final OthelloBoard boardLogic;
    private final float[][] scale;
    private final Listener listener;

    private GamePanel.GameMode gameMode = GamePanel.GameMode.PVP;

    private BotPlayer player1Bot;
    private BotPlayer player2Bot;

    private boolean player1Turn = true;
    private boolean paused = false;
    private boolean showHint = false;
    private boolean gameOver = false;
    private boolean botThinking = false;

    private int lastRow = -1;
    private int lastCol = -1;

    private String player1Name = "Player 1";
    private String player2Name = "Player 2";

    private int p1TimeLeft;
    private int p2TimeLeft;

    private Timer gameTimer;
    private Timer turnMessageTimer;

    private String turnMessage = "";

    private int sessionId = 0;

    public GameController(OthelloBoard boardLogic, float[][] scale, Listener listener) {
        this.boardLogic = boardLogic;
        this.scale = scale;
        this.listener = listener;
        resetBoardState();
    }

    public void startGame(GamePanel.GameMode mode,
                          String p1,
                          String p2,
                          int timeSeconds,
                          BotPlayer p1Bot,
                          BotPlayer p2Bot) {

        sessionId++;

        this.gameMode = mode;
        this.player1Bot = p1Bot;
        this.player2Bot = p2Bot;

        paused = false;
        gameOver = false;
        botThinking = false;
        player1Turn = true;
        showHint = false;

        player1Name = p1;
        player2Name = p2;

        p1TimeLeft = timeSeconds;
        p2TimeLeft = timeSeconds;

        resetBoardState();
        stopGameTimer();
        stopTurnMessageTimer();

        final int currentSession = sessionId;

        gameTimer = new Timer(1000, e -> {
            if (currentSession != sessionId) {
                ((Timer) e.getSource()).stop();
                return;
            }

            if (paused || gameOver) return;

            if (player1Turn) {
                if (p1TimeLeft > 0) {
                    p1TimeLeft--;
                } else {
                    endGameByTime(2);
                    return;
                }
            } else {
                if (p2TimeLeft > 0) {
                    p2TimeLeft--;
                } else {
                    endGameByTime(1);
                    return;
                }
            }

            notifyTurnChanged();
            listener.onBoardChanged();
        });

        gameTimer.start();
        notifyScoresChanged();
        notifyTurnChanged();
        listener.onTurnMessage("");
        listener.onBoardChanged();

        maybeTriggerBotTurn();
    }

    public void handleMove(int r, int c) {
        if (paused || gameOver || botThinking) return;
        if (isCurrentTurnBot()) return;
        if (!boardLogic.isEmpty(r, c)) return;

        int player = getCurrentPlayer();
        if (!boardLogic.isValidMove(r, c, player)) return;

        applyMove(r, c, player);
    }

    public void togglePause() {
        paused = !paused;

        if (paused) {
            stopGameTimer();
        } else {
            if (!gameOver && gameTimer != null) {
                gameTimer.start();
            }
            maybeTriggerBotTurn();
        }

        listener.onBoardChanged();
    }

    public void setShowHint(boolean showHint) {
        this.showHint = showHint;
        listener.onBoardChanged();
    }

    public boolean isShowHint() {
        return showHint;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isBotThinking() {
        return botThinking;
    }

    public int getCurrentPlayer() {
        return player1Turn ? OthelloBoard.PLAYER_1 : OthelloBoard.PLAYER_2;
    }

    public int getLastRow() {
        return lastRow;
    }

    public int getLastCol() {
        return lastCol;
    }

    public String getTurnMessage() {
        return turnMessage;
    }

    public GamePanel.GameMode getGameMode() {
        return gameMode;
    }

    public void stop() {
        sessionId++;
        botThinking = false;
        paused = false;
        stopGameTimer();
        stopTurnMessageTimer();
        listener.onTurnMessage("");
        listener.onBoardChanged();
    }

    private void applyMove(int r, int c, int player) {
        if (paused || gameOver) return;
        if (!boardLogic.isValidMove(r, c, player)) return;

        List<int[]> flips = boardLogic.getFlips(r, c, player);
        boardLogic.applyMove(r, c, player);

        animateFlip(r, c);
        for (int[] pos : flips) {
            animateFlip(pos[0], pos[1]);
        }

        lastRow = r;
        lastCol = c;

        player1Turn = !player1Turn;
        notifyScoresChanged();
        notifyTurnChanged();

        int nextPlayer = getCurrentPlayer();

        if (!boardLogic.hasValidMove(nextPlayer)) {
            String skippedName = player1Turn ? player1Name : player2Name;
            showTurnMessage(skippedName + " bị mất lượt");

            player1Turn = !player1Turn;
            notifyTurnChanged();

            int again = getCurrentPlayer();
            if (!boardLogic.hasValidMove(again)) {
                checkGameOver();
                return;
            }
        }

        checkGameOver();
        listener.onBoardChanged();
        maybeTriggerBotTurn();
    }

    private void maybeTriggerBotTurn() {
        if (paused || gameOver || botThinking) return;
        if (!isCurrentTurnBot()) return;

        BotPlayer bot = player1Turn ? player1Bot : player2Bot;
        if (bot == null) return;

        botThinking = true;
        listener.onBoardChanged();

        final int currentSession = sessionId;

        Timer delayTimer = new Timer(getBotDelay(), e -> {
            ((Timer) e.getSource()).stop();

            if (currentSession != sessionId) {
                botThinking = false;
                listener.onBoardChanged();
                return;
            }

            if (paused || gameOver) {
                botThinking = false;
                listener.onBoardChanged();
                return;
            }

            final int player = getCurrentPlayer();

            new SwingWorker<int[], Void>() {
                @Override
                protected int[] doInBackground() {
                    return bot.chooseMove(boardLogic, player);
                }

                @Override
                protected void done() {
                    try {
                        if (currentSession != sessionId) {
                            botThinking = false;
                            listener.onBoardChanged();
                            return;
                        }

                        if (paused || gameOver) {
                            botThinking = false;
                            listener.onBoardChanged();
                            return;
                        }

                        int[] move = get();
                        botThinking = false;

                        if (move != null) {
                            if (currentSession != sessionId || paused || gameOver) {
                                listener.onBoardChanged();
                                return;
                            }

                            applyMove(move[0], move[1], player);
                        } else {
                            int opponent = (player == OthelloBoard.PLAYER_1)
                                    ? OthelloBoard.PLAYER_2
                                    : OthelloBoard.PLAYER_1;

                            if (boardLogic.hasValidMove(opponent)) {
                                showTurnMessage((player1Turn ? player1Name : player2Name) + " bị mất lượt");
                                player1Turn = !player1Turn;
                                notifyTurnChanged();
                                listener.onBoardChanged();
                                maybeTriggerBotTurn();
                            } else {
                                checkGameOver();
                            }
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        botThinking = false;
                    }

                    listener.onBoardChanged();
                }
            }.execute();
        });

        delayTimer.setRepeats(false);
        delayTimer.start();
    }

    private int getBotDelay() {
        if (gameMode == GamePanel.GameMode.EVE) return 700;
        if (gameMode == GamePanel.GameMode.PVE) return 450;
        return 300;
    }

    private boolean isCurrentTurnBot() {
        if (gameMode == GamePanel.GameMode.PVP) return false;
        if (gameMode == GamePanel.GameMode.PVE) return !player1Turn;
        return true;
    }

    private void resetBoardState() {
        boardLogic.reset();

        for (float[] row : scale) {
            Arrays.fill(row, 1f);
        }

        lastRow = -1;
        lastCol = -1;
        turnMessage = "";
    }

    private void notifyScoresChanged() {
        int p1 = boardLogic.countPieces(OthelloBoard.PLAYER_1);
        int p2 = boardLogic.countPieces(OthelloBoard.PLAYER_2);
        listener.onScoresChanged(p1, p2);
    }

    private void notifyTurnChanged() {
        listener.onTurnChanged(player1Turn, p1TimeLeft, p2TimeLeft);
    }

    private void showTurnMessage(String message) {
        turnMessage = message;
        listener.onTurnMessage(message);

        stopTurnMessageTimer();

        final int currentSession = sessionId;

        turnMessageTimer = new Timer(1200, e -> {
            if (currentSession != sessionId) {
                ((Timer) e.getSource()).stop();
                return;
            }

            turnMessage = "";
            listener.onTurnMessage("");
            ((Timer) e.getSource()).stop();
            listener.onBoardChanged();
        });

        turnMessageTimer.setRepeats(false);
        turnMessageTimer.start();
        listener.onBoardChanged();
    }

    private void animateFlip(int r, int c) {
        final int currentSession = sessionId;

        new Timer(15, new AbstractAction() {
            float s = 1f;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentSession != sessionId) {
                    ((Timer) e.getSource()).stop();
                    return;
                }

                s -= 0.1f;

                if (s <= -1f) {
                    scale[r][c] = 1f;
                    ((Timer) e.getSource()).stop();
                } else {
                    scale[r][c] = Math.abs(s);
                }

                listener.onBoardChanged();
            }
        }).start();
    }

    private void checkGameOver() {
        if (!boardLogic.hasValidMove(OthelloBoard.PLAYER_1)
                && !boardLogic.hasValidMove(OthelloBoard.PLAYER_2)) {

            gameOver = true;
            botThinking = false;
            stopGameTimer();

            int p1 = boardLogic.countPieces(OthelloBoard.PLAYER_1);
            int p2 = boardLogic.countPieces(OthelloBoard.PLAYER_2);
            int winner;

            String result;
            if (p1 > p2) {
                result = player1Name + " thắng!";
                winner = 1;
            } else if (p2 > p1) {
                result = player2Name + " thắng!";
                winner = 2;
            } else {
                result = "HÒA!";
                winner = 0;
            }

            listener.onGameOver(result, p1, p2, winner);
        }
    }

    private void endGameByTime(int winner) {
        gameOver = true;
        botThinking = false;
        stopGameTimer();

        int p1 = boardLogic.countPieces(OthelloBoard.PLAYER_1);
        int p2 = boardLogic.countPieces(OthelloBoard.PLAYER_2);

        String result = (winner == 1)
                ? player1Name + " thắng (hết giờ)!"
                : player2Name + " thắng (hết giờ)!";

        listener.onGameOver(result, p1, p2, winner);
    }

    private void stopGameTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }

    private void stopTurnMessageTimer() {
        if (turnMessageTimer != null) {
            turnMessageTimer.stop();
        }
    }
}