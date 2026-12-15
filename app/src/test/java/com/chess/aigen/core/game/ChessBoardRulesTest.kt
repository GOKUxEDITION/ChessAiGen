package com.chess.aigen.core.game

import com.sm.games.ChessBoard
import com.sm.games.ChessMove
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertFalse(board.canUndo())
    }

    @Test
    fun kingsideCastlingMovesRookAndUndoRestoresAllRights() {
        val board = bareKingsPosition().apply {
            sq[63] = ChessBoard.ROOK
        }
        val original = board.sq.clone()
        val castle = board.generateLegalMoves(1).single {
            it.from == 60 && it.to == 62 && it.castleKingside
        }

        board.makeMove(castle)
        assertEquals(ChessBoard.KING, board.sq[62])
        assertEquals(ChessBoard.ROOK, board.sq[61])
        assertEquals(0, board.sq[63])
        assertTrue(board.wKingMoved)
        assertFalse(board.generateLegalMoves(-1).any { it.castleKingside || it.castleQueenside })

        board.unmakeMove()
        assertArrayEquals(original, board.sq)
        assertFalse(board.wKingMoved)
        assertFalse(board.wRookHMoved)
        assertTrue(board.whiteToMove)
    }

    @Test
    fun castlingIsRejectedWhenKingWouldCrossAnAttackedSquare() {
        val board = bareKingsPosition().apply {
            sq[63] = ChessBoard.ROOK
            sq[5] = -ChessBoard.ROOK
        }

        assertFalse(board.generateLegalMoves(1).any { it.castleKingside })
    }

    @Test
    fun enPassantCaptureRemovesPawnAndUndoRestoresPosition() {
        val board = bareKingsPosition().apply {
            sq[28] = ChessBoard.PAWN
            sq[11] = -ChessBoard.PAWN
            whiteToMove = false
        }
        board.makeMove(ChessMove(11, 27))

        assertEquals(19, board.enPassantSquare)
        val enPassant = board.generateLegalMoves(1).single {
            it.from == 28 && it.to == 19 && it.enPassant
        }
        board.makeMove(enPassant)

        assertEquals(ChessBoard.PAWN, board.sq[19])
        assertEquals(0, board.sq[27])
        assertEquals(0, board.sq[28])

        board.unmakeMove()
        assertEquals(-ChessBoard.PAWN, board.sq[27])
        assertEquals(ChessBoard.PAWN, board.sq[28])
        assertEquals(19, board.enPassantSquare)
    }

    @Test
    fun enPassantIsRejectedWhenItWouldExposeOwnKing() {
        val board = bareKingsPosition().apply {
            // White king e5, white pawn f5, black pawn g5, black rook h5.
            // En passant f5xg6 would uncover the rook's attack on the white king.
            sq[60] = 0
            sq[28] = ChessBoard.KING
            sq[29] = ChessBoard.PAWN
            sq[30] = -ChessBoard.PAWN
            sq[31] = -ChessBoard.ROOK
            sq[4] = -ChessBoard.KING
            enPassantSquare = 22
        }

        assertFalse(board.generateLegalMoves(1).any { it.from == 29 && it.to == 22 && it.enPassant })
    }

    @Test
    fun promotionGeneratesQueenRookBishopAndKnightChoices() {
        val board = bareKingsPosition().apply {
            sq[8] = ChessBoard.PAWN
        }

        val promotions = board.generateLegalMoves(1)
            .filter { it.from == 8 && it.to == 0 }
            .map { it.promotion }
            .toSet()

        assertEquals(setOf(ChessBoard.QUEEN, ChessBoard.ROOK, ChessBoard.BISHOP, ChessBoard.KNIGHT), promotions)
    }

    private fun bareKingsPosition() = ChessBoard().apply {
        sq.fill(0)
        sq[60] = ChessBoard.KING
        sq[4] = -ChessBoard.KING
        whiteToMove = true
        wKingMoved = false
        bKingMoved = false
        wRookAMoved = false
        wRookHMoved = false
        bRookAMoved = false
        bRookHMoved = false
        enPassantSquare = -1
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
