package src.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import src.model.computer.ComputerPlayer;
import src.model.computer.Difficulty;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.piece.PointPiece;
import src.model.util.Position;

/**
 * Saves games as text files that people can read, and loads them again.
 *
 * <p>A file holds the number of moves made, whose turn it is, who is playing, the
 * board and the moves so far. The board is shown as rows of words such as
 * {@code YellowSun}. A dash is an empty square, and a Point that is heading back
 * ends in {@code Back}.
 */
public final class SavedGame {

    private static final String TITLE = "Talabia Chess saved game";
    private static final String MOVES_LABEL = "Moves made: ";
    private static final String NEXT_LABEL = "Next player: ";
    private static final String COMPUTER_LABEL = "Computer plays: ";
    private static final String NO_COMPUTER = "nobody";
    private static final String BOARD_LABEL = "Board:";
    private static final String HISTORY_LABEL = "Moves:";
    private static final String EMPTY = "-";
    private static final String HEADING_BACK = "Back";
    private static final int HEADER_LINES = 5;
    private static final int BOARD_END = HEADER_LINES + StartingLayout.ROWS;
    private static final int COLUMN_WIDTH = 17;

    /** A move such as {@code 7. Yellow Hourglass C3 to D5, captures Point}. */
    private static final Pattern MOVE_LINE = Pattern.compile(
            "(\\d+)\\. (\\w+) (\\w+) (\\w+) to (\\w+)(?:, captures (\\w+))?");

    /** Not meant to be created: this class only has static methods. */
    private SavedGame() {
    }

    /** Writes the match to a file, replacing what was in it. */
    public static void save(Match match, Path file) throws IOException {
        Files.writeString(file, toText(match));
    }

    /** Reads a match from a file. */
    public static Match load(Path file) throws IOException, InvalidSaveException {
        return fromText(Files.readString(file));
    }

    /** Describes a match as text. */
    static String toText(Match match) {
        Game game = match.game();
        StringBuilder text = new StringBuilder();
        text.append(TITLE).append('\n');
        text.append(MOVES_LABEL).append(game.getMoveCount()).append('\n');
        text.append(NEXT_LABEL).append(game.getCurrentPlayer().getDisplayName()).append('\n');
        text.append(COMPUTER_LABEL)
                .append(match.computer().map(SavedGame::describe).orElse(NO_COMPUTER)).append('\n');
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

        text.append(HISTORY_LABEL).append('\n');
        game.getHistory().forEach(record -> text.append(toLine(record)).append('\n'));
        return text.toString();
    }

    /** Creates the match that a text describes. */
    static Match fromText(String text) throws InvalidSaveException {
        List<String> lines = new ArrayList<>(text.strip().lines().map(String::strip).toList());
        lines.removeIf(String::isEmpty);
        if (lines.isEmpty() || !lines.get(0).equals(TITLE)) {
            throw new InvalidSaveException("This is not a Talabia Chess saved game.");
        }
        if (lines.size() > 3 && lines.get(3).equals(BOARD_LABEL)) {
            // Games saved before there was a computer player do not have this line.
            lines.add(3, COMPUTER_LABEL + NO_COMPUTER);
        }
        if (lines.size() == BOARD_END) {
            // Games saved before there was a move history end after the board.
            lines.add(HISTORY_LABEL);
        }
        if (lines.size() <= BOARD_END || !lines.get(BOARD_END).equals(HISTORY_LABEL)
                || !lines.get(HEADER_LINES - 1).equals(BOARD_LABEL)) {
            throw new InvalidSaveException("The saved game is incomplete or has extra lines.");
        }

        int moveCount = readMoveCount(valueOf(lines.get(1), MOVES_LABEL));
        String nextPlayer = valueOf(lines.get(2), NEXT_LABEL);
        if (!nextPlayer.equals(Game.playerAfter(moveCount).getDisplayName())) {
            throw new InvalidSaveException(
                    "The next player does not match the number of moves made.");
        }

        Optional<ComputerPlayer> computer = readComputer(valueOf(lines.get(3), COMPUTER_LABEL));

        Board board = new Board(StartingLayout.ROWS, StartingLayout.COLS);
        for (int row = 0; row < StartingLayout.ROWS; row++) {
            readRow(board, row, lines.get(HEADER_LINES + row));
        }
        requireOneSunEach(board);
        List<MoveRecord> history = readHistory(
                lines.subList(BOARD_END + 1, lines.size()), moveCount);
        return new Match(new Game(board, moveCount, history), computer);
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

    /** Describes a computer player, such as {@code Blue (Hard)}. */
    private static String describe(ComputerPlayer computer) {
        return computer.color().getDisplayName() + " (" + computer.difficulty().getDisplayName() + ")";
    }

    /** Reads which side the computer plays and how well, if it plays at all. */
    private static Optional<ComputerPlayer> readComputer(String value) throws InvalidSaveException {
        if (value.equals(NO_COMPUTER)) {
            return Optional.empty();
        }
        for (Color color : Color.values()) {
            for (Difficulty difficulty : Difficulty.values()) {
                ComputerPlayer computer = new ComputerPlayer(color, difficulty);
                if (value.equals(describe(computer))) {
                    return Optional.of(computer);
                }
            }
        }
        throw new InvalidSaveException("\"" + value + "\" is not a computer player.");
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

    /** Describes a move in the history. */
    private static String toLine(MoveRecord record) {
        return record.number() + ". " + record.player().getDisplayName() + " "
                + record.piece().getDisplayName() + " " + SquareName.of(record.move().from())
                + " to " + SquareName.of(record.move().to())
                + record.captured().map(type -> ", captures " + type.getDisplayName()).orElse("");
    }

    /**
     * Reads the moves in the history, which must be numbered up to the last move.
     * The first ones may be missing, as older files did not contain them.
     */
    private static List<MoveRecord> readHistory(List<String> lines, int moveCount)
            throws InvalidSaveException {
        List<MoveRecord> history = new ArrayList<>();
        int number = moveCount - lines.size() + 1;
        for (String line : lines) {
            history.add(readMove(line, number));
            number++;
        }
        return history;
    }

    /** Reads one move in the history, which must have the given number. */
    private static MoveRecord readMove(String line, int number) throws InvalidSaveException {
        Matcher parts = MOVE_LINE.matcher(line);
        if (number > 0 && parts.matches() && parts.group(1).equals(String.valueOf(number))) {
            Color player = Game.playerAfter(number - 1);
            Optional<PieceType> piece = readType(parts.group(3));
            Optional<Position> from = SquareName.parse(parts.group(4));
            Optional<Position> to = SquareName.parse(parts.group(5));
            Optional<PieceType> captured = readType(parts.group(6));
            boolean captureIsValid = parts.group(6) == null || captured.isPresent();
            if (parts.group(2).equals(player.getDisplayName()) && piece.isPresent()
                    && from.isPresent() && to.isPresent() && captureIsValid) {
                return new MoveRecord(number, player, piece.get(), new Move(from.get(), to.get()),
                        captured, Game.transformsAfter(number));
            }
        }
        throw new InvalidSaveException("\"" + line + "\" is not a valid move " + number + ".");
    }

    /** Returns the kind of piece with a name, or empty if there is none. */
    private static Optional<PieceType> readType(String name) {
        for (PieceType type : PieceType.values()) {
            if (type.getDisplayName().equals(name)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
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
