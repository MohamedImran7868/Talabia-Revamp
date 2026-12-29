package src.model.util;

import java.util.Objects;

/** A square on the board. Row 0 is Blue's home row and column 0 is on Yellow's left. */
public final class Position {
    private final int row;
    private final int col;

    /** Creates a position from a row and a column, both counted from 0. */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** Returns the row. */
    public int getRow() {
        return row;
    }

    /** Returns the column. */
    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Position position = (Position) o;
        return row == position.row && col == position.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}
