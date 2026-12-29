package src.model.piece;

import java.util.ArrayList;
import java.util.List;
import src.model.Board;
import src.model.util.Position;

/** Moves any distance diagonally. */
public class TimePiece extends Piece {

    /** Creates a Time piece. */
    public TimePiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public PieceType getType() {
        return PieceType.TIME;
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        addDirectionalMoves(board, moves, 1, 1); // down right
        addDirectionalMoves(board, moves, 1, -1); // down left
        addDirectionalMoves(board, moves, -1, 1); // up right
        addDirectionalMoves(board, moves, -1, -1); // up left
        return moves;
    }

    /** A Time piece becomes a Plus piece of the same color on the same square. */
    @Override
    public Piece transformed() {
        return new PlusPiece(color, position);
    }
}
