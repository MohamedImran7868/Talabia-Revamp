package src.model.piece;

import java.util.ArrayList;
import java.util.List;
import src.model.Board;
import src.model.util.Position;

/** Moves one or two steps forward, and turns around at the end of the board. */
public class PointPiece extends Piece {

    private static final int MAX_STEPS = 2;

    /** The row step for moving forward: 1 is down the board and -1 is up. */
    private int direction;

    /** Creates a Point piece. */
    public PointPiece(Color color, Position position) {
        super(color, position);
        this.direction = startDirection(color);
    }

    @Override
    public PieceType getType() {
        return PieceType.POINT;
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        addDirectionalMoves(board, moves, direction, 0, MAX_STEPS);
        return moves;
    }

    /** Returns a copy that heads the same way. */
    @Override
    public Piece copy() {
        PointPiece copy = new PointPiece(color, position);
        copy.direction = direction;
        return copy;
    }

    /** Moves the piece and turns it around if it has reached either end of the board. */
    @Override
    public void moveTo(Position newPosition, Board board) {
        super.moveTo(newPosition, board);
        if (newPosition.getRow() == 0 || newPosition.getRow() == board.getRows() - 1) {
            turnAround();
        }
    }

    /** Makes the piece head the other way. */
    public void turnAround() {
        direction = -direction;
    }

    /** Returns whether the piece is heading back towards its own side. */
    public boolean isRotated() {
        return direction != startDirection(color);
    }

    /** Returns the row step that takes a player's Points towards the other side. */
    private static int startDirection(Color color) {
        return color == Color.BLUE ? 1 : -1;
    }
}
