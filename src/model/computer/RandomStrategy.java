package src.model.computer;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import src.model.Game;
import src.model.Move;
import src.model.piece.Piece;

/** Plays any legal move, but always captures the Sun when it can. */
class RandomStrategy implements MoveStrategy {

    private final Random random;

    /** Creates the strategy with a source of random numbers. */
    RandomStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Optional<Move> chooseMove(Game game) {
        List<Move> moves = game.getAllLegalMoves();
        if (moves.isEmpty()) {
            return Optional.empty();
        }
        Optional<Move> winningMove = moves.stream()
                .filter(move -> game.getPieceAt(move.to())
                        .filter(Piece::endsGameWhenCaptured).isPresent())
                .findFirst();
        return winningMove.or(() -> Optional.of(moves.get(random.nextInt(moves.size()))));
    }
}
