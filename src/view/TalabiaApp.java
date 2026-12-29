package src.view;

import javafx.application.Application;
import javafx.stage.Stage;
import src.controller.AppController;
import src.model.Game;

/** Starts the application and connects the window to its controller. */
public class TalabiaApp extends Application {

    @Override
    public void start(Stage stage) {
        new AppController(new MainWindow(stage, Game.ROWS, Game.COLS));
    }

    /** Launches the JavaFX application. */
    public static void main(String[] args) {
        launch(args);
    }
}
