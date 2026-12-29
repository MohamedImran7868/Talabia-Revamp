package src.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Scale;
import javafx.util.Duration;
import src.model.SquareName;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.util.Position;

/**
 * Draws the board with JavaFX, animates moves, and reports clicks on squares.
 *
 * <p>The board is always drawn with squares of the same size and then scaled to
 * fit the window. It only shows what it is given and contains no game rules.
 */
class BoardView extends Region {

    private static final double SQUARE_SIZE = 100;
    private static final double PIECE_SIZE = 104;
    private static final double MARKER_RADIUS = 13;

    private static final Duration SLIDE_TIME = Duration.millis(260);
    private static final Duration TRANSFORM_TIME = Duration.millis(380);
    private static final Duration PAUSE_AFTER_MOVE = Duration.millis(220);
    private static final Duration FLIP_TIME = Duration.millis(450);

    private final int rows;
    private final int cols;
    private final Pane board = new Pane();
    private final Scale scale = new Scale();
    private final Map<Position, StackPane> squares = new HashMap<>();
    private final Map<Position, ImageView> pictures = new HashMap<>();
    private final List<Label> squareNames = new ArrayList<>();
    private Map<Position, Piece> shownPieces = Map.of();
    private Consumer<Position> onSquareClicked = position -> { };
    private Animation animation;

