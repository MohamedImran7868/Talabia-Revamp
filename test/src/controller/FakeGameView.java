package src.controller;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import src.model.MoveRecord;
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
    List<MoveRecord> history = List.of();
    Optional<Color> computer = Optional.empty();
    final List<Color> winners = new ArrayList<>();

    /** Whether animations wait for {@link #finishAnimation} instead of ending at once. */
    boolean holdAnimations;

    /** Whether background work waits for {@link #finishThinking} instead of running at once. */
    boolean holdThinking;

    private Runnable thinking;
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

    /** Does the background work that is being held. */
    void finishThinking() {
        thinking.run();
    }

    @Override
    public <T> void runInBackground(Supplier<T> work, Consumer<T> onDone) {
        thinking = () -> onDone.accept(work.get());
        if (!holdThinking) {
            thinking.run();
        }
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
    public void showTurn(Color player, boolean computer, int turnNumber, int movesUntilTransformation) {
        turn = player + (computer ? " computer " : " ") + turnNumber + " " + movesUntilTransformation;
    }

    @Override
    public void showHistory(List<MoveRecord> newHistory, Optional<Color> newComputer) {
        history = newHistory;
        computer = newComputer;
    }

    @Override
    public void showWinner(Color winner) {
        winners.add(winner);
    }
}
