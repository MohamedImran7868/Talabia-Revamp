package src.model.piece;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import src.model.TestBoard;
import src.model.piece.Piece.Color;
import src.model.util.Position;

/** Checks where each kind of piece may move on a 6 row by 7 column board. */
class PieceMovesTest {

    private final TestBoard board = new TestBoard();

    @Test
    void pointMovesOneOrTwoStepsForward() {
        assertMoves(board.add(new PointPiece(Color.YELLOW, at(4, 3))), at(3, 3), at(2, 3));
        assertMoves(board.add(new PointPiece(Color.BLUE, at(1, 0))), at(2, 0), at(3, 0));
    }

    @Test
    void pointCannotSkipOverAPiece() {
        Piece point = board.add(new PointPiece(Color.YELLOW, at(4, 3)));
        board.add(new SunPiece(Color.YELLOW, at(3, 3)));
        assertMoves(point);
    }

    @Test
    void pointCapturesTheEnemyInFrontButNotBeyondIt() {
        Piece point = board.add(new PointPiece(Color.YELLOW, at(4, 3)));
        board.add(new SunPiece(Color.BLUE, at(3, 3)));
        assertMoves(point, at(3, 3));
    }

    @Test
    void pointCapturesTwoStepsAheadWhenThePathIsClear() {
        Piece point = board.add(new PointPiece(Color.YELLOW, at(4, 3)));
        board.add(new SunPiece(Color.BLUE, at(2, 3)));
        assertMoves(point, at(3, 3), at(2, 3));
    }

    @Test
    void pointStopsAtTheEdge() {
        assertMoves(board.add(new PointPiece(Color.YELLOW, at(1, 3))), at(0, 3));
    }

    @Test
    void hourglassMovesInAnLShape() {
        assertMoves(board.add(new HourglassPiece(Color.YELLOW, at(2, 3))),
                at(0, 2), at(0, 4), at(1, 1), at(1, 5), at(3, 1), at(3, 5), at(4, 2), at(4, 4));
    }

    @Test
    void hourglassSkipsOverPieces() {
        Piece hourglass = board.add(new HourglassPiece(Color.YELLOW, at(5, 0)));
        board.add(new PointPiece(Color.YELLOW, at(4, 0)));
        board.add(new PointPiece(Color.BLUE, at(4, 1)));
        board.add(new PlusPiece(Color.YELLOW, at(5, 1)));
        assertMoves(hourglass, at(3, 1), at(4, 2));
    }

    @Test
    void timeMovesDiagonallyAnyDistance() {
        assertMoves(board.add(new TimePiece(Color.YELLOW, at(2, 3))),
                at(1, 2), at(0, 1), at(1, 4), at(0, 5),
                at(3, 2), at(4, 1), at(5, 0), at(3, 4), at(4, 5), at(5, 6));
    }

    @Test
    void timeStopsAtOwnPiecesAndCapturesEnemies() {
        Piece time = board.add(new TimePiece(Color.YELLOW, at(5, 0)));
        board.add(new SunPiece(Color.BLUE, at(3, 2)));
        assertMoves(time, at(4, 1), at(3, 2));

        Piece blocked = board.add(new TimePiece(Color.YELLOW, at(5, 6)));
        board.add(new PointPiece(Color.YELLOW, at(4, 5)));
        assertMoves(blocked);
    }

    @Test
    void plusMovesStraightAnyDistance() {
        assertMoves(board.add(new PlusPiece(Color.YELLOW, at(2, 3))),
                at(0, 3), at(1, 3), at(3, 3), at(4, 3), at(5, 3),
                at(2, 0), at(2, 1), at(2, 2), at(2, 4), at(2, 5), at(2, 6));
    }

    @Test
    void plusStopsAtOwnPiecesAndCapturesEnemies() {
        Piece plus = board.add(new PlusPiece(Color.YELLOW, at(5, 0)));
        board.add(new PointPiece(Color.YELLOW, at(5, 2)));
        board.add(new SunPiece(Color.BLUE, at(3, 0)));
        assertMoves(plus, at(5, 1), at(4, 0), at(3, 0));
    }

    @Test
    void sunMovesOneStepInAnyDirection() {
        assertMoves(board.add(new SunPiece(Color.YELLOW, at(2, 3))),
                at(1, 2), at(1, 3), at(1, 4), at(2, 2), at(2, 4), at(3, 2), at(3, 3), at(3, 4));
    }

    @Test
    void sunCapturesEnemiesButNotOwnPieces() {
        Piece sun = board.add(new SunPiece(Color.YELLOW, at(5, 0)));
        board.add(new PointPiece(Color.YELLOW, at(4, 0)));
        board.add(new PointPiece(Color.BLUE, at(4, 1)));
        assertMoves(sun, at(4, 1), at(5, 1));
    }

    @Test
    void timeAndPlusTransformIntoEachOtherInPlace() {
        Piece plus = new TimePiece(Color.BLUE, at(2, 3)).transformed();
        assertInstanceOf(PlusPiece.class, plus);
        assertEquals(Color.BLUE, plus.getColor());
        assertEquals(at(2, 3), plus.getPosition());

        Piece time = new PlusPiece(Color.YELLOW, at(1, 1)).transformed();
        assertInstanceOf(TimePiece.class, time);
        assertEquals(Color.YELLOW, time.getColor());
        assertEquals(at(1, 1), time.getPosition());
    }

    @Test
    void otherPiecesNeverTransform() {
        for (Piece piece : new Piece[] {
                new PointPiece(Color.BLUE, at(1, 0)),
                new HourglassPiece(Color.BLUE, at(0, 1)),
                new SunPiece(Color.BLUE, at(0, 3)) }) {
            assertSame(piece, piece.transformed());
        }
    }

    /** Checks that a piece can move to exactly the expected squares. */
    private void assertMoves(Piece piece, Position... expected) {
        assertEquals(Set.of(expected), new HashSet<>(piece.getPossibleMoves(board.get())));
    }

    /** Shortens creating a position. */
    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
