package src.model.piece;

import java.util.*;

import src.model.Board;
import src.model.util.Position;

public class HourglassPiece extends Piece {

    public HourglassPiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public String getName() {
        return "HourglassPiece";
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();

        // index starts from 0
        int[][] offsets = {
                { 2, 1 }, { 2, -1 }, { -2, 1 }, { -2, -1 },
                { 1, 2 }, { 1, -2 }, { -1, 2 }, { -1, -2 }
        };

        for (int[] offset : offsets) {
            Position target = new Position(
                    position.getRow() + offset[0],
                    position.getCol() + offset[1]);

            if (!board.isWithinBounds(target))
                continue;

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
