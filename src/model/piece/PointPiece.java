package src.model.piece;

import java.util.*;
import src.model.Board;
import src.model.util.Position;

public class PointPiece extends Piece {

    private int direction; // 1 for Blue (down), -1 for Yellow (up)
    private boolean rotated;

    @Override
    public String getName() {
        return "PointPiece";
    }

    public PointPiece(Color color, Position position) {
        super(color, position);
        this.direction = (color == Color.BLUE) ? 1 : -1;
        this.rotated = false;
    }

    public void reverseDirection() {
        this.direction *= -1;
        this.rotated = !this.rotated;
    }

    public boolean isRotated() {
        return rotated;
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();

        int rowDelta = this.direction;

        // Check 1 step forward
        Position oneStep = new Position(position.getRow() + rowDelta, position.getCol());
        if (board.isWithinBounds(oneStep)) {
            if (!board.isOccupied(oneStep)) {
                moves.add(oneStep);

                // Check 2 steps forward only if 1 step is empty
                Position twoSteps = new Position(position.getRow() + (2 * rowDelta), position.getCol());
                if (board.isWithinBounds(twoSteps)) {
                    board.getPieceAt(twoSteps).ifPresentOrElse(
                            piece -> {
                                if (piece.getColor() != this.color) {
                                    moves.add(twoSteps); // Can capture
                                }
                            },
                            () -> moves.add(twoSteps) // Empty square
                    );
                }
            } else {
                // Can capture 1 step forward
                board.getPieceAt(oneStep).ifPresent(piece -> {
                    if (piece.getColor() != this.color) {
                        moves.add(oneStep);
                    }
                });
            }
        }

        return moves;
    }
}