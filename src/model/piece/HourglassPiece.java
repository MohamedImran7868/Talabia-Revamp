package src.model.piece;

import java.util.*;
import src.model.board.Board;
import src.model.util.Position;

public class HourglassPiece extends Piece {

    public HourglassPiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();

        int[][] offsets = {
            { 3,  2}, { 3, -2}, {-3,  2}, {-3, -2},
            { 2,  3}, { 2, -3}, {-2,  3}, {-2, -3}
        };

        for (int[] offset : offsets) {
            Position target = new Position(
                position.getRow() + offset[0],
                position.getCol() + offset[1]
            );

            if (!board.isWithinBounds(target)) continue;

            board.getPieceAt(target).ifPresentOrElse(
                piece -> {
                    if (piece.getColor() != this.color) {
                        moves.add(target); // capture
                    }
                },
                () -> moves.add(target) // empty square
            );
        }

        return moves;
    }
}
