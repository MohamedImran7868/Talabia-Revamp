package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.piece.PointPiece;
import src.model.util.Position;

/** Plays real moves through the game to check turns, transformation and winning. */
class GameTest {

    private static final String BLUE_START = "Plus Hourglass Time Sun Time Hourglass Plus";
    private static final String BLUE_TRANSFORMED = "Time Hourglass Plus Sun Plus Hourglass Time";

    private final Game game = new Game();

    @Test
    void startsWithTheLayoutFromTheAssignment() {
        assertEquals(BLUE_START, row(0));
        assertEquals("Point Point Point Point Point Point Point", row(1));
        assertEquals("- - - - - - -", row(2));
        assertEquals("- - - - - - -", row(3));
        assertEquals("Point Point Point Point Point Point Point", row(4));
        assertEquals(BLUE_START, row(5));
        assertEquals(Color.YELLOW, game.getCurrentPlayer());
    }

    @Test
    void timeAndPlusTransformAfterTwoTurnsAndNotBefore() {
        play(4, 0, 3, 0);
        play(1, 6, 2, 6);
        play(4, 1, 3, 1);
        assertEquals(BLUE_START, row(0));
        assertEquals(BLUE_START, row(5));

        play(1, 5, 2, 5);
        assertEquals(BLUE_TRANSFORMED, row(0));
        assertEquals(BLUE_TRANSFORMED, row(5));
    }

    @Test
    void timeAndPlusTransformBackAfterTwoMoreTurns() {
        play(4, 0, 3, 0);
        play(1, 6, 2, 6);
        play(4, 1, 3, 1);
        play(1, 5, 2, 5);
        play(4, 2, 3, 2);
        play(1, 4, 2, 4);
        play(4, 3, 3, 3);
        assertEquals(BLUE_TRANSFORMED, row(0));

        play(1, 3, 2, 3);
        assertEquals(BLUE_START, row(0));
        assertEquals(BLUE_START, row(5));
    }

    @Test
    void everyPieceTransformsWhenThereAreMoreOfOneKind() {
        play(5, 1, 3, 2);
        play(1, 6, 2, 6);
        play(3, 2, 1, 3);
        play(1, 5, 2, 5);
        play(1, 3, 2, 1);
        play(1, 0, 2, 0);
        assertEquals(BLUE_TRANSFORMED, row(0));

        play(2, 1, 0, 2); // captures a blue Plus, leaving one Plus and two Times
        play(2, 6, 3, 6);
        assertEquals("Plus Hourglass Hourglass Sun Time Hourglass Plus", row(0));
    }

    @Test
    void transformedPieceMovesLikeItsNewKind() {
        play(4, 0, 2, 0);
        play(1, 6, 2, 6);
        play(4, 1, 3, 1);
        play(1, 5, 2, 5);
        // The yellow corner piece was a Plus and is now a Time, so it moves
        // diagonally, up to and including the blue Point it can capture.
        assertEquals(Set.of(at(4, 1), at(3, 2), at(2, 3), at(1, 4)), movesFrom(5, 0));
    }

    @Test
    void rejectedMovesDoNotCountTowardsATurn() {
        play(4, 0, 3, 0);
        play(1, 6, 2, 6);
        play(4, 1, 3, 1);
        assertFalse(game.move(at(4, 2), at(3, 2)), "yellow cannot move on blue's turn");
        assertFalse(game.move(at(1, 5), at(1, 4)), "a Point cannot move sideways");
        assertFalse(game.move(at(2, 0), at(3, 0)), "an empty square cannot move");
        assertEquals(Color.BLUE, game.getCurrentPlayer());
        assertEquals(BLUE_START, row(0));
    }

