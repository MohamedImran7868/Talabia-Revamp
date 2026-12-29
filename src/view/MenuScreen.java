package src.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;

/** The main menu. */
class MenuScreen extends VBox {

    private static final double PICTURE_SIZE = 150;

    /** Creates the menu. */
    MenuScreen(AppView.Actions actions) {
        super(14);
        HBox suns = new HBox(24,
                PieceViewFactory.create(PieceType.SUN, Color.YELLOW, PICTURE_SIZE),
                PieceViewFactory.create(PieceType.SUN, Color.BLUE, PICTURE_SIZE));
        suns.setAlignment(Pos.CENTER);

        Label title = new Label("Talabia Chess");
        title.getStyleClass().add("title");
        Label subtitle = new Label("Capture the other Sun to win");
        subtitle.getStyleClass().add("subtitle");

        Button newGame = createButton("New game", actions::newGame);
        newGame.getStyleClass().add("main-button");
        getChildren().addAll(suns, title, subtitle, newGame,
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
