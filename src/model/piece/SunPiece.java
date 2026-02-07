package src.model.piece;

import java.util.*;
import src.model.Board;
import src.model.util.Position;

public class SunPiece extends Piece {

    @Override
    public String getName() {
        return "SunPiece";
    }

    public SunPiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();

        int[] directions = { -1, 0, 1 };

        for (int dx : directions) {
            for (int dy : directions) {
                if (dx == 0 && dy == 0) {
                    continue; // Skip the current position
                }

                Position newPos = new Position(position.getRow() + dx, position.getCol() + dy);

                if (!board.isWithinBounds(newPos)) {
                    continue; // Skip if new position is out of bounds
                }

                board.getPieceAt(newPos).ifPresentOrElse(piece -> {
                    if (piece.getColor() != this.color) {
                        moves.add(newPos); // Can capture opponent's piece
                    }
                    // Don't add move if it's our own piece
                }, () -> {
                    moves.add(newPos); // Empty square
                });
            }
        }
        return moves;
    }

}
