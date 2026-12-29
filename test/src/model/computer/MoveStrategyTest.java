package src.model.computer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import src.model.Game;
import src.model.Move;
import src.model.piece.Piece.Color;
import src.model.util.Position;

/** Checks that the computer plays legally, and better at higher difficulties. */
class MoveStrategyTest {

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void capturesTheSunWhenItCan(Difficulty difficulty) {
        Game game = gameWithYellowHourglassNextToTheBlueSun();
        play(game, 1, 5, 2, 5);
        assertEquals(new Position(0, 3), choose(difficulty, game, 1).to());
    }

    @ParameterizedTest
    @EnumSource(value = Difficulty.class, names = { "MEDIUM", "HARD" })
    void savesItsOwnSun(Difficulty difficulty) {
        for (int seed = 0; seed < 5; seed++) {
            Game game = gameWithYellowHourglassNextToTheBlueSun();
            Move answer = choose(difficulty, game, seed);
            game.move(answer.from(), answer.to());
            for (Move threat : game.getAllLegalMoves()) {
                Game next = game.copy();
                next.move(threat.from(), threat.to());
                assertFalse(next.isGameOver(), answer + " leaves the Sun in danger");
            }
        }
    }

    @Test
    void choosingAMoveDoesNotChangeTheGame() {
        Game game = new Game();
        choose(Difficulty.HARD, game, 1);
        assertEquals(0, game.getMoveCount());
        assertEquals(Color.YELLOW, game.getCurrentPlayer());
        assertEquals(28, game.getBoardSnapshot().size());
    }

    @Test
    void mediumBeatsEasy() {
        assertTrue(countWins(Difficulty.MEDIUM, Difficulty.EASY, 10) >= 9);
    }

    @Test
    void hardBeatsMedium() {
        assertTrue(countWins(Difficulty.HARD, Difficulty.MEDIUM, 4) >= 3);
    }

    /** Plays games with fixed random numbers and returns how many the first one wins. */
    private static int countWins(Difficulty first, Difficulty second, int games) {
        int wins = 0;
        for (int seed = 0; seed < games; seed++) {
            Color firstColor = seed % 2 == 0 ? Color.YELLOW : Color.BLUE;
            MoveStrategy firstStrategy = first.createStrategy(new Random(seed));
            MoveStrategy secondStrategy = second.createStrategy(new Random(seed + 100));
            Game game = new Game();
            while (!game.isGameOver() && game.getMoveCount() < 120) {
                MoveStrategy next = game.getCurrentPlayer() == firstColor
                        ? firstStrategy : secondStrategy;
                Move move = next.chooseMove(game).orElseThrow();
                assertTrue(game.move(move.from(), move.to()), move + " should be legal");
            }
            if (game.getWinner().filter(winner -> winner == firstColor).isPresent()) {
                wins++;
            }
        }
        return wins;
    }

    /** Returns a game in which it is Blue's turn and a Yellow Hourglass attacks the Sun. */
    private static Game gameWithYellowHourglassNextToTheBlueSun() {
        Game game = new Game();
        play(game, 5, 1, 3, 2);
        play(game, 1, 6, 2, 6);
        play(game, 3, 2, 2, 4);
        return game;
    }

    /** Makes a move that must be legal. */
    private static void play(Game game, int fromRow, int fromCol, int toRow, int toCol) {
        assertTrue(game.move(new Position(fromRow, fromCol), new Position(toRow, toCol)));
    }

    /** Lets a difficulty choose a move with fixed random numbers. */
    private static Move choose(Difficulty difficulty, Game game, int seed) {
        return difficulty.createStrategy(new Random(seed)).chooseMove(game).orElseThrow();
    }
}
