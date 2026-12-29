package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import src.model.computer.ComputerPlayer;
import src.model.computer.Difficulty;
import src.model.piece.Piece.Color;
import src.model.util.Position;

/** Checks that saved games are readable and load back exactly as they were. */
class SavedGameTest {

    @Test
    void aNewGameIsWrittenAsReadableText() {
        List<String> lines = toText(new Game()).lines()
                .map(line -> line.replaceAll(" +", " ")).toList();
        assertEquals("Talabia Chess saved game", lines.get(0));
        assertEquals("Moves made: 0", lines.get(1));
        assertEquals("Next player: Yellow", lines.get(2));
        assertEquals("Computer plays: nobody", lines.get(3));
        assertEquals("Board:", lines.get(4));
        assertEquals("BluePlus BlueHourglass BlueTime BlueSun BlueTime BlueHourglass BluePlus",
                lines.get(5));
        assertEquals("- - - - - - -", lines.get(7));
        assertEquals("Moves:", lines.get(11));
        assertEquals(12, lines.size());
    }

    @Test
    void aLoadedGamePlaysOnExactlyLikeTheOriginal() throws InvalidSaveException {
        boolean pointHeadedBack = false;
        for (int seed = 0; seed < 200; seed++) {
            Random random = new Random(seed);
            Game original = new Game();
            for (int i = 0; i < 40 && !original.isGameOver(); i++) {
                String text = toText(original);
                Game loaded = SavedGame.fromText(text).game();
                assertEquals(text, toText(loaded));
                assertEquals(original.getHistory(), loaded.getHistory());
                pointHeadedBack |= text.contains("PointBack");

                Move move = randomMove(original, random);
                assertTrue(original.move(move.from(), move.to()));
                assertTrue(loaded.move(move.from(), move.to()));
                assertEquals(toText(original), toText(loaded));
            }
        }
        assertTrue(pointHeadedBack, "some game should include a Point heading back");
    }

    @Test
    void theComputerPlayerIsSavedToo() throws InvalidSaveException {
        for (Color color : Color.values()) {
            for (Difficulty difficulty : Difficulty.values()) {
                Match match = new Match(new Game(),
                        Optional.of(new ComputerPlayer(color, difficulty)));
                assertEquals(match.computer(),
                        SavedGame.fromText(SavedGame.toText(match)).computer());
            }
        }
    }

    @Test
    void gamesSavedBeforeThereWasAComputerPlayerStillLoad() throws InvalidSaveException {
        String text = toText(new Game()).replace("Computer plays: nobody\n", "")
                .replace("Moves:\n", "");
        assertEquals(Optional.empty(), SavedGame.fromText(text).computer());
    }

    @Test
    void theHistoryIsWrittenAsReadableText() {
        assertTrue(textAfterACapture().endsWith("""
                Moves:
                1. Yellow Hourglass B1 to C3
                2. Blue Point G5 to G4
                3. Yellow Hourglass C3 to D5, captures Point
                """));
    }

    @Test
    void gamesSavedWithoutAHistoryStillLoadAndContinue() throws InvalidSaveException {
        String text = textAfterACapture();
        Game game = SavedGame.fromText(text.substring(0, text.indexOf("Moves:"))).game();
        assertEquals(List.of(), game.getHistory());

        Move move = game.getAllLegalMoves().get(0);
        game.move(move.from(), move.to());
        Game again = SavedGame.fromText(toText(game)).game();
        assertEquals(1, again.getHistory().size());
        assertEquals(4, again.getHistory().get(0).number());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "2. Blue Point G5 to G4   | 5. Blue Point G5 to G4   | 2",
            "2. Blue Point G5 to G4   | 2. Yellow Point G5 to G4 | 2",
            "2. Blue Point G5 to G4   | 2. Blue Point G5 to Z9   | 2",
            "3. Yellow Hourglass C3   | 3. Yellow Teapot C3      | 3",
            "captures Point           | captures Teapot          | 3"
    })
    void mistakesInTheHistoryAreExplained(String original, String changed, int number) {
        String text = textAfterACapture().replace(original, changed);
        InvalidSaveException error = assertThrows(InvalidSaveException.class,
                () -> SavedGame.fromText(text));
        assertTrue(error.getMessage().endsWith("is not a valid move " + number + "."));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Talabia Chess saved game | Shopping list      | This is not a Talabia Chess saved game.",
            "Moves made: 0            | Moves made: many   | \"many\" is not a valid number of moves.",
            "Moves made: 0            | Moves made: -4     | \"-4\" is not a valid number of moves.",
            "Next player: Yellow      | Next player: Blue  | The next player does not match the number of moves made.",
            "Computer plays: nobody   | Computer plays: Me | \"Me\" is not a computer player.",
            "BlueSun                  | BlueMoon           | \"BlueMoon\" is not a piece.",
            "BlueSun                  | -                  | Blue should have one Sun but has 0.",
            "BlueSun                  | BlueSun BlueSun    | Row 1 of the board should have 7 squares but has 8.",
            "Board:                   | Board: Board:      | The saved game is incomplete or has extra lines."
    })
    void mistakesInAFileAreExplained(String original, String changed, String message) {
        String text = toText(new Game()).replace(original, changed);
        InvalidSaveException error = assertThrows(InvalidSaveException.class,
                () -> SavedGame.fromText(text));
        assertEquals(message, error.getMessage());
    }

    /** Describes a game after three moves, of which the last captures a Point. */
    private static String textAfterACapture() {
        Game game = new Game();
        game.move(new Position(5, 1), new Position(3, 2));
        game.move(new Position(1, 6), new Position(2, 6));
        game.move(new Position(3, 2), new Position(1, 3));
        return toText(game);
    }

    /** Describes a game between two people. */
    private static String toText(Game game) {
        return SavedGame.toText(new Match(game, Optional.empty()));
    }

    /** Picks one of the current player's legal moves. */
    private static Move randomMove(Game game, Random random) {
        List<Move> moves = game.getAllLegalMoves();
        return moves.get(random.nextInt(moves.size()));
    }
}
