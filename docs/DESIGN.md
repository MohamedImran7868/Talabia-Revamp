# Design

Talabia chess follows the Model-View-Controller (MVC) pattern. All the rules are
in the model, so a different user interface can be added without changing them.

| Part | Package | Job |
| --- | --- | --- |
| Model | `src.model` | The board, the pieces, whose turn it is, legal moves and winning |
| View | `src.view` | Draws what it is given and reports clicks. Contains no rules |
| Controller | `src.controller` | Turns clicks into moves and tells the view what to draw |

The model does not use the view, the controller or JavaFX. The controllers only
know the `AppView` and `GameView` interfaces, not the JavaFX classes behind them.

There are two controllers. `AppController` starts, saves, loads and leaves games.
`GameController` handles the board of one match, and is created anew for each match.
A `Match` is a `Game` together with the `ComputerPlayer`, if there is one.

The model follows three ideas:

- A piece knows what it is, the board knows what exists, and the game knows what is allowed.
- Pieces propose moves, the game validates them, and the board executes them.
- The game creates the world, the board stores it, and the pieces live in it.

## What happens when a player clicks a square

```mermaid
sequenceDiagram
    actor Player
    Player->>GameScreen: clicks a square
    GameScreen->>GameController: position of the square
    GameController->>Game: move(from, to)
    Game->>Piece: getPossibleMoves(board)
    Game->>GameController: moveMade(from, to)
    GameController->>GameScreen: animateMove(...)
    GameScreen->>GameController: animation finished
    GameController->>GameScreen: showBoard(...), showTurn(...) and showHistory(...)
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
    class AppView {
        <<interface>>
    }
    class MoveStrategy {
        <<interface>>
        +chooseMove(game)
    }
    class GameListener {
        <<interface>>
    }
    Piece <|-- PointPiece
    Piece <|-- HourglassPiece
    Piece <|-- TimePiece
    Piece <|-- PlusPiece
    Piece <|-- SunPiece
    GameView <|.. GameScreen
    AppView <|.. MainWindow
    MainWindow *-- MenuScreen
    MainWindow *-- SetupScreen
    MainWindow *-- GameScreen
    GameScreen *-- BoardView
    GameScreen *-- HistoryPanel
    Game *-- Board
    Board o-- Piece
    Game *-- MoveRecord : history
    Game o-- GameListener
    AppController --> AppView
    AppController --> Match
    Match o-- Game
    Match o-- ComputerPlayer
    ComputerPlayer --> Difficulty
    Difficulty ..> MoveStrategy : creates
    MoveStrategy <|.. RandomStrategy
    MoveStrategy <|.. SearchStrategy
    AppController ..> GameController : creates
    AppController ..> SavedGame
    SavedGame ..> Match : saves and loads
    GameController --> Match
    GameController --> GameView
    StartingLayout ..> PieceType
    PieceType ..> Piece : creates
    BoardView ..> PieceViewFactory
```

## Design patterns

| Pattern | Where | Why |
| --- | --- | --- |
| MVC | The three packages above | Keeps the rules separate from the screen |
| Observer | `Game` (subject), `GameListener` (observer), registered by both controllers | The game announces moves without knowing who is listening |
| Template Method (hook methods) | `Game.move` calls `moveTo`, `transformed` and `endsGameWhenCaptured`, which `Piece` gives default behaviour | Every move runs the same way, and a piece overrides only the steps where it differs |
| Strategy | `MoveStrategy`, with `RandomStrategy` and `SearchStrategy`, chosen by `Difficulty` | The computer can play in different ways without the rest of the program knowing which |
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

## The computer player

| Difficulty | How it plays |
| --- | --- |
| Easy | Any legal move, but it takes the Sun when it can |
| Medium | Looks 2 moves ahead |
| Hard | Looks 6 moves ahead |

Medium and Hard use a minimax search with alpha-beta pruning. It tries moves on copies of
the game, including the Time/Plus change, and compares the value of the pieces that are
left. The search runs in the background, so the window does not freeze.

## Saved games

`SavedGame` writes a text file that people can read. The board is shown the way Yellow
sees it. A dash is an empty square, and `YellowPointBack` is a Point on its way back.

```
Talabia Chess saved game
Moves made: 1
Next player: Blue
Computer plays: Blue (Hard)
Board:
BluePlus         BlueHourglass    BlueTime         BlueSun          ...
Moves:
1. Yellow Point A2 to A3
```

Squares are named as in chess: A1 is in Yellow's bottom left corner. Files from before
there was a computer player or a move history still load.

A file with mistakes is not loaded, and the player is told what is wrong with it.

## Tests

`test.bat` runs the tests for the pieces, the game, the computer player, saved games and the controllers. They do not need
JavaFX or a screen.
