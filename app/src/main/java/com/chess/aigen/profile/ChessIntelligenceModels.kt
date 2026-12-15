package com.chess.aigen.profile

/** Derived only from recorded, completed games. Never populate these fields with fabricated data. */
data class ChessDnaProfile(
    val gamesAnalysed: Int,
    val aggressionScore: Double?,
    val defensiveScore: Double?,
    val tacticalScore: Double?,
    val positionalScore: Double?,
    val openingScore: Double?,
    val endgameScore: Double?,
    val timeManagementScore: Double?,
    val recurringMistakes: List<String>,
    val favouriteOpenings: List<String>,
    val updatedAtEpochMillis: Long
) {
    init {
        require(gamesAnalysed >= 0)
        require(updatedAtEpochMillis >= 0)
        listOf(aggressionScore, defensiveScore, tacticalScore, positionalScore,
            openingScore, endgameScore, timeManagementScore).filterNotNull()
            .forEach { require(it in 0.0..100.0) }
    }

    val hasEvidence: Boolean get() = gamesAnalysed > 0
}

data class TrainingRecommendation(
    val id: String,
    val topic: String,
    val reason: String,
    val targetMinutes: Int,
    val evidenceGameIds: List<String>
) {
    init {
        require(id.isNotBlank() && topic.isNotBlank() && reason.isNotBlank())
        require(targetMinutes in 1..240)
    }
}
