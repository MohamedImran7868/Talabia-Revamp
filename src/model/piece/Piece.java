package src.model.piece;

import java.util.List;
import src.model.Board;
import src.model.util.Position;

public abstract class Piece {

    protected final Color color;
    protected Position position;

    public enum Color {
        BLUE,
        YELLOW
    }

    public Piece(Color color, Position position) {
        this.color = color;
        this.position = position;
    }

    public Color getColor() {
        return color;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public abstract String getName();

    public abstract List<Position> getPossibleMoves(Board board);

    /**
     * Returns the piece this one becomes when the Time and Plus pieces transform.
     * Most pieces never change, so by default a piece stays itself.
     */
    public Piece transformed() {
        return this;
    }

    protected void addDirectionalMoves(Board board, List<Position> moves, int dx, int dy) {
        int x = position.getRow() + dx;
        int y = position.getCol() + dy;

        while (board.isWithinBounds(new Position(x, y))) {
            Position next = new Position(x, y);
            if (board.isOccupied(next)) {
                if (board.getPieceAt(next).get().getColor() != color) {
                    moves.add(next); // capture
                }
                break;
            }
            moves.add(next);
            x += dx;
            y += dy;
        }
    }
}
