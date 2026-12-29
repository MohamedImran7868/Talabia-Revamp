package src.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.model.Game;
import src.model.Match;
import src.model.computer.ComputerPlayer;
import src.model.computer.Difficulty;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.util.Position;

/** Clicks squares through the controller and checks what the view is told to show. */
class GameControllerTest {

    private final FakeGameView view = new FakeGameView();

    @BeforeEach
    void startTwoPlayerMatch() {
        start(Optional.empty());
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
        assertEquals(PieceType.POINT, view.pieces.get(at(2, 0)).getType());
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

    @Test
    void showsTheTurnAndWhenPiecesTransform() {
        assertEquals("YELLOW 1 4", view.turn);
        view.click(4, 0);
        view.click(3, 0);
        assertEquals("BLUE 1 3", view.turn);
        view.click(1, 6);
        view.click(2, 6);
        assertEquals("YELLOW 2 2", view.turn);
    }

    @Test
    void showsTheMovesOfBothPlayers() {
        assertEquals(List.of(), view.history);
        view.click(4, 0);
        view.click(3, 0);
        view.click(1, 6);
        view.click(2, 6);
        assertEquals(List.of(Color.YELLOW, Color.BLUE),
                view.history.stream().map(record -> record.player()).toList());
        assertEquals(Optional.empty(), view.computer);
    }

    @Test
    void ignoresClicksWhileAMoveIsAnimated() {
        view.holdAnimations = true;
        view.click(4, 0);
        view.click(3, 0);
        view.click(1, 0);
        assertNothingSelected();

        view.finishAnimation();
        view.click(1, 0);
        assertEquals(at(1, 0), view.selected);
    }

    @Test
    void theComputerAnswersAndTheBoardStaysWithThePerson() {
        start(Optional.of(new ComputerPlayer(Color.BLUE, Difficulty.EASY)));
        view.click(4, 0);
        view.click(3, 0);
        assertEquals("YELLOW 2 2", view.turn);
        assertEquals(Color.YELLOW, view.bottomPlayer);
        assertEquals(2, view.history.size());
        assertEquals(Optional.of(Color.BLUE), view.computer);
    }

    @Test
    void theComputerMovesFirstWhenItPlaysYellow() {
        start(Optional.of(new ComputerPlayer(Color.YELLOW, Difficulty.EASY)));
        assertEquals("BLUE 1 3", view.turn);
        assertEquals(Color.BLUE, view.bottomPlayer);
    }

    @Test
    void ignoresClicksWhileTheComputerIsThinking() {
        view.holdThinking = true;
        start(Optional.of(new ComputerPlayer(Color.BLUE, Difficulty.EASY)));
        view.click(4, 0);
        view.click(3, 0);
        assertEquals("BLUE computer 1 3", view.turn);
        view.click(1, 0);
        view.click(4, 1);
        assertNothingSelected();

        view.finishThinking();
        assertEquals("YELLOW 2 2", view.turn);
    }

    @Test
    void theComputerDoesNotMoveInAMatchThatWasLeft() {
        view.holdThinking = true;
        GameController controller = start(Optional.of(
                new ComputerPlayer(Color.YELLOW, Difficulty.EASY)));
        controller.stop();
        view.finishThinking();
        assertEquals("YELLOW computer 1 4", view.turn);
    }

    /** Starts a new match on the fake view. */
    private GameController start(Optional<ComputerPlayer> computer) {
        GameController controller = new GameController(new Match(new Game(), computer), view);
        controller.start();
        return controller;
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
}
