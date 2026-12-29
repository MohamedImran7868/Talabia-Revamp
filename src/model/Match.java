package src.model;

import java.util.Optional;
import src.model.computer.ComputerPlayer;
import src.model.piece.Piece.Color;

/**
 * A game together with who is playing it: two people, or one person against the
 * computer.
 *
 * @param game     the game being played
 * @param computer the computer player, or empty when two people play
 */
public record Match(Game game, Optional<ComputerPlayer> computer) {

    /** Returns whether the computer has to make the next move. */
    public boolean isComputerToMove() {
        return !game.isGameOver() && isComputer(game.getCurrentPlayer());
    }

    /** Returns whether the computer plays the given color. */
    public boolean isComputer(Color color) {
        return computer.filter(player -> player.color() == color).isPresent();
    }
}