    @Test
    void pointTurnsAroundAtTheEndOfTheBoard() {
        play(4, 0, 2, 0);
        play(1, 6, 2, 6);
        play(2, 0, 1, 0);
        play(1, 5, 2, 5);
        play(1, 0, 0, 0);
        play(1, 4, 2, 4);
        PointPiece point = (PointPiece) game.getBoardSnapshot().get(at(0, 0));
        assertTrue(point.isRotated());
        assertEquals(Set.of(at(1, 0), at(2, 0)), movesFrom(0, 0));
    }

    @Test
    void capturingTheSunEndsTheGame() {
        play(5, 1, 3, 2);
        play(1, 6, 2, 6);
        play(3, 2, 2, 4);
        play(1, 5, 2, 5);
        assertFalse(game.isGameOver());
        assertEquals(Optional.empty(), game.getWinner());

        play(2, 4, 0, 3);
        assertTrue(game.isGameOver());
        assertEquals(Optional.of(Color.YELLOW), game.getWinner());
        assertFalse(game.move(at(1, 0), at(2, 0)), "nobody can move after the game ends");
    }

    @Test
    void onlyTheCurrentPlayersPiecesCanBeSelected() {
        assertTrue(game.canSelect(at(4, 0)));
        assertFalse(game.canSelect(at(1, 0)), "blue is not to move");
        assertFalse(game.canSelect(at(2, 0)), "the square is empty");
        assertEquals(Set.of(), movesFrom(1, 0));
    }

    @Test
    void listenersHearAboutMovesButNotRejectedOnes() {
        int[] calls = { 0 };
        game.addListener((from, to) -> calls[0]++);
        game.move(at(4, 0), at(4, 1));
        assertEquals(0, calls[0]);
        play(4, 0, 3, 0);
        assertEquals(1, calls[0]);
    }

    @Test
    void historyRecordsMovesCapturesAndTransformations() {
        play(5, 1, 3, 2);
        play(1, 6, 2, 6);
        play(3, 2, 1, 3);
        play(1, 5, 2, 5);
        List<MoveRecord> history = game.getHistory();
        assertEquals(new MoveRecord(1, Color.YELLOW, PieceType.HOURGLASS,
                new Move(at(5, 1), at(3, 2)), Optional.empty(), false), history.get(0));
        assertEquals(new MoveRecord(3, Color.YELLOW, PieceType.HOURGLASS,
                new Move(at(3, 2), at(1, 3)), Optional.of(PieceType.POINT), false), history.get(2));
        assertEquals(new MoveRecord(4, Color.BLUE, PieceType.POINT,
                new Move(at(1, 5), at(2, 5)), Optional.empty(), true), history.get(3));
        assertEquals(4, history.size());
    }

    @Test
    void squaresAreNamedFromYellowsBottomLeftCorner() {
        assertEquals("A1", SquareName.of(at(5, 0)));
        assertEquals("G6", SquareName.of(at(0, 6)));
        assertEquals(Optional.of(at(3, 2)), SquareName.parse("C3"));
        assertEquals(Optional.empty(), SquareName.parse("H1"));
    }

    /** Makes a move that must be legal. */
    private void play(int fromRow, int fromCol, int toRow, int toCol) {
        assertTrue(game.move(at(fromRow, fromCol), at(toRow, toCol)),
                () -> at(fromRow, fromCol) + " to " + at(toRow, toCol) + " should be legal");
    }

    /** Returns where the current player can move the piece on a square. */
    private Set<Position> movesFrom(int row, int col) {
        return new HashSet<>(game.getLegalMoves(at(row, col)));
    }

    /** Describes a row from left to right, with "-" for an empty square. */
    private String row(int row) {
        StringBuilder names = new StringBuilder();
        for (int col = 0; col < game.getCols(); col++) {
            names.append(col == 0 ? "" : " ")
                    .append(Optional.ofNullable(game.getBoardSnapshot().get(at(row, col)))
                            .map(piece -> piece.getType().getDisplayName())
                            .orElse("-"));
        }
        return names.toString();
    }

    /** Shortens creating a position. */
    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
