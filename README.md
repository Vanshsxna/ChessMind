# ChessMind

A desktop chess game built in **Java 17 and JavaFX**. You play White, and the computer plays Black using a **Minimax search** written for this project.

Built as a Data Structures and Algorithms (DSA) internship project at Hindustan College of Science and Technology, Mathura (B.Tech CSE, 2026-2027).

![ChessMind screenshot](docs/screenshot.png)

## Features

- 8 x 8 graphical board with piece images
- Click a piece to see its legal moves highlighted
- Computer opponent using Minimax (search depth 3)
- Check, checkmate and draw detection
- Pawn promotion (automatically becomes a queen)
- New Game button
- The window stays responsive while the computer thinks

## Tech Stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 17 or higher | Language |
| JavaFX | 17.0.10 | Graphical interface |
| Maven | 3.8+ | Build and dependencies |
| chesslib | 1.3.4 | Board, legal moves, check/checkmate/draw rules |

chesslib handles only the rules of chess. The AI, the evaluation function, the user interface and the threading are written in this project.

## How to Run

1. Install JDK 17+ and Apache Maven.
2. Open a terminal in the project folder (the one containing `pom.xml`).
3. Run:

```
mvn clean javafx:run
```

The first run downloads the dependencies, so an internet connection is needed. chesslib is downloaded from JitPack, which is declared in `pom.xml`.

## Project Structure

```
chessmind/
  pom.xml
  README.md
  src/main/java/com/chessmind/
    Main.java        JavaFX board, clicks and status messages
    MinimaxAI.java   Minimax search for the computer's move
    Evaluator.java   Scores a position
    Launcher.java    Entry point for running from an IDE
  src/main/resources/pieces/   12 PNG piece images
```

## How the AI Works

1. The computer copies the board and searches **3 plies**: its move, your reply, its next move.
2. The search is **recursive with backtracking**: play a move, search deeper, undo the move.
3. White maximises the score and Black minimises it (**Minimax**).
4. Each final position is scored by the evaluation function. If several moves tie, one is chosen at random.

**Evaluation function**

- Score = total White piece value minus total Black piece value
- Piece values: pawn 100, knight 320, bishop 330, rook 500, queen 900, king 0
- +15 for any non-king piece on d4, e4, d5 or e5
- Checkmate scores 100000 plus the remaining depth, so a faster mate scores higher
- Stalemate scores 0

**Complexity**

- Time: O(b^d), with about 30 legal moves per position (b) and depth 3 (d), roughly 27,000 positions per move
- Space: O(b x d)

## DSA Concepts Used

Game tree, Minimax, recursion, backtracking, 2D array, ArrayList, HashSet, EnumMap, linear search, Big-O analysis.

## Limitations

- Searches only 3 plies deep
- Evaluates material and centre control only
- A checkmate that occurs exactly at the last search level is not detected
- Pawns always promote to a queen

## Future Improvements

- Alpha-Beta pruning and move ordering
- Transposition table (hash map)
- Better evaluation (piece positions, pawn structure, king safety)
- Difficulty levels
- Undo/redo and move history
- Save and load games (FEN / PGN)
- JUnit tests

## Author

**<Student Name>** (Roll No. <Roll Number>)
B.Tech Computer Science and Engineering, Hindustan College of Science and Technology, Mathura

## Acknowledgements

- [chesslib](https://github.com/bhlangonijr/chesslib) for the chess rules
- [OpenJFX](https://openjfx.io) for the JavaFX framework
