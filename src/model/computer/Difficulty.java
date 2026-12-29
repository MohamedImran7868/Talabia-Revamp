package src.model.computer;

import java.util.Random;
import java.util.function.Function;

/** How well the computer plays. */
public enum Difficulty {
    EASY("Easy", RandomStrategy::new),
    MEDIUM("Medium", random -> new SearchStrategy(2, random)),
    HARD("Hard", random -> new SearchStrategy(6, random));

    private final String displayName;
    private final Function<Random, MoveStrategy> strategy;

    /** Links a difficulty to its name and the strategy it uses. */
    Difficulty(String displayName, Function<Random, MoveStrategy> strategy) {
        this.displayName = displayName;
        this.strategy = strategy;
    }

    /** Returns the name shown on the screen and in saved games. */
    public String getDisplayName() {
        return displayName;
    }

    /** Creates the strategy, which uses the random numbers to vary its play. */
    MoveStrategy createStrategy(Random random) {
        return strategy.apply(random);
    }
}
