package src.view;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// import javafx.scene.shape.Circle;
// import javafx.scene.text.Text;

import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.piece.PointPiece;
import src.model.util.Position;

public class PieceViewFactory {

    public static Node create(Piece piece, int gameRows) {
        // Fallback simple representation
        // Circle circle = new Circle(30);

        // circle.setFill(
        // piece.getColor() == Color.BLUE
        // ? javafx.scene.paint.Color.BLUE
        // : javafx.scene.paint.Color.YELLOW);

        // Text label = new Text(piece.getClass().getSimpleName().substring(0, 1));
        // label.setFill(javafx.scene.paint.Color.BLACK);

        String imagePath = (piece.getColor() == Color.BLUE ? "blue_" : "yellow_") + piece.getName() + ".png";
        Image image = new Image(PieceViewFactory.class.getResource("/assets/pieces/" + imagePath).toExternalForm());
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(65);
        imageView.setFitHeight(65);

        if (piece instanceof PointPiece point) {
            if ((point.getColor() == Color.BLUE && point.isRotated()) ||
                    (point.getColor() == Color.YELLOW && point.isRotated())) {
                imageView.setRotate(180);
            }
        }

        StackPane stack = new StackPane(imageView);

        return stack;
    }
}
