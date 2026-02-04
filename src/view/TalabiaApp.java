package src.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import src.game.*;

public class TalabiaApp extends Application {

    @Override
    public void start(Stage stage) {
    
        Game game = new Game();

        BoardView boardView = new BoardView(game);

        Scene scene = new Scene(boardView);

        stage.setScene(scene);
        stage.setTitle("Talabia Game");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
