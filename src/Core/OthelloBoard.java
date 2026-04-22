package Core;

import java.util.ArrayList;
import java.util.List;

public class OthelloBoard {
    public static final int EMPTY = 0;
    public static final int PLAYER_1 = 1;
    public static final int PLAYER_2 = 2;

    private final int[][] board = new int[8][8];

    public OthelloBoard() {
        reset();
    }

    public void reset() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                board[i][j] = EMPTY;
            }
        }

        board[3][3] = PLAYER_2;
        board[3][4] = PLAYER_1;
        board[4][3] = PLAYER_1;
        board[4][4] = PLAYER_2;
    }

    public int[][] getBoard() {
        return board;
    }

    public boolean isEmpty(int r, int c) {
        return board[r][c] == EMPTY;
    }

    public int getCell(int r, int c) {
        return board[r][c];
    }

    public boolean isValidMove(int r, int c, int p) {
        if (r < 0 || r >= 8 || c < 0 || c >= 8) return false;
        if (board[r][c] != EMPTY) return false;

        int o = (p == PLAYER_1) ? PLAYER_2 : PLAYER_1;
        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};

        for (int i = 0; i < 8; i++) {
            int x = r + dx[i];
            int y = c + dy[i];
            boolean found = false;

            while (x >= 0 && x < 8 && y >= 0 && y < 8) {
                if (board[x][y] == o) {
                    found = true;
                } else if (board[x][y] == p && found) {
                    return true;
                } else {
                    break;
                }
                x += dx[i];
                y += dy[i];
            }
        }
        return false;
    }

    public List<int[]> getFlips(int r, int c, int p) {
        List<int[]> result = new ArrayList<>();
        int o = (p == PLAYER_1) ? PLAYER_2 : PLAYER_1;
        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};

        for (int i = 0; i < 8; i++) {
            int x = r + dx[i];
            int y = c + dy[i];
            List<int[]> temp = new ArrayList<>();

            while (x >= 0 && x < 8 && y >= 0 && y < 8) {
                if (board[x][y] == o) {
                    temp.add(new int[]{x, y});
                } else if (board[x][y] == p) {
                    result.addAll(temp);
                    break;
                } else {
                    break;
                }
                x += dx[i];
                y += dy[i];
            }
        }

        return result;
    }

    public boolean applyMove(int r, int c, int p) {
        if (!isValidMove(r, c, p)) return false;

        List<int[]> flips = getFlips(r, c, p);
        board[r][c] = p;

        for (int[] pos : flips) {
            board[pos[0]][pos[1]] = p;
        }

        return true;
    }

    public boolean hasValidMove(int player) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (board[i][j] == EMPTY && isValidMove(i, j, player)) {
                    return true;
                }
            }
        }
        return false;
    }

    public int countPieces(int player) {
        int count = 0;
        for (int[] row : board) {
            for (int v : row) {
                if (v == player) count++;
            }
        }
        return count;
    }
}