package src.controller;

import java.util.List;
import src.model.Game;
import src.model.util.Position;
import src.view.GameView;

/**
 * Turns clicks on the board into moves in one game, and keeps the view up to
 * date.
 *
 * <p>The controller remembers which square is selected, but asks the game which
 * pieces can be selected and where they can move.
 */
public class GameController {

    private final Game game;
    private final GameView view;
    private Position selected;
    private boolean animating;

    /** Connects a game to a view and draws the board for the first time. */
    public GameController(Game game, GameView view) {
        this.game = game;
        this.view = view;
        view.setOnSquareClicked(this::squareClicked);
        game.addListener(this::moveMade);
        refresh();
    }

    /**
     * Moves the selected piece if it can go to the clicked square. Otherwise
     * selects the piece on that square, or clears the selection if the player
     * cannot select it. Clicks are ignored while a move is being animated.
     */
    private void squareClicked(Position clicked) {
        if (animating || (selected != null && game.move(selected, clicked))) {
            return; // moveMade updates the view after a move
        }
        selected = game.canSelect(clicked) ? clicked : null;
        refresh();
    }

    /** Clears the selection and animates the move that was just made. */
    private void moveMade(Position from, Position to) {
        selected = null;
        animating = true;
        view.animateMove(from, to, game.getBoardSnapshot(), game.getCurrentPlayer(),
                this::moveShown);
    }

    /** Lets the next player move, or announces the winner, once a move is on the screen. */
    private void moveShown() {
        animating = false;
        refresh();
        game.getWinner().ifPresent(view::showWinner);
    }

    /** Draws the current state of the game. */
    private void refresh() {
        List<Position> moves = selected == null ? List.of() : game.getLegalMoves(selected);
        view.showBoard(game.getBoardSnapshot(), selected, moves, game.getCurrentPlayer());
        view.showTurn(game.getCurrentPlayer(), game.getTurnNumber(),
                game.getMovesUntilTransformation());
    }
}
