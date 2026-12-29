package src.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.util.Position;

/**
 * One game of Talabia chess: whose turn it is, which moves are allowed, and who
 * has won.
 *
 * <p>All the rules live here and in the pieces. Nothing in the model knows about
 * the screen, so the same rules work with any user interface.
 */
public class Game {

    /** The size of the board in every game. */
    public static final int ROWS = StartingLayout.ROWS;
    public static final int COLS = StartingLayout.COLS;

    /** One turn is one yellow move plus one blue move. */
    private static final int MOVES_PER_TURN = 2;

    /** Time and Plus pieces change into each other each time this many moves are made. */
    private static final int MOVES_PER_TRANSFORMATION = 2 * MOVES_PER_TURN;

    private final Board board;
    private final List<MoveRecord> history;
    private final List<GameListener> listeners = new ArrayList<>();
    private Color currentPlayer;
    private Color winner;
    private int moveCount;

    /** Starts a new game, with Yellow to move first. */
    public Game() {
        this(StartingLayout.createBoard(), 0, List.of());
    }

    /** Continues a game from a board on which the given number of moves were made. */
    Game(Board board, int moveCount, List<MoveRecord> history) {
        this.board = board;
        this.history = new ArrayList<>(history);
        this.moveCount = moveCount;
        this.currentPlayer = playerAfter(moveCount);
    }

    /** Returns an independent copy without listeners and history, for trying out moves. */
    public Game copy() {
        Game copy = new Game(board.copy(), moveCount, List.of());
        copy.currentPlayer = currentPlayer;
        copy.winner = winner;
        return copy;
    }

    /** Returns whose turn it is after a number of moves. */
    static Color playerAfter(int moveCount) {
        return moveCount % MOVES_PER_TURN == 0 ? Color.YELLOW : Color.BLUE;
    }

    /** Returns whether the Time and Plus pieces change after the move with this number. */
    static boolean transformsAfter(int moveNumber) {
        return moveNumber % MOVES_PER_TRANSFORMATION == 0;
    }

    /** Registers a listener that is told about every move. */
    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    /** Returns the number of rows on the board. */
    public int getRows() {
        return board.getRows();
    }

    /** Returns the number of columns on the board. */
    public int getCols() {
        return board.getCols();
    }

    /** Returns the player who moves next, or who made the winning move. */
    public Color getCurrentPlayer() {
        return currentPlayer;
    }

    /** Returns how many moves both players have made in total. */
    public int getMoveCount() {
        return moveCount;
    }

    /**
     * Returns the moves made so far, oldest first. The first ones can be missing
     * in a game loaded from a file that did not contain them.
     */
    public List<MoveRecord> getHistory() {
        return List.copyOf(history);
    }

    /** Returns the number of the current turn, starting from 1. */
    public int getTurnNumber() {
        return moveCount / MOVES_PER_TURN + 1;
    }

    /** Returns how many more moves it takes until Time and Plus pieces change. */
    public int getMovesUntilTransformation() {
        return MOVES_PER_TRANSFORMATION - moveCount % MOVES_PER_TRANSFORMATION;
    }

    /** Returns a read-only copy of where every piece stands. */
    public Map<Position, Piece> getBoardSnapshot() {
        return board.getSnapshot();
    }

    /** Returns the piece on a square, or empty if there is none. */
    public Optional<Piece> getPieceAt(Position position) {
        return board.getPieceAt(position);
    }

    /** Returns whether a Sun has been captured. */
    public boolean isGameOver() {
        return winner != null;
    }

    /** Returns the winner, or empty while the game is still going. */
    public Optional<Color> getWinner() {
        return Optional.ofNullable(winner);
    }

    /** Returns whether the square holds a piece that the current player may pick up. */
    public boolean canSelect(Position position) {
        return !isGameOver() && board.getPieceAt(position)
                .filter(piece -> piece.getColor() == currentPlayer)
                .isPresent();
    }

    /**
     * Returns the squares that the piece on the given square may move to now.
     * The list is empty when the current player cannot move that piece.
     */
    public List<Position> getLegalMoves(Position from) {
        if (!canSelect(from)) {
            return List.of();
        }
        return board.getPieceAt(from).orElseThrow().getPossibleMoves(board);
    }

    /** Returns every move that the current player can make. */
    public List<Move> getAllLegalMoves() {
        List<Move> moves = new ArrayList<>();
        for (int row = 0; row < getRows(); row++) {
            for (int col = 0; col < getCols(); col++) {
                Position from = new Position(row, col);
                for (Position to : getLegalMoves(from)) {
                    moves.add(new Move(from, to));
                }
            }
        }
        return moves;
    }

    /**
     * Moves a piece for the current player, capturing any enemy piece on the
     * target square.
     *
     * @return true if the move was made, false if the rules do not allow it
     */
    public boolean move(Position from, Position to) {
        if (!getLegalMoves(from).contains(to)) {
            return false;
        }

        PieceType moved = board.getPieceAt(from).orElseThrow().getType();
        Optional<Piece> captured = board.getPieceAt(to);
        boolean wins = captured.filter(Piece::endsGameWhenCaptured).isPresent();
        int number = moveCount + 1;
        history.add(new MoveRecord(number, currentPlayer, moved, new Move(from, to),
                captured.map(Piece::getType), !wins && transformsAfter(number)));

        movePiece(from, to);
        if (wins) {
            winner = currentPlayer;
        } else {
            endMove();
        }

        listeners.forEach(listener -> listener.moveMade(from, to));
        return true;
    }

    /** Moves the piece on the board and lets it react to its new square. */
    private void movePiece(Position from, Position to) {
        Piece piece = board.getPieceAt(from).orElseThrow();
        board.removePiece(to);
        board.removePiece(from);
        board.placePiece(piece, to);
        piece.moveTo(to, board);
    }

    /** Hands over to the other player and transforms the pieces when it is time. */
    private void endMove() {
        moveCount++;
        currentPlayer = playerAfter(moveCount);
        if (transformsAfter(moveCount)) {
            transformPieces();
        }
    }

    /**
     * Replaces every piece with the piece it transforms into, on the same square.
     * Each piece decides for itself what that is, so only Time and Plus pieces
     * change.
     */
    private void transformPieces() {
        for (Piece piece : board.getSnapshot().values()) {
            Position position = piece.getPosition();
            board.removePiece(position);
            board.placePiece(piece.transformed(), position);
        }
    }
}
