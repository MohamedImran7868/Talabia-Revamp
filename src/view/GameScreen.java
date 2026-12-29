package src.view;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import src.model.MoveRecord;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;
import src.model.util.Position;

/** The screen for playing: the board, the turn, the game buttons and the move history. */
class GameScreen extends StackPane implements GameView {

    private final BoardView boardView;
    private final HistoryPanel historyPanel = new HistoryPanel();
    private final Circle playerDot = new Circle(9);
    private final Label playerLabel = new Label();
    private final Label turnLabel = new Label();
    private final VBox winnerPanel = new VBox(16);
    private final StackPane winnerPicture = new StackPane();
    private final Label winnerLabel = new Label();
    private final Button saveButton;

    /** Creates the screen for a board of the given size. */
    GameScreen(int rows, int cols, AppView.Actions actions) {
        boardView = new BoardView(rows, cols);
        saveButton = createButton("Save", actions::saveGame);

        BorderPane layout = new BorderPane(boardView);
        layout.setTop(createTopBar(actions));
        layout.setRight(historyPanel);
        BorderPane.setMargin(historyPanel, new Insets(0, 0, 0, 18));
        layout.getStyleClass().add("game-screen");

        createWinnerPanel(actions);
        getChildren().addAll(layout, winnerPanel);
    }

    @Override
    public void setOnSquareClicked(Consumer<Position> handler) {
        boardView.setOnSquareClicked(handler);
    }

    @Override
    public void showBoard(Map<Position, Piece> pieces, Position selected,
            List<Position> highlighted, Color bottomPlayer) {
        boardView.showBoard(pieces, selected, highlighted, bottomPlayer);
        winnerPanel.setVisible(false);
        saveButton.setDisable(false);
    }

    @Override
    public void animateMove(Position from, Position to, Map<Position, Piece> pieces,
            Color bottomPlayer, Runnable onFinished) {
        boardView.animateMove(from, to, pieces, bottomPlayer, onFinished);
    }

    @Override
    public void showTurn(Color player, boolean computer, int turnNumber, int movesUntilTransformation) {
        showPlayer(player, computer ? " (computer) is thinking" : " to move");
        String moves = movesUntilTransformation == 1
                ? "after this move" : "in " + movesUntilTransformation + " moves";
        turnLabel.setText("Turn " + turnNumber + "  ·  Time and Plus change " + moves);
    }

    @Override
    public void showHistory(List<MoveRecord> history, Optional<Color> computer) {
        historyPanel.show(history, computer);
    }

    @Override
    public void showWinner(Color winner) {
        showPlayer(winner, " wins");
        turnLabel.setText("The Sun has been captured");
        winnerPicture.getChildren().setAll(PieceViewFactory.create(PieceType.SUN, winner, 150));
        winnerLabel.setText(winner.getDisplayName() + " wins!");
        winnerPanel.setVisible(true);
        saveButton.setDisable(true);
    }

    @Override
    public <T> void runInBackground(Supplier<T> work, Consumer<T> onDone) {
        Thread worker = new Thread(() -> {
            T result = work.get();
            Platform.runLater(() -> onDone.accept(result));
        }, "computer-player");
        worker.setDaemon(true); // do not keep the application open
        worker.start();
    }

    /** Stops anything that is still moving, for when the player leaves the screen. */
    void stopAnimation() {
        boardView.stopAnimation();
    }

    /** Shows a player's name and color in the top bar. */
    private void showPlayer(Color player, String text) {
        playerLabel.setText(player.getDisplayName() + text);
        playerDot.getStyleClass().setAll(player == Color.BLUE ? "blue-dot" : "yellow-dot");
    }

    /** Creates the bar with the turn indicator and the game buttons. */
    private HBox createTopBar(AppView.Actions actions) {
        playerLabel.getStyleClass().add("player-label");
        turnLabel.getStyleClass().add("turn-label");
        HBox player = new HBox(10, playerDot, playerLabel);
        player.setAlignment(Pos.CENTER_LEFT);
        VBox status = new VBox(2, player, turnLabel);

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox bar = new HBox(8, status, space,
                createButton("New game", actions::newGame),
                saveButton,
                createButton("Load", actions::loadGame),
                createButton("Menu", actions::openMenu));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("top-bar");
        return bar;
    }

    /** Fills the panel that covers the board when someone wins. */
    private void createWinnerPanel(AppView.Actions actions) {
        winnerLabel.getStyleClass().add("winner-label");
        Button again = createButton("Play again", actions::playAgain);
        again.getStyleClass().add("main-button");
        HBox buttons = new HBox(12, again, createButton("Menu", actions::openMenu));
        buttons.setAlignment(Pos.CENTER);
        winnerPanel.getChildren().addAll(winnerPicture, winnerLabel, buttons);
        winnerPanel.setAlignment(Pos.CENTER);
        winnerPanel.getStyleClass().add("winner-panel");
        winnerPanel.setVisible(false);
    }

    /** Creates a button for one of the player's choices. */
    private static Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setMinWidth(Region.USE_PREF_SIZE);
        button.setOnAction(event -> action.run());
        return button;
    }
}
