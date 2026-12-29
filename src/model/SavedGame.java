package src.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.piece.PointPiece;
import src.model.util.Position;

/**
 * Saves games as text files that people can read, and loads them again.
 *
 * <p>A file holds the number of moves made, whose turn it is, and the board as
 * rows of words such as {@code YellowSun}. A dash is an empty square, and a Point
 * that is heading back ends in {@code Back}.
 */
public final class SavedGame {

    private static final String TITLE = "Talabia Chess saved game";
    private static final String MOVES_LABEL = "Moves made: ";
    private static final String NEXT_LABEL = "Next player: ";
    private static final String BOARD_LABEL = "Board:";
    private static final String EMPTY = "-";
    private static final String HEADING_BACK = "Back";
    private static final int HEADER_LINES = 4;
    private static final int COLUMN_WIDTH = 17;

    /** Not meant to be created: this class only has static methods. */
    private SavedGame() {
    }

    /** Writes the game to a file, replacing what was in it. */
    public static void save(Game game, Path file) throws IOException {
        Files.writeString(file, toText(game));
    }

    /** Reads a game from a file. */
    public static Game load(Path file) throws IOException, InvalidSaveException {
        return fromText(Files.readString(file));
    }

    /** Describes a game as text. */
    static String toText(Game game) {
        StringBuilder text = new StringBuilder();
        text.append(TITLE).append('\n');
        text.append(MOVES_LABEL).append(game.getMoveCount()).append('\n');
        text.append(NEXT_LABEL).append(game.getCurrentPlayer().getDisplayName()).append('\n');
        text.append(BOARD_LABEL).append('\n');

        Map<Position, Piece> pieces = game.getBoardSnapshot();
        for (int row = 0; row < game.getRows(); row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < game.getCols(); col++) {
                String word = toWord(pieces.get(new Position(row, col)));
                line.append(String.format("%-" + COLUMN_WIDTH + "s", word));
            }
            text.append(line.toString().stripTrailing()).append('\n');
        }
        return text.toString();
    }

    /** Creates the game that a text describes. */
    static Game fromText(String text) throws InvalidSaveException {
        List<String> lines = new ArrayList<>(text.strip().lines().map(String::strip).toList());
        lines.removeIf(String::isEmpty);
        if (lines.isEmpty() || !lines.get(0).equals(TITLE)) {
            throw new InvalidSaveException("This is not a Talabia Chess saved game.");
        }
        if (lines.size() != HEADER_LINES + StartingLayout.ROWS
                || !lines.get(HEADER_LINES - 1).equals(BOARD_LABEL)) {
            throw new InvalidSaveException("The saved game is incomplete or has extra lines.");
        }

        int moveCount = readMoveCount(valueOf(lines.get(1), MOVES_LABEL));
        String nextPlayer = valueOf(lines.get(2), NEXT_LABEL);
        if (!nextPlayer.equals(Game.playerAfter(moveCount).getDisplayName())) {
            throw new InvalidSaveException(
                    "The next player does not match the number of moves made.");
        }

        Board board = new Board(StartingLayout.ROWS, StartingLayout.COLS);
        for (int row = 0; row < StartingLayout.ROWS; row++) {
            readRow(board, row, lines.get(HEADER_LINES + row));
        }
        requireOneSunEach(board);
        return new Game(board, moveCount);
    }

    /** Returns the part of a line after its label. */
    private static String valueOf(String line, String label) throws InvalidSaveException {
        if (!line.startsWith(label)) {
            throw new InvalidSaveException("Expected \"" + label.strip() + "\" but found \"" + line + "\".");
        }
        return line.substring(label.length()).strip();
    }

    /** Reads a number of moves, which cannot be negative. */
    private static int readMoveCount(String value) throws InvalidSaveException {
        try {
            int moveCount = Integer.parseInt(value);
            if (moveCount >= 0) {
                return moveCount;
            }
        } catch (NumberFormatException notANumber) {
            // Reported below, together with negative numbers.
        }
        throw new InvalidSaveException("\"" + value + "\" is not a valid number of moves.");
    }

    /** Puts the pieces from one line of text on a row of the board. */
    private static void readRow(Board board, int row, String line) throws InvalidSaveException {
        String[] words = line.split("\\s+");
        if (words.length != StartingLayout.COLS) {
            throw new InvalidSaveException("Row " + (row + 1) + " of the board should have "
                    + StartingLayout.COLS + " squares but has " + words.length + ".");
        }
        for (int col = 0; col < words.length; col++) {
            if (!words[col].equals(EMPTY)) {
                Position position = new Position(row, col);
                board.placePiece(toPiece(words[col], position), position);
            }
        }
    }

    /** Checks that each player still has exactly one Sun, as in any unfinished game. */
    private static void requireOneSunEach(Board board) throws InvalidSaveException {
        for (Color color : Color.values()) {
            long suns = board.getSnapshot().values().stream()
                    .filter(piece -> piece.getType() == PieceType.SUN && piece.getColor() == color)
                    .count();
            if (suns != 1) {
                throw new InvalidSaveException(color.getDisplayName() + " should have one Sun but has "
                        + suns + ".");
            }
        }
    }

    /** Returns the word for a piece, or for an empty square if the piece is null. */
    private static String toWord(Piece piece) {
        if (piece == null) {
            return EMPTY;
        }
        String word = piece.getColor().getDisplayName() + piece.getType().getDisplayName();
        return piece instanceof PointPiece point && point.isRotated() ? word + HEADING_BACK : word;
    }

    /** Creates the piece that a word describes. */
    private static Piece toPiece(String word, Position position) throws InvalidSaveException {
        for (Color color : Color.values()) {
            for (PieceType type : PieceType.values()) {
                Piece piece = type.create(color, position);
                if (word.equals(toWord(piece))) {
                    return piece;
                }
                if (piece instanceof PointPiece point) {
                    point.turnAround();
                    if (word.equals(toWord(point))) {
                        return point;
                    }
                }
            }
        }
        throw new InvalidSaveException("\"" + word + "\" is not a piece.");
    }
}
