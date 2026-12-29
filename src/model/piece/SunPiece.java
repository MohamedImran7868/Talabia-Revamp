package src.model.piece;

import java.util.ArrayList;
import java.util.List;
import src.model.Board;
import src.model.util.Position;

/** Moves one step in any direction. The game ends when it is captured. */
public class SunPiece extends Piece {

    /** Creates a Sun piece. */
    public SunPiece(Color color, Position position) {
        super(color, position);
    }

    @Override
    public PieceType getType() {
        return PieceType.SUN;
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        for (int rowStep = -1; rowStep <= 1; rowStep++) {
            for (int colStep = -1; colStep <= 1; colStep++) {
                // A step of (0, 0) lands on this piece itself, so addStep rejects it.
                addStep(board, moves, rowStep, colStep);
            }
        }
        return moves;
    }

    /** Capturing the Sun wins the game. */
    @Override
    public boolean endsGameWhenCaptured() {
        return true;
    }
}
