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
    POINT(PointPiece::new),
    HOURGLASS(HourglassPiece::new),
    TIME(TimePiece::new),
    PLUS(PlusPiece::new),
    SUN(SunPiece::new);

    private final BiFunction<Color, Position, Piece> constructor;

    /** Links a kind of piece to the constructor that creates it. */
    PieceType(BiFunction<Color, Position, Piece> constructor) {
        this.constructor = constructor;
    }

    /** Creates a piece of this kind. */
    public Piece create(Color color, Position position) {
        return constructor.apply(color, position);
    }
}
