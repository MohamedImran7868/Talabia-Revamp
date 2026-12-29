package src.view;

import java.util.List;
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

/** The list of moves next to the board. */
class HistoryPanel extends VBox {

    private static final double WIDTH = 270;
    private static final double PICTURE_SIZE = 34;

    private final ListView<MoveRecord> list = new ListView<>();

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

    /** Shows the moves, and scrolls to the latest one if there are new moves. */
    void show(List<MoveRecord> history) {
        if (!list.getItems().equals(history)) {
            list.getItems().setAll(history);
            list.scrollTo(history.size() - 1);
        }
    }

    /** One line: the number, the piece, its squares, and what it captured. */
    private static class MoveCell extends ListCell<MoveRecord> {

        @Override
        protected void updateItem(MoveRecord item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty || item == null ? null : createLine(item));
        }

        /** Creates the contents of the line. */
        private static VBox createLine(MoveRecord item) {
            Label number = new Label(item.number() + ".");
            number.getStyleClass().add("history-number");
            Label squares = new Label(SquareName.of(item.move().from()) + " → "
                    + SquareName.of(item.move().to()));
            squares.getStyleClass().add("history-squares");
            StackPane picture = new StackPane(
                    PieceViewFactory.create(item.piece(), item.player(), PICTURE_SIZE));
            picture.setMinWidth(PICTURE_SIZE); // some pictures are smaller than others
            HBox move = new HBox(8, number, picture, squares);
            move.setAlignment(Pos.CENTER_LEFT);

            item.captured().ifPresent(captured -> {
                Region space = new Region();
                HBox.setHgrow(space, Priority.ALWAYS);
                Label takes = new Label("takes " + captured.getDisplayName());
                takes.getStyleClass().add("history-capture");
                move.getChildren().addAll(space, takes);
            });

            VBox line = new VBox(2, move);
            if (item.transforms()) {
                Label note = new Label("Time and Plus changed");
                note.getStyleClass().add("history-note");
                line.getChildren().add(note);
            }
            return line;
        }
    }
}
