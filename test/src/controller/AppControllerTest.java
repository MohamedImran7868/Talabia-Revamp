package src.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import src.model.computer.ComputerPlayer;
import src.model.computer.Difficulty;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.util.Position;
import src.view.AppView;
import src.view.GameView;

/** Uses the menu choices and checks what the window is told to show. */
class AppControllerTest {

    @TempDir
    Path folder;

    private final FakeAppView view = new FakeAppView();
    private final AppController controller = new AppController(view);

    @Test
    void newGameAsksForTheOpponentAndThenShowsAFreshBoard() {
        controller.newGame();
        assertEquals("setup", view.screen);
        controller.startGame(Optional.empty());
        assertEquals("game", view.screen);
        assertEquals("YELLOW 1 4", view.game.turn);
    }

    @Test
    void aSavedGameCanBeContinued() {
        view.file = folder.resolve("game.txt");
        startTwoPlayerGame();
        moveAPoint();
        controller.saveGame();
        startTwoPlayerGame();
        assertEquals("YELLOW 1 4", view.game.turn);

        controller.loadGame();
        assertEquals("BLUE 1 3", view.game.turn);
        assertEquals(PieceType.POINT, view.game.pieces.get(new Position(3, 0)).getType());
        view.game.click(1, 0);
        view.game.click(2, 0);
        assertEquals("YELLOW 2 2", view.game.turn);
        assertEquals(List.of(), view.errors);
    }

    @Test
    void asksBeforeLosingUnsavedMoves() {
        startTwoPlayerGame();
        controller.openMenu();
        assertEquals(0, view.questions, "no moves were made yet");

        startTwoPlayerGame();
        moveAPoint();
        view.leave = false;
        controller.openMenu();
        controller.newGame();
        controller.loadGame();
        controller.quit();
        assertEquals(4, view.questions);
        assertEquals("game", view.screen);
        assertEquals("BLUE 1 3", view.game.turn);
        assertFalse(view.closed);

        view.leave = true;
        controller.quit();
        assertTrue(view.closed);
    }

    @Test
    void doesNotAskAfterSavingButAsksAgainAfterAnotherMove() {
        view.file = folder.resolve("game.txt");
        startTwoPlayerGame();
        moveAPoint();
        controller.saveGame();
        controller.openMenu();
        assertEquals(0, view.questions);

        controller.loadGame();
        view.game.click(1, 0);
        view.game.click(2, 0);
        controller.openMenu();
        assertEquals(1, view.questions);
    }

    @Test
    void cancellingTheFileChoiceChangesNothing() {
        startTwoPlayerGame();
        moveAPoint();
        controller.saveGame();
        controller.loadGame();
        assertEquals("BLUE 1 3", view.game.turn);
        controller.openMenu();
        assertEquals(2, view.questions, "the game is still unsaved");
    }

    @Test
    void aBrokenFileIsReportedAndTheGameGoesOn() throws IOException {
        view.file = Files.writeString(folder.resolve("notes.txt"), "Buy milk");
        startTwoPlayerGame();
        controller.loadGame();
        view.file = folder.resolve("missing.txt");
        controller.loadGame();
        assertEquals(List.of("This is not a Talabia Chess saved game.", "The file could not be read."),
                view.errors);
        assertEquals("game", view.screen);
    }

    @Test
    void aGameAgainstTheComputerCanBeSavedWhileItThinks() {
        view.file = folder.resolve("game.txt");
        view.game.holdThinking = true;
        controller.startGame(Optional.of(new ComputerPlayer(Color.BLUE, Difficulty.EASY)));
        moveAPoint();
        controller.saveGame();
        controller.openMenu();
        assertEquals(0, view.questions);

        view.game.holdThinking = false;
        controller.loadGame();
        assertEquals("YELLOW 2 2", view.game.turn);
        assertEquals(Color.YELLOW, view.game.bottomPlayer);
    }

    @Test
    void playAgainKeepsTheSameOpponent() {
        controller.startGame(Optional.of(new ComputerPlayer(Color.YELLOW, Difficulty.EASY)));
        controller.playAgain();
        assertEquals("BLUE 1 3", view.game.turn);
        assertEquals(Color.BLUE, view.game.bottomPlayer);
    }

    /** Goes through the setup of a game between two people. */
    private void startTwoPlayerGame() {
        controller.newGame();
        controller.startGame(Optional.empty());
    }

    /** Moves Yellow's first Point one step in a new game. */
    private void moveAPoint() {
        view.game.click(4, 0);
        view.game.click(3, 0);
    }

    /** A window without a screen that answers questions with preset values. */
    private static class FakeAppView implements AppView {
        private final FakeGameView game = new FakeGameView();
        private final List<String> errors = new ArrayList<>();
        private String screen;
        private Path file;
        private boolean leave = true;
        private int questions;
        private boolean closed;

        @Override
        public GameView open(Actions actions) {
            screen = "menu";
            return game;
        }

        @Override
        public void showMenu() {
            screen = "menu";
        }

        @Override
        public void showSetup() {
            screen = "setup";
        }

        @Override
        public void showGame() {
            screen = "game";
        }

        @Override
        public Optional<Path> chooseFileToSave() {
            return Optional.ofNullable(file);
        }

        @Override
        public Optional<Path> chooseFileToLoad() {
            return Optional.ofNullable(file);
        }

        @Override
        public boolean confirmLeavingGame() {
            questions++;
            return leave;
        }

        @Override
        public void showError(String title, String message) {
            errors.add(message);
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}
