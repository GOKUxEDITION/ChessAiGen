package com.sm.games;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

import java.util.List;

/** Characterization tests for the preserved legacy engine; keep as parity oracle during Kotlin port. */
public class ChessBoardPerftTest {
    private long perft(ChessBoard board, int depth) {
        if (depth == 0) return 1L;
        List<ChessMove> moves = board.generateLegalMoves(board.currentColor());
        long nodes = 0L;
        for (ChessMove move : moves) {
            board.makeMove(move);
            try {
                nodes += perft(board, depth - 1);
            } finally {
                board.unmakeMove();
            }
        }
        return nodes;
    }

    @Test public void initialPositionPerftOneToFive() {
        ChessBoard board = new ChessBoard();
        board.setupInitial();
        long[] expected = {0L, 20L, 400L, 8902L, 197281L, 4865609L};
        for (int depth = 1; depth <= 5; depth++) {
            assertEquals("Perft depth " + depth, expected[depth], perft(board, depth));
        }
    }

    @Test public void searchSnapshotIsIsolatedFromUiBoard() {
        ChessBoard uiBoard = new ChessBoard();
        uiBoard.setupInitial();
        ChessBoard searchBoard = uiBoard.copyForSearch();
        assertNotSame(uiBoard, searchBoard);
        searchBoard.makeMove(searchBoard.generateLegalMoves(searchBoard.currentColor()).get(0));
        assertEquals(1, uiBoard.currentColor());
        assertEquals(20, uiBoard.generateLegalMoves(uiBoard.currentColor()).size());
    }
}
