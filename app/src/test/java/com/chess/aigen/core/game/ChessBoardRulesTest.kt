package com.chess.aigen.core.game

import com.sm.games.ChessBoard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessBoardRulesTest {

    @Test
    fun initialPositionMatchesKnownPerftCountsThroughDepthThree() {
        val board = ChessBoard().apply { setupInitial() }
        val originalSquares = board.sq.clone()

        assertEquals(20L, perft(board, 1))
        assertEquals(400L, perft(board, 2))
        assertEquals(8_902L, perft(board, 3))

        assertArrayEquals(originalSquares, board.sq)
        assertTrue(board.whiteToMove)
        assertEquals(-1, board.enPassantSquare)
        assertTrue(!board.canUndo())
    }

    private fun perft(board: ChessBoard, depth: Int): Long {
        if (depth == 0) return 1L
        var nodes = 0L
        val moves = board.generateLegalMoves(board.currentColor())
        for (move in moves) {
            board.makeMove(move)
            nodes += perft(board, depth - 1)
            board.unmakeMove()
        }
        return nodes
    }
}
