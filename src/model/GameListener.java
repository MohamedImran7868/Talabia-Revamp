package src.model;

import src.model.util.Position;

/**
 * Something that wants to know when a move is made.
 *
 * <p>Design pattern: Observer. {@link Game} is the subject and tells its
 * listeners about a move without knowing who they are.
 */
@FunctionalInterface
public interface GameListener {

    /** Called after every successful move, once the game is fully up to date. */
    void moveMade(Position from, Position to);
}
