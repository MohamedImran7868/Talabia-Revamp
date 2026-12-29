package src.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import src.model.Game;
import src.model.InvalidSaveException;
import src.model.Match;
import src.model.SavedGame;
import src.model.computer.ComputerPlayer;
import src.view.AppView;
import src.view.GameView;

/**
 * Carries out the menu choices: starting, saving, loading and leaving games.
 *
 * <p>Each match gets its own {@link GameController}, which handles the board.
 */
public final class AppController implements AppView.Actions {

    private final AppView appView;
    private final GameView gameView;
    private Match match;
    private GameController gameController;
    private boolean unsavedMoves;

    /** Connects the controller to the window and opens the main menu. */
    public AppController(AppView appView) {
        this.appView = appView;
        this.gameView = appView.open(this);
    }

    @Override
    public void newGame() {
        if (canLeaveGame()) {
            leaveGame();
            appView.showSetup();
        }
    }

    @Override
    public void startGame(Optional<ComputerPlayer> computer) {
        play(new Match(new Game(), computer));
    }

    @Override
    public void playAgain() {
        startGame(match.computer());
    }

    @Override
    public void saveGame() {
        if (match == null || match.game().isGameOver()) {
            appView.showError("Nothing to save", "You can only save a game that is still going.");
            return;
        }
        Optional<Path> file = appView.chooseFileToSave();
        if (file.isEmpty()) {
            return;
        }
        try {
            SavedGame.save(match, file.get());
            unsavedMoves = false;
        } catch (IOException e) {
            appView.showError("The game was not saved", "The file could not be written.");
        }
    }

    @Override
    public void loadGame() {
        if (!canLeaveGame()) {
            return;
        }
        Optional<Path> file = appView.chooseFileToLoad();
        if (file.isEmpty()) {
            return;
        }
        try {
            play(SavedGame.load(file.get()));
        } catch (InvalidSaveException e) {
            appView.showError("The game was not loaded", e.getMessage());
        } catch (IOException e) {
            appView.showError("The game was not loaded", "The file could not be read.");
        }
    }

    @Override
    public void openMenu() {
        if (canLeaveGame()) {
            leaveGame();
            appView.showMenu();
        }
    }

    @Override
    public void quit() {
        if (canLeaveGame()) {
            appView.close();
        }
    }

    /** Shows a match and lets the players continue it. */
    private void play(Match newMatch) {
        leaveGame();
        match = newMatch;
        match.game().addListener((from, to) -> unsavedMoves = true);
        gameController = new GameController(match, gameView);
        appView.showGame();
        gameController.start();
    }

    /** Forgets the current match, if there is one. */
    private void leaveGame() {
        if (gameController != null) {
            gameController.stop();
        }
        gameController = null;
        match = null;
        unsavedMoves = false;
    }

    /** Asks the player before an unfinished game with unsaved moves is lost. */
    private boolean canLeaveGame() {
        boolean wouldLoseMoves = unsavedMoves && !match.game().isGameOver();
        return !wouldLoseMoves || appView.confirmLeavingGame();
    }
}
