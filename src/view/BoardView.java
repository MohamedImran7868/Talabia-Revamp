package src.view;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.scene.control.Alert;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import src.model.piece.Piece;
import src.model.util.Position;

/**
 * Draws the board with JavaFX and reports clicks on its squares.
 *
 * <p>It only shows what the controller passes in and contains no game rules.
 */
public class BoardView extends GridPane implements GameView {

    private static final int SQUARE_SIZE = 80;
    private static final int OUTLINE_WIDTH = 5;

    private final int rows;
    private final int cols;
    private Consumer<Position> onSquareClicked = position -> { };

    /** Creates a view for a board of the given size. */
    public BoardView(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
    }

    @Override
    public void setOnSquareClicked(Consumer<Position> handler) {
        this.onSquareClicked = handler;
    }

    @Override
    public void showBoard(Map<Position, Piece> pieces, Position selected,
            List<Position> highlighted, Piece.Color bottomPlayer) {
        getChildren().clear();
        setRotate(bottomPlayer == Piece.Color.BLUE ? 180 : 0);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Position position = new Position(row, col);
                Color outline = null;
                if (position.equals(selected)) {
                    outline = Color.BLACK;
                } else if (highlighted.contains(position)) {
                    outline = Color.GREEN;
                }
                add(createSquare(position, pieces.get(position), outline), col, row);
            }
        }
    }

    @Override
    public void showWinner(Piece.Color winner) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText(winner + " wins!");
        alert.setContentText("The game has ended.");
        alert.showAndWait();
    }

    /**
     * Creates one square.
     *
     * @param piece   the piece to draw on it, or null for an empty square
     * @param outline the color to outline it with, or null for no outline
     */
    private StackPane createSquare(Position position, Piece piece, Color outline) {
        boolean light = (position.getRow() + position.getCol()) % 2 == 0;
        Rectangle background = new Rectangle(SQUARE_SIZE, SQUARE_SIZE,
                light ? Color.BEIGE : Color.BROWN);
        if (outline != null) {
            background.setStroke(outline);
            background.setStrokeWidth(OUTLINE_WIDTH);
            background.setStrokeType(StrokeType.INSIDE);
        }

        StackPane square = new StackPane(background);
        if (piece != null) {
            square.getChildren().add(PieceViewFactory.create(piece));
        }
        square.setOnMouseClicked(event -> onSquareClicked.accept(position));
        return square;
    }
}
