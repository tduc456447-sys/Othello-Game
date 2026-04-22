package AI;

import Core.OthelloBoard;

public interface BotPlayer {
    int[] chooseMove(OthelloBoard board, int player);
}