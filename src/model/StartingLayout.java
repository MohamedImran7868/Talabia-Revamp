package src.model;

import java.util.List;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.util.Position;

/** Knows where every piece stands at the start of a game. */
final class StartingLayout {

    /** The pieces in each player's home row, from left to right. */
    private static final List<PieceType> HOME_ROW = List.of(
            PieceType.PLUS, PieceType.HOURGLASS, PieceType.TIME, PieceType.SUN,
            PieceType.TIME, PieceType.HOURGLASS, PieceType.PLUS);

    static final int ROWS = 6;
    static final int COLS = HOME_ROW.size();

    /** Not meant to be created: this class only has static methods. */
    private StartingLayout() {
    }

    /** Creates a board with both players' pieces in their starting squares. */
    static Board createBoard() {
        Board board = new Board(ROWS, COLS);
        placeSide(board, Color.BLUE, 0, 1);
        placeSide(board, Color.YELLOW, ROWS - 1, ROWS - 2);
        return board;
    }

    /** Places one player's home row, and a row of Points in front of it. */
    private static void placeSide(Board board, Color color, int homeRow, int pointRow) {
        for (int col = 0; col < COLS; col++) {
            place(board, HOME_ROW.get(col), color, new Position(homeRow, col));
            place(board, PieceType.POINT, color, new Position(pointRow, col));
        }
    }

    /** Creates one piece and puts it on the board. */
    private static void place(Board board, PieceType type, Color color, Position position) {
        board.placePiece(type.create(color, position), position);
    }
}
