package src.view;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.piece.PointPiece;

/**
 * Creates the picture for a piece.
 *
 * <p>Design pattern: Factory. The board view asks for a picture without knowing
 * which image file belongs to which piece.
 */
public final class PieceViewFactory {

    /** Images that are already loaded, so that redrawing the board is quick. */
    private static final Map<String, Image> IMAGES = new HashMap<>();

    /** The Time images have less empty space around them, so they are drawn smaller. */
    private static final double TIME_SCALE = 0.8;

    /** Not meant to be created: this class only has static methods. */
    private PieceViewFactory() {
    }

    /** Creates the picture for a piece, upside down for a Point heading back. */
    public static ImageView create(Piece piece, double size) {
        ImageView picture = create(piece.getType(), piece.getColor(), size);
        if (piece instanceof PointPiece point && point.isRotated()) {
            picture.setRotate(180);
        }
        return picture;
    }

    /** Creates the picture for a kind of piece. */
    public static ImageView create(PieceType type, Color color, double size) {
        String path = "/assets/pieces/" + color.getDisplayName().toLowerCase(Locale.ROOT) + "_"
                + type.getDisplayName() + "Piece.png";
        Image image = IMAGES.computeIfAbsent(path,
                key -> new Image(PieceViewFactory.class.getResource(key).toExternalForm()));

        ImageView picture = new ImageView(image);
        double fittedSize = type == PieceType.TIME ? size * TIME_SCALE : size;
        picture.setFitWidth(fittedSize);
        picture.setFitHeight(fittedSize);
        picture.setSmooth(true);
        return picture;
    }
}
