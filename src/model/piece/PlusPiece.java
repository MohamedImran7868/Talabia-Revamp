package src.model.piece;

import java.util.ArrayList;
import java.util.List;
import src.model.Board;
import src.model.util.Position;

/** Moves any distance horizontally or vertically. */
public class PlusPiece extends Piece {

    /** Creates a Plus piece. */
    public PlusPiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public PieceType getType() {
        return PieceType.PLUS;
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        addDirectionalMoves(board, moves, 1, 0); // down
        addDirectionalMoves(board, moves, -1, 0); // up
        addDirectionalMoves(board, moves, 0, 1); // right
        addDirectionalMoves(board, moves, 0, -1); // left
        return moves;
    }

    /** A Plus piece becomes a Time piece of the same color on the same square. */
    @Override
    public Piece transformed() {
        return new TimePiece(color, position);
    }
}
