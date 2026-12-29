package src.view;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.util.Position;

/**
 * What a {@code GameController} needs from the screen that shows a game.
 *
 * <p>It does not mention JavaFX, so another user interface can replace
 * {@link GameScreen} without any change to the model or the controller.
 */
public interface GameView {

    /** Sets what to call with the position of a square when the player clicks it. */
    void setOnSquareClicked(Consumer<Position> handler);

    /**
     * Draws the board at once, stopping any animation.
     *
     * @param pieces       the pieces by position
     * @param selected     the selected square, or null if nothing is selected
     * @param highlighted  the squares that the selected piece can move to
     * @param bottomPlayer the player at the bottom of the screen
     */
    void showBoard(Map<Position, Piece> pieces, Position selected, List<Position> highlighted,
            Color bottomPlayer);

    /**
     * Shows a piece moving, followed by everything that changed because of it.
     *
     * @param pieces       the pieces by position after the move
     * @param bottomPlayer the player at the bottom of the screen after the move
     * @param onFinished   what to call when the board has come to rest
     */
    void animateMove(Position from, Position to, Map<Position, Piece> pieces, Color bottomPlayer,
            Runnable onFinished);

    /** Shows whose turn it is and when the Time and Plus pieces change next. */
    void showTurn(Color player, int turnNumber, int movesUntilTransformation);

    /** Tells the players who won. */
    void showWinner(Color winner);
}
