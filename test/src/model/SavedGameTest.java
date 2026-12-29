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
        assertEquals(11, lines.size());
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
        String text = toText(new Game()).replace("Computer plays: nobody\n", "");
        assertEquals(Optional.empty(), SavedGame.fromText(text).computer());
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
