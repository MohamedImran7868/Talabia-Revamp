package src.game;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import src.model.board.Board;
import src.model.piece.Piece;
import src.model.piece.Piece.Color;
import src.model.util.Position;

public class Game {

    private final Board board;
    private Color currentPlayer;
    private boolean gameOver = false;

    public Game(){
        this.board = new Board(7,6);
        this.currentPlayer = Color.BLUE;
        intializePieces();
    }

    public boolean move (Position from, Position to){
        if (gameOver) {
            return false;
        }
        Optional<Piece> pieceOpt = board.getPieceAt(from);
        if(pieceOpt.isEmpty()){
            return false;
        }

        Piece piece = pieceOpt.get();
        if(piece.getColor() != currentPlayer){
            return false;
        }

        List<Position> possibleMoves = piece.getPossibleMoves(board);
        if(possibleMoves.contains(to)){
            return false;
        }

        // capture if needed
        board.getPieceAt(to).ifPresent(captured -> {
            board.removePiece(to);
            // check win condition here if captured is Sun
        });

        // move piece on board
        board.removePiece(from);
        board.placePiece(piece, to);

        // update piece position
        piece.setPosition(to);

        // switch turn
        currentPlayer = (currentPlayer == Color.BLUE)
                ? Color.YELLOW
                : Color.BLUE;
                
        return true;
    }

    public Color getCurrentPlayer(){
        return currentPlayer;
    }

    public Map<Position, Piece> getBoardSnapshot() {
        return board.getSnapshot();
    }

    // public Map<Position, Piece> getBoardState(){
    //     return Map.copyOf(board.getInternalMap());
    // }

    public boolean isGameOver(){
        return gameOver;
    }

    private void intializePieces(){
        // Initialize pieces on the board for both players
    }
    
}
