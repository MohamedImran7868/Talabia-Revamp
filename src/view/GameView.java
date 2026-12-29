package src.view;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import src.model.MoveRecord;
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

    /**
     * Shows whose turn it is and when the Time and Plus pieces change next.
     *
     * @param computer whether the computer makes this move
     */
    void showTurn(Color player, boolean computer, int turnNumber, int movesUntilTransformation);

    /**
     * Shows the moves made so far, oldest first, and who made them.
     *
     * @param computer the side the computer plays, or empty when two people play
     */
    void showHistory(List<MoveRecord> history, Optional<Color> computer);

    /** Tells the players who won. */
    void showWinner(Color winner);

    /**
     * Does slow work without freezing the screen.
     *
     * @param work   what to do, which must not use the view
     * @param onDone what to call with the result, back where clicks are handled
     */
    <T> void runInBackground(Supplier<T> work, Consumer<T> onDone);
}
