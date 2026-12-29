package src.model.piece;

import java.util.*;

import src.model.Board;
import src.model.util.Position;

public class TimePiece extends Piece {

    @Override
    public String getName() {
        return "TimePiece";
    }

    public TimePiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();

        addDirectionalMoves(board, moves, 1, 1); // Down-Right
        addDirectionalMoves(board, moves, 1, -1); // Down-Left
        addDirectionalMoves(board, moves, -1, 1); // Up-Right
        addDirectionalMoves(board, moves, -1, -1); // Up-Left

        return moves;
    }

    /** A Time piece becomes a Plus piece of the same color on the same square. */
    @Override
    public Piece transformed() {
        return new PlusPiece(color, position);
    }
}
