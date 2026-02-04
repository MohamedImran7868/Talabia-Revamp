package src.view;

import java.util.Map;

import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import src.game.Game;
import src.model.piece.Piece;
import src.model.util.Position;

public class BoardView extends GridPane {

    private final Game game;

    public BoardView(Game game) {
        this.game = game;
        drawBoard();
    }

    private void drawBoard() {
        this.getChildren().clear();

        int rows = 7;
        int cols = 6;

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

        Map<Position, Piece> snapshot = game.getBoardSnapshot();
        Piece piece = snapshot.get(new Position(row, col));

        if (piece != null) {
            Node pieceNode = PieceViewFactory.create(piece);
            cell.getChildren().add(pieceNode);
        }


        return cell;
    }
}

