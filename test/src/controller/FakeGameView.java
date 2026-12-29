package src.controller;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.util.Position;
import src.view.GameView;

/** A game view without a screen that remembers what it was last told to show. */
class FakeGameView implements GameView {

    Map<Position, Piece> pieces;
    Position selected;
    Set<Position> highlighted = Set.of();
    Color bottomPlayer;
    String turn;
    final List<Color> winners = new ArrayList<>();

    /** Whether animations wait for {@link #finishAnimation} instead of ending at once. */
    boolean holdAnimations;

    private Consumer<Position> handler;
    private Runnable afterAnimation;

    /** Pretends that the player clicked a square. */
    void click(int row, int col) {
        handler.accept(new Position(row, col));
    }

    /** Ends the animation that is being held. */
    void finishAnimation() {
        afterAnimation.run();
    }

    @Override
    public void setOnSquareClicked(Consumer<Position> newHandler) {
        handler = newHandler;
    }

    @Override
    public void showBoard(Map<Position, Piece> newPieces, Position newSelected,
            List<Position> newHighlighted, Color newBottomPlayer) {
        pieces = newPieces;
        selected = newSelected;
        highlighted = new HashSet<>(newHighlighted);
        bottomPlayer = newBottomPlayer;
    }

    @Override
    public void animateMove(Position from, Position to, Map<Position, Piece> newPieces,
            Color newBottomPlayer, Runnable onFinished) {
        selected = null;
        highlighted = Set.of();
        afterAnimation = onFinished;
        if (!holdAnimations) {
            onFinished.run();
        }
    }

    @Override
    public void showTurn(Color player, int turnNumber, int movesUntilTransformation) {
        turn = player + " " + turnNumber + " " + movesUntilTransformation;
    }

    @Override
    public void showWinner(Color winner) {
        winners.add(winner);
    }
}
