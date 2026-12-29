package src.model;

import src.model.util.Position;

/** A move of one piece from one square to another. */
public record Move(Position from, Position to) {
}
