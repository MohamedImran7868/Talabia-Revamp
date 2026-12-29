package src.model.piece;

import java.util.function.BiFunction;
import src.model.piece.Piece.Color;
import src.model.util.Position;

/**
 * The kinds of piece in Talabia chess.
 *
 * <p>Design pattern: Factory. Each kind knows how to create its own piece, so
 * code that sets up a board does not depend on the individual piece classes.
 */
public enum PieceType {
    POINT("Point", PointPiece::new),
    HOURGLASS("Hourglass", HourglassPiece::new),
    TIME("Time", TimePiece::new),
    PLUS("Plus", PlusPiece::new),
    SUN("Sun", SunPiece::new);

    private final String displayName;
    private final BiFunction<Color, Position, Piece> constructor;

    /** Links a kind of piece to its name and the constructor that creates it. */
    PieceType(String displayName, BiFunction<Color, Position, Piece> constructor) {
        this.displayName = displayName;
        this.constructor = constructor;
    }

    /** Returns the name used in saved games and image files. */
    public String getDisplayName() {
        return displayName;
    }

    /** Creates a piece of this kind. */
    public Piece create(Color color, Position position) {
        return constructor.apply(color, position);
    }
}
