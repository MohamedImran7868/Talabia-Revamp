package src.model.computer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import src.model.Game;
import src.model.Move;
import src.model.piece.Piece;

/**
 * Looks a number of moves ahead, assuming that both players choose their best
 * moves, and picks the move with the best result.
 *
 * <p>This is a minimax search with alpha-beta pruning: it skips moves that cannot
 * change the result because the other player would already avoid that position.
 */
class SearchStrategy implements MoveStrategy {

    /** The score for winning, which is higher than any total of pieces. */
    private static final int WIN = 1_000_000;

    private final int depth;
    private final Random random;

    /** Creates a strategy that looks the given number of moves ahead. */
    SearchStrategy(int depth, Random random) {
        this.depth = depth;
        this.random = random;
    }

    @Override
    public Optional<Move> chooseMove(Game game) {
        List<Move> moves = new ArrayList<>(game.getAllLegalMoves());
        Collections.shuffle(moves, random); // so that equally good moves vary between games
        sortCapturesFirst(game, moves);

        Move best = null;
        int bestScore = -Integer.MAX_VALUE;
        for (Move move : moves) {
            int score = scoreAfter(game, move, depth, bestScore, Integer.MAX_VALUE);
            if (best == null || score > bestScore) {
                best = move;
                bestScore = score;
            }
        }
        return Optional.ofNullable(best);
    }

    /**
     * Returns how good a move is for the player who makes it.
     *
     * @param movesAhead how many moves to look at, including this one
     * @param alpha      the score this player can already get elsewhere
     * @param beta       the score above which the other player avoids this position
     */
    private int scoreAfter(Game game, Move move, int movesAhead, int alpha, int beta) {
        Game next = game.copy();
        next.move(move.from(), move.to());
        if (next.isGameOver()) {
            return WIN + movesAhead; // the more moves are left, the sooner the win
        }
        return -bestScore(next, movesAhead - 1, -beta, -alpha);
    }

    /** Returns the best score that the player whose turn it is can reach. */
    private int bestScore(Game game, int movesAhead, int alpha, int beta) {
        List<Move> moves = movesAhead == 0 ? List.of() : new ArrayList<>(game.getAllLegalMoves());
        if (moves.isEmpty()) {
            return countPieces(game);
        }
        sortCapturesFirst(game, moves);

        int best = -Integer.MAX_VALUE;
        for (Move move : moves) {
            best = Math.max(best, scoreAfter(game, move, movesAhead, Math.max(alpha, best), beta));
            if (best >= beta) {
                break; // the other player would not allow this position
            }
        }
        return best;
    }

    /** Looks at the most valuable captures first, which lets the search skip more moves. */
    private static void sortCapturesFirst(Game game, List<Move> moves) {
        moves.sort(Comparator.comparingInt(
                move -> -game.getPieceAt(move.to()).map(SearchStrategy::valueOf).orElse(0)));
    }

    /** Returns the value of the current player's pieces minus that of the other player's. */
    private static int countPieces(Game game) {
        int total = 0;
        for (Piece piece : game.getBoardSnapshot().values()) {
            total += piece.getColor() == game.getCurrentPlayer() ? valueOf(piece) : -valueOf(piece);
        }
        return total;
    }

    /** Returns roughly how useful a piece is. Time and Plus are equal as they keep changing. */
    private static int valueOf(Piece piece) {
        return switch (piece.getType()) {
            case POINT -> 100;
            case HOURGLASS -> 300;
            case TIME, PLUS -> 400;
            case SUN -> 10_000;
        };
    }
}
