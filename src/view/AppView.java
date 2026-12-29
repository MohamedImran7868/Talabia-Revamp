package src.view;

import java.nio.file.Path;
import java.util.Optional;
import src.model.computer.ComputerPlayer;

/**
 * What an {@code AppController} needs from the main window. Like
 * {@link GameView}, it does not mention JavaFX.
 */
public interface AppView {

    /** The choices that a player can make outside the board. */
    interface Actions {

        /** Opens the screen where a new game is set up. */
        void newGame();

        /** Starts a game against the computer, or between two people if it is empty. */
        void startGame(Optional<ComputerPlayer> computer);

        /** Starts another game with the same players. */
        void playAgain();

        /** Saves the current game. */
        void saveGame();

        /** Loads a saved game. */
        void loadGame();

        /** Leaves the current game for the main menu. */
        void openMenu();

        /** Closes the application. */
        void quit();
    }

    /**
     * Opens the window with the main menu. This must be called before anything else.
     *
     * @param actions carries out the player's choices
     * @return the part of the window that shows a game
     */
    GameView open(Actions actions);

    /** Shows the main menu. */
    void showMenu();

    /** Shows the screen where a new game is set up. */
    void showSetup();

    /** Shows the screen with the board. */
    void showGame();

    /** Lets the player choose where to save, or returns empty if they cancel. */
    Optional<Path> chooseFileToSave();

    /** Lets the player choose a saved game, or returns empty if they cancel. */
    Optional<Path> chooseFileToLoad();

    /** Asks whether to leave a game that is not saved. */
    boolean confirmLeavingGame();

    /** Tells the player that something went wrong. */
    void showError(String title, String message);

    /** Closes the window. */
    void close();
}
