package src.model.piece;

import java.util.List;
import src.model.Board;
import src.model.util.Position;

/**
 * A piece on the board. Each kind of piece is a subclass that knows how it moves.
 *
 * <p>Design pattern: Template Method. {@link src.model.Game} runs every move the
 * same way and calls {@link #moveTo}, {@link #transformed} and
 * {@link #endsGameWhenCaptured}. Subclasses override only the steps where they
 * differ from an ordinary piece.
 */
public abstract class Piece {

    protected final Color color;
    protected Position position;

    /** The two players. */
    public enum Color {
        BLUE("Blue"),
        YELLOW("Yellow");

        private final String displayName;

        /** Links a player to the name shown on the screen. */
        Color(String displayName) {
            this.displayName = displayName;
        }

        /** Returns the player's name as shown on the screen and in saved games. */
        public String getDisplayName() {
            return displayName;
        }
    }

    /** Creates a piece for a player on the given square. */
    protected Piece(Color color, Position position) {
        this.color = color;
        this.position = position;
    }

    /** Returns the player who owns this piece. */
    public Color getColor() {
        return color;
    }

    /** Returns the square this piece stands on. */
    public Position getPosition() {
        return position;
    }

    /** Returns which kind of piece this is. */
    public abstract PieceType getType();

    /** Returns every square this piece can move to on the given board. */
    public abstract List<Position> getPossibleMoves(Board board);

    /** Returns an independent copy of this piece. */
    public Piece copy() {
        return getType().create(color, position);
    }

    /** Records that this piece now stands on a new square. */
    public void moveTo(Position newPosition, Board board) {
        this.position = newPosition;
    }

    /**
     * Returns the piece this one becomes when the Time and Plus pieces transform.
     * Most pieces never change, so by default a piece stays itself.
     */
    public Piece transformed() {
        return this;
    }

    /** Returns whether capturing this piece wins the game. */
    public boolean endsGameWhenCaptured() {
        return false;
    }

    /**
     * Adds the square that is the given number of rows and columns away, if it is
     * on the board and does not hold a piece of the same color.
     */
    protected void addStep(Board board, List<Position> moves, int rowStep, int colStep) {
        Position target = new Position(position.getRow() + rowStep, position.getCol() + colStep);
        if (board.isWithinBounds(target) && !holdsOwnPiece(board, target)) {
            moves.add(target);
        }
    }

    /**
     * Adds every square in one direction, up to the edge of the board, the last
     * square before a piece of the same color, or the first enemy piece.
     */
    protected void addDirectionalMoves(Board board, List<Position> moves, int rowStep, int colStep) {
        addDirectionalMoves(board, moves, rowStep, colStep, Integer.MAX_VALUE);
    }

    /** Does the same as the method above, but goes at most {@code maxSteps} squares. */
    protected void addDirectionalMoves(Board board, List<Position> moves, int rowStep, int colStep,
            int maxSteps) {
        Position next = new Position(position.getRow() + rowStep, position.getCol() + colStep);
        for (int step = 0; step < maxSteps && board.isWithinBounds(next); step++) {
            if (holdsOwnPiece(board, next)) {
                return;
            }
            moves.add(next);
            if (board.isOccupied(next)) {
                return; // an enemy piece can be captured but not passed
            }
            next = new Position(next.getRow() + rowStep, next.getCol() + colStep);
        }
    }

    /** Returns whether a piece of the same color stands on the square. */
    private boolean holdsOwnPiece(Board board, Position target) {
        return board.getPieceAt(target).filter(piece -> piece.color == color).isPresent();
    }
}
