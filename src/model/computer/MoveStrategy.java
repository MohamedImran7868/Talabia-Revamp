package src.model.computer;

import java.util.Optional;
import src.model.Game;
import src.model.Move;

/**
 * A way of choosing moves.
 *
 * <p>Design pattern: Strategy. Each {@link Difficulty} uses a different strategy,
 * and the rest of the program does not need to know which one.
 */
public interface MoveStrategy {

    /**
     * Chooses a move for the player whose turn it is, without changing the game.
     * Returns empty if no move is possible.
     */
    Optional<Move> chooseMove(Game game);
}
