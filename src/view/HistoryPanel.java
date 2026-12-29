package src.view;

import java.util.List;
import java.util.Optional;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import src.model.MoveRecord;
import src.model.SquareName;
import src.model.piece.Piece.Color;

/** The list of moves next to the board. */
class HistoryPanel extends VBox {

    private static final double WIDTH = 300;
    private static final double PICTURE_SIZE = 34;

    private final ListView<MoveRecord> list = new ListView<>();
    private Optional<Color> computer = Optional.empty();

    /** Creates an empty list. */
    HistoryPanel() {
        super(10);
        Label title = new Label("Moves");
        title.getStyleClass().add("history-title");
        Label empty = new Label("No moves yet");
        empty.getStyleClass().add("history-note");

        list.setPlaceholder(empty);
        list.setCellFactory(view -> new MoveCell());
        list.setFocusTraversable(false);
        VBox.setVgrow(list, Priority.ALWAYS);

        getChildren().addAll(title, list);
        getStyleClass().add("history-panel");
        setMinWidth(WIDTH);
        setPrefWidth(WIDTH);
        setMaxWidth(WIDTH);
    }

    /**
     * Shows the moves, and scrolls to the latest one if there are new moves.
     *
     * @param newComputer the side the computer plays, or empty when two people play
     */
    void show(List<MoveRecord> history, Optional<Color> newComputer) {
        boolean samePlayers = computer.equals(newComputer);
        computer = newComputer;
        if (!samePlayers || !list.getItems().equals(history)) {
            list.getItems().setAll(history);
            list.refresh();
            list.scrollTo(history.size() - 1);
        }
    }

    /** Returns what to call a player: by color, or "You" and "Computer". */
    private String nameOf(Color player) {
        return computer.map(color -> color == player ? "Computer" : "You")
                .orElse(player.getDisplayName());
    }

    /** One move, followed by a banner if the Time and Plus pieces changed after it. */
    private class MoveCell extends ListCell<MoveRecord> {

        @Override
        protected void updateItem(MoveRecord item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                return;
            }
            VBox contents = new VBox(8, createMove(item));
            if (item.transforms()) {
                contents.getChildren().add(createBanner());
            }
            setGraphic(contents);
        }

        /** Shows the number, the piece, its squares, what it captured, and who moved it. */
        private HBox createMove(MoveRecord item) {
            Label number = new Label(item.number() + ".");
            number.getStyleClass().add("history-number");
            StackPane picture = new StackPane(
                    PieceViewFactory.create(item.piece(), item.player(), PICTURE_SIZE));
            picture.setMinWidth(PICTURE_SIZE); // some pictures are smaller than others

            Label squares = new Label(SquareName.of(item.move().from()) + " → "
                    + SquareName.of(item.move().to()));
            squares.getStyleClass().add("history-squares");
            VBox description = new VBox(squares);
            description.setAlignment(Pos.CENTER_LEFT);
            item.captured().ifPresent(captured -> {
                Label takes = new Label("takes " + captured.getDisplayName());
                takes.getStyleClass().add("history-capture");
                description.getChildren().add(takes);
            });

            Region space = new Region();
            HBox.setHgrow(space, Priority.ALWAYS);
            Label player = new Label(nameOf(item.player()));
            player.getStyleClass().addAll("history-player",
                    item.player() == Color.YELLOW ? "yellow-player" : "blue-player");

            HBox move = new HBox(8, number, picture, description, space, player);
            move.setAlignment(Pos.CENTER_LEFT);
            return move;
        }

        /** Creates the banner that sets a change of Time and Plus apart from the moves. */
        private Label createBanner() {
            Label banner = new Label("Time ⇄ Plus changed");
            banner.getStyleClass().add("history-banner");
            banner.setMaxWidth(Double.MAX_VALUE);
            return banner;
        }
    }
}
