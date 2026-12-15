package com.chess.aigen.core.game

/**
 * Persistence-neutral models. Room/serialization adapters can be added without coupling
 * the preserved legacy chess engine to a database implementation.
 */
data class ArchivedMove(
    val ply: Int,
    val fromSquare: Int,
    val toSquare: Int,
    val promotionPiece: Int = 0,
    val san: String? = null,
    val fenAfterMove: String? = null,
    val elapsedMillis: Long? = null
) {
    init {
        require(ply > 0)
        require(fromSquare in 0..63 && toSquare in 0..63)
        require(promotionPiece in 0..5)
        require(elapsedMillis == null || elapsedMillis >= 0)
    }
}

data class GameArchive(
    val id: String,
    val createdAtEpochMillis: Long,
    val whitePlayer: String,
    val blackPlayer: String,
    val initialFen: String,
    val finalFen: String?,
    val result: GameResult,
    val termination: String?,
    val moves: List<ArchivedMove>,
    val pgnHeaders: Map<String, String> = emptyMap()
) {
    init {
        require(id.isNotBlank())
        require(createdAtEpochMillis >= 0)
        require(whitePlayer.isNotBlank() && blackPlayer.isNotBlank())
        require(initialFen.isNotBlank())
        require(moves.zipWithNext().all { (a, b) -> b.ply == a.ply + 1 })
    }
}

enum class GameResult { WHITE_WIN, BLACK_WIN, DRAW, UNFINISHED }

data class SavedVariation(
    val id: String,
    val parentId: String?,
    val label: String,
    val fen: String,
    val movesUci: List<String>,
    val createdAtEpochMillis: Long
) {
    init {
        require(id.isNotBlank() && label.isNotBlank() && fen.isNotBlank())
        require(movesUci.all { it.matches(Regex("[a-h][1-8][a-h][1-8][qrbn]?")) })
    }
}
