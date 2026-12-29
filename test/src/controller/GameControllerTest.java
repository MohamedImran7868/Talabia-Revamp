package src.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.model.Game;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.util.Position;
import src.view.GameView;

/** Clicks squares through the controller and checks what the view is told to show. */
class GameControllerTest {

    private final FakeView view = new FakeView();

    @BeforeEach
    void startGame() {
        new GameController(new Game(), view);
    }

    @Test
    void drawsTheBoardAtTheStart() {
        assertEquals(28, view.pieces.size());
        assertEquals(Color.YELLOW, view.bottomPlayer);
        assertNothingSelected();
    }

    @Test
    void clickingAPieceSelectsItAndHighlightsItsMoves() {
        view.click(4, 0);
        assertEquals(at(4, 0), view.selected);
        assertEquals(Set.of(at(3, 0), at(2, 0)), view.highlighted);
    }

    @Test
    void clickingAHighlightedSquareMovesThePieceAndFlipsTheBoard() {
        view.click(4, 0);
        view.click(2, 0);
        assertEquals("PointPiece", view.pieces.get(at(2, 0)).getName());
        assertNull(view.pieces.get(at(4, 0)));
        assertEquals(Color.BLUE, view.bottomPlayer);
        assertNothingSelected();
    }

    @Test
    void clickingAnotherOwnPieceChangesTheSelection() {
        view.click(4, 0);
        view.click(4, 1);
        assertEquals(at(4, 1), view.selected);
    }

    @Test
    void clickingASquareThePieceCannotReachClearsTheSelection() {
        view.click(4, 0);
        view.click(2, 5);
        assertNothingSelected();
        assertEquals(Color.YELLOW, view.bottomPlayer);
    }

    @Test
    void enemyPiecesCannotBeSelected() {
        view.click(1, 0);
        assertNothingSelected();
    }

    @Test
    void announcesTheWinnerOnceAndThenIgnoresClicks() {
        int[][] clicks = {
                { 5, 1 }, { 3, 2 }, { 1, 6 }, { 2, 6 }, { 3, 2 }, { 2, 4 },
                { 1, 5 }, { 2, 5 }, { 2, 4 }, { 0, 3 } };
        for (int[] click : clicks) {
            view.click(click[0], click[1]);
        }
        assertEquals(List.of(Color.YELLOW), view.winners);

        view.click(4, 0);
        assertNothingSelected();
        assertEquals(List.of(Color.YELLOW), view.winners);
    }

    /** Checks that no square is selected or highlighted. */
    private void assertNothingSelected() {
        assertNull(view.selected);
        assertEquals(Set.of(), view.highlighted);
    }

    /** Shortens creating a position. */
    private static Position at(int row, int col) {
        return new Position(row, col);
    }

    /** A view without a screen that remembers what it was last told to show. */
    private static class FakeView implements GameView {
        private Consumer<Position> handler;
        private Map<Position, Piece> pieces;
        private Position selected;
        private Set<Position> highlighted;
        private Color bottomPlayer;
        private final List<Color> winners = new ArrayList<>();

        /** Pretends that the player clicked a square. */
        void click(int row, int col) {
            handler.accept(at(row, col));
        }

        @Override
        public void setOnSquareClicked(Consumer<Position> newHandler) {
            handler = newHandler;
        }

        @Override
        public void showBoard(Map<Position, Piece> newPieces, Position newSelected,
                List<Position> newHighlighted, Color newBottomPlayer) {
            pieces = newPieces;
            selected = newSelected;
            highlighted = new HashSet<>(newHighlighted);
            bottomPlayer = newBottomPlayer;
        }

        @Override
        public void showWinner(Color winner) {
            winners.add(winner);
        }
    }
}
