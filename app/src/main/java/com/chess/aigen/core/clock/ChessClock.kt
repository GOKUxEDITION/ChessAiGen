package com.chess.aigen.core.clock

/**
 * Monotonic, pause/resume chess clock. This class is UI- and Android-independent.
 * A game controller must call start() after both players are ready and stop() on game end.
 */
enum class TimeControl(val initialMillis: Long, val incrementMillis: Long) {
    BULLET_1_0(60_000, 0),
    BULLET_2_1(120_000, 1_000),
    BLITZ_3_0(180_000, 0),
    BLITZ_3_2(180_000, 2_000),
    BLITZ_5_0(300_000, 0),
    RAPID_10_0(600_000, 0),
    RAPID_15_10(900_000, 10_000),
    CLASSICAL_30_0(1_800_000, 0)
}

enum class ClockSide { WHITE, BLACK }

data class ClockSnapshot(
    val whiteMillis: Long,
    val blackMillis: Long,
    val activeSide: ClockSide?,
    val running: Boolean,
    val flaggedSide: ClockSide?
)

class ChessClock(
    private val control: TimeControl,
    private val nowNanos: () -> Long = System::nanoTime
) {
    private var whiteRemaining = control.initialMillis
    private var blackRemaining = control.initialMillis
    private var active: ClockSide? = null
    private var running = false
    private var flagged: ClockSide? = null
    private var lastStartedAt = 0L
    // Preserve sub-millisecond fractions across frequent UI snapshots.
    private var whiteSubMillisNanos = 0L
    private var blackSubMillisNanos = 0L

    @Synchronized
    fun start(firstToMove: ClockSide = ClockSide.WHITE) {
        if (flagged != null || running) return
        active = firstToMove
        running = true
        lastStartedAt = nowNanos()
    }

    /** Commits the active player's elapsed time and applies increment exactly once. */
    @Synchronized
    fun completeMove(): ClockSnapshot {
        if (!running || active == null || flagged != null) return snapshotLocked()
        val mover = active!!
        val remaining = consumeElapsedLocked()
        if (remaining <= 0L) {
            flagLocked(mover)
            return snapshotLocked()
        }
        if (mover == ClockSide.WHITE) whiteRemaining += control.incrementMillis
        else blackRemaining += control.incrementMillis
        active = if (mover == ClockSide.WHITE) ClockSide.BLACK else ClockSide.WHITE
        // consumeElapsedLocked() already sampled the monotonic clock and committed
        // lastStartedAt. Re-sampling here would silently discard the interval between
        // the two samples from the next player's clock.
        return snapshotLocked()
    }

    @Synchronized
    fun pause(): ClockSnapshot {
        if (running && flagged == null) consumeElapsedLocked()
        running = false
        return snapshotLocked()
    }

    @Synchronized
    fun resume(): ClockSnapshot {
        if (!running && active != null && flagged == null) {
            running = true
            lastStartedAt = nowNanos()
        }
        return snapshotLocked()
    }

    @Synchronized
    fun stop(): ClockSnapshot {
        if (running && flagged == null) consumeElapsedLocked()
        running = false
        active = null
        return snapshotLocked()
    }

    @Synchronized
    fun snapshot(): ClockSnapshot {
        // Commit elapsed time on each read so the returned snapshot is the actual live value.
        if (running && active != null && flagged == null) consumeElapsedLocked()
        return snapshotLocked()
    }

    private fun consumeElapsedLocked(): Long {
        val side = active ?: return 0L
        // Read the monotonic source exactly once. Taking a second reading to
        // reset the baseline would drop the time between the two samples.
        val now = nowNanos()
        val delta = now - lastStartedAt
        lastStartedAt = now
        // nanoTime is monotonic; defensively ignore a negative delta from a broken test clock.
        val nonNegativeDelta = delta.coerceAtLeast(0L)
        val priorRemainder = if (side == ClockSide.WHITE) whiteSubMillisNanos else blackSubMillisNanos
        // Split before adding so even an extreme injected delta cannot overflow Long.
        val elapsed = nonNegativeDelta / 1_000_000L +
            (nonNegativeDelta % 1_000_000L + priorRemainder) / 1_000_000L
        val remainder = (nonNegativeDelta % 1_000_000L + priorRemainder) % 1_000_000L
        if (side == ClockSide.WHITE) {
            whiteSubMillisNanos = remainder
            whiteRemaining = (whiteRemaining - elapsed).coerceAtLeast(0)
        } else {
            blackSubMillisNanos = remainder
            blackRemaining = (blackRemaining - elapsed).coerceAtLeast(0)
        }
        if ((if (side == ClockSide.WHITE) whiteRemaining else blackRemaining) == 0L) flagLocked(side)
        return if (side == ClockSide.WHITE) whiteRemaining else blackRemaining
    }

    private fun elapsedMillis(deltaNanos: Long): Long =
        if (deltaNanos <= 0L) 0L else deltaNanos / 1_000_000L

    private fun flagLocked(side: ClockSide) {
        flagged = side
        running = false
    }

    private fun snapshotLocked() = ClockSnapshot(
        whiteMillis = whiteRemaining,
        blackMillis = blackRemaining,
        activeSide = active,
        running = running,
        flaggedSide = flagged
    )
}
