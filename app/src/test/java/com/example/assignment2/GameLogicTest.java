package com.example.assignment2;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GameLogicTest {
    @Test
    public void countdownRoundsPartialSecondsUp() {
        assertEquals(30, GameLogic.secondsForDisplay(30_000));
        assertEquals(30, GameLogic.secondsForDisplay(29_001));
        assertEquals(29, GameLogic.secondsForDisplay(29_000));
        assertEquals(1, GameLogic.secondsForDisplay(1));
    }

    @Test
    public void expiredCountdownStopsAtZero() {
        assertEquals(0, GameLogic.secondsForDisplay(0));
        assertEquals(0, GameLogic.secondsForDisplay(-1));
    }

    @Test
    public void aMoleShownOnTimeGetsAFullSecond() {
        assertEquals(1_000L, GameLogic.millisUntilNextMole(0));
        assertEquals(1_000L, GameLogic.millisUntilNextMole(2_000));
    }

    @Test
    public void aLateCallbackStillTargetsTheNextWholeSecond() {
        assertEquals(700L, GameLogic.millisUntilNextMole(2_300));
        assertEquals(1L, GameLogic.millisUntilNextMole(2_999));
    }

    @Test
    public void theMoleDeadlineIsExclusive() {
        assertTrue(GameLogic.isTapInTime(999, 1_000, 30_000));
        assertFalse(GameLogic.isTapInTime(1_000, 1_000, 30_000));
    }

    @Test
    public void theRoundDeadlineAlsoRejectsLateTaps() {
        assertTrue(GameLogic.isTapInTime(29_999, 31_000, 30_000));
        assertFalse(GameLogic.isTapInTime(30_000, 31_000, 30_000));
        assertFalse(GameLogic.isTapInTime(30_001, 31_000, 30_000));
    }
}