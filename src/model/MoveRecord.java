package src.model;

import java.util.Optional;
import src.model.piece.Piece.Color;
import src.model.piece.PieceType;

/**
 * One line in the history of a game.
 *
 * @param number     the number of the move, counting both players' moves from 1
 * @param player     who made the move
 * @param piece      the kind of piece that moved, as it was before the move
 * @param move       where it moved from and to
 * @param captured   the kind of piece it captured, if any
 * @param transforms whether the Time and Plus pieces changed after this move
 */
public record MoveRecord(int number, Color player, PieceType piece, Move move,
        Optional<PieceType> captured, boolean transforms) {
}
