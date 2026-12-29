# Design

Talabia chess follows the Model-View-Controller (MVC) pattern. All the rules are
in the model, so a different user interface can be added without changing them.

| Part | Package | Job |
| --- | --- | --- |
| Model | `src.model` | The board, the pieces, whose turn it is, legal moves and winning |
| View | `src.view` | Draws what it is given and reports clicks. Contains no rules |
| Controller | `src.controller` | Turns clicks into moves and tells the view what to draw |

The model does not use the view, the controller or JavaFX. The controller only
knows the `GameView` interface, not the JavaFX class behind it.

## What happens when a player clicks a square

```mermaid
sequenceDiagram
    actor Player
    Player->>BoardView: clicks a square
    BoardView->>GameController: position of the square
    GameController->>Game: move(from, to)
    Game->>Piece: getPossibleMoves(board)
    Game->>GameController: gameChanged()
    GameController->>BoardView: showBoard(...)
```

If no piece is selected yet, or the move is not allowed, the controller asks
`Game.canSelect` whether the clicked square can be selected instead.

## Classes

```mermaid
classDiagram
    class Piece {
        <<abstract>>
        +getPossibleMoves(board)
        +moveTo(position, board)
        +transformed()
        +endsGameWhenCaptured()
    }
    class GameView {
        <<interface>>
    }
    class GameListener {
        <<interface>>
    }
    Piece <|-- PointPiece
    Piece <|-- HourglassPiece
    Piece <|-- TimePiece
    Piece <|-- PlusPiece
    Piece <|-- SunPiece
    GameView <|.. BoardView
    Game *-- Board
    Board o-- Piece
    Game o-- GameListener
    GameController --> Game
    GameController --> GameView
    StartingLayout ..> PieceType
    PieceType ..> Piece : creates
    BoardView ..> PieceViewFactory
```

## Design patterns

| Pattern | Where | Why |
| --- | --- | --- |
| MVC | The three packages above | Keeps the rules separate from the screen |
| Observer | `Game` (subject), `GameListener` (observer), registered by `GameController` | The game announces changes without knowing who is listening |
| Template Method (hook methods) | `Game.move` calls `moveTo`, `transformed` and `endsGameWhenCaptured`, which `Piece` gives default behaviour | Every move runs the same way, and a piece overrides only the steps where it differs |
| Factory | `PieceType` creates pieces, `PieceViewFactory` creates their pictures | Setup and drawing code does not depend on the individual classes |

## Object-oriented concepts

- **Subclassing:** each kind of piece is a subclass of `Piece` and supplies its own moves.
- **Polymorphism:** `Game` never checks which kind of piece it is handling. A Point turns
  itself around in `moveTo`, Time and Plus say what they become in `transformed`, and only
  the Sun returns true from `endsGameWhenCaptured`.
- **Composition:** a `Game` creates and owns its `Board`.
- **Aggregation:** a `Board` holds pieces that are created elsewhere.
- **Delegation:** `Game` asks each piece for its moves, and `GameController` asks `Game`
  about every rule.

## Tests

`test.bat` runs the tests for the pieces, the game and the controller. They do not need
JavaFX or a screen.
