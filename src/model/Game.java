package src.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import src.model.piece.HourglassPiece;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.piece.PlusPiece;
import src.model.piece.PointPiece;
import src.model.piece.SunPiece;
import src.model.piece.TimePiece;
import src.model.util.Position;

public class Game {

    private final Board board;
    private Color currentPlayer;
    private boolean gameOver = false;
    private Color winner;
    private int swapCount = 2;
    private final int rows = 6;
    private final int cols = 7;

    private boolean boardRotate = false;

    public Game() {
        this.board = new Board(rows, cols);
        this.currentPlayer = Color.YELLOW;
        intializePieces();
    }

    public Board getBoard() {
        return board;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean move(Position from, Position to) {
        if (gameOver) {
            return false;
        }

        Optional<Piece> pieceOpt = board.getPieceAt(from);
        if (pieceOpt.isEmpty()) {
            return false;
        }

        Piece piece = pieceOpt.get();
        if (piece.getColor() != currentPlayer) {
            return false;
        }

        List<Position> possibleMoves = piece.getPossibleMoves(board);
        if (!possibleMoves.contains(to)) {
            return false;
        }

        // capture if needed
        board.getPieceAt(to).ifPresent(captured -> {
            board.removePiece(to);
            // check win condition here if captured is Sun
            if (captured instanceof SunPiece) {
                gameOver = true;
                winner = currentPlayer;
                System.out.println("Player " + winner + " wins!");
            }
        });

        // move piece on board
        board.removePiece(from);
        board.placePiece(piece, to);

        // update piece position
        piece.setPosition(to);

        // Check for PointPiece direction reversal
        if (piece instanceof PointPiece point) {
            Position pos = point.getPosition();

            boolean atEdge = pos.getRow() == 0 ||
                    pos.getRow() == rows - 1;

            if (atEdge) {
                point.reverseDirection();
                System.out.println("PointPiece at " + pos + " reversed direction.");
            }
        }

        // switch turn
        if (!gameOver) {
            currentPlayer = (currentPlayer == Color.YELLOW)
                    ? Color.BLUE
                    : Color.YELLOW;
            boardRotate = !boardRotate;

            if (swapCount == 1) {
                swapPiece();
                swapCount = 2;
            } else {
                swapCount--;
            }
        }

        return true;
    }

    public Color getCurrentPlayer() {
        System.err.println("Current player: " + currentPlayer);
        return currentPlayer;
    }

    public Map<Position, Piece> getBoardSnapshot() {
        return board.getSnapshot();
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isBoardRotated() {
        return boardRotate;
    }

    public Optional<Color> getWinner() {
        return Optional.ofNullable(winner);
    }

    private void swapPiece() {
        Map<Position, Piece> snapshot = board.getSnapshot();

        // Separate lists for each color
        List<Piece> blueTimePieces = new ArrayList<>();
        List<Piece> bluePlusPieces = new ArrayList<>();
        List<Piece> yellowTimePieces = new ArrayList<>();
        List<Piece> yellowPlusPieces = new ArrayList<>();

        // Collect all Time and Plus pieces by color
        for (Piece piece : snapshot.values()) {
            if (piece instanceof TimePiece) {
                if (piece.getColor() == Color.BLUE) {
                    blueTimePieces.add(piece);
                } else {
                    yellowTimePieces.add(piece);
                }
            } else if (piece instanceof PlusPiece) {
                if (piece.getColor() == Color.BLUE) {
                    bluePlusPieces.add(piece);
                } else {
                    yellowPlusPieces.add(piece);
                }
            }
        }

        // Swap blue pieces
        swapPiecesPositions(blueTimePieces, bluePlusPieces);

        // Swap yellow pieces
        swapPiecesPositions(yellowTimePieces, yellowPlusPieces);

        System.out.println("Pieces swapped!");
    }

    private void swapPiecesPositions(List<Piece> timePieces, List<Piece> plusPieces) {
        int count = Math.min(timePieces.size(), plusPieces.size());

        for (int i = 0; i < count; i++) {
            Piece timePiece = timePieces.get(i);
            Piece plusPiece = plusPieces.get(i);

            Position timePos = timePiece.getPosition();
            Position plusPos = plusPiece.getPosition();

            // Remove both pieces from board
            board.removePiece(timePos);
            board.removePiece(plusPos);

            // Swap and place
            timePiece.setPosition(plusPos);
            plusPiece.setPosition(timePos);

            board.placePiece(timePiece, plusPos);
            board.placePiece(plusPiece, timePos);
        }
    }

    private void intializePieces() {
        // Initialize pieces on the board for both players

        // ------------- Blue Pieces ----------------
        // Sun
        Position blueSunPos = new Position(0, 3);
        Piece blueSun = new SunPiece(Color.BLUE, blueSunPos);
        board.placePiece(blueSun, blueSunPos);

        // Time
        Position blueTimePos = new Position(0, 4);
        Piece blueTime = new TimePiece(Color.BLUE, blueTimePos);
        board.placePiece(blueTime, blueTimePos);

        Position blueTimePos2 = new Position(0, 2);
        Piece blueTime2 = new TimePiece(Color.BLUE, blueTimePos2);
        board.placePiece(blueTime2, blueTimePos2);

        // Plus
        Position bluePlusPos = new Position(0, 6);
        Piece bluePlus = new PlusPiece(Color.BLUE, bluePlusPos);
        board.placePiece(bluePlus, bluePlusPos);

        Position bluePlusPos2 = new Position(0, 0);
        Piece bluePlus2 = new PlusPiece(Color.BLUE, bluePlusPos2);
        board.placePiece(bluePlus2, bluePlusPos2);

        // Hourglass
        Position blueHourglassPos = new Position(0, 5);
        Piece blueHourglass = new HourglassPiece(Color.BLUE, blueHourglassPos);
        board.placePiece(blueHourglass, blueHourglassPos);

        Position blueHourglassPos2 = new Position(0, 1);
        Piece blueHourglass2 = new HourglassPiece(Color.BLUE, blueHourglassPos2);
        board.placePiece(blueHourglass2, blueHourglassPos2);

        // Point Pawns
        for (int col = 0; col < 7; col++) {
            Position bluePointPos = new Position(1, col);
            Piece bluePointPawn = new PointPiece(Color.BLUE, bluePointPos);
            board.placePiece(bluePointPawn, bluePointPos);
        }

        // ------------- Yellow Pieces ----------------
        // Sun
        Position yellowSunPos = new Position(5, 3);
        Piece yellowSun = new SunPiece(Color.YELLOW, yellowSunPos);
        board.placePiece(yellowSun, yellowSunPos);

        // Time
        Position yellowTimePos = new Position(5, 2);
        Piece yellowTime = new TimePiece(Color.YELLOW, yellowTimePos);
        board.placePiece(yellowTime, yellowTimePos);

        Position yellowTimePos2 = new Position(5, 4);
        Piece yellowTime2 = new TimePiece(Color.YELLOW, yellowTimePos2);
        board.placePiece(yellowTime2, yellowTimePos2);

        // Plus
        Position yellowPlusPos = new Position(5, 6);
        Piece yellowPlus = new PlusPiece(Color.YELLOW, yellowPlusPos);
        board.placePiece(yellowPlus, yellowPlusPos);

        Position yellowPlusPos2 = new Position(5, 0);
        Piece yellowPlus2 = new PlusPiece(Color.YELLOW, yellowPlusPos2);
        board.placePiece(yellowPlus2, yellowPlusPos2);

        // Hourglass
        Position yellowHourglassPos = new Position(5, 5);
        Piece yellowHourglass = new HourglassPiece(Color.YELLOW, yellowHourglassPos);
        board.placePiece(yellowHourglass, yellowHourglassPos);

        Position yellowHourglassPos2 = new Position(5, 1);
        Piece yellowHourglass2 = new HourglassPiece(Color.YELLOW, yellowHourglassPos2);
        board.placePiece(yellowHourglass2, yellowHourglassPos2);

        // Point Pawns
        for (int col = 0; col < 7; col++) {
            Position yellowPointPos = new Position(4, col);
            Piece yellowPointPawn = new PointPiece(Color.YELLOW, yellowPointPos);
            board.placePiece(yellowPointPawn, yellowPointPos);
        }
    }

}
