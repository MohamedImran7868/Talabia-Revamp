package src.view;

import java.awt.Point;
import java.util.List;
import java.util.Map;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import src.model.Game;
import src.model.piece.Piece;
import src.model.util.Position;

public class BoardView extends GridPane {

    private final Game game;
    private Position selectedPosition = null;
    private List<Position> highlightedMoves = List.of();

    public BoardView(Game game) {
        this.game = game;
        drawBoard();
    }

    private void drawBoard() {
        this.getChildren().clear();

        // Rotate board 180 degrees when it's Blue's turn
        if (game.isBoardRotated()) {
            this.setRotate(180);
        } else {
            this.setRotate(0);
        }

        int rows = game.getRows();
        int cols = game.getCols();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                StackPane cell = createCell(row, col);
                this.add(cell, col, row);
            }
        }
    }

    private StackPane createCell(int row, int col) {
        StackPane cell = new StackPane();
        cell.setPrefSize(80, 80);

        Rectangle background = new Rectangle(80, 80);
        background.setFill((row + col) % 2 == 0 ? Color.BEIGE : Color.BROWN);

        cell.getChildren().add(background);

        // Possible move UI
        if (highlightedMoves.contains(new Position(row, col))) {
            background.setStroke(Color.GREEN);
            background.setStrokeWidth(5);
            background.setStrokeType(StrokeType.INSIDE);
        }

        // Selected piece UI
        if (selectedPosition != null && selectedPosition.equals(new Position(row, col))) {
            background.setStroke(Color.BLACK);
            background.setStrokeWidth(5);
            background.setStrokeType(StrokeType.INSIDE);

        }

        Map<Position, Piece> snapshot = game.getBoardSnapshot();
        Piece piece = snapshot.get(new Position(row, col));

        if (piece != null) {
            Node pieceNode = PieceViewFactory.create(piece, game.getRows());
            cell.getChildren().add(pieceNode);
        }

        cell.setOnMouseClicked(e -> {
            Position clickedPos = new Position(row, col);

            if (selectedPosition == null) {
                Piece clickedPiece = game.getBoardSnapshot().get(clickedPos);
                if (clickedPiece == null || clickedPiece.getColor() != game.getCurrentPlayer()) {
                    return;
                }

                selectedPosition = clickedPos;
                highlightedMoves = clickedPiece.getPossibleMoves(game.getBoard());
                System.out.println("Possible moves: " + highlightedMoves);
                System.out.println("Selected piece at: " + selectedPosition);
                redraw();
                return;
            }
            if (highlightedMoves.contains(clickedPos)) {
                boolean moved = game.move(selectedPosition, clickedPos);
                if (moved) {
                    selectedPosition = null;
                    highlightedMoves = List.of();
                    redraw();
                    return;
                }
            }

            Piece clickedPiece = game.getBoardSnapshot().get(clickedPos);
            if (clickedPiece != null && clickedPiece.getColor() == game.getCurrentPlayer()) {
                selectedPosition = clickedPos;
                highlightedMoves = clickedPiece.getPossibleMoves(game.getBoard());
                redraw();
                return;
            }

            // clear selection and highlights
            selectedPosition = null;
            highlightedMoves = List.of();
            redraw();
        });

        return cell;
    }

    private void redraw() {
        drawBoard();
        if (game.isGameOver()) {
            showWinnerDialog();
        }
    }

    private void showWinnerDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");

        String winnerText = game.getWinner()
                .map(color -> color + " wins!")
                .orElse("Game ended");

        alert.setHeaderText(winnerText);
        alert.setContentText("The game has ended.");

        alert.showAndWait();
    }

}
