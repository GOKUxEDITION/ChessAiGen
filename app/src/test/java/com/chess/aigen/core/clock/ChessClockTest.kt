package com.chess.aigen.core.clock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessClockTest {
    @Test
    fun snapshotConsumesElapsedAndMoveAddsIncrementOnce() {
        var now = 0L
        val clock = ChessClock(TimeControl.BLITZ_3_2) { now }
        clock.start()
        now += 1_500_000_000L

        assertEquals(178_500L, clock.snapshot().whiteMillis)
        val afterMove = clock.completeMove()
        assertEquals(180_500L, afterMove.whiteMillis)
        assertEquals(ClockSide.BLACK, afterMove.activeSide)
        assertEquals(180_000L, afterMove.blackMillis)
    }

    @Test
    fun pauseAndResumeDoNotChargePausedTime() {
        var now = 0L
        val clock = ChessClock(TimeControl.BULLET_1_0) { now }
        clock.start()
        now += 5_000_000_000L
        clock.pause()
        now += 20_000_000_000L
        assertEquals(55_000L, clock.snapshot().whiteMillis)
        clock.resume()
        now += 2_000_000_000L
        assertEquals(53_000L, clock.snapshot().whiteMillis)
    }

    @Test
    fun zeroTimeFlagsActiveSideAndStopsClock() {
        var now = 0L
        val clock = ChessClock(TimeControl.BULLET_1_0) { now }
        clock.start(ClockSide.BLACK)
        now += 60_000_000_000L
        val result = clock.snapshot()
        assertEquals(ClockSide.BLACK, result.flaggedSide)
        assertFalse(result.running)
        assertEquals(0L, result.blackMillis)
    }

    @Test
    fun frequentSubMillisecondSnapshotsDoNotLoseElapsedTime() {
        var now = 0L
        val clock = ChessClock(TimeControl.BULLET_1_0) { now }
        clock.start()

        repeat(10) {
            now += 500_000L // 0.5 ms per UI snapshot
            clock.snapshot()
        }

        assertEquals(59_995L, clock.snapshot().whiteMillis)
    }

    @Test
    fun completingMoveDoesNotResampleAndDiscardTimeBetweenPlayers() {
        var now = 0L
        var clockReads = 0
        val clock = ChessClock(TimeControl.BLITZ_3_2) {
            clockReads += 1
            now
        }

        clock.start()
        now += 1_000_000_000L
        val afterWhiteMove = clock.completeMove()

        assertEquals(2, clockReads) // one read at start, one at move completion
        assertEquals(181_000L, afterWhiteMove.whiteMillis)
        assertEquals(ClockSide.BLACK, afterWhiteMove.activeSide)

        now += 1_000_000_000L
        val afterBlackElapsed = clock.snapshot()
        assertEquals(179_000L, afterBlackElapsed.blackMillis)
    }

    @Test
    fun startIsIdempotentWhileRunning() {
        var now = 0L
        val clock = ChessClock(TimeControl.BULLET_1_0) { now }
        clock.start()
        now += 1_000_000_000L
        clock.start(ClockSide.BLACK)
        assertEquals(59_000L, clock.snapshot().whiteMillis)
        assertEquals(ClockSide.WHITE, clock.snapshot().activeSide)
        assertNull(clock.snapshot().flaggedSide)
        assertTrue(clock.snapshot().whiteMillis < TimeControl.BULLET_1_0.initialMillis)
    }
}
