package src.model.piece;

import java.util.ArrayList;
import java.util.List;
import src.model.Board;
import src.model.util.Position;

/** Moves in an L shape and is the only piece that can skip over others. */
public class HourglassPiece extends Piece {

    /** The rows and columns covered by each L-shaped move. */
    private static final int[][] STEPS = {
            { 2, 1 }, { 2, -1 }, { -2, 1 }, { -2, -1 },
            { 1, 2 }, { 1, -2 }, { -1, 2 }, { -1, -2 }
    };

    /** Creates a Hourglass piece. */
    public HourglassPiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public PieceType getType() {
        return PieceType.HOURGLASS;
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        for (int[] step : STEPS) {
            addStep(board, moves, step[0], step[1]);
        }
        return moves;
    }
}
