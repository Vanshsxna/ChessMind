package com.chessmind;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Plain Minimax (no pruning yet). White maximises the score, Black minimises it.
 */
public class MinimaxAI {

    private final int depth;
    private final Random random = new Random();

    public MinimaxAI(int depth) {
        this.depth = depth;
    }

    /** Returns the best move for the side to move, or null if there are no legal moves. */
    public Move findBestMove(Board board) {
        List<Move> moves = board.legalMoves();
        if (moves.isEmpty()) return null;

        boolean maximizing = board.getSideToMove() == Side.WHITE;
        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        List<Move> bestMoves = new ArrayList<>();

        for (Move move : moves) {
            board.doMove(move);
            int score = minimax(board, depth - 1);
            board.undoMove();

            if ((maximizing && score > bestScore) || (!maximizing && score < bestScore)) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
        }
        // Pick randomly among equally good moves so the AI doesn't repeat itself.
        return bestMoves.get(random.nextInt(bestMoves.size()));
    }

    private int minimax(Board board, int depth) {
        if (depth == 0) {
            return Evaluator.evaluate(board);
        }
        List<Move> moves = board.legalMoves();
        if (moves.isEmpty()) {
            return Evaluator.terminalScore(board, depth);
        }

        boolean maximizing = board.getSideToMove() == Side.WHITE;
        int best = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (Move move : moves) {
            board.doMove(move);
            int score = minimax(board, depth - 1);
            board.undoMove();
            best = maximizing ? Math.max(best, score) : Math.min(best, score);
        }
        return best;
    }
}
