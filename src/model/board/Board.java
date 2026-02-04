package src.model.board;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import src.model.piece.Piece;
import src.model.util.Position;

public class Board {
    private final int rows;
    private final int cols;
    private final Map<Position, Piece> pieces = new HashMap<>();  
    
    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
    }

    public boolean isWithinBounds(Position position) {
        return position.getRow() >= 0 && position.getRow() < rows &&
               position.getCol() >= 0 && position.getCol() < cols;
    }

    public Optional<Piece> getPieceAt(Position position) {
        return Optional.ofNullable(pieces.get(position));
    }

    public boolean isOccupied(Position position) {
        return pieces.containsKey(position);
    }

    public void placePiece(Piece piece, Position position) {
        if (isOccupied(position)){
            throw new IllegalArgumentException("Position already occupied");
        }
        pieces.put(position, piece);
    }

    public void removePiece(Position position) {
        pieces.remove(position);
    }

    public Map<Position, Piece> getSnapshot() {
        return Map.copyOf(pieces);
    }

}