    /** Creates a view for a board of the given size. */
    BoardView(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        board.setPrefSize(cols * SQUARE_SIZE, rows * SQUARE_SIZE);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Position position = new Position(row, col);
                StackPane square = createSquare(position);
                squares.put(position, square);
                board.getChildren().add(square);
            }
        }

        // The outer pane is scaled and the inner one is rotated around its center.
        Pane scaled = new Pane(board);
        scaled.getTransforms().add(scale);
        scaled.setManaged(false);
        getChildren().add(scaled);
        setMinSize(cols * SQUARE_SIZE / 3, rows * SQUARE_SIZE / 3);
        setPrefSize(cols * SQUARE_SIZE, rows * SQUARE_SIZE);
    }

    /** Sets what to call with the position of a clicked square. */
    void setOnSquareClicked(Consumer<Position> handler) {
        this.onSquareClicked = handler;
    }

    /** Draws the board at once. See {@link GameView#showBoard}. */
    void showBoard(Map<Position, Piece> pieces, Position selected, List<Position> highlighted,
            Color bottomPlayer) {
        stopAnimation();
        drawPieces(pieces);
        board.setRotate(angleFor(bottomPlayer));
        clearMarks();
        drawSquareNames(bottomPlayer);
        if (selected != null) {
            squares.get(selected).getStyleClass().add("selected");
        }
        for (Position target : highlighted) {
            if (pieces.containsKey(target)) {
                squares.get(target).getStyleClass().add("capture");
            } else {
                Circle marker = new Circle(MARKER_RADIUS);
                marker.getStyleClass().add("move-marker");
                squares.get(target).getChildren().add(marker);
            }
        }
    }

    /**
     * Slides a piece to its new square, shows which pieces transformed, and then
     * turns the board to the next player. See {@link GameView#animateMove}.
     */
    void animateMove(Position from, Position to, Map<Position, Piece> pieces, Color bottomPlayer,
            Runnable onFinished) {
        stopAnimation();
        clearMarks();
        Map<Position, Piece> before = shownPieces;
        play(createSlide(from, to), () -> {
            drawPieces(pieces);
            ParallelTransition transformation = new ParallelTransition();
            pieces.forEach((position, piece) -> {
                Piece old = before.get(position);
                if (!position.equals(to) && old != null && old.getType() != piece.getType()
                        || position.equals(to) && before.get(from).getType() != piece.getType()) {
                    transformation.getChildren().add(createPop(pictures.get(position)));
                }
            });
            play(new SequentialTransition(transformation, createFlip(bottomPlayer)), onFinished);
        });
    }

    /** Stops the current animation without calling what should follow it. */
    void stopAnimation() {
        if (animation != null) {
            animation.stop();
            animation = null;
        }
    }

    /** Scales the board to the largest size that fits, and centers it. */
    @Override
    protected void layoutChildren() {
        double boardWidth = cols * SQUARE_SIZE;
        double boardHeight = rows * SQUARE_SIZE;
        double factor = Math.min(getWidth() / boardWidth, getHeight() / boardHeight);
        scale.setX(factor);
        scale.setY(factor);
        Node scaled = getChildren().get(0);
        scaled.setLayoutX((getWidth() - boardWidth * factor) / 2);
        scaled.setLayoutY((getHeight() - boardHeight * factor) / 2);
        board.autosize();
    }

    /** Creates an empty square that reports clicks. */
    private StackPane createSquare(Position position) {
        boolean light = (position.getRow() + position.getCol()) % 2 == 0;
        StackPane square = new StackPane();
        square.setPrefSize(SQUARE_SIZE, SQUARE_SIZE);
        square.setLayoutX(position.getCol() * SQUARE_SIZE);
        square.setLayoutY(position.getRow() * SQUARE_SIZE);
        square.getStyleClass().addAll("square", light ? "light-square" : "dark-square");
        square.setOnMouseClicked(event -> onSquareClicked.accept(position));
        return square;
    }

    /** Replaces all pictures of pieces. */
    private void drawPieces(Map<Position, Piece> pieces) {
        board.getChildren().removeAll(pictures.values());
        pictures.clear();
        shownPieces = pieces;
        pieces.forEach((position, piece) -> {
            ImageView picture = PieceViewFactory.create(piece, PIECE_SIZE);
            double margin = (SQUARE_SIZE - picture.getFitWidth()) / 2;
            picture.setLayoutX(position.getCol() * SQUARE_SIZE + margin);
            picture.setLayoutY(position.getRow() * SQUARE_SIZE + margin);
            picture.setMouseTransparent(true);
            pictures.put(position, picture);
            board.getChildren().add(picture);
        });
    }

    /** Writes letters along the bottom and numbers along the left, as seen by a player. */
    private void drawSquareNames(Color bottomPlayer) {
        board.getChildren().removeAll(squareNames);
        squareNames.clear();
        boolean flipped = angleFor(bottomPlayer) != 0;
        int bottomRow = flipped ? 0 : rows - 1;
        int leftCol = flipped ? cols - 1 : 0;
        for (int col = 0; col < cols; col++) {
            addSquareName(SquareName.columnName(col), bottomRow, col, Pos.BOTTOM_RIGHT, flipped);
        }
        for (int row = 0; row < rows; row++) {
            addSquareName(SquareName.rowName(row), row, leftCol, Pos.TOP_LEFT, flipped);
        }
    }

    /** Writes a letter or number in a corner of a square, upright for the player. */
    private void addSquareName(String text, int row, int col, Pos corner, boolean flipped) {
        Label name = new Label(text);
        name.getStyleClass().add("square-name");
        name.setMouseTransparent(true);
        name.setAlignment(corner);
        name.setPrefSize(SQUARE_SIZE, SQUARE_SIZE);
        name.relocate(col * SQUARE_SIZE, row * SQUARE_SIZE);
        name.setRotate(flipped ? 180 : 0);
        squareNames.add(name);
        board.getChildren().add(name);
    }

    /** Removes the selection and everything that shows possible moves. */
    private void clearMarks() {
        for (StackPane square : squares.values()) {
            square.getStyleClass().removeAll("selected", "capture");
            square.getChildren().clear();
        }
    }

    /** Creates the movement of a piece to another square, fading out a captured piece. */
    private Animation createSlide(Position from, Position to) {
        ImageView moving = pictures.get(from);
        moving.toFront();
        TranslateTransition slide = new TranslateTransition(SLIDE_TIME, moving);
        slide.setByX((to.getCol() - from.getCol()) * SQUARE_SIZE);
        slide.setByY((to.getRow() - from.getRow()) * SQUARE_SIZE);

        ParallelTransition all = new ParallelTransition(slide);
        ImageView captured = pictures.get(to);
        if (captured != null) {
            FadeTransition fade = new FadeTransition(SLIDE_TIME, captured);
            fade.setToValue(0);
            all.getChildren().add(fade);
        }
        return all;
    }

    /** Creates the effect of a transformed piece spinning into view. */
    private static Animation createPop(ImageView picture) {
        ScaleTransition grow = new ScaleTransition(TRANSFORM_TIME, picture);
        grow.setFromX(0.2);
        grow.setFromY(0.2);
        grow.setToX(1);
        grow.setToY(1);
        RotateTransition spin = new RotateTransition(TRANSFORM_TIME, picture);
        spin.setFromAngle(-180);
        spin.setToAngle(0);
        return new ParallelTransition(grow, spin);
    }

    /** Creates the turn of the board towards a player, or just a pause if it already faces them. */
    private Animation createFlip(Color bottomPlayer) {
        if (board.getRotate() == angleFor(bottomPlayer)) {
            return new PauseTransition(PAUSE_AFTER_MOVE);
        }
        RotateTransition turn = new RotateTransition(FLIP_TIME, board);
        turn.setToAngle(angleFor(bottomPlayer));
        return new SequentialTransition(new PauseTransition(PAUSE_AFTER_MOVE), turn);
    }

    /** Plays an animation, and then does what follows unless it was stopped. */
    private void play(Animation next, Runnable then) {
        animation = next;
        next.setOnFinished(event -> then.run());
        next.play();
    }

    /** Returns how far the board is turned when a player is at the bottom. */
    private static double angleFor(Color bottomPlayer) {
        return bottomPlayer == Color.BLUE ? 180 : 0;
    }
}
