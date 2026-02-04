package src.model.piece;

import java.util.*;
import src.model.board.Board;
import src.model.util.Position;


public class PointPiece extends Piece {

    public PointPiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();

        int rowDelta = (color == Color.BLUE) ? 1 : -1;

        addDirectionalMoves(board, moves, rowDelta, 0);

        return moves;
    }
}