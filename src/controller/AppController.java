package src.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import src.model.Game;
import src.model.InvalidSaveException;
import src.model.SavedGame;
import src.view.AppView;
import src.view.GameView;

/**
 * Carries out the menu choices: starting, saving, loading and leaving games.
 *
 * <p>Each game gets its own {@link GameController}, which handles the board.
 */
public final class AppController implements AppView.Actions {

    private final AppView appView;
    private final GameView gameView;
    private Game game;
    private boolean unsavedMoves;

    /** Connects the controller to the window and opens the main menu. */
    public AppController(AppView appView) {
        this.appView = appView;
        this.gameView = appView.open(this);
    }

    @Override
    public void newGame() {
        if (canLeaveGame()) {
            play(new Game());
        }
    }

    @Override
    public void saveGame() {
        if (game == null || game.isGameOver()) {
            appView.showError("Nothing to save", "You can only save a game that is still going.");
            return;
        }
        Optional<Path> file = appView.chooseFileToSave();
        if (file.isEmpty()) {
            return;
        }
        try {
            SavedGame.save(game, file.get());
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
            game = null;
            unsavedMoves = false;
            appView.showMenu();
        }
    }

    @Override
    public void quit() {
        if (canLeaveGame()) {
            appView.close();
        }
    }

    /** Shows a game and lets the players continue it. */
    private void play(Game newGame) {
        game = newGame;
        unsavedMoves = false;
        new GameController(newGame, gameView);
        newGame.addListener((from, to) -> unsavedMoves = true);
        appView.showGame();
    }

    /** Asks the player before an unfinished game with unsaved moves is lost. */
    private boolean canLeaveGame() {
        boolean wouldLoseMoves = unsavedMoves && !game.isGameOver();
        return !wouldLoseMoves || appView.confirmLeavingGame();
    }
}
