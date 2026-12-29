package src.model;

/**
 * Something that wants to know when the game changes.
 *
 * <p>Design pattern: Observer. {@link Game} is the subject and tells its
 * listeners about a change without knowing who they are.
 */
@FunctionalInterface
public interface GameListener {

    /** Called after every successful move, once the game is fully up to date. */
    void gameChanged();
}
