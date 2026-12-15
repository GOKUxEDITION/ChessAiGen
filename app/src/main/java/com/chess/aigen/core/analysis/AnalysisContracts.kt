package com.chess.aigen.core.analysis

/** Engine-neutral contracts for Stockfish, the preserved Java AI, or future engines. */
data class EngineLimit(
    val maxDepth: Int? = null,
    val maxNodes: Long? = null,
    val moveTimeMillis: Long? = null,
    val multiPv: Int = 1
) {
    init {
        require(maxDepth == null || maxDepth > 0)
        require(maxNodes == null || maxNodes > 0)
        require(moveTimeMillis == null || moveTimeMillis > 0)
        require(multiPv > 0)
        require(listOf(maxDepth != null, maxNodes != null, moveTimeMillis != null).count { it } == 1)
    }
}

data class EngineLine(
    val rank: Int,
    val scoreCentipawns: Int?,
    val mateInMoves: Int?,
    val depth: Int,
    val nodes: Long,
    val principalVariationUci: List<String>
)

data class PositionAnalysis(
    val fen: String,
    val engineId: String,
    val lines: List<EngineLine>,
    val completedAtEpochMillis: Long
)

enum class MoveQuality {
    BEST, EXCELLENT, GOOD, INACCURACY, MISTAKE, BLUNDER, FORCED
}

data class MoveReview(
    val ply: Int,
    val playedUci: String,
    val bestUci: String?,
    val quality: MoveQuality,
    val evaluationBefore: Int?,
    val evaluationAfter: Int?,
    val centipawnLoss: Int?
)

/**
 * Implementations must execute off the main thread, support cancellation, and never mutate
 * the live match board. FEN is passed as an immutable position snapshot.
 */
interface ChessAnalysisEngine {
    val engineId: String
    suspend fun analyse(fen: String, limit: EngineLimit): PositionAnalysis
    fun cancel()
}
