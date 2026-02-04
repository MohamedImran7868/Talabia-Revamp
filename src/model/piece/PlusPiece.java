package src.model.piece;

import java.util.*;
import src.model.board.Board;
import src.model.util.Position;

public class PlusPiece extends Piece {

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
}