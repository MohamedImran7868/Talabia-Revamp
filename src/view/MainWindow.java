package src.view;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/** The application window, which switches between the menu, the setup of a new game, and the game. */
public class MainWindow implements AppView {

    private static final String STYLESHEET = "/assets/style.css";

    private final Stage stage;
    private final int rows;
    private final int cols;
    private final StackPane root = new StackPane();
    private MenuScreen menuScreen;
    private SetupScreen setupScreen;
    private GameScreen gameScreen;

    /** Prepares a window for a board of the given size. */
    public MainWindow(Stage stage, int rows, int cols) {
        this.stage = stage;
        this.rows = rows;
        this.cols = cols;
    }

    @Override
    public GameView open(Actions actions) {
        menuScreen = new MenuScreen(actions);
        setupScreen = new SetupScreen(actions);
        gameScreen = new GameScreen(rows, cols, actions);

        Scene scene = new Scene(root, 1150, 800);
        scene.getStylesheets().add(stylesheet());
        stage.setScene(scene);
        stage.setTitle("Talabia Chess");
        stage.getIcons().add(Logo.image());
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.setOnCloseRequest(event -> {
            event.consume(); // the controller decides whether to close
            actions.quit();
        });
        showMenu();
        stage.show();
        return gameScreen;
    }

    @Override
    public void showMenu() {
        gameScreen.stopAnimation();
        root.getChildren().setAll(menuScreen);
    }

    @Override
    public void showSetup() {
        gameScreen.stopAnimation();
        root.getChildren().setAll(setupScreen);
    }

    @Override
    public void showGame() {
        root.getChildren().setAll(gameScreen);
        gameScreen.requestFocus(); // so that the space bar does not press "New game"
    }

    @Override
    public Optional<Path> chooseFileToSave() {
        FileChooser chooser = createFileChooser("Save game");
        chooser.setInitialFileName("talabia-game.txt");
        return toPath(chooser.showSaveDialog(stage));
    }

    @Override
    public Optional<Path> chooseFileToLoad() {
        return toPath(createFileChooser("Load game").showOpenDialog(stage));
    }

    @Override
    public boolean confirmLeavingGame() {
        ButtonType leave = new ButtonType("Leave game", ButtonData.OK_DONE);
        ButtonType stay = new ButtonType("Keep playing", ButtonData.CANCEL_CLOSE);
        Alert alert = createAlert(Alert.AlertType.CONFIRMATION, "Leave this game?",
                "The latest moves are not saved and will be lost.");
        alert.getButtonTypes().setAll(leave, stay);
        // Pressing Enter should keep the game, not lose it.
        ((Button) alert.getDialogPane().lookupButton(leave)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(stay)).setDefaultButton(true);
        return alert.showAndWait().filter(answer -> answer == leave).isPresent();
    }

    @Override
    public void showError(String title, String message) {
        createAlert(Alert.AlertType.ERROR, title, message).showAndWait();
    }

    @Override
    public void close() {
        stage.close();
    }

    /** Creates a message in the style of the game. */
    private Alert createAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(stage);
        alert.setTitle("Talabia Chess");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.setGraphic(null);
        alert.getDialogPane().getStylesheets().add(stylesheet());
        return alert;
    }

    /** Creates a file chooser that shows text files. */
    private static FileChooser createFileChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Talabia saved game", "*.txt"));
        return chooser;
    }

    /** Converts the answer of a file chooser, which is null if the player cancels. */
    private static Optional<Path> toPath(File file) {
        return Optional.ofNullable(file).map(File::toPath);
    }

    /** Returns the address of the style sheet. */
    private static String stylesheet() {
        return MainWindow.class.getResource(STYLESHEET).toExternalForm();
    }
}
