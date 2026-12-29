package src.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.util.Position;

/**
 * One game of Talabia chess: whose turn it is, which moves are allowed, and who
 * has won.
 *
 * <p>All the rules live here and in the pieces. Nothing in the model knows about
 * the screen, so the same rules work with any user interface.
 */
public class Game {

    /** One turn is one yellow move plus one blue move. */
    private static final int MOVES_PER_TURN = 2;

    /** Time and Plus pieces change into each other every time this many turns pass. */
    private static final int TURNS_PER_TRANSFORMATION = 2;

    private final Board board = StartingLayout.createBoard();
    private final List<GameListener> listeners = new ArrayList<>();
    private Color currentPlayer = Color.YELLOW;
    private Color winner;
    private int moveCount = 0;

    /** Registers a listener that is told about every change to the game. */
    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    /** Returns the number of rows on the board. */
    public int getRows() {
        return board.getRows();
    }

    /** Returns the number of columns on the board. */
    public int getCols() {
        return board.getCols();
    }

    /** Returns the player who moves next, or who made the winning move. */
    public Color getCurrentPlayer() {
        return currentPlayer;
    }

    /** Returns a read-only copy of where every piece stands. */
    public Map<Position, Piece> getBoardSnapshot() {
        return board.getSnapshot();
    }

    /** Returns whether a Sun has been captured. */
    public boolean isGameOver() {
        return winner != null;
    }

    /** Returns the winner, or empty while the game is still going. */
    public Optional<Color> getWinner() {
        return Optional.ofNullable(winner);
    }

    /** Returns whether the square holds a piece that the current player may pick up. */
    public boolean canSelect(Position position) {
        return !isGameOver() && board.getPieceAt(position)
                .filter(piece -> piece.getColor() == currentPlayer)
                .isPresent();
    }

    /**
     * Returns the squares that the piece on the given square may move to now.
     * The list is empty when the current player cannot move that piece.
     */
    public List<Position> getLegalMoves(Position from) {
        if (!canSelect(from)) {
            return List.of();
        }
        return board.getPieceAt(from).orElseThrow().getPossibleMoves(board);
    }

    /**
     * Moves a piece for the current player, capturing any enemy piece on the
     * target square.
     *
     * @return true if the move was made, false if the rules do not allow it
     */
    public boolean move(Position from, Position to) {
        if (!getLegalMoves(from).contains(to)) {
            return false;
        }

        Optional<Piece> captured = board.getPieceAt(to);
        movePiece(from, to);

        if (captured.filter(Piece::endsGameWhenCaptured).isPresent()) {
            winner = currentPlayer;
        } else {
            endMove();
        }

        listeners.forEach(GameListener::gameChanged);
        return true;
    }

    /** Moves the piece on the board and lets it react to its new square. */
    private void movePiece(Position from, Position to) {
        Piece piece = board.getPieceAt(from).orElseThrow();
        board.removePiece(to);
        board.removePiece(from);
        board.placePiece(piece, to);
        piece.moveTo(to, board);
    }

    /** Hands over to the other player and transforms the pieces when it is time. */
    private void endMove() {
        currentPlayer = currentPlayer.opposite();
        moveCount++;
        if (moveCount % (MOVES_PER_TURN * TURNS_PER_TRANSFORMATION) == 0) {
            transformPieces();
        }
    }

    /**
     * Replaces every piece with the piece it transforms into, on the same square.
     * Each piece decides for itself what that is, so only Time and Plus pieces
     * change.
     */
    private void transformPieces() {
        for (Piece piece : board.getSnapshot().values()) {
            Position position = piece.getPosition();
            board.removePiece(position);
            board.placePiece(piece.transformed(), position);
        }
    }
}
