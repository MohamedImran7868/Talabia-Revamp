package src.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import src.controller.GameController;
import src.model.Game;

/** Starts the application and connects the model, view and controller. */
public class TalabiaApp extends Application {

    @Override
    public void start(Stage stage) {
        Game game = new Game();
        BoardView boardView = new BoardView(game.getRows(), game.getCols());
        new GameController(game, boardView);

        stage.setScene(new Scene(boardView));
        stage.setTitle("Talabia Game");
        stage.show();
    }

    /** Launches the JavaFX application. */
    public static void main(String[] args) {
        launch(args);
    }
}
