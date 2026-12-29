package src.model.computer;

import java.util.Optional;
import java.util.Random;
import src.model.Game;
import src.model.Move;
import src.model.piece.Piece.Color;

/**
 * A computer opponent.
 *
 * @param color      the side it plays
 * @param difficulty how well it plays
 */
public record ComputerPlayer(Color color, Difficulty difficulty) {

    /**
     * Chooses a move for the player whose turn it is, without changing the game.
     * Returns empty if no move is possible.
     */
    public Optional<Move> chooseMove(Game game) {
        return difficulty.createStrategy(new Random()).chooseMove(game);
    }
}
