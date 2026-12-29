package src.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import src.model.piece.Piece;
import src.model.util.Position;

/**
 * The squares of the board and the pieces standing on them.
 *
 * <p>The board only stores pieces. {@link Game} decides which moves are allowed,
 * and code outside this package can look at the board but not change it.
 */
public class Board {

    private final int rows;
    private final int cols;
    private final Map<Position, Piece> pieces = new HashMap<>();

    /** Creates an empty board of the given size. */
    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
    }

    /** Returns the number of rows. */
    public int getRows() {
        return rows;
    }

    /** Returns the number of columns. */
    public int getCols() {
        return cols;
    }

    /** Returns whether the position is a square on this board. */
    public boolean isWithinBounds(Position position) {
        return position.getRow() >= 0 && position.getRow() < rows
                && position.getCol() >= 0 && position.getCol() < cols;
    }

    /** Returns the piece on the square, or empty if there is none. */
    public Optional<Piece> getPieceAt(Position position) {
        return Optional.ofNullable(pieces.get(position));
    }

    /** Returns whether a piece stands on the square. */
    public boolean isOccupied(Position position) {
        return pieces.containsKey(position);
    }

    /** Returns a read-only copy of all pieces by position. */
    public Map<Position, Piece> getSnapshot() {
        return Map.copyOf(pieces);
    }

    /** Returns a copy of this board with copies of its pieces. */
    Board copy() {
        Board copy = new Board(rows, cols);
        pieces.forEach((position, piece) -> copy.pieces.put(position, piece.copy()));
        return copy;
    }

    /** Puts a piece on an empty square. */
    void placePiece(Piece piece, Position position) {
        if (isOccupied(position)) {
            throw new IllegalArgumentException("Position already occupied: " + position);
        }
        pieces.put(position, piece);
    }

    /** Clears the square. Does nothing if it is already empty. */
    void removePiece(Position position) {
        pieces.remove(position);
    }
}
