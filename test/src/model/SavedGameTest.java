package src.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import src.model.piece.Piece;
import src.model.util.Position;

/** Checks that saved games are readable and load back exactly as they were. */
class SavedGameTest {

    @Test
    void aNewGameIsWrittenAsReadableText() {
        List<String> lines = SavedGame.toText(new Game()).lines()
                .map(line -> line.replaceAll(" +", " ")).toList();
        assertEquals("Talabia Chess saved game", lines.get(0));
        assertEquals("Moves made: 0", lines.get(1));
        assertEquals("Next player: Yellow", lines.get(2));
        assertEquals("Board:", lines.get(3));
        assertEquals("BluePlus BlueHourglass BlueTime BlueSun BlueTime BlueHourglass BluePlus",
                lines.get(4));
        assertEquals("- - - - - - -", lines.get(6));
        assertEquals(10, lines.size());
    }

    @Test
    void aLoadedGamePlaysOnExactlyLikeTheOriginal() throws InvalidSaveException {
        boolean pointHeadedBack = false;
        for (int seed = 0; seed < 200; seed++) {
            Random random = new Random(seed);
            Game original = new Game();
            for (int i = 0; i < 40 && !original.isGameOver(); i++) {
                String text = SavedGame.toText(original);
                Game loaded = SavedGame.fromText(text);
                assertEquals(text, SavedGame.toText(loaded));
                pointHeadedBack |= text.contains("PointBack");

                Position[] move = randomMove(original, random);
                assertTrue(original.move(move[0], move[1]));
                assertTrue(loaded.move(move[0], move[1]));
                assertEquals(SavedGame.toText(original), SavedGame.toText(loaded));
            }
        }
        assertTrue(pointHeadedBack, "some game should include a Point heading back");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Talabia Chess saved game | Shopping list      | This is not a Talabia Chess saved game.",
            "Moves made: 0            | Moves made: many   | \"many\" is not a valid number of moves.",
            "Moves made: 0            | Moves made: -4     | \"-4\" is not a valid number of moves.",
            "Next player: Yellow      | Next player: Blue  | The next player does not match the number of moves made.",
            "BlueSun                  | BlueMoon           | \"BlueMoon\" is not a piece.",
            "BlueSun                  | -                  | Blue should have one Sun but has 0.",
            "BlueSun                  | BlueSun BlueSun    | Row 1 of the board should have 7 squares but has 8.",
            "Board:                   | Board: Board:      | The saved game is incomplete or has extra lines."
    })
    void mistakesInAFileAreExplained(String original, String changed, String message) {
        String text = SavedGame.toText(new Game()).replace(original, changed);
        InvalidSaveException error = assertThrows(InvalidSaveException.class,
                () -> SavedGame.fromText(text));
        assertEquals(message, error.getMessage());
    }

    /** Picks one of the current player's legal moves, as a start and an end square. */
    private static Position[] randomMove(Game game, Random random) {
        List<Position[]> moves = new ArrayList<>();
        for (Piece piece : game.getBoardSnapshot().values()) {
            for (Position target : game.getLegalMoves(piece.getPosition())) {
                moves.add(new Position[] { piece.getPosition(), target });
            }
        }
        return moves.get(random.nextInt(moves.size()));
    }
}
