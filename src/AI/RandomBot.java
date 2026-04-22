package AI;

import Core.OthelloBoard;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomBot implements BotPlayer {
    private final Random random = new Random();

    @Override
    public int[] chooseMove(OthelloBoard board, int player) {
        List<int[]> validMoves = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (board.isValidMove(i, j, player)) {
                    validMoves.add(new int[]{i, j});
                }
            }
        }

        if (validMoves.isEmpty()) return null;
        return validMoves.get(random.nextInt(validMoves.size()));
    }
}