package com.chessmind;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;

/**
 * Turns a chess position into a single number.
 * Positive = good for White, negative = good for Black.
 */
public class Evaluator {

    public static final int MATE = 100000;

    /** Material count plus a small bonus for pieces in the centre. */
    public static int evaluate(Board board) {
        int score = 0;
        for (Square sq : Square.values()) {
            if (sq == Square.NONE) continue;
            Piece p = board.getPiece(sq);
            if (p == Piece.NONE) continue;

            int value = pieceValue(p.getPieceType());
            if (isCentre(sq) && p.getPieceType() != PieceType.KING) {
                value += 15;
            }
            score += (p.getPieceSide() == Side.WHITE) ? value : -value;
        }
        return score;
    }

    /** Called when the side to move has no legal moves: checkmate or stalemate. */
    public static int terminalScore(Board board, int depthLeft) {
        if (board.isKingAttacked()) {
            // Side to move is checkmated. Larger depthLeft = mate found sooner = better.
            int score = MATE + depthLeft;
            return (board.getSideToMove() == Side.WHITE) ? -score : score;
        }
        return 0; // stalemate
    }

    private static int pieceValue(PieceType type) {
        return switch (type) {
            case PAWN -> 100;
            case KNIGHT -> 320;
            case BISHOP -> 330;
            case ROOK -> 500;
            case QUEEN -> 900;
            default -> 0;
        };
    }

    private static boolean isCentre(Square sq) {
        return sq == Square.D4 || sq == Square.E4 || sq == Square.D5 || sq == Square.E5;
    }
}
