package src.view;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.piece.PointPiece;

/**
 * Creates the picture for a piece.
 *
 * <p>Design pattern: Factory. The board view asks for a picture without knowing
 * which image file belongs to which piece.
 */
public final class PieceViewFactory {

    private static final int PIECE_SIZE = 65;

    /** Not meant to be created: this class only has static methods. */
    private PieceViewFactory() {
    }

    /** Creates the picture for a piece, upside down for a Point heading back. */
    public static Node create(Piece piece) {
        String side = piece.getColor() == Color.BLUE ? "blue_" : "yellow_";
        String path = "/assets/pieces/" + side + piece.getName() + ".png";

        ImageView picture = new ImageView(
                new Image(PieceViewFactory.class.getResource(path).toExternalForm()));
        picture.setFitWidth(PIECE_SIZE);
        picture.setFitHeight(PIECE_SIZE);
        if (piece instanceof PointPiece point && point.isRotated()) {
            picture.setRotate(180);
        }
        return picture;
    }
}
