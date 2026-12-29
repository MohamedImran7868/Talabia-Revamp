package src.view;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import src.model.computer.ComputerPlayer;
import src.model.computer.Difficulty;
import src.model.piece.Piece.Color;

/** The screen where the player chooses an opponent before a new game. */
class SetupScreen extends VBox {

    /** Who the player can play against. */
    private enum Opponent { COMPUTER, PERSON }

    private final ToggleGroup opponent = new ToggleGroup();
    private final ToggleGroup difficulty = new ToggleGroup();
    private final ToggleGroup color = new ToggleGroup();

    /** Creates the screen. */
    SetupScreen(AppView.Actions actions) {
        super(26);
        Label title = new Label("New game");
        title.getStyleClass().add("setup-title");

        VBox opponents = createChoice("Play against", opponent,
                List.of(Opponent.COMPUTER, Opponent.PERSON), Opponent.COMPUTER,
                choice -> choice == Opponent.COMPUTER ? "The computer" : "Another person");
        VBox difficulties = createChoice("Difficulty", difficulty,
                List.of(Difficulty.values()), Difficulty.MEDIUM, Difficulty::getDisplayName);
        VBox colors = createChoice("Your color", color,
                List.of(Color.YELLOW, Color.BLUE), Color.YELLOW,
                choice -> choice == Color.YELLOW ? "Yellow, moves first" : "Blue, moves second");

        // The last two choices only matter against the computer.
        opponent.selectedToggleProperty().addListener((property, before, after) -> {
            boolean person = after != null && after.getUserData() == Opponent.PERSON;
            difficulties.setDisable(person);
            colors.setDisable(person);
        });

        Button start = new Button("Start game");
        start.getStyleClass().addAll("menu-button", "main-button");
        start.setOnAction(event -> actions.startGame(getComputer()));
        Button back = new Button("Back");
        back.getStyleClass().add("menu-button");
        back.setOnAction(event -> actions.openMenu());
        VBox buttons = new VBox(14, start, back);
        buttons.setAlignment(Pos.CENTER);

        getChildren().addAll(title, opponents, difficulties, colors, buttons);
        setAlignment(Pos.CENTER);
        getStyleClass().add("menu-screen");
    }

    /** Returns the chosen computer player, or empty for a game between two people. */
    private Optional<ComputerPlayer> getComputer() {
        if (getChoice(opponent) == Opponent.PERSON) {
            return Optional.empty();
        }
        Color computerColor = getChoice(color) == Color.YELLOW ? Color.BLUE : Color.YELLOW;
        return Optional.of(new ComputerPlayer(computerColor, (Difficulty) getChoice(difficulty)));
    }

    /** Returns the value of the selected button in a group. */
    private static Object getChoice(ToggleGroup group) {
        return group.getSelectedToggle().getUserData();
    }

    /** Creates a row of buttons of which exactly one is selected. */
    private static <T> VBox createChoice(String title, ToggleGroup group, List<T> values,
            T selected, Function<T, String> name) {
        HBox buttons = new HBox(8);
        buttons.setAlignment(Pos.CENTER);
        for (T value : values) {
            ToggleButton button = new ToggleButton(name.apply(value));
            button.getStyleClass().add("choice-button");
            button.setUserData(value);
            button.setToggleGroup(group);
            button.setSelected(value == selected);
            buttons.getChildren().add(button);
        }
        // Clicking the selected button again would otherwise leave nothing selected.
        group.selectedToggleProperty().addListener((property, before, after) -> {
            if (after == null) {
                group.selectToggle(before);
            }
        });

        Label label = new Label(title);
        label.getStyleClass().add("choice-label");
        VBox choice = new VBox(8, label, buttons);
        choice.setAlignment(Pos.CENTER);
        return choice;
    }
}
