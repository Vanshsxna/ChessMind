# ChessMind

Desktop chess game in Java 17 + JavaFX. You play White; the computer plays Black using a
custom Minimax search (depth 3).

- **Board / rules:** chesslib (legal moves, check, checkmate, draws)
- **AI:** `MinimaxAI` - Minimax over the game tree, White maximises, Black minimises
- **Evaluation:** `Evaluator` - material count + small centre-control bonus
- **Complexity:** O(b^d) with b ~ 30 legal moves and d = 3 plies

## Run
    mvn clean javafx:run

## Possible improvements
Alpha-Beta pruning, move ordering, difficulty levels, JUnit tests.
