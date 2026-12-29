package src.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

/** The main menu. */
class MenuScreen extends VBox {

    private static final double LOGO_SIZE = 190;

    /** Creates the menu. */
    MenuScreen(AppView.Actions actions) {
        super(14);
        ImageView logo = new ImageView(Logo.image());
        logo.setFitWidth(LOGO_SIZE);
        logo.setFitHeight(LOGO_SIZE);
        logo.setSmooth(true);

        Label title = new Label("Talabia Chess");
        title.getStyleClass().add("title");
        Label subtitle = new Label("Capture the other Sun to win");
        subtitle.getStyleClass().add("subtitle");

        Button newGame = createButton("New game", actions::newGame);
        newGame.getStyleClass().add("main-button");
        getChildren().addAll(logo, title, subtitle, newGame,
                createButton("Load game", actions::loadGame),
                createButton("Quit", actions::quit));
        setAlignment(Pos.CENTER);
        getStyleClass().add("menu-screen");
    }

    /** Creates a wide menu button. */
    private static Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("menu-button");
        button.setOnAction(event -> action.run());
        return button;
    }
}
