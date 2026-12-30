<p align="center"><img src="assets/logo.png" alt="Talabia Chess logo" width="140"></p>

# Talabia Chess

Talabia Chess is a two-sided strategy game on a board of 7 columns and 6 rows. It works like
chess with one twist: every two turns, two kinds of piece change into each other. This is a
desktop version written in Java and JavaFX.

![A game of Talabia Chess with the move history on the right](docs/screenshot.png)

- Play against another person, or against the computer on Easy, Medium or Hard
- See your possible moves, whose turn it is, and who made every move so far
- Save a game to a readable text file and continue it later
- Resize the window as you like; in a two-player game, the board turns to face whoever moves next

## Rules

Yellow moves first, then the players take turns. **You win by capturing the other player's Sun.**

You capture a piece by moving onto its square. You cannot move onto your own pieces.

| Piece | How it moves |
| --- | --- |
| **Point** (arrow) | 1 or 2 steps forward. At the end of the board it turns around and heads back |
| **Hourglass** | In an L shape, like a knight in chess. It is the only piece that can skip over others |
| **Time** (×) | Any distance diagonally |
| **Plus** (+) | Any distance horizontally or vertically |
| **Sun** | 1 step in any direction |

**Time and Plus change.** One turn is a Yellow move and a Blue move. After every 2 turns, all
Time pieces become Plus pieces and all Plus pieces become Time pieces, for both players. The
top of the window shows how many moves are left until the next change.

## Setup on Windows

1. Install a [Java Development Kit](https://www.oracle.com/java/technologies/downloads/),
   version 25.
2. Download the [JavaFX 25 SDK](https://www.oracle.com/java/technologies/downloads/javafx/)
   for Windows (the `sdk` file, not `jmods`) and unzip it into `C:\Program Files\Java`.
   `build.bat` and `launchGame.bat` expect the folder to be called `javafx-sdk-25.0.2`. If
   yours has another name or place, change the path in both files.
3. Download this project, or clone it:

   ```
   git clone https://github.com/MohamedImran7868/Talabia-Revamp.git
   ```

4. Double-click `build.bat`. This creates `Talabia.jar`, which stays on your
   computer and is not part of the repository.
5. Double-click `launchGame.bat` to play. Keep the black window open while you play.

Run `build.bat` again whenever the code changes. Otherwise `launchGame.bat` starts the older
version.

## Tests

Run `test.bat`. The first time, it downloads JUnit into the `lib` folder.

## How the code is organized

The project follows the Model-View-Controller pattern:

| Folder | Contents |
| --- | --- |
| `src/model` | The rules, the pieces, the computer player and saved games |
| `src/view` | The JavaFX screens |
| `src/controller` | Connects the two |
| `test` | The automated tests |
| `assets` | The pictures and the style sheet |
| `docs` | The design document and the screenshot |

[docs/DESIGN.md](docs/DESIGN.md) explains the classes and the design patterns.
