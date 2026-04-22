package AI;

import Core.OthelloBoard;

import java.util.List;

public class GreedyBot implements BotPlayer {

    @Override
    public int[] chooseMove(OthelloBoard board, int player) {
        int[] bestMove = null;
        int bestScore = -1;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (!board.isValidMove(i, j, player)) continue;

                List<int[]> flips = board.getFlips(i, j, player);
                int score = flips.size();

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = new int[]{i, j};
                }
            }
        }

        return bestMove;
    }
}