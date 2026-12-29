package src.controller;

import java.util.List;
import java.util.Optional;
import src.model.Game;
import src.model.Match;
import src.model.Move;
import src.model.computer.ComputerPlayer;
import src.model.piece.Piece.Color;
import src.model.util.Position;
import src.view.GameView;

/**
 * Turns clicks on the board into moves in one match, lets the computer move when
 * it is its turn, and keeps the view up to date.
 *
 * <p>The controller remembers which square is selected, but asks the game which
 * pieces can be selected and where they can move.
 */
public class GameController {

    private final Match match;
    private final Game game;
    private final GameView view;
    private Position selected;
    private boolean busy;
    private boolean stopped;

    /** Connects a match to a view. Nothing happens until {@link #start}. */
    public GameController(Match match, GameView view) {
        this.match = match;
        this.game = match.game();
        this.view = view;
    }

    /** Draws the board and lets the first player move. */
    public void start() {
        view.setOnSquareClicked(this::squareClicked);
        game.addListener(this::moveMade);
        nextMove();
    }

    /** Leaves the match, so that a move the computer is still choosing is not made. */
    public void stop() {
        stopped = true;
    }

    /**
     * Moves the selected piece if it can go to the clicked square. Otherwise
     * selects the piece on that square, or clears the selection if the player
     * cannot select it. Clicks are ignored during animations and while the
     * computer is thinking.
     */
    private void squareClicked(Position clicked) {
        if (busy || (selected != null && game.move(selected, clicked))) {
            return; // moveMade updates the view after a move
        }
        selected = game.canSelect(clicked) ? clicked : null;
        refresh();
    }

    /** Clears the selection and animates the move that was just made. */
    private void moveMade(Position from, Position to) {
        selected = null;
        busy = true;
        view.animateMove(from, to, game.getBoardSnapshot(), getBottomPlayer(), this::nextMove);
    }

    /** Announces the winner, or lets the next player or the computer move. */
    private void nextMove() {
        if (stopped) {
            return;
        }
        busy = match.isComputerToMove();
        refresh();
        game.getWinner().ifPresent(view::showWinner);
        if (busy) {
            Game copy = game.copy(); // the computer must not touch the game on the screen
            view.runInBackground(() -> match.computer().orElseThrow().chooseMove(copy),
                    this::makeComputerMove);
        }
    }

    /** Makes the move that the computer chose, unless the match was left meanwhile. */
    private void makeComputerMove(Optional<Move> chosen) {
        if (!stopped) {
            chosen.ifPresent(move -> game.move(move.from(), move.to()));
        }
    }

    /** Draws the current state of the game. */
    private void refresh() {
        List<Position> moves = selected == null ? List.of() : game.getLegalMoves(selected);
        view.showBoard(game.getBoardSnapshot(), selected, moves, getBottomPlayer());
        view.showTurn(game.getCurrentPlayer(), match.isComputerToMove(), game.getTurnNumber(),
                game.getMovesUntilTransformation());
        view.showHistory(game.getHistory(), match.computer().map(ComputerPlayer::color));
    }

    /** Returns who sits at the bottom: the person, or whoever moves next if there are two. */
    private Color getBottomPlayer() {
        return match.computer()
                .map(computer -> computer.color() == Color.YELLOW ? Color.BLUE : Color.YELLOW)
                .orElse(game.getCurrentPlayer());
    }
}
