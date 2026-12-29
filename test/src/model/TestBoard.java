package src.model;

import src.model.piece.Piece;

/** An empty 6 by 7 board that tests in other packages can place pieces on. */
public class TestBoard {

    private final Board board = new Board(6, 7);

    /** Places the piece on its own square and returns it. */
    public Piece add(Piece piece) {
        board.placePiece(piece, piece.getPosition());
        return piece;
    }

    /** Returns the board under test. */
    public Board get() {
        return board;
    }
}
