package src.model.piece;

import java.util.*;
import src.model.Board;
import src.model.util.Position;

public class PlusPiece extends Piece {

    @Override
    public String getName() {
        return "PlusPiece";
    }

    public PlusPiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();

        addDirectionalMoves(board, moves, 1, 0); // Down
        addDirectionalMoves(board, moves, -1, 0); // Up
        addDirectionalMoves(board, moves, 0, 1); // Right
        addDirectionalMoves(board, moves, 0, -1); // Left

        return moves;
    }

    /** A Plus piece becomes a Time piece of the same color on the same square. */
    @Override
    public Piece transformed() {
        return new TimePiece(color, position);
    }
}
