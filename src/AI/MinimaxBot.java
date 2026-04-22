package AI;

import Core.OthelloBoard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class MinimaxBot implements BotPlayer {
    public enum BotStyle {
        BALANCED,
        AGGRESSIVE,
        MOBILITY,
        CORNER
    }

    private final int maxDepth;
    private final BotStyle style;
    private final Random random = new Random();

    public MinimaxBot() {
        this(3, BotStyle.BALANCED);
    }

    public MinimaxBot(int maxDepth) {
        this(maxDepth, BotStyle.BALANCED);
    }

    public MinimaxBot(int maxDepth, BotStyle style) {
        this.maxDepth = maxDepth;
        this.style = style;
    }

    @Override
    public int[] chooseMove(OthelloBoard board, int player) {
        List<int[]> moves = getOrderedMoves(board, player);
        if (moves.isEmpty()) return null;

        int bestScore = Integer.MIN_VALUE;
        List<int[]> bestMoves = new ArrayList<>();

        for (int[] move : moves) {
            OthelloBoard copy = copyBoard(board);
            copy.applyMove(move[0], move[1], player);

            int score = minimax(
                    copy,
                    maxDepth - 1,
                    getOpponent(player),
                    player,
                    false,
                    Integer.MIN_VALUE,
                    Integer.MAX_VALUE
            );

            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
        }

        if (bestMoves.isEmpty()) return null;
        return bestMoves.get(random.nextInt(bestMoves.size()));
    }

    private int minimax(OthelloBoard board,
                        int depth,
                        int currentPlayer,
                        int maximizingPlayer,
                        boolean maximizingTurn,
                        int alpha,
                        int beta) {

        int opponent = getOpponent(currentPlayer);
        boolean currentHasMove = board.hasValidMove(currentPlayer);
        boolean opponentHasMove = board.hasValidMove(opponent);

        if (depth == 0 || (!currentHasMove && !opponentHasMove)) {
            return evaluate(board, maximizingPlayer);
        }

        if (!currentHasMove) {
            return minimax(
                    board,
                    depth - 1,
                    opponent,
                    maximizingPlayer,
                    !maximizingTurn,
                    alpha,
                    beta
            );
        }

        List<int[]> moves = getOrderedMoves(board, currentPlayer);

        if (maximizingTurn) {
            int best = Integer.MIN_VALUE;

            for (int[] move : moves) {
                OthelloBoard copy = copyBoard(board);
                copy.applyMove(move[0], move[1], currentPlayer);

                int score = minimax(
                        copy,
                        depth - 1,
                        opponent,
                        maximizingPlayer,
                        false,
                        alpha,
                        beta
                );

                best = Math.max(best, score);
                alpha = Math.max(alpha, best);

                if (beta <= alpha) break;
            }

            return best;
        } else {
            int best = Integer.MAX_VALUE;

            for (int[] move : moves) {
                OthelloBoard copy = copyBoard(board);
                copy.applyMove(move[0], move[1], currentPlayer);

                int score = minimax(
                        copy,
                        depth - 1,
                        opponent,
                        maximizingPlayer,
                        true,
                        alpha,
                        beta
                );

                best = Math.min(best, score);
                beta = Math.min(beta, best);

                if (beta <= alpha) break;
            }

            return best;
        }
    }

    private int evaluate(OthelloBoard board, int player) {
        int opponent = getOpponent(player);

        int pieceDiff = board.countPieces(player) - board.countPieces(opponent);
        int mobilityDiff = getValidMoves(board, player).size() - getValidMoves(board, opponent).size();
        int cornerScore = evaluateCorners(board, player, opponent);
        int edgeScore = evaluateEdges(board, player, opponent);
        int dangerScore = evaluateDangerSquares(board, player, opponent);

        Weights w = getWeights(style);

        return pieceDiff * w.piece
                + mobilityDiff * w.mobility
                + cornerScore * w.corner
                + edgeScore * w.edge
                + dangerScore * w.danger;
    }

    private Weights getWeights(BotStyle style) {
        switch (style) {
            case AGGRESSIVE:
                return new Weights(5, 5, 25, 3, 10);
            case MOBILITY:
                return new Weights(1, 12, 28, 4, 12);
            case CORNER:
                return new Weights(1, 6, 40, 5, 15);
            case BALANCED:
            default:
                return new Weights(2, 8, 30, 4, 12);
        }
    }

    private int evaluateCorners(OthelloBoard board, int player, int opponent) {
        int score = 0;

        int[][] corners = {
                {0, 0}, {0, 7}, {7, 0}, {7, 7}
        };

        for (int[] corner : corners) {
            int cell = board.getCell(corner[0], corner[1]);
            if (cell == player) score++;
            else if (cell == opponent) score--;
        }

        return score;
    }

    private int evaluateEdges(OthelloBoard board, int player, int opponent) {
        int score = 0;

        for (int i = 1; i < 7; i++) {
            score += edgeValue(board.getCell(0, i), player, opponent);
            score += edgeValue(board.getCell(7, i), player, opponent);
            score += edgeValue(board.getCell(i, 0), player, opponent);
            score += edgeValue(board.getCell(i, 7), player, opponent);
        }

        return score;
    }

    private int edgeValue(int cell, int player, int opponent) {
        if (cell == player) return 1;
        if (cell == opponent) return -1;
        return 0;
    }

    private int evaluateDangerSquares(OthelloBoard board, int player, int opponent) {
        int score = 0;

        score += evaluateCornerDanger(board, player, opponent, 0, 0,
                new int[][]{{1, 1}}, new int[][]{{0, 1}, {1, 0}});

        score += evaluateCornerDanger(board, player, opponent, 0, 7,
                new int[][]{{1, 6}}, new int[][]{{0, 6}, {1, 7}});

        score += evaluateCornerDanger(board, player, opponent, 7, 0,
                new int[][]{{6, 1}}, new int[][]{{6, 0}, {7, 1}});

        score += evaluateCornerDanger(board, player, opponent, 7, 7,
                new int[][]{{6, 6}}, new int[][]{{6, 7}, {7, 6}});

        return score;
    }

    private int evaluateCornerDanger(OthelloBoard board,
                                     int player,
                                     int opponent,
                                     int cornerR,
                                     int cornerC,
                                     int[][] xSquares,
                                     int[][] cSquares) {

        int score = 0;
        int cornerCell = board.getCell(cornerR, cornerC);

        if (cornerCell == player) return 0;

        int xPenalty = 2;
        int cPenalty = 1;

        for (int[] pos : xSquares) {
            int cell = board.getCell(pos[0], pos[1]);
            if (cell == player) score -= xPenalty;
            else if (cell == opponent) score += xPenalty;
        }

        for (int[] pos : cSquares) {
            int cell = board.getCell(pos[0], pos[1]);
            if (cell == player) score -= cPenalty;
            else if (cell == opponent) score += cPenalty;
        }

        return score;
    }

    private List<int[]> getValidMoves(OthelloBoard board, int player) {
        List<int[]> moves = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (board.isValidMove(i, j, player)) {
                    moves.add(new int[]{i, j});
                }
            }
        }

        return moves;
    }

    private List<int[]> getOrderedMoves(OthelloBoard board, int player) {
        List<int[]> moves = getValidMoves(board, player);
        moves.sort(Comparator.comparingInt((int[] move) -> movePriority(move[0], move[1])).reversed());
        return moves;
    }

    private int movePriority(int r, int c) {
        if (isCorner(r, c)) return 100;
        if (isEdge(r, c)) return 10;
        if (isDangerSquare(r, c)) return -20;
        return 0;
    }

    private boolean isCorner(int r, int c) {
        return (r == 0 || r == 7) && (c == 0 || c == 7);
    }

    private boolean isEdge(int r, int c) {
        return (r == 0 || r == 7 || c == 0 || c == 7) && !isCorner(r, c);
    }

    private boolean isDangerSquare(int r, int c) {
        return (r == 1 && c == 1) || (r == 1 && c == 6)
                || (r == 6 && c == 1) || (r == 6 && c == 6)
                || (r == 0 && c == 1) || (r == 1 && c == 0)
                || (r == 0 && c == 6) || (r == 1 && c == 7)
                || (r == 6 && c == 0) || (r == 7 && c == 1)
                || (r == 6 && c == 7) || (r == 7 && c == 6);
    }

    private int getOpponent(int player) {
        return player == OthelloBoard.PLAYER_1
                ? OthelloBoard.PLAYER_2
                : OthelloBoard.PLAYER_1;
    }

    private OthelloBoard copyBoard(OthelloBoard original) {
        OthelloBoard copy = new OthelloBoard();
        int[][] src = original.getBoard();
        int[][] dst = copy.getBoard();

        for (int i = 0; i < 8; i++) {
            System.arraycopy(src[i], 0, dst[i], 0, 8);
        }

        return copy;
    }

    private static class Weights {
        int piece;
        int mobility;
        int corner;
        int edge;
        int danger;

        Weights(int piece, int mobility, int corner, int edge, int danger) {
            this.piece = piece;
            this.mobility = mobility;
            this.corner = corner;
            this.edge = edge;
            this.danger = danger;
        }
    }
}