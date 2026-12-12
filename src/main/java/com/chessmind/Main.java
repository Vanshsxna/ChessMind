package com.chessmind;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * ChessMind: you play White, the computer (Minimax AI) plays Black.
 */
public class Main extends Application {

    private static final int AI_DEPTH = 3;

    private Board board = new Board();
    private final MinimaxAI ai = new MinimaxAI(AI_DEPTH);
    private final Button[][] cells = new Button[8][8]; // [rank][file]
    private final Map<Piece, Image> pieceImages = new EnumMap<>(Piece.class);
    private final Label status = new Label();
    private Button newGameButton;
    private Square selected = null;
    private boolean aiThinking = false;

    @Override
    public void start(Stage stage) {
        GridPane grid = new GridPane();
        for (int r = 7; r >= 0; r--) {
            for (int f = 0; f < 8; f++) {
                Button b = new Button();
                b.setPrefSize(72, 72);
                b.setMinSize(72, 72);
                final int file = f;
                final int rank = r;
                b.setOnAction(e -> onCellClicked(file, rank));
                cells[r][f] = b;
                grid.add(b, f, 7 - r);
            }
        }

        status.setStyle("-fx-font-size: 16px;");
        newGameButton = new Button("New Game");
        newGameButton.setOnAction(e -> newGame());

        BorderPane root = new BorderPane();
        root.setTop(status);
        BorderPane.setAlignment(status, Pos.CENTER);
        BorderPane.setMargin(status, new Insets(10));
        root.setCenter(grid);
        root.setBottom(newGameButton);
        BorderPane.setAlignment(newGameButton, Pos.CENTER);
        BorderPane.setMargin(newGameButton, new Insets(10));

        stage.setTitle("ChessMind");
        stage.setScene(new Scene(root));
        stage.setResizable(false);
        stage.show();

        loadPieceImages();
        refresh();
    }

    /** Loads the 12 piece pictures from src/main/resources/pieces (falls back to letters if missing). */
    private void loadPieceImages() {
        for (Piece p : Piece.values()) {
            if (p == Piece.NONE) continue;
            String file = (p.getPieceSide() == Side.WHITE ? "w" : "b") + symbol(p) + ".png";
            InputStream stream = Main.class.getResourceAsStream("/pieces/" + file);
            if (stream != null) {
                pieceImages.put(p, new Image(stream, 64, 64, true, true));
            }
        }
    }

    private void onCellClicked(int file, int rank) {
        if (aiThinking || isGameOver()) return;
        Square clicked = square(file, rank);

        if (selected == null) {
            if (isWhitePiece(clicked)) selected = clicked;
        } else {
            Move move = findHumanMove(selected, clicked);
            if (move != null) {
                board.doMove(move);
                selected = null;
                refresh();
                if (!isGameOver()) playComputerMove();
                return;
            }
            // Not a legal destination: re-select if it's another White piece, else deselect.
            selected = isWhitePiece(clicked) ? clicked : null;
        }
        refresh();
    }

    /** Finds the legal move from -> to (auto-queens on promotion). */
    private Move findHumanMove(Square from, Square to) {
        for (Move m : board.legalMoves()) {
            if (m.getFrom() == from && m.getTo() == to
                    && (m.getPromotion() == Piece.NONE || m.getPromotion() == Piece.WHITE_QUEEN)) {
                return m;
            }
        }
        return null;
    }

    private void playComputerMove() {
        aiThinking = true;
        newGameButton.setDisable(true);
        status.setText("Computer is thinking...");

        Board copy = board.clone(); // AI searches on a copy so the UI board stays safe
        Thread worker = new Thread(() -> {
            Move best = ai.findBestMove(copy);
            Platform.runLater(() -> {
                if (best != null) board.doMove(best);
                aiThinking = false;
                newGameButton.setDisable(false);
                refresh();
            });
        });
        worker.setDaemon(true);
        worker.start();
    }

    private void newGame() {
        board = new Board();
        selected = null;
        refresh();
    }

    private boolean isGameOver() {
        return board.isMated() || board.isStaleMate() || board.isDraw();
    }

    private boolean isWhitePiece(Square sq) {
        Piece p = board.getPiece(sq);
        return p != Piece.NONE && p.getPieceSide() == Side.WHITE;
    }

    private static Square square(int file, int rank) {
        return Square.valueOf("" + (char) ('A' + file) + (rank + 1));
    }

    private void refresh() {
        Set<Square> targets = new HashSet<>();
        if (selected != null) {
            for (Move m : board.legalMoves()) {
                if (m.getFrom() == selected) targets.add(m.getTo());
            }
        }

        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 8; f++) {
                Square sq = square(f, r);
                Button b = cells[r][f];
                Piece piece = board.getPiece(sq);

                Image img = pieceImages.get(piece);
                if (img != null) {
                    b.setText("");
                    b.setGraphic(new ImageView(img));
                } else {
                    b.setGraphic(null);
                    b.setText(symbol(piece));
                }

                String bg = ((f + r) % 2 == 0) ? "#b58863" : "#f0d9b5";
                if (sq == selected) bg = "#f6f669";
                else if (targets.contains(sq)) bg = "#9bd27a";
                String textColor = (piece.getPieceSide() == Side.WHITE) ? "#0b3dff" : "#000000";
                b.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 0; -fx-padding: 0;"
                        + " -fx-font-family: 'Arial'; -fx-font-size: 34px; -fx-font-weight: bold;"
                        + " -fx-text-fill: " + textColor + ";");
            }
        }
        updateStatus();
    }

    private void updateStatus() {
        if (aiThinking) return;
        if (board.isMated()) {
            status.setText(board.getSideToMove() == Side.WHITE
                    ? "Checkmate! Computer wins." : "Checkmate! You win!");
        } else if (board.isStaleMate() || board.isDraw()) {
            status.setText("Draw.");
        } else if (board.isKingAttacked()) {
            status.setText("Your turn (White) - you are in check!");
        } else {
            status.setText("Your turn (White)");
        }
    }

    /** One-letter label for a piece (K, Q, R, B, N, P). Also used to build the image file names. */
    private static String symbol(Piece p) {
        if (p == Piece.NONE) return "";
        return switch (p.getPieceType()) {
            case KING -> "K";
            case QUEEN -> "Q";
            case ROOK -> "R";
            case BISHOP -> "B";
            case KNIGHT -> "N";
            case PAWN -> "P";
            default -> "";
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}