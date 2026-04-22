package AI;

import java.awt.Point;
import java.util.*;

public class OthelloAI {

    private static final int[][] WEIGHTS = {
            {100, -20, 10,  5,  5, 10, -20, 100},
            {-20, -50, -2, -2, -2, -2, -50, -20},
            { 10,  -2,  5,  1,  1,  5,  -2,  10},
            {  5,  -2,  1,  0,  0,  1,  -2,   5},
            {  5,  -2,  1,  0,  0,  1,  -2,   5},
            { 10,  -2,  5,  1,  1,  5,  -2,  10},
            {-20, -50, -2, -2, -2, -2, -50, -20},
            {100, -20, 10,  5,  5, 10, -20, 100}
    };

    private int aiColor;
    private int playerColor;
    private String level;

    public OthelloAI(String level, int aiColor) {
        this.level = level;
        this.aiColor = aiColor;
        this.playerColor = (aiColor == 1) ? 2 : 1;
    }

    // ================= MAIN =================
    public Point calculateBestMove(int[][] board) {

        // 🔥 random opening (tránh lặp)
        if (countEmpty(board) > 58) {
            List<Point> moves = getValidMoves(board, aiColor);
            return moves.get(new Random().nextInt(moves.size()));
        }

        int depth = getDynamicDepth(board);

        List<Point> moves = getValidMoves(board, aiColor);
        if (moves.isEmpty()) return null;

        List<MoveEval> moveEvals = new ArrayList<>();

        for (Point move : moves) {
            int[][] newBoard = copyBoard(board);
            makeMove(newBoard, move.x, move.y, aiColor);

            int eval = minimax(newBoard, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, false);
            moveEvals.add(new MoveEval(move, eval));
        }

        return selectMoveBySoftmax(moveEvals);
    }

    // ================= DEPTH =================
    private int getDynamicDepth(int[][] board) {
        int empty = countEmpty(board);

        if (empty < 10) return 8;
        if (empty < 20) return 6;

        switch (level) {
            case "Khó": return 5;
            case "Trung bình": return 4;
            default: return 2;
        }
    }

    // ================= MINIMAX =================
    private int minimax(int[][] board, int depth, int alpha, int beta, boolean isMax) {

        if (depth == 0 || isGameOver(board)) {
            return evaluate(board);
        }

        int color = isMax ? aiColor : playerColor;
        List<Point> moves = getValidMoves(board, color);

        // 🔥 PASS TURN
        if (moves.isEmpty()) {
            return minimax(board, depth - 1, alpha, beta, !isMax);
        }

        // move ordering
        moves.sort((a, b) -> WEIGHTS[b.x][b.y] - WEIGHTS[a.x][a.y]);

        if (isMax) {
            int maxEval = Integer.MIN_VALUE;

            for (Point move : moves) {
                int[][] newBoard = copyBoard(board);
                makeMove(newBoard, move.x, move.y, aiColor);

                int eval = minimax(newBoard, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);

                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;

        } else {
            int minEval = Integer.MAX_VALUE;

            for (Point move : moves) {
                int[][] newBoard = copyBoard(board);
                makeMove(newBoard, move.x, move.y, playerColor);

                int eval = minimax(newBoard, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);

                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }

    // ================= SOFTMAX =================
    private Point selectMoveBySoftmax(List<MoveEval> moves) {

        double temperature;

        switch (level) {
            case "Dễ": temperature = 1.0; break;
            case "Trung bình": temperature = 0.5; break;
            default: temperature = 0.2; // Khó
        }

        int maxScore = moves.stream().mapToInt(m -> m.score).max().getAsInt();

        double sum = 0;
        double[] probs = new double[moves.size()];

        for (int i = 0; i < moves.size(); i++) {
            probs[i] = Math.exp((moves.get(i).score - maxScore) / temperature);
            sum += probs[i];
        }

        for (int i = 0; i < probs.length; i++) {
            probs[i] /= sum;
        }

        double r = Math.random();
        double cumulative = 0;

        for (int i = 0; i < probs.length; i++) {
            cumulative += probs[i];
            if (r <= cumulative) {
                return moves.get(i).move;
            }
        }

        return moves.get(0).move;
    }

    // ================= EVALUATE =================
    private int evaluate(int[][] board) {
        int score = 0;

        int aiCount = 0;
        int playerCount = 0;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (board[i][j] == aiColor) {
                    score += WEIGHTS[i][j];
                    aiCount++;
                } else if (board[i][j] == playerColor) {
                    score -= WEIGHTS[i][j];
                    playerCount++;
                }
            }
        }

        // quân
        score += (aiCount - playerCount) * 2;

        // mobility
        int mobility = getValidMoves(board, aiColor).size()
                - getValidMoves(board, playerColor).size();
        score += mobility * 5;

        return score;
    }

    // ================= LOGIC =================
    private List<Point> getValidMoves(int[][] board, int color) {
        List<Point> moves = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (board[r][c] == 0 && canFlip(board, r, c, color)) {
                    moves.add(new Point(r, c));
                }
            }
        }
        return moves;
    }

    private boolean canFlip(int[][] board, int r, int c, int color) {
        int opp = (color == 1) ? 2 : 1;
        int[] dr = {-1,-1,-1,0,0,1,1,1};
        int[] dc = {-1,0,1,-1,1,-1,0,1};

        for (int i = 0; i < 8; i++) {
            int nr = r + dr[i], nc = c + dc[i];
            boolean foundOpp = false;

            while (nr>=0 && nr<8 && nc>=0 && nc<8 && board[nr][nc] == opp) {
                nr += dr[i];
                nc += dc[i];
                foundOpp = true;
            }

            if (foundOpp && nr>=0 && nr<8 && nc>=0 && nc<8 && board[nr][nc] == color) {
                return true;
            }
        }
        return false;
    }

    private void makeMove(int[][] board, int r, int c, int color) {
        board[r][c] = color;

        int opp = (color == 1) ? 2 : 1;
        int[] dr = {-1,-1,-1,0,0,1,1,1};
        int[] dc = {-1,0,1,-1,1,-1,0,1};

        for (int i = 0; i < 8; i++) {
            int nr = r + dr[i], nc = c + dc[i];
            List<Point> flip = new ArrayList<>();

            while (nr>=0 && nr<8 && nc>=0 && nc<8 && board[nr][nc] == opp) {
                flip.add(new Point(nr,nc));
                nr += dr[i];
                nc += dc[i];
            }

            if (nr>=0 && nr<8 && nc>=0 && nc<8 && board[nr][nc] == color) {
                for (Point p : flip) board[p.x][p.y] = color;
            }
        }
    }

    private boolean isGameOver(int[][] board) {
        return getValidMoves(board, 1).isEmpty()
                && getValidMoves(board, 2).isEmpty();
    }

    private int[][] copyBoard(int[][] old) {
        int[][] n = new int[8][8];
        for (int i = 0; i < 8; i++) {
            System.arraycopy(old[i], 0, n[i], 0, 8);
        }
        return n;
    }

    private int countEmpty(int[][] board) {
        int c = 0;
        for (int[] row : board)
            for (int cell : row)
                if (cell == 0) c++;
        return c;
    }

    // ================= HELPER =================
    class MoveEval {
        Point move;
        int score;

        MoveEval(Point m, int s) {
            move = m;
            score = s;
        }
    }
}