package src.controller;

import java.util.List;
import src.model.Game;
import src.model.util.Position;
import src.view.GameView;

/**
 * Turns clicks on the board into moves in the game, and keeps the view up to
 * date.
 *
 * <p>The controller remembers which square is selected, but asks the game which
 * pieces can be selected and where they can move.
 */
public class GameController {

    private final Game game;
    private final GameView view;
    private Position selected;

    /** Connects a game to a view and draws the board for the first time. */
    public GameController(Game game, GameView view) {
        this.game = game;
        this.view = view;
        view.setOnSquareClicked(this::squareClicked);
        game.addListener(this::gameChanged);
        refresh();
    }

    /**
     * Moves the selected piece if it can go to the clicked square. Otherwise
     * selects the piece on that square, or clears the selection if the player
     * cannot select it.
     */
    private void squareClicked(Position clicked) {
        if (selected != null && game.move(selected, clicked)) {
            return; // gameChanged has already updated the view
        }
        selected = game.canSelect(clicked) ? clicked : null;
        refresh();
    }

    /** Clears the selection after a move, redraws, and announces any winner. */
    private void gameChanged() {
        selected = null;
        refresh();
        game.getWinner().ifPresent(view::showWinner);
    }

    /** Draws the current state of the game. */
    private void refresh() {
        List<Position> moves = selected == null ? List.of() : game.getLegalMoves(selected);
        view.showBoard(game.getBoardSnapshot(), selected, moves, game.getCurrentPlayer());
    }
}
