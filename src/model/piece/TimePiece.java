package src.model.piece;

import java.util.*;
import src.model.board.Board;
import src.model.util.Position;

public class TimePiece extends Piece {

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
}