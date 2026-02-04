package src.view;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;

public class PieceViewFactory {

    public static Node create(Piece piece) {
        Circle circle = new Circle(25);

        circle.setFill(
            piece.getColor() == Color.BLUE
                ? javafx.scene.paint.Color.BLUE
                : javafx.scene.paint.Color.YELLOW
        );

        Text label = new Text(piece.getClass().getSimpleName().substring(0, 1));
        label.setFill(javafx.scene.paint.Color.BLACK);

        StackPane stack = new StackPane(circle, label);
        return stack;
    }
}
