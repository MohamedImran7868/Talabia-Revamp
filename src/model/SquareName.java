package src.model;

import java.util.Optional;
import src.model.util.Position;

/**
 * The names of the squares, such as {@code A1}.
 *
 * <p>As in chess, Yellow sees A1 in the bottom left corner. Letters are columns,
 * and numbers are rows counted from Yellow's side.
 */
public final class SquareName {

    /** Not meant to be created: this class only has static methods. */
    private SquareName() {
    }

    /** Returns the name of a square. */
    public static String of(Position position) {
        return columnName(position.getCol()) + rowName(position.getRow());
    }

    /** Returns the letter of a column. */
    public static String columnName(int col) {
        return String.valueOf((char) ('A' + col));
    }

    /** Returns the number of a row. */
    public static String rowName(int row) {
        return String.valueOf(StartingLayout.ROWS - row);
    }

    /** Returns the square with a name, or empty if there is no such square. */
    static Optional<Position> parse(String name) {
        for (int row = 0; row < StartingLayout.ROWS; row++) {
            for (int col = 0; col < StartingLayout.COLS; col++) {
                Position position = new Position(row, col);
                if (of(position).equals(name)) {
                    return Optional.of(position);
                }
            }
        }
        return Optional.empty();
    }
}
