package src.view;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.util.Position;

/**
 * What the controller needs from a user interface.
 *
 * <p>It does not mention JavaFX, so another user interface can replace
 * {@link BoardView} without any change to the model or the controller.
 */
public interface GameView {

    /** Sets what to call with the position of a square when the player clicks it. */
    void setOnSquareClicked(Consumer<Position> handler);

    /**
     * Draws the board.
     *
     * @param pieces      the pieces by position
     * @param selected    the selected square, or null if nothing is selected
     * @param highlighted the squares that the selected piece can move to
     * @param bottomPlayer  the player at the bottom of the screen
     */
    void showBoard(Map<Position, Piece> pieces, Position selected, List<Position> highlighted,
            Color bottomPlayer);

    /** Tells the players who won. */
    void showWinner(Color winner);
}
